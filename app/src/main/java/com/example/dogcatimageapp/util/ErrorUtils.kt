package com.example.dogcatimageapp.util

import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Shared coroutine-safe error handler for network and bitmap processing failures.
 */
object ErrorUtils {

    /**
     * Shows a user-friendly [Toast] for [throwable], while rethrowing [CancellationException]
     * so structured concurrency and lifecycle-aware cancellation propagate normally.
     */
    fun handleImageError(context: Context, throwable: Throwable) {
        if (throwable is CancellationException) throw throwable

        val message = when (throwable) {
            is HttpException -> "Server error (${throwable.code()}): Unable to download image."
            is IOException -> "Network error: Please check your internet connection."
            else -> "Error: ${throwable.localizedMessage ?: "Failed to load or filter image."}"
        }
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }
}
