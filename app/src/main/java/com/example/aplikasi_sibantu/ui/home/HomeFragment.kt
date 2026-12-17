package com.example.aplikasi_sibantu.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.data.auth.AuthRepositoryProvider
import com.example.aplikasi_sibantu.data.catalog.CatalogRepository
import com.example.aplikasi_sibantu.data.catalog.CatalogRepositoryProvider
import com.example.aplikasi_sibantu.data.catalog.CatalogResult
import com.example.aplikasi_sibantu.data.notification.NotificationRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepositoryProvider
import com.example.aplikasi_sibantu.data.remote.model.CategoryDto
import com.example.aplikasi_sibantu.data.sync.AppLiveSyncBus
import com.example.aplikasi_sibantu.databinding.FragmentHomeBinding
import com.example.aplikasi_sibantu.ui.catalog.CategoryStyleMapper
import com.example.aplikasi_sibantu.ui.catalog.ServiceDetailActivity
import com.example.aplikasi_sibantu.ui.catalog.ServiceListActivity
import com.example.aplikasi_sibantu.ui.notification.NotificationActivity
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var catalogRepository: CatalogRepository

    private lateinit var categoryAdapter: CategoryAdapter
    private var allCategories: List<CategoryItem> = emptyList()
    private var showAllCategories = false
    private var isLoadingCategories = false

    private lateinit var recommendationAdapter: RecommendationAdapter
    private var allServices: List<RecommendationItem> = emptyList()
    private var isLoadingServices = false
    private var currentSearchQuery: String = ""
    private var searchDebounceJob: Job? = null
    private var serviceRequestJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        catalogRepository = CatalogRepositoryProvider.get(requireContext())

        applyStatusBarInset()
        setupSwipeRefresh()
        setupCategories()
        setupRecommendations()
        setupSearchAndActions()
        observeLiveNotificationCount()
        refreshUserGreeting()
        loadCategoriesFromApi()
        loadServicesFromApi()
    }

    override fun onResume() {
        super.onResume()
        refreshUserGreeting()
        refreshNotificationBadgeFromApi()
        if (allCategories.isEmpty() && !isLoadingCategories) {
            loadCategoriesFromApi()
        }
        if (!isLoadingServices) {
            if (currentSearchQuery.isEmpty()) {
                loadServicesFromApi()
            } else {
                searchServicesFromApi(currentSearchQuery, showSpinner = false)
            }
        }
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && _binding != null) {
            refreshUserGreeting()
            refreshNotificationBadgeFromApi()
            if (allCategories.isEmpty() && !isLoadingCategories) {
                loadCategoriesFromApi()
            }
            if (!isLoadingServices) {
                if (currentSearchQuery.isEmpty()) {
                    loadServicesFromApi()
                } else {
                    searchServicesFromApi(currentSearchQuery, showSpinner = false)
                }
            }
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshHome.setColorSchemeColors(
            ContextCompat.getColor(requireContext(), R.color.sibantu_primary),
        )
        binding.swipeRefreshHome.setOnRefreshListener {
            refreshAllOnPull()
        }
    }

    private fun refreshAllOnPull() {
        val context = requireContext()
        val isLoggedIn = AuthRepositoryProvider.get(context).isLoggedIn()

        viewLifecycleOwner.lifecycleScope.launch {
            val catJob = async { catalogRepository.getCategories() }
            val srvJob = async {
                if (currentSearchQuery.isNotEmpty()) {
                    catalogRepository.searchServices(query = currentSearchQuery)
                } else {
                    catalogRepository.getServices()
                }
            }
            val unreadJob = if (isLoggedIn) {
                async { NotificationRepositoryProvider.get(context).getUnreadCount() }
            } else {
                null
            }
            val statusJob = if (isLoggedIn) {
                async { ServerProviderStatusRepositoryProvider.get(context).fetchLiveStatus() }
            } else {
                null
            }

            val catResult = catJob.await()
            val srvResult = srvJob.await()
            unreadJob?.await()
            statusJob?.await()

            if (_binding == null) return@launch
            binding.swipeRefreshHome.isRefreshing = false
            refreshUserGreeting()

            if (catResult is CatalogResult.Success) {
                allCategories = catResult.data.map { mapCategoryDto(it) }
                binding.tvCategoryError.visibility = View.GONE
                renderVisibleCategories()
            }

            when (srvResult) {
                is CatalogResult.Success -> {
                    val mapped = srvResult.data.map { RecommendationItem.fromDto(it) }
                    if (currentSearchQuery.isEmpty()) {
                        allServices = mapped
                    }
                    recommendationAdapter.updateItems(mapped)
                    binding.tvServicesError.visibility = View.GONE
                    if (mapped.isEmpty()) {
                        binding.tvEmptySearch.text = if (currentSearchQuery.isNotEmpty()) {
                            getString(R.string.home_search_empty_query, currentSearchQuery)
                        } else {
                            getString(R.string.home_services_empty)
                        }
                        binding.tvEmptySearch.visibility = View.VISIBLE
                    } else {
                        binding.tvEmptySearch.visibility = View.GONE
                    }
                }
                is CatalogResult.Error -> {
                    if (allServices.isEmpty()) {
                        binding.tvServicesError.text =
                            "${getString(R.string.home_services_retry)}\n${srvResult.message}"
                        binding.tvServicesError.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun observeLiveNotificationCount() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                AppLiveSyncBus.unreadNotificationCount.collect { count ->
                    if (_binding == null) return@collect
                    val isLoggedIn = AuthRepositoryProvider.get(requireContext()).isLoggedIn()
                    renderBadgeCount(if (isLoggedIn) count else 0)
                }
            }
        }
    }

    private fun refreshNotificationBadgeFromApi() {
        val context = requireContext()
        if (!AuthRepositoryProvider.get(context).isLoggedIn()) {
            renderBadgeCount(0)
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            NotificationRepositoryProvider.get(context).getUnreadCount()
        }
    }

    private fun refreshUserGreeting() {
        val currentUser = AuthRepositoryProvider.get(requireContext()).getCurrentUser()
        if (currentUser != null) {
            binding.tvGreeting.text = getString(R.string.home_greeting_user, currentUser.fullName)
            renderBadgeCount(AppLiveSyncBus.unreadNotificationCount.value)
        } else {
            binding.tvGreeting.text = getString(R.string.home_greeting_guest)
            renderBadgeCount(0)
        }
    }

    private fun renderBadgeCount(unreadCount: Int) {
        if (unreadCount > 0) {
            binding.tvNotificationBadge.visibility = View.VISIBLE
            binding.tvNotificationBadge.text =
                if (unreadCount > 99) "99+" else unreadCount.toString()
        } else {
            binding.tvNotificationBadge.visibility = View.GONE
        }
    }

    private fun applyStatusBarInset() {
        val baseTopPadding = binding.headerContent.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.swipeRefreshHome) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseTopPadding + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.swipeRefreshHome)
    }

    private fun setupCategories() {
        categoryAdapter = CategoryAdapter(emptyList()) { category ->
            val intent = Intent(requireContext(), ServiceListActivity::class.java).apply {
                putExtra(ServiceListActivity.EXTRA_CATEGORY_ID, category.id)
                putExtra(ServiceListActivity.EXTRA_CATEGORY_NAME, category.name)
            }
            startActivity(intent)
        }

        binding.rvCategories.layoutManager = GridLayoutManager(requireContext(), 4)
        binding.rvCategories.adapter = categoryAdapter

        binding.tvCategoryError.setOnClickListener {
            loadCategoriesFromApi()
        }
    }

    private fun loadCategoriesFromApi() {
        if (isLoadingCategories) return
        isLoadingCategories = true
        binding.tvCategoryError.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            val result = catalogRepository.getCategories()
            isLoadingCategories = false
            if (_binding == null) return@launch

            when (result) {
                is CatalogResult.Success -> {
                    allCategories = result.data.map { mapCategoryDto(it) }
                    binding.tvCategoryError.visibility = View.GONE
                    renderVisibleCategories()
                }
                is CatalogResult.Error -> {
                    if (allCategories.isEmpty()) {
                        binding.tvCategoryError.text = getString(R.string.home_categories_retry)
                        binding.tvCategoryError.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun renderVisibleCategories() {
        val visibleItems = if (showAllCategories) {
            allCategories
        } else {
            allCategories.take(INITIAL_CATEGORY_COUNT)
        }
        categoryAdapter.updateItems(visibleItems)

        if (allCategories.size > INITIAL_CATEGORY_COUNT) {
            binding.tvSeeAllCategories.visibility = View.VISIBLE
            binding.tvSeeAllCategories.text = getString(
                if (showAllCategories) R.string.home_show_less else R.string.home_see_all,
            )
        } else {
            binding.tvSeeAllCategories.visibility = View.GONE
        }
    }

    private fun mapCategoryDto(dto: CategoryDto): CategoryItem {
        val rawName = dto.name.orEmpty().trim()
        val style = CategoryStyleMapper.styleFor(rawName)
        return CategoryItem(
            id = dto.id,
            name = rawName,
            description = dto.description,
            iconRes = style.iconRes,
            backgroundColorRes = style.backgroundColorRes,
        )
    }

    private fun setupRecommendations() {
        recommendationAdapter = RecommendationAdapter(
            items = emptyList(),
            imageScope = viewLifecycleOwner.lifecycleScope,
        ) { item ->
            val intent = Intent(requireContext(), ServiceDetailActivity::class.java).apply {
                putExtra(ServiceDetailActivity.EXTRA_SERVICE_ID, item.id)
            }
            startActivity(intent)
        }

        binding.rvRecommendations.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvRecommendations.adapter = recommendationAdapter

        binding.tvServicesError.setOnClickListener {
            if (currentSearchQuery.isNotEmpty()) {
                searchServicesFromApi(currentSearchQuery)
            } else {
                loadServicesFromApi()
            }
        }
    }

    private fun loadServicesFromApi() {
        serviceRequestJob?.cancel()
        isLoadingServices = true
        binding.tvRecommendationsTitle.text = getString(R.string.home_section_recommendations)
        binding.progressServices.visibility = if (allServices.isEmpty()) View.VISIBLE else View.GONE
        binding.tvEmptySearch.visibility = View.GONE
        binding.tvServicesError.visibility = View.GONE

        serviceRequestJob = viewLifecycleOwner.lifecycleScope.launch {
            val result = catalogRepository.getServices()
            isLoadingServices = false
            if (_binding == null) return@launch

            binding.progressServices.visibility = View.GONE

            when (result) {
                is CatalogResult.Success -> {
                    val mapped = result.data.map { RecommendationItem.fromDto(it) }
                    allServices = mapped
                    if (currentSearchQuery.isEmpty()) {
                        recommendationAdapter.updateItems(mapped)
                        binding.tvServicesError.visibility = View.GONE
                        if (mapped.isEmpty()) {
                            binding.tvEmptySearch.text = getString(R.string.home_services_empty)
                            binding.tvEmptySearch.visibility = View.VISIBLE
                        } else {
                            binding.tvEmptySearch.visibility = View.GONE
                        }
                    }
                }
                is CatalogResult.Error -> {
                    if (allServices.isEmpty() && currentSearchQuery.isEmpty()) {
                        binding.tvServicesError.text =
                            "${getString(R.string.home_services_retry)}\n${result.message}"
                        binding.tvServicesError.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun searchServicesFromApi(query: String, showSpinner: Boolean = true) {
        serviceRequestJob?.cancel()
        isLoadingServices = true
        binding.tvRecommendationsTitle.text = getString(R.string.home_section_search_results)
        binding.progressServices.visibility = if (showSpinner) View.VISIBLE else View.GONE
        binding.tvEmptySearch.visibility = View.GONE
        binding.tvServicesError.visibility = View.GONE

        serviceRequestJob = viewLifecycleOwner.lifecycleScope.launch {
            val result = catalogRepository.searchServices(query = query)
            isLoadingServices = false
            if (_binding == null) return@launch

            binding.progressServices.visibility = View.GONE

            when (result) {
                is CatalogResult.Success -> {
                    val mapped = result.data.map { RecommendationItem.fromDto(it) }
                    recommendationAdapter.updateItems(mapped)
                    binding.tvServicesError.visibility = View.GONE
                    if (mapped.isEmpty()) {
                        binding.tvEmptySearch.text = getString(R.string.home_search_empty_query, query)
                        binding.tvEmptySearch.visibility = View.VISIBLE
                    } else {
                        binding.tvEmptySearch.visibility = View.GONE
                    }
                }
                is CatalogResult.Error -> {
                    recommendationAdapter.updateItems(emptyList())
                    binding.tvEmptySearch.visibility = View.GONE
                    binding.tvServicesError.text =
                        "${getString(R.string.home_services_retry)}\n${result.message}"
                    binding.tvServicesError.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun setupSearchAndActions() {
        binding.etSearch.doAfterTextChanged { editable ->
            val query = editable?.toString()?.trim().orEmpty()
            if (query == currentSearchQuery) return@doAfterTextChanged
            currentSearchQuery = query
            searchDebounceJob?.cancel()

            if (query.isEmpty()) {
                binding.tvRecommendationsTitle.text = getString(R.string.home_section_recommendations)
                binding.tvServicesError.visibility = View.GONE
                if (allServices.isNotEmpty()) {
                    binding.progressServices.visibility = View.GONE
                    recommendationAdapter.updateItems(allServices)
                    binding.tvEmptySearch.visibility = View.GONE
                } else {
                    loadServicesFromApi()
                }
            } else {
                searchDebounceJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(SEARCH_DEBOUNCE_MS)
                    searchServicesFromApi(query)
                }
            }
        }

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.etSearch.text?.toString()?.trim().orEmpty()
                currentSearchQuery = query
                searchDebounceJob?.cancel()
                if (query.isEmpty()) {
                    loadServicesFromApi()
                } else {
                    searchServicesFromApi(query)
                }
                true
            } else {
                false
            }
        }

        binding.btnNotification.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }

        binding.tvSeeAllCategories.setOnClickListener {
            if (allCategories.isEmpty()) {
                loadCategoriesFromApi()
            } else {
                showAllCategories = !showAllCategories
                renderVisibleCategories()
            }
        }

        binding.tvSeeAllRecommendations.setOnClickListener {
            val intent = Intent(requireContext(), ServiceListActivity::class.java).apply {
                if (currentSearchQuery.isNotEmpty()) {
                    putExtra(ServiceListActivity.EXTRA_INITIAL_QUERY, currentSearchQuery)
                }
            }
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        searchDebounceJob?.cancel()
        serviceRequestJob?.cancel()
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val INITIAL_CATEGORY_COUNT = 4
        private const val SEARCH_DEBOUNCE_MS = 400L
    }
}
