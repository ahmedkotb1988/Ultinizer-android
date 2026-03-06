package com.ultinizer.app.data.remote.api

import com.ultinizer.app.data.remote.dto.category.*
import com.ultinizer.app.data.remote.dto.common.ApiResponseDto
import com.ultinizer.app.data.remote.dto.common.MessageResponseDto
import com.ultinizer.app.data.remote.dto.task.TaskCategoryDto
import retrofit2.http.*

interface CategoryApi {

    @GET("api/categories")
    suspend fun getCategories(): ApiResponseDto<List<TaskCategoryDto>>

    @POST("api/categories")
    suspend fun createCategory(@Body request: CreateCategoryRequestDto): ApiResponseDto<TaskCategoryDto>

    @PATCH("api/categories/{categoryId}")
    suspend fun updateCategory(
        @Path("categoryId") categoryId: String,
        @Body request: UpdateCategoryRequestDto,
    ): ApiResponseDto<TaskCategoryDto>

    @DELETE("api/categories/{categoryId}")
    suspend fun deleteCategory(
        @Path("categoryId") categoryId: String,
    ): ApiResponseDto<MessageResponseDto>
}
