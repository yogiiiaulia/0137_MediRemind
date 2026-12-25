package com.mediremind.data.remote

import com.mediremind.data.model.ApiResponse
import com.mediremind.data.model.User
import retrofit2.http.*

interface UserApi {
    @GET("users") suspend fun list(@Query("q") q: String, @Query("role") role: String, @Query("status") status: String): ApiResponse<List<User>>
    @POST("users") suspend fun create(@Body body: Map<String, String>): ApiResponse<Unit>
    @PUT("users/{id}") suspend fun update(@Path("id") id: Int, @Body body: Map<String, String>): ApiResponse<Unit>
    @DELETE("users/{id}") suspend fun delete(@Path("id") id: Int): ApiResponse<Unit>
}
