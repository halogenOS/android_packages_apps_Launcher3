/*
 * SPDX-FileCopyrightText: The halogenOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.launcher3.allapps

import android.content.res.Resources
import android.graphics.Insets
import android.graphics.Rect
import androidx.annotation.Px
import com.android.launcher3.R
import kotlin.math.max

/**
 * Top margins of the parts at the top of the all apps sheet. The drag handle, the search bar, the
 * personal and work tabs and the lists follow each other one gap apart.
 */
internal data class AllAppsSheetSpacing(
    @Px val handleTopMargin: Int,
    @Px val searchBarTopMargin: Int,
    @Px val tabsTopMargin: Int,
    @Px val listTopMargin: Int,
) {

    companion object {

        /**
         * On a sheet that starts at the top edge of the screen, the handle is centred in
         * [statusBar], or one gap below [cutoutTop] where the handle would touch the cutout. Any
         * other sheet has the handle at the stock bottom sheet margin. [handle] is the handle in
         * window coordinates, with its top at the top of the sheet.
         */
        @JvmStatic
        fun compute(
            res: Resources,
            sheetFromScreenTop: Boolean,
            statusBar: Insets,
            cutoutTop: Rect?,
            handle: Rect,
        ): AllAppsSheetSpacing {
            val gap =
                max(
                    res.getDimensionPixelSize(R.dimen.all_apps_sheet_min_gap),
                    (statusBar.top - handle.height()) / 2,
                )
            val handleTopMargin =
                if (sheetFromScreenTop) {
                    (cutoutTop?.takeIf { it.left < handle.right && it.right > handle.left }?.bottom
                        ?: 0) + gap
                } else {
                    res.getDimensionPixelSize(R.dimen.bottom_sheet_handle_margin)
                }
            return AllAppsSheetSpacing(
                handleTopMargin = handleTopMargin,
                searchBarTopMargin = handleTopMargin + handle.height() + gap,
                tabsTopMargin = gap,
                listTopMargin = gap,
            )
        }
    }
}
