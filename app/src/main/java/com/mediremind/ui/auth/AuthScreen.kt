package com.mediremind.ui.auth

import com.mediremind.ui.common.Page
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
private fun Field(label: String, value: String, secret: Boolean = false, onChange: (String) -> Unit) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value, onChange, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        visualTransformation = if (secret && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = if (secret) {
            { TextButton({ visible = !visible }) { Text(if (visible) "Sembunyikan" else "Lihat") } }
        } else null,
    )
}

@Composable
fun AuthScreen(isRegister: Boolean, vm: AuthViewModel, onSwitch: () -> Unit) {
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("PASIEN") }

    Page(if (isRegister) "Daftar MediRemind" else "Masuk MediRemind") {
        if (isRegister) Field("Nama", nama) { nama = it }
        Field("Email", email) { email = it }
        Field("Password", password, secret = true) { password = it }
        if (isRegister) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("PASIEN", "DOKTER").forEach {
                FilterChip(selected = role == it, onClick = { role = it }, label = { Text(it) })
            }
        }
        Text(vm.message)
        Button(
            onClick = { if (isRegister) vm.register(nama, email, password, role) else vm.login(email, password) },
            enabled = !vm.loading, modifier = Modifier.fillMaxWidth(),
        ) { Text(if (vm.loading) "Memproses..." else if (isRegister) "Daftar" else "Login") }
        TextButton(onClick = { vm.message = ""; onSwitch() }) {
            Text(if (isRegister) "Sudah punya akun? Login" else "Belum punya akun? Daftar")
        }
    }
}
