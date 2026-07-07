package com.kanalkutusu.app

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private var proxyServer: ProxyServer? = null
    private var port: Int = 8080

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideSystemUi()

        // Start local proxy server. It serves the app's UI and relays every
        // request to the user's Xtream server natively, so browser CORS
        // restrictions never apply.
        port = startProxyOnFreePort()

        webView = WebView(this)
        setContentView(webView)

        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true

        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        webView.loadUrl("http://127.0.0.1:$port/")
    }

    private fun hideSystemUi() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        )
    }

    private fun startProxyOnFreePort(): Int {
        var attempt = 8080
        var lastError: Exception? = null
        repeat(20) {
            try {
                val server = ProxyServer(attempt, assets)
                server.start()
                proxyServer = server
                return attempt
            } catch (e: Exception) {
                lastError = e
                attempt++
            }
        }
        throw RuntimeException("Yerel sunucu başlatılamadı", lastError)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Forward TV remote back button as an Escape key inside the web app
        // so it can return from the player to the channel list.
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            webView.evaluateJavascript(
                "window.dispatchEvent(new KeyboardEvent('keydown',{key:'Escape'}));", null
            )
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        proxyServer?.stop()
        super.onDestroy()
    }
}
