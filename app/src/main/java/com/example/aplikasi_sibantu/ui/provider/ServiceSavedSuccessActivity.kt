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
import com.example.aplikasi_sibantu.core.util.SiBantuFormatters
import com.example.aplikasi_sibantu.databinding.ActivityServiceSavedSuccessBinding
import com.example.aplikasi_sibantu.databinding.ItemSavedServiceSummaryBinding

/**
 * Layar konfirmasi Layanan Berhasil Ditambahkan sesuai docs/desain/24_layanan_berhasil.png.
 */
class ServiceSavedSuccessActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServiceSavedSuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityServiceSavedSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        bindSummary()
        setupActions()
    }

    private fun applySystemBarInsets() {
        val baseTop = binding.layoutBrandHeader.paddingTop
        val baseFooterBottom = binding.layoutFooterButtons.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootServiceSaved) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            binding.layoutBrandHeader.setPadding(
                binding.layoutBrandHeader.paddingLeft,
                baseTop + statusBarTop,
                binding.layoutBrandHeader.paddingRight,
                binding.layoutBrandHeader.paddingBottom,
            )
            binding.layoutFooterButtons.setPadding(
                binding.layoutFooterButtons.paddingLeft,
                binding.layoutFooterButtons.paddingTop,
                binding.layoutFooterButtons.paddingRight,
                baseFooterBottom + navBarBottom,
            )
            insets
        }
    }

    private fun bindSummary() {
        val categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME).orEmpty().ifBlank { "Layanan" }
        val categoryIcon = intent.getStringExtra(EXTRA_CATEGORY_ICON)
        val names = intent.getStringArrayListExtra(EXTRA_NAMES).orEmpty()
        val prices = intent.getLongArrayExtra(EXTRA_PRICES) ?: LongArray(0)
        val units = intent.getStringArrayListExtra(EXTRA_UNITS).orEmpty()

        val count = names.size.coerceAtLeast(1)
        binding.tvSavedSubtitle.text = getString(R.string.service_saved_subtitle, count)
        binding.tvSummaryBadge.text = getString(R.string.service_saved_summary_badge, categoryName, count)

        val iconStyle = ProviderCategoryIconMapper.styleFor(categoryName, categoryIcon)
        binding.containerSavedItems.removeAllViews()

        for (i in names.indices) {
            val row = ItemSavedServiceSummaryBinding.inflate(
                layoutInflater,
                binding.containerSavedItems,
                false,
            )
            row.boxSavedCatIcon.setBackgroundResource(iconStyle.backgroundRes)
            row.ivSavedCatIcon.setImageResource(iconStyle.iconRes)
            row.tvSavedItemName.text = names[i]

            val price = prices.getOrNull(i) ?: 0L
            val unit = units.getOrNull(i).orEmpty()
            val formattedPrice = SiBantuFormatters.formatRupiah(price)
            row.tvSavedItemPrice.text = if (unit.isNotBlank()) "$formattedPrice / $unit" else formattedPrice

            binding.containerSavedItems.addView(row.root)
        }
    }

    private fun setupActions() {
        binding.btnViewMyServices.setOnClickListener {
            val dashboardIntent = Intent(this, ProviderMainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val servicesIntent = ProviderServicesActivity.createIntent(this)
            startActivities(arrayOf(dashboardIntent, servicesIntent))
            finish()
        }

        binding.btnBackToDashboard.setOnClickListener {
            val intent = Intent(this, ProviderMainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }
    }

    companion object {
        private const val EXTRA_CATEGORY_NAME = "extra_saved_cat_name"
        private const val EXTRA_CATEGORY_ICON = "extra_saved_cat_icon"
        private const val EXTRA_NAMES = "extra_saved_names"
        private const val EXTRA_PRICES = "extra_saved_prices"
        private const val EXTRA_UNITS = "extra_saved_units"

        fun createIntent(
            context: Context,
            categoryName: String,
            categoryIcon: String?,
            serviceNames: ArrayList<String>,
            servicePrices: LongArray,
            serviceUnits: ArrayList<String>,
        ): Intent {
            return Intent(context, ServiceSavedSuccessActivity::class.java).apply {
                putExtra(EXTRA_CATEGORY_NAME, categoryName)
                putExtra(EXTRA_CATEGORY_ICON, categoryIcon.orEmpty())
                putStringArrayListExtra(EXTRA_NAMES, serviceNames)
                putExtra(EXTRA_PRICES, servicePrices)
                putStringArrayListExtra(EXTRA_UNITS, serviceUnits)
            }
        }
    }
}
