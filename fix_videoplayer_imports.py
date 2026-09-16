import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Fix duplicate settingsButton
leftover = re.search(r'val settingsButton = findViewById<View>\(androidx\.media3\.ui\.R\.id\.exo_settings\)\n                    settingsButton\?\.setOnClickListener \{.*?clearFlags\(android\.view\.WindowManager\.LayoutParams\.FLAG_NOT_FOCUSABLE\)\n                    }', content, re.DOTALL)
if leftover:
    content = content.replace(leftover.group(0), "")

# Fix ambiguous imports
content = re.sub(r'import androidx\.media3\.common\.C\n+', 'import androidx.media3.common.C\n', content)
content = re.sub(r'import android\.content\.Context\n+', 'import android.content.Context\n', content)
# We only want one
import_c = "import androidx.media3.common.C"
content = content.replace(import_c, "", 1) # remove first instance
import_ctx = "import android.content.Context"
content = content.replace(import_ctx, "", 1) # remove first instance

# Add DropdownMenu imports
dropdown = "import androidx.compose.material3.DropdownMenu\nimport androidx.compose.material3.DropdownMenuItem\n"
if "DropdownMenu" not in content[:1000]:
    content = content.replace("import androidx.compose.material3.*", dropdown + "import androidx.compose.material3.*")

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
