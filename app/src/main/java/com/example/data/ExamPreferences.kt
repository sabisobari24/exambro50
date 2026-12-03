package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.theme.ThemeMode

class ExamPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("exam_browser_prefs", Context.MODE_PRIVATE)

    init {
        if (!prefs.getBoolean("migrated_default_pin_20103599", false)) {
            if (prefs.getString("teacher_pin", null) == "5050") {
                prefs.edit().putString("teacher_pin", "20103599").apply()
            }
            prefs.edit().putBoolean("migrated_default_pin_20103599", true).apply()
        }
    }

    var teacherPin: String
        get() = prefs.getString("teacher_pin", "20103599") ?: "20103599"
        set(value) = prefs.edit().putString("teacher_pin", value).apply()

    var preventScreenshots: Boolean
        get() = prefs.getBoolean("prevent_screenshots", true)
        set(value) = prefs.edit().putBoolean("prevent_screenshots", value).apply()

    var autoLockTask: Boolean
        get() = prefs.getBoolean("auto_lock_task", true)
        set(value) = prefs.edit().putBoolean("auto_lock_task", value).apply()

    var blockNotifications: Boolean
        get() = prefs.getBoolean("block_notifications", true)
        set(value) = prefs.edit().putBoolean("block_notifications", value).apply()

    var schoolName: String
        get() = prefs.getString("school_name", "SMP Negeri 50 Jakarta") ?: "SMP Negeri 50 Jakarta"
        set(value) = prefs.edit().putString("school_name", value).apply()

    var themeMode: ThemeMode
        get() = ThemeMode.fromKey(prefs.getString("theme_mode", ThemeMode.DARK.key))
        set(value) = prefs.edit().putString("theme_mode", value.key).apply()

    var hasCleanedLegacyDemoLink: Boolean
        get() = prefs.getBoolean("has_cleaned_legacy_demo_link", false)
        set(value) = prefs.edit().putBoolean("has_cleaned_legacy_demo_link", value).apply()
}
