package com.ultinizer.app.domain.usecase.auth

import com.ultinizer.app.domain.model.Household
import com.ultinizer.app.domain.repository.AuthRepository
import com.ultinizer.app.domain.validator.AuthValidator
import javax.inject.Inject

class JoinHouseholdUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(inviteCode: String): Result<Household> {
        AuthValidator.validateInviteCode(inviteCode)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        return authRepository.joinHousehold(inviteCode.trim())
    }
}
