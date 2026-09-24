package com.example

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.MyApplicationTheme

enum class Screen { Web, Video, Downloads }

class MainActivity : ComponentActivity() {
    private var onNewVideoUrlCallback: ((String) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppDownloadManager.init(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK)
        )
        
        var initialVideoUrl: String? = null
        if (intent?.action == Intent.ACTION_VIEW) {
            initialVideoUrl = intent.dataString
        }

        // Immediately lock orientation on mobile before composing first frame
        if (isMobileDevice(this)) {
            if (initialVideoUrl != null) {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }

        setContent {
            MyApplicationTheme {
                val context = LocalContext.current
                val activity = context as? ComponentActivity
                val isMobile = remember { isMobileDevice(context) }

                var currentScreen by remember { mutableStateOf(if (initialVideoUrl != null) Screen.Video else Screen.Web) }
                var videoUrl by remember { mutableStateOf(initialVideoUrl) }

                DisposableEffect(Unit) {
                    onNewVideoUrlCallback = { url ->
                        videoUrl = url
                        currentScreen = Screen.Video
                    }
                    onDispose {
                        onNewVideoUrlCallback = null
                    }
                }

                LaunchedEffect(currentScreen, isMobile) {
                    activity?.let { act ->
                        if (currentScreen == Screen.Video) {
                            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        } else {
                            if (isMobile) {
                                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                            } else {
                                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                            }
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                    // Always keep WebView in composition to prevent reloading,
                    // with status bar and navigation bar padding so physical buttons rest on solid background
                    Box(modifier = Modifier.statusBarsPadding().navigationBarsPadding().fillMaxSize()) {
                        WebViewScreen(
                            isVisible = currentScreen == Screen.Web,
                            onPlayVideo = { url ->
                                videoUrl = url
                                currentScreen = Screen.Video
                            },
                            onOpenDownloads = {
                                currentScreen = Screen.Downloads
                            }
                        )
                    }

                    // Overlay Video Player with fast, smooth fade
                    androidx.compose.animation.AnimatedVisibility(
                        visible = currentScreen == Screen.Video,
                        enter = androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(200)),
                        exit = androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(200))
                    ) {
                        BackHandler {
                            currentScreen = Screen.Web
                            videoUrl = null
                        }
                        videoUrl?.let { url ->
                            VideoPlayerScreen(videoUrl = url) {
                                currentScreen = Screen.Web
                                videoUrl = null
                            }
                        }
                    }

                    // Overlay Downloads Screen
                    androidx.compose.animation.AnimatedVisibility(
                        visible = currentScreen == Screen.Downloads,
                        enter = androidx.compose.animation.slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = androidx.compose.animation.core.tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) + androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(250)),
                        exit = androidx.compose.animation.slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = androidx.compose.animation.core.tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) + androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(250))
                    ) {
                        BackHandler {
                            currentScreen = Screen.Web
                        }
                        DownloadsScreen(
                            onPlayVideo = { url ->
                                videoUrl = url
                                currentScreen = Screen.Video
                            },
                            onBack = {
                                currentScreen = Screen.Web
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_VIEW) {
            intent.dataString?.let { url ->
                onNewVideoUrlCallback?.invoke(url)
            }
        }
    }
}

