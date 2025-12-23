package com.example.practicerajeev2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.recyclerview.widget.RecyclerView

class CountryAdapter(
    private var items: List<CountryItem> = emptyList(),
    private val onToggleExpand: (position: Int) -> Unit
) : RecyclerView.Adapter<CountryAdapter.CountryViewHolder>() {

    fun submitList(newItems: List<CountryItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    class CountryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCountryName: TextView = itemView.findViewById(R.id.tvCountryName)
        val ivArrow: ImageView = itemView.findViewById(R.id.ivArrow)
        val headerLayout: View = itemView.findViewById(R.id.layoutHeader)
        val composeStates: ComposeView = itemView.findViewById(R.id.composeStates)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CountryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_country, parent, false)
        return CountryViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: CountryViewHolder, position: Int) {
        val item = items[position]
        holder.tvCountryName.text = item.countryName
        holder.composeStates.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )

        holder.composeStates.setContent {
            StatesList(states = item.states)
        }

        // Show/hide inner Compose list
        holder.composeStates.visibility = if (item.isExpanded) View.VISIBLE else View.GONE

        // Simple arrow rotation
        holder.ivArrow.rotation = if (item.isExpanded) 180f else 0f

        holder.headerLayout.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onToggleExpand(pos)
            }
        }
    }
}