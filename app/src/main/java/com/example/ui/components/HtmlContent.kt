package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.domain.HtmlContent
import com.example.ui.theme.YahidaTheme

private const val LOCAL_MATERI_BASE_URL = "https://yahida.local/materi"

private fun Color.toCssHex(): String = String.format("#%06X", 0xFFFFFF and this.toArgb())

/**
 * Menampilkan isi materi.
 * - Jika berisi tag HTML (snippet maupun dokumen HTML5 lengkap dengan CSS) -> dirender di WebView aman.
 * - Jika teks biasa -> ditampilkan sebagai teks biasa.
 */
@Composable
fun MateriBodyContent(
    body: String,
    modifier: Modifier = Modifier,
    fillHeight: Boolean = false,
    enableZoom: Boolean = false,
    clipFullDocument: Boolean = true
) {
    if (HtmlContent.looksLikeHtml(body)) {
        val isFullDoc = remember(body) { HtmlContent.isFullHtmlDocument(body) }
        val baseModifier = if (fillHeight) modifier.fillMaxSize() else modifier.fillMaxWidth()
        HtmlContentView(
            html = body,
            fillHeight = fillHeight,
            enableZoom = enableZoom,
            modifier = if (isFullDoc && clipFullDocument && !fillHeight) {
                baseModifier.clip(RoundedCornerShape(14.dp))
            } else {
                baseModifier
            }
        )
    } else {
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = modifier
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HtmlContentView(
    html: String,
    modifier: Modifier = Modifier,
    fillHeight: Boolean = false,
    enableZoom: Boolean = false
) {
    val yColors = YahidaTheme.colors
    val textHex = MaterialTheme.colorScheme.onSurface.toCssHex()
    val mutedHex = yColors.muted.toCssHex()
    val linkHex = (if (yColors.isDark) yColors.goldLight else yColors.goldInk).toCssHex()
    val lineHex = yColors.line.toCssHex()

    val document = remember(html, textHex, mutedHex, linkHex, lineHex) {
        HtmlContent.buildDocument(
            bodyHtml = html,
            textColor = textHex,
            mutedColor = mutedHex,
            linkColor = linkHex,
            lineColor = lineHex
        )
    }

    AndroidView(
        modifier = if (fillHeight) modifier.fillMaxSize() else modifier.fillMaxWidth(),
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    if (fillHeight) ViewGroup.LayoutParams.MATCH_PARENT else ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                isVerticalScrollBarEnabled = fillHeight
                isHorizontalScrollBarEnabled = false
                overScrollMode = if (fillHeight) View.OVER_SCROLL_IF_CONTENT_SCROLLS else View.OVER_SCROLL_NEVER
                settings.apply {
                    // Isi materi tidak boleh menjalankan skrip apa pun.
                    javaScriptEnabled = false
                    domStorageEnabled = false
                    allowFileAccess = false
                    allowContentAccess = false
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    setSupportZoom(enableZoom)
                    builtInZoomControls = enableZoom
                    displayZoomControls = false
                    textZoom = 100
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                }
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        if (!fillHeight) {
                            view?.post { view.requestLayout() }
                        }
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val target = request?.url ?: return true
                        val scheme = target.scheme?.lowercase().orEmpty()
                        // Izinkan navigasi anchor (#section) internal di dalam dokumen HTML materi.
                        if (target.host == "yahida.local" || scheme == "about" || target.toString().startsWith("#")) {
                            return false
                        }
                        if (scheme == "http" || scheme == "https" || scheme == "mailto" || scheme == "tel") {
                            runCatching {
                                ctx.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(target.toString()))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                        return true
                    }
                }
            }
        },
        update = { webView ->
            if (webView.tag != document) {
                webView.tag = document
                webView.loadDataWithBaseURL(
                    LOCAL_MATERI_BASE_URL,
                    document,
                    "text/html",
                    "utf-8",
                    LOCAL_MATERI_BASE_URL
                )
            }
        },
        onRelease = { webView ->
            webView.stopLoading()
            webView.destroy()
        }
    )
}
