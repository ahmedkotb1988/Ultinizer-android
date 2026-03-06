package com.ultinizer.app.data.remote.api

import com.ultinizer.app.data.remote.dto.auth.*
import com.ultinizer.app.data.remote.dto.common.ApiResponseDto
import com.ultinizer.app.data.remote.dto.common.MessageResponseDto
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.*

interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequestDto): ApiResponseDto<LoginResponseDto>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): ApiResponseDto<RegisterResponseDto>

    @POST("api/auth/refresh")
    fun refreshToken(@Body request: RefreshRequestDto): Call<ApiResponseDto<RefreshResponseDto>>

    @POST("api/auth/refresh")
    suspend fun refreshTokenSuspend(@Body request: RefreshRequestDto): ApiResponseDto<RefreshResponseDto>

    @POST("api/auth/logout")
    suspend fun logout(): ApiResponseDto<MessageResponseDto>

    @GET("api/auth/me")
    suspend fun getMe(): ApiResponseDto<UserDto>

    @PATCH("api/auth/me")
    suspend fun updateProfile(@Body request: UpdateProfileRequestDto): ApiResponseDto<UserDto>

    @Multipart
    @POST("api/auth/me/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): ApiResponseDto<AvatarResponseDto>

    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequestDto): ApiResponseDto<MessageResponseDto>

    @POST("api/auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequestDto): ApiResponseDto<MessageResponseDto>

    @POST("api/auth/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequestDto): ApiResponseDto<MessageResponseDto>

    @HTTP(method = "DELETE", path = "api/auth/me", hasBody = true)
    suspend fun deleteAccount(@Body request: DeleteAccountRequestDto): ApiResponseDto<MessageResponseDto>
}
