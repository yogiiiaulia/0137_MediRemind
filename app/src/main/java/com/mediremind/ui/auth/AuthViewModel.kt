package com.mediremind.ui.auth

import com.mediremind.data.repository.AuthRepository
import com.mediremind.data.repository.errorMessage
import com.mediremind.ui.common.validationError
import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
        val error = validationError("nama", nama) ?: validationError("email", email) ?: validationError("password", password)
        if (error != null) message = error
        else request { message = repository.register(nama, email.trim(), password, role) }
    }

    fun logout() = request { repository.logout() }

    private fun request(block: suspend () -> Unit) = viewModelScope.launch {
        loading = true
        message = ""
        runCatching { block() }.onFailure { message = errorMessage(it) }
        loading = false
    }
}
