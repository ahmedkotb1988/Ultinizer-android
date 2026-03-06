package com.ultinizer.app.domain.model

data class Household(
    val id: String,
    val name: String,
    val inviteCode: String,
    val createdAt: String = "",
    val updatedAt: String = "",
    val members: List<User> = emptyList(),
)
