import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

target = """                        val typeface = ResourcesCompat.getFont(context, R.font.jost_bold)
                        typeface?.let { font ->
                            val captionStyle = CaptionStyleCompat(
                                android.graphics.Color.WHITE,
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                                CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW,
                                android.graphics.Color.BLACK,
                                font
                            )"""

replacement = """                        val typeface = ResourcesCompat.getFont(context, R.font.jost_bold) ?: android.graphics.Typeface.DEFAULT_BOLD
                        val font = android.graphics.Typeface.create(typeface, android.graphics.Typeface.BOLD)
                        val captionStyle = CaptionStyleCompat(
                            android.graphics.Color.WHITE,
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                            CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW,
                            android.graphics.Color.BLACK,
                            font
                        )
                        if (true) {"""

content = content.replace(target, replacement)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)

