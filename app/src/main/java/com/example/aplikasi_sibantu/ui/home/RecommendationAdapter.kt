package com.example.aplikasi_sibantu.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.core.util.RemoteImageLoader
import com.example.aplikasi_sibantu.core.util.SiBantuFormatters
import com.example.aplikasi_sibantu.databinding.ItemRecommendationBinding
import com.example.aplikasi_sibantu.ui.catalog.CategoryStyleMapper
import kotlinx.coroutines.CoroutineScope
import java.util.Locale

class RecommendationAdapter(
    private var items: List<RecommendationItem>,
    private val imageScope: CoroutineScope,
    private val onItemClick: (RecommendationItem) -> Unit,
) : RecyclerView.Adapter<RecommendationAdapter.RecommendationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecommendationViewHolder {
        val binding = ItemRecommendationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return RecommendationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecommendationViewHolder, position: Int) {
        holder.bind(items[position], imageScope, onItemClick)
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<RecommendationItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    class RecommendationViewHolder(
        private val binding: ItemRecommendationBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            item: RecommendationItem,
            imageScope: CoroutineScope,
            onItemClick: (RecommendationItem) -> Unit,
        ) {
            val context = binding.root.context
            val style = CategoryStyleMapper.styleFor(item.categoryName)
            binding.boxServiceImage.setBackgroundColor(
                ContextCompat.getColor(context, style.backgroundColorRes),
            )
            binding.ivServicePlaceholderIcon.setImageResource(style.iconRes)

            if (!item.imageUrl.isNullOrBlank()) {
                binding.ivServicePlaceholderIcon.visibility = View.VISIBLE
                binding.ivProviderPhoto.visibility = View.VISIBLE
                RemoteImageLoader.load(
                    scope = imageScope,
                    imageView = binding.ivProviderPhoto,
                    rawUrl = item.imageUrl,
                    fallbackRes = android.R.color.transparent,
                )
            } else {
                binding.ivProviderPhoto.tag = null
                binding.ivProviderPhoto.setImageDrawable(null)
                binding.ivProviderPhoto.visibility = View.GONE
                binding.ivServicePlaceholderIcon.visibility = View.VISIBLE
            }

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

            binding.tvProviderName.text = item.serviceName
            val subtitle = listOf(item.providerName, item.categoryName)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
            binding.tvServiceRole.text = subtitle.ifEmpty { context.getString(R.string.catalog_provider_verified_short) }
            binding.tvPricePrefix.text = item.priceUnit
            binding.tvPrice.text = SiBantuFormatters.formatRupiah(item.price)
            binding.tvRating.text = if (item.totalReviews > 0 && item.rating > 0.0) {
                String.format(Locale.US, "%.1f", item.rating)
            } else {
                context.getString(R.string.catalog_rating_new)
            }

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
