package com.nkjeff.viaa.browser

import android.content.Intent
import android.net.http.SslError
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

class BrowserWebViewClient(
    private val pageStartedCallback: (String) -> Unit,
    private val pageFinishedCallback: (String) -> Unit,
    private val mainFrameErrorCallback: () -> Unit,
) : WebViewClient() {

    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
        val uri = request.url
        val scheme = uri.scheme?.lowercase()
        if (scheme == "http" || scheme == "https") return false

        // Only hand off common user-facing schemes. Unknown schemes are blocked.
        if (scheme in setOf("mailto", "tel", "sms", "geo")) {
            return runCatching {
                view.context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                true
            }.getOrDefault(true)
        }
        return true
    }

    override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
        pageStartedCallback(url)
    }

    override fun onPageFinished(view: WebView, url: String) {
        pageFinishedCallback(url)
    }

    override fun onReceivedSslError(
        view: WebView,
        handler: SslErrorHandler,
        error: SslError,
    ) {
        // Never bypass certificate errors.
        handler.cancel()
    }

    override fun onReceivedError(
        view: WebView,
        request: WebResourceRequest,
        error: WebResourceError,
    ) {
        if (request.isForMainFrame) mainFrameErrorCallback()
    }
}

class BrowserChromeClient(
    private val progressCallback: (Int) -> Unit,
    private val titleCallback: (String) -> Unit,
) : WebChromeClient() {
    override fun onProgressChanged(view: WebView, newProgress: Int) {
        progressCallback(newProgress)
    }

    override fun onReceivedTitle(view: WebView, title: String?) {
        titleCallback(title.orEmpty())
    }
}
