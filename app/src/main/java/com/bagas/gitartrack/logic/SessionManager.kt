package com.bagas.gitartrack.logic

import android.content.Context

/** Menyimpan id pengguna yang sedang login agar tidak perlu login ulang. */
class SessionManager(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("gitartrack_session", Context.MODE_PRIVATE)

    fun getUserId(): Long = prefs.getLong("user_id", -1L)

    fun setUserId(id: Long) {
        prefs.edit().putLong("user_id", id).apply()
    }

    fun clear() {
        prefs.edit().remove("user_id").apply()
    }
}
