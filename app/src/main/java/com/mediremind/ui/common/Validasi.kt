package com.mediremind.ui.common

import java.time.LocalDate

/** Mengembalikan pesan kesalahan, atau null jika isian valid. Catatan boleh kosong. */
fun validationError(key: String, value: String): String? {
    val v = value.trim()
    if (key == "catatan")
        return rule(v, "[\\p{L}\\d\\s.,:;'\"()/%+?!-]{0,500}", "Maksimal 500 karakter, tanpa simbol unik")
    if (v.isEmpty()) return "Wajib diisi"
    return when (key) {
        "nama" -> rule(v, "\\p{L}[\\p{L} .,'-]{1,99}", "Nama hanya boleh huruf, spasi, dan . , ' -")
        "kode_pasien" -> rule(v, "P[0-9A-Fa-f]{8}", "Format kode: P diikuti 8 karakter")
        "email" -> rule(v, "[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+", "Format email salah")
        "password" -> rule(v, "(?=.*[A-Za-z])(?=.*\\d).{8,}", "Minimal 8 karakter, ada huruf dan angka")
        "nama_obat" -> rule(v, "[\\p{L}\\d -]{2,100}", "Hanya huruf, angka, spasi, dan -")
        "dosis" -> rule(v, "[\\p{L}\\d .,/-]{1,50}", "Simbol tidak diperbolehkan")
        "durasi_hari" -> if ((v.toIntOrNull() ?: 0) in 1..365) null else "Isi angka 1 sampai 365"
        "tanggal_mulai" -> if (runCatching { LocalDate.parse(v) }.isSuccess) null else "Format YYYY-MM-DD"
        "jam_minum" -> rule(v, "([01]\\d|2[0-3]):[0-5]\\d", "Format HH:MM, contoh 08:00")
        else -> null
    }
}

private fun rule(value: String, pattern: String, message: String) =
    if (Regex(pattern).matches(value)) null else message
