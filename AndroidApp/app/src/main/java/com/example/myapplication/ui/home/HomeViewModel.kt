package com.example.myapplication.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.data.NotificationRepository
import com.example.myapplication.model.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import com.example.myapplication.DigitalisApplication

class HomeViewModel (
    private val notificationRepository: NotificationRepository,
    private val username: String
) : ViewModel() {
    private val _isSyncing = MutableStateFlow(false)
    private val notificationsFlow = notificationRepository.getAllNotificationsByName(username)//TODO usrename einfüge

    val uiState: StateFlow<HomeScreenUiState> =
        combine(notificationsFlow, _isSyncing) { notifications, syncing ->
            HomeScreenUiState(
                notifications = notifications,
                isSyncing = syncing
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = HomeScreenUiState()
        )
    companion object {
        private const val TIMEOUT_MILLIS = 5_000L

        val Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as DigitalisApplication
                val notificationRepository = application.container.notificationRepository
                val username = "user"
                HomeViewModel(notificationRepository, username)
            }
        }
    }
}

data class HomeScreenUiState(
    val notifications: List<Notification> = emptyList(),
    val isSyncing: Boolean = false
)