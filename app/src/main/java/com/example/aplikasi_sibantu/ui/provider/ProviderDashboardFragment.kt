package com.example.aplikasi_sibantu.ui.provider

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.core.util.RemoteImageLoader
import com.example.aplikasi_sibantu.core.util.SiBantuFormatters
import com.example.aplikasi_sibantu.data.auth.AuthRepositoryProvider
import com.example.aplikasi_sibantu.data.auth.UserAccount
import com.example.aplikasi_sibantu.data.provider.ProviderDashboardRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ProviderDashboardSummaryResult
import com.example.aplikasi_sibantu.data.provider.ProviderServiceRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ProviderServiceResult
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusResult
import com.example.aplikasi_sibantu.data.remote.model.ProviderDashboardStats
import com.example.aplikasi_sibantu.data.remote.model.ProviderOwnProfileDto
import com.example.aplikasi_sibantu.data.remote.model.ProviderServiceDto
import com.example.aplikasi_sibantu.data.sync.AppLiveSyncBus
import com.example.aplikasi_sibantu.databinding.FragmentProviderDashboardBinding
import com.example.aplikasi_sibantu.databinding.ItemDashboardServicePreviewBinding
import com.example.aplikasi_sibantu.ui.notification.NotificationActivity
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale

class ProviderDashboardFragment : Fragment() {

    private var _binding: FragmentProviderDashboardBinding? = null
    private val binding get() = _binding!!

    // Seluruh statistik dan saldo hanya berasal dari respons live API Laravel (tanpa data contoh)
    private var liveStats: ProviderDashboardStats? = null
    private var ownServices: List<ProviderServiceDto> = emptyList()
    private var servicesFetchJob: Job? = null
    private var statsFetchJob: Job? = null
    private var availabilityJob: Job? = null
    private var isUpdatingAvailability = false
    private var lastClickElapsedMs = 0L

    private val readySwitchListener = CompoundButton.OnCheckedChangeListener { _, isChecked ->
        submitAvailabilityChange(targetReady = isChecked)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProviderDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        applyStatusBarInset()
        setupActions()
        observeUnreadNotifications()
        renderDashboard((activity as? ProviderMainActivity)?.getVerifiedServerProfile())
        loadOwnServicesFromApi()
        loadDashboardStatsFromApi()
    }

    private fun observeUnreadNotifications() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                AppLiveSyncBus.unreadNotificationCount.collect { count ->
                    if (_binding == null) return@collect
                    renderBadgeCount(count)
                }
            }
        }
    }

    private fun renderBadgeCount(unreadCount: Int) {
        if (unreadCount > 0) {
            binding.tvNotificationBadge.visibility = View.VISIBLE
            binding.tvNotificationBadge.text =
                if (unreadCount > 99) "99+" else unreadCount.toString()
        } else {
            binding.tvNotificationBadge.visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        renderDashboard((activity as? ProviderMainActivity)?.getVerifiedServerProfile())
        loadOwnServicesFromApi()
        loadDashboardStatsFromApi()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && _binding != null) {
            renderDashboard((activity as? ProviderMainActivity)?.getVerifiedServerProfile())
            loadOwnServicesFromApi()
            loadDashboardStatsFromApi()
        }
    }

    fun onServerProfileUpdated(profile: ProviderOwnProfileDto) {
        if (_binding != null) {
            renderDashboard(profile)
            loadOwnServicesFromApi()
            loadDashboardStatsFromApi()
        }
    }

    private fun applyStatusBarInset() {
        val baseTopPadding = binding.headerContent.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.swipeRefreshProviderDashboard) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseTopPadding + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.swipeRefreshProviderDashboard)
    }

    private fun setupActions() {
        binding.swipeRefreshProviderDashboard.setColorSchemeColors(
            ContextCompat.getColor(requireContext(), R.color.sibantu_primary),
        )
        binding.swipeRefreshProviderDashboard.setOnRefreshListener {
            loadOwnServicesFromApi()
            loadDashboardStatsFromApi()
            val host = activity as? ProviderMainActivity
            if (host != null) {
                host.requestManualRefresh {
                    if (_binding != null) {
                        binding.swipeRefreshProviderDashboard.isRefreshing = false
                    }
                }
            } else {
                binding.swipeRefreshProviderDashboard.isRefreshing = false
            }
        }

        binding.btnNotification.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }

        binding.switchReady.setOnCheckedChangeListener(readySwitchListener)

        val openAreaPlaceholder = View.OnClickListener {
            startActivity(
                ProviderPlaceholderActivity.createIntent(
                    context = requireContext(),
                    mode = ProviderPlaceholderActivity.MODE_MANAGE_AREA,
                ),
            )
        }
        binding.btnManageArea.setOnClickListener(openAreaPlaceholder)
        binding.btnAddAreaPill.setOnClickListener(openAreaPlaceholder)

        val openSelectCategory = View.OnClickListener {
            if (!allowDebouncedClick()) return@OnClickListener
            startActivity(SelectServiceCategoryActivity.createIntent(requireContext()))
        }
        binding.btnAddService.setOnClickListener(openSelectCategory)
        binding.btnAddServiceOutlined.setOnClickListener(openSelectCategory)

        binding.btnSeeAllMyServices.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            startActivity(ProviderServicesActivity.createIntent(requireContext()))
        }
    }

    private fun loadOwnServicesFromApi() {
        val context = context ?: return
        val profile = (activity as? ProviderMainActivity)?.getVerifiedServerProfile()
        if (profile == null || !profile.verified.equals("approved", ignoreCase = true)) {
            return
        }

        servicesFetchJob?.cancel()
        servicesFetchJob = viewLifecycleOwner.lifecycleScope.launch {
            val result = ProviderServiceRepositoryProvider.get(context).getAllOwnServices()
            if (_binding == null) return@launch
            if (result is ProviderServiceResult.Success) {
                ownServices = result.data
                renderOwnServicesSection(ownServices)
                val currentProfile = (activity as? ProviderMainActivity)?.getVerifiedServerProfile()
                if (currentProfile != null && !isUpdatingAvailability) {
                    updateReadyToggleUi(currentProfile.isReady)
                }
            }
        }
    }

    private fun loadDashboardStatsFromApi() {
        val context = context ?: return
        val host = activity as? ProviderMainActivity
        val profile = host?.getVerifiedServerProfile()
        if (profile == null || !profile.isApproved) {
            return
        }

        statsFetchJob?.cancel()
        statsFetchJob = viewLifecycleOwner.lifecycleScope.launch {
            val result = ProviderDashboardRepositoryProvider.get(context)
                .fetchDashboardSummary(providerProfileId = profile.id)
            if (_binding == null) return@launch

            when (result) {
                is ProviderDashboardSummaryResult.Success -> {
                    liveStats = result.stats
                    renderStatsAndBalance(result.stats)
                    result.freshUser?.let { bindUserIdentity(it) }
                }
                is ProviderDashboardSummaryResult.Unauthorized -> {
                    host.handleProviderAccessRevoked(result.message)
                }
                is ProviderDashboardSummaryResult.Error -> {
                    // Jangan menampilkan data contoh palsu saat API gagal
                    renderStatsAndBalance(liveStats)
                }
            }
        }
    }

    private fun bindUserIdentity(user: UserAccount) {
        binding.tvProviderGreeting.text =
            getString(R.string.home_greeting_user, user.fullName)
        RemoteImageLoader.load(
            scope = viewLifecycleOwner.lifecycleScope,
            imageView = binding.ivProviderAvatar,
            rawUrl = user.photoUrl,
            fallbackRes = R.drawable.ic_avatar_default,
        )
    }

    private fun renderStatsAndBalance(stats: ProviderDashboardStats?) {
        val placeholder = getString(R.string.provider_dash_stat_loading)
        if (stats == null) {
            binding.tvBalanceAmount.text = placeholder
            binding.tvStatNewOrders.text = placeholder
            binding.tvStatInProgress.text = placeholder
            binding.tvStatCompleted.text = placeholder
            binding.tvStatRating.text = placeholder
            return
        }

        binding.tvBalanceAmount.text = SiBantuFormatters.formatRupiah(stats.releasedBalanceRupiah)
        binding.tvStatNewOrders.text = stats.newOrdersCount.toString()
        binding.tvStatInProgress.text = stats.inProgressCount.toString()
        binding.tvStatCompleted.text = stats.completedCount.toString()
        binding.tvStatRating.text = String.format(
            Locale.forLanguageTag("id-ID"),
            "%.1f",
            stats.averageRating,
        )
    }

    private fun renderOwnServicesSection(services: List<ProviderServiceDto>) {
        if (services.isEmpty()) {
            binding.layoutMyServicesSection.visibility = View.GONE
            binding.cardEmptyServicesCta.visibility = View.VISIBLE
            return
        }

        // Sesuai docs/desain/25_dashboard_ada_layanan.png: tampilkan "Layanan Saya (N)" + kartu layanan + "+ Tambah Jasa"
        binding.cardEmptyServicesCta.visibility = View.GONE
        binding.layoutMyServicesSection.visibility = View.VISIBLE
        binding.tvMyServicesTitle.text =
            getString(R.string.provider_dash_my_services_title, services.size)

        binding.containerDashboardServices.removeAllViews()
        val previewItems = services.take(MAX_DASHBOARD_PREVIEW_SERVICES)
        val context = requireContext()

        previewItems.forEach { item ->
            val card = ItemDashboardServicePreviewBinding.inflate(
                layoutInflater,
                binding.containerDashboardServices,
                false,
            )
            val iconStyle = ProviderCategoryIconMapper.styleFor(item.resolvedCategoryName)
            card.boxDashServiceIcon.setBackgroundResource(iconStyle.backgroundRes)
            card.ivDashServiceIcon.setImageResource(iconStyle.iconRes)
            card.tvDashServiceName.text = item.name

            val formattedPrice = SiBantuFormatters.formatRupiah(item.price.toLong())
            card.tvDashServicePrice.text = if (item.priceUnit.isNotBlank()) {
                "$formattedPrice / ${item.priceUnit}"
            } else {
                formattedPrice
            }

            if (item.isActive) {
                card.badgeDashServiceStatus.setBackgroundResource(R.drawable.bg_badge_ready)
                card.dotDashServiceStatus.setBackgroundResource(R.drawable.bg_dot_green)
                card.tvDashServiceStatus.text = getString(R.string.my_services_status_active)
                card.tvDashServiceStatus.setTextColor(
                    ContextCompat.getColor(context, R.color.sibantu_success),
                )
            } else {
                card.badgeDashServiceStatus.setBackgroundResource(R.drawable.bg_badge_not_ready)
                card.dotDashServiceStatus.setBackgroundResource(R.drawable.bg_dot_gray)
                card.tvDashServiceStatus.text = getString(R.string.my_services_status_inactive)
                card.tvDashServiceStatus.setTextColor(
                    ContextCompat.getColor(context, R.color.sibantu_text_secondary),
                )
            }

            card.root.setOnClickListener {
                if (!allowDebouncedClick()) return@setOnClickListener
                startActivity(ProviderServicesActivity.createIntent(context))
            }

            binding.containerDashboardServices.addView(card.root)
        }
    }

    private fun renderDashboard(serverProfile: ProviderOwnProfileDto?) {
        val context = requireContext()
        val currentUser = AuthRepositoryProvider.get(context).getCurrentUser()

        // Dashboard hanya boleh dirender jika sudah terverifikasi Disetujui oleh API
        if (currentUser == null || serverProfile == null || !serverProfile.isApproved) {
            return
        }

        // Nama dan foto diambil langsung dari akun aktif / API (GET /api/profile)
        bindUserIdentity(currentUser)

        val skillText = extractShortSkill(serverProfile.skills)
            ?: extractShortSkill(serverProfile.workExperience)
            ?: getString(R.string.provider_dash_default_skill)

        val rawDistrict = serverProfile.district?.trim()?.takeIf { it.isNotEmpty() }
        val rawCity = serverProfile.city?.trim()?.takeIf { it.isNotEmpty() }
        val locationText = when {
            rawDistrict != null -> if (rawDistrict.startsWith("Kec.", ignoreCase = true)) {
                rawDistrict
            } else {
                "Kec. $rawDistrict"
            }
            rawCity != null -> rawCity
            else -> null
        }
        binding.tvProviderMeta.text = if (locationText != null) {
            "$skillText · $locationText"
        } else {
            skillText
        }

        // Tampilkan area layanan asli dari server jika sudah terisi, atau "• Belum diatur"
        val areaFromServer = serverProfile.serviceArea?.trim()?.takeIf { it.isNotEmpty() }
        if (areaFromServer != null) {
            binding.tvAreaStatusPill.text = areaFromServer
            binding.tvAreaStatusPill.setBackgroundResource(R.drawable.bg_badge_ready)
            binding.tvAreaStatusPill.setTextColor(
                ContextCompat.getColor(context, R.color.sibantu_success),
            )
        } else {
            binding.tvAreaStatusPill.text = getString(R.string.provider_dash_area_unset)
            binding.tvAreaStatusPill.setBackgroundResource(R.drawable.bg_badge_not_ready)
            binding.tvAreaStatusPill.setTextColor(
                ContextCompat.getColor(context, R.color.sibantu_text_secondary),
            )
        }

        // Badge lonceng notifikasi live dari API
        renderBadgeCount(AppLiveSyncBus.unreadNotificationCount.value)

        // Status Ready penyedia selalu dibaca langsung dari API (provider_profiles.availability),
        // terpisah dari status Aktif/Nonaktif layanan (services.status).
        if (!isUpdatingAvailability) {
            val isReadyFromServer = serverProfile.isReady
            setSwitchCheckedSilently(isReadyFromServer)
            binding.switchReady.isEnabled = true
            binding.progressReadyToggle.visibility = View.GONE
            updateReadyToggleUi(isReadyFromServer)
        }

        // Saldo dan 4 statistik hanya menampilkan data nyata dari API
        renderStatsAndBalance(liveStats)

        renderOwnServicesSection(ownServices)
    }

    private fun setSwitchCheckedSilently(checked: Boolean) {
        binding.switchReady.setOnCheckedChangeListener(null)
        binding.switchReady.isChecked = checked
        binding.switchReady.setOnCheckedChangeListener(readySwitchListener)
    }

    private fun submitAvailabilityChange(targetReady: Boolean) {
        val context = context ?: return
        val host = activity as? ProviderMainActivity
        val currentProfile = host?.getVerifiedServerProfile()
        val previousReady = currentProfile?.isReady ?: !targetReady

        // Hanya penyedia berstatus Disetujui (terverifikasi API) yang boleh mengubah toggle Ready
        if (currentProfile == null || !currentProfile.isApproved) {
            setSwitchCheckedSilently(false)
            updateReadyToggleUi(false)
            host?.handleProviderAccessRevoked(getString(R.string.provider_dash_access_denied))
            return
        }

        if (isUpdatingAvailability) {
            setSwitchCheckedSilently(previousReady)
            return
        }

        isUpdatingAvailability = true
        binding.switchReady.isEnabled = false
        binding.progressReadyToggle.visibility = View.VISIBLE
        binding.tvReadyLabel.text = getString(R.string.provider_dash_ready_saving)
        binding.tvReadyLabel.setTextColor(
            ContextCompat.getColor(context, R.color.sibantu_text_secondary),
        )

        availabilityJob?.cancel()
        availabilityJob = viewLifecycleOwner.lifecycleScope.launch {
            val result = try {
                ServerProviderStatusRepositoryProvider.get(context)
                    .updateAvailability(ready = targetReady)
            } finally {
                isUpdatingAvailability = false
            }

            if (_binding == null) return@launch
            binding.progressReadyToggle.visibility = View.GONE
            binding.switchReady.isEnabled = true

            when (result) {
                is ServerProviderStatusResult.Approved -> {
                    host.updateVerifiedServerProfile(result.profile)
                    val confirmedReady = result.profile.isReady
                    setSwitchCheckedSilently(confirmedReady)
                    updateReadyToggleUi(confirmedReady)
                    Toast.makeText(
                        context,
                        getString(
                            if (confirmedReady) {
                                R.string.provider_dash_ready_saved_on
                            } else {
                                R.string.provider_dash_ready_saved_off
                            },
                        ),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
                is ServerProviderStatusResult.Pending -> {
                    setSwitchCheckedSilently(previousReady)
                    updateReadyToggleUi(previousReady)
                    host.handleProviderAccessRevoked(getString(R.string.provider_dash_revoked_pending))
                }
                is ServerProviderStatusResult.Rejected -> {
                    setSwitchCheckedSilently(previousReady)
                    updateReadyToggleUi(previousReady)
                    val reason = result.profile.rejectionReason?.trim().orEmpty()
                    val msg = if (reason.isNotEmpty()) {
                        "Akses Dashboard dicabut (Ditolak): $reason"
                    } else {
                        getString(R.string.provider_dash_revoked_rejected)
                    }
                    host.handleProviderAccessRevoked(msg)
                }
                ServerProviderStatusResult.NotRegistered -> {
                    setSwitchCheckedSilently(previousReady)
                    updateReadyToggleUi(previousReady)
                    host.handleProviderAccessRevoked(getString(R.string.provider_dash_access_denied))
                }
                is ServerProviderStatusResult.Unauthorized -> {
                    setSwitchCheckedSilently(previousReady)
                    updateReadyToggleUi(previousReady)
                    host.handleProviderAccessRevoked(result.message)
                }
                is ServerProviderStatusResult.Error -> {
                    // Gagal menyimpan ke server -> kembalikan posisi toggle ke nilai sebelumnya
                    val fallbackReady = host.getVerifiedServerProfile()?.isReady ?: previousReady
                    setSwitchCheckedSilently(fallbackReady)
                    updateReadyToggleUi(fallbackReady)
                    Toast.makeText(
                        context,
                        getString(R.string.provider_dash_ready_save_failed, result.message),
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

    private fun updateReadyToggleUi(isReady: Boolean) {
        val context = requireContext()
        if (isReady) {
            binding.tvReadyLabel.text = getString(R.string.home_badge_ready)
            binding.tvReadyLabel.setTextColor(ContextCompat.getColor(context, R.color.sibantu_success))
            binding.tvReadyHint.text = getString(R.string.provider_dash_ready_hint_on)
            binding.tvReadyHint.setTextColor(ContextCompat.getColor(context, R.color.sibantu_primary))
        } else {
            binding.tvReadyLabel.text = getString(R.string.provider_dash_not_ready)
            binding.tvReadyLabel.setTextColor(
                ContextCompat.getColor(context, R.color.sibantu_text_secondary),
            )
            binding.tvReadyHint.text = getString(
                if (ownServices.isEmpty()) {
                    R.string.provider_dash_ready_hint_off
                } else {
                    R.string.provider_dash_ready_hint_off_with_services
                },
            )
            binding.tvReadyHint.setTextColor(
                ContextCompat.getColor(context, R.color.sibantu_text_secondary),
            )
        }
    }

    private fun extractShortSkill(rawText: String?): String? {
        val cleaned = rawText?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val firstSegment = cleaned
            .lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.split(',', '.', ';', '-')
            ?.firstOrNull { it.isNotBlank() }
            ?.trim()
            ?: cleaned
        return if (firstSegment.length > 26) {
            firstSegment.take(26).trimEnd()
        } else {
            firstSegment
        }
    }

    private fun allowDebouncedClick(): Boolean {
        val now = SystemClock.elapsedRealtime()
        if (now - lastClickElapsedMs < CLICK_DEBOUNCE_MS) return false
        lastClickElapsedMs = now
        return true
    }

    override fun onDestroyView() {
        servicesFetchJob?.cancel()
        statsFetchJob?.cancel()
        availabilityJob?.cancel()
        isUpdatingAvailability = false
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val MAX_DASHBOARD_PREVIEW_SERVICES = 2
        private const val CLICK_DEBOUNCE_MS = 500L
    }
}
