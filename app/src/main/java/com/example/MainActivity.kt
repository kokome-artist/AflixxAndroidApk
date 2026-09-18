package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.MyApplicationTheme

enum class Screen { Web, Video, Downloads }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppDownloadManager.init(applicationContext)
        enableEdgeToEdge()
        
        var initialVideoUrl: String? = null
        if (intent?.action == Intent.ACTION_VIEW) {
            initialVideoUrl = intent.dataString
        }

        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf(if (initialVideoUrl != null) Screen.Video else Screen.Web) }
                var videoUrl by remember { mutableStateOf(initialVideoUrl) }

                Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                    // Always keep WebView in composition to prevent reloading,
                    // but it will be visually underneath the other screens when they are active.
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Black
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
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
                    }

                    // Overlay Video Player
                    androidx.compose.animation.AnimatedVisibility(
                        visible = currentScreen == Screen.Video,
                        enter = androidx.compose.animation.slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = androidx.compose.animation.core.tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) + androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(250)),
                        exit = androidx.compose.animation.slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = androidx.compose.animation.core.tween(250, easing = androidx.compose.animation.core.FastOutSlowInEasing)
                        ) + androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(250))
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
}

