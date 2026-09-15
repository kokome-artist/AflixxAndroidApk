import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    wvs = f.read()

wvs = wvs.replace('RoundedCornerShape(4.dp)', 'RoundedCornerShape(12.dp)')

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(wvs)

