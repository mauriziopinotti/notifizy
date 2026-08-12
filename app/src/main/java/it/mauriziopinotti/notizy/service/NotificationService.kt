package it.mauriziopinotti.notizy.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import it.mauriziopinotti.notizy.data.NotificationModel
import it.mauriziopinotti.notizy.data.NotificationRepository
import it.mauriziopinotti.notizy.widget.NotifizyWidget4x4
import it.mauriziopinotti.notizy.widget.NotifizyWidget4x2
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NotificationService : NotificationListenerService() {

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.Main + job)

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("NotificationService", "Listener connected")
        updateActiveNotifications()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        sbn?.let {
            if (shouldFilter(it)) return
            val notification = it.toModel()
            NotificationRepository.addNotification(notification)
            updateWidgets()
            Log.d("NotificationService", "Notification posted: ${it.packageName}")
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        sbn?.let {
            NotificationRepository.removeNotification(it.key)
            updateWidgets()
            Log.d("NotificationService", "Notification removed: ${it.packageName}")
        }
    }

    private fun updateWidgets() {
        scope.launch {
            NotifizyWidget4x4().updateAll(this@NotificationService)
            NotifizyWidget4x2().updateAll(this@NotificationService)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }

    private fun updateActiveNotifications() {
        val activeNotifications = try {
            activeNotifications
        } catch (_: Exception) {
            emptyArray<StatusBarNotification>()
        }
        
        val models = activeNotifications.asSequence()
            .filterNot { shouldFilter(it) }
            .map { it.toModel() }
            .toList()
        NotificationRepository.updateNotifications(models)
    }

    private fun shouldFilter(sbn: StatusBarNotification): Boolean {
        val notification = sbn.notification
        val extras = notification.extras

        // 1. Ignore notifications from the app itself
        if (sbn.packageName == packageName) return true

        // 2. Ignore group summaries
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return true

        // 3. Extract title and text to check if they are blank
        val title = extras.getString(Notification.EXTRA_TITLE)
        val text = extras.getCharSequence(Notification.EXTRA_TEXT) 
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_SUB_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT)

        // 4. Ignore notifications that have neither a title nor content
        if (title.isNullOrBlank() && text.isNullOrBlank()) return true

        // 5. Handle "Ongoing" notifications: media controls or system noise without user-facing text
        val isOngoing = (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0 || 
                        (notification.flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
        
        if (isOngoing) {
            // If it's ongoing, we require BOTH title and text to be meaningful 
            // to filter out media controls that might only have one of them or generic ones.
            // Adjust this logic if media controls ARE desired.
            if (title.isNullOrBlank() || text.isNullOrBlank()) return true
        }

        return false
    }

    private fun StatusBarNotification.toModel(): NotificationModel {
        val extras = notification.extras
        val title = extras.getString(Notification.EXTRA_TITLE)
        val text = (extras.getCharSequence(Notification.EXTRA_TEXT) 
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_SUB_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT))?.toString()
        
        val pm = packageManager
        var resolvedAppName: String? = null

        // Method 1: Get label from ApplicationInfo
        try {
            val ai = pm.getApplicationInfo(packageName, 0)
            resolvedAppName = pm.getApplicationLabel(ai).toString()
        } catch (e: Exception) {
            Log.e("NotificationService", "Error getting application info for $packageName", e)
        }

        // Method 2: Get label from PackageInfo (as fallback or secondary attempt)
        if (resolvedAppName == null || resolvedAppName == packageName) {
            try {
                val pi = pm.getPackageInfo(packageName, 0)
                resolvedAppName = pi.applicationInfo?.loadLabel(pm)?.toString()
            } catch (e: Exception) {
                Log.e("NotificationService", "Error getting package info for $packageName", e)
            }
        }

        // Method 3: Check notification extras for substitute name or title hints
        if (resolvedAppName == null || resolvedAppName == packageName) {
            val substituteName = extras.getCharSequence("android.substName")?.toString()
            if (!substituteName.isNullOrBlank()) {
                resolvedAppName = substituteName
            }
        }

        val appName = resolvedAppName ?: packageName

        return NotificationModel(
            key = key,
            id = id,
            packageName = packageName,
            appName = appName,
            title = title,
            text = text,
            postTime = postTime,
            contentIntent = notification.contentIntent
        )
    }
}
