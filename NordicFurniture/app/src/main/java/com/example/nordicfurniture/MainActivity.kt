package com.example.nordicfurniture

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.nordicfurniture.fragment.FavoritesFragment
import com.example.nordicfurniture.fragment.HomeFragment
import com.example.nordicfurniture.fragment.PlaceholderFragment
import com.example.nordicfurniture.util.UiUtils
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        // Luôn dùng giao diện sáng cho giống thiết kế
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        UiUtils.setupEdgeToEdge(this, findViewById<View>(R.id.main))

        bottomNav = findViewById(R.id.bottom_nav)
        bottomNav.itemActiveIndicatorColor =
            android.content.res.ColorStateList.valueOf(android.graphics.Color.TRANSPARENT)

        if (savedInstanceState == null) {
            show(HomeFragment())
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> show(HomeFragment())
                R.id.nav_like -> show(FavoritesFragment())
                R.id.nav_scan -> show(PlaceholderFragment.newInstance("Scan"))
                R.id.nav_cart -> show(PlaceholderFragment.newInstance("Cart"))
                R.id.nav_profile -> show(PlaceholderFragment.newInstance("Profile"))
            }
            true
        }
    }

    private fun show(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commit()
    }

    fun selectHome() {
        bottomNav.selectedItemId = R.id.nav_home
    }
}