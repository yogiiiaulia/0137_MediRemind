package com.mediremind.data.remote

import com.mediremind.data.model.ApiResponse
import com.mediremind.data.model.Record
import retrofit2.http.*

@JvmSuppressWildcards
interface CrudApi {
    @GET suspend fun list(@Url url: String, @Query("q") q: String): ApiResponse<List<Record>>
    @POST suspend fun create(@Url url: String, @Body body: Map<String, Any>): ApiResponse<Any>
    @PUT suspend fun update(@Url url: String, @Body body: Map<String, Any>): ApiResponse<Any>
    @DELETE suspend fun delete(@Url url: String): ApiResponse<Any>
}
