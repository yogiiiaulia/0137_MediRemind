package com.mediremind.data.repository

import org.json.JSONObject
import retrofit2.HttpException

fun errorMessage(e: Throwable): String =
    (e as? HttpException)?.response()?.errorBody()?.string()
        ?.let { runCatching { JSONObject(it).getString("message") }.getOrNull() }
        ?: "Tidak dapat terhubung ke server"
