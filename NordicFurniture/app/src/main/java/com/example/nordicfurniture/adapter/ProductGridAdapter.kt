package com.example.nordicfurniture.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.nordicfurniture.R
import com.example.nordicfurniture.data.FavoritesStore
import com.example.nordicfurniture.data.Product
import java.util.Locale

class ProductGridAdapter(
    private var items: List<Product>,
    private val onFavoriteClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductGridAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.imgProduct)
        val heart: ImageView = view.findViewById(R.id.imgHeart)
        val name: TextView = view.findViewById(R.id.tvName)
        val sub: TextView = view.findViewById(R.id.tvSub)
        val price: TextView = view.findViewById(R.id.tvPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_grid, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.image.setImageResource(p.imageRes)
        holder.name.text = p.name
        holder.sub.text = p.subtitle
        holder.price.text = String.format(Locale.US, "$%.2f", p.price)
        holder.heart.setImageResource(
            if (FavoritesStore.isFavorite(p.id)) R.drawable.ic_heart else R.drawable.ic_heart_outline
        )
        holder.heart.setOnClickListener { onFavoriteClick(p) }
    }

    fun submit(list: List<Product>) {
        items = list
        notifyDataSetChanged()
    }

    fun refresh() {
        notifyDataSetChanged()
    }
}