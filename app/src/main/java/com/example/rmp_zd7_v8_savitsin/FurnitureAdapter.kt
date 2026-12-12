package com.example.rmp_zd7_v8_savitsin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

// Адаптер для отображения списка мебели в RecyclerView
class FurnitureAdapter(
    private val onClick: (Furniture) -> Unit
) : RecyclerView.Adapter<FurnitureAdapter.ViewHolder>() {

    private var items: List<Furniture> = emptyList()
    private var selectedId: Long = -1

    // Обновляет список элементов и перерисовывает адаптер
    fun submitList(list: List<Furniture>) {
        items = list
        notifyDataSetChanged()
    }

    // Устанавливает выбранный элемент для подсветки
    fun setSelected(id: Long) {
        selectedId = id
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_furniture, parent, false)
        return ViewHolder(view)
    }

    // Привязывает данные к ViewHolder и обрабатывает клики
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvType.text = item.typeFurniture
        holder.tvSupplier.text = "Клиент: ${item.client}"

        try {
            if (item.imageUrl.isNotEmpty()) {
                Picasso.get()
                    .load(item.imageUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(holder.imageView)
            } else {
                holder.imageView.setImageResource(R.drawable.ic_launcher_background)
            }
        } catch (e: Exception) {
            holder.imageView.setImageResource(R.drawable.ic_launcher_background)
        }

        if (item.orderNumber == selectedId) {
            holder.itemView.setBackgroundColor(Color.parseColor("#D2691E"))
            holder.tvType.setTextColor(Color.WHITE)
            holder.tvSupplier.setTextColor(Color.WHITE)
        } else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT)
            holder.tvType.setTextColor(Color.BLACK)
            holder.tvSupplier.setTextColor(Color.BLACK)
        }

        holder.itemView.setOnClickListener {
            onClick(item)
            setSelected(item.orderNumber)
        }
    }

    override fun getItemCount() = items.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvType: TextView = view.findViewById(R.id.tvItemType)
        val tvSupplier: TextView = view.findViewById(R.id.tvItemSupplier)
        val imageView: ImageView = view.findViewById(R.id.ivItemImage)
    }
}