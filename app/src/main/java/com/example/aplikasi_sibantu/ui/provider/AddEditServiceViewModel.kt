package com.example.aplikasi_sibantu.ui.provider

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasi_sibantu.data.provider.ProviderServiceRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ProviderServiceResult
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusResult
import com.example.aplikasi_sibantu.data.remote.model.ProviderServiceDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ServiceDraftItem(
    val localId: Long,
    val name: String = "",
    val description: String = "",
    val priceDigits: String = "",
    val priceUnit: String = "",
    val nameError: String? = null,
    val descriptionError: String? = null,
    val priceError: String? = null,
    val unitError: String? = null,
    val nameTouched: Boolean = false,
    val descriptionTouched: Boolean = false,
    val priceTouched: Boolean = false,
    val unitTouched: Boolean = false,
    val savedDto: ProviderServiceDto? = null,
) {
    val parsedPrice: Long
        get() = priceDigits.filter { it.isDigit() }.toLongOrNull() ?: 0L

    val isValid: Boolean
        get() = name.trim().length >= 3 &&
            description.trim().isNotEmpty() &&
            parsedPrice > 0L &&
            priceUnit.trim().isNotEmpty()
}

data class AddEditServiceUiState(
    val isEditMode: Boolean = false,
    val editServiceId: Long? = null,
    val categoryId: Long = 0L,
    val categoryName: String = "",
    val categoryIcon: String? = null,
    val drafts: List<ServiceDraftItem> = emptyList(),
    val isSubmitting: Boolean = false,
    val snackbarMessage: String? = null,
    val kickOutMessage: String? = null,
    val savedServicesForSuccess: List<ProviderServiceDto>? = null,
    val editCompleted: Boolean = false,
) {
    val canSubmit: Boolean
        get() = !isSubmitting && categoryId > 0L && drafts.isNotEmpty() && drafts.all { it.isValid }
}

/**
 * ViewModel Tambah & Ubah Layanan (23).
 * Menyimpan seluruh data yang diketik pengguna sehingga tidak hilang saat layar diputar.
 */
class AddEditServiceViewModel(application: Application) : AndroidViewModel(application) {

    private val statusRepo = ServerProviderStatusRepositoryProvider.get(application)
    private val serviceRepo = ProviderServiceRepositoryProvider.get(application)

    private val _uiState = MutableStateFlow(AddEditServiceUiState())
    val uiState: StateFlow<AddEditServiceUiState> = _uiState.asStateFlow()

    private var nextLocalId = 1L
    private var isInitialized = false

    fun initForAdd(categoryId: Long, categoryName: String, categoryIcon: String?) {
        if (isInitialized) return
        isInitialized = true
        _uiState.value = AddEditServiceUiState(
            isEditMode = false,
            categoryId = categoryId,
            categoryName = categoryName,
            categoryIcon = categoryIcon,
            drafts = listOf(ServiceDraftItem(localId = nextLocalId++)),
        )
        verifyApprovedAccess()
    }

    fun initForEdit(
        serviceId: Long,
        categoryId: Long,
        categoryName: String,
        categoryIcon: String?,
        name: String,
        description: String,
        price: Long,
        priceUnit: String,
    ) {
        if (isInitialized) return
        isInitialized = true
        _uiState.value = AddEditServiceUiState(
            isEditMode = true,
            editServiceId = serviceId,
            categoryId = categoryId,
            categoryName = categoryName,
            categoryIcon = categoryIcon,
            drafts = listOf(
                ServiceDraftItem(
                    localId = nextLocalId++,
                    name = name,
                    description = description,
                    priceDigits = if (price > 0L) price.toString() else "",
                    priceUnit = priceUnit,
                ),
            ),
        )
        verifyApprovedAccess()
    }

    private fun verifyApprovedAccess() {
        viewModelScope.launch {
            when (val status = statusRepo.fetchLiveStatus()) {
                is ServerProviderStatusResult.Approved -> Unit
                is ServerProviderStatusResult.Pending -> {
                    _uiState.update {
                        it.copy(kickOutMessage = "Akses ditolak: status penyedia masih Menunggu Verifikasi.")
                    }
                }
                is ServerProviderStatusResult.Rejected -> {
                    _uiState.update {
                        it.copy(kickOutMessage = "Akses ditolak: pendaftaran penyedia berstatus Ditolak.")
                    }
                }
                ServerProviderStatusResult.NotRegistered -> {
                    _uiState.update {
                        it.copy(kickOutMessage = "Halaman ini hanya untuk penyedia jasa yang telah disetujui.")
                    }
                }
                is ServerProviderStatusResult.Unauthorized -> {
                    _uiState.update { it.copy(kickOutMessage = status.message) }
                }
                is ServerProviderStatusResult.Error -> Unit
            }
        }
    }

    fun updateCategory(categoryId: Long, categoryName: String, categoryIcon: String?) {
        _uiState.update {
            it.copy(
                categoryId = categoryId,
                categoryName = categoryName,
                categoryIcon = categoryIcon,
            )
        }
    }

    fun addAnotherDraft() {
        if (_uiState.value.isEditMode || _uiState.value.isSubmitting) return
        _uiState.update { state ->
            state.copy(drafts = state.drafts + ServiceDraftItem(localId = nextLocalId++))
        }
    }

    fun removeDraft(localId: Long) {
        if (_uiState.value.isEditMode || _uiState.value.isSubmitting) return
        _uiState.update { state ->
            if (state.drafts.size <= 1) return@update state
            state.copy(drafts = state.drafts.filterNot { it.localId == localId })
        }
    }

    fun updateName(localId: Long, value: String) {
        updateDraft(localId) { item ->
            val err = if (value.trim().length < 3) "Nama layanan minimal 3 karakter." else null
            item.copy(name = value, nameTouched = true, nameError = err)
        }
    }

    fun updateDescription(localId: Long, value: String) {
        updateDraft(localId) { item ->
            val err = if (value.trim().isEmpty()) "Deskripsi layanan wajib diisi." else null
            item.copy(description = value, descriptionTouched = true, descriptionError = err)
        }
    }

    fun updatePriceDigits(localId: Long, digits: String) {
        updateDraft(localId) { item ->
            val parsed = digits.filter { it.isDigit() }.toLongOrNull() ?: 0L
            val err = if (parsed <= 0L) "Harga harus lebih besar dari 0." else null
            item.copy(priceDigits = digits, priceTouched = true, priceError = err)
        }
    }

    fun updatePriceUnit(localId: Long, value: String) {
        updateDraft(localId) { item ->
            val err = if (value.trim().isEmpty()) "Satuan harga wajib diisi." else null
            item.copy(priceUnit = value, unitTouched = true, unitError = err)
        }
    }

    fun clearSnackbarMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun submitAll() {
        val current = _uiState.value
        if (current.isSubmitting) return

        // Validasi semua kartu terlebih dahulu
        val validated = current.drafts.map { item ->
            item.copy(
                nameTouched = true,
                descriptionTouched = true,
                priceTouched = true,
                unitTouched = true,
                nameError = if (item.name.trim().length < 3) "Nama layanan minimal 3 karakter." else null,
                descriptionError = if (item.description.trim().isEmpty()) "Deskripsi layanan wajib diisi." else null,
                priceError = if (item.parsedPrice <= 0L) "Harga harus lebih besar dari 0." else null,
                unitError = if (item.priceUnit.trim().isEmpty()) "Satuan harga wajib diisi." else null,
            )
        }
        if (validated.any { !it.isValid }) {
            _uiState.update { it.copy(drafts = validated) }
            return
        }

        _uiState.update { it.copy(drafts = validated, isSubmitting = true, snackbarMessage = null) }

        viewModelScope.launch {
            // Pastikan status live API masih Disetujui tepat sebelum menyimpan
            when (val status = statusRepo.fetchLiveStatus()) {
                is ServerProviderStatusResult.Approved -> Unit
                is ServerProviderStatusResult.Unauthorized -> {
                    _uiState.update { it.copy(isSubmitting = false, kickOutMessage = status.message) }
                    return@launch
                }
                is ServerProviderStatusResult.Pending,
                is ServerProviderStatusResult.Rejected,
                ServerProviderStatusResult.NotRegistered,
                -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            kickOutMessage = "Akses penyedia tidak lagi berstatus Disetujui.",
                        )
                    }
                    return@launch
                }
                is ServerProviderStatusResult.Error -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, snackbarMessage = status.message)
                    }
                    return@launch
                }
            }

            if (current.isEditMode && current.editServiceId != null) {
                submitEdit(current.editServiceId, current.categoryId, validated.first())
            } else {
                submitCreateBatch(current.categoryId, validated)
            }
        }
    }

    private suspend fun submitEdit(
        serviceId: Long,
        categoryId: Long,
        draft: ServiceDraftItem,
    ) {
        when (
            val result = serviceRepo.updateService(
                serviceId = serviceId,
                categoryId = categoryId,
                name = draft.name.trim(),
                description = draft.description.trim(),
                price = draft.parsedPrice.toDouble(),
                priceUnit = draft.priceUnit.trim(),
            )
        ) {
            is ProviderServiceResult.Success -> {
                _uiState.update { it.copy(isSubmitting = false, editCompleted = true) }
            }
            is ProviderServiceResult.Unauthorized -> {
                _uiState.update { it.copy(isSubmitting = false, kickOutMessage = result.message) }
            }
            is ProviderServiceResult.Forbidden -> {
                _uiState.update { it.copy(isSubmitting = false, kickOutMessage = result.message) }
            }
            is ProviderServiceResult.ValidationError -> {
                applyServerFieldErrors(draft.localId, result.fieldErrors, result.message)
            }
            is ProviderServiceResult.Error -> {
                _uiState.update { it.copy(isSubmitting = false, snackbarMessage = result.message) }
            }
        }
    }

    private suspend fun submitCreateBatch(
        categoryId: Long,
        drafts: List<ServiceDraftItem>,
    ) {
        val working = drafts.toMutableList()
        for (i in working.indices) {
            val item = working[i]
            // Lewati kartu yang sudah tersimpan pada percobaan sebelumnya agar tidak ganda
            if (item.savedDto != null) continue

            when (
                val result = serviceRepo.createService(
                    categoryId = categoryId,
                    name = item.name.trim(),
                    description = item.description.trim(),
                    price = item.parsedPrice.toDouble(),
                    priceUnit = item.priceUnit.trim(),
                )
            ) {
                is ProviderServiceResult.Success -> {
                    working[i] = item.copy(
                        savedDto = result.data,
                        nameError = null,
                        descriptionError = null,
                        priceError = null,
                        unitError = null,
                    )
                    _uiState.update { it.copy(drafts = working.toList()) }
                }
                is ProviderServiceResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(drafts = working.toList(), isSubmitting = false, kickOutMessage = result.message)
                    }
                    return
                }
                is ProviderServiceResult.Forbidden -> {
                    _uiState.update {
                        it.copy(drafts = working.toList(), isSubmitting = false, kickOutMessage = result.message)
                    }
                    return
                }
                is ProviderServiceResult.ValidationError -> {
                    _uiState.update { it.copy(drafts = working.toList()) }
                    applyServerFieldErrors(item.localId, result.fieldErrors, result.message)
                    return
                }
                is ProviderServiceResult.Error -> {
                    _uiState.update {
                        it.copy(
                            drafts = working.toList(),
                            isSubmitting = false,
                            snackbarMessage = result.message,
                        )
                    }
                    return
                }
            }
        }

        val allSaved = working.mapNotNull { it.savedDto }
        _uiState.update {
            it.copy(
                drafts = working.toList(),
                isSubmitting = false,
                savedServicesForSuccess = allSaved,
            )
        }
    }

    private fun applyServerFieldErrors(
        localId: Long,
        fieldErrors: Map<String, String>,
        fallbackMessage: String,
    ) {
        _uiState.update { state ->
            val updated = state.drafts.map { item ->
                if (item.localId != localId) {
                    item
                } else {
                    item.copy(
                        nameError = fieldErrors["name"] ?: item.nameError,
                        descriptionError = fieldErrors["description"] ?: item.descriptionError,
                        priceError = fieldErrors["price"] ?: item.priceError,
                        unitError = fieldErrors["price_unit"] ?: item.unitError,
                    )
                }
            }
            state.copy(
                drafts = updated,
                isSubmitting = false,
                snackbarMessage = fallbackMessage,
            )
        }
    }

    private fun updateDraft(localId: Long, transform: (ServiceDraftItem) -> ServiceDraftItem) {
        _uiState.update { state ->
            state.copy(
                drafts = state.drafts.map { item ->
                    if (item.localId == localId) transform(item) else item
                },
            )
        }
    }
}
