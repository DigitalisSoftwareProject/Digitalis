package com.example.myapplication.data

import android.util.Log
import kotlinx.coroutines.flow.Flow

import com.example.myapplication.model.Form
import com.example.myapplication.model.Notification
import com.example.myapplication.network.api.FormService
import com.example.myapplication.network.api.NotificationService
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

interface NotificationRepository {
    fun getAllForms(): Flow<List<Form>>
    fun getFormByName(name: String): Flow<Form?>
}


//Repository in dem die DatenObjecte gespeichert werden
class DefaultNotificationRepository(
    private val NotificationService: NotificationService
) : NotificationRepository {

    companion object {
        private const val TAG = "DefaultNotificationRepository"
    }

    override fun getAllNotificationsByName(username: String): Flow<List<Notification>?> = flow {
        try {
            Log.d(DefaultNotificationRepository.Companion.TAG, "Fetching all Notifiactions with name: $username")
            val notifications = NotificationService.getAllNotificationsByName(username)
            Log.d(DefaultNotificationRepository.Companion.TAG, "Fetched ${notifications.size} notifications.")
            emit(notifications)
        } catch (e: Exception) {
            Log.e(DefaultNotificationRepository.Companion.TAG, "Error fetching Notifications: ${e.message}",e)
            emit(null)
        }
    }
}

class EmptyNotificationRepository : NotificationRepository {
    override fun getAllNotificatinsByName(username: String) = flowOf(emptyList<Notification>())
}