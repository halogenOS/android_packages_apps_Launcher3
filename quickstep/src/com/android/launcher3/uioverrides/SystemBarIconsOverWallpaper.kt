/*
 * SPDX-FileCopyrightText: The halogenOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.launcher3.uioverrides

import android.app.WallpaperColors
import android.app.WallpaperColors.HINT_SUPPORTS_DARK_TEXT
import android.app.WallpaperManager
import android.app.WallpaperManager.FLAG_SYSTEM
import android.app.WallpaperManager.LocalWallpaperColorConsumer
import android.graphics.Rect
import android.graphics.RectF
import androidx.annotation.MainThread
import com.android.launcher3.DeviceProfile.OnDeviceProfileChangeListener
import com.android.launcher3.Launcher
import com.android.launcher3.PagedView.PageSwitchListener
import com.android.launcher3.util.Executors.MAIN_EXECUTOR
import com.android.launcher3.util.OnColorHintListener
import com.android.launcher3.util.Preconditions
import com.android.launcher3.util.SystemUiController
import com.android.launcher3.util.WallpaperColorHints
import java.util.EnumMap
import kotlin.math.roundToInt

/**
 * Sets light or dark status bar and navigation bar icons for the wallpaper behind each bar on the
 * current home screen page. The colours come from the wallpaper itself, so neither the home screen
 * nor the all apps drawer sets them. Where the wallpaper reports no colours for the area behind a
 * bar, the hint of the whole wallpaper applies, which is also the value before the first colours of
 * an area arrive. This is the only writer of the base window state of the launcher.
 */
internal class SystemBarIconsOverWallpaper(private val launcher: Launcher) : AutoCloseable {

    private val wallpaperManager = launcher.getSystemService(WallpaperManager::class.java)!!
    private val wallpaperColorHints = WallpaperColorHints.get(launcher)

    // An area keeps its colours after a page switch until the colours of the new page arrive, so
    // the icons do not flash the whole-wallpaper hint in between.
    private val areaColors = EnumMap<SystemBar, WallpaperColors>(SystemBar::class.java)
    private var areas: Map<RectF, SystemBar> = emptyMap()
    private var closed = false

    private val localColorsListener = LocalWallpaperColorConsumer { area, colors ->
        MAIN_EXECUTOR.execute { onAreaColorsChanged(area, colors) }
    }
    private val colorHintsListener =
        object : OnColorHintListener {
            override fun onColorHintsChanged(colorHints: Int) = showIcons()
        }
    private val pageSwitchListener = PageSwitchListener { listenToAreas() }
    private val deviceProfileListener = OnDeviceProfileChangeListener { listenToAreas() }

    init {
        Preconditions.assertUIThread()
        wallpaperColorHints.registerOnColorHintsChangedListener(colorHintsListener)
        launcher.workspace.addPageSwitchListener(pageSwitchListener)
        launcher.addOnDeviceProfileChangeListener(deviceProfileListener)
        listenToAreas()
    }

    @MainThread
    override fun close() {
        Preconditions.assertUIThread()
        closed = true
        wallpaperManager.removeOnColorsChangedListener(localColorsListener)
        wallpaperColorHints.unregisterOnColorsChangedListener(colorHintsListener)
        launcher.workspace.removePageSwitchListener(pageSwitchListener)
        launcher.removeOnDeviceProfileChangeListener(deviceProfileListener)
    }

    @MainThread
    private fun listenToAreas() {
        val newAreas =
            SystemBar.entries
                .mapNotNull { bar -> areaOnCurrentPage(bar)?.let { area -> area to bar } }
                .toMap()
        if (newAreas == areas) {
            return
        }
        wallpaperManager.removeOnColorsChangedListener(localColorsListener)
        areas = newAreas
        if (areas.isNotEmpty()) {
            wallpaperManager.addOnColorsChangedListener(
                localColorsListener,
                areas.keys.toList(),
                FLAG_SYSTEM,
            )
        }
        showIcons()
    }

    @MainThread
    private fun onAreaColorsChanged(area: RectF, colors: WallpaperColors?) {
        Preconditions.assertUIThread()
        // Colours for an area that is no longer listened to can arrive late. They are dropped.
        val bar = areas[area]
        if (closed || bar == null) {
            return
        }
        if (colors == null) {
            areaColors.remove(bar)
        } else {
            areaColors[bar] = colors
        }
        showIcons()
    }

    @MainThread
    private fun showIcons() {
        val flags =
            SystemBar.entries.fold(0) { flags, bar ->
                flags or bar.iconFlagsFor(areaColors[bar]?.colorHints ?: wallpaperColorHints.hints)
            }
        launcher.systemUiController?.updateUiState(SystemUiController.UI_STATE_BASE_WINDOW, flags)
    }

    /**
     * The area behind [bar] on the current page, in the coordinates of local wallpaper colours: the
     * pages lie side by side, page k from k / pages to (k + 1) / pages, and y runs over the screen.
     */
    private fun areaOnCurrentPage(bar: SystemBar): RectF? {
        val device = launcher.deviceProfile.deviceProperties
        val span = bar.verticalSpan(device.insets, device.heightPx) ?: return null
        val workspace = launcher.workspace
        val pages = workspace.numPagesForWallpaperParallax
        val page = (workspace.wallpaperOffsetForCenterPage * (pages - 1)).roundToInt()
        // An area that reaches the right edge of its page is read as empty, so the area ends on
        // the last pixel of the page.
        val lastPixel = (device.widthPx - 1f) / device.widthPx
        return RectF(
            page.toFloat() / pages,
            span.start,
            (page + lastPixel) / pages,
            span.endInclusive,
        )
    }

    private enum class SystemBar(
        private val lightBackdropFlag: Int,
        private val darkBackdropFlag: Int,
    ) {
        STATUS(SystemUiController.FLAG_LIGHT_STATUS, SystemUiController.FLAG_DARK_STATUS) {
            override fun verticalSpan(insets: Rect, screenHeight: Int) =
                (insets.top.toFloat() / screenHeight).takeIf { it > 0 }?.let { 0f..it }
        },
        NAVIGATION(SystemUiController.FLAG_LIGHT_NAV, SystemUiController.FLAG_DARK_NAV) {
            override fun verticalSpan(insets: Rect, screenHeight: Int) =
                (insets.bottom.toFloat() / screenHeight).takeIf { it > 0 }?.let { 1f - it..1f }
        };

        /** Top and bottom of the bar as parts of the screen height, or null without the bar. */
        abstract fun verticalSpan(insets: Rect, screenHeight: Int): ClosedFloatingPointRange<Float>?

        fun iconFlagsFor(colorHints: Int) =
            if (colorHints and HINT_SUPPORTS_DARK_TEXT != 0) lightBackdropFlag else darkBackdropFlag
    }
}
