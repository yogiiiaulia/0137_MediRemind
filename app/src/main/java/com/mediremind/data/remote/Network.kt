package com.mediremind.data.remote

import com.mediremind.BuildConfig
import com.mediremind.data.local.ACCESS
import com.mediremind.data.local.REFRESH
import com.mediremind.data.local.dataStore
import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.*
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object Network {
    private fun builder() = Retrofit.Builder().baseUrl(BuildConfig.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())

    /** Klien dengan access token dan pembaruan otomatis saat server membalas 401. */
    fun create(context: Context): Retrofit {
        val plain = builder().build().create(AuthApi::class.java)
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = runBlocking { context.dataStore.data.first()[ACCESS] }
                val request = chain.request().newBuilder()
                if (token != null) request.header("Authorization", "Bearer $token")
                chain.proceed(request.build())
            }
            .authenticator { _, response ->
                if (response.priorResponse != null) null
                else refresh(context, plain)?.let {
                    response.request.newBuilder().header("Authorization", "Bearer $it").build()
                }
            }
            .build()
        return builder().client(client).build()
    }

    @Synchronized
    private fun refresh(context: Context, api: AuthApi): String? = runBlocking {
        val token = context.dataStore.data.first()[REFRESH] ?: return@runBlocking null
        try {
            api.refresh(mapOf("refreshToken" to token)).data?.also { s ->
                context.dataStore.edit { it[ACCESS] = s.accessToken; it[REFRESH] = s.refreshToken }
            }?.accessToken
        } catch (e: HttpException) {
            if (e.code() == 401) context.dataStore.edit { it.clear() }
            null
        } catch (e: java.io.IOException) {
            null
        }
    }
}
