import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# Make sure we have the imports
imports = """
import androidx.compose.material.icons.filled.CloudOff
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.runtime.DisposableEffect
"""
if "CloudOff" not in content[:1000]:
    content = content.replace("import androidx.compose.material.icons.filled.Download", "import androidx.compose.material.icons.filled.Download\n" + imports)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)
