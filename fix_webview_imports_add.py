import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

missing_imports = """
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.filled.Warning
import com.example.ui.theme.RedPrimary
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
"""

content = content.replace("import android.content.Intent", "import android.content.Intent" + missing_imports)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)
