package com.mediremind.ui.report

import com.mediremind.data.repository.ReportRepository
import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import java.io.File

class ReportViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = ReportRepository(app)
    var files by mutableStateOf(repository.list())
        private set
    var content by mutableStateOf("")
        private set

    fun open(file: File) {
        content = runCatching { repository.read(file) }.getOrDefault("Laporan tidak dapat dibaca")
    }

    fun delete(file: File) {
        repository.delete(file)
        files = repository.list()
        content = ""
    }
}
