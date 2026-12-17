package com.example.aplikasi_sibantu.data.sync

import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Penyalur state sinkronisasi live (hanya di memori, bukan SharedPreferences)
 * agar badge lonceng notifikasi dan status penyedia ikut terbarui saat pengecekan
 * berkala 30 detik, saat aplikasi dibuka, atau saat ditarik untuk disegarkan.
 */
object AppLiveSyncBus {

    private val _unreadNotificationCount = MutableStateFlow(0)
    val unreadNotificationCount: StateFlow<Int> = _unreadNotificationCount.asStateFlow()

    private val _providerStatus = MutableStateFlow<ServerProviderStatusResult?>(null)
    val providerStatus: StateFlow<ServerProviderStatusResult?> = _providerStatus.asStateFlow()

    fun updateUnreadCount(count: Int) {
        _unreadNotificationCount.value = count.coerceAtLeast(0)
    }

    fun updateProviderStatus(status: ServerProviderStatusResult?) {
        _providerStatus.value = status
    }

    fun clearOnLogout() {
        _unreadNotificationCount.value = 0
        _providerStatus.value = null
    }
}
