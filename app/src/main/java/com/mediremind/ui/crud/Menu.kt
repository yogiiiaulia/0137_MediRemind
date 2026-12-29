package com.mediremind.ui.crud


enum class Type { TEXT, NUMBER, CHOICE }
data class Input(val key: String, val label: String, val type: Type = Type.TEXT, val from: String = key,
                 val source: String = "", val createOnly: Boolean = false)
data class Menu(val path: String, val title: String, val heading: String, val details: List<Pair<String, String>>,
                val inputs: List<Input> = emptyList(), val add: Boolean = false, val edit: Boolean = false,
                val delete: Boolean = false, val search: Boolean = true)

private val resepDetails = listOf("nama_pasien" to "Pasien", "dosis" to "Dosis", "tanggal_mulai" to "Mulai",
    "durasi_hari" to "Durasi (hari)", "catatan" to "Catatan")

fun menusFor(role: String): List<Menu> = if (role == "DOKTER") listOf(
    Menu("pasien", "Daftar Pasien", "nama", listOf("kode_pasien" to "Kode", "email" to "Email", "catatan_dokter" to "Catatan"),
        listOf(Input("kode_pasien", "Kode pasien", createOnly = true), Input("catatan", "Catatan", from = "catatan_dokter")),
        add = true, edit = true, delete = true),
    Menu("resep", "Resep Obat", "nama_obat", resepDetails, listOf(
        Input("id_pasien", "Pasien", Type.CHOICE, source = "pasien", createOnly = true),
        Input("nama_obat", "Nama obat"), Input("dosis", "Dosis"),
        Input("tanggal_mulai", "Tanggal mulai"),
        Input("durasi_hari", "Durasi (hari)", Type.NUMBER), Input("catatan", "Catatan")),
        add = true, edit = true, delete = true),
    Menu("jadwal", "Jadwal Minum", "nama_obat", listOf("jam_minum" to "Jam", "dosis" to "Dosis"), listOf(
        Input("id_resep", "Resep", Type.CHOICE, source = "resep", createOnly = true),
        Input("jam_minum", "Jam (HH:MM)")), add = true, edit = true, delete = true),
    Menu("dashboard", "Dashboard Kepatuhan", "nama",
        listOf("diminum" to "Diminum", "target" to "Target", "persen" to "Persen", "kategori" to "Kategori"), search = false),
) else listOf(
    Menu("jadwal/hari-ini", "Jadwal Hari Ini", "nama_obat",
        listOf("jam_minum" to "Jam", "dosis" to "Dosis", "status" to "Status"), search = false),
    Menu("log", "Riwayat", "nama_obat", listOf("tanggal" to "Tanggal", "jam_minum" to "Jam", "catatan" to "Catatan"),
        listOf(Input("catatan", "Catatan")), edit = true, delete = true),
    Menu("resep", "Resep Saya", "nama_obat", resepDetails.drop(1)),
    Menu("profil", "Profil Saya", "nama", listOf("email" to "Email", "kode_pasien" to "Kode pasien (berikan ke dokter)"), search = false),
)
