package com.skm.multipdfviewer.utils

import android.content.Context
import android.content.SharedPreferences

object AppPrefs {

    private const val PREFS_NAME = "app_onboarding_prefs"
    private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    private const val KEY_APP_LOCK_ENABLED = "app_lock_enabled"
    private const val KEY_SORT_ORDER = "pdf_sort_order"

    fun getPrefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var isOnboardingCompleted: Boolean
        get() = throw UnsupportedOperationException("Use isOnboardingCompleted(context)")
        set(_) = throw UnsupportedOperationException("Use setOnboardingCompleted(context, value)")

    fun isOnboardingCompleted(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_ONBOARDING_COMPLETED, false)
    }

    fun setOnboardingCompleted(context: Context, completed: Boolean = true) {
        getPrefs(context).edit()
            .putBoolean(KEY_ONBOARDING_COMPLETED, completed)
            .apply()
    }

    fun isAppLockEnabled(context: Context): Boolean =
        getPrefs(context).getBoolean(AppPrefs.KEY_APP_LOCK_ENABLED, true)

    fun setAppLockEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().
        putBoolean(AppPrefs.KEY_APP_LOCK_ENABLED, enabled).apply()
    }

    fun getSortOrder(context: Context): SortOrder {
        val saved = getPrefs(context).getString(KEY_SORT_ORDER, SortOrder.NORMAL_ORDER.key)
        return SortOrder.fromKey(saved)
    }

    fun setSortOrder(context: Context, order: SortOrder) {
        getPrefs(context).edit().putString(KEY_SORT_ORDER, order.key).apply()
    }

}
