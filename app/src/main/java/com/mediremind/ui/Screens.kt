package com.mediremind.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.mediremind.data.Session

@Composable
private fun Page(title: String, content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(24.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
) {
    Text(title, style = MaterialTheme.typography.headlineMedium)
    content()
}

@Composable
private fun Field(label: String, value: String, secret: Boolean = false, onChange: (String) -> Unit) =
    OutlinedTextField(
        value, onChange, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
    )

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

@Composable
fun HomeScreen(session: Session, onOpen: (String) -> Unit, onLogout: () -> Unit) {
    val items = when (session.role) {
        "ADMIN" -> listOf("users" to "Kelola Pengguna")
        "DOKTER" -> menusFor(session.role).map { it.path to it.title } + ("laporan" to "Laporan Tersimpan")
        else -> menusFor(session.role).map { it.path to it.title }
    }
    Page("Halo, ${session.nama}") {
        items.forEach { (route, title) ->
            ElevatedCard(Modifier.fillMaxWidth().clickable { onOpen(route) }) {
                Text("$title  →", Modifier.padding(20.dp), style = MaterialTheme.typography.titleMedium)
            }
        }
        Text("Informasi di aplikasi ini bukan pengganti konsultasi medis.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = onLogout) { Text("Logout") }
    }
}
