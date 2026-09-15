import re

# 1. Update VideoPlayerScreen
with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    vps = f.read()

visibility_listener_old = """                    setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
                        isControllerVisible = visibility == View.VISIBLE
                        if (visibility == View.GONE) {
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = View.GONE
                        }
                    })"""

visibility_listener_new = """                    setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
                        isControllerVisible = visibility == View.VISIBLE
                        if (visibility == View.GONE) {
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = View.GONE
                        } else {
                            findViewById<View>(androidx.media3.ui.R.id.exo_bottom_bar)?.visibility = View.VISIBLE
                        }
                    })"""

vps = vps.replace(visibility_listener_old, visibility_listener_new)
with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(vps)

# 2. Update WebViewScreen
with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    wvs = f.read()

# Replace offline screen
offline_screen_old = r"""    if \(hasError\).*?    } else \{"""

offline_screen_new = """    if (hasError) {
        val jostFontFamily = androidx.compose.ui.text.font.FontFamily(
            androidx.compose.ui.text.font.Font(com.example.R.font.jost_bold, androidx.compose.ui.text.font.FontWeight.Bold)
        )
        Box(
            modifier = Modifier.fillMaxSize().background(Color(0xFF121212)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp).background(Color(0xFF1E1E1E), androidx.compose.foundation.shape.RoundedCornerShape(16.dp)).padding(32.dp)
            ) {
                Icon(
                    androidx.compose.material.icons.Icons.Default.Warning,
                    contentDescription = "Offline",
                    tint = RedPrimary,
                    modifier = Modifier.androidx.compose.foundation.layout.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "You're Offline", 
                    color = Color.White, 
                    fontFamily = jostFontFamily,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Check your connection and try again.", 
                    color = Color.LightGray, 
                    fontFamily = jostFontFamily,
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
                    modifier = Modifier.androidx.compose.foundation.layout.fillMaxWidth()
                ) {
                    Text("Retry Connection", color = Color.White, fontFamily = jostFontFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onOpenDownloads,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    modifier = Modifier.androidx.compose.foundation.layout.fillMaxWidth()
                ) {
                    Text("Open Downloads", color = Color.White, fontFamily = jostFontFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }
    } else {"""

wvs = re.sub(offline_screen_old, offline_screen_new, wvs, flags=re.DOTALL)

# Add imports for offline screen
if "import androidx.compose.ui.text.style.TextAlign" not in wvs:
    wvs = wvs.replace("import androidx.compose.material.icons.filled.Download", "import androidx.compose.material.icons.filled.Download\nimport androidx.compose.material.icons.filled.Warning\nimport androidx.compose.ui.text.style.TextAlign\nimport androidx.compose.foundation.layout.size\nimport androidx.compose.foundation.layout.fillMaxWidth")

# Replace Dialog UI
dialog_old = r"""    if \(downloadConfirmUrl != null\) \{.*?        \)    \}"""
dialog_new = """    if (downloadConfirmUrl != null) {
        val jostFontFamily = androidx.compose.ui.text.font.FontFamily(
            androidx.compose.ui.text.font.Font(com.example.R.font.jost_bold, androidx.compose.ui.text.font.FontWeight.Bold)
        )
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { downloadConfirmUrl = null },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
            title = { Text("Confirm Download", fontFamily = jostFontFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            text = { Text("Do you want to download ${downloadConfirmName}?", fontFamily = jostFontFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            confirmButton = {
                Button(onClick = {
                    val url = downloadConfirmUrl!!
                    val fileName = downloadConfirmName!!
                    downloadConfirmUrl = null
                    
                    val downloadManager = context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
                    val request = android.app.DownloadManager.Request(android.net.Uri.parse(url))
                        .setTitle(fileName)
                        .setDescription("Downloading file to secure app storage...")
                        .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setDestinationInExternalFilesDir(context, android.os.Environment.DIRECTORY_DOWNLOADS, fileName)
                    downloadManager.enqueue(request)
                    android.widget.Toast.makeText(context, "Download started: $fileName", android.widget.Toast.LENGTH_SHORT).show()
                }, colors = ButtonDefaults.buttonColors(containerColor = RedPrimary), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)) {
                    Text("Download", color = Color.White, fontFamily = jostFontFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { downloadConfirmUrl = null }, shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)) {
                    Text("Cancel", color = Color.Gray, fontFamily = jostFontFamily, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            },
            containerColor = Color(0xFF1E1E1E),
            titleContentColor = Color.White,
            textContentColor = Color.LightGray
        )
    }"""
wvs = re.sub(dialog_old, dialog_new, wvs, flags=re.DOTALL)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(wvs)
