package com.prepbuddy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.prepbuddy.app.BuildConfig
import com.prepbuddy.app.data.ThemeChoice
import com.prepbuddy.app.R
import com.prepbuddy.app.domain.StudyTree

private const val TopicRoute = "topic/{id}"
private const val DetailRoute = "subject/{id}"

@Composable
internal fun PrepBuddyShell(
    model: StudyViewModel, tasks: TaskViewModel,
    choice: ThemeChoice = ThemeChoice.SYSTEM, failed: Boolean = false,
    select: (ThemeChoice) -> Unit = {},
) {
    val today by model.today.collectAsStateWithLifecycle()
    val schedules by model.schedules.collectAsStateWithLifecycle()
    val taskNotice by tasks.notice.collectAsStateWithLifecycle()
    val sync by model.importState.collectAsStateWithLifecycle()
    val tree by model.tree.collectAsStateWithLifecycle()
    val notice by model.notice.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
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
        composable("settings") {
            TabPage(nav, "settings", snackbar) {
                SeedSettings(sync, { model.sync() }, { nav.popBackStack() }, choice, failed, select)
            }
        }
        composable(DetailRoute) { destination ->
            val id = destination.arguments?.getString("id")?.toLongOrNull()
            TabPage(nav, DetailRoute, snackbar) {
                StudyScreen(
                    tree, sync, id, model::edit, { model.sync() },
                    { topicId -> nav.navigate("topic/$topicId") { launchSingleTop = true } },
                    { nav.popBackStack() },
                )
            }
        }
        composable(TopicRoute) { destination ->
            val id = requireNotNull(destination.arguments?.getString("id")).toLong()
            Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { insets ->
                Box(Modifier.padding(insets)) {
                    today?.let { date -> TopicScreen(tree, id, date, model::notesFor, model::edit, schedules, model::enrol) {
                        nav.popBackStack()
                    } }
                }
            }
        }
        Tab.entries.forEach { tab ->
            composable(tab.route) {
                TabPage(nav, tab.route, snackbar) {
                    if (tab == Tab.Subjects) {
                        StudyScreen(
                            tree, sync, null, model::edit, { model.sync() },
                            { id -> nav.navigate("subject/$id") { launchSingleTop = true } },
                            {},
                        )
                    } else if (tab == Tab.Tasks) {
                        today?.let { TasksScreen(tasks, tree, it, snackbar) { id ->
                            nav.navigate("topic/$id") { launchSingleTop = true }
                        } }
                    } else if (tab == Tab.Revise) {
                        val history by model.history.collectAsStateWithLifecycle()
                        today?.let {
                            ReviseScreen(tree, schedules, history, it, model::review, subjects = {
                                nav.navigate(Tab.Subjects.route) {
                                    popUpTo(Tab.Home.route) { saveState = true }
                                    restoreState = true
                                }
                            }) { id ->
                                nav.navigate("topic/$id") { launchSingleTop = true }
                            }
                        }
                    } else {
                        Placeholder(tab, tree, sync)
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
        // Tasks owns a host above its pinned buttons so a notice never intercepts a second tap.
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
                                nav.navigate(tab.route) {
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
            if (route == Tab.Home.route) Row(
                Modifier.padding(horizontal = Space.large, vertical = Space.small),
                horizontalArrangement = Arrangement.spacedBy(Space.medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painterResource(R.drawable.ic_subjects),
                    contentDescription = null,
                    modifier = Modifier.background(colors.primary, MaterialTheme.shapes.small)
                        .padding(Space.small).size(22.dp),
                    tint = colors.onPrimary,
                )
                Text(
                    stringResource(R.string.app_name),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                OutlinedButton(onClick = { nav.navigate("settings") { launchSingleTop = true } }) {
                    Text("Settings")
                }
            }
            if (route == Tab.Timer.route) Box(Modifier.padding(horizontal = Space.page)) { ScreenBar("Timer") }
            content()
        }
    }
}

@Composable
private fun Placeholder(tab: Tab, tree: StudyTree?, sync: ImportState) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(Space.section),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Space.medium),
        ) {
            Icon(
                painterResource(tab.icon),
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.background(colors.primaryContainer, MaterialTheme.shapes.extraLarge)
                    .padding(Space.large).size(44.dp),
            )
            if (tab == Tab.Home) Text(
                stringResource(tab.label),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(R.string.placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
            if (tab == Tab.Home) {
                Text("Version " + BuildConfig.VERSION_NAME, style = MaterialTheme.typography.labelLarge)
                when {
                    sync == ImportState.FAILED -> Text("Import failed. Open Settings to retry.")
                    sync == ImportState.LOADING || tree == null -> Text("Loading study material…")
                    else -> {
                        Spacer(Modifier.height(Space.small))
                        ProgressSummary("Overall progress", tree.overall, tree.countLabel())
                    }
                }
            }
        }
    }
}
