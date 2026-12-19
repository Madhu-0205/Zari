package com.example.core

import android.content.Context
import coil.ImageLoader
import coil.annotation.ExperimentalCoilApi
import coil.disk.DiskCache
import coil.memory.MemoryCache

object ZariImageLoader {
    @Volatile
    private var instance: ImageLoader? = null

    fun get(context: Context): ImageLoader {
        return instance ?: synchronized(this) {
            instance ?: ImageLoader.Builder(context.applicationContext)
                .memoryCache {
                    MemoryCache.Builder(context.applicationContext)
                        .maxSizePercent(0.18)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(context.applicationContext.cacheDir.resolve("coil_image_cache"))
                        .maxSizeBytes(50L * 1024L * 1024L)
                        .build()
                }
                .allowRgb565(true)
                .respectCacheHeaders(false)
                .crossfade(180)
                .build()
                .also { instance = it }
        }
    }

    @OptIn(ExperimentalCoilApi::class)
    fun clearCaches(context: Context) {
        runCatching { instance?.memoryCache?.clear() }
        runCatching { instance?.diskCache?.clear() }
        runCatching { context.applicationContext.cacheDir.resolve("coil_image_cache").deleteRecursively() }
    }
}
