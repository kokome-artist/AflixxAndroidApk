import androidx.media3.ui.PlayerView
import java.lang.reflect.Method

fun main() {
    val methods = PlayerView::class.java.methods
    methods.filter { it.name.contains("SystemUi", ignoreCase = true) }.forEach {
        println(it.name)
    }
}
