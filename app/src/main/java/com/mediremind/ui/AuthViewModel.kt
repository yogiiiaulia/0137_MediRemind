package com.mediremind.ui

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mediremind.data.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = AuthRepository(app)
    val session = repository.session
    var loading by mutableStateOf(false)
        private set
    var message by mutableStateOf("")

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) message = "Email dan password wajib diisi"
        else request { repository.login(email.trim(), password) }
    }

    fun register(nama: String, email: String, password: String, role: String) {
        if (nama.isBlank() || email.isBlank() || password.length < 8) message = "Lengkapi data, password minimal 8 karakter"
        else request { message = repository.register(nama, email.trim(), password, role) }
    }

    fun logout() = request { repository.logout() }

    private fun request(block: suspend () -> Unit) = viewModelScope.launch {
        loading = true
        message = ""
        runCatching { block() }.onFailure { message = repository.errorMessage(it) }
        loading = false
    }
}
