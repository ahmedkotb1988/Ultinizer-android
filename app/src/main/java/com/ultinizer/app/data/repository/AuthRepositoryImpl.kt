package com.ultinizer.app.data.repository

import com.ultinizer.app.data.mapper.toDomain
import com.ultinizer.app.data.remote.api.AuthApi
import com.ultinizer.app.data.remote.api.HouseholdApi
import com.ultinizer.app.data.remote.dto.auth.*
import com.ultinizer.app.data.remote.dto.household.CreateHouseholdRequestDto
import com.ultinizer.app.data.remote.dto.household.JoinHouseholdRequestDto
import com.ultinizer.app.data.storage.PreferencesStorage
import com.ultinizer.app.data.storage.TokenStorage
import com.ultinizer.app.domain.model.AuthResult
import com.ultinizer.app.domain.model.Household
import com.ultinizer.app.domain.model.User
import com.ultinizer.app.domain.repository.AuthRepository
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val householdApi: HouseholdApi,
    private val tokenStorage: TokenStorage,
    private val preferencesStorage: PreferencesStorage,
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<AuthResult> {
        return try {
            val response = authApi.login(LoginRequestDto(email, password))
            if (response.success && response.data != null) {
                tokenStorage.saveTokens(
                    response.data.tokens.accessToken,
                    response.data.tokens.refreshToken,
                )
                preferencesStorage.setCachedUser(response.data.user)
                response.data.household?.let { preferencesStorage.setCachedHousehold(it) }
                Result.success(
                    AuthResult(
                        user = response.data.user.toDomain(),
                        household = response.data.household?.toDomain(),
                    )
                )
            } else {
                Result.failure(Exception(response.error?.message ?: "Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        displayName: String,
        roleLabel: String?,
    ): Result<AuthResult> {
        return try {
            val response = authApi.register(
                RegisterRequestDto(email, password, displayName, roleLabel)
            )
            if (response.success && response.data != null) {
                tokenStorage.saveTokens(
                    response.data.tokens.accessToken,
                    response.data.tokens.refreshToken,
                )
                preferencesStorage.setCachedUser(response.data.user)
                response.data.household?.let { preferencesStorage.setCachedHousehold(it) }
                Result.success(
                    AuthResult(
                        user = response.data.user.toDomain(),
                        household = response.data.household?.toDomain(),
                    )
                )
            } else {
                Result.failure(Exception(response.error?.message ?: "Registration failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            authApi.logout()
            tokenStorage.clearTokens()
            preferencesStorage.clearCachedUser()
            Result.success(Unit)
        } catch (e: Exception) {
            // Clear locally even if server call fails
            tokenStorage.clearTokens()
            preferencesStorage.clearCachedUser()
            Result.success(Unit)
        }
    }

    override suspend fun getMe(): Result<AuthResult> {
        return try {
            val response = authApi.getMe()
            if (response.success && response.data != null) {
                preferencesStorage.setCachedUser(response.data)
                val cachedHousehold = preferencesStorage.getCachedHousehold()
                Result.success(
                    AuthResult(
                        user = response.data.toDomain(),
                        household = cachedHousehold?.toDomain(),
                    )
                )
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to fetch user"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(displayName: String?, roleLabel: String?): Result<User> {
        return try {
            val response = authApi.updateProfile(UpdateProfileRequestDto(displayName, roleLabel))
            if (response.success && response.data != null) {
                preferencesStorage.setCachedUser(response.data)
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to update profile"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun uploadAvatar(filePath: String, mimeType: String): Result<String> {
        return try {
            val file = File(filePath)
            val requestBody = file.asRequestBody(mimeType.toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("file", file.name, requestBody)
            val response = authApi.uploadAvatar(part)
            if (response.success && response.data != null) {
                Result.success(response.data.avatarUrl)
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to upload avatar"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun forgotPassword(email: String): Result<String> {
        return try {
            val response = authApi.forgotPassword(ForgotPasswordRequestDto(email))
            if (response.success && response.data != null) {
                Result.success(response.data.message)
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to send reset link"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resetPassword(token: String, password: String): Result<String> {
        return try {
            val response = authApi.resetPassword(ResetPasswordRequestDto(token, password))
            if (response.success && response.data != null) {
                Result.success(response.data.message)
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to reset password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<String> {
        return try {
            val response = authApi.changePassword(
                ChangePasswordRequestDto(currentPassword, newPassword)
            )
            if (response.success && response.data != null) {
                Result.success(response.data.message)
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to change password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createHousehold(name: String): Result<Household> {
        return try {
            val response = householdApi.createHousehold(CreateHouseholdRequestDto(name))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to create household"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun joinHousehold(inviteCode: String): Result<Household> {
        return try {
            val response = householdApi.joinHousehold(JoinHouseholdRequestDto(inviteCode))
            if (response.success && response.data != null) {
                Result.success(response.data.toDomain())
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to join household"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteAccount(password: String): Result<Unit> {
        return try {
            val response = authApi.deleteAccount(DeleteAccountRequestDto(password))
            if (response.success) {
                tokenStorage.clearTokens()
                preferencesStorage.clear()
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.error?.message ?: "Failed to delete account"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun isLoggedIn(): Boolean = tokenStorage.hasTokens()

    override fun clearSession() {
        tokenStorage.clearTokens()
    }
}
