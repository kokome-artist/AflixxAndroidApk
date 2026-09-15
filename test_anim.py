import re
with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

if 'setControllerAnimationEnabled' not in content:
    content = content.replace('controllerShowTimeoutMs = 3000', 'controllerShowTimeoutMs = 3000\n                    try { javaClass.getMethod("setControllerAnimationEnabled", Boolean::class.java).invoke(this, false) } catch (e: Exception) {}')

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
