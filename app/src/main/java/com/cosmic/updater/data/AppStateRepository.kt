/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cosmic.updater.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.cosmic.updater.deviceinfo.DeviceInfoUtils
import kotlin.time.Duration.Companion.seconds

private const val APP_STATE_DATASTORE_NAME = "app_state"

private val Context.appStatePreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = APP_STATE_DATASTORE_NAME,
    corruptionHandler = ReplaceFileCorruptionHandler {
        emptyPreferences()
    },
)

private object AppStatePreferencesKeys {
    val LAST_CHECKED_TIMESTAMP = longPreferencesKey("last_checked_timestamp")
    val MAINTAINERS = stringPreferencesKey("maintainers")
}

class AppStateRepository(context: Context) {
    private val appState = context.applicationContext.appStatePreferencesDataStore

    val lastCheckedTimestampFlow: Flow<Long> = appState.data.map { preferences ->
        preferences[AppStatePreferencesKeys.LAST_CHECKED_TIMESTAMP]
            ?: DeviceInfoUtils.buildDateTimestamp.seconds.inWholeMilliseconds
    }

    /** Who builds Cosmic-OS for this device, as it was published last. */
    val maintainersFlow: Flow<List<Maintainer>> = appState.data.map { preferences ->
        preferences[AppStatePreferencesKeys.MAINTAINERS].orEmpty().lines()
            .filter { '\t' in it }
            .map { Maintainer(name = it.substringBefore('\t'), github = it.substringAfter('\t')) }
    }

    suspend fun setMaintainers(maintainers: List<Maintainer>) {
        appState.edit { preferences ->
            preferences[AppStatePreferencesKeys.MAINTAINERS] =
                maintainers.joinToString("\n") { "${it.name}\t${it.github}" }
        }
    }

    suspend fun setLastCheckedTimestamp(timestamp: Long) {
        appState.edit { preferences ->
            preferences[AppStatePreferencesKeys.LAST_CHECKED_TIMESTAMP] = timestamp
        }
    }
}
