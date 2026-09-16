import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

content = content.replace(
    'val name = format.label ?: format.language ?: "Subtitle ${i + 1}"',
    'val name = format.language?.let { java.util.Locale(it).displayLanguage.replaceFirstChar { it.uppercase() } } ?: format.label ?: "Subtitle ${i + 1}"'
)

content = content.replace(
    'val name = format.label ?: format.language ?: "Audio ${i + 1}"',
    'val name = format.language?.let { java.util.Locale(it).displayLanguage.replaceFirstChar { it.uppercase() } } ?: format.label ?: "Audio ${i + 1}"'
)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
