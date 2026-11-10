/*
 * SPDX-FileCopyrightText: The halogenOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.launcher3.allapps

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.android.launcher3.R

/**
 * Highlight line along the top and the sides of the all apps sheet. It is bright at the top and
 * fades to the side colour over twice the corner radius.
 */
internal class AllAppsSheetEdge(context: Context) {

    private val strokeWidthPx = context.resources.getDimension(R.dimen.all_apps_sheet_edge_width)
    private val gradient =
        LinearGradient(
            0f,
            0f,
            0f,
            1f,
            context.getColor(R.color.all_apps_sheet_edge_top),
            context.getColor(R.color.all_apps_sheet_edge_side),
            Shader.TileMode.CLAMP,
        )
    private val gradientMatrix = Matrix()
    private val paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx
            shader = gradient
        }
    private val edgeRect = RectF()
    private val edgePath = Path()

    /**
     * Draws the edge inside the top and the sides of [sheet], whose top corners have the radius of
     * the first entry of [cornerRadii]. The bottom line falls below [sheet], where the sheet
     * continues off screen.
     */
    fun draw(canvas: Canvas, sheet: RectF, cornerRadii: FloatArray) {
        val inset = strokeWidthPx / 2
        edgeRect.set(
            sheet.left + inset,
            sheet.top + inset,
            sheet.right - inset,
            sheet.bottom + inset,
        )
        edgePath.rewind()
        edgePath.addRoundRect(edgeRect, cornerRadii, Path.Direction.CW)
        gradientMatrix.setScale(1f, (cornerRadii[0] * 2).coerceAtLeast(strokeWidthPx))
        gradientMatrix.postTranslate(0f, sheet.top)
        gradient.setLocalMatrix(gradientMatrix)
        canvas.drawPath(edgePath, paint)
    }
}
