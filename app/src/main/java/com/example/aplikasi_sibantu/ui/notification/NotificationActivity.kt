package com.example.aplikasi_sibantu.ui.notification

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.data.auth.AuthRepository
import com.example.aplikasi_sibantu.data.auth.AuthRepositoryProvider
import com.example.aplikasi_sibantu.data.notification.NotificationItem
import com.example.aplikasi_sibantu.data.notification.NotificationRepository
import com.example.aplikasi_sibantu.data.notification.NotificationRepositoryProvider
import com.example.aplikasi_sibantu.data.notification.NotificationResult
import com.example.aplikasi_sibantu.data.sync.AppLiveSyncBus
import com.example.aplikasi_sibantu.databinding.ActivityNotificationBinding
import com.example.aplikasi_sibantu.ui.auth.LoginActivity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Halaman Notifikasi sesuai desain 16 (kosong) dan 17 (daftar notifikasi).
 * Data diambil langsung dari API Laravel (tabel notifications) dengan pembaruan otomatis
 * saat dibuka, ditarik untuk disegarkan, dan tiap 30 detik selama aplikasi aktif.
 */
class NotificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationBinding
    private lateinit var authRepository: AuthRepository
    private lateinit var notificationRepository: NotificationRepository
    private lateinit var notificationAdapter: NotificationAdapter

    private var currentNotifications: List<NotificationItem> = emptyList()
    private var loadJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authRepository = AuthRepositoryProvider.get(this)
        notificationRepository = NotificationRepositoryProvider.get(this)

        applySystemBarInsets()
        setupRecyclerView()
        setupActions()
        loadNotificationsFromApi(isPullRefresh = false)
        startPeriodicPolling()
    }

    override fun onResume() {
        super.onResume()
        loadNotificationsFromApi(isPullRefresh = false)
    }

    private fun startPeriodicPolling() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    delay(POLL_INTERVAL_MS)
                    if (authRepository.isLoggedIn()) {
                        loadNotificationsFromApi(isPullRefresh = false, silent = true)
                    }
                }
            }
        }
    }

    private fun applySystemBarInsets() {
        val baseHeaderTop = binding.headerContent.paddingTop
        val baseListBottom = binding.rvNotifications.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootNotification) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseHeaderTop + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            binding.rvNotifications.setPadding(
                binding.rvNotifications.paddingLeft,
                binding.rvNotifications.paddingTop,
                binding.rvNotifications.paddingRight,
                baseListBottom + navBarBottom,
            )
            insets
        }
    }

    private fun setupRecyclerView() {
        notificationAdapter = NotificationAdapter(emptyList()) { item ->
            openNotificationDetail(item)
        }
        binding.rvNotifications.layoutManager = LinearLayoutManager(this)
        binding.rvNotifications.adapter = notificationAdapter
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnLoginNow.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        binding.swipeRefreshNotifications.setColorSchemeColors(
            ContextCompat.getColor(this, R.color.sibantu_primary),
        )
        binding.swipeRefreshNotifications.setOnRefreshListener {
            loadNotificationsFromApi(isPullRefresh = true)
        }

        binding.btnRetryNotifications.setOnClickListener {
            loadNotificationsFromApi(isPullRefresh = false)
        }
    }

    private fun loadNotificationsFromApi(isPullRefresh: Boolean, silent: Boolean = false) {
        if (!authRepository.isLoggedIn()) {
            binding.swipeRefreshNotifications.isRefreshing = false
            showGuestState()
            return
        }

        binding.layoutGuestNotification.visibility = View.GONE
        binding.swipeRefreshNotifications.visibility = View.VISIBLE

        if (!isPullRefresh && !silent && currentNotifications.isEmpty()) {
            binding.progressNotifications.visibility = View.VISIBLE
            binding.layoutNotificationList.visibility = View.GONE
            binding.layoutEmptyNotification.visibility = View.GONE
            binding.layoutErrorNotification.visibility = View.GONE
        }

        loadJob?.cancel()
        loadJob = lifecycleScope.launch {
            val result = notificationRepository.getNotifications()
            binding.swipeRefreshNotifications.isRefreshing = false
            binding.progressNotifications.visibility = View.GONE

            when (result) {
                is NotificationResult.Success -> {
                    currentNotifications = result.data
                    renderNotificationList(result.data)
                }
                is NotificationResult.Unauthorized -> {
                    Toast.makeText(this@NotificationActivity, result.message, Toast.LENGTH_LONG).show()
                    showGuestState()
                }
                is NotificationResult.Error -> {
                    if (currentNotifications.isEmpty()) {
                        binding.layoutNotificationList.visibility = View.GONE
                        binding.layoutEmptyNotification.visibility = View.GONE
                        binding.layoutErrorNotification.visibility = View.VISIBLE
                        binding.tvNotificationError.text = result.message
                    } else if (!silent) {
                        Toast.makeText(this@NotificationActivity, result.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun showGuestState() {
        currentNotifications = emptyList()
        AppLiveSyncBus.updateUnreadCount(0)
        binding.swipeRefreshNotifications.visibility = View.GONE
        binding.layoutGuestNotification.visibility = View.VISIBLE
    }

    private fun renderNotificationList(notifications: List<NotificationItem>) {
        val unreadCount = notifications.count { !it.isRead }
        AppLiveSyncBus.updateUnreadCount(unreadCount)
        binding.layoutErrorNotification.visibility = View.GONE

        if (notifications.isEmpty()) {
            // Keadaan kosong sesuai 16_notifikasi_kosong.png
            binding.layoutNotificationList.visibility = View.GONE
            binding.layoutEmptyNotification.visibility = View.VISIBLE
        } else {
            // Daftar notifikasi sesuai 17_notifikasi_daftar.png
            binding.layoutEmptyNotification.visibility = View.GONE
            binding.layoutNotificationList.visibility = View.VISIBLE

            if (unreadCount > 0) {
                binding.tvUnreadBadge.visibility = View.VISIBLE
                binding.tvUnreadBadge.text = getString(R.string.notifications_unread_badge, unreadCount)
            } else {
                binding.tvUnreadBadge.visibility = View.GONE
            }

            notificationAdapter.updateItems(notifications)
        }
    }

    private fun openNotificationDetail(item: NotificationItem) {
        // Buka halaman Detail Notifikasi (18); halaman detail juga akan menandai dibaca di API
        startActivity(NotificationDetailActivity.createIntent(this, item))
    }

    override fun onDestroy() {
        loadJob?.cancel()
        super.onDestroy()
    }

    companion object {
        private const val POLL_INTERVAL_MS = 30_000L
    }
}
