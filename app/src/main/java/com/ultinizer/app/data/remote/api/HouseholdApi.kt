package com.ultinizer.app.data.remote.api

import com.ultinizer.app.data.remote.dto.auth.HouseholdDto
import com.ultinizer.app.data.remote.dto.common.ApiResponseDto
import com.ultinizer.app.data.remote.dto.household.CreateHouseholdRequestDto
import com.ultinizer.app.data.remote.dto.household.JoinHouseholdRequestDto
import retrofit2.http.*

interface HouseholdApi {

    @POST("api/households")
    suspend fun createHousehold(@Body request: CreateHouseholdRequestDto): ApiResponseDto<HouseholdDto>

    @POST("api/households/join")
    suspend fun joinHousehold(@Body request: JoinHouseholdRequestDto): ApiResponseDto<HouseholdDto>

    @GET("api/households/me")
    suspend fun getMyHousehold(): ApiResponseDto<HouseholdDto>

    @POST("api/households/me/regenerate-code")
    suspend fun regenerateInviteCode(): ApiResponseDto<HouseholdDto>
}
