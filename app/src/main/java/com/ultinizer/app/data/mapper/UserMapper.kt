package com.ultinizer.app.data.mapper

import com.ultinizer.app.data.remote.dto.auth.HouseholdDto
import com.ultinizer.app.data.remote.dto.auth.UserDto
import com.ultinizer.app.domain.model.Household
import com.ultinizer.app.domain.model.User

fun UserDto.toDomain(): User = User(
    id = id,
    email = email,
    displayName = displayName,
    avatarUrl = avatarUrl,
    roleLabel = roleLabel,
    householdId = householdId,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun HouseholdDto.toDomain(): Household = Household(
    id = id,
    name = name,
    inviteCode = inviteCode,
    createdAt = createdAt,
    updatedAt = updatedAt,
    members = members.map { it.toDomain() },
)
