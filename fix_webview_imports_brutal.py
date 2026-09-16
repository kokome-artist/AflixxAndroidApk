import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# Completely erase these specific imports everywhere
content = re.sub(r'import android\.net\.ConnectivityManager\n?', '', content)
content = re.sub(r'import android\.net\.Network\n?', '', content)
content = re.sub(r'import android\.net\.NetworkCapabilities\n?', '', content)
content = re.sub(r'import android\.net\.NetworkRequest\n?', '', content)
content = re.sub(r'import android\.content\.Context\n?', '', content)

# Now inject them ONCE at the top
imports = """
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.content.Context
"""

content = content.replace("import android.content.Intent", "import android.content.Intent" + imports)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)
