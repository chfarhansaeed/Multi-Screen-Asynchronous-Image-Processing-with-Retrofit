package com.example.dogcatimageapp.util

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.min

/**
 * CPU-intensive bitmap pixel-manipulation filter utilities.
 */
object Filter {

    /**
     * Applies a warm sepia-tone pixel filter to [source] and returns a new [Bitmap].
     * Intended to be invoked on a background CPU dispatcher ([kotlinx.coroutines.Dispatchers.Default]).
     */
    fun apply(source: Bitmap): Bitmap {
        val width = source.width
        val height = source.height
        val pixels = IntArray(width * height)
        source.getPixels(pixels, 0, width, 0, 0, width, height)

        for (i in pixels.indices) {
            val pixel = pixels[i]
            val alpha = Color.alpha(pixel)
            val red = Color.red(pixel)
            val green = Color.green(pixel)
            val blue = Color.blue(pixel)

            val newRed = min(255, (0.393 * red + 0.769 * green + 0.189 * blue).toInt())
            val newGreen = min(255, (0.349 * red + 0.686 * green + 0.168 * blue).toInt())
            val newBlue = min(255, (0.272 * red + 0.534 * green + 0.131 * blue).toInt())

            pixels[i] = Color.argb(alpha, newRed, newGreen, newBlue)
        }

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        output.setPixels(pixels, 0, width, 0, 0, width, height)
        return output
    }
}
