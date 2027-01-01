/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.cosmic.updater

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.framework.compose.LocalNavController
import com.android.settingslib.spa.framework.compose.NavControllerWrapper
import com.android.settingslib.spa.framework.theme.SettingsTheme
import com.android.settingslib.spa.widget.preference.Preference
import com.android.settingslib.spa.widget.preference.PreferenceModel
import com.android.settingslib.spa.widget.scaffold.SettingsScaffold
import com.android.settingslib.spa.widget.ui.Category
import com.cosmic.updater.controller.UpdaterController
import com.cosmic.updater.data.Maintainer
import com.cosmic.updater.data.Update
import com.cosmic.updater.data.UpdateStatus
import com.cosmic.updater.deviceinfo.DeviceInfoBanner
import com.cosmic.updater.deviceinfo.DeviceInfoUtils
import com.cosmic.updater.misc.Utils
import com.cosmic.updater.preferences.PreferencesActivity
import com.cosmic.updater.ui.tv.TvUpdatesScreen
import com.cosmic.updater.ui.tv.isTelevision
import com.cosmic.updater.updates.UpdateList
import com.cosmic.updater.updates.action.AlertDialogState
import com.cosmic.updater.updates.action.UpdateAction
import com.cosmic.updater.updates.action.UpdateActionDialog
import com.cosmic.updater.updates.action.UpdateActionHandler
import com.cosmic.updater.updates.state.UpdateItemState
import com.cosmic.updater.updates.state.UpdateItemStateMapper
import com.cosmic.updater.updatescheck.UpdatesCheck
import com.cosmic.updater.updatescheck.UpdatesCheckModel
import com.cosmic.updater.updatescheck.UpdatesCheckUiState
import com.cosmic.updater.updatescheck.rememberUpdatesCheckUiState

abstract class UpdatesScaffoldActivity : ComponentActivity() {
    private val viewModel by viewModels<UpdatesViewModel>()
    private var activeUpdaterController: UpdaterController? by mutableStateOf(null)
    private var controllerStateVersion: Int by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
    }

    protected fun setupCompose() {
        setContent {
            val navController = remember {
                object : NavControllerWrapper {
                    override fun navigate(route: String, popUpCurrent: Boolean) {}
                    override fun navigateBack() = finish()
                }
            }

            CompositionLocalProvider(LocalNavController provides navController) {
                SettingsTheme {
                    val uiState by viewModel.uiState.collectAsState()
                    UpdatesScaffoldContent(
                        uiState = uiState,
                        updaterController = activeUpdaterController,
                        controllerStateVersion = controllerStateVersion,
                        onRefreshClick = { onRefreshClick() },
                        onLocalUpdateClick = { onLocalUpdateClick() },
                        onPreferencesClick = {
                            startActivity(
                                Intent(
                                    this@UpdatesScaffoldActivity,
                                    PreferencesActivity::class.java,
                                )
                            )
                        },
                        onControllerStateChanged = { notifyControllerStateChanged() },
                    )
                }
            }
        }
    }

    protected fun setUpdaterController(controller: UpdaterController?) {
        activeUpdaterController = controller
        notifyControllerStateChanged()
    }

    protected fun notifyControllerStateChanged() {
        controllerStateVersion++
    }

    open fun onRefreshClick() {}
    open fun onLocalUpdateClick() {}
    open fun exportUpdate(update: Update) {}
}

@Composable
private fun UpdatesScaffoldContent(
    uiState: UpdatesViewModel.UiState,
    updaterController: UpdaterController?,
    controllerStateVersion: Int,
    onRefreshClick: () -> Unit,
    onLocalUpdateClick: () -> Unit,
    onPreferencesClick: () -> Unit,
    onControllerStateChanged: () -> Unit,
) {
    val title = getTitleForUpdateStatus(uiState.updates)

    val actionDialogState = remember { mutableStateOf<AlertDialogState?>(null) }

    if (isTelevision()) {
        val actionState = rememberUpdatesActionState(
            model = uiState.updatesCheckModel,
            updates = uiState.updates,
            updaterController = updaterController,
            controllerStateVersion = controllerStateVersion,
            showDialog = { actionDialogState.value = it },
            onControllerStateChanged = onControllerStateChanged,
        )
        TvUpdatesScreen(
            title = title,
            checkModel = uiState.updatesCheckModel,
            checkUiState = actionState.checkUiState,
            items = actionState.items,
            dialog = actionDialogState.value,
            onDismissDialog = { actionDialogState.value = null },
            onAction = actionState.onAction,
            onRefreshClick = onRefreshClick,
            onLocalUpdateClick = onLocalUpdateClick,
            onPreferencesClick = onPreferencesClick,
        )
        return
    }

    actionDialogState.value?.let { dialog ->
        UpdateActionDialog(
            dialog = dialog,
            onDismiss = { actionDialogState.value = null },
        )
    }

    SettingsScaffold(title = title) { paddingValues ->
        if (isWideScreen()) {
            WideUpdatesScaffold(
                paddingValues = paddingValues,
                updatesCheckModel = uiState.updatesCheckModel,
                updates = uiState.updates,
                maintainers = uiState.maintainers,
                updaterController = updaterController,
                controllerStateVersion = controllerStateVersion,
                showDialog = { actionDialogState.value = it },
                onControllerStateChanged = onControllerStateChanged,
                onRefreshClick = onRefreshClick,
                onLocalUpdateClick = onLocalUpdateClick,
                onPreferencesClick = onPreferencesClick,
            )
        } else {
            UpdatesScaffold(
                paddingValues = paddingValues,
                updatesCheckModel = uiState.updatesCheckModel,
                updates = uiState.updates,
                maintainers = uiState.maintainers,
                updaterController = updaterController,
                controllerStateVersion = controllerStateVersion,
                showDialog = { actionDialogState.value = it },
                onControllerStateChanged = onControllerStateChanged,
                onRefreshClick = onRefreshClick,
                onLocalUpdateClick = onLocalUpdateClick,
                onPreferencesClick = onPreferencesClick,
            )
        }
    }
}

@Composable
private fun WideUpdatesScaffold(
    paddingValues: PaddingValues,
    updatesCheckModel: UpdatesCheckModel,
    updates: List<Update>,
    maintainers: List<Maintainer>,
    updaterController: UpdaterController?,
    controllerStateVersion: Int,
    showDialog: (AlertDialogState) -> Unit,
    onControllerStateChanged: () -> Unit,
    onRefreshClick: () -> Unit,
    onLocalUpdateClick: () -> Unit,
    onPreferencesClick: () -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = paddingValues.calculateTopPadding(),
                start = paddingValues.calculateStartPadding(layoutDirection),
                end = paddingValues.calculateEndPadding(layoutDirection),
            )
    ) {
        UpdatesInformationPane(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = paddingValues.calculateBottomPadding()),
        )
        UpdatesActionPane(
            model = updatesCheckModel,
            updates = updates,
            maintainers = maintainers,
            updaterController = updaterController,
            controllerStateVersion = controllerStateVersion,
            showDialog = showDialog,
            onControllerStateChanged = onControllerStateChanged,
            onRefreshClick = onRefreshClick,
            onLocalUpdateClick = onLocalUpdateClick,
            onPreferencesClick = onPreferencesClick,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = paddingValues.calculateBottomPadding()),
        )
    }
}

@Composable
private fun UpdatesScaffold(
    paddingValues: PaddingValues,
    updatesCheckModel: UpdatesCheckModel,
    updates: List<Update>,
    maintainers: List<Maintainer>,
    updaterController: UpdaterController?,
    controllerStateVersion: Int,
    showDialog: (AlertDialogState) -> Unit,
    onControllerStateChanged: () -> Unit,
    onRefreshClick: () -> Unit,
    onLocalUpdateClick: () -> Unit,
    onPreferencesClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(paddingValues)
    ) {
        UpdatesInformationPane()
        UpdatesActionPane(
            model = updatesCheckModel,
            updates = updates,
            maintainers = maintainers,
            updaterController = updaterController,
            controllerStateVersion = controllerStateVersion,
            showDialog = showDialog,
            onControllerStateChanged = onControllerStateChanged,
            onRefreshClick = onRefreshClick,
            onLocalUpdateClick = onLocalUpdateClick,
            onPreferencesClick = onPreferencesClick,
        )
    }
}

@Composable
private fun UpdatesInformationPane(
    modifier: Modifier = Modifier,
) {
    DeviceInfoBanner(modifier = modifier)
}

@Composable
private fun UpdatesActionPane(
    model: UpdatesCheckModel,
    updates: List<Update>,
    maintainers: List<Maintainer>,
    updaterController: UpdaterController?,
    controllerStateVersion: Int,
    showDialog: (AlertDialogState) -> Unit,
    onControllerStateChanged: () -> Unit,
    onRefreshClick: () -> Unit,
    onLocalUpdateClick: () -> Unit,
    onPreferencesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actionState = rememberUpdatesActionState(
        model = model,
        updates = updates,
        updaterController = updaterController,
        controllerStateVersion = controllerStateVersion,
        showDialog = showDialog,
        onControllerStateChanged = onControllerStateChanged,
    )

    Column(modifier = modifier) {
        val isOfficial = DeviceInfoUtils.isOfficial
        if (isOfficial) {
            UpdatesCheck(
                model = model,
                uiState = actionState.checkUiState,
                onCheckClick = onRefreshClick,
            )
        } else {
            UnofficialNote()
        }
        UpdateList(
            items = actionState.items,
            isUpdatesCheckStatusVisible = !isOfficial || actionState.checkUiState.isStatusVisible,
            onAction = actionState.onAction,
        )
        UpdatesFooter(
            onLocalUpdateClick = onLocalUpdateClick,
            onPreferencesClick = onPreferencesClick,
        )
        if (isOfficial) AboutBuild(maintainers)
    }
}

/** Why an unofficial build doesn't look for updates. */
@Composable
private fun UnofficialNote() {
    Category {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.unofficial_title),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.unofficial_description),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** What an official build comes with: its changelog, and who to ask. */
@Composable
private fun AboutBuild(maintainers: List<Maintainer>) {
    val context = LocalContext.current
    Category {
        Preference(object : PreferenceModel {
            override val title = stringResource(R.string.show_changelog)
            override val onClick = { Utils.openChangelog(context, DeviceInfoUtils.buildName) }
        })
        maintainers.forEach { maintainer ->
            Preference(object : PreferenceModel {
                override val title = stringResource(R.string.maintainer)
                override val summary = { maintainer.name }
                override val onClick = { Utils.openLink(context, maintainer.url) }
            })
        }
        val issues = stringResource(R.string.report_issue_url)
        Preference(object : PreferenceModel {
            override val title = stringResource(R.string.report_issues)
            override val onClick = { Utils.openLink(context, issues) }
        })
    }
}

/** The update list's items and how to act on them, shared by the phone and TV layouts. */
private class UpdatesActionState(
    val items: List<UpdateItemState>,
    val checkUiState: UpdatesCheckUiState,
    val onAction: (UpdateAction, String) -> Unit,
)

@Composable
private fun rememberUpdatesActionState(
    model: UpdatesCheckModel,
    updates: List<Update>,
    updaterController: UpdaterController?,
    controllerStateVersion: Int,
    showDialog: (AlertDialogState) -> Unit,
    onControllerStateChanged: () -> Unit,
): UpdatesActionState {
    val context = LocalContext.current
    val activity = context as UpdatesScaffoldActivity
    val networkMonitor =
        remember { (context.applicationContext as UpdaterApplication).networkMonitor }
    val networkState by networkMonitor.networkState.collectAsState(
        initial = networkMonitor.currentNetworkState,
    )
    val userPreferencesRepository =
        remember { (context.applicationContext as UpdaterApplication).userPreferencesRepository }
    val streamUpdatesEnabled by userPreferencesRepository.streamUpdatesFlow.collectAsState(
        initial = true,
    )

    val updateItems = remember(
        updates,
        updaterController,
        networkState,
        streamUpdatesEnabled,
        controllerStateVersion,
    ) {
        val controller = updaterController ?: return@remember emptyList()
        val mapper = UpdateItemStateMapper(context, controller, streamUpdatesEnabled)
        updates.mapNotNull { update ->
            controller.getUpdate(update.downloadId)?.let {
                mapper.map(it, networkState)
            }
        }
    }

    val actionHandler = remember(updaterController) {
        updaterController?.let { controller ->
            UpdateActionHandler(
                activity = activity,
                updaterController = controller,
                exportUpdate = { update -> activity.exportUpdate(update) },
                showDialog = showDialog,
            )
        }
    }
    val updatesCheckUiState = rememberUpdatesCheckUiState(model.state)

    return UpdatesActionState(
        items = updateItems,
        checkUiState = updatesCheckUiState,
        onAction = { action, downloadId ->
            val controller = updaterController
            val update = controller?.getUpdate(downloadId)
            if (update != null) {
                actionHandler?.perform(action, update)
                onControllerStateChanged()
            }
        },
    )
}

@Composable
private fun isWideScreen(): Boolean {
    val minWideScreenWidth = 600.dp
    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize

    return with(density) { windowSize.width.toDp() >= minWideScreenWidth }
}

@Composable
private fun UpdatesFooter(
    onLocalUpdateClick: () -> Unit,
    onPreferencesClick: () -> Unit,
) {
    val localUpdateSummary = stringResource(R.string.local_update_import_summary)
    val preferencesSummary = stringResource(R.string.preferences_summary)

    Category {
        Preference(object : PreferenceModel {
            override val title = stringResource(R.string.local_update_import)
            override val summary = { localUpdateSummary }
            override val onClick = onLocalUpdateClick
        })
        Preference(object : PreferenceModel {
            override val title = stringResource(R.string.menu_preferences)
            override val summary = { preferencesSummary }
            override val onClick = onPreferencesClick
        })
    }
}

@Composable
private fun getTitleForUpdateStatus(updates: List<Update>): String = when {
    updates.any { it.status == UpdateStatus.UPDATED_NEED_REBOOT } ->
        stringResource(R.string.installing_update_finished)

    updates.any { it.status == UpdateStatus.INSTALLATION_FAILED } ->
        stringResource(R.string.installing_update_error)

    updates.any {
        it.status == UpdateStatus.INSTALLING ||
                it.status == UpdateStatus.INSTALLATION_SUSPENDED
    } -> stringResource(R.string.installing_update)

    else -> stringResource(R.string.display_name)
}
