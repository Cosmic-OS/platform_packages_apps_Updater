/*
 * SPDX-FileCopyrightText: Cosmic-OS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cosmic.updater.deviceinfo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.settingslib.spa.debug.UiModePreviews
import com.android.settingslib.spa.framework.theme.LocalSpaLook
import com.android.settingslib.spa.framework.theme.SettingsShape
import com.android.settingslib.spa.framework.theme.SettingsTheme
import com.cosmic.updater.R

/** The build that is installed: whose it is, which one, and how old. */
@Composable
fun UpdaterCard(
    buildVersion: String,
    codename: String,
    isOfficial: Boolean,
    androidVersion: String,
    buildDate: String,
    securityPatch: String,
    modifier: Modifier = Modifier,
) {
    val look = LocalSpaLook.current
    val colors = MaterialTheme.colorScheme
    val card = look?.card(above = false, below = false)
        ?: Modifier.clip(SettingsShape.CornerExtraLarge1).background(colors.surfaceBright)

    Column(modifier = modifier.fillMaxWidth().then(card).padding(horizontal = 16.dp, vertical = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.ic_comet),
                contentDescription = null,
                modifier = Modifier.width(24.dp).height(24.dp),
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.tint(colors.primary),
            )
            Text(
                text = stringResource(R.string.brand_name),
                modifier = Modifier.padding(start = 10.dp).weight(1f),
                color = colors.onSurface,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(if (isOfficial) R.string.build_official else R.string.build_unofficial),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isOfficial) colors.primary else colors.onSurface.copy(alpha = 0.1f))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                color = if (isOfficial) colors.onPrimary else colors.onSurface,
                style = MaterialTheme.typography.labelMedium,
            )
        }

        Row(modifier = Modifier.padding(top = 18.dp, bottom = 20.dp)) {
            Text(
                text = buildVersion,
                modifier = Modifier.alignByBaseline(),
                color = colors.onSurface,
                fontFamily = look?.titleFont,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 60.sp, lineHeight = 64.sp),
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = codename,
                modifier = Modifier.alignByBaseline(),
                // Not in the accent, as the planet behind the card often has that colour too.
                color = colors.onSurface.copy(alpha = 0.78f),
                fontFamily = look?.titleFont,
                style = MaterialTheme.typography.headlineMedium,
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Fact(stringResource(R.string.android_version), androidVersion)
            Fact(stringResource(R.string.build_date), buildDate)
            Fact(stringResource(R.string.security_update), securityPatch)
        }
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        // A planet may stand behind it, so it is hardly paler than the value.
        Text(text = label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.84f), style = MaterialTheme.typography.bodySmall)
        Text(text = value, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
    }
}

@UiModePreviews
@Composable
private fun UpdaterCardPreview() {
    SettingsTheme {
        UpdaterCard(
            buildVersion = "17.0",
            codename = "Halley",
            isOfficial = true,
            androidVersion = "17",
            buildDate = "Jan 1",
            securityPatch = "Dec 2026",
        )
    }
}
