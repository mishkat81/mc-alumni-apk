package com.mcalumni.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private val FILE_CHOOSER_REQUEST = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        setContentView(webView)

        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.allowFileAccess = true
        settings.allowContentAccess = true
        settings.allowFileAccessFromFileURLs = true
        settings.allowUniversalAccessFromFileURLs = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        settings.mediaPlaybackRequiresUserGesture = false

        webView.webViewClient = WebViewClient()

        // ছবি আপলোডের জন্য - এটাই আসল ফিক্স
        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                this@MainActivity.filePathCallback?.onReceiveValue(null)
                this@MainActivity.filePathCallback = filePathCallback
                val intent = Intent(Intent.ACTION_GET_CONTENT)
                intent.addCategory(Intent.CATEGORY_OPENABLE)
                intent.type = "image/*"
                startActivityForResult(Intent.createChooser(intent, "ছবি বাছুন"), FILE_CHOOSER_REQUEST)
                return true
            }
        }

        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_CHOOSER_REQUEST) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                val uri = data.data
                if (uri != null) {
                    filePathCallback?.onReceiveValue(arrayOf(uri))
                } else {
                    filePathCallback?.onReceiveValue(null)
                }
            } else {
                filePathCallback?.onReceiveValue(null)
            }
            filePathCallback = null
        }
    }

       // Back বাটন - ওয়ার্নিং সহ বন্ধ হবে, মিনিমাইজ হবে না
    override fun onBackPressed() {
        webView.evaluateJavascript(
            "(function(){ " +
            "var m=document.getElementById('zoomModal'); " +
            "if(m && m.classList.contains('open')){ m.classList.remove('open'); return 'closed'; } " +
            "var home=document.getElementById('home'); " +
            "if(home && !home.classList.contains('active')){ return 'nothome'; } " +
            "return 'home'; })();"
        ) { result ->
            when (result) {
                "\"closed\"" -> {
                    // গ্যালারির ছবি বন্ধ হলো, অ্যাপ বন্ধ হবে না
                }
                "\"nothome\"" -> {
                    // হোমে নাই, তাই হোমে ফিরে যাবে
                    webView.evaluateJavascript("show('home');", null)
                }
                else -> {
                    // হোমে আছে, তাই ওয়ার্নিং দেখাবে
                    androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("MC Alumni")
                        .setMessage("আপনি কি অ্যাপ থেকে বের হতে চান?")
                        .setPositiveButton("হ্যাঁ, বের হবো") { _, _ ->
                            finishAffinity()
                        }
                        .setNegativeButton("না, থাকবো", null)
                        .setCancelable(false)
                        .show()
                }
            }
        }
    }
}
