import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    wvs = f.read()

# Remove manual jostFontFamily creation
wvs = re.sub(r'val jostFontFamily = androidx\.compose\.ui\.text\.font\.FontFamily\([\s\S]*?\)\n', '', wvs)
# Remove fontFamily = jostFontFamily from all Text calls
wvs = wvs.replace(', fontFamily = jostFontFamily', '')

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(wvs)

