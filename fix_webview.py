import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# Replace variables
if 'var downloadConfirmSize' not in content:
    content = re.sub(
        r'var downloadConfirmName by remember \{ mutableStateOf<String\?>\(null\) \}',
        r'var downloadConfirmName by remember { mutableStateOf<String?>(null) }\n    var downloadConfirmSize by remember { mutableStateOf<Long?>(null) }',
        content
    )

# Replace size extraction
if 'val contentLength = connection.getHeaderField("Content-Length")?.toLongOrNull() ?: 0L' not in content:
    target = 'val finalFileName = if (extension.isNotEmpty()) "$formattedTitle.$extension" else formattedTitle\n                                            withContext(Dispatchers.Main) {\n                                                downloadConfirmUrl = url\n                                                downloadConfirmName = finalFileName'
    rep = 'val finalFileName = if (extension.isNotEmpty()) "$formattedTitle.$extension" else formattedTitle\n                                            val contentLength = connection.getHeaderField("Content-Length")?.toLongOrNull() ?: 0L\n                                            withContext(Dispatchers.Main) {\n                                                downloadConfirmUrl = url\n                                                downloadConfirmName = finalFileName\n                                                downloadConfirmSize = contentLength'
    if target in content:
        content = content.replace(target, rep)
    else:
        print("Could not find target size extraction block")
        
        # Let's find it with regex
        content = re.sub(
            r'val finalFileName = .*?\n\s+withContext\(Dispatchers.Main\) \{\n\s+downloadConfirmUrl = url\n\s+downloadConfirmName = finalFileName',
            r'\g<0>\n                                                downloadConfirmSize = connection.getHeaderField("Content-Length")?.toLongOrNull() ?: 0L',
            content
        )

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)
