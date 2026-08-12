package it.mauriziopinotti.notizy.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.glance.*
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import it.mauriziopinotti.notizy.data.NotificationModel
import it.mauriziopinotti.notizy.data.NotificationRepository

val ExpandedIdsKey = stringSetPreferencesKey("expanded_ids")
val NotificationIdKey = ActionParameters.Key<String>("notification_key")

abstract class NotifizyWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val size = LocalSize.current
            val isSmall = size.height < 200.dp
            val prefs = currentState<Preferences>()
            val expandedIds = prefs[ExpandedIdsKey] ?: emptySet()
            val notifications by NotificationRepository.notifications.collectAsState()

            NotifizyGlanceTheme {
                WidgetContent(notifications, isSmall, expandedIds)
            }
        }
    }

    @Composable
    private fun WidgetContent(
        notifications: List<NotificationModel>,
        isSmall: Boolean,
        expandedIds: Set<String>
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color.Transparent)
                .padding(8.dp)
        ) {
            Text(
                text = "Notifizy",
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier.padding(bottom = 8.dp)
            )

            if (notifications.isEmpty()) {
                Box(
                    modifier = GlanceModifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No active notifications",
                        style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 16.sp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = GlanceModifier.fillMaxSize()
                ) {
                    items(notifications) { notification ->
                        val isExpanded = expandedIds.contains(notification.id.toString() + notification.packageName)
                        NotificationItem(notification, isSmall, isExpanded)
                    }
                }
            }
        }
    }

    @Composable
    private fun NotificationItem(
        notification: NotificationModel,
        isSmall: Boolean,
        isExpanded: Boolean
    ) {
        val uniqueId = notification.key

        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .background(Color.Transparent)
                .padding(12.dp)
                .clickable(actionRunCallback<ToggleExpansionAction>(
                    actionParametersOf(NotificationIdKey to uniqueId)
                ))
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notification.appName,
                    style = TextStyle(
                        color = GlanceTheme.colors.secondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = GlanceModifier.defaultWeight(),
                    maxLines = 2
                )
                Text(
                    text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                        .format(java.util.Date(notification.postTime)),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                )
            }
            Text(
                text = notification.title ?: "No Title",
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier.fillMaxWidth(),
                maxLines = if (isExpanded) 10 else 2
            )

            if (isExpanded || !isSmall || (notification.text?.length ?: 0) < 50) {
                Text(
                    text = notification.text ?: "No Content",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 14.sp
                    ),
                    maxLines = if (isExpanded) 20 else if (isSmall) 1 else 3
                )
            }

            if (isExpanded) {
                Spacer(modifier = GlanceModifier.height(12.dp))
                Row(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                    Button(
                        text = "Open App",
                        onClick = actionRunCallback<LaunchNotificationAction>(
                            actionParametersOf(
                                NotificationIdKey to notification.key
                            )
                        )
                    )
                }
            }
        }
    }
}

class ToggleExpansionAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val uniqueId = parameters[NotificationIdKey] ?: return
        updateAppWidgetState(context, glanceId) { prefs ->
            val expandedIds = prefs[ExpandedIdsKey]?.toMutableSet() ?: mutableSetOf()
            if (expandedIds.contains(uniqueId)) {
                expandedIds.remove(uniqueId)
            } else {
                expandedIds.add(uniqueId)
            }
            prefs.toMutablePreferences().apply {
                this[ExpandedIdsKey] = expandedIds
            }
        }
        NotifizyWidget4x4().updateAll(context)
        NotifizyWidget4x2().updateAll(context)
    }
}

class LaunchNotificationAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val notificationKey = parameters[NotificationIdKey] ?: return

        val notification = NotificationRepository.notifications.value.find {
            it.key == notificationKey
        }

        try {
            notification?.contentIntent?.send()
        } catch (e: Exception) {
            android.util.Log.e("NotifizyWidget", "Failed to send content intent", e)
        }
    }
}
