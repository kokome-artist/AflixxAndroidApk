import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Fix ambiguous imports
content = re.sub(r'import androidx\.media3\.common\.C\n+', 'import androidx.media3.common.C\n', content)
content = re.sub(r'import android\.content\.Context\n+', 'import android.content.Context\n', content)

# Remove all duplicates of TrackSelectionOverride, C, Audiotrack, Subtitles, UploadFile, Context
def dedup(imp):
    global content
    parts = content.split(imp)
    content = parts[0] + imp + "".join(parts[1:])

dedup("import androidx.media3.common.TrackSelectionOverride\n")
dedup("import androidx.media3.common.C\n")
dedup("import android.content.Context\n")
dedup("import androidx.compose.material.icons.filled.Audiotrack\n")
dedup("import androidx.compose.material.icons.filled.Subtitles\n")
dedup("import androidx.compose.material.icons.filled.UploadFile\n")

if "import androidx.compose.material3.DropdownMenu\n" not in content:
    content = content.replace("import androidx.compose.material3.*", "import androidx.compose.material3.DropdownMenu\nimport androidx.compose.material3.DropdownMenuItem\nimport androidx.compose.material3.*")

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
