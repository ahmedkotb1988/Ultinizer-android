package com.ultinizer.app.domain.usecase.auth

import com.ultinizer.app.domain.model.Household
import com.ultinizer.app.domain.repository.AuthRepository
import com.ultinizer.app.domain.validator.AuthValidator
import javax.inject.Inject

class CreateHouseholdUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(name: String): Result<Household> {
        AuthValidator.validateHouseholdName(name)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        return authRepository.createHousehold(name.trim())
    }
}
