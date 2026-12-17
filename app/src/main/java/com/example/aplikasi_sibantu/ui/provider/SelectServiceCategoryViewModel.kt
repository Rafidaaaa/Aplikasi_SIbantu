package com.example.aplikasi_sibantu.ui.provider

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasi_sibantu.data.provider.ProviderServiceRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ProviderServiceResult
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusResult
import com.example.aplikasi_sibantu.data.remote.model.CategoryDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SelectCategoryUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val categories: List<CategoryDto> = emptyList(),
    val selectedCategoryId: Long? = null,
    val errorMessage: String? = null,
    val kickOutMessage: String? = null,
) {
    val selectedCategory: CategoryDto?
        get() = categories.firstOrNull { it.id == selectedCategoryId }
}

class SelectServiceCategoryViewModel(application: Application) : AndroidViewModel(application) {

    private val statusRepo = ServerProviderStatusRepositoryProvider.get(application)
    private val serviceRepo = ProviderServiceRepositoryProvider.get(application)

    private val _uiState = MutableStateFlow(SelectCategoryUiState())
    val uiState: StateFlow<SelectCategoryUiState> = _uiState.asStateFlow()

    private var hasLoadedOnce = false

    fun initialize(preselectedId: Long?) {
        if (!hasLoadedOnce) {
            hasLoadedOnce = true
            if (preselectedId != null && preselectedId > 0L) {
                _uiState.update { it.copy(selectedCategoryId = preselectedId) }
            }
            verifyAndLoadCategories(isPullRefresh = false)
        }
    }

    fun selectCategory(categoryId: Long) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun verifyAndLoadCategories(isPullRefresh: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isPullRefresh && it.categories.isEmpty(),
                    isRefreshing = isPullRefresh,
                    errorMessage = null,
                )
            }

            // Hanya penyedia berstatus Disetujui (dari API) yang boleh membuka alur ini
            when (val status = statusRepo.fetchLiveStatus()) {
                is ServerProviderStatusResult.Approved -> Unit
                is ServerProviderStatusResult.Pending -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            kickOutMessage = "Akses ditolak: status penyedia masih Menunggu Verifikasi admin.",
                        )
                    }
                    return@launch
                }
                is ServerProviderStatusResult.Rejected -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            kickOutMessage = "Akses ditolak: pendaftaran penyedia berstatus Ditolak.",
                        )
                    }
                    return@launch
                }
                ServerProviderStatusResult.NotRegistered -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            kickOutMessage = "Halaman ini hanya untuk penyedia jasa yang telah disetujui admin.",
                        )
                    }
                    return@launch
                }
                is ServerProviderStatusResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            kickOutMessage = status.message,
                        )
                    }
                    return@launch
                }
                is ServerProviderStatusResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = status.message,
                        )
                    }
                    return@launch
                }
            }

            when (val catRes = serviceRepo.getAllActiveCategories()) {
                is ProviderServiceResult.Success -> {
                    _uiState.update { state ->
                        val validSelection = state.selectedCategoryId?.takeIf { id ->
                            catRes.data.any { it.id == id }
                        }
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            categories = catRes.data,
                            selectedCategoryId = validSelection,
                            errorMessage = null,
                        )
                    }
                }
                is ProviderServiceResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, kickOutMessage = catRes.message)
                    }
                }
                is ProviderServiceResult.Forbidden -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, kickOutMessage = catRes.message)
                    }
                }
                is ProviderServiceResult.ValidationError -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = catRes.message)
                    }
                }
                is ProviderServiceResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = catRes.message)
                    }
                }
            }
        }
    }
}
