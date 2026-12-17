package com.example.aplikasi_sibantu.ui.splash

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.databinding.ActivityOnboardingBinding
import com.example.aplikasi_sibantu.ui.main.MainActivity

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var onboardingItems: List<OnboardingItem>

    private val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            super.onPageSelected(position)
            updateControlsForPage(position)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        setupViewPager()
        setupButtons()
        setupBackPress()
    }

    private fun applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.contentContainer) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom,
            )
            insets
        }
    }

    private fun setupViewPager() {
        onboardingItems = listOf(
            OnboardingItem(
                titleDark = getString(R.string.onboarding_1_title_dark),
                titlePrimary = getString(R.string.onboarding_1_title_primary),
                description = getString(R.string.onboarding_1_desc),
                illustrationRes = R.drawable.img_onboarding_1,
            ),
            OnboardingItem(
                titleDark = getString(R.string.onboarding_2_title_dark),
                titlePrimary = getString(R.string.onboarding_2_title_primary),
                description = getString(R.string.onboarding_2_desc),
                illustrationRes = R.drawable.img_onboarding_2,
            ),
            OnboardingItem(
                titleDark = getString(R.string.onboarding_3_title_dark),
                titlePrimary = getString(R.string.onboarding_3_title_primary),
                description = getString(R.string.onboarding_3_desc),
                illustrationRes = R.drawable.img_onboarding_3,
            ),
        )

        binding.viewPager.adapter = OnboardingAdapter(onboardingItems)
        binding.viewPager.registerOnPageChangeCallback(pageChangeCallback)
        updateControlsForPage(0)
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener {
            val current = binding.viewPager.currentItem
            if (current > 0) {
                binding.viewPager.setCurrentItem(current - 1, true)
            }
        }

        binding.tvSkip.setOnClickListener {
            openHomeAsGuest()
        }

        binding.btnNext.setOnClickListener {
            val current = binding.viewPager.currentItem
            if (current < onboardingItems.lastIndex) {
                binding.viewPager.setCurrentItem(current + 1, true)
            } else {
                openHomeAsGuest()
            }
        }
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val current = binding.viewPager.currentItem
                    if (current > 0) {
                        binding.viewPager.setCurrentItem(current - 1, true)
                    } else {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            },
        )
    }

    private fun updateControlsForPage(position: Int) {
        val isFirstPage = position == 0
        val isLastPage = position == onboardingItems.lastIndex

        // Baris atas sesuai U02, U03, U04:
        // Hal 1: kiri "1 dari 3", kanan "Lewati"
        // Hal 2: kiri tombol kembali, kanan "Lewati"
        // Hal 3: kiri tombol kembali, kanan "3 dari 3"
        binding.tvStepLeft.visibility = if (isFirstPage) View.VISIBLE else View.GONE
        binding.btnBack.visibility = if (isFirstPage) View.GONE else View.VISIBLE
        binding.tvSkip.visibility = if (isLastPage) View.GONE else View.VISIBLE
        binding.tvStepRight.visibility = if (isLastPage) View.VISIBLE else View.GONE

        binding.btnNext.text = getString(
            if (isLastPage) R.string.onboarding_start else R.string.onboarding_next,
        )
    }

    private fun openHomeAsGuest() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        binding.viewPager.unregisterOnPageChangeCallback(pageChangeCallback)
        super.onDestroy()
    }
}
