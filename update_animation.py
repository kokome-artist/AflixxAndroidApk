import re

with open('app/src/main/java/com/example/MainActivity.kt', 'r') as f:
    content = f.read()

content = content.replace('tween(400', 'tween(250')

with open('app/src/main/java/com/example/MainActivity.kt', 'w') as f:
    f.write(content)

