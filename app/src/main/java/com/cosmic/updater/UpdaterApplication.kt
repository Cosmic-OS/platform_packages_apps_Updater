/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cosmic.updater

import android.app.Application
import androidx.compose.runtime.Composable
import app.cosmic.pages.CosmicPages
import app.cosmic.pages.PageBook
import com.android.settingslib.spa.framework.common.SettingsPageProviderRepository
import com.android.settingslib.spa.framework.common.SpaEnvironment
import com.android.settingslib.spa.framework.common.SpaEnvironmentFactory
import com.android.settingslib.spa.framework.theme.SpaLook
import kotlinx.coroutines.MainScope
import com.cosmic.updater.data.AppStateRepository
import com.cosmic.updater.data.UpdatesRepository
import com.cosmic.updater.data.UserPreferencesRepository
import com.cosmic.updater.data.source.local.UpdatesDatabase
import com.cosmic.updater.data.source.local.UpdatesLocalDataSource
import com.cosmic.updater.data.source.network.UpdatesNetworkDataSource
import com.cosmic.updater.notifications.NotificationHelper
import com.cosmic.updater.ui.pageLook
import com.cosmic.updater.util.BatteryMonitor
import com.cosmic.updater.util.NetworkMonitor

class UpdaterApplication : Application() {
    private val coroutineScope = MainScope()
    private val database by lazy { UpdatesDatabase.getInstance(applicationContext) }
    private val networkDataSource by lazy { UpdatesNetworkDataSource(applicationContext) }
    private val localDataSource by lazy { UpdatesLocalDataSource(database.updateDao()) }

    val batteryMonitor by lazy {
        BatteryMonitor(applicationContext, coroutineScope, userPreferencesRepository)
    }
    val networkMonitor by lazy { NetworkMonitor(applicationContext, coroutineScope) }
    val notificationHelper by lazy { NotificationHelper(applicationContext) }
    val appStateRepository by lazy { AppStateRepository(applicationContext) }
    val userPreferencesRepository by lazy { UserPreferencesRepository(applicationContext) }
    val updatesRepository by lazy {
        UpdatesRepository(
            networkMonitor = networkMonitor,
            notificationHelper = notificationHelper,
            networkDataSource = networkDataSource,
            localDataSource = localDataSource,
            appStateRepository = appStateRepository,
        )
    }

    override fun onCreate() {
        super.onCreate()
        CosmicPages.install(this, object : PageBook {})
        notificationHelper.setUpNotificationChannels()
        SpaEnvironmentFactory.reset(object : SpaEnvironment(applicationContext) {
            override val pageProviderRepository = lazy {
                SettingsPageProviderRepository(emptyList())
            }

            override val isSpaExpressiveEnabled = true

            @Composable
            override fun look(): SpaLook? = pageLook()
        })
    }
}
