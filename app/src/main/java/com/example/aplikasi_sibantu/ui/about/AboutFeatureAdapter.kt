package com.example.aplikasi_sibantu.ui.about

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.recyclerview.widget.RecyclerView
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.databinding.ItemAboutFeatureBinding

data class AboutFeatureItem(
    @param:DrawableRes val iconRes: Int,
    @param:DrawableRes val iconBgRes: Int,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descRes: Int,
)

class AboutFeatureAdapter(
    private val items: List<AboutFeatureItem>,
) : RecyclerView.Adapter<AboutFeatureAdapter.FeatureViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeatureViewHolder {
        val binding = ItemAboutFeatureBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return FeatureViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FeatureViewHolder, position: Int) {
        holder.bind(items[position], isLast = position == items.lastIndex)
    }

    override fun getItemCount(): Int = items.size

    class FeatureViewHolder(
        private val binding: ItemAboutFeatureBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AboutFeatureItem, isLast: Boolean) {
            val context = binding.root.context
            val title = context.getString(item.titleRes)

            binding.boxFeatureIcon.setBackgroundResource(item.iconBgRes)
            binding.ivFeatureIcon.setImageResource(item.iconRes)
            binding.ivFeatureIcon.contentDescription =
                context.getString(R.string.cd_about_feature_icon, title)
            binding.tvFeatureTitle.text = title
            binding.tvFeatureDesc.text = context.getString(item.descRes)
            binding.dividerFeature.visibility = if (isLast) View.GONE else View.VISIBLE
        }
    }
}
