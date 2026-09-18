package com.example

import android.content.Context
import android.os.Environment
import android.widget.Toast
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import org.json.JSONArray
import org.json.JSONObject

object AppDownloadManager {
    const val STATUS_PENDING = 1
    const val STATUS_RUNNING = 2
    const val STATUS_PAUSED = 4
    const val STATUS_COMPLETED = 8
    const val STATUS_FAILED = 16

    data class DownloadItem(
        val id: Long,
        val url: String,
        val title: String,
        val bytesDownloaded: Long,
        val bytesTotal: Long,
        val status: Int,
        val speedBytesPerSec: Long = 0L,
        val etaSeconds: Long = 0L
    ) {
        val progress: Float
            get() = if (bytesTotal > 0L) (bytesDownloaded.toFloat() / bytesTotal).coerceIn(0f, 1f) else 0f
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val activeJobs = ConcurrentHashMap<Long, Job>()
    
    private val _downloads = MutableStateFlow<List<DownloadItem>>(emptyList())
    val downloads: StateFlow<List<DownloadItem>> = _downloads.asStateFlow()

    private var isInitialized = false

    fun init(context: Context) {
        if (isInitialized) return
        isInitialized = true
        loadFromStorage(context)
    }

    private fun getStorageFile(context: Context): File {
        return File(context.filesDir, "app_downloads_registry.json")
    }

    private fun persistToStorage(context: Context) {
        try {
            val jsonArray = JSONArray()
            _downloads.value.forEach { item ->
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("url", item.url)
                    put("title", item.title)
                    put("bytesDownloaded", item.bytesDownloaded)
                    put("bytesTotal", item.bytesTotal)
                    // If app closed while running, mark as paused
                    put("status", if (item.status == STATUS_RUNNING) STATUS_PAUSED else item.status)
                }
                jsonArray.put(obj)
            }
            getStorageFile(context).writeText(jsonArray.toString())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadFromStorage(context: Context) {
        try {
            val file = getStorageFile(context)
            if (!file.exists()) return
            val content = file.readText()
            if (content.isBlank()) return
            val jsonArray = JSONArray(content)
            val list = mutableListOf<DownloadItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.getLong("id")
                val url = obj.getString("url")
                val title = obj.getString("title")
                val bytesDownloaded = obj.getLong("bytesDownloaded")
                val bytesTotal = obj.getLong("bytesTotal")
                val status = obj.getInt("status")
                
                // If it was marked completed, or file doesn't exist, we clean it
                val partFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "$title.download")
                val finalFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), title)
                if (finalFile.exists()) {
                    continue
                }
                val actualBytes = if (partFile.exists()) partFile.length() else bytesDownloaded
                list.add(
                    DownloadItem(
                        id = id,
                        url = url,
                        title = title,
                        bytesDownloaded = actualBytes,
                        bytesTotal = bytesTotal,
                        status = if (status == STATUS_RUNNING) STATUS_PAUSED else status
                    )
                )
            }
            _downloads.value = list
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun enqueueDownload(context: Context, url: String, fileName: String, expectedTotalBytes: Long = 0L): Long {
        init(context)
        val id = System.currentTimeMillis()
        val downloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        val partFile = File(downloadDir, "$fileName.download")
        val existingBytes = if (partFile.exists()) partFile.length() else 0L

        val item = DownloadItem(
            id = id,
            url = url,
            title = fileName,
            bytesDownloaded = existingBytes,
            bytesTotal = expectedTotalBytes,
            status = STATUS_PENDING
        )

        _downloads.value = _downloads.value + item
        persistToStorage(context)
        startDownloadJob(context.applicationContext, item)
        return id
    }

    fun pauseDownload(context: Context, id: Long) {
        activeJobs[id]?.cancel()
        activeJobs.remove(id)
        updateItem(id) {
            it.copy(status = STATUS_PAUSED, speedBytesPerSec = 0L, etaSeconds = 0L)
        }
        persistToStorage(context)
    }

    fun resumeDownload(context: Context, id: Long) {
        val item = _downloads.value.find { it.id == id } ?: return
        if (item.status == STATUS_RUNNING) return
        updateItem(id) {
            it.copy(status = STATUS_PENDING)
        }
        persistToStorage(context)
        startDownloadJob(context.applicationContext, item)
    }

    fun cancelDownload(context: Context, id: Long) {
        activeJobs[id]?.cancel()
        activeJobs.remove(id)
        val item = _downloads.value.find { it.id == id }
        if (item != null) {
            val partFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "${item.title}.download")
            if (partFile.exists()) {
                partFile.delete()
            }
        }
        _downloads.value = _downloads.value.filter { it.id != id }
        persistToStorage(context)
    }

    private fun updateItem(id: Long, transform: (DownloadItem) -> DownloadItem) {
        _downloads.value = _downloads.value.map {
            if (it.id == id) transform(it) else it
        }
    }

    private fun startDownloadJob(context: Context, item: DownloadItem) {
        val job = scope.launch {
            val downloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            if (downloadDir == null || (!downloadDir.exists() && !downloadDir.mkdirs())) {
                updateItem(item.id) { it.copy(status = STATUS_FAILED) }
                return@launch
            }
            val partFile = File(downloadDir, "${item.title}.download")
            var existingBytes = if (partFile.exists()) partFile.length() else 0L

            var connection: HttpURLConnection? = null
            var inputStream: BufferedInputStream? = null
            var outputStream: FileOutputStream? = null

            try {
                val urlObj = URL(item.url)
                connection = (urlObj.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = true
                    connectTimeout = 15000
                    readTimeout = 25000
                    setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Linux; Android 13; Pixel 7 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Mobile Safari/537.36"
                    )
                    if (existingBytes > 0L) {
                        setRequestProperty("Range", "bytes=$existingBytes-")
                    }
                }
                connection.connect()

                val responseCode = connection.responseCode
                val isPartial = responseCode == HttpURLConnection.HTTP_PARTIAL // 206
                val isOk = responseCode == HttpURLConnection.HTTP_OK // 200

                if (!isPartial && !isOk) {
                    throw Exception("Server responded with HTTP $responseCode")
                }

                val appendMode = isPartial && existingBytes > 0L
                if (!appendMode) {
                    existingBytes = 0L
                }

                val contentLength = connection.contentLengthLong
                val totalBytes = if (isPartial && contentLength > 0L) {
                    existingBytes + contentLength
                } else if (contentLength > 0L) {
                    contentLength
                } else {
                    item.bytesTotal
                }

                updateItem(item.id) {
                    it.copy(
                        status = STATUS_RUNNING,
                        bytesDownloaded = existingBytes,
                        bytesTotal = totalBytes
                    )
                }

                inputStream = BufferedInputStream(connection.inputStream)
                outputStream = FileOutputStream(partFile, appendMode)
                val buffer = ByteArray(64 * 1024)

                var bytesDownloaded = existingBytes
                var lastSampleTime = System.currentTimeMillis()
                var lastSampleBytes = bytesDownloaded

                while (isActive) {
                    val read = inputStream.read(buffer)
                    if (read == -1) break
                    outputStream.write(buffer, 0, read)
                    bytesDownloaded += read

                    val now = System.currentTimeMillis()
                    val diff = now - lastSampleTime
                    if (diff >= 500) {
                        val byteDiff = bytesDownloaded - lastSampleBytes
                        val speed = if (diff > 0) (byteDiff * 1000) / diff else 0L
                        val remaining = if (totalBytes > bytesDownloaded) totalBytes - bytesDownloaded else 0L
                        val eta = if (speed > 0) remaining / speed else 0L

                        updateItem(item.id) {
                            it.copy(
                                bytesDownloaded = bytesDownloaded,
                                bytesTotal = totalBytes,
                                speedBytesPerSec = speed,
                                etaSeconds = eta,
                                status = STATUS_RUNNING
                            )
                        }
                        lastSampleTime = now
                        lastSampleBytes = bytesDownloaded
                    }
                }
                outputStream.flush()

                if (isActive) {
                    // Download complete!
                    val finalFile = File(downloadDir, item.title)
                    if (finalFile.exists()) {
                        finalFile.delete()
                    }
                    val renamed = partFile.renameTo(finalFile)
                    if (!renamed) {
                        partFile.copyTo(finalFile, overwrite = true)
                        partFile.delete()
                    }

                    _downloads.value = _downloads.value.filter { it.id != item.id }
                    persistToStorage(context)

                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Download complete: ${item.title}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: CancellationException) {
                // Task was paused or cancelled by user, state already handled
            } catch (e: Exception) {
                e.printStackTrace()
                updateItem(item.id) {
                    it.copy(status = STATUS_FAILED, speedBytesPerSec = 0L, etaSeconds = 0L)
                }
                persistToStorage(context)
            } finally {
                try { inputStream?.close() } catch (e: Exception) {}
                try { outputStream?.close() } catch (e: Exception) {}
                try { connection?.disconnect() } catch (e: Exception) {}
                activeJobs.remove(item.id)
            }
        }
        activeJobs[item.id] = job
    }
}
