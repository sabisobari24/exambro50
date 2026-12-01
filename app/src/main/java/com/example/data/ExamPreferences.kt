package com.example.data

import android.content.Context
import android.content.SharedPreferences

class ExamPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("exam_browser_prefs", Context.MODE_PRIVATE)

    var teacherPin: String
        get() = prefs.getString("teacher_pin", "5050") ?: "5050"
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

    var hasSeededDemoLink: Boolean
        get() = prefs.getBoolean("has_seeded_demo_link", false)
        set(value) = prefs.edit().putBoolean("has_seeded_demo_link", value).apply()
}
