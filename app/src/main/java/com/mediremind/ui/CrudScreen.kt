package com.mediremind.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mediremind.data.Row
import com.mediremind.data.text
import java.io.File
import java.time.LocalDate

@Composable
fun CrudScreen(menu: Menu, onBack: () -> Unit, vm: CrudViewModel = viewModel()) {
    var query by remember { mutableStateOf("") }
    var form by remember { mutableStateOf<Row?>(null) } // map kosong = data baru
    var deleting by remember { mutableStateOf<Row?>(null) }
    LaunchedEffect(query) { vm.load(menu, query) }

    Column(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp), Arrangement.spacedBy(8.dp)) {
        TextButton(onBack) { Text("← Kembali") }
        Text(menu.title, style = MaterialTheme.typography.headlineSmall)
        if (menu.search) OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Cari") })
        if (menu.add) Button({ form = emptyMap() }) { Text("Tambah") }
        if (menu.path == "dashboard") Button({ vm.exportCsv() }, enabled = vm.rows.isNotEmpty()) { Text("Simpan laporan CSV") }
        if (vm.message.isNotEmpty()) Text(vm.message, color = MaterialTheme.colorScheme.primary)
        if (vm.rows.isEmpty()) Text("Belum ada data")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.rows) { row ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(row.text(menu.heading), style = MaterialTheme.typography.titleMedium)
                        menu.details.forEach { (key, label) -> Text("$label: ${row.text(key).ifEmpty { "-" }}") }
                        Row {
                            if (menu.edit) TextButton({ form = row }) { Text("Ubah") }
                            if (menu.delete) TextButton({ deleting = row }) { Text("Hapus") }
                        }
                        if (menu.path == "jadwal/hari-ini") {
                            val done = row["id_log"] != null
                            Button({ vm.confirmDose(menu, row.text("id").toInt()) }, enabled = !done) {
                                Text(if (done) "Sudah diminum ✓" else "Konfirmasi sudah minum")
                            }
                        }
                    }
                }
            }
        }
    }

    form?.let { row ->
        CrudForm(menu, row, vm.choices, { form = null }) { body ->
            vm.save(menu, row.text("id").ifEmpty { null }, body)
            form = null
        }
    }
    deleting?.let { row ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            text = { Text("Hapus ${row.text(menu.heading)}?") },
            confirmButton = { TextButton({ vm.delete(menu, row.text("id")); deleting = null }) { Text("Ya") } },
            dismissButton = { TextButton({ deleting = null }) { Text("Batal") } },
        )
    }
}

@Composable
private fun CrudForm(menu: Menu, row: Row, choices: Map<String, List<Row>>, onDismiss: () -> Unit,
                     onSave: (Map<String, Any>) -> Unit) {
    val inputs = menu.inputs.filter { row.isEmpty() || !it.createOnly }
    val values = remember {
        mutableStateMapOf<String, String>().apply {
            inputs.forEach {
                val old = row.text(it.from)
                put(it.key, when {
                    it.key == "jam_minum" -> old.take(5)
                    it.key == "tanggal_mulai" && old.isEmpty() -> LocalDate.now().toString()
                    else -> old
                })
            }
        }
    }
    val valid = inputs.all {
        val v = values[it.key].orEmpty()
        it.key == "catatan" || (v.isNotBlank() && (it.type != Type.NUMBER || (v.toIntOrNull() ?: 0) > 0))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(menu.title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                inputs.forEach { input ->
                    if (input.type == Type.CHOICE) {
                        Text(input.label)
                        choices[input.source].orEmpty().forEach { option ->
                            val id = option.text("id")
                            val name = if (input.source == "pasien") option.text("nama")
                                else "${option.text("nama_obat")} - ${option.text("nama_pasien")}"
                            FilterChip(values[input.key] == id, { values[input.key] = id }, label = { Text(name) })
                        }
                    } else OutlinedTextField(values[input.key].orEmpty(), { values[input.key] = it }, label = { Text(input.label) })
                }
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = {
                onSave(inputs.associate {
                    val v = values[it.key].orEmpty().trim()
                    it.key to if (it.type == Type.TEXT) v else v.toInt()
                })
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Batal") } },
    )
}

/** Membaca kembali laporan CSV yang tersimpan di penyimpanan lokal. */
@Composable
fun ReportsScreen(onBack: () -> Unit) {
    val dir = LocalContext.current.filesDir
    var files by remember { mutableStateOf(dir.listFiles { f: File -> f.extension == "csv" }.orEmpty().toList()) }
    var content by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp).verticalScroll(rememberScrollState())) {
        TextButton(onBack) { Text("← Kembali") }
        Text("Laporan Tersimpan", style = MaterialTheme.typography.headlineSmall)
        if (files.isEmpty()) Text("Belum ada laporan")
        files.forEach { file ->
            Text(file.name, Modifier.fillMaxWidth().clickable { content = file.readText() }.padding(12.dp))
            TextButton({ file.delete(); files = files - file; content = "" }) { Text("Hapus") }
        }
        Text(content)
    }
}
