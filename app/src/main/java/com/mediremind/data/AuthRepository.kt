package com.mediremind.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class ApiResponse<T>(val success: Boolean, val message: String, val data: T?)
data class Session(val accessToken: String, val refreshToken: String, val nama: String, val role: String)

interface AuthApi {
    @POST("auth/register") suspend fun register(@Body body: Map<String, String>): ApiResponse<Unit>
    @POST("auth/login") suspend fun login(@Body body: Map<String, String>): ApiResponse<Session>
    @POST("auth/refresh") suspend fun refresh(@Body body: Map<String, String>): ApiResponse<Session>
    @POST("auth/logout") suspend fun logout(@Body body: Map<String, String>): ApiResponse<Unit>
}

internal val Context.dataStore by preferencesDataStore("session")
internal val ACCESS = stringPreferencesKey("access")
internal val REFRESH = stringPreferencesKey("refresh")
private val NAMA = stringPreferencesKey("nama")
private val ROLE = stringPreferencesKey("role")

class AuthRepository(private val context: Context) {
    // 10.0.2.2 = localhost komputer jika memakai emulator
    private val api = Retrofit.Builder().baseUrl("http://10.0.2.2:3000/")
        .addConverterFactory(GsonConverterFactory.create()).build().create(AuthApi::class.java)

    val session = context.dataStore.data.map { p ->
        p[ACCESS]?.let { Session(it, p[REFRESH].orEmpty(), p[NAMA].orEmpty(), p[ROLE].orEmpty()) }
    }

    suspend fun register(nama: String, email: String, password: String, role: String) =
        api.register(mapOf("nama" to nama, "email" to email, "password" to password, "role" to role)).message

    suspend fun login(email: String, password: String) {
        val s = api.login(mapOf("email" to email, "password" to password)).data ?: return
        context.dataStore.edit {
            it[ACCESS] = s.accessToken; it[REFRESH] = s.refreshToken
            it[NAMA] = s.nama; it[ROLE] = s.role
        }
    }

    suspend fun logout() {
        val token = session.first()?.refreshToken.orEmpty()
        runCatching { api.logout(mapOf("refreshToken" to token)) }
        context.dataStore.edit { it.clear() }
    }

    fun errorMessage(e: Throwable): String =
        (e as? HttpException)?.response()?.errorBody()?.string()
            ?.let { runCatching { JSONObject(it).getString("message") }.getOrNull() }
            ?: "Tidak dapat terhubung ke server"
}
