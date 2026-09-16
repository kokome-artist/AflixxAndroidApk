import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    lines = f.readlines()

new_lines = []
for line in lines:
    if "import androidx.compose.foundation.shape.RoundedCornerShape" in line and new_lines.count("import androidx.compose.foundation.shape.RoundedCornerShape\n") > 0:
        continue
    if "@OptIn(ExperimentalMaterial3Api::class)" in line and new_lines[-1] == "@OptIn(ExperimentalMaterial3Api::class)\n":
        continue
    if "@Composable" in line and new_lines[-1] == "@Composable\n":
        continue
    if "var audioMenuExpanded by remember { mutableStateOf(false) }" in line or "var subtitleMenuExpanded by remember { mutableStateOf(false) }" in line:
        continue # remove from current location
    new_lines.append(line)

# insert state declarations at the beginning of the function
for i, line in enumerate(new_lines):
    if "fun VideoPlayerScreen(videoUrl: String, onNavigateBack: () -> Unit) {" in line:
        new_lines.insert(i + 1, "    var audioMenuExpanded by remember { mutableStateOf(false) }\n")
        new_lines.insert(i + 2, "    var subtitleMenuExpanded by remember { mutableStateOf(false) }\n")
        break

# The bottom sheets code is currently at the end of the file.
# The outermost block of VideoPlayerScreen is a `Box`.
# The function ends at the last brace. The bottom sheets code is after the last brace? 
# Wait, my previous script did `last_brace_index = content.rfind("}")` and inserted BEFORE it. 
# So it is inside the function if the function's closing brace was the last one.
# BUT wait, `VideoPlayerScreen` might not be the ONLY function in the file! There might be some other functions? No, it's just one file.
# If they are declared at the top of the function, they will be in scope!

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.writelines(new_lines)
