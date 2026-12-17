package com.example.aplikasi_sibantu.ui.catalog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.aplikasi_sibantu.data.remote.model.ReviewDto
import com.example.aplikasi_sibantu.databinding.ItemReviewBinding
import java.util.Locale

class ReviewAdapter(
    private var items: List<ReviewDto>,
) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ItemReviewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return ReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<ReviewDto>) {
        items = newItems
        notifyDataSetChanged()
    }

    class ReviewViewHolder(
        private val binding: ItemReviewBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ReviewDto) {
            binding.tvReviewerName.text = item.customer?.name?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: "Pelanggan SiBantu"
            binding.tvReviewRating.text = String.format(Locale.US, "%.1f", item.rating.toDouble())
            val comment = item.comment?.trim().orEmpty()
            if (comment.isNotEmpty()) {
                binding.tvReviewComment.visibility = View.VISIBLE
                binding.tvReviewComment.text = comment
            } else {
                binding.tvReviewComment.visibility = View.GONE
            }
        }
    }
}
