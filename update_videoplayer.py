import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    vps = f.read()

# 1. Add resizeModeState
vps = vps.replace('var isControllerVisible by remember { mutableStateOf(true) }', 
    'var isControllerVisible by remember { mutableStateOf(true) }\n    var resizeModeState by remember { mutableStateOf(androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT) }')

# 2. Add update block to AndroidView
old_android_view = """        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {"""

new_android_view = """        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.let { bottomBar ->
                        val gd = android.graphics.drawable.GradientDrawable(
                            android.graphics.drawable.GradientDrawable.Orientation.BOTTOM_TOP,
                            intArrayOf(0xCC000000.toInt(), 0x00000000)
                        )
                        bottomBar.background = gd
                    }"""

vps = vps.replace(old_android_view, new_android_view)

# Add update to AndroidView
old_android_view_end = """            }
        )
        
        androidx.compose.animation.AnimatedVisibility("""

new_android_view_end = """            },
            update = { playerView ->
                playerView.resizeMode = resizeModeState
            }
        )
        
        androidx.compose.animation.AnimatedVisibility(
            visible = isControllerVisible,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color(0xAA000000), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = formatVideoTitle(videoUrl.substringAfterLast("/")),
                    color = Color.White,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                IconButton(onClick = {
                    resizeModeState = when (resizeModeState) {
                        androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL
                        else -> androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                }) {
                    Icon(androidx.compose.material.icons.Icons.Default.AspectRatio, contentDescription = "Aspect Ratio", tint = Color.White)
                }
            }
        }
        
        androidx.compose.animation.AnimatedVisibility("""

vps = vps.replace(old_android_view_end, new_android_view_end)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(vps)

