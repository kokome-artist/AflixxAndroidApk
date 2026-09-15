with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    lines = f.readlines()

out = []
skip = False
for i, line in enumerate(lines):
    if "androidx.compose.animation.AnimatedVisibility(" in line and "isControllerVisible" in lines[i+1]:
        skip = True
    if skip and "if (showSearchDialog) {" in line:
        pass
    if skip and "seekFeedbackVisible" in line:
        skip = False # we reached the end block I injected earlier!
    
    if not skip:
        out.append(line)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.writelines(out)
