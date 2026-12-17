package com.example.aplikasi_sibantu.ui.notification

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.core.util.SiBantuFormatters
import com.example.aplikasi_sibantu.data.notification.NotificationItem
import com.example.aplikasi_sibantu.data.notification.NotificationType
import com.example.aplikasi_sibantu.databinding.ItemNotificationBinding

class NotificationAdapter(
    private var items: List<NotificationItem>,
    private val onItemClick: (NotificationItem) -> Unit,
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = ItemNotificationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(items[position], onItemClick)
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<NotificationItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    class NotificationViewHolder(
        private val binding: ItemNotificationBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: NotificationItem, onItemClick: (NotificationItem) -> Unit) {
            val context = binding.root.context
            val (bgRes, iconRes) = styleForItem(item)

            binding.boxNotifIcon.setBackgroundResource(bgRes)
            binding.ivNotifIcon.setImageResource(iconRes)

            // Pengirim & label Resmi sesuai desain 17
            if (item.isOfficialAdmin) {
                binding.tvSenderName.text = context.getString(R.string.notifications_sender_admin)
                binding.tvSenderBadge.text = context.getString(R.string.notifications_label_official)
                binding.tvSenderBadge.setBackgroundResource(
                    if (item.isProviderRejected) R.drawable.bg_badge_rejected else R.drawable.bg_badge_mint_pill,
                )
                binding.tvSenderBadge.setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (item.isProviderRejected) R.color.sibantu_error else R.color.sibantu_primary,
                    ),
                )
            } else {
                binding.tvSenderName.text = context.getString(R.string.notifications_sender_system)
                binding.tvSenderBadge.text = badgeLabelForType(context, item.type)
                binding.tvSenderBadge.setBackgroundResource(R.drawable.bg_badge_mint_pill)
                binding.tvSenderBadge.setTextColor(ContextCompat.getColor(context, R.color.sibantu_primary))
            }

            binding.tvNotifTitle.text = item.displayListTitle(
                context.getString(R.string.notifications_approved_title_list),
            )
            binding.tvNotifMessage.text = item.message
            binding.tvNotifTime.text = SiBantuFormatters.formatRelativeTime(item.createdAtMillis)

            // Penanda belum dibaca: titik hijau di kanan atas kartu sesuai desain 17
            if (!item.isRead) {
                binding.dotUnread.visibility = View.VISIBLE
                binding.tvNotifTitle.typeface =
                    ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_bold)
                binding.cardNotificationItem.strokeColor =
                    ContextCompat.getColor(context, R.color.sibantu_border)
            } else {
                binding.dotUnread.visibility = View.GONE
                binding.tvNotifTitle.typeface =
                    ResourcesCompat.getFont(context, R.font.plus_jakarta_sans_semibold)
                binding.cardNotificationItem.strokeColor =
                    ContextCompat.getColor(context, R.color.sibantu_neutral_soft)
            }

            binding.root.setOnClickListener { onItemClick(item) }
        }

        private fun badgeLabelForType(context: android.content.Context, type: NotificationType): String {
            return when (type) {
                NotificationType.ORDER -> context.getString(R.string.notifications_type_order)
                NotificationType.PAYMENT -> context.getString(R.string.notifications_type_payment)
                NotificationType.COMPLAINT -> context.getString(R.string.notifications_type_complaint)
                NotificationType.PROVIDER_VERIFICATION,
                NotificationType.SYSTEM,
                -> context.getString(R.string.notifications_label_official)
            }
        }
    }

    companion object {
        fun styleForItem(item: NotificationItem): Pair<Int, Int> = when {
            item.isProviderRejected ->
                R.drawable.bg_circle_error_soft to R.drawable.ic_shield_alert_filled
            item.type == NotificationType.PROVIDER_VERIFICATION ->
                R.drawable.bg_circle_mint to R.drawable.ic_shield_check_filled
            item.type == NotificationType.ORDER ->
                R.drawable.bg_circle_mint to R.drawable.ic_nav_order_outlined
            item.type == NotificationType.PAYMENT ->
                R.drawable.bg_circle_sky to R.drawable.ic_notif_payment
            item.type == NotificationType.COMPLAINT ->
                R.drawable.bg_circle_sun to R.drawable.ic_info_circle
            else ->
                R.drawable.bg_circle_mint to R.drawable.ic_shield_check_filled
        }
    }
}
