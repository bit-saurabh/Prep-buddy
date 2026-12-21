package com.prepbuddy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.prepbuddy.app.domain.Countdown
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

internal class Wheels(val hours: LazyListState, val minutes: LazyListState, val seconds: LazyListState) {
    val duration by derivedStateOf {
        Countdown(hours.firstVisibleItemIndex, minutes.firstVisibleItemIndex, seconds.firstVisibleItemIndex)
    }
    val settled get() = !hours.isScrollInProgress && !minutes.isScrollInProgress && !seconds.isScrollInProgress
}

@Composable
internal fun rememberCountdown(total: Int): Wheels {
    val initial = Countdown.from(total)
    val h = rememberLazyListState(initial.hours)
    val m = rememberLazyListState(initial.minutes)
    val s = rememberLazyListState(initial.seconds)
    return remember(h, m, s) { Wheels(h, m, s) }
}

@Composable
internal fun CountdownPicker(wheels: Wheels) {
    val labels = listOf("Hours", "Minutes", "Seconds")
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        labels.forEach {
            Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
        }
    }
    val height = maxOf(Space.touch, with(LocalDensity.current) { 42.sp.toDp() })
    Box(contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxWidth().height(height)
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            listOf(wheels.hours, wheels.minutes, wheels.seconds).forEachIndexed { i, list ->
                val scope = rememberCoroutineScope()
                val limit = if (i == 0) 23 else 59
                fun select(index: Int) {
                    scope.launch { list.scrollToItem(index.coerceIn(0, limit)) }
                }
                BoxWithConstraints(Modifier.weight(1f)) {
                    val size = minOf(30f, maxWidth.value / (1.5f * LocalDensity.current.fontScale)).sp
                    // One row of padding at both ends centres even the first and last items.
                    LazyColumn(
                        state = list, flingBehavior = rememberSnapFlingBehavior(list),
                        contentPadding = PaddingValues(vertical = height),
                        modifier = Modifier.height(height * 3).clearAndSetSemantics {
                            val value = list.firstVisibleItemIndex
                            contentDescription = "${labels[i]}, $value"
                            progressBarRangeInfo = ProgressBarRangeInfo(value.toFloat(), 0f..limit.toFloat(), limit - 1)
                            setProgress { select(it.roundToInt()); true }
                            customActions = listOf(
                                CustomAccessibilityAction("Increase") { select(value + 1); value < limit },
                                CustomAccessibilityAction("Decrease") { select(value - 1); value > 0 },
                            )
                        },
                    ) {
                        items(limit + 1) { number ->
                            val selected by remember(list, number) {
                                derivedStateOf { list.firstVisibleItemIndex == number }
                            }
                            Box(Modifier.fillMaxWidth().height(height).clickable { select(number) },
                                contentAlignment = Alignment.Center) {
                                Text(number.toString().padStart(2, '0'), fontSize = size, maxLines = 1,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .7f))
                            }
                        }
                    }
                    if (i < 2) Text(":", Modifier.align(Alignment.CenterEnd), fontSize = size)
                }
            }
        }
    }
}
