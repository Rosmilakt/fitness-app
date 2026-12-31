package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.DateUtils
import com.example.ui.components.ConfirmClearAllDialog
import com.example.ui.components.EditGoalDialog
import com.example.ui.components.LogActivityBottomSheet
import com.example.ui.theme.CampusBackground
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenSecondary
import com.example.ui.theme.LimeAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFitApp(
    viewModel: CampusFitViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showLogSheet by rememberSaveable { mutableStateOf(false) }
    var showGoalDialog by rememberSaveable { mutableStateOf(false) }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }

    // Refresh local calendar day whenever the app resumes.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDateIfNeeded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Schedule date refresh automatically right after local midnight.
    LaunchedEffect(uiState.todayDateKey) {
        while (isActive) {
            val waitMillis = DateUtils.millisUntilNextMidnight(System.currentTimeMillis())
            delay(waitMillis)
            if (viewModel.refreshDateIfNeeded()) {
                break
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CampusBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepGreen,
                    )
                },
                actions = {
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("clear_all_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = stringResource(R.string.cd_clear_all),
                            tint = DeepGreenSecondary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CampusBackground,
                    titleContentColor = DeepGreen,
                ),
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = DeepGreen,
                    contentColor = CampusSurface,
                    actionColor = LimeAccent,
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = CampusSurface,
                contentColor = DeepGreen,
                tonalElevation = 0.dp,
            ) {
                NavigationBarItem(
                    selected = uiState.activeTab == CampusFitTab.TODAY,
                    onClick = { viewModel.selectTab(CampusFitTab.TODAY) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.activeTab == CampusFitTab.TODAY) {
                                Icons.Rounded.Today
                            } else {
                                Icons.Outlined.Today
                            },
                            contentDescription = null,
                        )
                    },
                    label = { Text(stringResource(R.string.nav_today)) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepGreen,
                        selectedTextColor = DeepGreen,
                        indicatorColor = LimeAccent,
                        unselectedIconColor = DeepGreenSecondary,
                        unselectedTextColor = DeepGreenSecondary,
                    ),
                    modifier = Modifier.testTag("nav_tab_today"),
                )
                NavigationBarItem(
                    selected = uiState.activeTab == CampusFitTab.WEEK,
                    onClick = { viewModel.selectTab(CampusFitTab.WEEK) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.activeTab == CampusFitTab.WEEK) {
                                Icons.Rounded.BarChart
                            } else {
                                Icons.Outlined.BarChart
                            },
                            contentDescription = null,
                        )
                    },
                    label = { Text(stringResource(R.string.nav_week)) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DeepGreen,
                        selectedTextColor = DeepGreen,
                        indicatorColor = LimeAccent,
                        unselectedIconColor = DeepGreenSecondary,
                        unselectedTextColor = DeepGreenSecondary,
                    ),
                    modifier = Modifier.testTag("nav_tab_week"),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (uiState.activeTab) {
                CampusFitTab.TODAY -> TodayScreen(
                    uiState = uiState,
                    onOpenLogSheet = { showLogSheet = true },
                    onOpenGoalDialog = { showGoalDialog = true },
                    onAddWater = { viewModel.addWater() },
                    onUndoWater = { viewModel.undoLastWaterToday() },
                    onDeleteActivity = { entry ->
                        val removed = viewModel.deleteActivity(entry.id)
                        if (removed != null) {
                            val typeName = context.getString(removed.type.labelRes)
                            val message = context.getString(
                                R.string.snackbar_entry_deleted_format,
                                typeName,
                                removed.minutes,
                            )
                            val undoLabel = context.getString(R.string.action_undo)
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = snackbarHostState.showSnackbar(
                                    message = message,
                                    actionLabel = undoLabel,
                                    withDismissAction = true,
                                    duration = SnackbarDuration.Long,
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.undoDeleteActivity()
                                } else {
                                    viewModel.clearLastDeletedActivity()
                                }
                            }
                        }
                    },
                )
                CampusFitTab.WEEK -> WeekScreen(
                    uiState = uiState,
                    onSelectDay = { dateKey -> viewModel.selectWeekDay(dateKey) },
                )
            }
        }
    }

    if (showLogSheet) {
        LogActivityBottomSheet(
            onDismiss = { showLogSheet = false },
            onSave = { type, rawMinutes -> viewModel.logActivity(type, rawMinutes) },
        )
    }

    if (showGoalDialog) {
        EditGoalDialog(
            currentGoalMinutes = uiState.dailyGoalMinutes,
            onDismiss = { showGoalDialog = false },
            onSave = { rawGoal -> viewModel.updateDailyGoal(rawGoal) },
        )
    }

    if (showClearDialog) {
        ConfirmClearAllDialog(
            onDismiss = { showClearDialog = false },
            onConfirmClear = {
                viewModel.clearAllData()
                val clearedMsg = context.getString(R.string.snackbar_cleared)
                coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = clearedMsg,
                        duration = SnackbarDuration.Short,
                    )
                }
            },
        )
    }
}
