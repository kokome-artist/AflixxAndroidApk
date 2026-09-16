import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

content = content.replace("setBufferDurationsMs(1000, 50000, 1000, 1000)", "setBufferDurationsMs(15000, 50000, 2500, 5000)")

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
