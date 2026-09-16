import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Make sure we have required imports
imports = """import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.C
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.UploadFile
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Context
"""

if "TrackSelectionOverride" not in content:
    content = content.replace("import androidx.media3.common.MediaItem", "import androidx.media3.common.MediaItem\n" + imports)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
