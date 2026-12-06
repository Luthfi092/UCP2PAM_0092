# TernakKU – Aplikasi Mobile Manajemen Katalog Ternak

Aplikasi Android (Kotlin + Jetpack Compose) untuk mengelola katalog hewan ternak.
Terhubung ke RESTful API Node.js/Express + MySQL dan diamankan dengan JSON Web Token (JWT).

- Branch `main` → source code aplikasi Android (repo ini)
- Branch `backend` → source code RESTful API

## Fitur

| Fitur | Keterangan |
|---|---|
| Register & Login | Authentication dengan email + password, token JWT disimpan di DataStore |
| Authorization | Setiap request katalog otomatis membawa header `Authorization: Bearer <token>` |
| Create | Tambah data hewan (validasi input, date picker) |
| Read | Daftar hewan + ringkasan (total / tersedia / terjual) dan detail hewan |
| Update | Edit data hewan |
| Delete | Hapus data hewan dengan dialog konfirmasi |
| Search | Cari hewan berdasarkan nama, jenis, atau status |
| Error handling | Pesan jelas untuk server mati, input salah, data tidak ditemukan; token kedaluwarsa → otomatis kembali ke Login |

## Arsitektur (MVVM)

```
app/src/main/java/com/example/ternakku/
├── data/
│   ├── model/          # Data class request & response (Hewan, LoginRequest, ...)
│   ├── local/          # TokenManager (DataStore) – menyimpan token JWT
│   ├── remote/         # ApiService (Retrofit), RetrofitClient, AuthInterceptor
│   └── repository/     # AuthRepository, HewanRepository, safeApiCall (error handling)
├── di/                 # AppContainer – dependency injection manual
├── ui/
│   ├── state/          # UiState (Idle / Loading / Success / Error)
│   ├── viewmodel/      # AuthViewModel, HewanList/Detail/FormViewModel
│   ├── navigation/     # Routes + TernakNavGraph (Navigation Compose)
│   ├── components/     # Komponen UI bersama
│   └── screen/         # Login, Register, Home, Detail, Form
└── util/               # Format Rupiah & tanggal
```

Alur data: **Screen → ViewModel → Repository → ApiService (Retrofit) → Backend**

## Cara Menjalankan

1. Jalankan backend (branch `backend`):
   ```bash
   npm install
   npm run dev
   ```
   Pastikan database MySQL `ternak` sudah dibuat dan `.env` sudah diisi.
2. Buka folder ini di Android Studio, tunggu Gradle Sync selesai.
3. Atur alamat server di `data/remote/ApiConfig.kt`:
   - Emulator: `http://10.0.2.2:3000/api/v1/`
   - HP fisik: `http://<IP-laptop>:3000/api/v1/` (laptop dan HP di WiFi yang sama)
4. Run aplikasi.

## Endpoint yang Digunakan

| Method | Endpoint | Token |
|---|---|---|
| POST | `/api/v1/auth/register` | – |
| POST | `/api/v1/auth/login` | – |
| GET | `/api/v1/hewan` | ✔ |
| GET | `/api/v1/hewan/{id}` | ✔ |
| POST | `/api/v1/hewan` | ✔ |
| PUT | `/api/v1/hewan/{id}` | ✔ |
| DELETE | `/api/v1/hewan/{id}` | ✔ |
