import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

perf_settings = """                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                        setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)"""

if "settings.useWideViewPort" not in content:
    content = content.replace("settings.javaScriptEnabled = true\n                        settings.domStorageEnabled = true", perf_settings)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)
