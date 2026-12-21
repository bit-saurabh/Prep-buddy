package com.prepbuddy.app.platform

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.*
import androidx.compose.ui.unit.*
import androidx.glance.*
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.color.ColorProvider
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import com.prepbuddy.app.MainActivity
import com.prepbuddy.app.data.ThemeChoice
import com.prepbuddy.app.domain.*
import com.prepbuddy.app.ui.darkPalette
import com.prepbuddy.app.ui.lightPalette

class StudyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StudyWidget()
}

private val request = ActionParameters.Key<String>("action")
private val generation = ActionParameters.Key<Long>("generation")

class StudyWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val action = WidgetAction.entries.find { it.name == parameters[request] } ?: return
        context.widgetUpdates.tap(action, parameters[generation] ?: return)
    }
}

class StudyWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(DpSize(165.dp, 180.dp), DpSize(300.dp, 180.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val updates = context.widgetUpdates
        updates.periodic()
        val initial = updates.read()
        provideContent {
            val latest by updates.snapshots.collectAsState(initial)
            StudyCard(latest.first, latest.second)
        }
    }
}

@Composable
private fun StudyCard(data: WidgetSnapshot, choice: ThemeChoice) {
    val context = LocalContext.current
    val wide = LocalSize.current.width >= 300.dp
    fun color(select: (androidx.compose.material3.ColorScheme) -> androidx.compose.ui.graphics.Color) = when (choice) {
        ThemeChoice.LIGHT -> ColorProvider(select(lightPalette))
        ThemeChoice.DARK -> ColorProvider(select(darkPalette))
        ThemeChoice.SYSTEM -> ColorProvider(select(lightPalette), select(darkPalette))
    }
    fun open(route: String) = actionStartActivity(Intent(context, MainActivity::class.java)
        .setAction("com.prepbuddy.app.WIDGET.$route")
        .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        .putExtra("destination", route))

    val action = if (data.action == WidgetAction.REVIEW) open("TIMER") else
        actionRunCallback<StudyWidgetAction>(actionParametersOf(request to data.action.name, generation to data.generation))
    val label = when (data.action) {
        WidgetAction.START -> "Start"
        WidgetAction.STOP -> "Stop"
        WidgetAction.REVIEW -> "Open timer"
    }
    val heading = when (data.action) {
        WidgetAction.STOP -> "Running"
        WidgetAction.REVIEW -> "Review timer"
        else -> "Prep Buddy"
    }
    val text = TextStyle(color = color { it.onSurface }, fontSize = 14.sp)
    val highlight = TextStyle(color = color { it.primary }, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    Column(GlanceModifier.fillMaxSize().appWidgetBackground().background(color { it.surface })
        .cornerRadius(20.dp).clickable(open("HOME")).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (wide) {
            Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(heading, GlanceModifier.defaultWeight(), style = highlight)
                Text("Streak · ${data.streak}", style = text)
            }
            Spacer(GlanceModifier.height(8.dp))
            Row(GlanceModifier.fillMaxWidth()) {
                Column(GlanceModifier.defaultWeight()) {
                    Text("Today", style = text)
                    Text("${data.today} min", style = highlight)
                }
                Column(GlanceModifier.defaultWeight()) {
                    Text("This week", style = text)
                    Text("${data.week} min", style = highlight)
                }
            }
        } else {
            Text(heading, style = highlight)
            Text("Streak · ${data.streak}", style = text)
            Text("Today · ${data.today} min", style = text)
            Text("Week · ${data.week} min", style = text)
        }
        Spacer(GlanceModifier.height(8.dp))
        Box(GlanceModifier.fillMaxWidth().height(48.dp).background(color { it.primary })
            .cornerRadius(16.dp).clickable(action), contentAlignment = Alignment.Center) {
            Text(label, style = TextStyle(color = color { it.onPrimary }, fontSize = 16.sp, fontWeight = FontWeight.Bold))
        }
    }
}
