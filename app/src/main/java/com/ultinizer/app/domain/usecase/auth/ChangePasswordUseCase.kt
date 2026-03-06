package com.ultinizer.app.domain.usecase.auth

import com.ultinizer.app.domain.repository.AuthRepository
import com.ultinizer.app.domain.validator.AuthValidator
import javax.inject.Inject

class ChangePasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(currentPassword: String, newPassword: String): Result<String> {
        if (currentPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("Current password is required"))
        }
        AuthValidator.validatePassword(newPassword)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        return authRepository.changePassword(currentPassword, newPassword)
    }
}
