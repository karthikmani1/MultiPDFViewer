package com.skm.multipdfviewer.activity

import android.os.Bundle
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.utils.AppPrefs
import com.skm.multipdfviewer.utils.BiometricAuthHelper
import com.skm.multipdfviewer.utils.SortOrder

class SplashActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        AppPrefs.setSortOrder(this@SplashActivity, SortOrder.NORMAL_ORDER)

        Handler(Looper.getMainLooper()).postDelayed({

            val nextActivity = when {
                !AppPrefs.isOnboardingCompleted(this) -> OnboardingActivity::class.java
                AppPrefs.isAppLockEnabled(this) && BiometricAuthHelper.canAuthenticate(this) -> LockActivity::class.java
                else -> NewMainActivity::class.java
            }

            startActivity(Intent(this, nextActivity))
            finish()

        }, 1000L)

    }

}

