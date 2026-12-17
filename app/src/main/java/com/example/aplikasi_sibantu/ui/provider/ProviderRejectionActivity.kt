package com.example.aplikasi_sibantu.ui.provider

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.data.auth.AuthRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepository
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusResult
import com.example.aplikasi_sibantu.databinding.ActivityProviderRejectionBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Halaman alasan penolakan pendaftaran penyedia beserta tombol "Kirim Ulang Formulir".
 * Selalu mengambil status dan alasan terbaru langsung dari API (GET /api/provider/profile).
 */
class ProviderRejectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProviderRejectionBinding
    private lateinit var serverProviderStatusRepository: ServerProviderStatusRepository

    private var fetchJob: Job? = null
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

        if (!AuthRepositoryProvider.get(this).isLoggedIn()) {
            finish()
            return
        }

        serverProviderStatusRepository = ServerProviderStatusRepositoryProvider.get(this)
        binding = ActivityProviderRejectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        setupActions()

        val initialReason = intent.getStringExtra(EXTRA_REJECTION_REASON)?.trim().orEmpty()
        binding.tvRejectionReasonText.text = initialReason.ifEmpty {
            getString(R.string.provider_rejection_reason_fallback)
        }

        fetchLiveRejectionStatus(isPullRefresh = false)
    }

    override fun onResume() {
        super.onResume()
        fetchLiveRejectionStatus(isPullRefresh = false)
    }

    private fun applySystemBarInsets() {
        val baseHeaderTop = binding.headerContent.paddingTop
        val baseScrollBottom = binding.scrollRejection.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootProviderRejection) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseHeaderTop + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            binding.scrollRejection.setPadding(
                binding.scrollRejection.paddingLeft,
                binding.scrollRejection.paddingTop,
                binding.scrollRejection.paddingRight,
                baseScrollBottom + navBarBottom,
            )
            insets
        }
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener { finish() }

        binding.swipeRefreshRejection.setColorSchemeColors(
            ContextCompat.getColor(this, R.color.sibantu_primary),
        )
        binding.swipeRefreshRejection.setOnRefreshListener {
            fetchLiveRejectionStatus(isPullRefresh = true)
        }

        binding.btnRetryRejection.setOnClickListener {
            fetchLiveRejectionStatus(isPullRefresh = false)
        }

        binding.btnResubmitForm.setOnClickListener {
            val now = SystemClock.elapsedRealtime()
            if (now - lastClickElapsedMs < CLICK_DEBOUNCE_MS) return@setOnClickListener
            lastClickElapsedMs = now

            val intent = Intent(this, ProviderFormActivity::class.java).apply {
                putExtra(ProviderFormActivity.EXTRA_ALLOW_RESUBMIT, true)
            }
            startActivity(intent)
        }
    }

    private fun fetchLiveRejectionStatus(isPullRefresh: Boolean) {
        if (!isPullRefresh) {
            binding.layoutRejectionLoading.visibility = View.VISIBLE
            binding.btnRetryRejection.visibility = View.GONE
        }

        fetchJob?.cancel()
        fetchJob = lifecycleScope.launch {
            val result = serverProviderStatusRepository.fetchLiveStatus()
            binding.swipeRefreshRejection.isRefreshing = false
            binding.layoutRejectionLoading.visibility = View.GONE

            when (result) {
                is ServerProviderStatusResult.Rejected -> {
                    val liveReason = result.profile.rejectionReason?.trim().orEmpty()
                    binding.tvRejectionReasonText.text = liveReason.ifEmpty {
                        getString(R.string.provider_rejection_reason_fallback)
                    }
                    binding.boxStatusIcon.setBackgroundResource(R.drawable.bg_circle_error_soft)
                    binding.ivStatusIcon.setImageResource(R.drawable.ic_shield_alert_filled)
                    binding.tvRejectionBadge.setBackgroundResource(R.drawable.bg_badge_rejected)
                    binding.tvRejectionBadge.setTextColor(
                        ContextCompat.getColor(this@ProviderRejectionActivity, R.color.sibantu_error),
                    )
                    binding.tvRejectionBadge.text = getString(R.string.provider_rejection_badge)
                    binding.tvRejectionTitle.text = getString(R.string.provider_rejection_title)
                    binding.tvRejectionSubtitle.text = getString(R.string.provider_rejection_subtitle)
                    binding.layoutReasonBox.visibility = View.VISIBLE
                    binding.tvRejectionGuide.visibility = View.VISIBLE
                    binding.btnResubmitForm.visibility = View.VISIBLE
                    binding.btnRetryRejection.visibility = View.GONE
                }
                is ServerProviderStatusResult.Pending -> {
                    binding.boxStatusIcon.setBackgroundResource(R.drawable.bg_circle_peach)
                    binding.ivStatusIcon.setImageResource(R.drawable.ic_verification_pending)
                    binding.tvRejectionBadge.setBackgroundResource(R.drawable.bg_badge_pending_peach)
                    binding.tvRejectionBadge.setTextColor(
                        ContextCompat.getColor(this@ProviderRejectionActivity, R.color.sibantu_accent_text),
                    )
                    binding.tvRejectionBadge.text = getString(R.string.profile_provider_pending_badge)
                    binding.tvRejectionTitle.text = getString(R.string.profile_provider_pending_title)
                    binding.tvRejectionSubtitle.text =
                        getString(R.string.provider_rejection_status_changed_pending)
                    binding.layoutReasonBox.visibility = View.GONE
                    binding.tvRejectionGuide.visibility = View.GONE
                    binding.btnResubmitForm.visibility = View.GONE
                    binding.btnRetryRejection.visibility = View.GONE
                }
                is ServerProviderStatusResult.Approved -> {
                    binding.boxStatusIcon.setBackgroundResource(R.drawable.bg_circle_mint)
                    binding.ivStatusIcon.setImageResource(R.drawable.ic_shield_check_filled)
                    binding.tvRejectionBadge.setBackgroundResource(R.drawable.bg_badge_ready)
                    binding.tvRejectionBadge.setTextColor(
                        ContextCompat.getColor(this@ProviderRejectionActivity, R.color.sibantu_success),
                    )
                    binding.tvRejectionBadge.text = getString(R.string.provider_dash_verified)
                    binding.tvRejectionTitle.text = getString(R.string.profile_provider_approved_title)
                    binding.tvRejectionSubtitle.text =
                        getString(R.string.provider_rejection_status_changed_approved)
                    binding.layoutReasonBox.visibility = View.GONE
                    binding.tvRejectionGuide.visibility = View.GONE
                    binding.btnResubmitForm.visibility = View.GONE
                    binding.btnRetryRejection.visibility = View.GONE
                }
                ServerProviderStatusResult.NotRegistered -> {
                    binding.layoutReasonBox.visibility = View.GONE
                    binding.tvRejectionGuide.visibility = View.VISIBLE
                    binding.btnResubmitForm.visibility = View.VISIBLE
                    binding.btnRetryRejection.visibility = View.GONE
                }
                is ServerProviderStatusResult.Unauthorized -> {
                    Toast.makeText(this@ProviderRejectionActivity, result.message, Toast.LENGTH_LONG).show()
                    finish()
                }
                is ServerProviderStatusResult.Error -> {
                    binding.btnRetryRejection.visibility = View.VISIBLE
                    Toast.makeText(this@ProviderRejectionActivity, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroy() {
        fetchJob?.cancel()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_REJECTION_REASON = "extra_provider_rejection_reason"
        private const val CLICK_DEBOUNCE_MS = 600L

        fun createIntent(context: Context, rejectionReason: String?): Intent {
            return Intent(context, ProviderRejectionActivity::class.java).apply {
                if (!rejectionReason.isNullOrBlank()) {
                    putExtra(EXTRA_REJECTION_REASON, rejectionReason)
                }
            }
        }
    }
}
