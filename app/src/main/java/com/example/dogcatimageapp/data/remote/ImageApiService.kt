package com.example.dogcatimageapp.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Streaming
import retrofit2.http.Url

/**
 * Retrofit API service for streaming remote images as raw [ResponseBody] instances.
 */
interface ImageApiService {

    /**
     * Downloads an image from a dynamic [imageUrl] without buffering the entire payload
     * into memory at once. Callers must close the returned [ResponseBody].
     */
    @Streaming
    @GET
    suspend fun downloadImage(@Url imageUrl: String): ResponseBody
}
