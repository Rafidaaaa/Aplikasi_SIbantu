package com.example.aplikasi_sibantu.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.aplikasi_sibantu.databinding.ItemCategoryBinding

class CategoryAdapter(
    private var items: List<CategoryItem>,
    private val onItemClick: (CategoryItem) -> Unit,
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(items[position], onItemClick)
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<CategoryItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    class CategoryViewHolder(
        private val binding: ItemCategoryBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CategoryItem, onItemClick: (CategoryItem) -> Unit) {
            val context = binding.root.context
            binding.cardCategoryIcon.setCardBackgroundColor(
                ContextCompat.getColor(context, item.backgroundColorRes),
            )
            binding.ivCategoryIcon.setImageResource(item.iconRes)
            binding.tvCategoryName.text = item.name
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
