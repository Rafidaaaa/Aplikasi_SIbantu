package com.example.aplikasi_sibantu.ui.splash

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.databinding.ItemOnboardingBinding

class OnboardingAdapter(
    private val items: List<OnboardingItem>,
) : RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardingViewHolder {
        val binding = ItemOnboardingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return OnboardingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OnboardingViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount(): Int = items.size

    class OnboardingViewHolder(
        private val binding: ItemOnboardingBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: OnboardingItem, position: Int) {
            binding.ivIllustration.setImageResource(item.illustrationRes)
            binding.tvTitleDark.text = item.titleDark
            binding.tvTitlePrimary.text = item.titlePrimary
            binding.tvDescription.text = item.description

            // Menyesuaikan titik indikator aktif (pil 24dp) dan tidak aktif (titik 9dp)
            val dots = listOf(binding.dot1, binding.dot2, binding.dot3)
            val activeWidth = binding.root.resources.getDimensionPixelSize(R.dimen.indicator_active_width)
            val inactiveSize = binding.root.resources.getDimensionPixelSize(R.dimen.indicator_inactive_size)

            dots.forEachIndexed { index, dotView ->
                updateDot(
                    view = dotView,
                    isActive = index == position,
                    activeWidth = activeWidth,
                    inactiveSize = inactiveSize,
                )
            }
        }

        private fun updateDot(
            view: View,
            isActive: Boolean,
            activeWidth: Int,
            inactiveSize: Int,
        ) {
            val params = view.layoutParams
            params.width = if (isActive) activeWidth else inactiveSize
            params.height = inactiveSize
            view.layoutParams = params
            view.setBackgroundResource(
                if (isActive) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive,
            )
        }
    }
}
