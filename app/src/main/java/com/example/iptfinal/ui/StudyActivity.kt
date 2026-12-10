package com.example.iptfinal.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.iptfinal.adapter.StudyPagerAdapter
import com.example.iptfinal.databinding.ActivityStudyBinding
import com.example.iptfinal.repository.FlashcardRepository
import kotlinx.coroutines.launch

class StudyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudyBinding
    private val repository = FlashcardRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        loadFlashcards()

        binding.btnBack.setOnClickListener {
            val current = binding.viewPagerStudy.currentItem
            if (current > 0) {
                binding.viewPagerStudy.currentItem = current - 1
            }
        }

        binding.btnNext.setOnClickListener {
            val current = binding.viewPagerStudy.currentItem
            val lastIndex = (binding.viewPagerStudy.adapter?.itemCount ?: 1) - 1

            if (current < lastIndex) {
                binding.viewPagerStudy.currentItem = current + 1
            } else {
                Toast.makeText(this, "Finished all flashcards!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        binding.viewPagerStudy.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateCounter(position)
                updateButtonStates(position)
            }
        })
    }

    private fun loadFlashcards() {
        lifecycleScope.launch {
            repository.getFlashcards()
                .onSuccess { list ->
                    if (list.isEmpty()) {
                        Toast.makeText(this@StudyActivity, "No flashcards available", Toast.LENGTH_SHORT).show()
                        finish()
                        return@onSuccess
                    }
                    binding.viewPagerStudy.adapter = StudyPagerAdapter(list)
                    updateCounter(0)
                    updateButtonStates(0)
                }
                .onFailure {
                    Toast.makeText(this@StudyActivity, "Failed to load flashcards", Toast.LENGTH_SHORT).show()
                    finish()
                }
        }
    }

    private fun updateCounter(position: Int) {
        val total = binding.viewPagerStudy.adapter?.itemCount ?: 0
        if (total > 0) {
            binding.tvCounter.text = "${position + 1} / $total"
        }
    }

    private fun updateButtonStates(position: Int) {
        val total = binding.viewPagerStudy.adapter?.itemCount ?: 0

        binding.btnBack.isEnabled = position > 0
        binding.btnBack.alpha = if (position > 0) 1.0f else 0.3f

        binding.btnNext.text = if (position == total - 1) "Finish" else "Next"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}