package com.example.aplikasi_sibantu.ui.provider

import android.content.Intent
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
import androidx.lifecycle.lifecycleScope
import com.example.aplikasi_sibantu.BuildConfig
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.core.util.RemoteImageLoader
import com.example.aplikasi_sibantu.data.auth.AuthRepository
import com.example.aplikasi_sibantu.data.auth.AuthRepositoryProvider
import com.example.aplikasi_sibantu.data.remote.model.ProviderOwnProfileDto
import com.example.aplikasi_sibantu.data.sync.AppLiveSyncBus
import com.example.aplikasi_sibantu.databinding.FragmentProviderProfileBinding
import com.example.aplikasi_sibantu.ui.about.AboutActivity
import com.example.aplikasi_sibantu.ui.common.SwitchAccountBottomSheet
import com.example.aplikasi_sibantu.ui.main.MainActivity
import kotlinx.coroutines.launch

/**
 * Tab Profil khusus Mode Penyedia sesuai docs/desain/19_profil_penyedia.png
 * dan konfirmasi beralih akun memakai ulang SwitchAccountBottomSheet (20_konfirmasi_beralih.png).
 */
class ProviderProfileFragment : Fragment() {

    private var _binding: FragmentProviderProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var authRepository: AuthRepository
    private var isLoggingOut = false
    private var lastSwitchClickMs = 0L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentProviderProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authRepository = AuthRepositoryProvider.get(requireContext())

        applyStatusBarInset()
        setupSwitchResultListener()
        setupActions()
        binding.tvAppVersion.text =
            getString(R.string.provider_profile_version_format, BuildConfig.VERSION_NAME)
        renderProfile((activity as? ProviderMainActivity)?.getVerifiedServerProfile())
    }

    override fun onResume() {
        super.onResume()
        renderProfile((activity as? ProviderMainActivity)?.getVerifiedServerProfile())
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && _binding != null) {
            renderProfile((activity as? ProviderMainActivity)?.getVerifiedServerProfile())
        }
    }

    fun onServerProfileUpdated(profile: ProviderOwnProfileDto) {
        if (_binding != null) {
            renderProfile(profile)
        }
    }

    private fun setupSwitchResultListener() {
        childFragmentManager.setFragmentResultListener(
            SwitchAccountBottomSheet.REQUEST_KEY_SWITCH,
            viewLifecycleOwner,
        ) { _, bundle ->
            val dirName = bundle.getString(SwitchAccountBottomSheet.RESULT_DIRECTION)
            val confirmed = bundle.getBoolean(SwitchAccountBottomSheet.RESULT_CONFIRMED, false)
            if (confirmed && dirName == SwitchAccountBottomSheet.Direction.TO_USER.name) {
                switchToSeekerHome()
            }
        }
    }

    private fun applyStatusBarInset() {
        val baseTopPadding = binding.headerContent.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.swipeRefreshProviderProfile) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseTopPadding + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.swipeRefreshProviderProfile)
    }

    private fun setupActions() {
        binding.swipeRefreshProviderProfile.setColorSchemeColors(
            ContextCompat.getColor(requireContext(), R.color.sibantu_primary),
        )
        binding.swipeRefreshProviderProfile.setOnRefreshListener {
            val host = activity as? ProviderMainActivity
            if (host != null) {
                host.requestManualRefresh {
                    if (_binding != null) {
                        binding.swipeRefreshProviderProfile.isRefreshing = false
                    }
                }
            } else {
                binding.swipeRefreshProviderProfile.isRefreshing = false
            }
        }

        binding.menuBusinessInfo.setOnClickListener {
            openPlaceholder(ProviderPlaceholderActivity.MODE_BUSINESS_INFO)
        }

        binding.menuServiceArea.setOnClickListener {
            openPlaceholder(ProviderPlaceholderActivity.MODE_MANAGE_AREA)
        }

        binding.menuSwitchToUser.setOnClickListener {
            val now = SystemClock.elapsedRealtime()
            if (now - lastSwitchClickMs < CLICK_DEBOUNCE_MS) return@setOnClickListener
            lastSwitchClickMs = now
            showSwitchToUserBottomSheet()
        }

        binding.menuComplaints.setOnClickListener {
            openPlaceholder(ProviderPlaceholderActivity.MODE_COMPLAINTS)
        }

        binding.menuTerms.setOnClickListener {
            openPlaceholder(ProviderPlaceholderActivity.MODE_TERMS)
        }

        binding.menuPrivacy.setOnClickListener {
            openPlaceholder(ProviderPlaceholderActivity.MODE_PRIVACY)
        }

        binding.menuAbout.setOnClickListener {
            val now = SystemClock.elapsedRealtime()
            if (now - lastSwitchClickMs < CLICK_DEBOUNCE_MS) return@setOnClickListener
            lastSwitchClickMs = now
            startActivity(AboutActivity.createIntent(requireContext()))
        }

        binding.btnLogout.setOnClickListener {
            performLogout()
        }
    }

    private fun renderProfile(serverProfile: ProviderOwnProfileDto?) {
        val currentUser = authRepository.getCurrentUser()

        // Halaman Profil Penyedia hanya boleh dirender untuk akun terverifikasi Disetujui dari API
        if (currentUser == null || serverProfile == null ||
            !serverProfile.verified.equals("approved", ignoreCase = true)
        ) {
            return
        }

        // Nama, foto, keahlian, nomor telepon, & kecamatan diambil dinamis dari akun dan data pendaftaran API
        binding.tvProviderName.text = currentUser.fullName

        RemoteImageLoader.load(
            scope = viewLifecycleOwner.lifecycleScope,
            imageView = binding.ivProviderAvatar,
            rawUrl = currentUser.photoUrl,
            fallbackRes = R.drawable.ic_avatar_default,
        )

        val skillText = extractShortSkill(serverProfile.skills)
            ?: extractShortSkill(serverProfile.workExperience)
            ?: getString(R.string.provider_dash_default_skill)

        val phoneText = formatPhoneForDisplay(currentUser.phone)
        binding.tvProviderSkillPhone.text = if (phoneText.isNotEmpty()) {
            "$skillText · $phoneText"
        } else {
            skillText
        }

        val districtLabel = formatDistrictLabel(serverProfile.district)
        binding.tvProviderDistrict.text = districtLabel

        // Ringkasan Area Layanan dari data server (serviceArea / district + village)
        val areaFromServer = serverProfile.serviceArea?.trim()?.takeIf { it.isNotEmpty() }
        val village = serverProfile.village?.trim()?.takeIf { it.isNotEmpty() }
        binding.tvServiceAreaSubtitle.text = when {
            areaFromServer != null -> "$districtLabel · $areaFromServer"
            village != null -> "$districtLabel · $village"
            else -> districtLabel
        }
    }

    private fun showSwitchToUserBottomSheet() {
        if (childFragmentManager.findFragmentByTag(SwitchAccountBottomSheet.TAG) != null) {
            return
        }
        SwitchAccountBottomSheet
            .newInstance(SwitchAccountBottomSheet.Direction.TO_USER)
            .show(childFragmentManager, SwitchAccountBottomSheet.TAG)
    }

    private fun switchToSeekerHome() {
        val intent = Intent(requireContext(), MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_INITIAL_TAB, MainActivity.TAB_HOME)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        activity?.finish()
    }

    private fun performLogout() {
        if (isLoggingOut) return
        isLoggingOut = true
        binding.btnLogout.isEnabled = false
        binding.btnLogout.alpha = 0.6f

        viewLifecycleOwner.lifecycleScope.launch {
            val result = authRepository.logout()
            AppLiveSyncBus.clearOnLogout()
            isLoggingOut = false
            if (_binding == null) return@launch

            binding.btnLogout.isEnabled = true
            binding.btnLogout.alpha = 1f

            if (result.isSuccess) {
                Toast.makeText(
                    requireContext(),
                    "Berhasil keluar. Kembali ke mode tamu.",
                    Toast.LENGTH_SHORT,
                ).show()
            } else {
                val errorDetail = result.exceptionOrNull()?.message ?: "Gagal menghubungi server"
                Toast.makeText(
                    requireContext(),
                    "Sesi lokal dihapus. Info server: $errorDetail",
                    Toast.LENGTH_LONG,
                ).show()
            }

            // Kembali ke mode tamu pada MainActivity (tab Profil)
            val intent = Intent(requireContext(), MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_INITIAL_TAB, MainActivity.TAB_PROFILE)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            activity?.finish()
        }
    }

    private fun openPlaceholder(mode: String) {
        startActivity(ProviderPlaceholderActivity.createIntent(requireContext(), mode))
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

    private fun formatDistrictLabel(rawDistrict: String?): String {
        val cleaned = rawDistrict?.trim()?.takeIf { it.isNotEmpty() }
            ?: return getString(R.string.provider_district_bengkalis)
        return if (cleaned.startsWith("Kec.", ignoreCase = true)) cleaned else "Kec. $cleaned"
    }

    private fun formatPhoneForDisplay(rawPhone: String): String {
        val clean = rawPhone.trim()
        if (clean.isEmpty()) return ""
        val digitsOnly = clean.filter { it.isDigit() }
        if (clean == digitsOnly && digitsOnly.length in 10..13 && digitsOnly.startsWith("0")) {
            return "${digitsOnly.substring(0, 4)}-${digitsOnly.substring(4, 8)}-${digitsOnly.substring(8)}"
        }
        return clean
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val CLICK_DEBOUNCE_MS = 600L
    }
}
