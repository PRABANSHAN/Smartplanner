package com.harmony.smarttaskplanner.ui.profile

import androidx.annotation.DrawableRes

data class ProfileOption(
    val id: Int,
    @DrawableRes val icon: Int,
    val title: String
) {
    companion object {
        const val ID_THEME = 1
        const val ID_WIDGETS = 2
        const val ID_FAQ = 3
        const val ID_FEEDBACK = 4
        const val ID_SETTINGS = 5
        const val ID_SHARE = 6
        const val ID_ABOUT = 7
    }
}
