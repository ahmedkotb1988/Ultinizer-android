package com.ultinizer.app.presentation.util

sealed interface UiEvent {
    data class ShowToast(val message: String) : UiEvent
    data class Navigate(val route: Any) : UiEvent
    data object NavigateBack : UiEvent
}
