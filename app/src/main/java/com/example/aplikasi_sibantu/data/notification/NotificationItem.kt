package com.example.aplikasi_sibantu.data.notification

data class NotificationItem(
    val id: Long,
    val title: String,
    val message: String,
    val type: NotificationType,
    val rawType: String = "",
    val referenceId: Long? = null,
    val isRead: Boolean = false,
    val createdAtMillis: Long,
) {
    val isProviderApproved: Boolean
        get() = type == NotificationType.PROVIDER_VERIFICATION &&
            (title.contains("disetujui", ignoreCase = true) ||
                title.contains("terverifikasi", ignoreCase = true) ||
                message.contains("disetujui", ignoreCase = true))

    val isProviderRejected: Boolean
        get() = type == NotificationType.PROVIDER_VERIFICATION &&
            (title.contains("ditolak", ignoreCase = true) ||
                message.contains("ditolak", ignoreCase = true))

    val isOfficialAdmin: Boolean
        get() = type == NotificationType.PROVIDER_VERIFICATION || type == NotificationType.SYSTEM

    fun displayListTitle(approvedFallbackTitle: String): String {
        return if (isProviderApproved &&
            title.trim().equals(BACKEND_APPROVED_TITLE, ignoreCase = true)
        ) {
            approvedFallbackTitle
        } else {
            title
        }
    }

    fun displayDetailTitle(approvedFallbackTitle: String): String {
        return if (isProviderApproved &&
            title.trim().equals(BACKEND_APPROVED_TITLE, ignoreCase = true)
        ) {
            approvedFallbackTitle
        } else {
            title
        }
    }

    /**
     * Mengekstrak alasan penolakan dari pesan notifikasi API Laravel
     * ("Pengajuan profil penyedia jasa Anda ditolak. Alasan: ...").
     */
    fun extractedRejectionReason(): String? {
        val marker = "alasan:"
        val idx = message.indexOf(marker, ignoreCase = true)
        if (idx < 0) return null
        return message.substring(idx + marker.length).trim().takeIf { it.isNotEmpty() }
    }

    companion object {
        private const val BACKEND_APPROVED_TITLE = "Verifikasi Penyedia Disetujui"
    }
}
