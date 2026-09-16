import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# Add isVisible parameter
target = "fun WebViewScreen(onPlayVideo: (String) -> Unit, onOpenDownloads: () -> Unit) {"
replace = "fun WebViewScreen(isVisible: Boolean, onPlayVideo: (String) -> Unit, onOpenDownloads: () -> Unit) {"
content = content.replace(target, replace)

# Update AndroidView to hide when not visible
update_target = """            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->"""
                
update_replace = """            AndroidView(
                modifier = Modifier.fillMaxSize(),
                update = { view -> 
                    view.visibility = if (isVisible) android.view.View.VISIBLE else android.view.View.GONE
                    if (isVisible) view.onResume() else view.onPause()
                },
                factory = { ctx ->"""

content = content.replace(update_target, update_replace)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)

with open('app/src/main/java/com/example/MainActivity.kt', 'r') as f:
    main_content = f.read()
    
main_target = """                            WebViewScreen(
                                onPlayVideo = { url ->"""
                                
main_replace = """                            WebViewScreen(
                                isVisible = currentScreen == Screen.Web,
                                onPlayVideo = { url ->"""

main_content = main_content.replace(main_target, main_replace)

with open('app/src/main/java/com/example/MainActivity.kt', 'w') as f:
    f.write(main_content)
