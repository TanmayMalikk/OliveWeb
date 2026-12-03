// All app roles: dynamically translates Android strings on-device for OS languages without bundled XML resources.
package com.olive.app.ui.shared

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import androidx.annotation.StringRes
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.olive.app.BuildConfig
import com.olive.app.R
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val BUNDLED_LANGUAGES = setOf("en", "fr", "es", "ar", "zh")

private val EXCLUDED_STRING_IDS = setOf(
    R.string.olive_fitness,
    R.string.ui_daily_digest,
    R.string.app_permissions_health,
    R.string.support_chat_name,
    R.string.support_admin_chat_name,
    R.string.ui_mmm_d_hh_mm,
)

private val FORMAT_PLACEHOLDER_REGEX = Regex(
    "%%|%[0-9]+\\$[+#0,\\-(]*[0-9.]*[a-zA-Z]|%[+#0,\\-(]*[0-9.]*[a-zA-Z]",
)

internal data class ShieldedTemplate(
    val shieldedText: String,
    val placeholders: List<String>,
)

/**
 * Replaces printf placeholders with opaque tokens so ML Kit translates surrounding prose cleanly
 * without corrupting format specifiers such as `%1$s` or `%1$.5f`.
 */
internal fun shieldPlaceholders(template: String): ShieldedTemplate {
    val placeholders = mutableListOf<String>()
    val shielded = FORMAT_PLACEHOLDER_REGEX.replace(template) { match ->
        val index = placeholders.size
        placeholders += match.value
        "ZXQPH${index}XZ"
    }
    return ShieldedTemplate(shieldedText = shielded, placeholders = placeholders)
}

/**
 * Restores shielded placeholders after translation. Returns `null` if ML Kit dropped or corrupted
 * any placeholder token so the caller can safely keep the English fallback.
 */
internal fun restorePlaceholders(translated: String, placeholders: List<String>): String? {
    if (placeholders.isEmpty()) {
        return if (FORMAT_PLACEHOLDER_REGEX.containsMatchIn(translated)) null else translated
    }
    var restored = translated
    for ((index, placeholder) in placeholders.withIndex()) {
        val tokenRegex = Regex("ZXQPH${index}XZ", RegexOption.IGNORE_CASE)
        if (!tokenRegex.containsMatchIn(restored)) return null
        restored = tokenRegex.replace(restored) { placeholder }
    }
    return restored
}

/**
 * Resolves an Android OS [Locale] to an ML Kit translation language code when the locale is not
 * already covered by the 5 bundled XML resource sets (`en`, `fr`, `es`, `ar`, `zh`).
 */
internal fun resolveMlKitLanguage(locale: Locale): String? {
    val raw = locale.language.lowercase(Locale.ROOT)
    if (raw.isBlank() || raw in BUNDLED_LANGUAGES) return null
    val mapped = when (raw) {
        "fil" -> TranslateLanguage.TAGALOG
        "iw" -> TranslateLanguage.HEBREW
        "in" -> TranslateLanguage.INDONESIAN
        "nb", "nn" -> TranslateLanguage.NORWEGIAN
        else -> raw
    }
    return TranslateLanguage.fromLanguageTag(mapped)
}

internal fun currentSystemOsLocale(context: Context? = null): Locale =
    Resources.getSystem().configuration.locales[0]
        ?: context?.resources?.configuration?.locales[0]
        ?: Locale.getDefault()

/**
 * Coordinates on-device Google ML Kit Translation for any OS language not bundled in XML resources.
 */
internal object OnDeviceAppTranslator {
    private const val PREF_PREFIX = "olive_mlkit_cache_"
    private const val KEY_VERSION_CODE = "__version_code"

    private val _version = MutableStateFlow(0)
    val version: StateFlow<Int> = _version.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cache = ConcurrentHashMap<String, String>()
    private val queuedTemplates = ConcurrentHashMap.newKeySet<String>()
    private val failedTemplates = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var activeTargetLang: String? = null

    @Volatile
    private var modelReady = false

    @Volatile
    private var activeTranslator: Translator? = null

    @Volatile
    private var activeAppContext: Context? = null

    @Volatile
    private var cachedEnglishResources: Resources? = null

    @Volatile
    private var drainJob: Job? = null

    @Volatile
    private var lastWrapperKey: Triple<Int, String, Int>? = null

    @Volatile
    private var lastWrapperInstance: TranslatingResources? = null

    private var translatorFactory: (String) -> Translator = { targetLang ->
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(targetLang)
            .build()
        Translation.getClient(options)
    }

    fun activeTargetLanguage(context: Context? = activeAppContext): String? =
        resolveMlKitLanguage(currentSystemOsLocale(context))

    fun wrapResourcesIfNeeded(base: Resources, locale: Locale = currentSystemOsLocale()): Resources {
        val rawBase = if (base is TranslatingResources) base.delegate else base
        val targetLang = resolveMlKitLanguage(locale) ?: return rawBase
        val currentVersion = _version.value
        val key = Triple(System.identityHashCode(rawBase), targetLang, currentVersion)
        val existing = lastWrapperInstance
        if (existing != null && lastWrapperKey == key) return existing
        val english = cachedEnglishResources ?: rawBase
        val wrapped = TranslatingResources(rawBase, targetLang, locale, english)
        lastWrapperKey = key
        lastWrapperInstance = wrapped
        return wrapped
    }

    fun syncWithSystemLocale(context: Context, locale: Locale = currentSystemOsLocale(context)) {
        val appContext = context.applicationContext ?: context
        activeAppContext = appContext
        cachedEnglishResources = runCatching {
            val enConfig = Configuration(appContext.resources.configuration).apply {
                setLocales(LocaleList(Locale.ENGLISH))
            }
            appContext.createConfigurationContext(enConfig).resources
        }.getOrNull()
        val targetLang = resolveMlKitLanguage(locale)
        if (targetLang == null) {
            if (activeTargetLang != null) {
                resetState(appContext, null)
                _version.value++
            }
            return
        }
        if (targetLang == activeTargetLang && activeTranslator != null) {
            if (modelReady && queuedTemplates.isNotEmpty()) startDrain(appContext, targetLang)
            return
        }
        resetState(appContext, targetLang)
        loadDiskCache(appContext, targetLang)
        _version.value++

        val translator = runCatching { translatorFactory(targetLang) }.getOrNull() ?: return
        activeTranslator = translator
        scope.launch {
            val conditions = DownloadConditions.Builder().build()
            val downloaded = runCatching {
                translator.downloadModelIfNeeded(conditions).await()
                true
            }.getOrDefault(false)
            if (!downloaded || activeTargetLang != targetLang || activeTranslator !== translator) return@launch
            modelReady = true
            startDrain(appContext, targetLang)
        }
    }

    internal fun seedCacheForTest(targetLang: String, englishText: String, translatedText: String) {
        activeTargetLang = targetLang
        cache[englishText] = translatedText
    }

    internal fun clearForTest() {
        runCatching { activeTranslator?.close() }
        activeTranslator = null
        activeTargetLang = null
        modelReady = false
        drainJob?.cancel()
        drainJob = null
        cache.clear()
        queuedTemplates.clear()
        failedTemplates.clear()
        cachedEnglishResources = null
        lastWrapperKey = null
        lastWrapperInstance = null
        _version.value = 0
    }

    fun translateOrEnqueue(id: Int, englishTemplate: String, targetLang: String): String {
        if (id != 0 && id in EXCLUDED_STRING_IDS) return englishTemplate
        if (englishTemplate.isBlank()) return englishTemplate
        cache[englishTemplate]?.let { return it }

        if (targetLang == activeTargetLang && englishTemplate !in failedTemplates) {
            queuedTemplates += englishTemplate
            val ctx = activeAppContext
            if (modelReady && ctx != null) startDrain(ctx, targetLang)
        }
        return englishTemplate
    }

    private fun resetState(appContext: Context, nextTargetLang: String?) {
        drainJob?.cancel()
        drainJob = null
        runCatching { activeTranslator?.close() }
        activeTranslator = null
        modelReady = false
        cache.clear()
        queuedTemplates.clear()
        failedTemplates.clear()
        lastWrapperKey = null
        lastWrapperInstance = null
        activeTargetLang = nextTargetLang
        activeAppContext = appContext
    }

    private fun prefs(context: Context, targetLang: String): SharedPreferences =
        context.getSharedPreferences("$PREF_PREFIX$targetLang", Context.MODE_PRIVATE)

    private fun cacheKey(englishTemplate: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(englishTemplate.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(32)
    }

    private fun loadDiskCache(context: Context, targetLang: String) {
        val store = prefs(context, targetLang)
        val savedVersion = store.getInt(KEY_VERSION_CODE, -1)
        if (savedVersion != BuildConfig.VERSION_CODE) {
            store.edit().clear().putInt(KEY_VERSION_CODE, BuildConfig.VERSION_CODE).apply()
            return
        }
        for ((key, value) in store.all) {
            if (key == KEY_VERSION_CODE || key.startsWith("src_")) continue
            val translated = value as? String ?: continue
            val source = store.getString("src_$key", null) ?: continue
            cache[source] = translated
        }
    }

    private fun persistEntry(store: SharedPreferences, englishTemplate: String, translated: String) {
        val key = cacheKey(englishTemplate)
        store.edit()
            .putInt(KEY_VERSION_CODE, BuildConfig.VERSION_CODE)
            .putString("src_$key", englishTemplate)
            .putString(key, translated)
            .apply()
    }

    private fun startDrain(appContext: Context, targetLang: String) {
        if (drainJob?.isActive == true) return
        drainJob = scope.launch {
            val translator = activeTranslator ?: return@launch
            val store = prefs(appContext, targetLang)
            var dirty = false
            var lastEmitAt = 0L
            while (activeTargetLang == targetLang && modelReady && activeTranslator === translator) {
                val batch = queuedTemplates.take(12)
                if (batch.isEmpty()) break
                for (english in batch) {
                    queuedTemplates.remove(english)
                    if (activeTargetLang != targetLang || activeTranslator !== translator) break
                    if (cache.containsKey(english)) continue
                    val shielded = shieldPlaceholders(english)
                    val rawResult = runCatching { translator.translate(shielded.shieldedText).await() }.getOrNull()
                    if (rawResult == null) {
                        failedTemplates += english
                        continue
                    }
                    val restored = restorePlaceholders(rawResult, shielded.placeholders) ?: english
                    cache[english] = restored
                    persistEntry(store, english, restored)
                    dirty = true
                    val now = System.currentTimeMillis()
                    if (now - lastEmitAt >= 120L) {
                        _version.value++
                        dirty = false
                        lastEmitAt = now
                    }
                    if (queuedTemplates.isNotEmpty()) delay(5L)
                }
            }
            if (dirty && activeTargetLang == targetLang) {
                _version.value++
            }
        }
    }
}

/**
 * Wraps Android [Resources] to substitute cached on-device translations and enqueue unseen strings
 * for background ML Kit translation while always sourcing templates from English.
 */
@Suppress("DEPRECATION")
internal class TranslatingResources(
    internal val delegate: Resources,
    internal val targetLang: String,
    private val targetLocale: Locale,
    private val englishDelegate: Resources = delegate,
) : Resources(delegate.assets, delegate.displayMetrics, delegate.configuration) {

    override fun getText(id: Int): CharSequence = translateId(id, englishDelegate.getText(id).toString())

    override fun getText(id: Int, def: CharSequence?): CharSequence? {
        val source = runCatching { englishDelegate.getText(id) }.getOrNull() ?: return def
        return translateId(id, source.toString())
    }

    override fun getString(id: Int): String = translateId(id, englishDelegate.getString(id))

    override fun getString(id: Int, vararg formatArgs: Any?): String {
        val template = translateId(id, englishDelegate.getString(id))
        return if (formatArgs.isEmpty()) {
            template
        } else {
            runCatching { String.format(targetLocale, template, *formatArgs) }
                .getOrElse { delegate.getString(id, *formatArgs) }
        }
    }

    override fun getQuantityText(id: Int, quantity: Int): CharSequence =
        translateId(id, englishDelegate.getQuantityText(id, quantity).toString())

    override fun getQuantityString(id: Int, quantity: Int): String =
        translateId(id, englishDelegate.getQuantityString(id, quantity))

    override fun getQuantityString(id: Int, quantity: Int, vararg formatArgs: Any?): String {
        val template = translateId(id, englishDelegate.getQuantityString(id, quantity))
        return if (formatArgs.isEmpty()) {
            template
        } else {
            runCatching { String.format(targetLocale, template, *formatArgs) }
                .getOrElse { delegate.getQuantityString(id, quantity, *formatArgs) }
        }
    }

    override fun getStringArray(id: Int): Array<String> =
        englishDelegate.getStringArray(id).map { translateId(0, it) }.toTypedArray()

    override fun getTextArray(id: Int): Array<CharSequence> =
        englishDelegate.getTextArray(id).map { translateId(0, it.toString()) }.toTypedArray()

    private fun translateId(id: Int, englishTemplate: String): String =
        OnDeviceAppTranslator.translateOrEnqueue(id, englishTemplate, targetLang)
}
