package com.cinemo.app

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity

class VixsrcPlayerActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var originalSystemUi = 0

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        originalSystemUi = window.decorView.systemUiVisibility
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )

        val id = intent.getIntExtra(EXTRA_ID, 0)
        val type = intent.getStringExtra(EXTRA_TYPE) ?: "movie"
        val season = intent.getIntExtra(EXTRA_SEASON, 1).coerceAtLeast(1)
        val episode = intent.getIntExtra(EXTRA_EPISODE, 1).coerceAtLeast(1)
        if (id <= 0) {
            finish()
            return
        }

        val playerUrl = if (type == "movie") {
            "https://vixsrc.to/movie/$id"
        } else {
            "https://vixsrc.to/tv/$id/$season/$episode"
        }

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.allowContentAccess = true
            settings.loadsImagesAutomatically = true
            settings.setSupportMultipleWindows(false)
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val host = request?.url?.host.orEmpty()
                    return !(host == "vixsrc.to" || host.endsWith(".vixsrc.to"))
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    if (view == null) return
                    if (customView != null) {
                        callback?.onCustomViewHidden()
                        return
                    }
                    customView = view
                    customViewCallback = callback
                    (window.decorView as ViewGroup).addView(
                        view,
                        ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                    )
                    this@VixsrcPlayerActivity.window.decorView.systemUiVisibility = (
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        )
                }

                override fun onHideCustomView() {
                    val view = customView ?: return
                    (window.decorView as ViewGroup).removeView(view)
                    customView = null
                    customViewCallback?.onCustomViewHidden()
                    customViewCallback = null
                    window.decorView.systemUiVisibility = originalSystemUi
                }
            }
        }
        setContentView(webView)
        webView.loadUrl(playerUrl)
    }

    override fun onBackPressed() {
        if (customView != null) {
            webChromeClientHideFullscreen()
        } else if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    private fun webChromeClientHideFullscreen() {
        val view = customView ?: return
        (window.decorView as ViewGroup).removeView(view)
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        window.decorView.systemUiVisibility = originalSystemUi
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_ID = "com.cinemo.app.VIXSRC_ID"
        const val EXTRA_TYPE = "com.cinemo.app.VIXSRC_TYPE"
        const val EXTRA_SEASON = "com.cinemo.app.VIXSRC_SEASON"
        const val EXTRA_EPISODE = "com.cinemo.app.VIXSRC_EPISODE"
    }
}
