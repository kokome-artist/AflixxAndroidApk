package com.example

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

/**
 * Sector 1: Dedicated Website Cache Sector
 * Manages HTTP responses, HTML, JS scripts, stylesheets, fonts, and web images.
 * Keeps web browsing ultra-fast and instant while ensuring it never conflicts with Video Player cache.
 */
object WebCacheManager {
    private const val MAX_WEB_CACHE_SIZE_BYTES = 50L * 1024L * 1024L // 50 MB dedicated web disk cache

    fun getWebCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "web_sector_cache")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * Smart maintenance:
     * Keeps website assets fast and fresh while ensuring old stale cache fragments
     * are pruned without touching user session cookies or localStorage.
     */
    fun performSmartCleanup(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val webDir = getWebCacheDir(context)
                val files = webDir.listFiles() ?: return@launch
                var totalSize = files.sumOf { it.length() }
                
                if (totalSize > MAX_WEB_CACHE_SIZE_BYTES) {
                    val sorted = files.sortedBy { it.lastModified() }
                    for (file in sorted) {
                        if (totalSize <= MAX_WEB_CACHE_SIZE_BYTES * 0.75) break
                        val size = file.length()
                        if (file.delete()) {
                            totalSize -= size
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }
}
