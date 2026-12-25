package com.mediremind.ui.report

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ReportsScreen(onBack: () -> Unit, vm: ReportViewModel = viewModel()) {
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp).verticalScroll(rememberScrollState())) {
        TextButton(onBack) { Text("← Kembali") }
        Text("Laporan Tersimpan", style = MaterialTheme.typography.headlineSmall)
        if (vm.files.isEmpty()) Text("Belum ada laporan")
        vm.files.forEach { file ->
            Text(file.name, Modifier.fillMaxWidth().clickable { vm.open(file) }.padding(12.dp))
            TextButton({ vm.delete(file) }) { Text("Hapus") }
        }
        Text(vm.content)
    }
}
