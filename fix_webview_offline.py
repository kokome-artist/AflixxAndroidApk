import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# Replace the beginning of WebViewScreen with a NetworkObserver
network_observer = """
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.runtime.DisposableEffect

@Composable
fun WebViewScreen(onPlayVideo: (String) -> Unit, onOpenDownloads: () -> Unit) {
    val context = LocalContext.current
    var isOffline by remember { mutableStateOf(false) }
    
    DisposableEffect(context) {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val isInitiallyConnected = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            val nw = connectivityManager.activeNetwork
            if (nw == null) false else {
                val actNw = connectivityManager.getNetworkCapabilities(nw)
                actNw != null && (actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) || actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
            }
        } else {
            connectivityManager.activeNetworkInfo?.isConnected ?: false
        }
        isOffline = !isInitiallyConnected

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { isOffline = false }
            override fun onLost(network: Network) { isOffline = true }
        }
        val request = NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build()
        connectivityManager.registerNetworkCallback(request, callback)
        onDispose { connectivityManager.unregisterNetworkCallback(callback) }
    }
"""

content = re.sub(r'@Composable\nfun WebViewScreen\(onPlayVideo: \(String\) -> Unit, onOpenDownloads: \(\) -> Unit\) \{\n    val context = LocalContext.current', network_observer.strip(), content)

# Then we wrap the WebView in an if (isOffline)
offline_ui = """
    if (isOffline) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CloudOff, contentDescription = "Offline", tint = Color.Gray, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("You are offline.", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Please check your internet connection.", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
            }
        }
    } else {
        Scaffold(
"""

# Replace Scaffold usage
content = content.replace("Scaffold(", offline_ui)

# Close the else block at the end of the Scaffold block
# Scaffold block ends right before "if (downloadConfirmUrl != null)"
content = content.replace("if (downloadConfirmUrl != null) {", "}\n    if (downloadConfirmUrl != null) {")

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)

