package com.emerispretoria.backtou.ui.myreports

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.emerispretoria.backtou.data.local.entity.ItemEntity
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.databinding.ItemMyReportBinding

class MyReportsAdapter(
    private val onItemClick: (ItemEntity) -> Unit
) : RecyclerView.Adapter<MyReportsAdapter.MyReportViewHolder>() {

    private val items = mutableListOf<ItemEntity>()

    // Replace the reports currently displayed in the RecyclerView
    fun submitList(newItems: List<ItemEntity>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyReportViewHolder {

        val binding = ItemMyReportBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return MyReportViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: MyReportViewHolder,
        position: Int
    ) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class MyReportViewHolder(
        private val binding: ItemMyReportBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ItemEntity) {

            binding.tvReportItemName.text = item.name

            // Temporary until the actual location name is retrieved
            binding.tvReportLocation.text =
                item.safeCollectionLocation ?: "Location not available"

            binding.tvReportInfo.text =
                "${item.dateReported} - ${formatType(item.type)}"

            binding.tvReportStatus.text =
                formatStatus(item.status)

            binding.root.setOnClickListener {
                onItemClick(item)
            }

            binding.btnReportDetails.setOnClickListener {
                onItemClick(item)
            }
        }

        private fun formatType(type: String): String{
            return when (type.uppercase()){
                "LOST" -> "Lost"
                "FOUND" -> "Found"
                else -> type
            }
        }
        private fun formatStatus(status : String): String {
            return when (status.uppercase()) {
                "ACTIVE" -> "Active"
                "POTENTIAL_MATCH" -> "Potential Match"
                "CLAIMED" -> "Claimed"
                "RESOLVED" -> "Resolved"
                else -> status
            }
        }
    }
}