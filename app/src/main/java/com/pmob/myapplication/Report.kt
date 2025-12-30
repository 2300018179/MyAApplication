package com.pmob.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class Report : AppCompatActivity() {
    private lateinit var iconHome: ImageView
    private lateinit var iconBooking: ImageView
    private lateinit var iconProfile: ImageView
    // ===================== Lifecycle =====================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.report)
        initView()
        setupNavigation()
    }
    // ===================== Init =====================
    private fun initView() {
        iconHome = findViewById(R.id.iconHome)
        iconBooking = findViewById(R.id.iconBooking)
        iconProfile = findViewById(R.id.iconProfile)
    }
    // ===================== Botton nav =====================
    private fun setupNavigation() {
        iconHome.setOnClickListener {
            navigateTo(Home::class.java)
        }
        iconBooking.setOnClickListener {
            navigateTo(BookingClass::class.java)
        }
        iconProfile.setOnClickListener {
            navigateTo(Profile::class.java)
        }
    }
    // ===================== Util =====================
    private fun navigateTo(target: Class<*>) {
        startActivity(Intent(this, target))
        finish()
    }
}
