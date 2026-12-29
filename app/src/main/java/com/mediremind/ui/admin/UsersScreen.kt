package com.mediremind.ui.admin

import com.mediremind.data.model.User
import com.mediremind.ui.common.validationError
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
private fun Chips(options: List<String>, selected: String, onSelect: (String) -> Unit) =
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach {
            FilterChip(selected == it, { onSelect(it) }, label = { Text(it.ifEmpty { "Semua" }) })
        }
    }

@Composable
fun UsersScreen(onBack: () -> Unit, vm: UserViewModel = viewModel()) {
    var editing by remember { mutableStateOf<User?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    LaunchedEffect(vm.query, vm.role, vm.status) { vm.load() }

    Column(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp), Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) { Text("← Kembali") }
        Text("Daftar Pengguna", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(vm.query, { vm.query = it }, Modifier.fillMaxWidth(), label = { Text("Cari nama atau email") })
        Chips(listOf("", "PASIEN", "DOKTER", "ADMIN"), vm.role) { vm.role = it }
        Chips(listOf("", "aktif", "menunggu", "nonaktif"), vm.status) { vm.status = it }
        Button(onClick = { editing = null; showForm = true }) { Text("Tambah Pengguna") }
        if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        Text(vm.message)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.users, key = { it.id }) { user ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(user.nama, style = MaterialTheme.typography.titleMedium)
                        Text("${user.email}\n${user.role} • ${user.status}")
                        fun body(status: String) = mapOf("nama" to user.nama, "email" to user.email, "status" to status)
                        Row(Modifier.horizontalScroll(rememberScrollState())) {
                            if (user.status == "menunggu") TextButton({ vm.save(user.id, body("aktif")) }) { Text("Verifikasi") }
                            TextButton({ editing = user; showForm = true }) { Text("Ubah") }
                            TextButton({ confirm = "Nonaktifkan ${user.nama}?" to { vm.save(user.id, body("nonaktif")); Unit } }) { Text("Nonaktifkan") }
                            TextButton({ confirm = "Hapus ${user.nama}?" to { vm.delete(user.id); Unit } }) { Text("Hapus") }
                        }
                    }
                }
            }
        }
    }

    if (showForm) UserForm(editing, onDismiss = { showForm = false }) { body ->
        vm.save(editing?.id, body)
        showForm = false
    }
    confirm?.let { (text, action) ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            text = { Text(text) },
            confirmButton = { TextButton({ action(); confirm = null }) { Text("Ya") } },
            dismissButton = { TextButton({ confirm = null }) { Text("Batal") } },
        )
    }
}

@Composable
private fun UserForm(user: User?, onDismiss: () -> Unit, onSave: (Map<String, String>) -> Unit) {
    var nama by remember { mutableStateOf(user?.nama.orEmpty()) }
    var email by remember { mutableStateOf(user?.email.orEmpty()) }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(user?.role ?: "PASIEN") }
    val error = validationError("nama", nama) ?: validationError("email", email)
        ?: if (user == null) validationError("password", password) else null
    val valid = error == null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (user == null) "Tambah Pengguna" else "Ubah Pengguna") },
        text = {
            Column {
                OutlinedTextField(nama, { nama = it }, label = { Text("Nama") })
                OutlinedTextField(email, { email = it.trim() }, label = { Text("Email") })
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (user == null) {
                    OutlinedTextField(password, { password = it }, label = { Text("Password (min. 8)") })
                    Chips(listOf("PASIEN", "DOKTER", "ADMIN"), role) { role = it }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = {
                onSave(mapOf("nama" to nama, "email" to email, "password" to password,
                    "role" to role, "status" to (user?.status ?: "aktif")))
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Batal") } },
    )
}
