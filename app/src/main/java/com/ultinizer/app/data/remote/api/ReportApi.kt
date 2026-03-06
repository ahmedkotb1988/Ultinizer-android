package com.ultinizer.app.data.remote.api

import com.ultinizer.app.data.remote.dto.common.ApiResponseDto
import com.ultinizer.app.data.remote.dto.report.CreateReportRequestDto
import com.ultinizer.app.data.remote.dto.report.ReportResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface ReportApi {

    @POST("api/reports")
    suspend fun createReport(@Body request: CreateReportRequestDto): ApiResponseDto<ReportResponseDto>
}
