/*
 * SPDX-FileCopyrightText: Cosmic-OS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cosmic.updater.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.cosmic.glass.GlassKind
import app.cosmic.glass.LocalBackdrop
import app.cosmic.glass.glass
import app.cosmic.pages.CosmicPages
import app.cosmic.pages.PageLook
import app.cosmic.pages.SkyView
import app.cosmic.pages.systemGlass
import app.cosmic.world.PhoneTheme
import com.android.settingslib.spa.framework.theme.SpaLook

/** How the pages of the updater wear the theme: on its sky, with their groups on glass. */
private class PageOfGlass(private val sky: SkyView, private val theme: PhoneTheme, private val tint: Color) : SpaLook {
    override val ink = theme.ink
    override val muted = theme.muted
    override val titleFont = theme.face.family

    @Composable
    override fun Surround(content: @Composable () -> Unit) = CompositionLocalProvider(LocalBackdrop provides sky.backdrop, content = content)

    @Composable
    override fun Titled(title: String) = Unit

    @Composable
    override fun card(above: Boolean, below: Boolean): Modifier =
        Modifier.glass(PageLook.CORNER, tint, thickness = theme.glass, plain = tint, above = if (above) BEYOND else 0.dp, below = if (below) BEYOND else 0.dp)

    @Composable
    override fun button(): Modifier = Modifier.glass(24.dp, tint, GlassKind.CHIP, theme.glass, plain = tint)

    override fun pane(corner: Dp): Modifier = Modifier.systemGlass(corner)

    private companion object {
        /** Far enough for the corners of a pane to be out of sight. */
        val BEYOND = 60.dp
    }
}

/** The look of the page this is part of, or null where there is no sky. */
@Composable
fun pageLook(): SpaLook? {
    val activity = LocalActivity.current ?: return null
    val dresser = CosmicPages.of(activity) ?: return null
    val theme = dresser.theme
    return PageOfGlass(dresser.sky, theme, PageLook.tint(activity, theme))
}
