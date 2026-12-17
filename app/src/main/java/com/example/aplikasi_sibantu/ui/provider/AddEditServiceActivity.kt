package com.example.aplikasi_sibantu.ui.provider

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.data.remote.model.ProviderServiceDto
import com.example.aplikasi_sibantu.databinding.ActivityAddServiceBinding
import com.example.aplikasi_sibantu.databinding.ItemServiceDraftCardBinding
import com.example.aplikasi_sibantu.ui.main.MainActivity
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Layar Tambah Layanan (23) & Ubah Layanan.
 * Penyedia mengetik sendiri nama, deskripsi, harga (format ribuan otomatis berawalan Rp), dan satuan.
 * Hint kolom menyesuaikan kategori terpilih dari API dan tidak ikut tersimpan.
 */
class AddEditServiceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddServiceBinding
    private val viewModel: AddEditServiceViewModel by viewModels()

    private val cardBindings = linkedMapOf<Long, ItemServiceDraftCardBinding>()
    private var isProgrammaticUpdate = false
    private var lastClickElapsedMs = 0L

    private val thousandFormatter: DecimalFormat by lazy {
        val symbols = DecimalFormatSymbols(Locale.Builder().setLanguage("id").setRegion("ID").build()).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        DecimalFormat("#,###", symbols)
    }

    private val changeCategoryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val catId = result.data!!.getLongExtra(SelectServiceCategoryActivity.RESULT_CATEGORY_ID, -1L)
            val catName = result.data!!.getStringExtra(SelectServiceCategoryActivity.RESULT_CATEGORY_NAME).orEmpty()
            val catIcon = result.data!!.getStringExtra(SelectServiceCategoryActivity.RESULT_CATEGORY_ICON)
            if (catId > 0L && catName.isNotBlank()) {
                viewModel.updateCategory(catId, catName, catIcon)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityAddServiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViewModelFromIntent()
        applySystemBarInsets()
        setupActions()
        observeState()
    }

    private fun initViewModelFromIntent() {
        val editId = intent.getLongExtra(EXTRA_EDIT_SERVICE_ID, -1L).takeIf { it > 0L }
        val categoryId = intent.getLongExtra(EXTRA_CATEGORY_ID, -1L)
        val categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME).orEmpty()
        val categoryIcon = intent.getStringExtra(EXTRA_CATEGORY_ICON)

        if (categoryId <= 0L) {
            finish()
            return
        }

        if (editId != null) {
            viewModel.initForEdit(
                serviceId = editId,
                categoryId = categoryId,
                categoryName = categoryName,
                categoryIcon = categoryIcon,
                name = intent.getStringExtra(EXTRA_EDIT_NAME).orEmpty(),
                description = intent.getStringExtra(EXTRA_EDIT_DESC).orEmpty(),
                price = intent.getLongExtra(EXTRA_EDIT_PRICE, 0L),
                priceUnit = intent.getStringExtra(EXTRA_EDIT_UNIT).orEmpty(),
            )
        } else {
            viewModel.initForAdd(categoryId, categoryName, categoryIcon)
        }
    }

    private fun applySystemBarInsets() {
        val baseTop = binding.topBar.paddingTop
        val baseFooterBottom = binding.layoutFooter.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootAddService) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom

            binding.topBar.setPadding(
                binding.topBar.paddingLeft,
                baseTop + statusBarTop,
                binding.topBar.paddingRight,
                binding.topBar.paddingBottom,
            )
            binding.layoutFooter.setPadding(
                binding.layoutFooter.paddingLeft,
                binding.layoutFooter.paddingTop,
                binding.layoutFooter.paddingRight,
                baseFooterBottom + maxOf(navBarBottom, imeBottom),
            )
            insets
        }
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnChangeCategory.setOnClickListener {
            val state = viewModel.uiState.value
            if (state.isSubmitting) return@setOnClickListener
            changeCategoryLauncher.launch(
                SelectServiceCategoryActivity.createPickOnlyIntent(this, state.categoryId),
            )
        }

        binding.btnAddAnotherService.setOnClickListener {
            viewModel.addAnotherDraft()
            binding.scrollAddService.post {
                binding.scrollAddService.fullScroll(View.FOCUS_DOWN)
            }
        }

        binding.btnSaveServices.setOnClickListener {
            val now = SystemClock.elapsedRealtime()
            if (now - lastClickElapsedMs < CLICK_DEBOUNCE_MS) return@setOnClickListener
            lastClickElapsedMs = now
            viewModel.submitAll()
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

                    if (state.editCompleted) {
                        Toast.makeText(
                            this@AddEditServiceActivity,
                            getString(R.string.service_updated_toast),
                            Toast.LENGTH_SHORT,
                        ).show()
                        setResult(Activity.RESULT_OK)
                        finish()
                        return@collect
                    }

                    val savedList = state.savedServicesForSuccess
                    if (!savedList.isNullOrEmpty()) {
                        openSuccessScreen(savedList, state.categoryName, state.categoryIcon)
                        return@collect
                    }

                    state.snackbarMessage?.let { msg ->
                        Toast.makeText(this@AddEditServiceActivity, msg, Toast.LENGTH_LONG).show()
                        viewModel.clearSnackbarMessage()
                    }

                    renderHeaderAndCategory(state)
                    syncDraftCards(state)
                    renderSaveButton(state)
                }
            }
        }
    }

    private fun renderHeaderAndCategory(state: AddEditServiceUiState) {
        binding.tvScreenTitle.text = getString(
            if (state.isEditMode) R.string.service_edit_title else R.string.service_add_title,
        )
        binding.tvSelectedCategoryName.text = state.categoryName
        val iconStyle = ProviderCategoryIconMapper.styleFor(state.categoryName, state.categoryIcon)
        binding.boxSelectedCatIcon.setBackgroundResource(iconStyle.backgroundRes)
        binding.ivSelectedCatIcon.setImageResource(iconStyle.iconRes)

        binding.btnAddAnotherService.visibility =
            if (state.isEditMode) View.GONE else View.VISIBLE
        binding.btnAddAnotherService.isEnabled = !state.isSubmitting
        binding.btnChangeCategory.isEnabled = !state.isSubmitting
    }

    private fun syncDraftCards(state: AddEditServiceUiState) {
        val hints = ProviderServiceHintMapper.hintsFor(state.categoryName)
        val activeIds = state.drafts.map { it.localId }.toSet()

        // Hapus tampilan kartu yang sudah dihapus dari ViewModel
        val toRemove = cardBindings.keys.filterNot { it in activeIds }
        toRemove.forEach { id ->
            cardBindings.remove(id)?.let { binding.containerServiceCards.removeView(it.root) }
        }

        // Tambah kartu baru dan perbarui tampilan tiap kartu sesuai state terbaru
        state.drafts.forEachIndexed { index, draft ->
            val cardBinding = cardBindings.getOrPut(draft.localId) {
                createDraftCardBinding(draft.localId).also { created ->
                    binding.containerServiceCards.addView(created.root)
                }
            }
            bindDraftCard(
                cardBinding = cardBinding,
                index = index,
                draft = draft,
                totalCount = state.drafts.size,
                isEditMode = state.isEditMode,
                isSubmitting = state.isSubmitting,
                hints = hints,
            )
        }
    }

    private fun createDraftCardBinding(localId: Long): ItemServiceDraftCardBinding {
        val cardBinding = ItemServiceDraftCardBinding.inflate(
            layoutInflater,
            binding.containerServiceCards,
            false,
        )

        cardBinding.btnRemoveCard.setOnClickListener {
            viewModel.removeDraft(localId)
        }

        cardBinding.etServiceName.doAfterTextChanged { editable ->
            if (!isProgrammaticUpdate) {
                viewModel.updateName(localId, editable?.toString().orEmpty())
            }
        }

        cardBinding.etServiceDesc.doAfterTextChanged { editable ->
            if (!isProgrammaticUpdate) {
                viewModel.updateDescription(localId, editable?.toString().orEmpty())
            }
        }

        cardBinding.etServiceUnit.doAfterTextChanged { editable ->
            if (!isProgrammaticUpdate) {
                viewModel.updatePriceUnit(localId, editable?.toString().orEmpty())
            }
        }

        // Formatter ribuan otomatis (75000 -> 75.000) dengan awalan "Rp" tetap di kiri
        cardBinding.etServicePrice.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                if (isProgrammaticUpdate) return
                val rawDigits = s?.toString().orEmpty().filter { it.isDigit() }.take(10)
                val formatted = formatThousands(rawDigits)
                if (s?.toString() != formatted) {
                    isProgrammaticUpdate = true
                    cardBinding.etServicePrice.setText(formatted)
                    cardBinding.etServicePrice.setSelection(formatted.length)
                    isProgrammaticUpdate = false
                }
                viewModel.updatePriceDigits(localId, rawDigits)
            }
        })

        return cardBinding
    }

    private fun bindDraftCard(
        cardBinding: ItemServiceDraftCardBinding,
        index: Int,
        draft: ServiceDraftItem,
        totalCount: Int,
        isEditMode: Boolean,
        isSubmitting: Boolean,
        hints: ServiceFieldHints,
    ) {
        val isSaved = draft.savedDto != null
        val editable = !isSubmitting && !isSaved

        cardBinding.tvCardHeader.text = getString(R.string.service_card_number, index + 1)
        cardBinding.tvSavedBadge.visibility = if (isSaved) View.VISIBLE else View.GONE
        cardBinding.btnRemoveCard.visibility =
            if (!isEditMode && !isSaved && totalCount > 1) View.VISIBLE else View.GONE
        cardBinding.btnRemoveCard.isEnabled = !isSubmitting

        // Hint berubah dinamis sesuai kategori terpilih (tidak ikut tersimpan)
        cardBinding.etServiceName.hint = hints.nameHint
        cardBinding.etServiceDesc.hint = hints.descriptionHint
        cardBinding.etServicePrice.hint = hints.priceHint
        cardBinding.etServiceUnit.hint = hints.unitHint

        // Sinkronkan isi hanya jika berbeda (mis. setelah rotasi layar)
        isProgrammaticUpdate = true
        if (cardBinding.etServiceName.text.toString() != draft.name) {
            cardBinding.etServiceName.setText(draft.name)
            cardBinding.etServiceName.setSelection(draft.name.length)
        }
        if (cardBinding.etServiceDesc.text.toString() != draft.description) {
            cardBinding.etServiceDesc.setText(draft.description)
            cardBinding.etServiceDesc.setSelection(draft.description.length)
        }
        val formattedPrice = formatThousands(draft.priceDigits)
        if (cardBinding.etServicePrice.text.toString() != formattedPrice) {
            cardBinding.etServicePrice.setText(formattedPrice)
            cardBinding.etServicePrice.setSelection(formattedPrice.length)
        }
        if (cardBinding.etServiceUnit.text.toString() != draft.priceUnit) {
            cardBinding.etServiceUnit.setText(draft.priceUnit)
            cardBinding.etServiceUnit.setSelection(draft.priceUnit.length)
        }
        isProgrammaticUpdate = false

        cardBinding.etServiceName.isEnabled = editable
        cardBinding.etServiceDesc.isEnabled = editable
        cardBinding.etServicePrice.isEnabled = editable
        cardBinding.etServiceUnit.isEnabled = editable

        // Pesan error di bawah masing-masing kolom
        bindFieldError(cardBinding.etServiceName, cardBinding.tvNameError, draft.nameError)
        bindFieldError(cardBinding.etServiceDesc, cardBinding.tvDescError, draft.descriptionError)
        bindFieldError(cardBinding.boxServicePrice, cardBinding.tvPriceError, draft.priceError)
        bindFieldError(cardBinding.etServiceUnit, cardBinding.tvUnitError, draft.unitError)
    }

    private fun bindFieldError(fieldBox: View, errorView: android.widget.TextView, error: String?) {
        if (error != null) {
            fieldBox.setBackgroundResource(R.drawable.bg_input_soft_error)
            errorView.text = error
            errorView.visibility = View.VISIBLE
        } else {
            fieldBox.setBackgroundResource(R.drawable.bg_field_outlined)
            errorView.visibility = View.GONE
        }
    }

    private fun renderSaveButton(state: AddEditServiceUiState) {
        val enabled = state.canSubmit
        binding.btnSaveServices.isEnabled = enabled
        binding.btnSaveServices.text = when {
            state.isSubmitting -> getString(R.string.service_saving_button)
            state.isEditMode -> getString(R.string.service_save_changes_button)
            else -> getString(R.string.service_save_button)
        }

        if (enabled || state.isSubmitting) {
            binding.btnSaveServices.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.sibantu_primary),
            )
            binding.btnSaveServices.setTextColor(
                ContextCompat.getColor(this, R.color.sibantu_on_primary),
            )
        } else {
            binding.btnSaveServices.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.sibantu_disabled),
            )
            binding.btnSaveServices.setTextColor(
                ContextCompat.getColor(this, R.color.sibantu_text_secondary),
            )
        }
    }

    private fun formatThousands(digits: String): String {
        val clean = digits.filter { it.isDigit() }
        if (clean.isEmpty()) return ""
        val number = clean.toLongOrNull() ?: return ""
        return thousandFormatter.format(number)
    }

    private fun openSuccessScreen(
        savedServices: List<ProviderServiceDto>,
        categoryName: String,
        categoryIcon: String?,
    ) {
        val names = ArrayList(savedServices.map { it.name })
        val prices = savedServices.map { it.price.toLong() }.toLongArray()
        val units = ArrayList(savedServices.map { it.priceUnit })
        val intent = ServiceSavedSuccessActivity.createIntent(
            context = this,
            categoryName = categoryName,
            categoryIcon = categoryIcon,
            serviceNames = names,
            servicePrices = prices,
            serviceUnits = units,
        )
        startActivity(intent)
        finish()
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

    companion object {
        private const val EXTRA_CATEGORY_ID = "extra_service_category_id"
        private const val EXTRA_CATEGORY_NAME = "extra_service_category_name"
        private const val EXTRA_CATEGORY_ICON = "extra_service_category_icon"
        private const val EXTRA_EDIT_SERVICE_ID = "extra_edit_service_id"
        private const val EXTRA_EDIT_NAME = "extra_edit_service_name"
        private const val EXTRA_EDIT_DESC = "extra_edit_service_desc"
        private const val EXTRA_EDIT_PRICE = "extra_edit_service_price"
        private const val EXTRA_EDIT_UNIT = "extra_edit_service_unit"
        private const val CLICK_DEBOUNCE_MS = 600L

        fun createAddIntent(
            context: Context,
            categoryId: Long,
            categoryName: String,
            categoryIcon: String?,
        ): Intent {
            return Intent(context, AddEditServiceActivity::class.java).apply {
                putExtra(EXTRA_CATEGORY_ID, categoryId)
                putExtra(EXTRA_CATEGORY_NAME, categoryName)
                putExtra(EXTRA_CATEGORY_ICON, categoryIcon.orEmpty())
            }
        }

        fun createEditIntent(
            context: Context,
            service: ProviderServiceDto,
        ): Intent {
            return Intent(context, AddEditServiceActivity::class.java).apply {
                putExtra(EXTRA_EDIT_SERVICE_ID, service.id)
                putExtra(EXTRA_CATEGORY_ID, service.categoryId)
                putExtra(EXTRA_CATEGORY_NAME, service.resolvedCategoryName)
                putExtra(EXTRA_CATEGORY_ICON, "")
                putExtra(EXTRA_EDIT_NAME, service.name)
                putExtra(EXTRA_EDIT_DESC, service.description)
                putExtra(EXTRA_EDIT_PRICE, service.price.toLong())
                putExtra(EXTRA_EDIT_UNIT, service.priceUnit)
            }
        }
    }
}
