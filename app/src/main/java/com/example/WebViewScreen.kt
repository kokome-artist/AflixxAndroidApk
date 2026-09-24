package com.example

import android.content.Intent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.filled.Warning
import com.example.ui.theme.RedPrimary
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.CloudOff
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

private val BLOCKED_TRACKER_HOSTS = listOf(
    "google-analytics.com",
    "googletagmanager.com",
    "doubleclick.net",
    "googlesyndication.com",
    "adservice.google.com",
    "facebook.net",
    "clarity.ms",
    "scorecardresearch.com",
    "quantserve.com",
    "adroll.com",
    "criteo.com",
    "outbrain.com",
    "taboola.com",
    "moatads.com",
    "popads.net",
    "propellerads.com",
    "adnxs.com",
    "rubiconproject.com",
    "openx.net",
    "pubmatic.com"
)

@Composable
fun WebViewScreen(isVisible: Boolean, onPlayVideo: (String) -> Unit, onOpenDownloads: () -> Unit) {
    val context = LocalContext.current
    var isOffline by remember { mutableStateOf(false) }
    
    // Sector 1: Smart web cache maintenance
    LaunchedEffect(Unit) {
        WebCacheManager.performSmartCleanup(context)
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    DisposableEffect(lifecycleOwner, isVisible) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (isVisible) {
                when (event) {
                    androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> {
                        webViewRef?.onPause()
                    }
                    androidx.lifecycle.Lifecycle.Event.ON_RESUME -> {
                        webViewRef?.onResume()
                    }
                    else -> {}
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(context) {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val isInitiallyConnected = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            val nw = connectivityManager.activeNetwork
            if (nw == null) false else {
                val actNw = connectivityManager.getNetworkCapabilities(nw)
                actNw != null && (actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) || actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
            }
        } else {
            connectivityManager.activeNetworkInfo?.isConnected ?: false
        }
        isOffline = !isInitiallyConnected

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { isOffline = false }
            override fun onLost(network: Network) { isOffline = true }
        }
        val request = NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build()
        connectivityManager.registerNetworkCallback(request, callback)
        onDispose { connectivityManager.unregisterNetworkCallback(callback) }
    }
    val coroutineScope = rememberCoroutineScope()
    var hasError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var canGoBack by remember { mutableStateOf(false) }
    var downloadConfirmUrl by remember { mutableStateOf<String?>(null) }
    
    var downloadConfirmName by remember { mutableStateOf<String?>(null) }
    var downloadConfirmSize by remember { mutableStateOf<Long?>(null) }

    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    BackHandler(enabled = isVisible) {
        if (canGoBack && webViewRef?.canGoBack() == true) {
            webViewRef?.goBack()
        } else {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastBackPressTime < 2000) {
                (context as? android.app.Activity)?.finish()
            } else {
                lastBackPressTime = currentTime
                android.widget.Toast.makeText(context, "Press back again to exit", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (hasError) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp).background(Color.Black, androidx.compose.foundation.shape.RoundedCornerShape(16.dp)).padding(32.dp)
            ) {
                Icon(
                    androidx.compose.material.icons.Icons.Default.Warning,
                    contentDescription = "Offline",
                    tint = RedPrimary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "You're Offline", 
                    color = Color.White,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Check your connection and try again.", 
                    color = Color.LightGray,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = androidx.compose.ui.unit.TextUnit(14f, androidx.compose.ui.unit.TextUnitType.Sp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(32.dp))
                
                Button(
                    onClick = {
                        hasError = false
                        isLoading = true
                        webViewRef?.reload()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Retry Connection", color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onOpenDownloads,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open Downloads", color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                update = { view -> 
                    view.visibility = if (isVisible) android.view.View.VISIBLE else android.view.View.GONE
                    if (isVisible) {
                        view.onResume()
                    } else {
                        view.onPause()
                    }
                },
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        isVerticalScrollBarEnabled = false
                        isHorizontalScrollBarEnabled = false
                        overScrollMode = android.view.View.OVER_SCROLL_NEVER
                        isNestedScrollingEnabled = false
                        layoutParams = android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        webViewRef = this

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            useWideViewPort = true
                            loadWithOverviewMode = false // Set to false to avoid desktop-to-mobile viewport bounce on resume
                            cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                            mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            mediaPlaybackRequiresUserGesture = false
                            userAgentString = "Mozilla/5.0 (Linux; Android 13; Pixel 7 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Mobile Safari/537.36 AflixxApp/1.0"
                            setSupportZoom(false)
                            builtInZoomControls = false
                            displayZoomControls = false
                            allowFileAccess = false
                            allowContentAccess = false
                            offscreenPreRaster = true
                            textZoom = 100 // Prevent system accessibility font scaling from distorting web viewports
                            layoutAlgorithm = android.webkit.WebSettings.LayoutAlgorithm.NORMAL
                            @Suppress("DEPRECATION")
                            setRenderPriority(android.webkit.WebSettings.RenderPriority.HIGH)
                        }
                        setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)

                        val cookieManager = android.webkit.CookieManager.getInstance()
                        cookieManager.setAcceptCookie(true)
                        cookieManager.setAcceptThirdPartyCookies(this, true)

                        addJavascriptInterface(object : Any() {
                            @android.webkit.JavascriptInterface
                            fun isApp(): Boolean = true

                            @android.webkit.JavascriptInterface
                            fun hasDownloads(): Boolean = true

                            @android.webkit.JavascriptInterface
                            fun openDownloads() {
                                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                                    onOpenDownloads()
                                }
                            }
                        }, "AndroidApp")

                        webChromeClient = android.webkit.WebChromeClient()

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                canGoBack = view?.canGoBack() == true
                                // Smooth native momentum scrolling without interfering with site viewport touch-actions
                                view?.evaluateJavascript(
                                    """
                                    (function() {
                                        if (!document.getElementById('aflixx-fast-style')) {
                                            var s = document.createElement('style');
                                            s.id = 'aflixx-fast-style';
                                            s.textContent = 'html, body { -webkit-tap-highlight-color: transparent !important; }';
                                            document.head.appendChild(s);
                                        }
                                    })();
                                    """.trimIndent(),
                                    null
                                )
                            }

                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val host = request?.url?.host?.lowercase() ?: return super.shouldInterceptRequest(view, request)
                                if (BLOCKED_TRACKER_HOSTS.any { host.contains(it) }) {
                                    return WebResourceResponse(
                                        "text/plain",
                                        "UTF-8",
                                        200,
                                        "OK",
                                        emptyMap(),
                                        ByteArrayInputStream(ByteArray(0))
                                    )
                                }
                                return super.shouldInterceptRequest(view, request)
                            }
                            
                            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                                super.doUpdateVisitedHistory(view, url, isReload)
                                canGoBack = view?.canGoBack() == true
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    val errorCode = error?.errorCode ?: 0
                                    // Don't show offline screen for unsupported schemes (like intent://)
                                    if (errorCode != android.webkit.WebViewClient.ERROR_UNSUPPORTED_SCHEME) {
                                        hasError = true
                                    }
                                }
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val url = request?.url?.toString() ?: return false
                                
                                // Intercept Downloads navigation from site
                                if (url.endsWith("/downloads") || url.startsWith("app://downloads")) {
                                    onOpenDownloads()
                                    return true
                                }
                                
                                // 1. Download Links (HTTP/HTTPS) -> Internal Downloader
                                if ((url.startsWith("http://") || url.startsWith("https://")) && (url.contains("/dl/") || url.endsWith(".srt") || url.endsWith(".zip") || url.endsWith(".vtt"))) {
                                    android.widget.Toast.makeText(context, "Resolving download...", android.widget.Toast.LENGTH_SHORT).show()
                                    coroutineScope.launch(Dispatchers.IO) {
                                        try {
                                            val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                                            connection.requestMethod = "HEAD"
                                            connection.instanceFollowRedirects = true
                                            connection.connect()

                                            var fileName = ""
                                            val disposition = connection.getHeaderField("Content-Disposition")
                                            if (disposition != null && disposition.contains("filename=")) {
                                                val matcher = java.util.regex.Pattern.compile("filename=\"?(.*?)\"?($|;)").matcher(disposition)
                                                if (matcher.find()) {
                                                    fileName = matcher.group(1) ?: ""
                                                }
                                            }

                                            if (fileName.isEmpty()) {
                                                val pathPath = java.net.URL(url).path
                                                fileName = android.webkit.URLUtil.guessFileName(url, disposition, "video/mp4")
                                                if (fileName.startsWith("dl_")) fileName = fileName.replace("dl_", "") // cleanup generic names if any
                                            }
                                            
                                            // Make sure we have a proper extension, but respect known ones
                                            if (!fileName.contains(".")) {
                                                if (url.endsWith(".srt")) fileName += ".srt"
                                                else if (url.endsWith(".zip")) fileName += ".zip"
                                                else if (url.endsWith(".vtt")) fileName += ".vtt"
                                                else fileName += ".mp4"
                                            }
                                            
                                            // Sanitize for file system
                                            fileName = fileName.replace("[\\\\/:*?\"<>|]".toRegex(), "_")
                                            val extension = fileName.substringAfterLast(".", "")
                                            val formattedTitle = formatVideoTitle(fileName)
                                            val finalFileName = if (extension.isNotEmpty()) "$formattedTitle.$extension" else formattedTitle

                                            withContext(Dispatchers.Main) {
                                                downloadConfirmUrl = url
                                                downloadConfirmName = finalFileName
                                                downloadConfirmSize = connection.getHeaderField("Content-Length")?.toLongOrNull() ?: 0L
                                            }
                                        } catch (e: Exception) {
                                            withContext(Dispatchers.Main) {
                                                android.widget.Toast.makeText(context, "Failed to resolve download", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                    return true
                                }

                                // 2. Video Player Intents
                                if (url.startsWith("intent://")) {
                                    try {
                                        // Handle raw substitute intents
                                        val directHttpsUrl = url.replaceFirst("intent://", "https://")
                                        
                                        // If replacing makes it match our media criteria, it was a raw substitution hack meant for the player
                                        if (directHttpsUrl.contains("trycloudflare.com/dl/") || directHttpsUrl.endsWith(".mp4") || directHttpsUrl.endsWith(".mkv") || directHttpsUrl.endsWith(".m3u8")) {
                                            onPlayVideo(directHttpsUrl)
                                            return true
                                        }

                                        val parsedIntent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                                        val dataUrl = parsedIntent.dataString
                                        val fallbackUrl = parsedIntent.getStringExtra("browser_fallback_url")

                                        // If the intent contains an HTTP/HTTPS stream link, play it natively
                                        if (dataUrl != null && (dataUrl.startsWith("http://") || dataUrl.startsWith("https://"))) {
                                            onPlayVideo(dataUrl)
                                            return true
                                        }
                                        
                                        // Try to launch external intent
                                        try {
                                            context.startActivity(parsedIntent)
                                            return true
                                        } catch (e: Exception) {
                                            if (fallbackUrl != null) {
                                                view?.loadUrl(fallbackUrl)
                                                return true
                                            }
                                        }
                                        return true
                                    } catch (e: Exception) {
                                        return false
                                    }
                                }
                                
                                // 3. Backward compatibility for legacy raw stream URLs
                                if (url.startsWith("aflixx://") || url.endsWith(".m3u8") || url.endsWith(".mp4") || url.endsWith(".mkv")) {
                                    onPlayVideo(url)
                                    return true
                                }

                                // 4. Standard External links
                                val uri = Uri.parse(url)
                                val host = uri.host
                                if (host != null && host.contains("omg10.com")) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, uri)
                                        context.startActivity(intent)
                                        return true
                                    } catch (e: Exception) {
                                        return false
                                    }
                                } else if (host != null && !host.contains("aflixx.vercel.app")) {
                                    // Direct link - trigger download resolver directly
                                    android.widget.Toast.makeText(context, "Resolving download...", android.widget.Toast.LENGTH_SHORT).show()
                                    coroutineScope.launch(Dispatchers.IO) {
                                        try {
                                            val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                                            connection.requestMethod = "HEAD"
                                            connection.instanceFollowRedirects = true
                                            connection.connect()
                                            var fileName = ""
                                            val disposition = connection.getHeaderField("Content-Disposition")
                                            if (disposition != null && disposition.contains("filename=")) {
                                                val matcher = java.util.regex.Pattern.compile("filename=\"?(.*?)\"?($|;)").matcher(disposition)
                                                if (matcher.find()) {
                                                    fileName = matcher.group(1) ?: ""
                                                }
                                            }
                                            if (fileName.isEmpty()) {
                                                val pathPath = java.net.URL(url).path
                                                fileName = android.webkit.URLUtil.guessFileName(url, disposition, "video/mp4")
                                                if (fileName.startsWith("dl_")) fileName = fileName.replace("dl_", "") // cleanup generic names if any
                                            }
                                            
                                            // Make sure we have a proper extension, but respect known ones
                                            if (!fileName.contains(".")) {
                                                if (url.endsWith(".srt")) fileName += ".srt"
                                                else if (url.endsWith(".zip")) fileName += ".zip"
                                                else if (url.endsWith(".vtt")) fileName += ".vtt"
                                                else fileName += ".mp4"
                                            }
                                            
                                            fileName = fileName.replace("[\\/:*?\"<>|]".toRegex(), "_")
                                            val formattedTitle = formatVideoTitle(fileName)
                                            val extension = fileName.substringAfterLast(".", "")
                                            val finalFileName = if (extension.isNotEmpty() && !formattedTitle.endsWith(extension)) "$formattedTitle.$extension" else formattedTitle
                                            withContext(Dispatchers.Main) {
                                                downloadConfirmUrl = url
                                                downloadConfirmName = finalFileName
                                                downloadConfirmSize = connection.getHeaderField("Content-Length")?.toLongOrNull() ?: 0L
                                            }
                                        } catch (e: Exception) {
                                            withContext(Dispatchers.Main) {
                                                downloadConfirmUrl = url
                                                downloadConfirmName = "downloaded_file.mp4"
                                            }
                                        }
                                    }
                                    return true
                                }
                                return false
                            }
                        }
                        loadUrl("https://aflixx.vercel.app")
                    }
                }
            )

            if (isLoading) {
                CircularProgressIndicator(
                    color = RedPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            

        }


    if (downloadConfirmUrl != null) {
        val sizeText = downloadConfirmSize?.let {
            if (it > 0) {
                val mb = it / (1024.0 * 1024.0)
                String.format(" (%.2f MB)", mb)
            } else ""
        } ?: ""
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { downloadConfirmUrl = null },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
            title = { Text("Confirm Download", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            text = { Text("Do you want to download ${downloadConfirmName}?$sizeText", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            confirmButton = {
                Button(onClick = {
                    val url = downloadConfirmUrl!!
                    val fileName = downloadConfirmName!!
                    val fileSize = downloadConfirmSize ?: 0L
                    downloadConfirmUrl = null
                    
                    AppDownloadManager.enqueueDownload(context, url, fileName, fileSize)
                    android.widget.Toast.makeText(context, "Download started: $fileName", android.widget.Toast.LENGTH_SHORT).show()
                }, colors = ButtonDefaults.buttonColors(containerColor = RedPrimary), shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)) {
                    Text("Download", color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { downloadConfirmUrl = null }, shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)) {
                    Text("Cancel", color = Color.Gray, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            },
            containerColor = Color.Black,
            titleContentColor = Color.White,
            textContentColor = Color.LightGray
        )
    }
}
}
