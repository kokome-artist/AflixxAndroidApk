import re

with open('app/src/main/java/com/example/WebViewScreen.kt', 'r') as f:
    content = f.read()

# Update offline page backgrounds to pitch black
content = content.replace('Color(0xFF121212)', 'Color.Black')
content = content.replace('Color(0xFF1E1E1E)', 'Color.Black')

# Ensure bold fonts on offline page texts
# All texts are actually bolded already in hasError, let's just make sure.

# Add downloadConfirmSize variable
target_var = "    var downloadConfirmName by remember { mutableStateOf<String?>(null) }"
replacement_var = target_var + "\n    var downloadConfirmSize by remember { mutableStateOf<Long?>(null) }"
content = content.replace(target_var, replacement_var)

# Capture file size
target_size = """                                            val extension = fileName.substringAfterLast(".", "")
                                            val formattedTitle = formatVideoTitle(fileName)
                                            val finalFileName = if (extension.isNotEmpty()) "$formattedTitle.$extension" else formattedTitle
                                            withContext(Dispatchers.Main) {
                                                downloadConfirmUrl = url
                                                downloadConfirmName = finalFileName"""

replacement_size = """                                            val extension = fileName.substringAfterLast(".", "")
                                            val formattedTitle = formatVideoTitle(fileName)
                                            val finalFileName = if (extension.isNotEmpty()) "$formattedTitle.$extension" else formattedTitle
                                            val contentLength = connection.getHeaderField("Content-Length")?.toLongOrNull() ?: 0L
                                            withContext(Dispatchers.Main) {
                                                downloadConfirmUrl = url
                                                downloadConfirmName = finalFileName
                                                downloadConfirmSize = contentLength"""

content = content.replace(target_size, replacement_size)

# Update Download Confirmation Dialog to bold fonts and show file size
target_dialog = """    if (downloadConfirmUrl != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { downloadConfirmUrl = null },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
            title = { Text("Confirm Download", style = androidx.compose.material3.MaterialTheme.typography.titleLarge) },
            text = { Text("Do you want to download ${downloadConfirmName}?", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge) },"""

replacement_dialog = """    if (downloadConfirmUrl != null) {
        val sizeText = downloadConfirmSize?.let {
            if (it > 0) {
                val mb = it / (1024.0 * 1024.0)
                String.format(" (%.2f MB)", mb)
            } else ""
        } ?: ""
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { downloadConfirmUrl = null },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
            title = { Text("Confirm Download", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            text = { Text("Do you want to download ${downloadConfirmName}?$sizeText", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },"""

content = content.replace(target_dialog, replacement_dialog)

with open('app/src/main/java/com/example/WebViewScreen.kt', 'w') as f:
    f.write(content)
