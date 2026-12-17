package com.example.aplikasi_sibantu.ui.main

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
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
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepositoryProvider
import com.example.aplikasi_sibantu.data.sync.AppLiveSyncBus
import com.example.aplikasi_sibantu.databinding.ActivityMainBinding
import com.example.aplikasi_sibantu.ui.chat.ChatFragment
import com.example.aplikasi_sibantu.ui.home.HomeFragment
import com.example.aplikasi_sibantu.ui.orders.OrdersFragment
import com.example.aplikasi_sibantu.ui.profile.ProfileFragment
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var selectedTab = TAB_HOME

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        selectedTab = savedInstanceState?.getInt(KEY_SELECTED_TAB)
            ?: intent.getIntExtra(EXTRA_INITIAL_TAB, TAB_HOME)

        applyBottomNavInsets()
        setupBottomNavigation()
        setupBackPress()
        selectTab(selectedTab)
        startPeriodicLiveSync()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val requestedTab = intent.getIntExtra(EXTRA_INITIAL_TAB, -1)
        if (requestedTab in TAB_HOME..TAB_PROFILE) {
            selectTab(requestedTab)
        }
    }

    override fun onResume() {
        super.onResume()
        syncStatusAndNotificationsNow()
    }

    private fun startPeriodicLiveSync() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    delay(SYNC_POLL_INTERVAL_MS)
                    syncStatusAndNotificationsNow()
                }
            }
        }
    }

    /**
     * Cek ulang status penyedia dan jumlah notifikasi belum dibaca langsung dari API
     * saat aplikasi dibuka/aktif dan tiap 30 detik selama aplikasi aktif.
     */
    private fun syncStatusAndNotificationsNow() {
        if (!AuthRepositoryProvider.get(this).isLoggedIn()) {
            AppLiveSyncBus.clearOnLogout()
            return
        }
        lifecycleScope.launch {
            val statusJob = async {
                ServerProviderStatusRepositoryProvider.get(this@MainActivity).fetchLiveStatus()
            }
            val unreadJob = async {
                NotificationRepositoryProvider.get(this@MainActivity).getUnreadCount()
            }
            statusJob.await()
            unreadJob.await()
        }
    }

    private fun applyBottomNavInsets() {
        val baseBottomPadding = binding.layoutBottomNav.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootMain) { _, insets ->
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
        binding.navHome.setOnClickListener { selectTab(TAB_HOME) }
        binding.navChat.setOnClickListener { selectTab(TAB_CHAT) }
        binding.navOrders.setOnClickListener { selectTab(TAB_ORDERS) }
        binding.navProfile.setOnClickListener { selectTab(TAB_PROFILE) }
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (selectedTab != TAB_HOME) {
                        selectTab(TAB_HOME)
                    } else {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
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

        // Sembunyikan fragment yang sedang tampil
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
        TAB_PROFILE -> ProfileFragment()
        else -> HomeFragment()
    }

    private fun tagForTab(tabIndex: Int): String = when (tabIndex) {
        TAB_CHAT -> "tab_chat"
        TAB_ORDERS -> "tab_orders"
        TAB_PROFILE -> "tab_profile"
        else -> "tab_home"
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

    companion object {
        const val EXTRA_INITIAL_TAB = "extra_initial_tab"
        private const val KEY_SELECTED_TAB = "selected_tab"
        const val TAB_HOME = 0
        const val TAB_CHAT = 1
        const val TAB_ORDERS = 2
        const val TAB_PROFILE = 3
        private const val SYNC_POLL_INTERVAL_MS = 30_000L
    }
}
