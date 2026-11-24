package com.skm.multipdfviewer.activity

import android.os.Bundle
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.skm.multipdfviewer.R

class SplashActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            //val intent = Intent(this, NewMainActivity::class.java)
            val intent = Intent(this, OnboardingActivity::class.java)
            startActivity(intent)
            finish()
        }, 1000L)

    }
}