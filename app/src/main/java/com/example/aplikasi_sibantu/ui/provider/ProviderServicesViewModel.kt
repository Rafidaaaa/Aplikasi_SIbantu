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

enum class MyServicesFilter {
    ALL,
    ACTIVE,
    INACTIVE,
}

data class ProviderServicesUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isUpdatingItem: Boolean = false,
    val allServices: List<ProviderServiceDto> = emptyList(),
    val selectedFilter: MyServicesFilter = MyServicesFilter.ALL,
    val errorMessage: String? = null,
    val toastMessage: String? = null,
    val kickOutMessage: String? = null,
) {
    val activeCount: Int get() = allServices.count { it.isActive }
    val inactiveCount: Int get() = allServices.count { !it.isActive }
    val filteredServices: List<ProviderServiceDto>
        get() = when (selectedFilter) {
            MyServicesFilter.ALL -> allServices
            MyServicesFilter.ACTIVE -> allServices.filter { it.isActive }
            MyServicesFilter.INACTIVE -> allServices.filter { !it.isActive }
        }
}

class ProviderServicesViewModel(application: Application) : AndroidViewModel(application) {

    private val statusRepo = ServerProviderStatusRepositoryProvider.get(application)
    private val serviceRepo = ProviderServiceRepositoryProvider.get(application)

    private val _uiState = MutableStateFlow(ProviderServicesUiState())
    val uiState: StateFlow<ProviderServicesUiState> = _uiState.asStateFlow()

    fun selectFilter(filter: MyServicesFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun refreshServices(isPullRefresh: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isPullRefresh && it.allServices.isEmpty(),
                    isRefreshing = isPullRefresh,
                    errorMessage = null,
                )
            }

            // Pastikan status live API masih Disetujui
            when (val status = statusRepo.fetchLiveStatus()) {
                is ServerProviderStatusResult.Approved -> Unit
                is ServerProviderStatusResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, kickOutMessage = status.message)
                    }
                    return@launch
                }
                is ServerProviderStatusResult.Pending,
                is ServerProviderStatusResult.Rejected,
                ServerProviderStatusResult.NotRegistered,
                -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            kickOutMessage = "Halaman Layanan Saya hanya dapat dibuka jika status penyedia Disetujui.",
                        )
                    }
                    return@launch
                }
                is ServerProviderStatusResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = status.message)
                    }
                    return@launch
                }
            }

            when (val result = serviceRepo.getAllOwnServices()) {
                is ProviderServiceResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            allServices = result.data,
                            errorMessage = null,
                        )
                    }
                }
                is ProviderServiceResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, kickOutMessage = result.message)
                    }
                }
                is ProviderServiceResult.Forbidden -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, kickOutMessage = result.message)
                    }
                }
                is ProviderServiceResult.ValidationError -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = result.message)
                    }
                }
                is ProviderServiceResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun toggleServiceStatus(service: ProviderServiceDto) {
        if (_uiState.value.isUpdatingItem) return
        val newActive = !service.isActive
        _uiState.update { it.copy(isUpdatingItem = true) }

        viewModelScope.launch {
            when (val result = serviceRepo.toggleServiceStatus(service.id, active = newActive)) {
                is ProviderServiceResult.Success -> {
                    _uiState.update { state ->
                        val updatedList = state.allServices.map {
                            if (it.id == result.data.id) result.data else it
                        }
                        state.copy(
                            isUpdatingItem = false,
                            allServices = updatedList,
                            toastMessage = if (newActive) {
                                "Layanan diaktifkan kembali."
                            } else {
                                "Layanan dinonaktifkan."
                            },
                        )
                    }
                }
                is ProviderServiceResult.Unauthorized -> {
                    _uiState.update { it.copy(isUpdatingItem = false, kickOutMessage = result.message) }
                }
                is ProviderServiceResult.Forbidden -> {
                    _uiState.update { it.copy(isUpdatingItem = false, kickOutMessage = result.message) }
                }
                is ProviderServiceResult.ValidationError -> {
                    _uiState.update { it.copy(isUpdatingItem = false, toastMessage = result.message) }
                }
                is ProviderServiceResult.Error -> {
                    _uiState.update { it.copy(isUpdatingItem = false, toastMessage = result.message) }
                }
            }
        }
    }
}
