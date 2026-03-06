package com.ultinizer.app.domain.model

data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val roleLabel: String = "",
    val householdId: String? = null,
    val createdAt: String = "",
    val updatedAt: String = "",
)
