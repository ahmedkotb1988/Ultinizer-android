package com.ultinizer.app.data.remote.dto.household

import kotlinx.serialization.Serializable

@Serializable
data class CreateHouseholdRequestDto(
    val name: String,
)

@Serializable
data class JoinHouseholdRequestDto(
    val inviteCode: String,
)
