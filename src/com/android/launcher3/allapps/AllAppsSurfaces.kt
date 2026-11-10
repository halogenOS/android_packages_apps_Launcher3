/*
 * SPDX-FileCopyrightText: The halogenOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.launcher3.allapps

import android.content.Context
import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import com.android.launcher3.R
import com.android.launcher3.util.Themes

/** Colours of the parts of the all apps drawer on one [Backdrop]. */
data class AllAppsSurfaces(
    @ColorInt val sheetColor: Int,
    @ColorInt val listColor: Int,
    @DrawableRes val searchBarBackground: Int,
    @ColorInt val scrimColor: Int,
) {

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
