package com.emerispretoria.backtou.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.remote.dto.toAbsoluteImageUrl
import com.emerispretoria.backtou.databinding.ItemSearchResultBinding

/**
 * Member 3 - Displays lost and found items in the Search results.
 */
class SearchAdapter(
    private val onItemClick: (ItemDto) -> Unit
) : RecyclerView.Adapter<SearchAdapter.SearchViewHolder>() {

    private val items = mutableListOf<ItemDto>()

    // Updates the RecyclerView with the latest search results
    fun submitList(newItems: List<ItemDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SearchViewHolder {

        val binding = ItemSearchResultBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return SearchViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: SearchViewHolder,
        position: Int
    ) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class SearchViewHolder(
        private val binding: ItemSearchResultBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ItemDto) {

            // Display item information
            binding.tvSearchItemName.text = item.name

            binding.tvSearchItemLocation.text =
                item.locationName ?: item.safeCollectionLocation ?: "Location not available"

            binding.tvSearchItemInfo.text =
                "${formatType(item.type)} • ${item.dateReported}"

            // Display the first image uploaded with the report
            val imageUrl = item.images.firstOrNull()?.toAbsoluteImageUrl()

            if (imageUrl != null) {
                Glide.with(binding.root.context)
                    .load(imageUrl)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(binding.imgSearchItem)
            } else {
                // Show a fallback image when the report has no image
                binding.imgSearchItem.setImageResource(
                    R.mipmap.ic_launcher
                )
            }

            // Open the selected item's details
            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }

        private fun formatType(type: String): String {
            return when (type.uppercase()) {
                "LOST" -> "Lost"
                "FOUND" -> "Found"
                else -> type
            }
        }
    }
}