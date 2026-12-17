package com.example.aplikasi_sibantu.ui.chat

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
import com.example.aplikasi_sibantu.databinding.FragmentChatBinding

class ChatFragment : Fragment() {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!

    private var selectedFilter = FILTER_ALL

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        applySystemBarInsets()
        setupFilterChips()
    }

    private fun applySystemBarInsets() {
        val baseHeaderTop = binding.headerContent.paddingTop

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootChat) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseHeaderTop + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.rootChat)
    }

    private fun setupFilterChips() {
        binding.chipAll.setOnClickListener { selectFilter(FILTER_ALL) }
        binding.chipUnread.setOnClickListener { selectFilter(FILTER_UNREAD) }
        selectFilter(selectedFilter)
    }

    private fun selectFilter(filter: Int) {
        selectedFilter = filter
        updateChipStyle(binding.chipAll, isActive = filter == FILTER_ALL)
        updateChipStyle(binding.chipUnread, isActive = filter == FILTER_UNREAD)
    }

    private fun updateChipStyle(chip: TextView, isActive: Boolean) {
        val context = requireContext()
        chip.setBackgroundResource(
            if (isActive) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive,
        )
        chip.setTextColor(
            ContextCompat.getColor(
                context,
                if (isActive) R.color.sibantu_on_primary else R.color.sibantu_text_secondary,
            ),
        )
        chip.typeface = ResourcesCompat.getFont(
            context,
            if (isActive) R.font.plus_jakarta_sans_semibold else R.font.plus_jakarta_sans_medium,
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val FILTER_ALL = 0
        private const val FILTER_UNREAD = 1
    }
}
