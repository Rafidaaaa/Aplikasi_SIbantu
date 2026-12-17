package com.example.aplikasi_sibantu.ui.provider

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.data.auth.AuthRepositoryProvider
import com.example.aplikasi_sibantu.databinding.ActivityProviderSubmittedBinding
import com.example.aplikasi_sibantu.ui.main.MainActivity

class ProviderSubmittedActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProviderSubmittedBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityProviderSubmittedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        bindSubmittedInfo()

        binding.btnGoHome.setOnClickListener {
            goToHome()
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    goToHome()
                }
            },
        )
    }

    private fun applySystemBarInsets() {
        val baseTopMargin =
            (binding.layoutTopBrand.layoutParams as ViewGroup.MarginLayoutParams).topMargin
        val baseBottomMargin =
            (binding.btnGoHome.layoutParams as ViewGroup.MarginLayoutParams).bottomMargin

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootProviderSubmitted) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            binding.layoutTopBrand.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = baseTopMargin + statusBarTop
            }
            binding.btnGoHome.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = baseBottomMargin + navBarBottom
            }
            insets
        }
    }

    private fun bindSubmittedInfo() {
        val currentUser = AuthRepositoryProvider.get(this).getCurrentUser()

        val fullName = intent.getStringExtra(EXTRA_FULL_NAME)
            ?.takeIf { it.isNotBlank() }
            ?: currentUser?.fullName
            ?: ""

        val district = intent.getStringExtra(EXTRA_DISTRICT)
            ?.takeIf { it.isNotBlank() }
            ?: getString(R.string.provider_district_bengkalis)

        binding.tvSubmittedName.text = fullName
        binding.tvSubmittedMeta.text = getString(R.string.provider_submitted_meta, district)
    }

    private fun goToHome() {
        val homeIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    companion object {
        const val EXTRA_FULL_NAME = "extra_full_name"
        const val EXTRA_DISTRICT = "extra_district"
    }
}
