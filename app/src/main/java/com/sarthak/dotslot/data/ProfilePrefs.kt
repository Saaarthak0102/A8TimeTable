package com.sarthak.dotslot.data

import android.content.Context

object ProfilePrefs {
    private const val PREFS_NAME = "a8_grid_prefs"
    private const val KEY_PROFILE_ID = "selected_profile_id"

    const val PROFILE_SARTHAK = "sarthak"
    const val PROFILE_PRATYAKSH = "pratyaksh"

    fun getProfileId(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PROFILE_ID, null)
            ?.takeIf { it.isNotBlank() }

    fun setProfileId(context: Context, profileId: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PROFILE_ID, profileId)
            .commit()
    }
}
