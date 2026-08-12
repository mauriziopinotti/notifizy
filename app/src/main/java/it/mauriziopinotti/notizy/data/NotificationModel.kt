package it.mauriziopinotti.notizy.data

import android.app.PendingIntent
import android.graphics.Bitmap

data class NotificationModel(
    val key: String,
    val id: Int,
    val packageName: String,
    val appName: String,
    val title: String?,
    val text: String?,
    val postTime: Long,
    val icon: Bitmap? = null,
    val contentIntent: PendingIntent? = null
)
