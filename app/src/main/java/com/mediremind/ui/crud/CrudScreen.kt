package com.mediremind.ui.crud

import com.mediremind.data.model.Record
import com.mediremind.data.model.text
import com.mediremind.ui.common.DateField
import com.mediremind.ui.common.TimeField
import com.mediremind.ui.common.validationError
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate

private fun complianceColor(category: String) = when (category) {
    "Baik" -> Color(0xFF2E7D32)
    "Cukup" -> Color(0xFFB26A00)
    "Rendah" -> Color(0xFFC62828)
    else -> Color.Gray
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrudScreen(menu: Menu, onBack: () -> Unit, vm: CrudViewModel = viewModel()) {
    var query by remember { mutableStateOf("") }
    var form by remember { mutableStateOf<Record?>(null) } // map kosong = data baru
    var deleting by remember { mutableStateOf<Record?>(null) }
    LaunchedEffect(query) { vm.load(menu, query) }

    Column(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp), Arrangement.spacedBy(8.dp)) {
        TextButton(onBack) { Text("← Kembali") }
        Text(menu.title, style = MaterialTheme.typography.headlineSmall)
        if (menu.search) OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text(if (menu.path == "log") "Cari obat atau tanggal (YYYY-MM-DD)" else "Cari") })
        if (menu.add) Button({ form = emptyMap() }) { Text("Tambah") }
        if (menu.path == "dashboard") Button({ vm.exportCsv() }, enabled = vm.rows.isNotEmpty()) { Text("Simpan laporan CSV") }
        if (vm.message.isNotEmpty()) Text(vm.message, color = MaterialTheme.colorScheme.primary)
        if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        else if (vm.rows.isEmpty()) Text("Belum ada data")
        PullToRefreshBox(isRefreshing = vm.loading, onRefresh = { vm.load(menu, query) }, modifier = Modifier.weight(1f)) {
            LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(vm.rows) { row ->
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(row.text(menu.heading), style = MaterialTheme.typography.titleMedium)
                            menu.details.forEach { (key, label) ->
                                val value = row.text(key).ifEmpty { "-" }
                                if (key == "kategori") Text("$label: $value", color = complianceColor(value),
                                    style = MaterialTheme.typography.titleMedium)
                                else Text("$label: $value")
                            }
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
private fun CrudForm(menu: Menu, row: Record, choices: Map<String, List<Record>>, onDismiss: () -> Unit,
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
    val valid = inputs.all { it.type == Type.CHOICE && !values[it.key].isNullOrEmpty() ||
        it.type != Type.CHOICE && validationError(it.key, values[it.key].orEmpty()) == null }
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
                    } else if (input.key == "tanggal_mulai") {
                        DateField("Tanggal mulai", values[input.key].orEmpty()) { values[input.key] = it }
                    } else if (input.key == "jam_minum") {
                        TimeField("Jam minum", values[input.key].orEmpty()) { values[input.key] = it }
                    } else {
                        val value = values[input.key].orEmpty()
                        val error = validationError(input.key, value)
                        OutlinedTextField(value, { values[input.key] = it }, label = { Text(input.label) },
                            isError = error != null, supportingText = { error?.let { Text(it) } })
                    }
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
