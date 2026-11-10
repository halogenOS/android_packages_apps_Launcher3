/*
 * SPDX-FileCopyrightText: The halogenOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.launcher3.allapps

import android.content.Context
import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.core.graphics.ColorUtils
import com.android.launcher3.R
import com.android.launcher3.util.SystemUiController.FLAG_DARK_NAV
import com.android.launcher3.util.SystemUiController.FLAG_DARK_STATUS
import com.android.launcher3.util.SystemUiController.FLAG_LIGHT_NAV
import com.android.launcher3.util.SystemUiController.FLAG_LIGHT_STATUS
import com.android.launcher3.util.SystemUiController.SystemUiControllerFlags
import com.android.launcher3.util.Themes

/** Colours of the parts of the all apps drawer on one [Backdrop]. */
data class AllAppsSurfaces(
    @ColorInt val sheetColor: Int,
    @ColorInt val listColor: Int,
    @DrawableRes val searchBarBackground: Int,
    @ColorInt val scrimColor: Int,
) {

    /** Status bar icons over the sheet, or none where the sheet lets the backdrop show. */
    @get:SystemUiControllerFlags
    val statusBarIconFlags
        get() = iconFlagsOverSheet(FLAG_LIGHT_STATUS, FLAG_DARK_STATUS)

    /** Navigation bar icons over the sheet, or none where the sheet lets the backdrop show. */
    @get:SystemUiControllerFlags
    val navBarIconFlags
        get() = iconFlagsOverSheet(FLAG_LIGHT_NAV, FLAG_DARK_NAV)

    private fun iconFlagsOverSheet(lightFlag: Int, darkFlag: Int) =
        when {
            Color.alpha(sheetColor) < OPAQUE_ALPHA -> 0
            ColorUtils.calculateLuminance(sheetColor) < MIDDLE_LUMINANCE -> darkFlag
            else -> lightFlag
        }

    /** What the drawer is drawn over. */
    enum class Backdrop {
        /** The blur of the screen behind the drawer, which the sheet lets through. */
        BLUR,
        /** No blur, so every part of the drawer covers what is behind it. */
        OPAQUE;

        companion object {
            @JvmStatic fun of(blurEnabled: Boolean) = if (blurEnabled) BLUR else OPAQUE
        }
    }

    companion object {
        private const val OPAQUE_ALPHA = 0xFF

        /** The luminance at which ScrimView switches the bar icons as well. */
        private const val MIDDLE_LUMINANCE = 0.5

        @JvmStatic
        fun resolve(context: Context, backdrop: Backdrop) =
            when (backdrop) {
                Backdrop.BLUR ->
                    AllAppsSurfaces(
                        sheetColor = Color.TRANSPARENT,
                        listColor = context.getColor(R.color.all_apps_surface_over_blur),
                        searchBarBackground = R.drawable.bg_all_apps_searchbox_over_blur,
                        scrimColor = Color.TRANSPARENT,
                    )
                Backdrop.OPAQUE ->
                    AllAppsSurfaces(
                        sheetColor = context.getColor(R.color.all_apps_sheet_opaque),
                        listColor = context.getColor(R.color.all_apps_list_opaque),
                        searchBarBackground = R.drawable.bg_all_apps_searchbox,
                        scrimColor = Themes.getAttrColor(context, R.attr.allAppsScrimColor),
                    )
            }
    }
}
