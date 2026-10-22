package com.example.nordicfurniture.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nordicfurniture.R
import com.example.nordicfurniture.data.Product

class SearchAdapter : RecyclerView.Adapter<SearchAdapter.VH>() {

    private var items: List<Product> = emptyList()

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.imgProduct)
        val sub: TextView = view.findViewById(R.id.tvSub)
        val name: TextView = view.findViewById(R.id.tvName)
        val price: TextView = view.findViewById(R.id.tvPrice)
        val rating: TextView = view.findViewById(R.id.tvRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_result, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.image.setImageResource(p.imageRes)
        holder.sub.text = p.subtitle
        holder.name.text = p.name
        holder.price.text = "$" + p.price.toInt()
        holder.rating.text = p.rating.toString()
    }

    fun submit(list: List<Product>) {
        items = list
        notifyDataSetChanged()
    }
}