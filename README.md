# MediRemind

Aplikasi Android untuk membantu pasien mencatat konsumsi obat dan membantu dokter memantau kepatuhan pasien. Admin mengelola pengguna dan memverifikasi akun dokter.

> Status: dalam pengembangan.

## Teknologi
- Android: Kotlin, Jetpack Compose, MVVM, Navigation Compose, Retrofit, DataStore
- Backend: Node.js, Express, MySQL/MariaDB
- Autentikasi: JWT access token dan refresh token
- Repo API: https://github.com/yogiiiaulia/0137_API_MediRemind

## Cara Menjalankan
1. Nyalakan MySQL, lalu import `schema.sql` dari repo API.
2. Di repo API, salin `.env.example` menjadi `.env`, isi, lalu `npm install` dan `npm start`.
3. Buka project ini di Android Studio, lalu Run di emulator.
4. Untuk HP asli, ganti `10.0.2.2` di `AuthRepository.kt` dan `Network.kt` dengan IP laptop.

## Status Fitur

### Sudah ada
- Registrasi, login, logout, dan refresh token
- Admin: kelola pengguna, filter, dan verifikasi dokter
- Dokter: pasien, resep, jadwal, dan dashboard kepatuhan
- Pasien: jadwal hari ini, konfirmasi, riwayat, resep, dan profil
- Simpan dan baca laporan kepatuhan CSV

### Belum ada
- Status "terlewat" pada jadwal
- Batas koreksi/pembatalan pada hari yang sama
- Filter riwayat berdasarkan tanggal
- Kepatuhan hanya dari jadwal yang sudah jatuh tempo
- Riwayat pasien untuk dokter dan tarik-untuk-menyegarkan
- Riwayat konsumsi dalam CSV
- HTTPS (saat ini HTTP lokal)

## Rencana Target
| Minggu | Target |
|---|---|
| 1 | Struktur proyek dan rancangan database |
| 2 | Autentikasi dan role |
| 3 | Kelola pengguna |
| 4 | Kelola pasien |
| 5 | Resep |
| 6 | Jadwal minum |
| 7 | Konfirmasi dan riwayat |
| 8 | Dashboard kepatuhan |
| 9 | Ekspor dan baca CSV |
| 10 | Pengujian dan persiapan demo |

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
