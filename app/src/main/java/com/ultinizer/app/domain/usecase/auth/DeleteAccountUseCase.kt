package com.ultinizer.app.domain.usecase.auth

import com.ultinizer.app.domain.repository.AuthRepository
import javax.inject.Inject

class DeleteAccountUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(password: String): Result<Unit> {
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password is required"))
        }
        return authRepository.deleteAccount(password)
    }
}
