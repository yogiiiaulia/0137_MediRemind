package com.mediremind.data

import retrofit2.http.*

data class User(val id: Int, val nama: String, val email: String, val role: String, val status: String)

interface UserApi {
    @GET("users") suspend fun list(@Query("q") q: String, @Query("role") role: String, @Query("status") status: String): ApiResponse<List<User>>
    @POST("users") suspend fun create(@Body body: Map<String, String>): ApiResponse<Unit>
    @PUT("users/{id}") suspend fun update(@Path("id") id: Int, @Body body: Map<String, String>): ApiResponse<Unit>
    @DELETE("users/{id}") suspend fun delete(@Path("id") id: Int): ApiResponse<Unit>
}
