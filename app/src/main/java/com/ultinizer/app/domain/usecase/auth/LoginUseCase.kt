package com.ultinizer.app.domain.usecase.auth

import com.ultinizer.app.domain.model.AuthResult
import com.ultinizer.app.domain.repository.AuthRepository
import com.ultinizer.app.domain.validator.AuthValidator
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthResult> {
        AuthValidator.validateEmail(email)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        AuthValidator.validatePassword(password)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        return authRepository.login(email.trim().lowercase(), password)
    }
}
