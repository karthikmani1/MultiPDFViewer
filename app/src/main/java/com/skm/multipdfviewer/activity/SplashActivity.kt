package com.skm.multipdfviewer.activity

import android.os.Bundle
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.utils.AppPrefs

class SplashActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({

            val nextActivity = if (AppPrefs.isOnboardingCompleted(
                    this@SplashActivity)) {
                NewMainActivity::class.java
            } else {
                OnboardingActivity::class.java
            }
            startActivity(Intent(this, nextActivity))
            finish()

        }, 1000L)

    }

}

