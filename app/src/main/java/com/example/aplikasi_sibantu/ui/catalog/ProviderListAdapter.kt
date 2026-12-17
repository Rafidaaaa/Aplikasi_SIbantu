package com.example.aplikasi_sibantu.ui.catalog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.core.util.RemoteImageLoader
import com.example.aplikasi_sibantu.data.remote.model.ProviderDto
import com.example.aplikasi_sibantu.databinding.ItemProviderCardBinding
import kotlinx.coroutines.CoroutineScope
import java.util.Locale

class ProviderListAdapter(
    private var items: List<ProviderDto>,
    private val imageScope: CoroutineScope,
    private val onItemClick: (ProviderDto) -> Unit,
) : RecyclerView.Adapter<ProviderListAdapter.ProviderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProviderViewHolder {
        val binding = ItemProviderCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return ProviderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProviderViewHolder, position: Int) {
        holder.bind(items[position], imageScope, onItemClick)
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<ProviderDto>) {
        items = newItems
        notifyDataSetChanged()
    }

    class ProviderViewHolder(
        private val binding: ItemProviderCardBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            item: ProviderDto,
            imageScope: CoroutineScope,
            onItemClick: (ProviderDto) -> Unit,
        ) {
            val context = binding.root.context

            RemoteImageLoader.load(
                scope = imageScope,
                imageView = binding.ivProviderAvatar,
                rawUrl = item.photoUrl,
                fallbackRes = R.drawable.ic_avatar_default,
            )

            binding.tvProviderName.text = item.name.orEmpty().trim()
            binding.tvProviderSkills.text = item.skills?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: item.description?.trim()
                ?: context.getString(R.string.catalog_provider_verified_short)
            binding.tvProviderArea.text = item.formatPublicArea()

            if (item.isReady) {
                binding.tvReadyBadge.text = context.getString(R.string.home_badge_ready)
                binding.tvReadyBadge.setBackgroundResource(R.drawable.bg_badge_ready)
                binding.tvReadyBadge.setTextColor(
                    ContextCompat.getColor(context, R.color.sibantu_success),
                )
            } else {
                binding.tvReadyBadge.text = context.getString(R.string.home_badge_not_ready)
                binding.tvReadyBadge.setBackgroundResource(R.drawable.bg_badge_not_ready)
                binding.tvReadyBadge.setTextColor(
                    ContextCompat.getColor(context, R.color.sibantu_text_secondary),
                )
            }

            binding.tvProviderRating.text = if (item.totalReviews > 0 && item.averageRating > 0.0) {
                String.format(Locale.US, "%.1f", item.averageRating)
            } else {
                context.getString(R.string.catalog_rating_new)
            }

            val count = item.servicesCount
            if (count != null) {
                binding.tvServicesCount.visibility = View.VISIBLE
                binding.tvServicesCount.text = context.getString(R.string.catalog_services_count_label, count)
            } else {
                binding.tvServicesCount.visibility = View.GONE
            }

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
