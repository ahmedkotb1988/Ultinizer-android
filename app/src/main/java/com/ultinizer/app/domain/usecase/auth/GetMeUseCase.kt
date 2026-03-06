package com.ultinizer.app.domain.usecase.auth

import com.ultinizer.app.domain.model.AuthResult
import com.ultinizer.app.domain.repository.AuthRepository
import javax.inject.Inject

class GetMeUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): Result<AuthResult> = authRepository.getMe()
}
