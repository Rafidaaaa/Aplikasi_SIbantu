package com.example.aplikasi_sibantu.ui.about

import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.databinding.ItemAboutTeamMemberBinding

data class AboutTeamMemberItem(
    @param:DrawableRes val photoRes: Int,
    @param:StringRes val nameRes: Int,
    @param:StringRes val roleRes: Int,
    @param:StringRes val nimRes: Int,
    @param:StringRes val emailRes: Int,
    @param:DrawableRes val roleBgRes: Int,
    @param:ColorRes val accentColorRes: Int,
    @param:ColorRes val avatarRingColorRes: Int,
)

class AboutTeamAdapter(
    private val items: List<AboutTeamMemberItem>,
) : RecyclerView.Adapter<AboutTeamAdapter.TeamViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeamViewHolder {
        val binding = ItemAboutTeamMemberBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return TeamViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TeamViewHolder, position: Int) {
        holder.bind(items[position], isLast = position == items.lastIndex)
    }

    override fun getItemCount(): Int = items.size

    class TeamViewHolder(
        private val binding: ItemAboutTeamMemberBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AboutTeamMemberItem, isLast: Boolean) {
            val context = binding.root.context
            val name = context.getString(item.nameRes)
            val accentColor = ContextCompat.getColor(context, item.accentColorRes)
            val ringColor = ContextCompat.getColor(context, item.avatarRingColorRes)

            val lp = binding.cardTeamMember.layoutParams as? ViewGroup.MarginLayoutParams
            if (lp != null) {
                val marginPx = if (isLast) 0 else (12 * context.resources.displayMetrics.density).toInt()
                if (lp.bottomMargin != marginPx) {
                    lp.bottomMargin = marginPx
                    binding.cardTeamMember.layoutParams = lp
                }
            }

            binding.cardTeamAvatar.setCardBackgroundColor(ringColor)
            binding.cardTeamAvatar.strokeColor = ringColor

            val sampledBitmap = decodeSampledAvatar(context.resources, item.photoRes, targetSizePx = 256)
            if (sampledBitmap != null) {
                binding.ivTeamPhoto.setImageBitmap(sampledBitmap)
            } else {
                binding.ivTeamPhoto.setImageResource(item.photoRes)
            }
            binding.ivTeamPhoto.contentDescription =
                context.getString(R.string.cd_about_team_photo, name)

            binding.tvTeamName.text = name
            binding.tvTeamRole.text = context.getString(item.roleRes)
            binding.tvTeamRole.setBackgroundResource(item.roleBgRes)
            binding.tvTeamRole.setTextColor(accentColor)

            binding.ivTeamNimIcon.imageTintList = ColorStateList.valueOf(accentColor)
            binding.tvTeamNim.text = context.getString(item.nimRes)

            binding.ivTeamEmailIcon.imageTintList = ColorStateList.valueOf(accentColor)
            binding.tvTeamEmail.text = context.getString(item.emailRes)
        }

        private fun decodeSampledAvatar(
            resources: android.content.res.Resources,
            @DrawableRes resId: Int,
            targetSizePx: Int,
        ): Bitmap? {
            return runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeResource(resources, resId, bounds)
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

                var sampleSize = 1
                while (bounds.outWidth / (sampleSize * 2) >= targetSizePx &&
                    bounds.outHeight / (sampleSize * 2) >= targetSizePx
                ) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                }
                BitmapFactory.decodeResource(resources, resId, decodeOpts)
            }.getOrNull()
        }
    }
}
