import androidx.media3.ui.PlayerView
import java.lang.reflect.Method

fun main() {
    val methods = PlayerView::class.java.methods
    methods.filter { it.name.lowercase().contains("bottom") || it.name.lowercase().contains("time") || it.name.lowercase().contains("bar") }.forEach {
        println(it.name)
    }
}
