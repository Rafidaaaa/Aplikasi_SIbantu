package com.example.aplikasi_sibantu.ui.catalog

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.data.catalog.CatalogRepository
import com.example.aplikasi_sibantu.data.catalog.CatalogRepositoryProvider
import com.example.aplikasi_sibantu.data.catalog.CatalogResult
import com.example.aplikasi_sibantu.databinding.ActivityServiceListBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ServiceListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServiceListBinding
    private lateinit var catalogRepository: CatalogRepository
    private lateinit var serviceAdapter: ServiceListAdapter
    private lateinit var providerAdapter: ProviderListAdapter

    private var categoryId: Long? = null
    private var categoryName: String? = null
    private var activeTab: Int = TAB_SERVICES
    private var readyOnly: Boolean = false
    private var currentQuery: String = ""
    private var searchDebounceJob: Job? = null
    private var loadJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityServiceListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        catalogRepository = CatalogRepositoryProvider.get(this)

        val rawCategoryId = intent.getLongExtra(EXTRA_CATEGORY_ID, -1L)
        categoryId = if (rawCategoryId > 0L) rawCategoryId else null
        categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME)?.trim()?.takeIf { it.isNotEmpty() }
        currentQuery = intent.getStringExtra(EXTRA_INITIAL_QUERY)?.trim().orEmpty()
        activeTab = if (categoryId != null) {
            TAB_SERVICES
        } else {
            intent.getIntExtra(EXTRA_INITIAL_TAB, TAB_SERVICES)
        }

        applySystemBarInsets()
        setupAdapters()
        setupViews()
        updateHeaderAndFilterUi()
        loadCurrentData()
    }

    private fun applySystemBarInsets() {
        val baseHeaderTop = binding.headerContent.paddingTop
        val baseListBottom = binding.rvCatalog.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootServiceList) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseHeaderTop + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            binding.rvCatalog.setPadding(
                binding.rvCatalog.paddingLeft,
                binding.rvCatalog.paddingTop,
                binding.rvCatalog.paddingRight,
                baseListBottom + navBarBottom,
            )
            insets
        }
    }

    private fun setupAdapters() {
        serviceAdapter = ServiceListAdapter(emptyList(), lifecycleScope) { service ->
            val intent = Intent(this, ServiceDetailActivity::class.java).apply {
                putExtra(ServiceDetailActivity.EXTRA_SERVICE_ID, service.id)
            }
            startActivity(intent)
        }

        providerAdapter = ProviderListAdapter(emptyList(), lifecycleScope) { provider ->
            val intent = Intent(this, ProviderDetailActivity::class.java).apply {
                putExtra(ProviderDetailActivity.EXTRA_PROVIDER_PROFILE_ID, provider.resolvedProfileId)
            }
            startActivity(intent)
        }

        binding.rvCatalog.layoutManager = LinearLayoutManager(this)
    }

    private fun setupViews() {
        binding.btnBack.setOnClickListener { finish() }

        if (currentQuery.isNotEmpty()) {
            binding.etSearch.setText(currentQuery)
            binding.etSearch.setSelection(currentQuery.length)
        }

        binding.etSearch.doAfterTextChanged { editable ->
            val newQuery = editable?.toString()?.trim().orEmpty()
            if (newQuery == currentQuery) return@doAfterTextChanged
            currentQuery = newQuery
            searchDebounceJob?.cancel()
            searchDebounceJob = lifecycleScope.launch {
                delay(SEARCH_DEBOUNCE_MS)
                if (activeTab == TAB_SERVICES) {
                    loadCurrentData()
                }
            }
        }

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchDebounceJob?.cancel()
                currentQuery = binding.etSearch.text?.toString()?.trim().orEmpty()
                if (activeTab == TAB_SERVICES) {
                    loadCurrentData()
                }
                true
            } else {
                false
            }
        }

        binding.tabServices.setOnClickListener {
            if (activeTab != TAB_SERVICES) {
                activeTab = TAB_SERVICES
                updateHeaderAndFilterUi()
                loadCurrentData()
            }
        }

        binding.tabProviders.setOnClickListener {
            if (activeTab != TAB_PROVIDERS) {
                activeTab = TAB_PROVIDERS
                updateHeaderAndFilterUi()
                loadCurrentData()
            }
        }

        binding.chipReadyOnly.setOnClickListener {
            readyOnly = !readyOnly
            updateHeaderAndFilterUi()
            loadCurrentData()
        }

        binding.btnRetry.setOnClickListener {
            loadCurrentData()
        }
    }

    private fun updateHeaderAndFilterUi() {
        val isCategoryMode = categoryId != null
        binding.layoutCatalogTabs.visibility = if (isCategoryMode) View.GONE else View.VISIBLE

        val isServicesTab = activeTab == TAB_SERVICES
        binding.cardSearch.visibility = if (isServicesTab) View.VISIBLE else View.GONE
        binding.chipReadyOnly.visibility = if (isServicesTab) View.VISIBLE else View.GONE

        binding.tvTitle.text = when {
            isCategoryMode -> categoryName ?: getString(R.string.catalog_all_services_title)
            isServicesTab -> getString(R.string.catalog_all_services_title)
            else -> getString(R.string.catalog_all_providers_title)
        }

        applyChipStyle(binding.tabServices, isServicesTab)
        applyChipStyle(binding.tabProviders, !isServicesTab)
        applyChipStyle(binding.chipReadyOnly, readyOnly)
    }

    private fun applyChipStyle(view: android.widget.TextView, active: Boolean) {
        view.setBackgroundResource(if (active) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        view.setTextColor(
            ContextCompat.getColor(
                this,
                if (active) R.color.sibantu_on_primary else R.color.sibantu_text_secondary,
            ),
        )
    }

    private fun loadCurrentData() {
        loadJob?.cancel()
        showLoading()

        loadJob = lifecycleScope.launch {
            if (activeTab == TAB_PROVIDERS && categoryId == null) {
                binding.rvCatalog.adapter = providerAdapter
                when (val result = catalogRepository.getProviders()) {
                    is CatalogResult.Success -> {
                        val providers = result.data
                        binding.tvSubtitle.text =
                            getString(R.string.catalog_count_providers, providers.size)
                        if (providers.isEmpty()) {
                            showEmpty(
                                title = getString(R.string.catalog_empty_providers),
                                desc = "Penyedia yang sudah disetujui admin akan tampil di sini.",
                            )
                        } else {
                            providerAdapter.updateItems(providers)
                            showList()
                        }
                    }
                    is CatalogResult.Error -> {
                        binding.tvSubtitle.text = ""
                        showError(result.message)
                    }
                }
            } else {
                binding.rvCatalog.adapter = serviceAdapter
                val useSearchEndpoint = currentQuery.isNotEmpty() || readyOnly
                val result = if (useSearchEndpoint) {
                    catalogRepository.searchServices(
                        query = currentQuery,
                        categoryId = categoryId,
                        readyOnly = readyOnly,
                    )
                } else {
                    catalogRepository.getServices(categoryId = categoryId)
                }

                when (result) {
                    is CatalogResult.Success -> {
                        val services = result.data
                        binding.tvSubtitle.text =
                            getString(R.string.catalog_count_services, services.size)
                        if (services.isEmpty()) {
                            val (title, desc) = when {
                                currentQuery.isNotEmpty() ->
                                    getString(R.string.home_search_empty_query, currentQuery) to
                                        "Coba gunakan kata kunci lain atau matikan filter."
                                categoryId != null ->
                                    getString(R.string.catalog_empty_category) to
                                        "Layanan aktif dari penyedia terverifikasi pada kategori ini akan tampil di sini."
                                else ->
                                    getString(R.string.catalog_empty_services) to
                                        "Silakan cek kembali beberapa saat lagi."
                            }
                            showEmpty(title, desc)
                        } else {
                            serviceAdapter.updateItems(services)
                            showList()
                        }
                    }
                    is CatalogResult.Error -> {
                        binding.tvSubtitle.text = ""
                        showError(result.message)
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.progressLoading.visibility = View.VISIBLE
        binding.rvCatalog.visibility = View.GONE
        binding.layoutEmpty.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
    }

    private fun showList() {
        binding.progressLoading.visibility = View.GONE
        binding.rvCatalog.visibility = View.VISIBLE
        binding.layoutEmpty.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
    }

    private fun showEmpty(title: String, desc: String) {
        binding.progressLoading.visibility = View.GONE
        binding.rvCatalog.visibility = View.GONE
        binding.layoutError.visibility = View.GONE
        binding.layoutEmpty.visibility = View.VISIBLE
        binding.tvEmptyTitle.text = title
        binding.tvEmptyDesc.text = desc
    }

    private fun showError(message: String) {
        binding.progressLoading.visibility = View.GONE
        binding.rvCatalog.visibility = View.GONE
        binding.layoutEmpty.visibility = View.GONE
        binding.layoutError.visibility = View.VISIBLE
        binding.tvErrorMessage.text = message
    }

    companion object {
        const val EXTRA_CATEGORY_ID = "extra_category_id"
        const val EXTRA_CATEGORY_NAME = "extra_category_name"
        const val EXTRA_INITIAL_QUERY = "extra_initial_query"
        const val EXTRA_INITIAL_TAB = "extra_initial_tab"

        const val TAB_SERVICES = 0
        const val TAB_PROVIDERS = 1
        private const val SEARCH_DEBOUNCE_MS = 400L
    }
}
