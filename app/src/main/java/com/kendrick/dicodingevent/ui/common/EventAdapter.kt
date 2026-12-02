package com.kendrick.dicodingevent.ui.common

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.kendrick.dicodingevent.R
import com.kendrick.dicodingevent.data.response.ListEventsItem

/** [carousel] = true uses the compact card for the horizontal list on Home. */
class EventAdapter(
    private val carousel: Boolean = false,
    private val onItemClick: (ListEventsItem) -> Unit
) : ListAdapter<ListEventsItem, EventAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layout = if (carousel) R.layout.item_event_carousel else R.layout.item_event
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), onItemClick)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val image: ImageView = view.findViewById(R.id.ivEvent)
        private val name: TextView = view.findViewById(R.id.tvEventName)

        fun bind(item: ListEventsItem, onClick: (ListEventsItem) -> Unit) {
            name.text = item.name
            val placeholder = ColorDrawable(Color.LTGRAY)
            Glide.with(image)
                .load(item.mediaCover.ifBlank { item.imageLogo })
                .placeholder(placeholder)
                .error(placeholder)
                .into(image)
            itemView.setOnClickListener { onClick(item) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ListEventsItem>() {
            override fun areItemsTheSame(oldItem: ListEventsItem, newItem: ListEventsItem) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: ListEventsItem, newItem: ListEventsItem) =
                oldItem == newItem
        }
    }
}
