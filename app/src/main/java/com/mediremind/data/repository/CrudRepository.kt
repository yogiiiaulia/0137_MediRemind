package com.mediremind.data.repository

import com.mediremind.data.remote.CrudApi
import com.mediremind.data.remote.Network
import android.content.Context

class CrudRepository(context: Context) {
    private val api = Network.create(context).create(CrudApi::class.java)

    suspend fun list(path: String, query: String = "") = api.list(path, query).data.orEmpty()
    suspend fun create(path: String, body: Map<String, Any>) = api.create(path, body).message
    suspend fun update(path: String, id: String, body: Map<String, Any>) = api.update("$path/$id", body).message
    suspend fun delete(path: String, id: String) = api.delete("$path/$id").message
}
