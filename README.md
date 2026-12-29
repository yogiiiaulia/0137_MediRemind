# MediRemind

Aplikasi Android untuk membantu pasien mencatat konsumsi obat dan membantu dokter memantau kepatuhan pasien. Admin mengelola pengguna dan memverifikasi akun dokter.

> Status: dalam pengembangan.

## Teknologi
- Android: Kotlin, Jetpack Compose, MVVM, Navigation Compose, Retrofit, DataStore
- Backend: Node.js, Express, MySQL/MariaDB
- Autentikasi: JWT access token dan refresh token
- Repo API: https://github.com/yogiiiaulia/0137_API_MediRemind

## Struktur Project
```
com/mediremind/
  data/   local, model, remote, repository
  ui/     admin, auth, common, crud, home, report
  MainActivity.kt
```

## Cara Menjalankan
1. Nyalakan MySQL, lalu import `schema.sql` dari repo API.
2. Di repo API, salin `.env.example` menjadi `.env`, isi, lalu jalankan `npm install` dan `npm start`.
3. Buka project ini di Android Studio, lalu Run di emulator.
4. Untuk HP asli, ganti `BASE_URL` di `app/build.gradle.kts` dengan IP laptop.

## Status Fitur

### Sudah ada
- Registrasi, login, logout, dan refresh token
- Admin: kelola pengguna, filter, dan verifikasi dokter
- Dokter: pasien, resep, jadwal, dan dashboard kepatuhan
- Pasien: jadwal hari ini, konfirmasi, riwayat, resep, dan profil
- Kepatuhan dihitung dari jadwal yang sudah jatuh tempo
- Pencarian riwayat berdasarkan nama obat atau tanggal
- Simpan dan baca laporan kepatuhan CSV
- Validasi input, date picker, dan time picker
- Tarik-untuk-menyegarkan, indikator loading, dan warna kepatuhan
- Konfirmasi logout dan tombol lihat password

### Belum ada
- Status "terlewat" pada jadwal
- Batas koreksi/pembatalan pada hari yang sama
- Riwayat pasien untuk dokter
- Riwayat konsumsi dalam CSV
- HTTPS (saat ini HTTP lokal)

## Progress Mingguan
| Pertemuan | Progress |
|---|---|
| 9 | - |
| 10 | - |
| 11 | - |
| 12 | - |
| 13 | - |
| 14 | - |
| 15 | - |
| 16 | - |