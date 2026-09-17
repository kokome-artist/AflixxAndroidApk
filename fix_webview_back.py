import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# 1. Add state for canGoBack
state_target = "    var webViewRef by remember { mutableStateOf<WebView?>(null) }"
state_replacement = "    var webViewRef by remember { mutableStateOf<WebView?>(null) }\n    var canGoBack by remember { mutableStateOf(false) }"
if "var canGoBack by remember" not in content:
    content = content.replace(state_target, state_replacement)

# 2. Update BackHandler
back_target = """    BackHandler(enabled = webViewRef?.canGoBack() == true) {
        webViewRef?.goBack()
    }"""
back_replacement = """    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }"""
content = content.replace(back_target, back_replacement)

# 3. Disable scrollbars in WebView factory
scroll_target = "                        setBackgroundColor(android.graphics.Color.BLACK)"
scroll_replacement = """                        setBackgroundColor(android.graphics.Color.BLACK)
                        isVerticalScrollBarEnabled = false
                        isHorizontalScrollBarEnabled = false"""
if "isVerticalScrollBarEnabled = false" not in content:
    content = content.replace(scroll_target, scroll_replacement)

# 4. Update canGoBack in WebViewClient
# We can use onPageFinished to update canGoBack
page_finished_target = """                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                            }"""
page_finished_replacement = """                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                canGoBack = view?.canGoBack() == true
                            }
                            
                            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                                super.doUpdateVisitedHistory(view, url, isReload)
                                canGoBack = view?.canGoBack() == true
                            }"""
if "doUpdateVisitedHistory" not in content:
    content = content.replace(page_finished_target, page_finished_replacement)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)
