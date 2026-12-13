package com.example.team3_furniture_app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class FurnitureApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        NotificationHelper.createChannel(this)
        AppRepository.init(this)
    }
}
