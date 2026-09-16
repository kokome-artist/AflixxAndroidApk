import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

print("PlayerView system UI related lines:")
lines = content.split('\n')
for i, line in enumerate(lines):
    if "PlayerView" in line or "systemBars" in line or "insetsController" in line:
        print(f"{i+1}: {line}")
