/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cosmic.updater.deviceinfo

import android.icu.text.DateFormat
import android.icu.util.TimeZone
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.android.settingslib.spa.framework.theme.SettingsDimension
import com.android.settingslib.spa.framework.theme.SettingsSpace
import com.cosmic.updater.deviceinfo.actions.DeviceInfoTvAction
import com.cosmic.updater.ui.tv.isTelevision
import com.cosmic.updater.util.StringUtil
import java.util.Date

@Composable
fun DeviceInfoBanner(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val locale = remember(context, configuration.locales) { StringUtil.getCurrentLocale(context) }
    val buildDate = remember(locale) {
        DateFormat.getInstanceForSkeleton("MMMd", locale)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date(DeviceInfoUtils.buildDateTimestamp * 1000L))
    }
    val securityPatch = remember(locale) {
        StringUtil.formatSecurityPatch(context, DeviceInfoUtils.buildSecurityPatch)
    }
    val isTv = isTelevision()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                // On TV the card lines up with the page title instead
                if (isTv) {
                    PaddingValues(vertical = SettingsDimension.itemPaddingVertical)
                } else {
                    PaddingValues(horizontal = SettingsSpace.small1, vertical = SettingsSpace.extraSmall4)
                }
            )
    ) {
        UpdaterCard(
            buildVersion = DeviceInfoUtils.buildVersion,
            codename = DeviceInfoUtils.codename,
            isOfficial = DeviceInfoUtils.isOfficial,
            androidVersion = DeviceInfoUtils.androidVersion,
            buildDate = buildDate,
            securityPatch = securityPatch,
        )

        if (isTv) DeviceInfoTvAction()
    }
}
