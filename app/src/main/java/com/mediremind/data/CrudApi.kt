package com.mediremind.data

import retrofit2.http.*

typealias Row = Map<String, Any?>

@JvmSuppressWildcards
interface CrudApi {
    @GET suspend fun list(@Url url: String, @Query("q") q: String): ApiResponse<List<Row>>
    @POST suspend fun create(@Url url: String, @Body body: Map<String, Any>): ApiResponse<Any>
    @PUT suspend fun update(@Url url: String, @Body body: Map<String, Any>): ApiResponse<Any>
    @DELETE suspend fun delete(@Url url: String): ApiResponse<Any>
}

/** Mengubah nilai JSON menjadi teks; Gson membaca angka sebagai Double. */
fun Row.text(key: String): String = when (val v = this[key]) {
    null -> ""
    is Double -> if (v % 1 == 0.0) v.toLong().toString() else v.toString()
    else -> v.toString()
}
