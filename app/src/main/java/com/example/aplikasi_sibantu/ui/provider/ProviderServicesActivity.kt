package com.example.aplikasi_sibantu.ui.provider

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.core.util.SiBantuFormatters
import com.example.aplikasi_sibantu.data.remote.model.ProviderServiceDto
import com.example.aplikasi_sibantu.databinding.ActivityProviderServicesBinding
import com.example.aplikasi_sibantu.databinding.ItemAddServiceFooterBinding
import com.example.aplikasi_sibantu.databinding.ItemProviderServiceBinding
import com.example.aplikasi_sibantu.ui.main.MainActivity
import kotlinx.coroutines.launch

/**
 * Halaman Layanan Saya sesuai docs/desain/26_layanan_saya.png.
 * Menampilkan seluruh layanan milik penyedia dari API (GET /api/provider/services)
 * dengan filter Semua / Aktif / Nonaktif, tombol Ubah, menu aktif/nonaktif, dan Tambah Layanan Baru.
 */
class ProviderServicesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProviderServicesBinding
    private val viewModel: ProviderServicesViewModel by viewModels()
    private lateinit var adapter: MyServicesAdapter

    private var lastClickElapsedMs = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityProviderServicesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        setupRecyclerView()
        setupActions()
        observeState()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshServices(isPullRefresh = false)
    }

    private fun applySystemBarInsets() {
        val baseHeaderTop = binding.headerContent.paddingTop
        val baseListBottom = binding.rvMyServices.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootProviderServices) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseHeaderTop + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            binding.rvMyServices.setPadding(
                binding.rvMyServices.paddingLeft,
                binding.rvMyServices.paddingTop,
                binding.rvMyServices.paddingRight,
                baseListBottom + navBarBottom,
            )
            insets
        }
    }

    private fun setupRecyclerView() {
        adapter = MyServicesAdapter(
            onEditClick = { service ->
                if (!allowDebouncedClick()) return@MyServicesAdapter
                startActivity(AddEditServiceActivity.createEditIntent(this, service))
            },
            onMoreClick = { anchor, service ->
                showServiceOptionsMenu(anchor, service)
            },
            onAddNewClick = {
                openSelectCategory()
            },
        )
        binding.rvMyServices.layoutManager = LinearLayoutManager(this)
        binding.rvMyServices.adapter = adapter
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnAddHeader.setOnClickListener { openSelectCategory() }
        binding.btnEmptyAddService.setOnClickListener { openSelectCategory() }

        binding.tabAll.setOnClickListener { viewModel.selectFilter(MyServicesFilter.ALL) }
        binding.tabActive.setOnClickListener { viewModel.selectFilter(MyServicesFilter.ACTIVE) }
        binding.tabInactive.setOnClickListener { viewModel.selectFilter(MyServicesFilter.INACTIVE) }

        binding.swipeRefreshServices.setColorSchemeColors(
            ContextCompat.getColor(this, R.color.sibantu_primary),
        )
        binding.swipeRefreshServices.setOnRefreshListener {
            viewModel.refreshServices(isPullRefresh = true)
        }

        binding.btnRetryServices.setOnClickListener {
            viewModel.refreshServices(isPullRefresh = false)
        }
    }

    private fun openSelectCategory() {
        if (!allowDebouncedClick()) return
        startActivity(SelectServiceCategoryActivity.createIntent(this))
    }

    private fun showServiceOptionsMenu(anchor: View, service: ProviderServiceDto) {
        val popup = PopupMenu(this, anchor)
        val toggleLabel = getString(
            if (service.isActive) R.string.my_services_menu_deactivate else R.string.my_services_menu_activate,
        )
        popup.menu.add(0, MENU_TOGGLE_STATUS, 0, toggleLabel)
        popup.menu.add(0, MENU_EDIT_SERVICE, 1, getString(R.string.my_services_menu_edit))

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                MENU_TOGGLE_STATUS -> {
                    viewModel.toggleServiceStatus(service)
                    true
                }
                MENU_EDIT_SERVICE -> {
                    startActivity(AddEditServiceActivity.createEditIntent(this, service))
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (state.kickOutMessage != null) {
                        kickOutToProfile(state.kickOutMessage)
                        return@collect
                    }

                    state.toastMessage?.let { msg ->
                        Toast.makeText(this@ProviderServicesActivity, msg, Toast.LENGTH_SHORT).show()
                        viewModel.clearToast()
                    }

                    binding.swipeRefreshServices.isRefreshing = state.isRefreshing
                    binding.progressMyServices.visibility =
                        if (state.isLoading) View.VISIBLE else View.GONE

                    binding.tvActiveCountBadge.text =
                        getString(R.string.my_services_active_badge, state.activeCount)
                    binding.tabAll.text =
                        getString(R.string.my_services_tab_all, state.allServices.size)
                    binding.tabActive.text =
                        getString(R.string.my_services_tab_active, state.activeCount)
                    binding.tabInactive.text =
                        getString(R.string.my_services_tab_inactive, state.inactiveCount)

                    renderFilterTabStyles(state.selectedFilter)

                    if (state.errorMessage != null && state.allServices.isEmpty()) {
                        binding.rvMyServices.visibility = View.GONE
                        binding.layoutEmptyServices.visibility = View.GONE
                        binding.layoutErrorServices.visibility = View.VISIBLE
                        binding.tvErrorServices.text = state.errorMessage
                    } else if (!state.isLoading && state.filteredServices.isEmpty()) {
                        binding.rvMyServices.visibility = View.GONE
                        binding.layoutErrorServices.visibility = View.GONE
                        binding.layoutEmptyServices.visibility = View.VISIBLE
                        bindEmptyState(state.selectedFilter)
                    } else if (!state.isLoading) {
                        binding.layoutEmptyServices.visibility = View.GONE
                        binding.layoutErrorServices.visibility = View.GONE
                        binding.rvMyServices.visibility = View.VISIBLE
                        adapter.submit(state.filteredServices)
                    }
                }
            }
        }
    }

    private fun renderFilterTabStyles(selected: MyServicesFilter) {
        styleChip(binding.tabAll, selected == MyServicesFilter.ALL)
        styleChip(binding.tabActive, selected == MyServicesFilter.ACTIVE)
        styleChip(binding.tabInactive, selected == MyServicesFilter.INACTIVE)
    }

    private fun styleChip(chip: TextView, isActive: Boolean) {
        if (isActive) {
            chip.setBackgroundResource(R.drawable.bg_chip_active)
            chip.setTextColor(ContextCompat.getColor(this, R.color.sibantu_on_primary))
            chip.typeface = ResourcesCompat.getFont(this, R.font.plus_jakarta_sans_semibold)
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip_inactive)
            chip.setTextColor(ContextCompat.getColor(this, R.color.sibantu_primary_deep))
            chip.typeface = ResourcesCompat.getFont(this, R.font.plus_jakarta_sans_medium)
        }
    }

    private fun bindEmptyState(filter: MyServicesFilter) {
        when (filter) {
            MyServicesFilter.ALL -> {
                binding.tvEmptyTitle.text = getString(R.string.my_services_empty_all_title)
                binding.tvEmptyDesc.text = getString(R.string.my_services_empty_all_desc)
                binding.btnEmptyAddService.visibility = View.VISIBLE
            }
            MyServicesFilter.ACTIVE -> {
                binding.tvEmptyTitle.text = getString(R.string.my_services_empty_active_title)
                binding.tvEmptyDesc.text = getString(R.string.my_services_empty_active_desc)
                binding.btnEmptyAddService.visibility = View.VISIBLE
            }
            MyServicesFilter.INACTIVE -> {
                binding.tvEmptyTitle.text = getString(R.string.my_services_empty_inactive_title)
                binding.tvEmptyDesc.text = getString(R.string.my_services_empty_inactive_desc)
                binding.btnEmptyAddService.visibility = View.GONE
            }
        }
    }

    private fun allowDebouncedClick(): Boolean {
        val now = SystemClock.elapsedRealtime()
        if (now - lastClickElapsedMs < CLICK_DEBOUNCE_MS) return false
        lastClickElapsedMs = now
        return true
    }

    private fun kickOutToProfile(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_INITIAL_TAB, MainActivity.TAB_PROFILE)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }

    private class MyServicesAdapter(
        private val onEditClick: (ProviderServiceDto) -> Unit,
        private val onMoreClick: (View, ProviderServiceDto) -> Unit,
        private val onAddNewClick: () -> Unit,
    ) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        private var items: List<ProviderServiceDto> = emptyList()

        fun submit(newItems: List<ProviderServiceDto>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun getItemCount(): Int = if (items.isEmpty()) 0 else items.size + 1

        override fun getItemViewType(position: Int): Int {
            return if (position < items.size) VIEW_TYPE_SERVICE else VIEW_TYPE_FOOTER
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val inflater = LayoutInflater.from(parent.context)
            return if (viewType == VIEW_TYPE_SERVICE) {
                ServiceVH(ItemProviderServiceBinding.inflate(inflater, parent, false))
            } else {
                FooterVH(ItemAddServiceFooterBinding.inflate(inflater, parent, false))
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            if (holder is ServiceVH && position < items.size) {
                holder.bind(items[position], onEditClick, onMoreClick)
            } else if (holder is FooterVH) {
                holder.bind(onAddNewClick)
            }
        }

        private class ServiceVH(
            private val binding: ItemProviderServiceBinding,
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(
                item: ProviderServiceDto,
                onEditClick: (ProviderServiceDto) -> Unit,
                onMoreClick: (View, ProviderServiceDto) -> Unit,
            ) {
                val context = binding.root.context
                val categoryName = item.resolvedCategoryName
                val iconStyle = ProviderCategoryIconMapper.styleFor(categoryName)

                binding.boxServiceCatIcon.setBackgroundResource(iconStyle.backgroundRes)
                binding.ivServiceCatIcon.setImageResource(iconStyle.iconRes)
                binding.tvServiceName.text = item.name
                binding.tvServiceCategory.text = categoryName
                binding.tvServiceDesc.text = item.description

                if (item.isActive) {
                    binding.badgeServiceStatus.setBackgroundResource(R.drawable.bg_badge_ready)
                    binding.dotServiceStatus.setBackgroundResource(R.drawable.bg_dot_green)
                    binding.tvServiceStatus.text = context.getString(R.string.my_services_status_active)
                    binding.tvServiceStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.sibantu_success),
                    )
                } else {
                    binding.badgeServiceStatus.setBackgroundResource(R.drawable.bg_badge_not_ready)
                    binding.dotServiceStatus.setBackgroundResource(R.drawable.bg_dot_gray)
                    binding.tvServiceStatus.text = context.getString(R.string.my_services_status_inactive)
                    binding.tvServiceStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.sibantu_text_secondary),
                    )
                }

                binding.tvServicePrice.text = SiBantuFormatters.formatRupiah(item.price.toLong())
                binding.tvServiceUnit.text = if (item.priceUnit.isNotBlank()) {
                    "/${item.priceUnit}"
                } else {
                    ""
                }

                binding.btnEditService.setOnClickListener { onEditClick(item) }
                binding.btnServiceMore.setOnClickListener { anchor -> onMoreClick(anchor, item) }
            }
        }

        private class FooterVH(
            private val binding: ItemAddServiceFooterBinding,
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(onAddNewClick: () -> Unit) {
                binding.btnAddNewServiceFooter.setOnClickListener { onAddNewClick() }
            }
        }

        companion object {
            private const val VIEW_TYPE_SERVICE = 0
            private const val VIEW_TYPE_FOOTER = 1
        }
    }

    companion object {
        private const val MENU_TOGGLE_STATUS = 1
        private const val MENU_EDIT_SERVICE = 2
        private const val CLICK_DEBOUNCE_MS = 500L

        fun createIntent(context: Context): Intent {
            return Intent(context, ProviderServicesActivity::class.java)
        }
    }
}
