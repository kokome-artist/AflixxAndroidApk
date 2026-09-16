import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    lines = f.readlines()

# Line 388 is '    }\n'
if lines[387].strip() == "}":
    lines[387] = "\n"

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.writelines(lines)
