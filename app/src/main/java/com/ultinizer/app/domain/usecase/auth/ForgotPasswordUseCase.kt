package com.ultinizer.app.domain.usecase.auth

import com.ultinizer.app.domain.repository.AuthRepository
import com.ultinizer.app.domain.validator.AuthValidator
import javax.inject.Inject

class ForgotPasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String): Result<String> {
        AuthValidator.validateEmail(email)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        return authRepository.forgotPassword(email.trim())
    }
}
