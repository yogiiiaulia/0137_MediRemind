package com.mediremind.ui.crud

import com.mediremind.data.model.Record
import com.mediremind.data.repository.CrudRepository
import com.mediremind.data.repository.ReportRepository
import com.mediremind.data.repository.errorMessage
import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class CrudViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = CrudRepository(app)
    private val reports = ReportRepository(app)
    var rows by mutableStateOf(emptyList<Record>())
        private set
    var choices by mutableStateOf(emptyMap<String, List<Record>>())
        private set
    var message by mutableStateOf("")
    private var running by mutableIntStateOf(0)
    val loading get() = running > 0

    fun load(menu: Menu, query: String) = request {
        rows = repository.list(menu.path, query)
        choices = menu.inputs.filter { it.source.isNotEmpty() }.associate { it.source to repository.list(it.source) }
    }

    fun save(menu: Menu, id: String?, body: Map<String, Any>) = request {
        message = if (id == null) repository.create(menu.path, body) else repository.update(menu.path, id, body)
        load(menu, "")
    }

    fun delete(menu: Menu, id: String) = request {
        message = repository.delete(menu.path, id)
        load(menu, "")
    }

    fun confirmDose(menu: Menu, idJadwal: Int) = request {
        repository.create("log", mapOf("id_jadwal" to idJadwal))
        message = "Tercatat sudah diminum"
        load(menu, "")
    }

    fun exportCsv() = request { message = "Tersimpan: ${reports.save(rows)}" }

    private fun request(block: suspend () -> Unit) = viewModelScope.launch {
        running++
        runCatching { block() }.onFailure { message = errorMessage(it) }
        running--
    }
}
