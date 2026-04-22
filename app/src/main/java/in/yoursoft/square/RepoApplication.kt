package `in`.yoursoft.square

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Implementing [ImageLoaderFactory] registers our configured [ImageLoader] (see
 * `ImageModule`) as Coil's global default, so `AsyncImage` uses the memory+disk
 * cache without us having to pass the loader at every call site.
 */
@HiltAndroidApp
class RepoApplication : Application(), ImageLoaderFactory {

    @Inject
    lateinit var imageLoader: ImageLoader

    override fun newImageLoader(): ImageLoader = imageLoader
}
