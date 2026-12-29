package com.mediremind.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mediremind.R
import com.mediremind.data.model.Session
import com.mediremind.ui.common.Page
import com.mediremind.ui.crud.menusFor

private val icons = mapOf(
    "users" to "👥", "pasien" to "🧑‍⚕️", "resep" to "💊", "jadwal" to "⏰", "dashboard" to "📊",
    "laporan" to "📁", "jadwal/hari-ini" to "📅", "log" to "📝", "profil" to "👤",
)

@Composable
fun HomeScreen(session: Session, onOpen: (String) -> Unit, onLogout: () -> Unit) {
    val items = when (session.role) {
        "ADMIN" -> listOf("users" to "Kelola Pengguna")
        "DOKTER" -> menusFor(session.role).map { it.path to it.title } + ("laporan" to "Laporan Tersimpan")
        else -> menusFor(session.role).map { it.path to it.title }
    }
    val role = session.role.lowercase().replaceFirstChar { it.uppercase() }
    var confirmLogout by remember { mutableStateOf(false) }
    Page("Halo, ${session.nama}", subtitle = "Masuk sebagai $role") {
        items.forEach { (route, title) ->
            ElevatedCard(Modifier.fillMaxWidth().clickable { onOpen(route) }) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium) {
                        Text(icons[route].orEmpty(), Modifier.padding(12.dp), style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(Modifier.width(16.dp))
                    Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text("›", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Text(stringResource(R.string.disclaimer), style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.logout)) }
    }
    if (confirmLogout) AlertDialog(
        onDismissRequest = { confirmLogout = false },
        title = { Text("Keluar dari akun?") },
        text = { Text("Kamu harus login lagi untuk membuka aplikasi.") },
        confirmButton = { TextButton({ confirmLogout = false; onLogout() }) { Text("Ya, keluar") } },
        dismissButton = { TextButton({ confirmLogout = false }) { Text("Batal") } },
    )
}
