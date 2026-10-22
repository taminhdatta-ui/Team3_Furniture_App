package com.example.nordicfurniture

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nordicfurniture.adapter.SearchAdapter
import com.example.nordicfurniture.data.Category
import com.example.nordicfurniture.data.SampleData
import com.example.nordicfurniture.util.UiUtils

class SearchActivity : AppCompatActivity() {

    private var category = Category.CHAIRS
    private var query = ""

    private lateinit var adapter: SearchAdapter
    private lateinit var tvResult: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var rvResults: RecyclerView
    private lateinit var chips: Map<Category, TextView>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)
        UiUtils.setupEdgeToEdge(this, findViewById<View>(R.id.main))

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        tvResult = findViewById(R.id.tvResult)
        tvEmpty = findViewById(R.id.tvEmpty)
        rvResults = findViewById(R.id.rvResults)
        val etSearch = findViewById<EditText>(R.id.etSearch)

        chips = mapOf(
            Category.CHAIRS to findViewById<TextView>(R.id.chipChairs),
            Category.CUPBOARDS to findViewById<TextView>(R.id.chipCupboards),
            Category.TABLES to findViewById<TextView>(R.id.chipTables),
            Category.LAMP to findViewById<TextView>(R.id.chipLamp)
        )
        chips.forEach { (cat, tv) ->
            tv.setOnClickListener {
                category = cat
                refresh()
            }
        }

        adapter = SearchAdapter()
        rvResults.layoutManager = LinearLayoutManager(this)
        rvResults.adapter = adapter

        etSearch.doAfterTextChanged {
            query = it?.toString().orEmpty()
            refresh()
        }
        findViewById<View>(R.id.tvViewAll).setOnClickListener {
            etSearch.setText("")
        }

        refresh()
    }

    private fun refresh() {
        val words = query.trim().split(" ").filter { it.isNotBlank() }
        val results = SampleData.products.filter { p ->
            p.category == category && (
                    words.isEmpty() || words.any { w ->
                        p.name.contains(w, ignoreCase = true) ||
                                p.subtitle.contains(w, ignoreCase = true)
                    }
                    )
        }

        adapter.submit(results)
        tvResult.text = "Result (${results.size})"
        tvEmpty.visibility = if (results.isEmpty()) View.VISIBLE else View.GONE
        rvResults.visibility = if (results.isEmpty()) View.GONE else View.VISIBLE

        // Đổi giao diện chip đang chọn
        chips.forEach { (cat, tv) ->
            val selected = cat == category
            tv.setBackgroundResource(
                if (selected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected
            )
            tv.setTextColor(
                ContextCompat.getColor(
                    this,
                    if (selected) R.color.white else R.color.nordic_green_dark
                )
            )
        }
    }
}