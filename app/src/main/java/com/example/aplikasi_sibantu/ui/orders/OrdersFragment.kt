package com.example.aplikasi_sibantu.ui.orders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.databinding.FragmentOrdersBinding

class OrdersFragment : Fragment() {

    /**
     * Pemetaan 6 tab tampilan halaman Pesanan Saya ke nilai status resmi backend Laravel
     * (App\Models\Order & OrderIndexRequest):
     * pending, accepted, in_progress, awaiting_confirmation, completed, cancelled.
     */
    enum class OrderStatusTab(val apiStatus: String) {
        PENDING("pending"),
        CONFIRMED("accepted"),
        IN_PROGRESS("in_progress"),
        AWAITING_CONFIRMATION("awaiting_confirmation"),
        COMPLETED("completed"),
        CANCELLED("cancelled"),
    }

    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!

    private var selectedStatus: OrderStatusTab = OrderStatusTab.PENDING

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        savedInstanceState?.getString(KEY_SELECTED_STATUS)?.let { savedApiStatus ->
            OrderStatusTab.entries.firstOrNull { it.apiStatus == savedApiStatus }?.let {
                selectedStatus = it
            }
        }

        applySystemBarInsets()
        setupStatusChips()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SELECTED_STATUS, selectedStatus.apiStatus)
    }

    private fun applySystemBarInsets() {
        val baseHeaderTop = binding.headerContent.paddingTop

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootOrders) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseHeaderTop + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.rootOrders)
    }

    private fun setupStatusChips() {
        val tabItems = listOf(
            OrderStatusTab.PENDING to binding.chipPending,
            OrderStatusTab.CONFIRMED to binding.chipConfirmed,
            OrderStatusTab.IN_PROGRESS to binding.chipInProgress,
            OrderStatusTab.AWAITING_CONFIRMATION to binding.chipAwaiting,
            OrderStatusTab.COMPLETED to binding.chipCompleted,
            OrderStatusTab.CANCELLED to binding.chipCancelled,
        )

        tabItems.forEach { (statusTab, chip) ->
            chip.tag = statusTab.apiStatus
            chip.setOnClickListener {
                selectStatus(statusTab, tabItems, smoothScroll = true)
            }
        }

        selectStatus(selectedStatus, tabItems, smoothScroll = false)
    }

    private fun selectStatus(
        activeStatus: OrderStatusTab,
        tabItems: List<Pair<OrderStatusTab, TextView>>,
        smoothScroll: Boolean,
    ) {
        selectedStatus = activeStatus
        val context = requireContext()
        val activeColor = ContextCompat.getColor(context, R.color.sibantu_on_primary)
        val inactiveColor = ContextCompat.getColor(context, R.color.sibantu_text_secondary)
        val activeFont = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_semibold)
        val inactiveFont = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_medium)

        var selectedChip: TextView? = null
        tabItems.forEach { (statusTab, chip) ->
            val isActive = statusTab == activeStatus
            chip.isSelected = isActive
            chip.setBackgroundResource(
                if (isActive) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive,
            )
            chip.setTextColor(if (isActive) activeColor else inactiveColor)
            chip.typeface = if (isActive) activeFont else inactiveFont
            if (isActive) {
                selectedChip = chip
            }
        }

        selectedChip?.let { scrollTabIntoView(it, smoothScroll) }
    }

    private fun scrollTabIntoView(chip: TextView, smooth: Boolean) {
        val scrollView = binding.scrollStatusTabs
        scrollView.post {
            if (_binding == null) return@post
            val contentWidth = binding.layoutStatusTabs.width +
                scrollView.paddingLeft + scrollView.paddingRight
            val maxScroll = (contentWidth - scrollView.width).coerceAtLeast(0)
            val chipCenterX = binding.layoutStatusTabs.left + chip.left + chip.width / 2
            val targetX = (chipCenterX - scrollView.width / 2).coerceIn(0, maxScroll)
            if (smooth) {
                scrollView.smoothScrollTo(targetX, 0)
            } else {
                scrollView.scrollTo(targetX, 0)
            }
        }
    }

    fun getSelectedApiStatus(): String = selectedStatus.apiStatus

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val KEY_SELECTED_STATUS = "orders_selected_status"
    }
}
