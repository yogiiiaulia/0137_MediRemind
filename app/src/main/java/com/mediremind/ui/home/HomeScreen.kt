package com.mediremind.ui.home

import com.mediremind.data.model.Session
import com.mediremind.ui.common.Page
import com.mediremind.ui.crud.menusFor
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
