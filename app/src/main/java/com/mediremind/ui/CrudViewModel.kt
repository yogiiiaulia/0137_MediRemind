package com.mediremind.ui

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mediremind.data.*
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

class CrudViewModel(app: Application) : AndroidViewModel(app) {
    private val api = Network.create(app).create(CrudApi::class.java)
    private val errors = AuthRepository(app)
    var rows by mutableStateOf(emptyList<Row>())
        private set
    var choices by mutableStateOf(emptyMap<String, List<Row>>())
        private set
    var message by mutableStateOf("")

    fun load(menu: Menu, query: String) = request {
        rows = api.list(menu.path, query).data.orEmpty()
        choices = menu.inputs.filter { it.source.isNotEmpty() }.associate { it.source to api.list(it.source, "").data.orEmpty() }
    }

    fun save(menu: Menu, id: String?, body: Map<String, Any>) = request {
        message = if (id == null) api.create(menu.path, body).message else api.update("${menu.path}/$id", body).message
        load(menu, "")
    }

    fun delete(menu: Menu, id: String) = request {
        message = api.delete("${menu.path}/$id").message
        load(menu, "")
    }

    fun confirmDose(menu: Menu, idJadwal: Int) = request {
        api.create("log", mapOf("id_jadwal" to idJadwal))
        message = "Tercatat sudah diminum"
        load(menu, "")
    }

    fun exportCsv() = request {
        val keys = listOf("nama", "diminum", "target", "persen", "kategori")
        val lines = rows.map { row -> keys.joinToString(",") { "\"${row.text(it).replace("\"", "\"\"")}\"" } }
        val name = "laporan_${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))}.csv"
        File(getApplication<Application>().filesDir, name).writeText((listOf(keys.joinToString(",")) + lines).joinToString("\n"))
        message = "Tersimpan: $name"
    }

    private fun request(block: suspend () -> Unit) = viewModelScope.launch {
        runCatching { block() }.onFailure { message = errors.errorMessage(it) }
    }
}
