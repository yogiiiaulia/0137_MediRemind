package com.mediremind.data.repository

import com.mediremind.data.remote.Network
import com.mediremind.data.remote.UserApi
import android.content.Context

class UserRepository(context: Context) {
    private val api = Network.create(context).create(UserApi::class.java)

    suspend fun list(query: String, role: String, status: String) = api.list(query, role, status).data.orEmpty()
    suspend fun create(body: Map<String, String>) = api.create(body).message
    suspend fun update(id: Int, body: Map<String, String>) = api.update(id, body).message
    suspend fun delete(id: Int) = api.delete(id).message
}
