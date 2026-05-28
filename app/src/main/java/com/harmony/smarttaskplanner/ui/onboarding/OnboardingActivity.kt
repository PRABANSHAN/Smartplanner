package com.harmony.smarttaskplanner.ui.onboarding

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.tabs.TabLayoutMediator
import com.harmony.smarttaskplanner.databinding.ActivityOnboardingBinding

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = OnboardingPagerAdapter(this)
        binding.viewPager.adapter = adapter

        // Bind TabLayout with ViewPager2 for page indicators
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { _, _ -> }.attach()
        
        // Optional: Add smooth page transformer
        binding.viewPager.setPageTransformer { page, position ->
            page.apply {
                val absPos = Math.abs(position)
                alpha = 1f - absPos
                scaleX = 0.8f + (1f - absPos) * 0.2f
                scaleY = 0.8f + (1f - absPos) * 0.2f
            }
        }
    }
}
