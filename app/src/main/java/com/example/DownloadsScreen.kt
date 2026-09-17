package com.example

import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Downloading
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.io.File

data class ActiveDownload(
    val id: Long,
    val title: String,
    val progress: Float,
    val bytesDownloaded: Long,
    val bytesTotal: Long,
    val status: Int,
    val speedBytesPerSec: Long = 0L,
    val etaSeconds: Long = 0L
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(onPlayVideo: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var files by remember { mutableStateOf(listOf<File>()) }
    var activeDownloads by remember { mutableStateOf(listOf<ActiveDownload>()) }
    val downloadManager = remember { context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as android.app.DownloadManager }
    
    // Track active file names so they don't show in the 'Completed' list while still writing
    val activeFileNames = activeDownloads.map { it.title }
    val lastDownloadStats = remember { mutableMapOf<Long, Pair<Long, Long>>() }

    LaunchedEffect(Unit) {
        while (isActive) {
            // Query Active Downloads First
            val currentTime = System.currentTimeMillis()
            val cursor = downloadManager.query(
                android.app.DownloadManager.Query().setFilterByStatus(
                    android.app.DownloadManager.STATUS_RUNNING or
                    android.app.DownloadManager.STATUS_PENDING or
                    android.app.DownloadManager.STATUS_PAUSED or
                    android.app.DownloadManager.STATUS_FAILED
                )
            )
            
            val list = mutableListOf<ActiveDownload>()
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_ID))
                    val title = cursor.getString(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_TITLE)) ?: "Download"
                    val bytesDownloaded = cursor.getLong(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                    val bytesTotal = cursor.getLong(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                    val status = cursor.getInt(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_STATUS))
                    
                    var speedBytesPerSec = 0L
                    var etaSeconds = 0L
                    val lastStat = lastDownloadStats[id]
                    if (lastStat != null && status == android.app.DownloadManager.STATUS_RUNNING) {
                        val timeDiff = currentTime - lastStat.first
                        if (timeDiff > 0) {
                            val bytesDiff = bytesDownloaded - lastStat.second
                            if (bytesDiff >= 0) {
                                speedBytesPerSec = (bytesDiff * 1000) / timeDiff
                                if (speedBytesPerSec > 0 && bytesTotal > 0) {
                                    etaSeconds = (bytesTotal - bytesDownloaded) / speedBytesPerSec
                                }
                            }
                        }
                    }
                    lastDownloadStats[id] = Pair(currentTime, bytesDownloaded)
                    
                    val progress = if (bytesTotal > 0) bytesDownloaded.toFloat() / bytesTotal else 0f
                    list.add(ActiveDownload(id, title, progress, bytesDownloaded, bytesTotal, status, speedBytesPerSec, etaSeconds))
                }
                cursor.close()
            }
            activeDownloads = list.sortedBy { it.id }

            // Update Local Files, filtering out anything currently downloading
            files = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                dir?.listFiles()?.filter { file -> 
                    file.extension in listOf("mp4", "mkv", "m3u8", "srt", "vtt") && !activeDownloads.any { it.title == file.name }
                }?.toList() ?: emptyList()
            }

            delay(1000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Downloads", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        containerColor = Color.Black
    ) { padding ->
        if (files.isEmpty() && activeDownloads.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No downloaded videos yet.", color = Color.Gray, fontWeight = FontWeight.Bold)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                // Active Downloads Section
                if (activeDownloads.isNotEmpty()) {
                    item {
                        Text("Downloading...", color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp, 8.dp), style = MaterialTheme.typography.titleMedium)
                    }
                    items(activeDownloads) { download ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Downloading, contentDescription = "Downloading", tint = Color.LightGray, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(download.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { download.progress },
                                    modifier = Modifier.fillMaxWidth().height(4.dp),
                                    color = Color.Red,
                                    trackColor = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val downloadedMb = download.bytesDownloaded / (1024 * 1024)
                                val totalMb = if (download.bytesTotal > 0) "${download.bytesTotal / (1024 * 1024)} MB" else "Unknown"
                                
                                val statusText = when (download.status) {
                                    android.app.DownloadManager.STATUS_FAILED -> "Failed - Tap X to remove"
                                    android.app.DownloadManager.STATUS_PAUSED -> "Paused"
                                    else -> {
                                        val speedStr = if (download.speedBytesPerSec >= 1024 * 1024) {
                                            String.format(java.util.Locale.US, "%.1f MB/s", download.speedBytesPerSec / (1024f * 1024f))
                                        } else {
                                            String.format(java.util.Locale.US, "%.0f KB/s", download.speedBytesPerSec / 1024f)
                                        }
                                        
                                        val etaStr = if (download.etaSeconds > 0) {
                                            val h = download.etaSeconds / 3600
                                            val m = (download.etaSeconds % 3600) / 60
                                            val s = download.etaSeconds % 60
                                            if (h > 0) "${h}h ${m}m"
                                            else if (m > 0) "${m}m ${s}s"
                                            else "${s}s"
                                        } else {
                                            ""
                                        }
                                        
                                        val extra = listOf(speedStr, etaStr).filter { it.isNotEmpty() }.joinToString(" • ")
                                        if (extra.isNotEmpty()) {
                                            "$downloadedMb MB / $totalMb  |  $extra"
                                        } else {
                                            "$downloadedMb MB / $totalMb"
                                        }
                                    }
                                }
                                val statusColor = if (download.status == android.app.DownloadManager.STATUS_FAILED) Color.Red else Color.Gray
                                Text(statusText, color = statusColor, style = MaterialTheme.typography.bodySmall)
                            }
                            Row {
                                val isPaused = download.status == android.app.DownloadManager.STATUS_PAUSED || download.status == 193
                                val playPauseIcon = if (isPaused) androidx.compose.material.icons.Icons.Default.PlayArrow else androidx.compose.material.icons.Icons.Default.Pause
                                val playPauseTint = if (isPaused) Color.White else Color.Gray
                                
                                IconButton(onClick = { 
                                    val contentValues = android.content.ContentValues()
                                    if (isPaused) {
                                        contentValues.put("control", 0) // Resume
                                    } else {
                                        contentValues.put("control", 1) // Pause
                                    }
                                    try {
                                        val uri = android.net.Uri.parse("content://downloads/my_downloads/${download.id}")
                                        context.contentResolver.update(uri, contentValues, null, null)
                                    } catch (e: Exception) {
                                        android.widget.Toast.makeText(context, "Pause/Resume not supported", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(playPauseIcon, contentDescription = if (isPaused) "Resume" else "Pause", tint = playPauseTint)
                                }
                                
                                IconButton(onClick = { downloadManager.remove(download.id) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Cancel", tint = Color.Gray)
                                }
                            }
                        }
                        HorizontalDivider(color = Color.DarkGray)
                    }
                }
                
                // Completed Downloads Section
                if (files.isNotEmpty()) {
                    item {
                        Text("Completed", color = Color.Gray, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp, 8.dp), style = MaterialTheme.typography.titleMedium)
                    }
                    items(files) { file ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { 
                                    if (file.extension in listOf("srt", "vtt")) {
                                        android.widget.Toast.makeText(context, "Select these from inside the Video Player", android.widget.Toast.LENGTH_SHORT).show()
                                    } else {
                                        onPlayVideo(android.net.Uri.fromFile(file).toString()) 
                                    }
                                }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Red, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 2)
                                Text("${(file.length() / (1024 * 1024))} MB", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { file.delete() }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                        HorizontalDivider(color = Color.DarkGray)
                    }
                }
            }
        }
    }
}
