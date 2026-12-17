package com.example.aplikasi_sibantu.ui.profile

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.example.aplikasi_sibantu.data.auth.AuthRepository
import com.example.aplikasi_sibantu.data.auth.AuthRepositoryProvider
import com.example.aplikasi_sibantu.data.auth.UserAccount
import com.example.aplikasi_sibantu.data.notification.NotificationRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepository
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusResult
import com.example.aplikasi_sibantu.data.remote.ApiClient
import com.example.aplikasi_sibantu.data.sync.AppLiveSyncBus
import com.example.aplikasi_sibantu.databinding.FragmentProfileBinding
import com.example.aplikasi_sibantu.ui.about.AboutActivity
import com.example.aplikasi_sibantu.ui.auth.LoginActivity
import com.example.aplikasi_sibantu.ui.auth.RegisterActivity
import com.example.aplikasi_sibantu.ui.common.SwitchAccountBottomSheet
import com.example.aplikasi_sibantu.ui.provider.ProviderFormActivity
import com.example.aplikasi_sibantu.ui.provider.ProviderMainActivity
import com.example.aplikasi_sibantu.ui.provider.ProviderPlaceholderActivity
import com.example.aplikasi_sibantu.ui.provider.ProviderRejectionActivity
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

/**
 * Tab Profil mode Pencari (tamu dan sudah login).
 * Tampilan awal setelah login sebagai Pencari Jasa mengikuti desain 12_profil_login.png,
 * sementara status penyedia tetap dibaca langsung dari API (GET /api/provider/profile).
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var authRepository: AuthRepository
    private lateinit var serverProviderStatusRepository: ServerProviderStatusRepository

    private var isLoggingOut = false
    private var isCheckingStatus = false
    private var statusFetchJob: Job? = null
    private var lastClickElapsedMs = 0L

    // Hasil live terakhir dari API (hanya di memori; tidak pernah memakai SharedPreferences untuk akses)
    private var lastLiveStatus: ServerProviderStatusResult? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authRepository = AuthRepositoryProvider.get(requireContext())
        serverProviderStatusRepository = ServerProviderStatusRepositoryProvider.get(requireContext())

        applySystemBarInsets()
        setupSwitchSheetListener()
        setupGuestActions()
        setupLoggedInActions()
        observeLiveStatusFromSync()
        refreshProfileState()
    }

    private fun setupSwitchSheetListener() {
        childFragmentManager.setFragmentResultListener(
            SwitchAccountBottomSheet.REQUEST_KEY_SWITCH,
            viewLifecycleOwner,
        ) { _, bundle ->
            val direction = bundle.getString(SwitchAccountBottomSheet.RESULT_DIRECTION)
            val confirmed = bundle.getBoolean(SwitchAccountBottomSheet.RESULT_CONFIRMED, false)
            if (direction != SwitchAccountBottomSheet.Direction.TO_PROVIDER.name) return@setFragmentResultListener

            if (confirmed) {
                startActivity(Intent(requireContext(), ProviderMainActivity::class.java))
            } else {
                // Status berubah di server saat sheet dikonfirmasi -> perbarui tampilan baris Profil
                refreshProfileState(showFeedbackToast = false, isPullRefresh = false)
            }
        }
    }

    private fun observeLiveStatusFromSync() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                AppLiveSyncBus.providerStatus.collect { status ->
                    if (_binding == null || status == null) return@collect
                    if (!authRepository.isLoggedIn()) return@collect
                    val previousStatus = lastLiveStatus
                    lastLiveStatus = status
                    applyServerProviderStatus(status, previousStatus)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshProfileState()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && _binding != null) {
            refreshProfileState()
        }
    }

    private fun applySystemBarInsets() {
        val baseGuestTop = binding.headerContentGuest.paddingTop
        val baseLoggedInTop = binding.headerContentLoggedIn.paddingTop

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootProfile) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top

            binding.headerContentGuest.setPadding(
                binding.headerContentGuest.paddingLeft,
                baseGuestTop + statusBarTop,
                binding.headerContentGuest.paddingRight,
                binding.headerContentGuest.paddingBottom,
            )
            binding.headerContentLoggedIn.setPadding(
                binding.headerContentLoggedIn.paddingLeft,
                baseLoggedInTop + statusBarTop,
                binding.headerContentLoggedIn.paddingRight,
                binding.headerContentLoggedIn.paddingBottom,
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.rootProfile)
    }

    private fun setupGuestActions() {
        binding.btnLoginNow.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            startActivity(Intent(requireContext(), LoginActivity::class.java))
        }

        binding.btnRegisterNow.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            startActivity(Intent(requireContext(), RegisterActivity::class.java))
        }
    }

    private fun setupLoggedInActions() {
        binding.swipeRefreshProfile.setColorSchemeColors(
            ContextCompat.getColor(requireContext(), R.color.sibantu_primary),
        )
        binding.swipeRefreshProfile.setOnRefreshListener {
            refreshProfileState(showFeedbackToast = false, isPullRefresh = true)
        }

        binding.btnRegisterProviderCta.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            openProviderRegistrationFlow()
        }

        binding.btnRetryProviderStatus.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            refreshProfileState(showFeedbackToast = false, isPullRefresh = false)
        }

        binding.menuProviderSwitch.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            handleProviderSwitchRowClick()
        }

        binding.menuEditProfile.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            showToast(getString(R.string.profile_menu_edit_placeholder))
        }

        binding.menuHelpCenter.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            showToast(getString(R.string.profile_menu_help_placeholder))
        }

        binding.menuTerms.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            startActivity(
                ProviderPlaceholderActivity.createIntent(
                    requireContext(),
                    ProviderPlaceholderActivity.MODE_TERMS,
                ),
            )
        }

        binding.menuAbout.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            startActivity(AboutActivity.createIntent(requireContext()))
        }

        binding.btnLogout.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            performLogout()
        }
    }

    private fun openProviderRegistrationFlow() {
        when (val status = lastLiveStatus) {
            is ServerProviderStatusResult.Pending -> {
                showToast(getString(R.string.seeker_switch_pending_toast))
            }
            is ServerProviderStatusResult.Approved -> {
                showSwitchToProviderBottomSheet()
            }
            is ServerProviderStatusResult.Rejected -> {
                val reason = status.profile.rejectionReason?.trim()
                startActivity(ProviderRejectionActivity.createIntent(requireContext(), reason))
            }
            else -> {
                val intent = Intent(requireContext(), ProviderFormActivity::class.java).apply {
                    putExtra(ProviderFormActivity.EXTRA_ALLOW_RESUBMIT, false)
                }
                startActivity(intent)
            }
        }
    }

    private fun handleProviderSwitchRowClick() {
        if (isCheckingStatus) return

        when (val status = lastLiveStatus) {
            is ServerProviderStatusResult.Approved -> {
                showSwitchToProviderBottomSheet()
            }
            is ServerProviderStatusResult.Pending -> {
                // Baris nonaktif: klik hanya menampilkan pesan status
                showToast(getString(R.string.seeker_switch_pending_toast))
            }
            is ServerProviderStatusResult.Rejected -> {
                val reason = status.profile.rejectionReason?.trim()
                startActivity(ProviderRejectionActivity.createIntent(requireContext(), reason))
            }
            ServerProviderStatusResult.NotRegistered -> {
                val intent = Intent(requireContext(), ProviderFormActivity::class.java).apply {
                    putExtra(ProviderFormActivity.EXTRA_ALLOW_RESUBMIT, false)
                }
                startActivity(intent)
            }
            is ServerProviderStatusResult.Error, null -> {
                refreshProfileState(showFeedbackToast = false, isPullRefresh = false)
            }
            is ServerProviderStatusResult.Unauthorized -> {
                showToast(status.message)
                showGuestUi()
            }
        }
    }

    private fun showSwitchToProviderBottomSheet() {
        if (childFragmentManager.findFragmentByTag(SwitchAccountBottomSheet.TAG) != null) {
            return
        }
        SwitchAccountBottomSheet
            .newInstance(SwitchAccountBottomSheet.Direction.TO_PROVIDER)
            .show(childFragmentManager, SwitchAccountBottomSheet.TAG)
    }

    private fun performLogout() {
        if (isLoggingOut) return
        isLoggingOut = true
        statusFetchJob?.cancel()
        binding.btnLogout.isEnabled = false
        binding.btnLogout.alpha = 0.6f

        viewLifecycleOwner.lifecycleScope.launch {
            val result = authRepository.logout()
            AppLiveSyncBus.clearOnLogout()
            isLoggingOut = false
            lastLiveStatus = null
            if (_binding == null) return@launch

            binding.btnLogout.isEnabled = true
            binding.btnLogout.alpha = 1f

            if (result.isSuccess) {
                showToast(getString(R.string.profile_logout_success))
            } else {
                val errorDetail = result.exceptionOrNull()?.message ?: "Gagal menghubungi server"
                Toast.makeText(
                    requireContext(),
                    getString(R.string.profile_logout_local_cleared, errorDetail),
                    Toast.LENGTH_LONG,
                ).show()
            }

            refreshProfileState()
        }
    }

    private fun refreshProfileState(
        showFeedbackToast: Boolean = false,
        isPullRefresh: Boolean = false,
    ) {
        val currentUser = authRepository.getCurrentUser()
        if (currentUser == null) {
            statusFetchJob?.cancel()
            lastLiveStatus = null
            binding.swipeRefreshProfile.isRefreshing = false
            showGuestUi()
            return
        }

        binding.layoutGuestProfile.visibility = View.GONE
        binding.layoutLoggedInProfile.visibility = View.VISIBLE
        bindUserHeader(currentUser)

        // Tampilan awal Pencari Jasa langsung menampilkan kartu ajakan penyedia sesuai 12_profil_login.png
        if (hasRegisteredProviderCard(lastLiveStatus)) {
            binding.cardProviderCta.visibility = View.GONE
            binding.cardProviderSwitch.visibility = View.VISIBLE
        } else {
            binding.cardProviderCta.visibility = View.VISIBLE
            binding.cardProviderSwitch.visibility = View.GONE
        }

        // Ambil profil terbaru, status penyedia, dan notifikasi langsung dari API
        fetchProfileAndProviderStatusFromServer(showFeedbackToast, isPullRefresh)
    }

    private fun bindUserHeader(user: UserAccount) {
        binding.tvProfileName.text = user.fullName
        binding.tvProfileEmail.text = user.email
        RemoteImageLoader.load(
            scope = viewLifecycleOwner.lifecycleScope,
            imageView = binding.ivProfileAvatar,
            rawUrl = user.photoUrl,
            fallbackRes = R.drawable.ic_avatar_default,
        )
    }

    private fun showGuestUi() {
        binding.layoutLoggedInProfile.visibility = View.GONE
        binding.layoutGuestProfile.visibility = View.VISIBLE
    }

    private fun hasRegisteredProviderCard(status: ServerProviderStatusResult?): Boolean {
        return status is ServerProviderStatusResult.Approved ||
            status is ServerProviderStatusResult.Pending ||
            status is ServerProviderStatusResult.Rejected
    }

    private fun fetchProfileAndProviderStatusFromServer(
        showFeedbackToast: Boolean,
        isPullRefresh: Boolean,
    ) {
        statusFetchJob?.cancel()
        isCheckingStatus = true
        val previousStatus = lastLiveStatus
        if (!isPullRefresh && hasRegisteredProviderCard(previousStatus)) {
            showProviderCheckingState()
        }

        val appContext = requireContext().applicationContext
        statusFetchJob = viewLifecycleOwner.lifecycleScope.launch {
            val profileJob = async {
                runCatching { ApiClient.getApiService(appContext).getProfile() }.getOrNull()
            }
            val statusJob = async { serverProviderStatusRepository.fetchLiveStatus() }
            val unreadJob = async { NotificationRepositoryProvider.get(appContext).getUnreadCount() }

            val profileResponse = profileJob.await()
            val result = statusJob.await()
            unreadJob.await()
            isCheckingStatus = false
            if (_binding == null) return@launch

            binding.swipeRefreshProfile.isRefreshing = false

            val freshUser = profileResponse
                ?.takeIf { it.isSuccessful }
                ?.body()
                ?.takeIf { it.status }
                ?.data
                ?.toUserAccount()
            if (freshUser != null && authRepository.isLoggedIn()) {
                ApiClient.getTokenManager(appContext).updateCachedUser(freshUser)
                bindUserHeader(freshUser)
            }

            lastLiveStatus = result
            applyServerProviderStatus(result, previousStatus)

            if (showFeedbackToast) {
                val info = when (result) {
                    is ServerProviderStatusResult.Approved ->
                        getString(R.string.profile_status_toast_approved)
                    is ServerProviderStatusResult.Pending ->
                        getString(R.string.profile_status_toast_pending)
                    is ServerProviderStatusResult.Rejected ->
                        getString(R.string.profile_status_toast_rejected)
                    ServerProviderStatusResult.NotRegistered ->
                        getString(R.string.profile_status_toast_unregistered)
                    is ServerProviderStatusResult.Unauthorized -> result.message
                    is ServerProviderStatusResult.Error -> result.message
                }
                showToast(info)
            }
        }
    }

    private fun showProviderCheckingState() {
        binding.cardProviderCta.visibility = View.GONE
        binding.cardProviderSwitch.visibility = View.VISIBLE
        binding.menuProviderSwitch.alpha = 1f
        binding.boxProviderSwitchIcon.setBackgroundResource(R.drawable.bg_circle_mint_outlined)
        binding.ivProviderSwitchIcon.setImageResource(R.drawable.ic_switch_account)
        binding.ivProviderSwitchIcon.imageTintList = null
        binding.tvProviderSwitchTitle.text = getString(R.string.seeker_switch_menu_checking_title)
        binding.tvProviderSwitchSubtitle.text = getString(R.string.seeker_switch_menu_checking_sub)
        binding.tvProviderSwitchSubtitle.setTextColor(
            ContextCompat.getColor(requireContext(), R.color.sibantu_text_secondary),
        )
        binding.menuProviderSwitch.contentDescription =
            getString(R.string.seeker_switch_cd_checking)
        binding.progressProviderSwitch.visibility = View.VISIBLE
        binding.btnRetryProviderStatus.visibility = View.GONE
        binding.ivProviderSwitchChevron.visibility = View.GONE
    }

    private fun applyServerProviderStatus(
        result: ServerProviderStatusResult,
        previousStatus: ServerProviderStatusResult? = null,
    ) {
        val context = requireContext()
        binding.progressProviderSwitch.visibility = View.GONE
        binding.btnRetryProviderStatus.visibility = View.GONE

        when (result) {
            is ServerProviderStatusResult.Approved -> {
                binding.cardProviderCta.visibility = View.GONE
                binding.cardProviderSwitch.visibility = View.VISIBLE
                binding.menuProviderSwitch.alpha = 1f
                binding.boxProviderSwitchIcon.setBackgroundResource(R.drawable.bg_circle_mint_outlined)
                binding.ivProviderSwitchIcon.setImageResource(R.drawable.ic_switch_account)
                binding.ivProviderSwitchIcon.imageTintList = null
                binding.tvProviderSwitchTitle.text = getString(R.string.seeker_switch_menu_title)
                binding.tvProviderSwitchSubtitle.text =
                    getString(R.string.seeker_switch_menu_sub_approved)
                binding.tvProviderSwitchSubtitle.setTextColor(
                    ContextCompat.getColor(context, R.color.sibantu_text_secondary),
                )
                binding.menuProviderSwitch.contentDescription =
                    getString(R.string.seeker_switch_cd_approved)
                binding.ivProviderSwitchChevron.visibility = View.VISIBLE
            }
            is ServerProviderStatusResult.Pending -> {
                // Tampil nonaktif (visual redup), tetapi tetap menerima klik untuk menampilkan pesan status
                binding.cardProviderCta.visibility = View.GONE
                binding.cardProviderSwitch.visibility = View.VISIBLE
                binding.menuProviderSwitch.alpha = 0.56f
                binding.boxProviderSwitchIcon.setBackgroundResource(R.drawable.bg_circle_mint_outlined)
                binding.ivProviderSwitchIcon.setImageResource(R.drawable.ic_switch_account)
                binding.ivProviderSwitchIcon.imageTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.sibantu_text_secondary),
                )
                binding.tvProviderSwitchTitle.text = getString(R.string.seeker_switch_menu_title)
                binding.tvProviderSwitchSubtitle.text =
                    getString(R.string.seeker_switch_menu_sub_pending)
                binding.tvProviderSwitchSubtitle.setTextColor(
                    ContextCompat.getColor(context, R.color.sibantu_text_secondary),
                )
                binding.menuProviderSwitch.contentDescription =
                    getString(R.string.seeker_switch_cd_pending)
                binding.ivProviderSwitchChevron.visibility = View.GONE
            }
            is ServerProviderStatusResult.Rejected -> {
                binding.cardProviderCta.visibility = View.GONE
                binding.cardProviderSwitch.visibility = View.VISIBLE
                binding.menuProviderSwitch.alpha = 1f
                binding.boxProviderSwitchIcon.setBackgroundResource(R.drawable.bg_circle_error_soft)
                binding.ivProviderSwitchIcon.setImageResource(R.drawable.ic_switch_account)
                binding.ivProviderSwitchIcon.imageTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.sibantu_error),
                )
                binding.tvProviderSwitchTitle.text = getString(R.string.seeker_switch_menu_title)
                binding.tvProviderSwitchSubtitle.text =
                    getString(R.string.seeker_switch_menu_sub_rejected)
                binding.tvProviderSwitchSubtitle.setTextColor(
                    ContextCompat.getColor(context, R.color.sibantu_error),
                )
                binding.menuProviderSwitch.contentDescription =
                    getString(R.string.seeker_switch_cd_rejected)
                binding.ivProviderSwitchChevron.visibility = View.VISIBLE
            }
            ServerProviderStatusResult.NotRegistered -> {
                // Pencari Jasa murni: tampilkan kartu "Punya keahlian atau usaha?" sesuai 12_profil_login.png
                binding.cardProviderCta.visibility = View.VISIBLE
                binding.cardProviderSwitch.visibility = View.GONE
            }
            is ServerProviderStatusResult.Unauthorized -> {
                showToast(result.message)
                showGuestUi()
            }
            is ServerProviderStatusResult.Error -> {
                if (hasRegisteredProviderCard(previousStatus)) {
                    binding.cardProviderCta.visibility = View.GONE
                    binding.cardProviderSwitch.visibility = View.VISIBLE
                    binding.menuProviderSwitch.alpha = 1f
                    binding.boxProviderSwitchIcon.setBackgroundResource(R.drawable.bg_circle_error_soft)
                    binding.ivProviderSwitchIcon.setImageResource(R.drawable.ic_switch_account)
                    binding.ivProviderSwitchIcon.imageTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.sibantu_error),
                    )
                    binding.tvProviderSwitchTitle.text =
                        getString(R.string.seeker_switch_menu_error_title)
                    binding.tvProviderSwitchSubtitle.text =
                        getString(R.string.seeker_switch_menu_error_sub)
                    binding.tvProviderSwitchSubtitle.setTextColor(
                        ContextCompat.getColor(context, R.color.sibantu_error),
                    )
                    binding.menuProviderSwitch.contentDescription =
                        getString(R.string.seeker_switch_cd_error)
                    binding.btnRetryProviderStatus.visibility = View.VISIBLE
                    binding.ivProviderSwitchChevron.visibility = View.GONE
                } else {
                    binding.cardProviderCta.visibility = View.VISIBLE
                    binding.cardProviderSwitch.visibility = View.GONE
                }
            }
        }
    }

    private fun allowDebouncedClick(): Boolean {
        val now = SystemClock.elapsedRealtime()
        if (now - lastClickElapsedMs < CLICK_DEBOUNCE_MS) return false
        lastClickElapsedMs = now
        return true
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        statusFetchJob?.cancel()
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val CLICK_DEBOUNCE_MS = 600L
    }
}
