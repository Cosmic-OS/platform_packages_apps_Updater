/*
 * SPDX-FileCopyrightText: Cosmic-OS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cosmic.updater.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.framework.theme.LocalSpaLook

/** A sign in the orbit of a comet, which flies as long as something [isBusy] and has closed its circle when it is done. */
@Composable
fun StatusRing(sign: Painter, isBusy: Boolean, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    val quiet = (LocalSpaLook.current?.muted ?: MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.3f)
    Box(modifier = modifier.size(104.dp), contentAlignment = Alignment.Center) {
        if (isBusy) {
            val turn by rememberInfiniteTransition(label = "orbit")
                .animateFloat(0f, 360f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "comet")
            Canvas(Modifier.fillMaxSize()) {
                val line = 2.dp.toPx()
                val head = 5.dp.toPx()
                drawCircle(quiet, size.minDimension / 2 - head, style = Stroke(line))
                rotate(turn) {
                    drawArc(
                        brush = Brush.sweepGradient(0f to Color.Transparent, 0.35f to Color.Transparent, 1f to color),
                        startAngle = 126f,
                        sweepAngle = 234f,
                        useCenter = false,
                        topLeft = Offset(head, head),
                        size = Size(size.width - 2 * head, size.height - 2 * head),
                        style = Stroke(line * 1.5f, cap = StrokeCap.Butt),
                    )
                    drawCircle(color, head, Offset(size.width - head, size.height / 2))
                }
            }
        } else {
            Canvas(Modifier.fillMaxSize()) { drawCircle(color, size.minDimension / 2 - 5.dp.toPx(), style = Stroke(2.dp.toPx())) }
        }
        Icon(painter = sign, contentDescription = null, modifier = Modifier.size(40.dp), tint = color)
    }
}
