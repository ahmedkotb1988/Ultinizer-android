package com.ultinizer.app.data.remote.dto.category

import kotlinx.serialization.Serializable

@Serializable
data class CreateCategoryRequestDto(
    val name: String,
    val color: String? = null,
    val icon: String? = null,
)

@Serializable
data class UpdateCategoryRequestDto(
    val name: String? = null,
    val color: String? = null,
    val icon: String? = null,
)
