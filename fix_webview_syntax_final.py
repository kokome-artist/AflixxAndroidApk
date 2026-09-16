import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# Just put ALL imports at the top
imports = [
    "android.content.Intent",
    "android.content.Context",
    "android.graphics.Bitmap",
    "android.net.Uri",
    "android.webkit.WebResourceError",
    "android.webkit.WebResourceRequest",
    "android.webkit.WebView",
    "android.webkit.WebViewClient",
    "androidx.activity.compose.BackHandler",
    "androidx.compose.foundation.background",
    "androidx.compose.foundation.layout.Box",
    "androidx.compose.foundation.layout.Column",
    "androidx.compose.foundation.layout.Spacer",
    "androidx.compose.foundation.layout.fillMaxSize",
    "androidx.compose.foundation.layout.height",
    "androidx.compose.foundation.layout.padding",
    "androidx.compose.foundation.layout.size",
    "androidx.compose.material3.Button",
    "androidx.compose.material3.ButtonDefaults",
    "androidx.compose.material3.CircularProgressIndicator",
    "androidx.compose.material3.Text",
    "androidx.compose.material3.FloatingActionButton",
    "androidx.compose.material3.Icon",
    "androidx.compose.material3.MaterialTheme",
    "androidx.compose.material.icons.Icons",
    "androidx.compose.material.icons.filled.Download",
    "androidx.compose.material.icons.filled.CloudOff",
    "android.net.ConnectivityManager",
    "android.net.Network",
    "android.net.NetworkCapabilities",
    "android.net.NetworkRequest",
    "androidx.compose.runtime.*",
    "androidx.compose.ui.Alignment",
    "androidx.compose.ui.Modifier",
    "androidx.compose.ui.graphics.Color",
    "androidx.compose.ui.platform.LocalContext",
    "androidx.compose.ui.text.font.FontWeight",
    "androidx.compose.ui.unit.dp",
    "androidx.compose.ui.viewinterop.AndroidView",
    "kotlinx.coroutines.Dispatchers",
    "kotlinx.coroutines.launch",
    "kotlinx.coroutines.withContext"
]

# Wipe all import lines
lines = content.split('\n')
new_lines = []
for line in lines:
    if line.startswith("import "):
        continue
    new_lines.append(line)

final_content = "package com.example\n\n"
for imp in imports:
    final_content += f"import {imp}\n"
    
final_content += "\n" + "\n".join(new_lines[1:]) # Skip the original package line

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(final_content)
