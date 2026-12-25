package com.mediremind.data.model


data class ApiResponse<T>(val success: Boolean, val message: String, val data: T?)
data class Session(val accessToken: String, val refreshToken: String, val nama: String, val role: String)

data class User(val id: Int, val nama: String, val email: String, val role: String, val status: String)

typealias Record = Map<String, Any?>

/** Mengubah nilai JSON menjadi teks; Gson membaca angka sebagai Double. */
fun Record.text(key: String): String = when (val v = this[key]) {
    null -> ""
    is Double -> if (v % 1 == 0.0) v.toLong().toString() else v.toString()
    else -> v.toString()
}
