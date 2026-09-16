import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

new_subtitle_name = """
                                val langCode = format.language
                                val name = if (langCode != null && langCode != "und" && langCode.length <= 5) {
                                    java.util.Locale(langCode).displayLanguage.replaceFirstChar { it.uppercase() }
                                } else {
                                    "Subtitle ${i + 1}"
                                }
"""

new_audio_name = """
                                val langCode = format.language
                                val name = if (langCode != null && langCode != "und" && langCode.length <= 5) {
                                    java.util.Locale(langCode).displayLanguage.replaceFirstChar { it.uppercase() }
                                } else {
                                    "Audio ${i + 1}"
                                }
"""

content = content.replace(
    'val name = format.language?.let { java.util.Locale(it).displayLanguage.replaceFirstChar { it.uppercase() } } ?: "Subtitle ${i + 1}"',
    new_subtitle_name.strip()
)

content = content.replace(
    'val name = format.language?.let { java.util.Locale(it).displayLanguage.replaceFirstChar { it.uppercase() } } ?: "Audio ${i + 1}"',
    new_audio_name.strip()
)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
