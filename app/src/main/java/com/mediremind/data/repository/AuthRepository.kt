package com.mediremind.data.repository

import com.mediremind.data.local.ACCESS
import com.mediremind.data.local.NAMA
import com.mediremind.data.local.ROLE
import com.mediremind.data.local.REFRESH
import com.mediremind.data.local.dataStore
import com.mediremind.data.model.Session
import com.mediremind.data.remote.AuthApi
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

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
}
