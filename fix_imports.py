import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Remove duplicate imports
imports_seen = set()
lines = content.split('\n')
new_lines = []
for line in lines:
    if line.startswith('import '):
        if line in imports_seen:
            continue
        imports_seen.add(line)
    new_lines.append(line)

content = '\n'.join(new_lines)

# Fix OptIn
content = content.replace("@androidx.annotation.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n@Composable", "@androidx.annotation.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n@Composable")

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
