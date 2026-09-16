import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

bad_settings = """                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                        setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
                        settings.cacheMode = android.webkit.WebSettings.LOAD_CACHE_ELSE_NETWORK
                        settings.domStorageEnabled = true
                        try { settings.databaseEnabled = true } catch(e: Exception) {}"""

good_settings = """                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                        setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
                        try { settings.databaseEnabled = true } catch(e: Exception) {}"""

content = content.replace(bad_settings, good_settings)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)
