package com.example.dogcatimageapp.data.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.dogcatimageapp.data.remote.ImageApiService
import com.example.dogcatimageapp.util.Filter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Shared repository for downloading images via [ImageApiService] and applying CPU-bound filters.
 */
@Singleton
class ImageRepository @Inject constructor(
    private val imageApiService: ImageApiService
) {

    /**
     * Downloads an image from [imageUrl] on [Dispatchers.IO], decodes it into a [Bitmap],
     * and guarantees the underlying [okhttp3.ResponseBody] stream is closed.
     */
    suspend fun downloadImage(imageUrl: String): Bitmap = withContext(Dispatchers.IO) {
        val responseBody = imageApiService.downloadImage(imageUrl)
        responseBody.use { body ->
            ensureActive()
            body.byteStream().use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
                    ?: throw IllegalStateException("Decoded bitmap is null for URL: $imageUrl")
            }
        }
    }

    /**
     * Processes [source] with [Filter.apply] on [Dispatchers.Default] to keep the main thread responsive.
     */
    suspend fun applyFilter(source: Bitmap): Bitmap = withContext(Dispatchers.Default) {
        ensureActive()
        Filter.apply(source)
    }
}
