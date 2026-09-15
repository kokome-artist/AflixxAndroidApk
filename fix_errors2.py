import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

content = re.sub(r'Regex\(" \(20\\\\d\{2\}\|19\\\\d\{2\}\)\(\?: \|\$\)"\)', 'Regex(""" (20\\\\d{2}|19\\\\d{2})(?: |$)""")', content)
content = re.sub(r'Regex\("S\(\\\\\\\\d\{1,2\}\)E\(\\\\\\\\d\{1,2\}\)", RegexOption\.IGNORE_CASE\)', 'Regex("""S(\\\\d{1,2})E(\\\\d{1,2})""", RegexOption.IGNORE_CASE)', content)
content = re.sub(r'Regex\("E\(\\\\\\\\d\{1,2\}\)", RegexOption\.IGNORE_CASE\)', 'Regex("""E(\\\\d{1,2})""", RegexOption.IGNORE_CASE)', content)

# just to be safe, replace all `Regex("...\\d...")` patterns
content = content.replace('Regex(" (20\\\\d{2}|19\\\\d{2})(?: |$)")', 'Regex(""" (20\\\\d{2}|19\\\\d{2})(?: |$)""")')
content = content.replace('Regex("S(\\\\d{1,2})E(\\\\d{1,2})", RegexOption.IGNORE_CASE)', 'Regex("""S(\\\\d{1,2})E(\\\\d{1,2})""", RegexOption.IGNORE_CASE)')
content = content.replace('Regex("E(\\\\d{1,2})", RegexOption.IGNORE_CASE)', 'Regex("""E(\\\\d{1,2})""", RegexOption.IGNORE_CASE)')

# Let's just fix it by replacing Regex(" with Regex(""" for these specific lines
content = re.sub(r'Regex\(" \(20\\d\{2\}\|19\\d\{2\}\)\(\?: \|\$\)"\)', 'Regex(""" (20\\\\d{2}|19\\\\d{2})(?: |$)""")', content)
content = re.sub(r'Regex\("S\(\\d\{1,2\}\)E\(\\d\{1,2\}\)", RegexOption\.IGNORE_CASE\)', 'Regex("""S(\\\\d{1,2})E(\\\\d{1,2})""", RegexOption.IGNORE_CASE)', content)
content = re.sub(r'Regex\("E\(\\d\{1,2\}\)", RegexOption\.IGNORE_CASE\)', 'Regex("""E(\\\\d{1,2})""", RegexOption.IGNORE_CASE)', content)

# And sp error
content = content.replace('import androidx.compose.ui.unit.dp', 'import androidx.compose.ui.unit.dp\nimport androidx.compose.ui.unit.sp')

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'r') as f:
    dl_content = f.read()

dl_content = dl_content.replace('androidx.compose.material.icons.Icons.Default.Pause', 'androidx.compose.material.icons.filled.PlayArrow')

with open('app/src/main/java/com/example/DownloadsScreen.kt', 'w') as f:
    f.write(dl_content)

