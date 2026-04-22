package `in`.yoursoft.square.di

import android.content.Context
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

/**
 * Coil [ImageLoader] tuned for smooth list scrolling:
 *  - **Memory cache** up to 25% of the app's memory budget (Coil's default cap),
 *    so repeatedly-visible avatars are served without any work.
 *  - **Disk cache** pinned at 50 MB under `cacheDir/image_cache` — survives process
 *    death, so a cold start with a warm disk cache skips the network entirely.
 *  - **No crossfade** in list rows, avoiding per-avatar transition work during
 *    fast scrolls.
 *  - **Shared OkHttp** client so we reuse the API connection pool without
 *    incurring response-body logging work while list images load.
 *
 * The [RepoApplication] wires this loader as Coil's global default via
 * `ImageLoaderFactory`, so every `AsyncImage` uses it without explicit passing.
 */
@Module
@InstallIn(SingletonComponent::class)
object ImageModule {

    @Provides
    @Singleton
    fun provideImageLoader(
        @ApplicationContext context: Context,
        okHttpClient: OkHttpClient,
    ): ImageLoader = ImageLoader.Builder(context)
        .okHttpClient(okHttpClient)
        .crossfade(false)
        .memoryCache {
            MemoryCache.Builder(context)
                .maxSizePercent(MEMORY_CACHE_PERCENT)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(context.cacheDir.resolve(DISK_CACHE_DIR))
                .maxSizeBytes(DISK_CACHE_MAX_BYTES)
                .build()
        }
        .memoryCachePolicy(CachePolicy.ENABLED)
        .diskCachePolicy(CachePolicy.ENABLED)
        .networkCachePolicy(CachePolicy.ENABLED)
        .build()

    private const val MEMORY_CACHE_PERCENT = 0.25
    private const val DISK_CACHE_MAX_BYTES = 50L * 1024 * 1024
    private const val DISK_CACHE_DIR = "image_cache"
}
