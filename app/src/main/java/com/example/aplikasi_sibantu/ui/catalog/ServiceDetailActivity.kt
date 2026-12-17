package com.example.aplikasi_sibantu.ui.catalog

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.lifecycle.lifecycleScope
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.core.util.RemoteImageLoader
import com.example.aplikasi_sibantu.core.util.SiBantuFormatters
import com.example.aplikasi_sibantu.data.catalog.CatalogRepository
import com.example.aplikasi_sibantu.data.catalog.CatalogRepositoryProvider
import com.example.aplikasi_sibantu.data.catalog.CatalogResult
import com.example.aplikasi_sibantu.data.remote.model.ServiceDto
import com.example.aplikasi_sibantu.databinding.ActivityServiceDetailBinding
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToLong

class ServiceDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServiceDetailBinding
    private lateinit var catalogRepository: CatalogRepository

    private var serviceId: Long = -1L
    private var loadedProviderProfileId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityServiceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        catalogRepository = CatalogRepositoryProvider.get(this)
        serviceId = intent.getLongExtra(EXTRA_SERVICE_ID, -1L)

        applySystemBarInsets()
        setupActions()

        if (serviceId <= 0L) {
            showError("ID layanan tidak valid.")
        } else {
            loadServiceDetail()
        }
    }

    private fun applySystemBarInsets() {
        val baseBackTop = (binding.btnBack.layoutParams as ViewGroup.MarginLayoutParams).topMargin
        val baseFooterBottom = binding.layoutFooter.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootServiceDetail) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            binding.btnBack.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = baseBackTop + statusBarTop
            }
            binding.layoutFooter.setPadding(
                binding.layoutFooter.paddingLeft,
                binding.layoutFooter.paddingTop,
                binding.layoutFooter.paddingRight,
                baseFooterBottom + navBarBottom,
            )
            insets
        }
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { loadServiceDetail() }

        val openProvider = View.OnClickListener {
            val profileId = loadedProviderProfileId
            if (profileId != null && profileId > 0L) {
                val intent = Intent(this, ProviderDetailActivity::class.java).apply {
                    putExtra(ProviderDetailActivity.EXTRA_PROVIDER_PROFILE_ID, profileId)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "Profil penyedia tidak tersedia.", Toast.LENGTH_SHORT).show()
            }
        }
        binding.cardProviderSummary.setOnClickListener(openProvider)
        binding.btnViewProvider.setOnClickListener(openProvider)
    }

    private fun loadServiceDetail() {
        showLoading()
        lifecycleScope.launch {
            when (val result = catalogRepository.getServiceDetail(serviceId)) {
                is CatalogResult.Success -> {
                    bindService(result.data)
                    showContent()
                }
                is CatalogResult.Error -> {
                    showError(result.message)
                }
            }
        }
    }

    private fun bindService(service: ServiceDto) {
        loadedProviderProfileId = service.resolvedProviderProfileId

        val categoryName = service.category?.name.orEmpty().trim()
        val style = CategoryStyleMapper.styleFor(categoryName)
        binding.boxHeroImage.setBackgroundColor(
            ContextCompat.getColor(this, style.backgroundColorRes),
        )
        binding.ivHeroPlaceholderIcon.setImageResource(style.iconRes)

        if (!service.imageUrl.isNullOrBlank()) {
            binding.ivServiceHero.visibility = View.VISIBLE
            RemoteImageLoader.load(
                scope = lifecycleScope,
                imageView = binding.ivServiceHero,
                rawUrl = service.imageUrl,
                fallbackRes = android.R.color.transparent,
            )
        } else {
            binding.ivServiceHero.tag = null
            binding.ivServiceHero.setImageDrawable(null)
            binding.ivServiceHero.visibility = View.GONE
        }

        if (categoryName.isNotEmpty()) {
            binding.tvCategoryPill.visibility = View.VISIBLE
            binding.tvCategoryPill.text = categoryName
        } else {
            binding.tvCategoryPill.visibility = View.GONE
        }

        if (service.isReady) {
            binding.tvReadyBadge.text = getString(R.string.home_badge_ready)
            binding.tvReadyBadge.setBackgroundResource(R.drawable.bg_badge_ready)
            binding.tvReadyBadge.setTextColor(ContextCompat.getColor(this, R.color.sibantu_success))
        } else {
            binding.tvReadyBadge.text = getString(R.string.home_badge_not_ready)
            binding.tvReadyBadge.setBackgroundResource(R.drawable.bg_badge_not_ready)
            binding.tvReadyBadge.setTextColor(
                ContextCompat.getColor(this, R.color.sibantu_text_secondary),
            )
        }

        binding.tvServiceName.text = service.name.orEmpty().trim()
        binding.tvServicePrice.text = SiBantuFormatters.formatRupiah(service.price.roundToLong())

        val unit = service.priceUnit?.trim().orEmpty()
        if (unit.isNotEmpty()) {
            binding.tvServicePriceUnit.visibility = View.VISIBLE
            binding.tvServicePriceUnit.text = unit
        } else {
            binding.tvServicePriceUnit.visibility = View.GONE
        }

        binding.tvServiceDescription.text = service.description?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: getString(R.string.service_detail_no_desc)

        val provider = service.provider
        if (provider != null) {
            binding.cardProviderSummary.visibility = View.VISIBLE
            binding.btnViewProvider.isEnabled = (loadedProviderProfileId ?: 0L) > 0L

            RemoteImageLoader.load(
                scope = lifecycleScope,
                imageView = binding.ivProviderAvatar,
                rawUrl = provider.photoUrl,
                fallbackRes = R.drawable.ic_avatar_default,
            )

            binding.tvProviderName.text = provider.name?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: getString(R.string.catalog_provider_verified_short)
            binding.tvProviderArea.text = provider.formatPublicArea()
            binding.tvProviderRating.text = if (provider.totalReviews > 0 && provider.averageRating > 0.0) {
                val formatted = String.format(Locale.US, "%.1f", provider.averageRating)
                "$formatted ${getString(R.string.catalog_review_count, provider.totalReviews)}"
            } else {
                getString(R.string.catalog_rating_new)
            }
        } else {
            binding.cardProviderSummary.visibility = View.GONE
            binding.btnViewProvider.isEnabled = false
        }
    }

    private fun showLoading() {
        binding.progressLoading.visibility = View.VISIBLE
        binding.scrollContent.visibility = View.GONE
        binding.layoutFooter.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
    }

    private fun showContent() {
        binding.progressLoading.visibility = View.GONE
        binding.scrollContent.visibility = View.VISIBLE
        binding.layoutFooter.visibility = View.VISIBLE
        binding.layoutError.visibility = View.GONE
    }

    private fun showError(message: String) {
        binding.progressLoading.visibility = View.GONE
        binding.scrollContent.visibility = View.GONE
        binding.layoutFooter.visibility = View.GONE
        binding.layoutError.visibility = View.VISIBLE
        binding.tvErrorMessage.text = message
    }

    companion object {
        const val EXTRA_SERVICE_ID = "extra_service_id"
    }
}
