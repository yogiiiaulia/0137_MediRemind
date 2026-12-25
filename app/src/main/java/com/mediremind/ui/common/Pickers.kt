package com.mediremind.ui.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import java.time.LocalDate

private const val DAY_MILLIS = 86_400_000L

@Composable
private fun PickerButton(label: String, value: String, onClick: () -> Unit) =
    OutlinedButton(onClick, Modifier.fillMaxWidth()) { Text("$label: ${value.ifEmpty { "Pilih" }}") }

/** Pemilih tanggal; tanggal sebelum hari ini tidak bisa dipilih. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(label: String, value: String, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    PickerButton(label, value) { open = true }
    if (!open) return
    val today = LocalDate.now().toEpochDay() * DAY_MILLIS
    val state = rememberDatePickerState(selectableDates = object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= today
    })
    DatePickerDialog(
        onDismissRequest = { open = false },
        confirmButton = {
            TextButton({
                state.selectedDateMillis?.let { onPick(LocalDate.ofEpochDay(it / DAY_MILLIS).toString()) }
                open = false
            }) { Text("Pilih") }
        },
        dismissButton = { TextButton({ open = false }) { Text("Batal") } },
    ) { DatePicker(state) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeField(label: String, value: String, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    PickerButton(label, value) { open = true }
    if (!open) return
    val state = rememberTimePickerState(
        initialHour = value.substringBefore(':').toIntOrNull() ?: 8,
        initialMinute = value.substringAfter(':', "").toIntOrNull() ?: 0,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = { open = false },
        text = { TimeInput(state) },
        confirmButton = {
            TextButton({ onPick("%02d:%02d".format(state.hour, state.minute)); open = false }) { Text("Pilih") }
        },
        dismissButton = { TextButton({ open = false }) { Text("Batal") } },
    )
}
