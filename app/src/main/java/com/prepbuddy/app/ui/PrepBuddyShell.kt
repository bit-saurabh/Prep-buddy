package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.prepbuddy.app.domain.TaskView

private const val TopicRoute = "topic/{id}"
private const val DetailRoute = "subject/{id}"

@Composable
internal fun PrepBuddyShell(
    model: StudyViewModel, tasks: TaskViewModel,
    settings: SettingsViewModel,
    timer: TimerViewModel,
    sessions: SessionViewModel,
) {
    val today by model.today.collectAsStateWithLifecycle()
    val schedules by model.schedules.collectAsStateWithLifecycle()
    val taskNotice by tasks.notice.collectAsStateWithLifecycle()
    val sync by model.importState.collectAsStateWithLifecycle()
    val tree by model.tree.collectAsStateWithLifecycle()
    val notice by model.notice.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val target by settings.destination.collectAsStateWithLifecycle()
    LaunchedEffect(target) {
        val (kind, node) = target ?: return@LaunchedEffect
        val route = when (kind) {
            "HOME" -> Tab.Home.route
            "REVISION" -> Tab.Revise.route
            "STREAK" -> "streak"
            else -> {
                sessions.timerPane.value = 0
                if (kind == "STUDY") timer.openAlarm(node)
                Tab.Timer.route
            }
        }
        nav.navigate(route) { popUpTo(Tab.Home.route); launchSingleTop = true }
        settings.destination.value = null
    }
    val openTopic: (Long) -> Unit = { id ->
        settings.rememberTopic(id)
        nav.navigate("topic/$id") { launchSingleTop = true }
    }
    LaunchedEffect(notice, taskNotice) {
        val item = taskNotice ?: notice ?: return@LaunchedEffect
        val result = snackbar.showSnackbar(
            message = item.message,
            actionLabel = if (item.undo != null) "Undo" else null,
            withDismissAction = true,
            duration = SnackbarDuration.Long,
        )
        if (item === taskNotice) tasks.dismiss(item, result == SnackbarResult.ActionPerformed)
        else model.dismiss(item, result == SnackbarResult.ActionPerformed)
    }

    // Each destination owns its insets. Opening a full-screen reader must not resize
    // the outgoing tree before Navigation saves its LazyColumn position.
    NavHost(navController = nav, startDestination = Tab.Home.route) {
        composable("reliability") {
            Scaffold { padding -> Box(Modifier.padding(padding)) { ReliabilityScreen(settings) { nav.popBackStack() } } }
        }
        composable("reminders") {
            Scaffold { padding -> Box(Modifier.padding(padding)) { RemindersScreen(settings, tree) { nav.popBackStack() } } }
        }
        composable("backup") {
            val backup = androidx.lifecycle.viewmodel.compose.viewModel<BackupViewModel> {
                BackupViewModel(settings.backup)
            }
            Scaffold { padding ->
                Box(Modifier.padding(padding)) {
                    BackupScreen(backup, after = {
                        timer.resetSelection()
                        sessions.filter(null)
                        sessions.cancel()
                    }) { nav.popBackStack() }
                }
            }
        }
        composable("stats") {
            Scaffold { padding -> Box(Modifier.padding(padding)) { StatsScreen(sessions) { nav.popBackStack() } } }
        }
        composable("streak") {
            Scaffold { padding -> Box(Modifier.padding(padding)) { StreakScreen(settings) { nav.popBackStack() } } }
        }
        composable("diagnostics") {
            DiagnosticsScreen(settings) { nav.popBackStack() }
        }
        composable("settings") {
            TabPage(nav, "settings", snackbar) {
                val choice by settings.choice.collectAsStateWithLifecycle()
                val failed by settings.failed.collectAsStateWithLifecycle()
                val autoEnrol by settings.autoEnrol.collectAsStateWithLifecycle()
                SettingsScreen(sync, { model.sync() }, { nav.popBackStack() }, choice, failed,
                    settings::select, autoEnrol, settings::setAutoEnrol, {
                        TargetSettings(settings)
                        OutlinedButton(onClick = { nav.navigate("backup") }) { Text("Backup") }
                        OutlinedButton(onClick = { nav.navigate("reminders") }) { Text("Reminders") }
                        OutlinedButton(onClick = { nav.navigate("reliability") }) { Text("Make reminders reliable") }
                    }) {
                    nav.navigate("diagnostics") { launchSingleTop = true }
                }
            }
        }
        composable(DetailRoute) { destination ->
            val id = destination.arguments?.getString("id")?.toLongOrNull()
            TabPage(nav, DetailRoute, snackbar) {
                StudyScreen(
                    tree, sync, id, model::edit, { model.sync() },
                    openTopic,
                    { nav.popBackStack() },
                )
            }
        }
        composable(TopicRoute) { destination ->
            val id = requireNotNull(destination.arguments?.getString("id")).toLong()
            Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { insets ->
                Box(Modifier.padding(insets)) {
                    today?.let { date ->
                        TopicScreen(tree, id, date, model::notesFor, model::edit, model::markReading,
                            schedules, model::enrol, study = {
                                timer.assign(id)
                                sessions.timerPane.value = 0
                                nav.popBackStack()
                                if (nav.currentDestination?.route == DetailRoute) nav.popBackStack()
                                nav.navigate(Tab.Timer.route) {
                                    popUpTo(Tab.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }, back = { nav.popBackStack() })
                    }
                }
            }
        }
        Tab.entries.forEach { tab ->
            composable(tab.route) { destination ->
                TabPage(nav, tab.route, snackbar) {
                    when (tab) {
                        Tab.Home -> {
                            val lastTopic by settings.lastTopic.collectAsStateWithLifecycle()
                            HomeScreen(tree, sync, today, schedules, tasks, lastTopic,
                                settings = { nav.navigate("settings") { launchSingleTop = true } },
                                subjects = { nav.navigate(Tab.Subjects.route) { restoreState = true } },
                                revise = {
                                    nav.clearBackStack(Tab.Revise.route)
                                    nav.navigate(Tab.Revise.route)
                                },
                                showTasks = { view ->
                                    // Explicit shortcuts override a saved pane and priority filter.
                                    nav.clearBackStack(Tab.Tasks.route)
                                    nav.navigate(Tab.Tasks.route)
                                    nav.currentBackStackEntry?.savedStateHandle?.set("initialView", view)
                                },
                                notes = openTopic,
                                highlights = {
                                    val days by settings.overview.collectAsStateWithLifecycle()
                                    GoalControls(settings, home = true)
                                    StreakCard(days?.streak?.current ?: 0) { nav.navigate("streak") }
                                    OutlinedButton(onClick = { nav.navigate("stats") }, modifier = Modifier.fillMaxWidth()) {
                                        Text("Stats")
                                    }
                                    Button(modifier = Modifier.fillMaxWidth(), onClick = {
                                        timer.useLastSubject()
                                        sessions.timerPane.value = 0
                                        nav.navigate(Tab.Timer.route) { restoreState = true; launchSingleTop = true }
                                    }) { Text("Start studying") }
                                },
                            )
                        }
                        Tab.Subjects -> StudyScreen(
                            tree, sync, null, model::edit, { model.sync() },
                            { id -> nav.navigate("subject/$id") { launchSingleTop = true } }, {},
                        )
                        Tab.Tasks -> today?.let {
                            val initial = destination.savedStateHandle.get<TaskView>("initialView") ?: TaskView.ALL
                            TasksScreen(tasks, tree, it, snackbar, initial, openTopic)
                        }
                        Tab.Revise -> {
                            val history by model.history.collectAsStateWithLifecycle()
                            today?.let {
                                ReviseScreen(tree, schedules, history, it, model::review, subjects = {
                                    nav.navigate(Tab.Subjects.route) {
                                        popUpTo(Tab.Home.route) { saveState = true }
                                        restoreState = true
                                    }
                                }, open = openTopic)
                            }
                        }
                        Tab.Timer -> TimerTab(timer, sessions, tree, settings) { nav.navigate("reminders") }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabPage(
    nav: NavHostController,
    route: String,
    snackbar: SnackbarHostState,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    // At large font scales use accessible icon labels rather than splitting words across tabs.
    val large = LocalDensity.current.fontScale > 1.3f
    Scaffold(
        // Tasks owns a host above its floating buttons so a notice never intercepts a second tap.
        snackbarHost = { if (route != Tab.Tasks.route) SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar(containerColor = colors.surface) {
                Tab.entries.forEach { tab ->
                    val selected = route == tab.route || (route == DetailRoute && tab == Tab.Subjects)
                    NavigationBarItem(
                        modifier = Modifier.testTag("tab-${tab.name}"),
                        selected = selected,
                        onClick = {
                            if (route != tab.route) {
                                if (route == DetailRoute || route == "settings") nav.popBackStack()
                                if (tab == Tab.Home) {
                                    nav.popBackStack(Tab.Home.route, inclusive = false, saveState = true)
                                } else nav.navigate(tab.route) {
                                    popUpTo(Tab.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(painterResource(tab.icon), if (large) stringResource(tab.label) else null) },
                        label = if (large) null else ({ Text(stringResource(tab.label)) }),
                    )
                }
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            content()
        }
    }
}
