package com.example.nordicfurniture.fragment

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nordicfurniture.MainActivity
import com.example.nordicfurniture.R
import com.example.nordicfurniture.adapter.ProductGridAdapter
import com.example.nordicfurniture.data.FavoritesStore

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private var adapter: ProductGridAdapter? = null
    private var tvCount: TextView? = null
    private var tvEmpty: TextView? = null
    private var rv: RecyclerView? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvCount = view.findViewById(R.id.tvCount)
        tvEmpty = view.findViewById(R.id.tvEmpty)
        rv = view.findViewById(R.id.rvFavorites)

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            (activity as? MainActivity)?.selectHome()
        }

        rv?.layoutManager = GridLayoutManager(requireContext(), 2)
        val a = ProductGridAdapter(FavoritesStore.getFavorites()) { product ->
            FavoritesStore.toggle(product.id)
            reload()
        }
        adapter = a
        rv?.adapter = a
        reload()
    }

    private fun reload() {
        val list = FavoritesStore.getFavorites()
        adapter?.submit(list)
        tvCount?.text = "${list.size} items"
        tvEmpty?.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        rv?.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onResume() {
        super.onResume()
        reload()
    }
}