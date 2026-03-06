package com.ultinizer.app.domain.repository

import com.ultinizer.app.domain.model.AuthResult
import com.ultinizer.app.domain.model.Household
import com.ultinizer.app.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<AuthResult>
    suspend fun register(
        email: String,
        password: String,
        displayName: String,
        roleLabel: String?,
    ): Result<AuthResult>
    suspend fun logout(): Result<Unit>
    suspend fun getMe(): Result<AuthResult>
    suspend fun updateProfile(displayName: String?, roleLabel: String?): Result<User>
    suspend fun uploadAvatar(filePath: String, mimeType: String): Result<String>
    suspend fun forgotPassword(email: String): Result<String>
    suspend fun resetPassword(token: String, password: String): Result<String>
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<String>
    suspend fun createHousehold(name: String): Result<Household>
    suspend fun joinHousehold(inviteCode: String): Result<Household>
    suspend fun deleteAccount(password: String): Result<Unit>
    fun isLoggedIn(): Boolean
    fun clearSession()
}
