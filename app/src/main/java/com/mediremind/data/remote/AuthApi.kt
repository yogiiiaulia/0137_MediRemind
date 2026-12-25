package com.mediremind.data.remote

import com.mediremind.data.model.ApiResponse
import com.mediremind.data.model.Session
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/register") suspend fun register(@Body body: Map<String, String>): ApiResponse<Unit>
    @POST("auth/login") suspend fun login(@Body body: Map<String, String>): ApiResponse<Session>
    @POST("auth/refresh") suspend fun refresh(@Body body: Map<String, String>): ApiResponse<Session>
    @POST("auth/logout") suspend fun logout(@Body body: Map<String, String>): ApiResponse<Unit>
}
