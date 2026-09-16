import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# 1. Fix duplicate RoundedCornerShape
content = content.replace("import androidx.compose.foundation.shape.RoundedCornerShape\n", "", 1)

# 2. Fix duplicate @Composable and @OptIn
content = content.replace("@OptIn(ExperimentalMaterial3Api::class)\n@Composable\n@OptIn(ExperimentalMaterial3Api::class)\n@Composable", "@OptIn(ExperimentalMaterial3Api::class)\n@Composable")
content = content.replace("@OptIn(ExperimentalMaterial3Api::class)\n@Composable\n@Composable", "@OptIn(ExperimentalMaterial3Api::class)\n@Composable")

# 3. Move the bottom sheets INSIDE the VideoPlayerScreen function
# The function ends at the second to last brace maybe?
# The `audioMenuExpanded` and `subtitleMenuExpanded` are declared inside the function.

# Let's extract the bottom sheet code we added.
start_marker = "    if (subtitleMenuExpanded) {"
end_marker = "    }\n}"

if start_marker in content:
    idx = content.find(start_marker)
    bottom_sheet_code = content[idx:content.rfind("}", idx)+1] # not accurate.

    # We can just remove it from the end and inject it before the last brace of the Scaffold or Box.
