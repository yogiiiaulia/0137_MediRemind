package com.mediremind.data.repository

import com.mediremind.data.model.Record
import com.mediremind.data.model.text
import android.content.Context
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Menyimpan dan membaca laporan CSV di penyimpanan lokal aplikasi. */
class ReportRepository(context: Context) {
    private val directory = context.filesDir
    private val columns = listOf("nama", "diminum", "target", "persen", "kategori")

    fun save(rows: List<Record>): String {
        val lines = rows.map { row -> columns.joinToString(",") { "\"${row.text(it).replace("\"", "\"\"")}\"" } }
        val name = "laporan_${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))}.csv"
        File(directory, name).writeText((listOf(columns.joinToString(",")) + lines).joinToString("\n"))
        return name
    }

    fun list(): List<File> = directory.listFiles { file: File -> file.extension == "csv" }.orEmpty().toList()
    fun read(file: File): String = file.readText()
    fun delete(file: File) = file.delete()
}
