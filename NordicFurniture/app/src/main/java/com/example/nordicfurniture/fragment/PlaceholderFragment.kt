package com.example.nordicfurniture.fragment

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.nordicfurniture.R

/** Màn hình tạm cho Scan / Cart / Profile */
class PlaceholderFragment : Fragment(R.layout.fragment_placeholder) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<TextView>(R.id.tvTitle).text = arguments?.getString("title").orEmpty()
    }

    companion object {
        fun newInstance(title: String): PlaceholderFragment {
            val f = PlaceholderFragment()
            f.arguments = Bundle().apply { putString("title", title) }
            return f
        }
    }
}