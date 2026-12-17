package com.example.aplikasi_sibantu.ui.provider

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.data.auth.AuthRepositoryProvider
import com.example.aplikasi_sibantu.data.notification.NotificationRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepository
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusResult
import com.example.aplikasi_sibantu.data.remote.model.ProviderOwnProfileDto
import com.example.aplikasi_sibantu.databinding.ActivityProviderMainBinding
import com.example.aplikasi_sibantu.ui.chat.ChatFragment
import com.example.aplikasi_sibantu.ui.main.MainActivity
import com.example.aplikasi_sibantu.ui.orders.OrdersFragment
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Shell utama Mode Penyedia Jasa dengan bottom navigation menempel di bawah:
 * Beranda (Dashboard Penyedia), Chat, Pesanan, dan Profil.
 *
 * ATURAN WAJIB:
 * - Tidak pernah memberi akses dari SharedPreferences atau cache lokal.
 * - Selalu memverifikasi status langsung dari API (GET /api/provider/profile) saat dibuka,
 *   saat kembali aktif, saat disegarkan, dan secara berkala selama aktif.
 * - Jika admin mencabut/mengubah status dari Disetujui, pengguna langsung dikeluarkan ke Profil.
 */
class ProviderMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProviderMainBinding
    private lateinit var serverProviderStatusRepository: ServerProviderStatusRepository

    private var selectedTab = TAB_HOME
    private var isTabsInitialized = false
    private var isKickedOut = false
    private var verifyJob: Job? = null

    // Data profil penyedia terbaru yang telah terverifikasi langsung oleh API pada sesi ini
    private var verifiedServerProfile: ProviderOwnProfileDto? = null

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
            kickOutToProfile(getString(R.string.provider_dash_access_denied))
            return
        }

        serverProviderStatusRepository = ServerProviderStatusRepositoryProvider.get(this)

        binding = ActivityProviderMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        selectedTab = savedInstanceState?.getInt(KEY_SELECTED_TAB) ?: TAB_HOME

        applyBottomNavInsets()
        setupBottomNavigation()
        setupBackPress()

        // Tahan tampilan dashboard sampai API mengonfirmasi status Disetujui
        binding.layoutVerifyingOverlay.visibility = View.VISIBLE
        verifyProviderAccessFromServer(isInitial = true, showRefreshToast = false)
        startForegroundStatusWatcher()
    }

    override fun onResume() {
        super.onResume()
        if (!isKickedOut && isTabsInitialized) {
            verifyProviderAccessFromServer(isInitial = false, showRefreshToast = false)
        }
    }

    fun getVerifiedServerProfile(): ProviderOwnProfileDto? = verifiedServerProfile

    fun updateVerifiedServerProfile(profile: ProviderOwnProfileDto) {
        if (!profile.isApproved) {
            kickOutToProfile(getString(R.string.provider_dash_access_denied))
            return
        }
        verifiedServerProfile = profile
    }

    fun handleProviderAccessRevoked(reasonMessage: String) {
        kickOutToProfile(reasonMessage)
    }

    fun requestManualRefresh(onFinished: (() -> Unit)? = null) {
        verifyProviderAccessFromServer(
            isInitial = false,
            showRefreshToast = onFinished == null,
            onFinished = onFinished,
        )
    }

    private fun startForegroundStatusWatcher() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    delay(STATUS_POLL_INTERVAL_MS)
                    if (!isKickedOut && isTabsInitialized) {
                        verifyProviderAccessFromServer(isInitial = false, showRefreshToast = false)
                    }
                }
            }
        }
    }

    private fun verifyProviderAccessFromServer(
        isInitial: Boolean,
        showRefreshToast: Boolean,
        onFinished: (() -> Unit)? = null,
    ) {
        if (isKickedOut) {
            onFinished?.invoke()
            return
        }
        verifyJob?.cancel()
        verifyJob = lifecycleScope.launch {
            val statusJob = async { serverProviderStatusRepository.fetchLiveStatus() }
            val unreadJob = async { NotificationRepositoryProvider.get(this@ProviderMainActivity).getUnreadCount() }

            val result = statusJob.await()
            unreadJob.await()
            onFinished?.invoke()
            if (isKickedOut || isFinishing || isDestroyed) return@launch

            when (result) {
                is ServerProviderStatusResult.Approved -> {
                    verifiedServerProfile = result.profile
                    binding.layoutVerifyingOverlay.visibility = View.GONE

                    if (!isTabsInitialized) {
                        isTabsInitialized = true
                        selectTab(selectedTab)
                    } else {
                        val dash = supportFragmentManager.findFragmentByTag(tagForTab(TAB_HOME))
                            as? ProviderDashboardFragment
                        dash?.onServerProfileUpdated(result.profile)

                        val profileTab = supportFragmentManager.findFragmentByTag(tagForTab(TAB_PROFILE))
                            as? ProviderProfileFragment
                        profileTab?.onServerProfileUpdated(result.profile)
                    }

                    if (showRefreshToast) {
                        Toast.makeText(
                            this@ProviderMainActivity,
                            getString(R.string.provider_dash_status_verified_ok),
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
                is ServerProviderStatusResult.Pending -> {
                    kickOutToProfile(getString(R.string.provider_dash_revoked_pending))
                }
                is ServerProviderStatusResult.Rejected -> {
                    val reason = result.profile.rejectionReason?.trim().orEmpty()
                    val msg = if (reason.isNotEmpty()) {
                        "Akses Dashboard dicabut (Ditolak): $reason"
                    } else {
                        getString(R.string.provider_dash_revoked_rejected)
                    }
                    kickOutToProfile(msg)
                }
                ServerProviderStatusResult.NotRegistered -> {
                    kickOutToProfile(getString(R.string.provider_dash_access_denied))
                }
                is ServerProviderStatusResult.Unauthorized -> {
                    kickOutToProfile(result.message)
                }
                is ServerProviderStatusResult.Error -> {
                    if (isInitial || verifiedServerProfile == null) {
                        // Gagal verifikasi awal -> fail-closed, jangan buka dashboard
                        kickOutToProfile(
                            "Tidak dapat memverifikasi status penyedia ke server: ${result.message}",
                        )
                    } else if (showRefreshToast) {
                        Toast.makeText(
                            this@ProviderMainActivity,
                            result.message,
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                }
            }
        }
    }

    private fun kickOutToProfile(reasonMessage: String) {
        if (isKickedOut) return
        isKickedOut = true
        verifiedServerProfile = null
        verifyJob?.cancel()

        Toast.makeText(this, reasonMessage, Toast.LENGTH_LONG).show()
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_INITIAL_TAB, MainActivity.TAB_PROFILE)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }

    private fun applyBottomNavInsets() {
        val baseBottomPadding = binding.layoutBottomNav.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootProviderMain) { _, insets ->
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            binding.layoutBottomNav.setPadding(
                binding.layoutBottomNav.paddingLeft,
                binding.layoutBottomNav.paddingTop,
                binding.layoutBottomNav.paddingRight,
                baseBottomPadding + navBarBottom,
            )
            insets
        }
    }

    private fun setupBottomNavigation() {
        binding.navHome.setOnClickListener {
            if (isTabsInitialized) selectTab(TAB_HOME)
        }
        binding.navChat.setOnClickListener {
            if (isTabsInitialized) selectTab(TAB_CHAT)
        }
        binding.navOrders.setOnClickListener {
            if (isTabsInitialized) selectTab(TAB_ORDERS)
        }
        binding.navProfile.setOnClickListener {
            if (isTabsInitialized) selectTab(TAB_PROFILE)
        }
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (isTabsInitialized && selectedTab != TAB_HOME) {
                        selectTab(TAB_HOME)
                    } else {
                        finish()
                    }
                }
            },
        )
    }

    private fun selectTab(tabIndex: Int) {
        selectedTab = tabIndex
        switchFragment(tabIndex)
        updateBottomNavVisuals(tabIndex)
    }

    private fun switchFragment(tabIndex: Int) {
        val targetTag = tagForTab(tabIndex)
        val transaction = supportFragmentManager.beginTransaction()

        supportFragmentManager.fragments.forEach { fragment ->
            if (fragment.tag != targetTag && fragment.isVisible) {
                transaction.hide(fragment)
            }
        }

        val existingFragment = supportFragmentManager.findFragmentByTag(targetTag)
        if (existingFragment != null) {
            transaction.show(existingFragment)
        } else {
            transaction.add(R.id.fragmentContainer, createFragment(tabIndex), targetTag)
        }
        transaction.commit()
    }

    private fun createFragment(tabIndex: Int): Fragment = when (tabIndex) {
        TAB_CHAT -> ChatFragment()
        TAB_ORDERS -> OrdersFragment()
        TAB_PROFILE -> ProviderProfileFragment()
        else -> ProviderDashboardFragment()
    }

    private fun tagForTab(tabIndex: Int): String = when (tabIndex) {
        TAB_CHAT -> "provider_tab_chat"
        TAB_ORDERS -> "provider_tab_orders"
        TAB_PROFILE -> "provider_tab_profile"
        else -> "provider_tab_home"
    }

    private fun updateBottomNavVisuals(activeTab: Int) {
        val activeColor = ContextCompat.getColor(this, R.color.sibantu_primary_deep)
        val inactiveColor = ContextCompat.getColor(this, R.color.sibantu_text_secondary)
        val fontActive = ResourcesCompat.getFont(this, R.font.plus_jakarta_sans_semibold)
        val fontInactive = ResourcesCompat.getFont(this, R.font.plus_jakarta_sans_medium)

        updateTabItem(
            container = binding.navHome,
            icon = binding.ivNavHome,
            label = binding.tvNavHome,
            isActive = activeTab == TAB_HOME,
            activeIconRes = R.drawable.ic_nav_home_filled,
            inactiveIconRes = R.drawable.ic_nav_home_outlined,
            activeColor = activeColor,
            inactiveColor = inactiveColor,
            fontActive = fontActive,
            fontInactive = fontInactive,
        )

        updateTabItem(
            container = binding.navChat,
            icon = binding.ivNavChat,
            label = binding.tvNavChat,
            isActive = activeTab == TAB_CHAT,
            activeIconRes = R.drawable.ic_nav_chat_filled,
            inactiveIconRes = R.drawable.ic_nav_chat_outlined,
            activeColor = activeColor,
            inactiveColor = inactiveColor,
            fontActive = fontActive,
            fontInactive = fontInactive,
        )

        updateTabItem(
            container = binding.navOrders,
            icon = binding.ivNavOrders,
            label = binding.tvNavOrders,
            isActive = activeTab == TAB_ORDERS,
            activeIconRes = R.drawable.ic_nav_order_filled,
            inactiveIconRes = R.drawable.ic_nav_order_outlined,
            activeColor = activeColor,
            inactiveColor = inactiveColor,
            fontActive = fontActive,
            fontInactive = fontInactive,
        )

        updateTabItem(
            container = binding.navProfile,
            icon = binding.ivNavProfile,
            label = binding.tvNavProfile,
            isActive = activeTab == TAB_PROFILE,
            activeIconRes = R.drawable.ic_nav_profile_filled,
            inactiveIconRes = R.drawable.ic_nav_profile_outlined,
            activeColor = activeColor,
            inactiveColor = inactiveColor,
            fontActive = fontActive,
            fontInactive = fontInactive,
        )
    }

    private fun updateTabItem(
        container: View,
        icon: ImageView,
        label: TextView,
        isActive: Boolean,
        activeIconRes: Int,
        inactiveIconRes: Int,
        activeColor: Int,
        inactiveColor: Int,
        fontActive: android.graphics.Typeface?,
        fontInactive: android.graphics.Typeface?,
    ) {
        if (isActive) {
            container.setBackgroundResource(R.drawable.bg_nav_active_pill)
            icon.setImageResource(activeIconRes)
            label.setTextColor(activeColor)
            label.typeface = fontActive
        } else {
            container.background = null
            icon.setImageResource(inactiveIconRes)
            label.setTextColor(inactiveColor)
            label.typeface = fontInactive
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_SELECTED_TAB, selectedTab)
    }

    override fun onDestroy() {
        verifyJob?.cancel()
        super.onDestroy()
    }

    companion object {
        private const val KEY_SELECTED_TAB = "provider_selected_tab"
        private const val TAB_HOME = 0
        private const val TAB_CHAT = 1
        private const val TAB_ORDERS = 2
        private const val TAB_PROFILE = 3
        private const val STATUS_POLL_INTERVAL_MS = 30_000L
    }
}
