package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun FloatingActionList(
    tag: String, snack: SnackbarHostState, top: Dp = 0.dp,
    actions: @Composable () -> Unit, content: LazyListScope.() -> Unit,
) {
    var heightPx by remember { mutableIntStateOf(0) }
    // The detail actions can wrap onto a second line. Measure the controls, excluding the snackbar.
    val controls = with(LocalDensity.current) { heightPx.toDp() }.coerceAtLeast(Space.touch)
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().testTag(tag),
            contentPadding = PaddingValues(start = Space.page, end = Space.page, top = top,
                bottom = controls + Space.medium + Space.medium),
            verticalArrangement = Arrangement.spacedBy(Space.medium),
            content = content,
        )
        Column(Modifier.align(Alignment.BottomEnd).padding(bottom = Space.medium)) {
            SnackbarHost(snack)
            FlowRow(
                Modifier.fillMaxWidth().padding(horizontal = Space.page).onSizeChanged { heightPx = it.height },
                horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(Space.tiny),
            ) { actions() }
        }
    }
}
