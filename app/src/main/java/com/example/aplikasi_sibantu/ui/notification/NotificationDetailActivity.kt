package com.example.aplikasi_sibantu.ui.notification

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.core.util.SiBantuFormatters
import com.example.aplikasi_sibantu.data.auth.AuthRepository
import com.example.aplikasi_sibantu.data.auth.AuthRepositoryProvider
import com.example.aplikasi_sibantu.data.notification.NotificationItem
import com.example.aplikasi_sibantu.data.notification.NotificationRepository
import com.example.aplikasi_sibantu.data.notification.NotificationRepositoryProvider
import com.example.aplikasi_sibantu.data.notification.NotificationType
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepository
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusResult
import com.example.aplikasi_sibantu.data.remote.model.ProviderOwnProfileDto
import com.example.aplikasi_sibantu.databinding.ActivityNotificationDetailBinding
import com.example.aplikasi_sibantu.ui.provider.ProviderFormActivity
import com.example.aplikasi_sibantu.ui.provider.ProviderMainActivity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Halaman Detail Notifikasi sesuai desain 18_notifikasi_detail.png.
 *
 * Aturan wajib:
 * - Data notifikasi berasal dari API (tabel notifications), nama sapaan diambil dari akun login.
 * - Membuka detail menandai notifikasi sudah dibaca di database (PUT /api/notifications/{id}/read).
 * - Tombol "Buka Dashboard Penyedia" HANYA tampil jika status live dari API benar-benar Disetujui.
 * - Untuk notifikasi penolakan, tampilkan alasan penolakan dan tombol "Kirim Ulang Formulir".
 */
class NotificationDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationDetailBinding
    private lateinit var authRepository: AuthRepository
    private lateinit var notificationRepository: NotificationRepository
    private lateinit var serverProviderStatusRepository: ServerProviderStatusRepository

    private lateinit var notificationItem: NotificationItem
    private var lastLiveStatus: ServerProviderStatusResult? = null
    private var statusJob: Job? = null
    private var isOpeningDashboard = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        authRepository = AuthRepositoryProvider.get(this)
        if (!authRepository.isLoggedIn()) {
            finish()
            return
        }

        val parsed = extractItemFromIntent(intent)
        if (parsed == null) {
            finish()
            return
        }
        notificationItem = parsed

        notificationRepository = NotificationRepositoryProvider.get(this)
        serverProviderStatusRepository = ServerProviderStatusRepositoryProvider.get(this)

        binding = ActivityNotificationDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        setupActions()
        renderStaticNotificationContent(serverProfile = null)
        markCurrentNotificationAsRead()

        if (notificationItem.type == NotificationType.PROVIDER_VERIFICATION) {
            verifyLiveProviderStatus(isPullRefresh = false)
            startPeriodicStatusPolling()
        }
    }

    override fun onResume() {
        super.onResume()
        if (notificationItem.type == NotificationType.PROVIDER_VERIFICATION) {
            verifyLiveProviderStatus(isPullRefresh = false)
        }
    }

    private fun startPeriodicStatusPolling() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    delay(POLL_INTERVAL_MS)
                    if (authRepository.isLoggedIn()) {
                        verifyLiveProviderStatus(isPullRefresh = false, silent = true)
                    }
                }
            }
        }
    }

    private fun applySystemBarInsets() {
        val baseHeaderTop = binding.headerContent.paddingTop
        val baseScrollBottom = binding.scrollDetail.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootNotificationDetail) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseHeaderTop + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            binding.scrollDetail.setPadding(
                binding.scrollDetail.paddingLeft,
                binding.scrollDetail.paddingTop,
                binding.scrollDetail.paddingRight,
                baseScrollBottom + navBarBottom,
            )
            insets
        }
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener { finish() }

        binding.swipeRefreshDetail.setColorSchemeColors(
            ContextCompat.getColor(this, R.color.sibantu_primary),
        )
        binding.swipeRefreshDetail.setOnRefreshListener {
            if (notificationItem.type == NotificationType.PROVIDER_VERIFICATION) {
                verifyLiveProviderStatus(isPullRefresh = true)
            } else {
                lifecycleScope.launch {
                    notificationRepository.getUnreadCount()
                    binding.swipeRefreshDetail.isRefreshing = false
                }
            }
        }
    }

    private fun markCurrentNotificationAsRead() {
        if (notificationItem.isRead) return
        lifecycleScope.launch {
            notificationRepository.markAsRead(notificationItem.id)
            notificationRepository.getUnreadCount()
            notificationItem = notificationItem.copy(isRead = true)
        }
    }

    private fun verifyLiveProviderStatus(isPullRefresh: Boolean, silent: Boolean = false) {
        if (!isPullRefresh && !silent && lastLiveStatus == null) {
            binding.layoutVerifyingStatus.visibility = View.VISIBLE
            binding.btnDetailAction.visibility = View.GONE
        }

        statusJob?.cancel()
        statusJob = lifecycleScope.launch {
            val result = serverProviderStatusRepository.fetchLiveStatus()
            notificationRepository.getUnreadCount()
            binding.swipeRefreshDetail.isRefreshing = false
            binding.layoutVerifyingStatus.visibility = View.GONE

            lastLiveStatus = result
            applyLiveStatusToDetail(result, silent = silent)
        }
    }

    private fun renderStaticNotificationContent(serverProfile: ProviderOwnProfileDto?) {
        val (iconBgRes, iconRes) = NotificationAdapter.styleForItem(notificationItem)
        binding.boxDetailIcon.setBackgroundResource(iconBgRes)
        binding.ivDetailIcon.setImageResource(iconRes)

        if (notificationItem.isOfficialAdmin) {
            binding.tvDetailSender.text = getString(R.string.notifications_sender_admin)
            binding.ivDetailVerifiedSeal.visibility = View.VISIBLE
            binding.tvDetailHeaderSubtitle.text = getString(R.string.notifications_detail_subtitle)
        } else {
            binding.tvDetailSender.text = getString(R.string.notifications_sender_system)
            binding.ivDetailVerifiedSeal.visibility = View.GONE
            binding.tvDetailHeaderSubtitle.text = labelForType(notificationItem.type)
        }

        binding.tvDetailTime.text = SiBantuFormatters.formatDetailTimeWib(notificationItem.createdAtMillis)

        binding.tvDetailTitle.text = notificationItem.displayDetailTitle(
            getString(R.string.notifications_approved_title_detail),
        )

        // Bangun sapaan dinamis dari nama akun login (tidak pernah ditulis tetap "Rahmat")
        val greeting = buildDynamicGreeting(serverProfile?.gender)
        binding.tvDetailBody.text = "$greeting, ${notificationItem.message}"

        // Badge awal & tampilan default untuk tipe non-verifikasi
        when {
            notificationItem.isProviderApproved -> {
                setStatusBadge(
                    text = getString(R.string.notifications_badge_verified),
                    bgRes = R.drawable.bg_badge_mint_pill,
                    textColorRes = R.color.sibantu_primary,
                )
                binding.layoutSummaryBox.visibility = View.VISIBLE
                binding.layoutSummaryBox.setBackgroundResource(R.drawable.bg_notif_summary_box)
                bindSummaryRows(
                    row1Label = getString(R.string.notifications_table_status_label),
                    row1Value = getString(R.string.notifications_table_status_active),
                    row1ValueColorRes = R.color.sibantu_primary,
                    row2Label = getString(R.string.notifications_table_role_label),
                    row2Value = getString(R.string.notifications_table_role_provider),
                    row2ValueColorRes = R.color.sibantu_ink,
                    row3Label = getString(R.string.notifications_table_access_label),
                    row3Value = getString(R.string.notifications_table_access_provider),
                    row3ValueColorRes = R.color.sibantu_ink,
                )
                binding.tvDetailClosing.visibility = View.GONE
                // Tombol Dashboard tetap disembunyikan sampai status live API terkonfirmasi Disetujui
                binding.btnDetailAction.visibility = View.GONE
            }
            notificationItem.isProviderRejected -> {
                setStatusBadge(
                    text = getString(R.string.notifications_badge_rejected),
                    bgRes = R.drawable.bg_badge_rejected,
                    textColorRes = R.color.sibantu_error,
                )
                val reasonFromMsg = notificationItem.extractedRejectionReason()
                    ?: "Silakan periksa kembali kelengkapan data dan dokumen."
                binding.layoutSummaryBox.visibility = View.VISIBLE
                binding.layoutSummaryBox.setBackgroundResource(R.drawable.bg_notif_summary_box_error)
                bindSummaryRows(
                    row1Label = getString(R.string.notifications_table_status_label),
                    row1Value = getString(R.string.notifications_table_status_rejected),
                    row1ValueColorRes = R.color.sibantu_error,
                    row2Label = getString(R.string.notifications_table_reason_label),
                    row2Value = reasonFromMsg,
                    row2ValueColorRes = R.color.sibantu_ink,
                    row3Label = getString(R.string.notifications_table_next_label),
                    row3Value = getString(R.string.notifications_table_next_resubmit),
                    row3ValueColorRes = R.color.sibantu_primary,
                )
                binding.tvDetailClosing.visibility = View.VISIBLE
                binding.tvDetailClosing.text = getString(R.string.notifications_rejected_closing)
                binding.btnDetailAction.visibility = View.GONE
            }
            else -> {
                setStatusBadge(
                    text = labelForType(notificationItem.type),
                    bgRes = R.drawable.bg_badge_mint_pill,
                    textColorRes = R.color.sibantu_primary,
                )
                binding.layoutSummaryBox.visibility = View.GONE
                binding.tvDetailClosing.visibility = View.GONE
                binding.btnDetailAction.visibility = View.GONE
            }
        }
    }

    private fun applyLiveStatusToDetail(result: ServerProviderStatusResult, silent: Boolean) {
        when (result) {
            is ServerProviderStatusResult.Approved -> {
                // Perbarui sapaan bila profil server memiliki informasi gender
                val greeting = buildDynamicGreeting(result.profile.gender)
                binding.tvDetailBody.text = "$greeting, ${notificationItem.message}"

                if (notificationItem.isProviderApproved) {
                    setStatusBadge(
                        text = getString(R.string.notifications_badge_verified),
                        bgRes = R.drawable.bg_badge_mint_pill,
                        textColorRes = R.color.sibantu_primary,
                    )
                    binding.layoutSummaryBox.visibility = View.VISIBLE
                    binding.layoutSummaryBox.setBackgroundResource(R.drawable.bg_notif_summary_box)
                    bindSummaryRows(
                        row1Label = getString(R.string.notifications_table_status_label),
                        row1Value = getString(R.string.notifications_table_status_active),
                        row1ValueColorRes = R.color.sibantu_primary,
                        row2Label = getString(R.string.notifications_table_role_label),
                        row2Value = getString(R.string.notifications_table_role_provider),
                        row2ValueColorRes = R.color.sibantu_ink,
                        row3Label = getString(R.string.notifications_table_access_label),
                        row3Value = getString(R.string.notifications_table_access_provider),
                        row3ValueColorRes = R.color.sibantu_ink,
                    )
                    binding.tvDetailClosing.visibility = View.VISIBLE
                    binding.tvDetailClosing.text = getString(R.string.notifications_approved_closing)
                    showOpenDashboardButton()
                } else {
                    // Notifikasi lama (penolakan sebelumnya), tetapi saat ini akun sudah Disetujui
                    binding.tvDetailClosing.visibility = View.VISIBLE
                    binding.tvDetailClosing.text = getString(R.string.notifications_approved_closing)
                    showOpenDashboardButton()
                }
            }
            is ServerProviderStatusResult.Rejected -> {
                val greeting = buildDynamicGreeting(result.profile.gender)
                binding.tvDetailBody.text = "$greeting, ${notificationItem.message}"

                val liveReason = result.profile.rejectionReason?.trim()?.takeIf { it.isNotEmpty() }
                    ?: notificationItem.extractedRejectionReason()
                    ?: "Silakan periksa kembali kelengkapan data dan dokumen."

                setStatusBadge(
                    text = getString(R.string.notifications_badge_rejected),
                    bgRes = R.drawable.bg_badge_rejected,
                    textColorRes = R.color.sibantu_error,
                )
                binding.layoutSummaryBox.visibility = View.VISIBLE
                binding.layoutSummaryBox.setBackgroundResource(R.drawable.bg_notif_summary_box_error)
                bindSummaryRows(
                    row1Label = getString(R.string.notifications_table_status_label),
                    row1Value = getString(R.string.notifications_table_status_rejected),
                    row1ValueColorRes = R.color.sibantu_error,
                    row2Label = getString(R.string.notifications_table_reason_label),
                    row2Value = liveReason,
                    row2ValueColorRes = R.color.sibantu_ink,
                    row3Label = getString(R.string.notifications_table_next_label),
                    row3Value = getString(R.string.notifications_table_next_resubmit),
                    row3ValueColorRes = R.color.sibantu_primary,
                )
                binding.tvDetailClosing.visibility = View.VISIBLE
                binding.tvDetailClosing.text = getString(R.string.notifications_rejected_closing)
                showResubmitFormButton()
            }
            is ServerProviderStatusResult.Pending -> {
                val greeting = buildDynamicGreeting(result.profile.gender)
                binding.tvDetailBody.text = "$greeting, ${notificationItem.message}"

                setStatusBadge(
                    text = getString(R.string.notifications_badge_pending),
                    bgRes = R.drawable.bg_badge_pending_peach,
                    textColorRes = R.color.sibantu_accent_text,
                )
                binding.layoutSummaryBox.visibility = View.VISIBLE
                binding.layoutSummaryBox.setBackgroundResource(R.drawable.bg_notif_summary_box)
                bindSummaryRows(
                    row1Label = getString(R.string.notifications_table_status_label),
                    row1Value = getString(R.string.notifications_table_status_pending),
                    row1ValueColorRes = R.color.sibantu_accent_text,
                    row2Label = getString(R.string.notifications_table_role_label),
                    row2Value = getString(R.string.notifications_table_role_seeker),
                    row2ValueColorRes = R.color.sibantu_ink,
                    row3Label = getString(R.string.notifications_table_access_label),
                    row3Value = getString(R.string.notifications_table_access_inactive),
                    row3ValueColorRes = R.color.sibantu_text_secondary,
                )
                binding.tvDetailClosing.visibility = View.VISIBLE
                binding.tvDetailClosing.text = getString(R.string.notifications_revoked_closing)
                // Bukan Disetujui -> sembunyikan tombol Dashboard
                binding.btnDetailAction.visibility = View.GONE
            }
            ServerProviderStatusResult.NotRegistered -> {
                binding.layoutSummaryBox.visibility = View.VISIBLE
                binding.layoutSummaryBox.setBackgroundResource(R.drawable.bg_notif_summary_box)
                bindSummaryRows(
                    row1Label = getString(R.string.notifications_table_status_label),
                    row1Value = getString(R.string.notifications_table_status_unregistered),
                    row1ValueColorRes = R.color.sibantu_text_secondary,
                    row2Label = getString(R.string.notifications_table_role_label),
                    row2Value = getString(R.string.notifications_table_role_seeker),
                    row2ValueColorRes = R.color.sibantu_ink,
                    row3Label = getString(R.string.notifications_table_access_label),
                    row3Value = getString(R.string.notifications_table_access_inactive),
                    row3ValueColorRes = R.color.sibantu_text_secondary,
                )
                if (notificationItem.isProviderRejected) {
                    binding.tvDetailClosing.visibility = View.VISIBLE
                    binding.tvDetailClosing.text = getString(R.string.notifications_rejected_closing)
                    showResubmitFormButton()
                } else {
                    binding.tvDetailClosing.visibility = View.VISIBLE
                    binding.tvDetailClosing.text = getString(R.string.notifications_revoked_closing)
                    binding.btnDetailAction.visibility = View.GONE
                }
            }
            is ServerProviderStatusResult.Unauthorized -> {
                binding.btnDetailAction.visibility = View.GONE
                Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                finish()
            }
            is ServerProviderStatusResult.Error -> {
                // Fail-closed: saat gagal menghubungi server, tombol Dashboard TIDAK ditampilkan
                binding.btnDetailAction.visibility = View.GONE
                if (!silent) {
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showOpenDashboardButton() {
        binding.btnDetailAction.visibility = View.VISIBLE
        binding.btnDetailAction.isEnabled = true
        binding.btnDetailAction.text = getString(R.string.notifications_action_open_dashboard)
        binding.btnDetailAction.setOnClickListener {
            verifyAndOpenProviderDashboard()
        }
    }

    private fun showResubmitFormButton() {
        binding.btnDetailAction.visibility = View.VISIBLE
        binding.btnDetailAction.isEnabled = true
        binding.btnDetailAction.text = getString(R.string.notifications_action_resubmit)
        binding.btnDetailAction.setOnClickListener {
            val intent = Intent(this, ProviderFormActivity::class.java).apply {
                putExtra(ProviderFormActivity.EXTRA_ALLOW_RESUBMIT, true)
            }
            startActivity(intent)
        }
    }

    private fun verifyAndOpenProviderDashboard() {
        if (isOpeningDashboard) return
        isOpeningDashboard = true
        binding.btnDetailAction.isEnabled = false
        binding.btnDetailAction.text = getString(R.string.profile_provider_verifying_button)

        lifecycleScope.launch {
            val result = serverProviderStatusRepository.fetchLiveStatus()
            isOpeningDashboard = false
            lastLiveStatus = result

            when (result) {
                is ServerProviderStatusResult.Approved -> {
                    binding.btnDetailAction.isEnabled = true
                    binding.btnDetailAction.text = getString(R.string.notifications_action_open_dashboard)
                    startActivity(Intent(this@NotificationDetailActivity, ProviderMainActivity::class.java))
                }
                else -> {
                    applyLiveStatusToDetail(result, silent = false)
                    if (result !is ServerProviderStatusResult.Unauthorized &&
                        result !is ServerProviderStatusResult.Error
                    ) {
                        Toast.makeText(
                            this@NotificationDetailActivity,
                            getString(R.string.provider_dash_access_denied),
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                }
            }
        }
    }

    private fun buildDynamicGreeting(gender: String?): String {
        val fullName = authRepository.getCurrentUser()?.fullName?.trim().orEmpty()
        if (fullName.isEmpty()) return "Halo"
        return when (gender?.trim()?.lowercase()) {
            "male" -> "Halo Pak $fullName"
            "female" -> "Halo Ibu $fullName"
            else -> "Halo $fullName"
        }
    }

    private fun setStatusBadge(text: String, bgRes: Int, textColorRes: Int) {
        binding.tvDetailStatusBadge.text = text
        binding.tvDetailStatusBadge.setBackgroundResource(bgRes)
        binding.tvDetailStatusBadge.setTextColor(ContextCompat.getColor(this, textColorRes))
    }

    private fun bindSummaryRows(
        row1Label: String,
        row1Value: String,
        row1ValueColorRes: Int,
        row2Label: String,
        row2Value: String,
        row2ValueColorRes: Int,
        row3Label: String,
        row3Value: String,
        row3ValueColorRes: Int,
    ) {
        binding.tvRow1Label.text = row1Label
        binding.tvRow1Value.text = row1Value
        binding.tvRow1Value.setTextColor(ContextCompat.getColor(this, row1ValueColorRes))

        binding.tvRow2Label.text = row2Label
        binding.tvRow2Value.text = row2Value
        binding.tvRow2Value.setTextColor(ContextCompat.getColor(this, row2ValueColorRes))

        binding.tvRow3Label.text = row3Label
        binding.tvRow3Value.text = row3Value
        binding.tvRow3Value.setTextColor(ContextCompat.getColor(this, row3ValueColorRes))
    }

    private fun labelForType(type: NotificationType): String = when (type) {
        NotificationType.PROVIDER_VERIFICATION -> getString(R.string.notifications_type_verification)
        NotificationType.ORDER -> getString(R.string.notifications_type_order)
        NotificationType.PAYMENT -> getString(R.string.notifications_type_payment)
        NotificationType.COMPLAINT -> getString(R.string.notifications_type_complaint)
        NotificationType.SYSTEM -> getString(R.string.notifications_type_system)
    }

    private fun extractItemFromIntent(intent: Intent): NotificationItem? {
        val id = intent.getLongExtra(EXTRA_ID, -1L)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return null
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: ""
        if (id <= 0L) return null

        val typeName = intent.getStringExtra(EXTRA_TYPE) ?: NotificationType.SYSTEM.name
        val type = runCatching { NotificationType.valueOf(typeName) }
            .getOrDefault(NotificationType.SYSTEM)
        val rawType = intent.getStringExtra(EXTRA_RAW_TYPE) ?: ""
        val refId = intent.getLongExtra(EXTRA_REFERENCE_ID, -1L).takeIf { it > 0L }
        val isRead = intent.getBooleanExtra(EXTRA_IS_READ, false)
        val createdAtMillis = intent.getLongExtra(EXTRA_CREATED_AT, System.currentTimeMillis())

        return NotificationItem(
            id = id,
            title = title,
            message = message,
            type = type,
            rawType = rawType,
            referenceId = refId,
            isRead = isRead,
            createdAtMillis = createdAtMillis,
        )
    }

    override fun onDestroy() {
        statusJob?.cancel()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_ID = "extra_notif_id"
        private const val EXTRA_TITLE = "extra_notif_title"
        private const val EXTRA_MESSAGE = "extra_notif_message"
        private const val EXTRA_TYPE = "extra_notif_type"
        private const val EXTRA_RAW_TYPE = "extra_notif_raw_type"
        private const val EXTRA_REFERENCE_ID = "extra_notif_reference_id"
        private const val EXTRA_IS_READ = "extra_notif_is_read"
        private const val EXTRA_CREATED_AT = "extra_notif_created_at"
        private const val POLL_INTERVAL_MS = 30_000L

        fun createIntent(context: Context, item: NotificationItem): Intent {
            return Intent(context, NotificationDetailActivity::class.java).apply {
                putExtra(EXTRA_ID, item.id)
                putExtra(EXTRA_TITLE, item.title)
                putExtra(EXTRA_MESSAGE, item.message)
                putExtra(EXTRA_TYPE, item.type.name)
                putExtra(EXTRA_RAW_TYPE, item.rawType)
                putExtra(EXTRA_REFERENCE_ID, item.referenceId ?: -1L)
                putExtra(EXTRA_IS_READ, item.isRead)
                putExtra(EXTRA_CREATED_AT, item.createdAtMillis)
            }
        }
    }
}
