package com.example.nordicfurniture.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nordicfurniture.ChatActivity
import com.example.nordicfurniture.R
import com.example.nordicfurniture.SearchActivity
import com.example.nordicfurniture.adapter.ProductGridAdapter
import com.example.nordicfurniture.data.FavoritesStore
import com.example.nordicfurniture.data.SampleData

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var adapter: ProductGridAdapter? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.rvProducts)
        rv.layoutManager = GridLayoutManager(requireContext(), 2)
        val a = ProductGridAdapter(SampleData.products) { product ->
            FavoritesStore.toggle(product.id)
            adapter?.refresh()
        }
        adapter = a
        rv.adapter = a

        view.findViewById<View>(R.id.searchBar).setOnClickListener {
            startActivity(Intent(requireContext(), SearchActivity::class.java))
        }
        view.findViewById<View>(R.id.btnChat).setOnClickListener {
            startActivity(Intent(requireContext(), ChatActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        adapter?.refresh()
    }
}