package com.example.aplikasi_sibantu.ui.provider

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.databinding.ActivityProviderPlaceholderBinding

/**
 * Halaman kosong sementara untuk menu-menu di Dashboard & Profil Mode Penyedia
 * yang akan dilengkapi pada tahap berikutnya.
 */
class ProviderPlaceholderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProviderPlaceholderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityProviderPlaceholderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        binding.btnBack.setOnClickListener { finish() }

        val (titleRes, descRes, iconRes) = when (intent.getStringExtra(EXTRA_MODE)) {
            MODE_MANAGE_AREA -> Triple(
                R.string.provider_placeholder_area_title,
                R.string.provider_placeholder_area_desc,
                R.drawable.ic_location,
            )
            MODE_BUSINESS_INFO -> Triple(
                R.string.provider_profile_menu_business_info,
                R.string.provider_placeholder_business_desc,
                R.drawable.ic_storefront,
            )
            MODE_COMPLAINTS -> Triple(
                R.string.provider_profile_menu_complaints,
                R.string.provider_placeholder_complaints_desc,
                R.drawable.ic_support_headset,
            )
            MODE_TERMS -> Triple(
                R.string.provider_profile_menu_terms,
                R.string.provider_placeholder_terms_desc,
                R.drawable.ic_menu_terms,
            )
            MODE_PRIVACY -> Triple(
                R.string.provider_profile_menu_privacy,
                R.string.provider_placeholder_privacy_desc,
                R.drawable.ic_privacy_shield,
            )
            else -> Triple(
                R.string.provider_placeholder_area_title,
                R.string.provider_placeholder_area_desc,
                R.drawable.ic_location,
            )
        }

        val title = getString(titleRes)
        binding.tvPlaceholderHeaderTitle.text = title
        binding.tvPlaceholderTitle.text = title
        binding.tvPlaceholderDesc.text = getString(descRes)
        binding.ivPlaceholderIcon.setImageResource(iconRes)
    }

    private fun applySystemBarInsets() {
        val baseHeaderTop = binding.headerContent.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootPlaceholder) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseHeaderTop + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            insets
        }
    }

    companion object {
        private const val EXTRA_MODE = "extra_provider_placeholder_mode"
        const val MODE_MANAGE_AREA = "manage_area"
        const val MODE_BUSINESS_INFO = "business_info"
        const val MODE_COMPLAINTS = "complaints"
        const val MODE_TERMS = "terms"
        const val MODE_PRIVACY = "privacy"

        fun createIntent(context: Context, mode: String): Intent {
            return Intent(context, ProviderPlaceholderActivity::class.java).apply {
                putExtra(EXTRA_MODE, mode)
            }
        }
    }
}
