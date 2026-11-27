package com.example.aiorganizer.utils

import android.content.Context

object AppPreferences {

    private const val PREF_NAME = "ai_organizer_prefs"
    private const val KEY_INSTALL_TIME = "install_time"
    private const val KEY_RECORDER_FOLDER_URI = "recorder_folder_uri"

    fun saveInstallTime(context: Context) {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        if (!prefs.contains(KEY_INSTALL_TIME)) {

            prefs.edit()
                .putLong(
                    KEY_INSTALL_TIME,
                    System.currentTimeMillis()
                )
                .apply()
        }
    }

    fun getInstallTime(context: Context): Long {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getLong(KEY_INSTALL_TIME, 0L)
    }


}