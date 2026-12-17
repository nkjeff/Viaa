package com.nkjeff.viaa.browser

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.nkjeff.viaa.BuildConfig
import com.nkjeff.viaa.R

class BrowserActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private lateinit var addressInput: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var backButton: TextView
    private lateinit var forwardButton: TextView
    private lateinit var repository: BrowserRepository

    private var currentTitle: String = ""
    private var showingHomePage: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val nativeAbi = runCatching { NativeArchitecture.abi() }.getOrNull()
        if (!Build.SUPPORTED_ABIS.contains("arm64-v8a") || nativeAbi != "arm64-v8a") {
            Toast.makeText(this, R.string.unsupported_architecture, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        configureSystemBars()
        setContentView(R.layout.activity_browser)
        applyWindowInsets()

        repository = BrowserRepository(this)
        webView = findViewById(R.id.web_view)
        addressInput = findViewById(R.id.address_input)
        progressBar = findViewById(R.id.page_progress)
        backButton = findViewById(R.id.back_button)
        forwardButton = findViewById(R.id.forward_button)

        configureWebView()
        configureControls()
        configureBackHandling()

        val restored = savedInstanceState?.let { webView.restoreState(it) } != null
        if (restored) {
            showingHomePage = webView.url?.startsWith(HOME_BASE_URL) != false
            updateAddress(webView.url.orEmpty())
            updateNavigationButtons()
        } else {
            showHomePage()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::webView.isInitialized) webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.webChromeClient = null
            (webView.parent as? android.view.ViewGroup)?.removeView(webView)
            webView.destroy()
        }
        super.onDestroy()
    }

    private fun configureSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
    }

    private fun applyWindowInsets() {
        val root = findViewById<View>(R.id.root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    private fun configureWebView() {
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            builtInZoomControls = true
            displayZoomControls = false
            cacheMode = WebSettings.LOAD_DEFAULT
        }

        webView.webViewClient = BrowserWebViewClient(
            pageStartedCallback = { url ->
                showingHomePage = url.startsWith(HOME_BASE_URL)
                if (!showingHomePage) updateAddress(url)
                updateNavigationButtons()
            },
            pageFinishedCallback = { url ->
                showingHomePage = url.startsWith(HOME_BASE_URL)
                if (showingHomePage) {
                    addressInput.setText("")
                } else {
                    updateAddress(url)
                    currentTitle = webView.title.orEmpty().ifBlank { url }
                    repository.addVisit(currentTitle, url)
                }
                updateNavigationButtons()
            },
            mainFrameErrorCallback = {
                Toast.makeText(this, R.string.navigation_error, Toast.LENGTH_SHORT).show()
            },
        )

        webView.webChromeClient = BrowserChromeClient(
            progressCallback = { progress ->
                progressBar.progress = progress
                progressBar.visibility = if (progress in 1..99) View.VISIBLE else View.GONE
                updateNavigationButtons()
            },
            titleCallback = { title ->
                if (title.isNotBlank()) currentTitle = title
            },
        )
    }

    private fun configureControls() {
        findViewById<TextView>(R.id.go_button).setOnClickListener { loadAddress() }

        addressInput.setOnEditorActionListener { _, actionId, event ->
            val isGo = actionId == EditorInfo.IME_ACTION_GO ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            if (isGo) {
                loadAddress()
                true
            } else {
                false
            }
        }

        backButton.setOnClickListener {
            if (webView.canGoBack()) webView.goBack()
        }
        forwardButton.setOnClickListener {
            if (webView.canGoForward()) webView.goForward()
        }
        findViewById<TextView>(R.id.refresh_button).setOnClickListener {
            if (showingHomePage) showHomePage() else webView.reload()
        }
        findViewById<TextView>(R.id.home_button).setOnClickListener { showHomePage() }
        findViewById<TextView>(R.id.bookmarks_button).setOnClickListener { showBookmarks() }
        findViewById<TextView>(R.id.history_button).setOnClickListener { showHistory() }
    }

    private fun configureBackHandling() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    private fun loadAddress() {
        val target = BrowserUrlResolver.resolve(addressInput.text.toString())
        if (target == null) return
        webView.loadUrl(target)
        addressInput.clearFocus()
        hideKeyboard()
    }

    private fun showHomePage() {
        showingHomePage = true
        currentTitle = getString(R.string.app_name)
        addressInput.setText("")
        webView.loadDataWithBaseURL(
            HOME_BASE_URL,
            BrowserHomePage.html,
            "text/html",
            "UTF-8",
            null,
        )
        updateNavigationButtons()
    }

    private fun updateAddress(url: String) {
        if (url.startsWith(HOME_BASE_URL)) return
        addressInput.setText(url)
        addressInput.setSelection(addressInput.text.length)
    }

    private fun updateNavigationButtons() {
        if (!::webView.isInitialized) return
        backButton.isEnabled = webView.canGoBack()
        forwardButton.isEnabled = webView.canGoForward()
        backButton.alpha = if (backButton.isEnabled) 1f else 0.42f
        forwardButton.alpha = if (forwardButton.isEnabled) 1f else 0.42f
    }

    private fun showBookmarks() {
        val bookmarks = repository.getBookmarks()
        val labels = bookmarks.map { it.title }.toTypedArray()
        val currentUrl = webView.url.orEmpty().takeUnless { it.startsWith(HOME_BASE_URL) }.orEmpty()
        val isCurrentBookmarked = currentUrl.isNotBlank() && repository.isBookmarked(currentUrl)

        AlertDialog.Builder(this)
            .setTitle(R.string.bookmarks)
            .setItems(labels) { _, index -> webView.loadUrl(bookmarks[index].url) }
            .setPositiveButton(if (isCurrentBookmarked) R.string.remove_bookmark else R.string.add_bookmark) { _, _ ->
                if (currentUrl.isBlank()) return@setPositiveButton
                if (isCurrentBookmarked) {
                    repository.removeBookmark(currentUrl)
                    toast(R.string.bookmark_removed)
                } else {
                    repository.addBookmark(currentTitle, currentUrl)
                    toast(R.string.bookmark_added)
                }
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun showHistory() {
        val visits = repository.getHistory()
        val labels = visits.map { visit ->
            val title = visit.title.ifBlank { visit.url }
            "$title\n" + visit.url
        }.toTypedArray()

        val builder = AlertDialog.Builder(this)
            .setTitle(R.string.history)
            .setItems(labels) { _, index -> webView.loadUrl(visits[index].url) }
            .setNegativeButton(R.string.close, null)

        if (visits.isNotEmpty()) {
            builder.setPositiveButton(R.string.clear_history) { _, _ -> repository.clearHistory() }
        }
        builder.show()
    }

    private fun hideKeyboard() {
        val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(addressInput.windowToken, 0)
    }

    private fun toast(messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
    }

    private companion object {
        const val HOME_BASE_URL = "https://viaa.local/"
    }
}
