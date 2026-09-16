import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

target = """                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT                        
                        settings.cacheMode = android.webkit.WebSettings.LOAD_CACHE_ELSE_NETWORK
                        settings.domStorageEnabled = true"""

replacement = """                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
                        
                        settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                        settings.domStorageEnabled = true"""

content = content.replace(target, replacement)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)

