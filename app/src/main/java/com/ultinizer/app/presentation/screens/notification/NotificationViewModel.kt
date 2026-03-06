package com.ultinizer.app.presentation.screens.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultinizer.app.domain.model.AppNotification
import com.ultinizer.app.domain.usecase.notification.GetNotificationsUseCase
import com.ultinizer.app.domain.usecase.notification.MarkAllNotificationsReadUseCase
import com.ultinizer.app.domain.usecase.notification.MarkNotificationReadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationUiState(
    val notifications: List<AppNotification> = emptyList(),
    val isLoading: Boolean = false,
)

sealed interface NotificationEvent {
    data class NavigateToTask(val taskId: String) : NotificationEvent
}

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val markNotificationReadUseCase: MarkNotificationReadUseCase,
    private val markAllNotificationsReadUseCase: MarkAllNotificationsReadUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationUiState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<NotificationEvent>()
    val events = _events.asSharedFlow()

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            getNotificationsUseCase(limit = 50)
                .onSuccess { result ->
                    _state.value = _state.value.copy(
                        notifications = result.notifications,
                        isLoading = false,
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(isLoading = false)
                }
        }
    }

    fun onNotificationClick(notification: AppNotification) {
        viewModelScope.launch {
            if (!notification.isRead) {
                markNotificationReadUseCase(notification.id)
            }
            notification.taskId?.let {
                _events.emit(NotificationEvent.NavigateToTask(it))
            }
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            markAllNotificationsReadUseCase()
            loadNotifications()
        }
    }
}
