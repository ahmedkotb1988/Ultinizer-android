package com.ultinizer.app.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Route {
    @Serializable data object Login : Route
    @Serializable data object Register : Route
    @Serializable data object ForgotPassword : Route
    @Serializable data class ResetPassword(val token: String) : Route
    @Serializable data object HouseholdSetup : Route
    @Serializable data object Main : Route  // Bottom nav host
    @Serializable data object Dashboard : Route
    @Serializable data object TaskList : Route
    @Serializable data class TaskDetail(val id: String) : Route
    @Serializable data object CreateTask : Route
    @Serializable data class EditTask(val id: String) : Route
    @Serializable data object Calendar : Route
    @Serializable data object Statistics : Route
    @Serializable data object Profile : Route
    @Serializable data object EditProfile : Route
    @Serializable data object ChangePassword : Route
    @Serializable data object Notifications : Route
}
