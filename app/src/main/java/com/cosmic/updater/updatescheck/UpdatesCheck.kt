/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cosmic.updater.updatescheck

import android.content.Context
import android.os.SystemClock
import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.framework.theme.LocalSpaLook
import com.android.settingslib.spa.framework.theme.SettingsDimension
import com.android.settingslib.spa.framework.theme.SettingsSpace
import com.cosmic.updater.R
import com.cosmic.updater.ui.StatusRing
import java.util.Date
import kotlinx.coroutines.delay

private const val MIN_CHECKING_DURATION_MILLIS = 2_000L

sealed interface UpdatesCheckState {
    data object Idle : UpdatesCheckState
    data object Checking : UpdatesCheckState
    data object NoInternet : UpdatesCheckState
    data object Error : UpdatesCheckState
}

data class UpdatesCheckModel(
    val state: UpdatesCheckState,
    val lastCheckedTimestamp: Long,
    val canCheckForUpdates: Boolean,
)

class UpdatesCheckUiState internal constructor(
    internal val displayedState: UpdatesCheckState,
) {
    val isStatusVisible = when (displayedState) {
        UpdatesCheckState.Idle -> false
        UpdatesCheckState.Checking,
        UpdatesCheckState.NoInternet,
        UpdatesCheckState.Error -> true
    }
}

@Composable
fun UpdatesCheck(
    model: UpdatesCheckModel,
    uiState: UpdatesCheckUiState,
    onCheckClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lastCheckedText = remember(model.lastCheckedTimestamp) {
        formatLastCheckedText(context, model.lastCheckedTimestamp)
    }

    val look = LocalSpaLook.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SettingsSpace.small1, vertical = SettingsSpace.small1),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SettingsDimension.itemPaddingVertical),
    ) {
        when (uiState.displayedState) {
            UpdatesCheckState.Idle -> Unit
            UpdatesCheckState.Checking -> StatusContent(
                painterResource(R.drawable.ic_comet),
                R.string.checking_for_updates,
                isBusy = true,
            )

            UpdatesCheckState.NoInternet -> StatusContent(
                rememberVectorPainter(Icons.Outlined.CloudOff),
                R.string.check_your_internet_connection,
            )

            UpdatesCheckState.Error -> StatusContent(
                rememberVectorPainter(Icons.Outlined.ErrorOutline),
                R.string.updates_check_failed,
            )
        }

        if (model.canCheckForUpdates && uiState.displayedState !is UpdatesCheckState.Checking) {
            CheckForUpdatesButton(onClick = onCheckClick)
        }

        Text(
            text = lastCheckedText,
            modifier = Modifier.fillMaxWidth(),
            color = look?.muted ?: MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CheckForUpdatesButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = LocalSpaLook.current
    TextButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(48.dp).then(look?.button() ?: Modifier),
        colors = ButtonDefaults.textButtonColors(
            containerColor = if (look == null) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Text(text = stringResource(R.string.check_for_updates), style = MaterialTheme.typography.titleSmall)
    }
}

/** Says how the check is going. */
@Composable
private fun StatusContent(
    sign: Painter,
    @StringRes textResId: Int,
    isBusy: Boolean = false,
) {
    val ink = LocalSpaLook.current?.ink ?: MaterialTheme.colorScheme.onSurface
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SettingsDimension.itemPaddingVertical),
    ) {
        StatusRing(sign, isBusy, color = if (isBusy) MaterialTheme.colorScheme.primary else ink)
        Text(
            text = stringResource(textResId),
            color = ink,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/**
 * Keeps the checking state visible long enough for the progress animation to be readable.
 */
@Composable
private fun rememberStateWithMinimumCheckingDuration(
    state: UpdatesCheckState,
): UpdatesCheckState {
    var displayedState by remember { mutableStateOf(state) }
    var checkingStartedAtMillis by remember { mutableLongStateOf(0L) }

    LaunchedEffect(state) {
        if (state == UpdatesCheckState.Checking) {
            checkingStartedAtMillis = SystemClock.elapsedRealtime()
            displayedState = state
            return@LaunchedEffect
        }

        if (displayedState == UpdatesCheckState.Checking) {
            val elapsed = SystemClock.elapsedRealtime() - checkingStartedAtMillis
            val remaining = MIN_CHECKING_DURATION_MILLIS - elapsed
            if (remaining > 0L) delay(remaining)
        }

        displayedState = state
    }

    return displayedState
}

@Composable
internal fun rememberUpdatesCheckUiState(
    state: UpdatesCheckState,
): UpdatesCheckUiState {
    val displayedState = rememberStateWithMinimumCheckingDuration(state)
    return remember(displayedState) { UpdatesCheckUiState(displayedState) }
}

/**
 * Formats the last checked time.
 *
 * Today's checks show only the time. Older checks show both date and time.
 */
internal fun formatLastCheckedText(
    context: Context,
    timestampMillis: Long,
): String {
    val time = DateFormat.getTimeFormat(context).format(Date(timestampMillis))

    if (DateUtils.isToday(timestampMillis)) {
        return context.getString(R.string.header_last_updates_check_time, time)
    }

    val date = DateUtils.formatDateTime(
        context,
        timestampMillis,
        DateUtils.FORMAT_SHOW_DATE or
                DateUtils.FORMAT_ABBREV_MONTH or
                DateUtils.FORMAT_NO_YEAR,
    )

    return context.getString(R.string.header_last_updates_check, date, time)
}
