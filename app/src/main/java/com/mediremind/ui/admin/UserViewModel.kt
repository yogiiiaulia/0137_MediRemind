package com.mediremind.ui.admin

import com.mediremind.data.model.User
import com.mediremind.data.repository.UserRepository
import com.mediremind.data.repository.errorMessage
import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class UserViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = UserRepository(app)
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
            runCatching { users = repository.list(query, role, status) }
                .onFailure { message = errorMessage(it) }
            loading = false
        }
    }

    /** id null berarti pengguna baru. */
    fun save(id: Int?, body: Map<String, String>) = change {
        if (id == null) repository.create(body) else repository.update(id, body)
    }

    fun delete(id: Int) = change { repository.delete(id) }

    private fun change(block: suspend () -> String) = viewModelScope.launch {
        runCatching { message = block() }.onFailure { message = errorMessage(it) }
        load()
    }
}
