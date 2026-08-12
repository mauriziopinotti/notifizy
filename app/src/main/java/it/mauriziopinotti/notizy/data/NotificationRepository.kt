package it.mauriziopinotti.notizy.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object NotificationRepository {
    private val _notifications = MutableStateFlow<List<NotificationModel>>(emptyList())
    val notifications: StateFlow<List<NotificationModel>> = _notifications.asStateFlow()

    fun updateNotifications(newList: List<NotificationModel>) {
        _notifications.value = newList
    }

    fun addNotification(notification: NotificationModel) {
        val currentList = _notifications.value.toMutableList()
        val index = currentList.indexOfFirst { it.key == notification.key }
        if (index != -1) {
            currentList.removeAt(index)
        }
        _notifications.value = listOf(notification) + currentList
    }

    fun removeNotification(key: String) {
        _notifications.value = _notifications.value.filterNot { it.key == key }
    }
}
