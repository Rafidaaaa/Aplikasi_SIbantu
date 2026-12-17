package com.example.aplikasi_sibantu.ui.catalog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.core.util.RemoteImageLoader
import com.example.aplikasi_sibantu.core.util.SiBantuFormatters
import com.example.aplikasi_sibantu.data.remote.model.ServiceDto
import com.example.aplikasi_sibantu.databinding.ItemServiceCardBinding
import kotlinx.coroutines.CoroutineScope
import java.util.Locale
import kotlin.math.roundToLong

class ServiceListAdapter(
    private var items: List<ServiceDto>,
    private val imageScope: CoroutineScope,
    private val onItemClick: (ServiceDto) -> Unit,
) : RecyclerView.Adapter<ServiceListAdapter.ServiceViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val binding = ItemServiceCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return ServiceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        holder.bind(items[position], imageScope, onItemClick)
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<ServiceDto>) {
        items = newItems
        notifyDataSetChanged()
    }

    class ServiceViewHolder(
        private val binding: ItemServiceCardBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            item: ServiceDto,
            imageScope: CoroutineScope,
            onItemClick: (ServiceDto) -> Unit,
        ) {
            val context = binding.root.context
            val categoryName = item.category?.name.orEmpty().trim()
            val style = CategoryStyleMapper.styleFor(categoryName)

            binding.boxServiceThumb.setBackgroundColor(
                ContextCompat.getColor(context, style.backgroundColorRes),
            )
            binding.ivPlaceholderIcon.setImageResource(style.iconRes)

            if (!item.imageUrl.isNullOrBlank()) {
                binding.ivServiceImage.visibility = View.VISIBLE
                RemoteImageLoader.load(
                    scope = imageScope,
                    imageView = binding.ivServiceImage,
                    rawUrl = item.imageUrl,
                    fallbackRes = android.R.color.transparent,
                )
            } else {
                binding.ivServiceImage.tag = null
                binding.ivServiceImage.setImageDrawable(null)
                binding.ivServiceImage.visibility = View.GONE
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

            if (categoryName.isNotEmpty()) {
                binding.tvCategoryBadge.visibility = View.VISIBLE
                binding.tvCategoryBadge.text = categoryName
            } else {
                binding.tvCategoryBadge.visibility = View.GONE
            }

            binding.tvServiceName.text = item.name.orEmpty().trim()

            val provider = item.provider
            val providerName = provider?.name.orEmpty().trim()
            val area = provider?.formatPublicArea().orEmpty()
            binding.tvProviderInfo.text = listOf(providerName, area)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
                .ifEmpty { context.getString(R.string.catalog_provider_verified_short) }

            binding.tvPrice.text = SiBantuFormatters.formatRupiah(item.price.roundToLong())
            val unit = item.priceUnit?.trim().orEmpty()
            binding.tvPriceUnit.text = if (unit.isNotEmpty()) "/ $unit" else ""

            val totalReviews = provider?.totalReviews ?: 0
            val avgRating = provider?.averageRating ?: 0.0
            binding.tvRating.text = if (totalReviews > 0 && avgRating > 0.0) {
                String.format(Locale.US, "%.1f", avgRating)
            } else {
                context.getString(R.string.catalog_rating_new)
            }

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
