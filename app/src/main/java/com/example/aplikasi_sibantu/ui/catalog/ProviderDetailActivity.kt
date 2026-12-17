package com.example.aplikasi_sibantu.ui.catalog

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.core.util.RemoteImageLoader
import com.example.aplikasi_sibantu.data.catalog.CatalogRepository
import com.example.aplikasi_sibantu.data.catalog.CatalogRepositoryProvider
import com.example.aplikasi_sibantu.data.catalog.CatalogResult
import com.example.aplikasi_sibantu.data.remote.model.ProviderDto
import com.example.aplikasi_sibantu.data.remote.model.ReviewDto
import com.example.aplikasi_sibantu.databinding.ActivityProviderDetailBinding
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.util.Locale

class ProviderDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProviderDetailBinding
    private lateinit var catalogRepository: CatalogRepository
    private lateinit var serviceAdapter: ServiceListAdapter
    private lateinit var reviewAdapter: ReviewAdapter

    private var providerProfileId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityProviderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        catalogRepository = CatalogRepositoryProvider.get(this)
        providerProfileId = intent.getLongExtra(EXTRA_PROVIDER_PROFILE_ID, -1L)

        applySystemBarInsets()
        setupLists()
        binding.btnBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { loadProviderDetail() }

        if (providerProfileId <= 0L) {
            showError("ID profil penyedia tidak valid.")
        } else {
            loadProviderDetail()
        }
    }

    private fun applySystemBarInsets() {
        val baseBackTop = (binding.btnBack.layoutParams as ViewGroup.MarginLayoutParams).topMargin
        val baseHeaderTop = binding.headerContent.paddingTop
        val baseScrollBottom = binding.scrollContent.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootProviderDetail) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            binding.btnBack.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = baseBackTop + statusBarTop
            }
            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseHeaderTop + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            binding.scrollContent.setPadding(
                binding.scrollContent.paddingLeft,
                binding.scrollContent.paddingTop,
                binding.scrollContent.paddingRight,
                baseScrollBottom + navBarBottom,
            )
            insets
        }
    }

    private fun setupLists() {
        serviceAdapter = ServiceListAdapter(emptyList(), lifecycleScope) { service ->
            val intent = Intent(this, ServiceDetailActivity::class.java).apply {
                putExtra(ServiceDetailActivity.EXTRA_SERVICE_ID, service.id)
            }
            startActivity(intent)
        }
        binding.rvProviderServices.layoutManager = LinearLayoutManager(this)
        binding.rvProviderServices.adapter = serviceAdapter

        reviewAdapter = ReviewAdapter(emptyList())
        binding.rvProviderReviews.layoutManager = LinearLayoutManager(this)
        binding.rvProviderReviews.adapter = reviewAdapter
    }

    private fun loadProviderDetail() {
        showLoading()
        lifecycleScope.launch {
            val detailDeferred = async { catalogRepository.getProviderDetail(providerProfileId) }
            val reviewsDeferred = async { catalogRepository.getProviderReviews(providerProfileId) }

            when (val detailResult = detailDeferred.await()) {
                is CatalogResult.Success -> {
                    val reviews = when (val rev = reviewsDeferred.await()) {
                        is CatalogResult.Success -> rev.data
                        is CatalogResult.Error -> emptyList()
                    }
                    bindProvider(detailResult.data, reviews)
                    showContent()
                }
                is CatalogResult.Error -> {
                    reviewsDeferred.cancel()
                    showError(detailResult.message)
                }
            }
        }
    }

    private fun bindProvider(provider: ProviderDto, reviews: List<ReviewDto>) {
        RemoteImageLoader.load(
            scope = lifecycleScope,
            imageView = binding.ivProviderAvatar,
            rawUrl = provider.photoUrl,
            fallbackRes = R.drawable.ic_avatar_default,
        )

        binding.tvProviderName.text = provider.name?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: getString(R.string.catalog_provider_verified_short)

        // Hanya tampilkan wilayah publik (desa/kecamatan/kota), bukan alamat jalan detail atau koordinat pribadi
        val publicArea = provider.formatPublicArea()
        binding.tvProviderLocation.text = publicArea

        if (provider.isReady) {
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

        binding.tvStatRating.text = if (provider.totalReviews > 0 && provider.averageRating > 0.0) {
            String.format(Locale.US, "%.1f", provider.averageRating)
        } else {
            getString(R.string.catalog_rating_new)
        }
        binding.tvStatReviews.text = provider.totalReviews.toString()

        val activeServices = provider.services.orEmpty().filter { it.isActive }
        binding.tvStatServices.text = activeServices.size.toString()

        val desc = provider.description?.trim().orEmpty()
        binding.sectionAbout.visibility = if (desc.isNotEmpty()) View.VISIBLE else View.GONE
        binding.tvProviderDescription.text = desc

        val skills = provider.skills?.trim().orEmpty()
        binding.sectionSkills.visibility = if (skills.isNotEmpty()) View.VISIBLE else View.GONE
        binding.tvProviderSkills.text = skills

        val exp = provider.workExperience?.trim().orEmpty()
        binding.sectionExperience.visibility = if (exp.isNotEmpty()) View.VISIBLE else View.GONE
        binding.tvProviderExperience.text = exp

        val serviceArea = provider.serviceArea?.trim().orEmpty()
        binding.tvProviderServiceArea.text = if (serviceArea.isNotEmpty()) {
            "$serviceArea ($publicArea)"
        } else {
            publicArea
        }

        if (activeServices.isEmpty()) {
            binding.rvProviderServices.visibility = View.GONE
            binding.tvNoServices.visibility = View.VISIBLE
        } else {
            binding.tvNoServices.visibility = View.GONE
            binding.rvProviderServices.visibility = View.VISIBLE
            serviceAdapter.updateItems(activeServices)
        }

        if (reviews.isEmpty()) {
            binding.rvProviderReviews.visibility = View.GONE
            binding.tvNoReviews.visibility = View.VISIBLE
        } else {
            binding.tvNoReviews.visibility = View.GONE
            binding.rvProviderReviews.visibility = View.VISIBLE
            reviewAdapter.updateItems(reviews)
        }
    }

    private fun showLoading() {
        binding.progressLoading.visibility = View.VISIBLE
        binding.scrollContent.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
    }

    private fun showContent() {
        binding.progressLoading.visibility = View.GONE
        binding.scrollContent.visibility = View.VISIBLE
        binding.layoutError.visibility = View.GONE
    }

    private fun showError(message: String) {
        binding.progressLoading.visibility = View.GONE
        binding.scrollContent.visibility = View.GONE
        binding.layoutError.visibility = View.VISIBLE
        binding.tvErrorMessage.text = message
    }

    companion object {
        const val EXTRA_PROVIDER_PROFILE_ID = "extra_provider_profile_id"
    }
}
