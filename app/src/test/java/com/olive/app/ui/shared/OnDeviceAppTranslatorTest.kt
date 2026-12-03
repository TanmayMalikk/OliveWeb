package com.olive.app.ui.shared

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.google.mlkit.nl.translate.TranslateLanguage
import com.olive.app.R
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class OnDeviceAppTranslatorTest {

    @After
    fun tearDown() {
        OnDeviceAppTranslator.clearForTest()
    }

    @Test
    fun resolveMlKitLanguageBypassesBundledLanguagesAndMapsOsLocales() {
        for (bundled in listOf("en", "en-US", "fr", "fr-CA", "es", "es-MX", "ar", "ar-EG", "zh", "zh-CN")) {
            assertNull("Expected $bundled to use bundled resources", resolveMlKitLanguage(Locale.forLanguageTag(bundled)))
        }

        assertEquals(TranslateLanguage.TAGALOG, resolveMlKitLanguage(Locale.forLanguageTag("fil")))
        assertEquals(TranslateLanguage.TAGALOG, resolveMlKitLanguage(Locale.forLanguageTag("fil-PH")))
        assertEquals(TranslateLanguage.TAGALOG, resolveMlKitLanguage(Locale.forLanguageTag("tl")))
        assertEquals(TranslateLanguage.HEBREW, resolveMlKitLanguage(Locale.Builder().setLanguage("iw").build()))
        assertEquals(TranslateLanguage.INDONESIAN, resolveMlKitLanguage(Locale.Builder().setLanguage("in").build()))
        assertEquals(TranslateLanguage.NORWEGIAN, resolveMlKitLanguage(Locale.forLanguageTag("nb")))
        assertEquals(TranslateLanguage.HINDI, resolveMlKitLanguage(Locale.forLanguageTag("hi")))
        assertEquals(TranslateLanguage.VIETNAMESE, resolveMlKitLanguage(Locale.forLanguageTag("vi")))
        assertEquals(TranslateLanguage.KOREAN, resolveMlKitLanguage(Locale.forLanguageTag("ko")))
        assertEquals(TranslateLanguage.JAPANESE, resolveMlKitLanguage(Locale.forLanguageTag("ja")))
        assertEquals(TranslateLanguage.GERMAN, resolveMlKitLanguage(Locale.forLanguageTag("de")))
        assertEquals(TranslateLanguage.PORTUGUESE, resolveMlKitLanguage(Locale.forLanguageTag("pt")))
        assertEquals(TranslateLanguage.UKRAINIAN, resolveMlKitLanguage(Locale.forLanguageTag("uk")))

        assertNull(resolveMlKitLanguage(Locale.forLanguageTag("zz")))
    }

    @Test
    fun shieldAndRestorePreservePositionalAndFloatingPointPlaceholders() {
        val template = "Dropped pin at %1\$.5f, %2\$.5f for %3\$s (100%% ready, %4\$d items)"
        val shielded = shieldPlaceholders(template)
        assertEquals(listOf("%1\$.5f", "%2\$.5f", "%3\$s", "%%", "%4\$d"), shielded.placeholders)

        // Simulate a translation that reorders tokens cleanly.
        val translatedWithReordering =
            "Para kay ZXQPH2XZ, naka-pin sa ZXQPH0XZ, ZXQPH1XZ (ZXQPH3XZ handa, ZXQPH4XZ item)"
        val restored = restorePlaceholders(translatedWithReordering, shielded.placeholders)
        assertEquals(
            "Para kay %3\$s, naka-pin sa %1\$.5f, %2\$.5f (%% handa, %4\$d item)",
            restored,
        )

        // Dropped token must fail closed (return null) so String.format never crashes.
        assertNull(restorePlaceholders("Para kay ZXQPH2XZ", shielded.placeholders))
    }

    @Test
    fun translatingResourcesAppliesCachedTranslationsAndProtectsExcludedStrings() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val targetLang = TranslateLanguage.TAGALOG
        val englishSettings = context.getString(R.string.settings)
        val englishDroppedPin = context.getString(R.string.incident_dropped_pin)
        val englishOneHour = context.resources.getQuantityString(R.plurals.location_hours, 2)

        OnDeviceAppTranslator.seedCacheForTest(targetLang, englishSettings, "Mga Setting")
        OnDeviceAppTranslator.seedCacheForTest(targetLang, englishDroppedPin, "Nakalagay na pin: %1$.5f, %2$.5f")
        OnDeviceAppTranslator.seedCacheForTest(targetLang, englishOneHour, "%1\$d na oras")

        val wrapped = TranslatingResources(
            delegate = context.resources,
            targetLang = targetLang,
            targetLocale = Locale.forLanguageTag("fil-PH"),
        )

        assertEquals("Mga Setting", wrapped.getString(R.string.settings))
        assertEquals(
            "Nakalagay na pin: 53.54612, -113.49382",
            wrapped.getString(R.string.incident_dropped_pin, 53.54612, -113.49382),
        )
        assertEquals("3 na oras", wrapped.getQuantityString(R.plurals.location_hours, 3, 3))

        // Excluded brand names and date patterns must stay untouched even if cached.
        OnDeviceAppTranslator.seedCacheForTest(targetLang, "Olive Fitness", "Olibo Fitness")
        OnDeviceAppTranslator.seedCacheForTest(targetLang, "MMM d, HH:mm", "Mali")
        assertEquals("Olive Fitness", wrapped.getString(R.string.olive_fitness))
        assertEquals("MMM d, HH:mm", wrapped.getString(R.string.ui_mmm_d_hh_mm))
    }
}
