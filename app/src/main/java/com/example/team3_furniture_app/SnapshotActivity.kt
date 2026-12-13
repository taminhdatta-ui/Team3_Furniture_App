package com.example.team3_furniture_app

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import com.example.team3_furniture_app.databinding.ActivitySnapshotBinding

class SnapshotActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySnapshotBinding

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.decorView.isForceDarkAllowed = false
        }

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.decorView.setBackgroundColor(Color.WHITE)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.WHITE
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        binding = ActivitySnapshotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val baseBottomPadding = binding.bottomContainer.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomContainer) { view, insets ->
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            view.updatePadding(bottom = baseBottomPadding + navBarBottom)
            insets
        }

        binding.btnGetStarted.setOnClickListener {
            val next = when (AppRepository.currentUser?.role) {
                UserRole.ADMIN -> AdminDashboardActivity::class.java
                UserRole.OWNER -> OwnerDashboardActivity::class.java
                UserRole.WAREHOUSE -> WarehouseActivity::class.java
                UserRole.DELIVERY -> DeliveryActivity::class.java
                UserRole.CUSTOMER, UserRole.GUEST -> HomeActivity::class.java
                null -> LoginActivity::class.java
            }
            startActivity(Intent(this, next))
            finish()
        }
    }
}
