import androidx.media3.exoplayer.DefaultRenderersFactory
fun test() {
    val f = DefaultRenderersFactory::class.java.methods.map { it.name }
    println(f.filter { "Async" in it || "Queue" in it || "Codec" in it || "Fallback" in it })
}
