import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# Remove all duplicate imports
content = re.sub(r'import android\.net\.ConnectivityManager\n+', 'import android.net.ConnectivityManager\n', content)
content = re.sub(r'import android\.net\.Network\n+', 'import android.net.Network\n', content)
content = re.sub(r'import android\.net\.NetworkCapabilities\n+', 'import android.net.NetworkCapabilities\n', content)
content = re.sub(r'import android\.net\.NetworkRequest\n+', 'import android.net.NetworkRequest\n', content)

def dedup(imp):
    global content
    parts = content.split(imp)
    if len(parts) > 2:
        content = parts[0] + imp + "".join(parts[1:])

dedup("import android.net.ConnectivityManager\n")
dedup("import android.net.Network\n")
dedup("import android.net.NetworkCapabilities\n")
dedup("import android.net.NetworkRequest\n")

# Add missing Context import
if "import android.content.Context\n" not in content:
    content = content.replace("import android.content.Intent\n", "import android.content.Intent\nimport android.content.Context\n")
    
# Fix syntax errors in the file:
# Let's find exactly where the error happens
# The error says: "e: file:///app/applet/app/src/main/java/com/example/WebViewScreen.kt:391:37 Functions which invoke @Composable functions must be marked with the @Composable annotation"
# And: "e: file:///app/applet/app/src/main/java/com/example/WebViewScreen.kt:425:1 Syntax error: Expecting a top level declaration."
