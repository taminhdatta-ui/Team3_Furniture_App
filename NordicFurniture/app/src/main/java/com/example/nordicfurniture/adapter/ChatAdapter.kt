package com.example.nordicfurniture.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nordicfurniture.R
import java.util.Locale

object ChatType {
    const val DATE = 0
    const val IN = 1
    const val OUT = 2
    const val PRODUCT = 3
}

data class ChatMessage(
    val type: Int,
    val text: String = "",
    val time: String = "",
    val read: Boolean = false,
    val productName: String = "",
    val productPrice: Double = 0.0
)

class ChatAdapter(private val items: MutableList<ChatMessage>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    class DateVH(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.tvText)
    }

    class TextVH(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.tvText)
        val timeRow: View = view.findViewById(R.id.timeRow)
        val time: TextView = view.findViewById(R.id.tvTime)
        val read: ImageView = view.findViewById(R.id.imgRead)
    }

    class ProductVH(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.imgProduct)
        val name: TextView = view.findViewById(R.id.tvName)
        val price: TextView = view.findViewById(R.id.tvPrice)
    }

    override fun getItemViewType(position: Int): Int = items[position].type

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            ChatType.DATE -> DateVH(inflater.inflate(R.layout.item_chat_date, parent, false))
            ChatType.IN -> TextVH(inflater.inflate(R.layout.item_chat_in, parent, false))
            ChatType.OUT -> TextVH(inflater.inflate(R.layout.item_chat_out, parent, false))
            else -> ProductVH(inflater.inflate(R.layout.item_chat_product, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val m = items[position]
        when (holder) {
            is DateVH -> holder.text.text = m.text
            is TextVH -> {
                holder.text.text = m.text
                if (m.time.isEmpty()) {
                    holder.timeRow.visibility = View.GONE
                } else {
                    holder.timeRow.visibility = View.VISIBLE
                    holder.time.text = m.time
                }
                holder.read.visibility =
                    if (m.read && m.type == ChatType.OUT) View.VISIBLE else View.GONE
            }
            is ProductVH -> {
                holder.image.setImageResource(R.drawable.sofa_gray)
                holder.name.text = m.productName
                holder.price.text = String.format(Locale.US, "$%.2f", m.productPrice)
            }
        }
    }
}