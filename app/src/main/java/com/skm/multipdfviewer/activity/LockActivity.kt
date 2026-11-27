package com.skm.multipdfviewer.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.addCallback
import com.skm.multipdfviewer.databinding.ActivityLockBinding
import com.skm.multipdfviewer.utils.BiometricAuthHelper
import com.skm.multipdfviewer.utils.*

class LockActivity : BaseActivity() {

    lateinit var binding: ActivityLockBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        onBackPressedDispatcher.addCallback(this) {
            finishAffinity()
        }

        binding.btnUnlock.setOnClickListener {
            promptUnlock()
        }

        // Trigger authentication immediately when screen opens
        promptUnlock()
    }

    private fun promptUnlock() {
        BiometricAuthHelper.authenticate(
            activity = this,
            onSuccess = {
                openMainActivity()
            },
            onError = { message ->
                shortToast(message)
            }
        )
    }
}