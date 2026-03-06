package com.ultinizer.app.data.remote.dto.auth

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val email: String = "",
    val displayName: String = "",
    val avatarUrl: String? = null,
    val roleLabel: String = "",
    val householdId: String? = null,
    val createdAt: String = "",
    val updatedAt: String = "",
)

@Serializable
data class HouseholdDto(
    val id: String,
    val name: String = "",
    val inviteCode: String = "",
    val createdAt: String = "",
    val updatedAt: String = "",
    val members: List<UserDto> = emptyList(),
)

@Serializable
data class AuthTokensDto(
    val accessToken: String,
    val refreshToken: String,
)

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class LoginResponseDto(
    val user: UserDto,
    val tokens: AuthTokensDto,
    val household: HouseholdDto? = null,
)

@Serializable
data class RegisterRequestDto(
    val email: String,
    val password: String,
    val displayName: String,
    val roleLabel: String? = null,
)

@Serializable
data class RegisterResponseDto(
    val user: UserDto,
    val tokens: AuthTokensDto,
    val household: HouseholdDto? = null,
)

@Serializable
data class RefreshRequestDto(
    val refreshToken: String,
)

@Serializable
data class RefreshResponseDto(
    val accessToken: String,
    val refreshToken: String,
)

@Serializable
data class ForgotPasswordRequestDto(
    val email: String,
)

@Serializable
data class ResetPasswordRequestDto(
    val token: String,
    val password: String,
)

@Serializable
data class ChangePasswordRequestDto(
    val currentPassword: String,
    val newPassword: String,
)

// /api/auth/me returns a flat UserDto, not a nested structure

@Serializable
data class UpdateProfileRequestDto(
    val displayName: String? = null,
    val roleLabel: String? = null,
)

@Serializable
data class AvatarResponseDto(
    val avatarUrl: String,
)

@Serializable
data class DeleteAccountRequestDto(
    val password: String,
)
