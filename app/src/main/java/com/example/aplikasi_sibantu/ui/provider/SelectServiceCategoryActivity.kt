package com.example.aplikasi_sibantu.ui.provider

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.data.remote.model.CategoryDto
import com.example.aplikasi_sibantu.databinding.ActivitySelectServiceCategoryBinding
import com.example.aplikasi_sibantu.databinding.ItemSelectCategoryBinding
import com.example.aplikasi_sibantu.ui.main.MainActivity
import kotlinx.coroutines.launch

/**
 * Layar Pilih Kategori Jasa sesuai docs/desain/22_pilih_kategori.png.
 * Kategori diambil langsung dari API (GET /api/categories) dengan proteksi status Approved.
 */
class SelectServiceCategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySelectServiceCategoryBinding
    private val viewModel: SelectServiceCategoryViewModel by viewModels()
    private lateinit var adapter: SelectCategoryAdapter

    private var isPickOnly = false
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

        binding = ActivitySelectServiceCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        isPickOnly = intent.getBooleanExtra(EXTRA_PICK_ONLY, false)
        val preselectedId = intent.getLongExtra(EXTRA_PRESELECTED_ID, -1L).takeIf { it > 0L }

        applySystemBarInsets()
        setupRecyclerView()
        setupActions()
        observeState()
        viewModel.initialize(preselectedId)
    }

    private fun applySystemBarInsets() {
        val baseHeaderTop = binding.headerContent.paddingTop
        val baseFooterBottom = binding.layoutFooter.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootSelectCategory) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseHeaderTop + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            binding.layoutFooter.setPadding(
                binding.layoutFooter.paddingLeft,
                binding.layoutFooter.paddingTop,
                binding.layoutFooter.paddingRight,
                baseFooterBottom + navBarBottom,
            )
            insets
        }
    }

    private fun setupRecyclerView() {
        adapter = SelectCategoryAdapter { category ->
            viewModel.selectCategory(category.id)
        }
        binding.rvCategories.layoutManager = LinearLayoutManager(this)
        binding.rvCategories.adapter = adapter
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener { finish() }

        binding.swipeRefreshCategories.setColorSchemeColors(
            ContextCompat.getColor(this, R.color.sibantu_primary),
        )
        binding.swipeRefreshCategories.setOnRefreshListener {
            viewModel.verifyAndLoadCategories(isPullRefresh = true)
        }

        binding.btnRetryCategories.setOnClickListener {
            viewModel.verifyAndLoadCategories(isPullRefresh = false)
        }

        binding.btnContinueDetail.setOnClickListener {
            val now = SystemClock.elapsedRealtime()
            if (now - lastClickElapsedMs < CLICK_DEBOUNCE_MS) return@setOnClickListener
            lastClickElapsedMs = now

            val selected = viewModel.uiState.value.selectedCategory ?: return@setOnClickListener
            if (isPickOnly) {
                val resultIntent = Intent().apply {
                    putExtra(RESULT_CATEGORY_ID, selected.id)
                    putExtra(RESULT_CATEGORY_NAME, selected.name.orEmpty())
                    putExtra(RESULT_CATEGORY_ICON, selected.icon.orEmpty())
                }
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            } else {
                startActivity(
                    AddEditServiceActivity.createAddIntent(
                        context = this,
                        categoryId = selected.id,
                        categoryName = selected.name.orEmpty(),
                        categoryIcon = selected.icon,
                    ),
                )
            }
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (state.kickOutMessage != null) {
                        kickOutToProfile(state.kickOutMessage)
                        return@collect
                    }

                    binding.swipeRefreshCategories.isRefreshing = state.isRefreshing
                    binding.progressCategories.visibility =
                        if (state.isLoading) View.VISIBLE else View.GONE

                    if (state.errorMessage != null && state.categories.isEmpty()) {
                        binding.rvCategories.visibility = View.GONE
                        binding.layoutErrorCategories.visibility = View.VISIBLE
                        binding.tvErrorCategories.text = state.errorMessage
                    } else if (!state.isLoading && state.categories.isEmpty()) {
                        binding.rvCategories.visibility = View.GONE
                        binding.layoutErrorCategories.visibility = View.VISIBLE
                        binding.tvErrorCategories.text = getString(R.string.service_select_cat_empty)
                    } else {
                        binding.layoutErrorCategories.visibility = View.GONE
                        binding.rvCategories.visibility = View.VISIBLE
                        adapter.submit(state.categories, state.selectedCategoryId)
                    }

                    updateContinueButton(enabled = state.selectedCategory != null)
                }
            }
        }
    }

    private fun updateContinueButton(enabled: Boolean) {
        binding.btnContinueDetail.isEnabled = enabled
        if (enabled) {
            binding.btnContinueDetail.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.sibantu_primary),
            )
            binding.btnContinueDetail.setTextColor(
                ContextCompat.getColor(this, R.color.sibantu_on_primary),
            )
        } else {
            binding.btnContinueDetail.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.sibantu_disabled),
            )
            binding.btnContinueDetail.setTextColor(
                ContextCompat.getColor(this, R.color.sibantu_text_secondary),
            )
        }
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

    private class SelectCategoryAdapter(
        private val onClick: (CategoryDto) -> Unit,
    ) : RecyclerView.Adapter<SelectCategoryAdapter.VH>() {

        private var items: List<CategoryDto> = emptyList()
        private var selectedId: Long? = null

        fun submit(newItems: List<CategoryDto>, newSelectedId: Long?) {
            items = newItems
            selectedId = newSelectedId
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val binding = ItemSelectCategoryBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false,
            )
            return VH(binding)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            holder.bind(items[position], items[position].id == selectedId, onClick)
        }

        override fun getItemCount(): Int = items.size

        class VH(
            private val binding: ItemSelectCategoryBinding,
        ) : RecyclerView.ViewHolder(binding.root) {

            fun bind(item: CategoryDto, isSelected: Boolean, onClick: (CategoryDto) -> Unit) {
                val context = binding.root.context
                val style = ProviderCategoryIconMapper.styleFor(item.name, item.icon)

                binding.boxCategoryIcon.setBackgroundResource(style.backgroundRes)
                binding.ivCategoryIcon.setImageResource(style.iconRes)
                binding.tvCategoryName.text = item.name.orEmpty().trim()
                binding.tvCategoryDesc.text = item.description.orEmpty().trim()
                binding.tvCategoryDesc.visibility =
                    if (item.description.isNullOrBlank()) View.GONE else View.VISIBLE

                binding.ivCategoryRadio.setImageResource(
                    if (isSelected) R.drawable.ic_radio_checked else R.drawable.ic_radio_unchecked,
                )
                binding.cardCategoryItem.strokeColor = ContextCompat.getColor(
                    context,
                    if (isSelected) R.color.sibantu_primary else R.color.sibantu_border,
                )
                binding.cardCategoryItem.strokeWidth = (
                    (if (isSelected) 2f else 1f) * context.resources.displayMetrics.density
                    ).toInt().coerceAtLeast(1)
                binding.cardCategoryItem.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.card_white),
                )

                binding.cardCategoryItem.setOnClickListener { onClick(item) }
            }
        }
    }

    companion object {
        private const val EXTRA_PICK_ONLY = "extra_select_category_pick_only"
        private const val EXTRA_PRESELECTED_ID = "extra_select_category_preselected_id"
        const val RESULT_CATEGORY_ID = "result_category_id"
        const val RESULT_CATEGORY_NAME = "result_category_name"
        const val RESULT_CATEGORY_ICON = "result_category_icon"
        private const val CLICK_DEBOUNCE_MS = 500L

        fun createIntent(context: Context): Intent {
            return Intent(context, SelectServiceCategoryActivity::class.java)
        }

        fun createPickOnlyIntent(context: Context, currentCategoryId: Long): Intent {
            return Intent(context, SelectServiceCategoryActivity::class.java).apply {
                putExtra(EXTRA_PICK_ONLY, true)
                putExtra(EXTRA_PRESELECTED_ID, currentCategoryId)
            }
        }
    }
}
