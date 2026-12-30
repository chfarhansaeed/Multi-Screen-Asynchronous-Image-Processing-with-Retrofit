package com.example.dogcatimageapp.ui

import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.dogcatimageapp.data.repository.ImageRepository
import com.example.dogcatimageapp.databinding.ActivityCatBinding
import com.example.dogcatimageapp.util.ErrorUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CatActivity : AppCompatActivity() {

    @Inject
    lateinit var imageRepository: ImageRepository

    private lateinit var binding: ActivityCatBinding
    private var currentBitmap: Bitmap? = null
    private var activeJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        setupListeners()
        loadCatImage()
    }

    private fun setupListeners() {
        binding.btnApplyCatFilter.setOnClickListener {
            val bitmapToFilter = currentBitmap ?: return@setOnClickListener
            applyFilterToCurrentImage(bitmapToFilter)
        }

        binding.btnBackDog.setOnClickListener {
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun loadCatImage() {
        activeJob?.cancel()
        activeJob = lifecycleScope.launch {
            setLoadingState(isLoading = true)
            try {
                val bitmap = imageRepository.downloadImage(CAT_IMAGE_URL)
                currentBitmap = bitmap
                binding.imageViewCat.setImageBitmap(bitmap)
            } catch (e: Exception) {
                ErrorUtils.handleImageError(this@CatActivity, e)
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
                binding.imageViewCat.setImageBitmap(filteredBitmap)
            } catch (e: Exception) {
                ErrorUtils.handleImageError(this@CatActivity, e)
            } finally {
                setLoadingState(isLoading = false, hasBitmap = currentBitmap != null)
            }
        }
    }

    private fun setLoadingState(isLoading: Boolean, hasBitmap: Boolean = false) {
        binding.progressBarCat.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnApplyCatFilter.isEnabled = !isLoading && hasBitmap
    }

    override fun onDestroy() {
        // Immediately cancel any active network or filter coroutine and release Bitmap references for GC.
        activeJob?.cancel()
        activeJob = null
        binding.imageViewCat.setImageDrawable(null)
        currentBitmap = null
        super.onDestroy()
    }

    companion object {
        private const val CAT_IMAGE_URL = "https://http.cat/200.jpg"
    }
}
