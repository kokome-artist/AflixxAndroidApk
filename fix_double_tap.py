import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

old_logic = """                                        seekFeedbackText = if (isRightSide) "+10s" else "-10s"
                                        seekFeedbackVisible = true
                                        
                                        tapCount = 0
                                        return@setOnTouchListener true"""

new_logic = """                                        seekFeedbackText = if (isRightSide) "+10s" else "-10s"
                                        seekFeedbackVisible = true
                                        
                                        (view as? androidx.media3.ui.PlayerView)?.hideController()
                                        
                                        tapCount = 0
                                        return@setOnTouchListener true"""

content = content.replace(old_logic, new_logic)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)

