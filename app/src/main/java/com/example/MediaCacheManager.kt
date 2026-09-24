package com.example

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSink
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

/**
 * Sector 2: Dedicated Video Player Cache Sector
 * Strictly capped at 100MB LRU limit with isolated database provider and 2MB fragments.
 * Never touches or interferes with the Website cache sector.
 */
@OptIn(UnstableApi::class)
object MediaCacheManager {
    private var simpleCache: SimpleCache? = null
    private var databaseProvider: StandaloneDatabaseProvider? = null

    // Strict 100MB cache limit to keep app ultra light-weight and smooth
    private const val MAX_VIDEO_CACHE_SIZE_BYTES = 100L * 1024L * 1024L // 100 MB
    private const val CACHE_FRAGMENT_SIZE = 2L * 1024L * 1024L // 2MB fragments for fast streaming

    @Synchronized
    fun getCache(context: Context): SimpleCache {
        if (simpleCache == null) {
            val cacheDir = File(context.cacheDir, "video_sector_cache")
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
            }
            
            // Clean up legacy cache dir if exists
            val legacyDir = File(context.cacheDir, "exoplayer_media_cache")
            if (legacyDir.exists() && legacyDir.isDirectory) {
                try {
                    legacyDir.deleteRecursively()
                } catch (_: Exception) {}
            }

            // Smart eviction: Least Recently Used (LRU) strictly capped at 100MB
            val evictor = LeastRecentlyUsedCacheEvictor(MAX_VIDEO_CACHE_SIZE_BYTES)
            val dbProvider = StandaloneDatabaseProvider(context.applicationContext)
            databaseProvider = dbProvider
            simpleCache = SimpleCache(cacheDir, evictor, dbProvider)
            
            cleanStaleTempFiles(cacheDir)
        }
        return simpleCache!!
    }

    private fun cleanStaleTempFiles(cacheDir: File) {
        try {
            cacheDir.listFiles { file -> file.name.endsWith(".tmp") || (file.name.endsWith(".v3.exo") && file.length() == 0L) }
                ?.forEach { it.delete() }
        } catch (_: Exception) {}
    }

    fun createCacheDataSourceFactory(
        context: Context,
        upstreamFactory: DefaultHttpDataSource.Factory
    ): CacheDataSource.Factory {
        val cache = getCache(context)
        return CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setCacheWriteDataSinkFactory(
                CacheDataSink.Factory()
                    .setCache(cache)
                    .setFragmentSize(CACHE_FRAGMENT_SIZE)
            )
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }
}
