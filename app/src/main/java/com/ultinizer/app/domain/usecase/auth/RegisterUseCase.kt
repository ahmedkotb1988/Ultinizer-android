package com.ultinizer.app.domain.usecase.auth

import com.ultinizer.app.domain.model.AuthResult
import com.ultinizer.app.domain.repository.AuthRepository
import com.ultinizer.app.domain.validator.AuthValidator
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        displayName: String,
        roleLabel: String?,
    ): Result<AuthResult> {
        AuthValidator.validateEmail(email)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        AuthValidator.validatePassword(password)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        AuthValidator.validateDisplayName(displayName)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        AuthValidator.validateRoleLabel(roleLabel)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        return authRepository.register(email.trim().lowercase(), password, displayName.trim(), roleLabel?.trim())
    }
}
