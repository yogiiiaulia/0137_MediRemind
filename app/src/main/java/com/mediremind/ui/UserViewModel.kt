package com.mediremind.ui

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mediremind.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class UserViewModel(app: Application) : AndroidViewModel(app) {
    private val api = Network.create(app).create(UserApi::class.java)
    private val errors = AuthRepository(app)
    private var job: Job? = null
    var users by mutableStateOf(emptyList<User>())
        private set
    var query by mutableStateOf("")
    var role by mutableStateOf("")
    var status by mutableStateOf("")
    var loading by mutableStateOf(false)
        private set
    var message by mutableStateOf("")
        private set

    fun load() {
        job?.cancel()
        job = viewModelScope.launch {
            loading = true
            runCatching { users = api.list(query, role, status).data.orEmpty() }
                .onFailure { message = errors.errorMessage(it) }
            loading = false
        }
    }

    /** id null berarti pengguna baru. */
    fun save(id: Int?, body: Map<String, String>) = change {
        if (id == null) api.create(body).message else api.update(id, body).message
    }

    fun delete(id: Int) = change { api.delete(id).message }

    private fun change(block: suspend () -> String) = viewModelScope.launch {
        runCatching { message = block() }.onFailure { message = errors.errorMessage(it) }
        load()
    }
}
