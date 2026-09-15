import re

# 1. Fix VideoPlayerScreen dialogs and bottom bar
with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    vps = f.read()

dialog_fix = """
                        dialog.window?.let { window ->
                            androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
                            androidx.core.view.WindowInsetsControllerCompat(window, window.decorView).let { controller ->
                                controller.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
                                controller.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                            }
                        }
"""
vps = re.sub(r'dialog\.window\?\.decorView\?\.systemUiVisibility = .*?\n', dialog_fix, vps)

vps = vps.replace('javaClass.getMethod("setControllerAnimationEnabled", Boolean::class.java)', 'javaClass.getMethod("setControllerAnimationEnabled", Boolean::class.javaPrimitiveType)')

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(vps)

# 2. Fix WebView offline and cache
with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    wvs = f.read()

wvs = wvs.replace('settings.javaScriptEnabled = true', 'settings.javaScriptEnabled = true\n                        settings.domStorageEnabled = true\n                        settings.cacheMode = android.webkit.WebSettings.LOAD_CACHE_ELSE_NETWORK')

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(wvs)

# 3. Apply Jost Bold font to Typography
with open('app/src/main/java/com/example/ui/theme/Type.kt', 'w') as f:
    f.write("""package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val jostFontFamily = FontFamily(
    Font(R.font.jost_bold, FontWeight.Normal),
    Font(R.font.jost_bold, FontWeight.Medium),
    Font(R.font.jost_bold, FontWeight.Bold)
)

val Typography = Typography(
    bodyLarge = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    titleLarge = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.sp),
    titleMedium = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelLarge = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp)
)
""")

