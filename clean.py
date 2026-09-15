import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    wvs = f.read()

# Fix line 63
wvs = wvs.replace('    if (hasError) {\n                )\n        Box(', '    if (hasError) {\n        Box(')

# Fix line 311 (similar extra ) )
wvs = wvs.replace('    if (streamOrDownloadUrl != null) {\n                )\n        androidx.compose.material3', '    if (streamOrDownloadUrl != null) {\n        androidx.compose.material3')

wvs = wvs.replace('    if (downloadConfirmUrl != null) {\n                )\n        androidx.compose.material3', '    if (downloadConfirmUrl != null) {\n        androidx.compose.material3')


# Remove all remaining `fontFamily = jostFontFamily,` and `fontFamily = jostFontFamily`
wvs = re.sub(r',\s*fontFamily\s*=\s*jostFontFamily', '', wvs)
wvs = re.sub(r'fontFamily\s*=\s*jostFontFamily\s*,', '', wvs)
wvs = re.sub(r'fontFamily\s*=\s*jostFontFamily', '', wvs)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(wvs)

