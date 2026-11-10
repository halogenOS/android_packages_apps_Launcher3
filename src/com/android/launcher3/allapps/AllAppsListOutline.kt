/*
 * SPDX-FileCopyrightText: The halogenOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.launcher3.allapps

import android.graphics.Outline
import android.view.View
import android.view.ViewOutlineProvider
import java.util.function.IntSupplier
import kotlin.math.ceil
import kotlin.math.max

/**
 * Outline of an app list. Its top corners are rounded like the corners of the open sheet, but not
 * below [minCornerRadius], and its bottom reaches [bottomOffset] further down, into the space that
 * predictive back reveals.
 */
internal class AllAppsListOutline(
    private val minCornerRadius: Float,
    private val bottomOffset: IntSupplier,
) : ViewOutlineProvider() {

    private var cornerRadius = minCornerRadius

    fun setSheetCornerRadius(sheetCornerRadius: Float) {
        cornerRadius = max(minCornerRadius, sheetCornerRadius)
    }

    override fun getOutline(view: View, outline: Outline) {
        // The rounded rect reaches one radius below the list, so only its top corners show.
        val bottom = view.height + bottomOffset.asInt + ceil(cornerRadius).toInt()
        outline.setRoundRect(0, 0, view.width, bottom, cornerRadius)
    }
}
