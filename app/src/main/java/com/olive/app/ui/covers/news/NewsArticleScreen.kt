// News cover users: opens an article in the app reader.
package com.olive.app.ui.covers.news

import android.graphics.Bitmap
import android.net.http.SslError
import android.view.View
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import com.olive.app.R
import com.olive.app.data.news.*
import com.olive.app.data.news.NewsArticle
import com.olive.app.data.news.NewsMetadataRepository
import com.olive.app.data.news.NewsReadingHistoryStore
import com.olive.app.data.news.estimateReadingMinutes
import com.olive.app.data.news.fallbackNewsTopic
import com.olive.app.data.news.isSecureNewsUrl
import com.olive.app.data.news.localPublishedDate
import com.olive.app.ui.shared.*
import com.olive.app.ui.shared.Cream
import com.olive.app.ui.shared.LocalizedIcon as Icon
import com.olive.app.ui.shared.Muted
import com.olive.app.ui.shared.OliveButton as Button
import com.olive.app.ui.shared.OliveCard as Card
import com.olive.app.ui.shared.OliveGreen
import com.olive.app.ui.shared.OliveIconButton as IconButton
import com.olive.app.ui.shared.rememberResourceText
import java.net.URI

/**
 * Newspaper cards load cached/publisher metadata, show the section and article photo, and tag known paywalls without filtering. Story details form one TalkBack target; the bookmark remains a separate action.
 *
 * @param article Article supplied to [NewsArticleCard].
 * @param language Language supplied to [NewsArticleCard].
 * @param saved Whether to apply saved.
 * @param onOpen Callback invoked when open changes or occurs.
 * @param onBookmark Callback invoked when bookmark changes or occurs.
 */
@Composable
internal fun NewsArticleCard(
    article: NewsArticle,
    language: String,
    saved: Boolean,
    onOpen: () -> Unit,
    onBookmark: () -> Unit
) {
    val uiText = rememberResourceText()
    val context = LocalContext.current
    val metadata = remember(context) { NewsMetadataRepository(context.applicationContext) }
    var displayed by remember(article) { mutableStateOf(article) }
    LaunchedEffect(article.link) {
        metadata.cached(article.link, allowStale = true)?.let { displayed = it.applyTo(article) }
        displayed = metadata.load(article).applyTo(article)
    }
    val topic = displayed.topic.ifBlank { fallbackNewsTopic(displayed.title) }
    val readingTime = uiText(
        R.string.news_min_read,
        remember(displayed.title, displayed.summary, displayed.wordCount) {
            estimateReadingMinutes(displayed)
        }
    )
    var imageFailed by remember(displayed.imageUrl) { mutableStateOf(false) }
    val dark = LocalOliveDark.current
    Card(
        onClick = onOpen,
        modifier = Modifier.animateContentSize().fillMaxWidth().testTag("news_article_card")
            .semantics(mergeDescendants = true) {},
        colors = CardDefaults.cardColors(containerColor = if (dark) MaterialTheme.colorScheme.surfaceContainer else Cream),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(
            if (dark) 1.dp else .7.dp,
            if (dark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f) else SoftGray,
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    displayed.source.ifBlank { uiText(R.string.ui_daily_digest) },
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Ink,
                    modifier = Modifier.weight(1f),
                    maxLines = 2
                )
                Text(
                    "${displayed.localPublishedDate(language)} · $readingTime",
                    color = Muted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2
                )
                IconButton(onClick = onBookmark) {
                    Icon(
                        if (saved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                        if (saved) uiText(R.string.a11y_remove_bookmark) else uiText(R.string.a11y_save_article),
                        tint = Ink
                    )
                }
            }
            HorizontalDivider(thickness = 2.dp, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = PaleOlive,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.weight(1f, fill = false).testTag("news_article_topic")
                ) {
                    Text(
                        // Shows the article photo when available, otherwise a text-only card.
                        when (topic) {
                            "News" -> uiText(R.string.ui_news)
                            "Politics" -> uiText(R.string.ui_politics)
                            "Sports" -> uiText(
                                R.string.ui_sports
                            )

                            "Business" -> uiText(R.string.ui_business)
                            "Technology" -> uiText(R.string.ui_technology)
                            "Health" -> uiText(
                                R.string.ui_health
                            )

                            "Science" -> uiText(R.string.ui_science)
                            "Environment" -> uiText(R.string.ui_environment)
                            "Culture" -> uiText(
                                R.string.culture
                            )

                            else -> topic
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                if (displayed.isPaywalled == true) Surface(
                    color = WarmWhite,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(.7.dp, SoftGray),
                    modifier = Modifier.testTag("news_article_paywall")
                ) {
                    Row(
                        Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Lock, null, Modifier.size(14.dp), tint = Ink)
                        Text(
                            uiText(R.string.ui_paywall),
                            color = Ink,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Text(
                displayed.title.removeSuffix(" - ${displayed.source}"),
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 29.sp,
                color = Ink,
                maxLines = 4
            )
            if (isSecureNewsUrl(displayed.imageUrl) && !imageFailed) AsyncImage(
                model = displayed.imageUrl,
                contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(9.dp)).background(LightSage)
                    .testTag("news_article_image")
                    .semantics { hideFromAccessibility() },
                onError = { imageFailed = true })
            if (displayed.summary.isNotBlank()) Text(
                displayed.summary,
                color = Muted,
                fontFamily = FontFamily.Serif,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                maxLines = 3,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.read_full_story),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowForward,
                    null,
                    Modifier.size(18.dp),
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * Google News and publisher redirects stay inside the reader; local files and app intents do not open.
 *
 * @param url HTTPS URL to validate, fetch, or open.
 * @return `true` if is news reader URL allowed, or `false` otherwise.
 */
internal fun isNewsReaderUrlAllowed(url: String): Boolean = isSecureNewsUrl(url)

/**
 * Show the publisher page in an in-app WebView; ads and subscription requirements remain controlled by the publisher. Publisher pages require JavaScript. Navigation remains HTTPS-only and the WebView exposes no native bridge or files.
 *
 * @param article Article supplied to [NewsArticleReader].
 * @param saved Whether to apply saved.
 * @param active Whether to apply active.
 * @param modifier Compose modifier applied to the root layout.
 * @param onBack Callback invoked when the user navigates back.
 * @param onBookmark Callback invoked when bookmark changes or occurs.
 */
@android.annotation.SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun NewsArticleReader(
    article: NewsArticle, saved: Boolean, active: Boolean,
    modifier: Modifier = Modifier, onBack: () -> Unit, onBookmark: () -> Unit
) {
    val uiText = rememberResourceText()
    val context = LocalContext.current
    val readerUrl = remember(article.link) {
        article.publisherUrl.takeIf(::isSecureNewsUrl)
            ?: NewsMetadataRepository(context.applicationContext).cached(article.link)?.publisherUrl?.takeIf(
                ::isSecureNewsUrl
            )
            ?: article.link
    }
    var browser by remember(article.link) { mutableStateOf<WebView?>(null) }
    var progress by remember(article.link) { mutableIntStateOf(0) }
    var failed by remember(article.link) { mutableStateOf(!isNewsReaderUrlAllowed(readerUrl)) }
    var currentUrl by remember(article.link) { mutableStateOf(readerUrl) }
    var publisherReached by remember(article.link) { mutableStateOf(false) }
    var textZoom by remember(article.link) { mutableIntStateOf(100) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val host = runCatching { URI(currentUrl).host }.getOrNull().orEmpty()
    val cachedMeta = remember(article.link) {
        NewsMetadataRepository(context.applicationContext).cached(article.link)
    }
    val readingTime = uiText(
        R.string.news_min_read,
        remember(article.title, article.summary, article.wordCount, cachedMeta?.wordCount) {
            estimateReadingMinutes(
                article.title,
                article.summary,
                article.wordCount ?: cachedMeta?.wordCount
            )
        }
    )
    val shareTitle = uiText(R.string.news_share_article)

    LaunchedEffect(article.link) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            NewsReadingHistoryStore(context.applicationContext).record(article)
        }
    }

    val backProgress = rememberOliveBack(active) {
        val view = browser
        if (view != null && view.canGoBack()) view.goBack() else onBack()
    }
    // Pauses the article browser when this reader is hidden or the app is paused.
    DisposableEffect(browser, active, lifecycle) {
        val view = browser
        /**
         * Pauses the WebView off-screen and resumes it only while this article is visible.
         */
        fun updateVisibility() {
            if (active && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) view?.onResume()
            else view?.onPause()
        }

        val observer = LifecycleEventObserver { _, _ -> updateVisibility() }
        lifecycle.addObserver(observer)
        updateVisibility()
        onDispose {
            lifecycle.removeObserver(observer)
            view?.onPause()
        }
    }

    Column(modifier.oliveBackPreview(backProgress)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp).testTag("news_reader_toolbar"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("news_reader_back")) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, uiText(R.string.back_to_stories))
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onBookmark, modifier = Modifier.testTag("news_reader_bookmark")) {
                Icon(
                    if (saved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    if (saved) uiText(R.string.a11y_remove_bookmark) else uiText(R.string.a11y_save_article),
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = {
                    textZoom = when (textZoom) {
                        100 -> 125
                        125 -> 150
                        else -> 100
                    }
                    browser?.settings?.textZoom = textZoom
                },
                enabled = browser != null || failed
            ) {
                Icon(Icons.Outlined.FormatSize, uiText(R.string.news_text_size), tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
            }
            IconButton(
                onClick = {
                    val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_SUBJECT, article.title)
                        putExtra(
                            android.content.Intent.EXTRA_TEXT,
                            "${article.title}\n\n${article.publisherUrl.ifBlank { article.link }}"
                        )
                    }
                    context.startActivity(android.content.Intent.createChooser(shareIntent, shareTitle))
                }
            ) {
                Icon(Icons.Outlined.Share, shareTitle, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { browser?.reload() }, enabled = browser != null && !failed) {
                Icon(Icons.Outlined.Refresh, uiText(R.string.a11y_refresh_article))
            }
        }
        Text(
            if (host.isNotBlank()) "$host · $readingTime" else readingTime,
            color = Muted, style = MaterialTheme.typography.labelSmall,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)
                .testTag("news_reader_host")
        )
        if (progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth().height(2.5.dp),
                color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                trackColor = PaleOlive
            )
        } else {
            HorizontalDivider()
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            key(article.link) {
                AndroidView(
                    modifier = Modifier.fillMaxSize().testTag("news_article_webview"),
                    factory = { context ->
                        WebView(context).apply {
                            // Required for interactive publisher articles. Remote scripts still carry XSS risk, so
                            // keep the warning visible; allow HTTPS only, with no native bridge or file/content access.
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            settings.safeBrowsingEnabled = true
                            settings.javaScriptCanOpenWindowsAutomatically = false
                            settings.setSupportMultipleWindows(false)
                            CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
                            webChromeClient = object : WebChromeClient() {
                                /**
                                 * Updates the loading bar as the publisher page loads.
                                 *
                                 * @param view View supplied to [onProgressChanged].
                                 * @param newProgress New progress supplied to [onProgressChanged].
                                 */
                                override fun onProgressChanged(view: WebView, newProgress: Int) {
                                    progress = newProgress
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                /**
                                 * Keeps HTTPS news links in the reader and blocks unsafe link types.
                                 *
                                 * @param view View supplied to [shouldOverrideUrlLoading].
                                 * @param request Request supplied to [shouldOverrideUrlLoading].
                                 * @return `true` if should override URL loading, or `false` otherwise.
                                 */
                                override fun shouldOverrideUrlLoading(
                                    view: WebView,
                                    request: WebResourceRequest
                                ): Boolean {
                                    val blocked = !isNewsReaderUrlAllowed(request.url.toString())
                                    if (blocked && request.isForMainFrame) failed = true
                                    return blocked
                                }

                                /**
                                 * Resets the reader state when a new publisher page starts loading.
                                 *
                                 * @param view View supplied to [onPageStarted].
                                 * @param url HTTPS URL to validate, fetch, or open.
                                 * @param favicon Optional favicon supplied to [onPageStarted].
                                 */
                                override fun onPageStarted(
                                    view: WebView,
                                    url: String,
                                    favicon: Bitmap?
                                ) {
                                    currentUrl = url
                                    failed = false
                                    progress = 0
                                }

                                /**
                                 * Records the final URL and completes the loading bar.
                                 *
                                 * @param view View supplied to [onPageFinished].
                                 * @param url HTTPS URL to validate, fetch, or open.
                                 */
                                override fun onPageFinished(view: WebView, url: String) {
                                    currentUrl = url
                                    progress = 100
                                }

                                /**
                                 * Clears only the Google News redirect from Back history.
                                 *
                                 * @param view View supplied to [doUpdateVisitedHistory].
                                 * @param url HTTPS URL to validate, fetch, or open.
                                 * @param isReload Whether is reload.
                                 */
                                override fun doUpdateVisitedHistory(
                                    view: WebView,
                                    url: String,
                                    isReload: Boolean
                                ) {
                                    val pageHost = runCatching { URI(url).host }.getOrNull()
                                    if (!publisherReached && pageHost != null && pageHost != "news.google.com") {
                                        // Skip the Google redirect only; direct publisher links keep normal history.
                                        if (runCatching { URI(article.link).host }.getOrNull() == "news.google.com") view.clearHistory()
                                        publisherReached = true
                                    }
                                    currentUrl = url
                                }

                                /**
                                 * Shows the reader error screen when the main page fails to load.
                                 *
                                 * @param view View supplied to [onReceivedError].
                                 * @param request Request supplied to [onReceivedError].
                                 * @param error Throwable or error message describing a failure.
                                 */
                                override fun onReceivedError(
                                    view: WebView,
                                    request: WebResourceRequest,
                                    error: WebResourceError
                                ) {
                                    if (request.isForMainFrame) {
                                        failed = true
                                        progress = 100
                                    }
                                }

                                /**
                                 * Treats a failed HTTP response for the main article as a reader error.
                                 *
                                 * @param view View supplied to [onReceivedHttpError].
                                 * @param request Request supplied to [onReceivedHttpError].
                                 * @param response Response supplied to [onReceivedHttpError].
                                 */
                                override fun onReceivedHttpError(
                                    view: WebView,
                                    request: WebResourceRequest,
                                    response: WebResourceResponse
                                ) {
                                    if (request.isForMainFrame) {
                                        failed = true
                                        progress = 100
                                    }
                                }

                                /**
                                 * Cancels invalid HTTPS certificates instead of opening an unsafe article.
                                 *
                                 * @param view View supplied to [onReceivedSslError].
                                 * @param handler Handler supplied to [onReceivedSslError].
                                 * @param error Throwable or error message describing a failure.
                                 */
                                override fun onReceivedSslError(
                                    view: WebView,
                                    handler: SslErrorHandler,
                                    error: SslError
                                ) {
                                    handler.cancel()
                                    failed = true
                                    progress = 100
                                }
                            }
                            setDownloadListener { _, _, _, _, _ -> failed = true }
                            browser = this
                            if (isNewsReaderUrlAllowed(readerUrl)) loadUrl(readerUrl)
                        }
                    },
                    update = { view ->
                        view.visibility = if (failed || progress < 100) View.INVISIBLE else View.VISIBLE
                        view.importantForAccessibility =
                            if (active && !failed && progress >= 100) View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
                            else View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                    },
                    onRelease = { view ->
                        view.stopLoading()
                        view.onPause()
                        view.removeAllViews()
                        view.destroy()
                        if (browser === view) browser = null
                    })
            }
            if (progress < 100 && !failed) LoadingSkeleton(
                SkeletonLayout.NewsArticle, Modifier.fillMaxWidth().padding(16.dp), rows = 1,
            )
            if (failed) Surface(
                Modifier.fillMaxSize(),
                color = Cream,
                contentColor = Ink,
            ) {
                Column(
                    Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val dark = LocalOliveDark.current
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ElevatedPaper),
                        border = BorderStroke(
                            1.dp,
                            if (dark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f) else SoftGray,
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                color = PaleOlive,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    uiText(R.string.news_offline_reader),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                article.title,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp * (textZoom / 100f),
                                lineHeight = 26.sp * (textZoom / 100f),
                                color = Ink
                            )
                            if (article.summary.isNotBlank()) {
                                Text(
                                    article.summary,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 15.sp * (textZoom / 100f),
                                    lineHeight = 22.sp * (textZoom / 100f),
                                    color = Ink
                                )
                            }
                        }
                    }
                    Text(
                        uiText(R.string.ui_this_article_could_not_be_loaded_check_your_connection_and_try_ag),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted
                    )
                    Button(
                        onClick = {
                            if (isNewsReaderUrlAllowed(readerUrl)) {
                                failed = false
                                progress = 0
                                browser?.loadUrl(readerUrl)
                            }
                        },
                        enabled = isNewsReaderUrlAllowed(readerUrl),
                        modifier = Modifier.testTag("news_reader_retry")
                    ) { Text(stringResource(R.string.retry)) }
                }
            }
        }
    }
}

/**
 * Renders the top headline in a featured hero layout with a high-visibility headline,
 * prominent thumbnail, topic badge, and reading time estimation.
 *
 * @param article The featured [NewsArticle] to render.
 * @param language User's current display language code.
 * @param saved Whether this article is currently bookmarked.
 * @param onOpen Callback invoked when the user taps the card to read the article.
 * @param onBookmark Callback invoked when the user toggles the bookmark status.
 * @param modifier Compose modifier applied to the card layout.
 */
@Composable
internal fun NewsHeroCard(
    article: NewsArticle,
    language: String,
    saved: Boolean,
    onOpen: () -> Unit,
    onBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiText = rememberResourceText()
    val context = LocalContext.current
    val metadata = remember(context) { NewsMetadataRepository(context.applicationContext) }
    var displayed by remember(article) { mutableStateOf(article) }
    var imageFailed by remember(displayed.imageUrl) { mutableStateOf(false) }

    LaunchedEffect(article.link) {
        metadata.cached(article.link, allowStale = true)?.let { displayed = it.applyTo(article) }
        displayed = metadata.load(article).applyTo(article)
    }

    val topic = newsTopicLabel(displayed.topic.ifBlank { fallbackNewsTopic(displayed.title) })
    val readingTime = uiText(
        R.string.news_min_read,
        remember(displayed.title, displayed.summary, displayed.wordCount) {
            estimateReadingMinutes(displayed)
        }
    )

    val dark = LocalOliveDark.current
    Card(
        onClick = onOpen,
        modifier = modifier
            .animateContentSize()
            .fillMaxWidth()
            .testTag("news_hero_card")
            .semantics(mergeDescendants = true) {},
        colors = CardDefaults.cardColors(containerColor = if (dark) MaterialTheme.colorScheme.surfaceContainer else Cream),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, if (dark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f) else SoftGray),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Star,
                            null,
                            modifier = Modifier.size(13.dp),
                            tint = Cream
                        )
                        Text(
                            text = uiText(R.string.news_top_story),
                            color = Cream,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = readingTime,
                        color = Muted,
                        style = MaterialTheme.typography.labelSmall
                    )
                    IconButton(
                        onClick = onBookmark,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            if (saved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            if (saved) uiText(R.string.a11y_remove_bookmark) else uiText(R.string.a11y_save_article),
                            tint = Ink
                        )
                    }
                }
            }

            Text(
                text = displayed.title.removeSuffix(" - ${displayed.source}"),
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                color = Ink,
                maxLines = 4,
                modifier = Modifier.semantics { heading() }
            )

            if (isSecureNewsUrl(displayed.imageUrl) && !imageFailed) {
                AsyncImage(
                    model = displayed.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LightSage)
                        .testTag("news_hero_image")
                        .semantics { hideFromAccessibility() },
                    onError = { imageFailed = true }
                )
            }

            if (displayed.summary.isNotBlank()) {
                Text(
                    text = displayed.summary,
                    color = Muted,
                    fontFamily = FontFamily.Serif,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    maxLines = 4
                )
            }

            HorizontalDivider(thickness = 1.dp, color = PaleOlive)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = PaleOlive,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = topic,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = Ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = displayed.source.ifBlank { uiText(R.string.ui_daily_digest) },
                        color = Ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.read_full_story),
                        color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowForward,
                        null,
                        Modifier.size(16.dp),
                        tint = androidx.compose.material3.MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
