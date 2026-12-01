package com.skm.multipdfviewer.activity

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.google.android.ump.ConsentInformation
import com.google.android.ump.UserMessagingPlatform
import com.skm.multipdfviewer.BuildConfig
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.databinding.ActivitySettingsBinding
import com.skm.multipdfviewer.utils.AppPrefs
import com.skm.multipdfviewer.utils.BiometricAuthHelper
import com.skm.multipdfviewer.utils.*

class SettingsActivity : BaseActivity() {
    private lateinit var binding: ActivitySettingsBinding

    companion object {
        private const val PRIVACY_POLICY_URL = "https://theandroidcodings.blogspot.com/2026/11/privacy-policy-for-multi-pdf-viewer.html"
        private const val SUPPORT_EMAIL = "karthikmani@gmail.com"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        setupSecuritySection()
        setupPrivacySection()
        setupSupportSection()
        setupAboutSection()
    }

    private fun setupSecuritySection() {
        val canUseLock = BiometricAuthHelper.canAuthenticate(this)
        binding.switchAppLock.isChecked = AppPrefs.isAppLockEnabled(this) && canUseLock

        binding.switchAppLock.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && !BiometricAuthHelper.canAuthenticate(this)) {
                binding.switchAppLock.isChecked = false
                longToast(resources.getString(R.string.auth_info_err))
            } else {
                AppPrefs.setAppLockEnabled(this, isChecked)
            }
        }
    }

    private fun setupPrivacySection() {
        binding.rowPrivacyPolicy.setOnClickListener {
            openUrl(PRIVACY_POLICY_URL)
        }

        val consentInfo = UserMessagingPlatform.getConsentInformation(this)
        val isPrivacyOptionsRequired =
            consentInfo.privacyOptionsRequirementStatus ==
                    ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

        binding.rowAdPrivacy.visibility = if (isPrivacyOptionsRequired) View.VISIBLE else View.GONE

        binding.rowAdPrivacy.setOnClickListener {
            UserMessagingPlatform.showPrivacyOptionsForm(this) { formError ->
                if (formError != null) {
                    Toast.makeText(this, formError.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupSupportSection() {
        binding.rowRateUs.setOnClickListener {
            val appPackage = packageName
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$appPackage")))
            } catch (_: ActivityNotFoundException) {
                openUrl("https://play.google.com/store/apps/details?id=$appPackage")
            }
        }

        binding.rowShareApp.setOnClickListener {
            val shareText =
                "Check out ${getString(R.string.app_name)} — view, organize, read and share your PDFs easily:\n" +
                        "https://play.google.com/store/apps/details?id=$packageName"

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(sendIntent,
                resources.getString(R.string.share_app)))
        }

        binding.rowContactSupport.setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                putExtra(Intent.EXTRA_SUBJECT, "${getString(R.string.app_name)} Feedback (v${BuildConfig.VERSION_NAME})")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "\n\n---\nApp Version: ${BuildConfig.VERSION_NAME}\nDevice: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})"
                )
            }
            try {
                startActivity(emailIntent)
            } catch (_: ActivityNotFoundException) {
                shortToast(resources.getString(R.string.no_mail))
            }
        }
    }

    private fun setupAboutSection() {
        binding.tvAppVersion.text = getString(R.string.app_version_format, BuildConfig.VERSION_NAME)

    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            shortToast(getString(R.string.no_url))
        }
    }

}