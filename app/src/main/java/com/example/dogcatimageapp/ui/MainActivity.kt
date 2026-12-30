package com.example.dogcatimageapp.ui

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.dogcatimageapp.data.repository.ImageRepository
import com.example.dogcatimageapp.databinding.ActivityMainBinding
import com.example.dogcatimageapp.util.ErrorUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var imageRepository: ImageRepository

    private lateinit var binding: ActivityMainBinding
    private var currentBitmap: Bitmap? = null
    private var activeJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        loadDogImage()
    }

    private fun setupListeners() {
        binding.btnApplyFilter.setOnClickListener {
            val bitmapToFilter = currentBitmap ?: return@setOnClickListener
            applyFilterToCurrentImage(bitmapToFilter)
        }

        binding.btnNextCat.setOnClickListener {
            startActivity(Intent(this, CatActivity::class.java))
        }
    }

    private fun loadDogImage() {
        activeJob?.cancel()
        activeJob = lifecycleScope.launch {
            setLoadingState(isLoading = true)
            try {
                val bitmap = imageRepository.downloadImage(DOG_IMAGE_URL)
                currentBitmap = bitmap
                binding.imageViewDog.setImageBitmap(bitmap)
            } catch (e: Exception) {
                ErrorUtils.handleImageError(this@MainActivity, e)
            } finally {
                setLoadingState(isLoading = false, hasBitmap = currentBitmap != null)
            }
        }
    }

    private fun applyFilterToCurrentImage(source: Bitmap) {
        activeJob?.cancel()
        activeJob = lifecycleScope.launch {
            setLoadingState(isLoading = true)
            try {
                val filteredBitmap = imageRepository.applyFilter(source)
                currentBitmap = filteredBitmap
                binding.imageViewDog.setImageBitmap(filteredBitmap)
            } catch (e: Exception) {
                ErrorUtils.handleImageError(this@MainActivity, e)
            } finally {
                setLoadingState(isLoading = false, hasBitmap = currentBitmap != null)
            }
        }
    }

    private fun setLoadingState(isLoading: Boolean, hasBitmap: Boolean = false) {
        binding.progressBarDog.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnApplyFilter.isEnabled = !isLoading && hasBitmap
    }

    override fun onDestroy() {
        activeJob?.cancel()
        activeJob = null
        binding.imageViewDog.setImageDrawable(null)
        currentBitmap = null
        super.onDestroy()
    }

    companion object {
        private const val DOG_IMAGE_URL = "https://http.dog/200.jpg"
    }
}
