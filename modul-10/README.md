# NavigationLab - Modul 10: Location Services & Permission

Aplikasi Android hasil pengembangan NavigationLab Modul 09 dengan tambahan fitur pengambilan satu lokasi terkini menggunakan **foreground location**, **runtime permission**, **Fused Location Provider**, **ViewModel**, **StateFlow**, dan **Jetpack Compose**. Fitur ini tidak melakukan continuous tracking dan tidak meminta background location.

## Fitur

- Menampilkan daftar pengguna dari REST API DummyJSON (fitur modul sebelumnya).
- Pencarian reaktif, favorit Room, dan preferensi DataStore tetap berjalan.
- Mengambil satu lokasi terkini dengan `FusedLocationProviderClient.getCurrentLocation()`.
- Meminta izin `ACCESS_COARSE_LOCATION` dan `ACCESS_FINE_LOCATION` saat runtime melalui Activity Result API.
- Mendukung **Precise** dan **Approximate** location.
- Menampilkan label jenis akses, latitude, longitude, accuracy, dan waktu terakhir lokasi diperbarui.
- State `Idle`, `Loading`, `Success`, `PermissionDenied`, dan `Error` melalui `StateFlow`.
- Tombol **Ambil Lokasi Saya**, **Perbarui Lokasi**, **Minta Izin Lagi**, dan **Coba Lagi**.
- Tidak memakai `ACCESS_BACKGROUND_LOCATION`, foreground service, geofencing, atau `requestLocationUpdates()`.

## Permission

| Permission | Fungsi |
|---|---|
| `ACCESS_COARSE_LOCATION` | Approximate location; aplikasi tetap berfungsi. |
| `ACCESS_FINE_LOCATION` | Precise location bila pengguna mengizinkan. |
| `ACCESS_BACKGROUND_LOCATION` | Tidak digunakan pada modul ini. |

Repository memeriksa izin sebelum memanggil `FusedLocationProviderClient`. Jika FINE tersedia, priority yang dipakai adalah `PRIORITY_HIGH_ACCURACY`; jika hanya COARSE, dipakai `PRIORITY_BALANCED_POWER_ACCURACY`.

## Arsitektur

```text
+--------------------------------------+
| LocationScreen (Compose)             |
| dialog izin, render state            |
+------------------+-------------------+
                   | collectAsStateWithLifecycle()
                   v
+--------------------------------------+
| LocationViewModel                    |
| StateFlow, viewModelScope            |
+------------------+-------------------+
                   | suspend
                   v
+--------------------------------------+
| LocationRepository (interface)       |
+------------------+-------------------+
                   v
+--------------------------------------+
| DefaultLocationRepository            |
| cek izin, pilih priority             |
+------------------+-------------------+
                   v
+--------------------------------------+
| FusedLocationProviderClient          |
+--------------------------------------+
```

Alur utama:

1. UI memeriksa izin lokasi.
2. Jika belum ada, `RequestMultiplePermissions` meminta COARSE dan FINE.
3. Jika izin diberikan, ViewModel memanggil `refreshLocation()`.
4. Repository memilih priority dan memanggil `getCurrentLocation()`.
5. Hasil dipetakan menjadi `DeviceLocation`.
6. ViewModel mengirim state ke UI melalui `StateFlow`.
7. UI menampilkan loading, success, denied, atau error.

## Struktur Proyek

```text
app/src/main/java/com/example/myapplication/
├── data/
│   ├── location/
│   │   ├── DeviceLocation.kt
│   │   ├── LocationRepository.kt
│   │   └── DefaultLocationRepository.kt
│   ├── local/          # Room (Modul 09)
│   ├── preferences/    # DataStore (Modul 09)
│   ├── remote/         # Retrofit + DummyJSON (Modul 08)
│   └── repository/     # repository modul sebelumnya
├── navigation/
│   ├── NavigationLabApp.kt
│   └── Routes.kt
└── ui/
    ├── location/
    │   ├── LocationUiState.kt
    │   ├── LocationViewModel.kt
    │   └── LocationScreen.kt
    ├── home/
    ├── detail/
    ├── favorites/
    ├── screen/
    └── theme/
```

## Teknologi

| Kategori | Teknologi |
|---|---|
| Bahasa | Kotlin 2.2.10 |
| UI | Jetpack Compose, Material 3 |
| Compose BOM | 2026.02.01 |
| Navigasi | Navigation Compose 2.9.8 |
| Lifecycle | Lifecycle 2.11.0 |
| Async | Kotlin Coroutines 1.11.0 |
| Location | Google Play Services Location 21.4.0 |
| Coroutines Play Services | 1.11.0 |
| Networking | Retrofit 2.11.0 + Gson Converter |
| Penyimpanan preferensi | Preferences DataStore 1.3.0 |
| Penyimpanan lokal | Room 2.8.5 + KSP 2.2.10-2.0.2 |
| API | DummyJSON |
| Build | Android Gradle Plugin 9.3.3, Gradle 9.5.0 |
| SDK | compileSdk 37, targetSdk 37, minSdk 24 |
| Java | Source/target Java 11 |

## Persyaratan

- Android Studio versi terbaru yang mendukung AGP 9.3.3 dan compileSdk 37.
- JDK 17 atau lebih baru.
- Emulator Android atau perangkat fisik dengan Android 7.0 (API 24) atau lebih baru.
- Emulator/perangkat harus memiliki **Google Play services**.
- Location/GPS aktif saat menguji fitur lokasi.
- Koneksi internet untuk mengakses DummyJSON.
- Gradle Wrapper 9.5.0 sudah tersedia di proyek.

## Menjalankan Aplikasi

1. Buka folder `modul-10` di Android Studio.
2. Tunggu proses Gradle Sync selesai.
3. Pastikan emulator/perangkat terhubung.
4. Jalankan konfigurasi `app`.
5. Dari Home, tekan **Buka Lokasi**, lalu **Ambil Lokasi Saya**.
6. Pilih **Precise** atau **Approximate** pada dialog izin.

Atau melalui terminal dari folder `modul-10`:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

APK hasil build:

```text
app\build\outputs\apk\debug\app-debug.apk
```

## Skenario Pengujian

| No | Skenario | Hasil yang Diharapkan |
|---|---|---|
| 1 | Beri izin Precise lalu tekan Ambil Lokasi Saya | Latitude, longitude, accuracy, dan label Precise tampil |
| 2 | Ubah izin ke Approximate lalu tekan Perbarui Lokasi | Aplikasi tetap bekerja; koordinat tampil dengan label Approximate |
| 3 | Tolak izin lokasi | Aplikasi tidak crash; pesan izin ditolak dan tombol Minta Izin Lagi tampil |
| 4 | Setelah denied, beri izin lalu tekan Minta Izin Lagi | Lokasi dapat diminta kembali tanpa menutup aplikasi |
| 5 | Nonaktifkan Location lalu tekan Perbarui Lokasi | State error tampil; aplikasi tidak crash |
| 6 | Buka fitur REST API, favorit Room, dan pencarian | Fitur lama tetap berfungsi |
| 7 | Navigasi Home - Lokasi - Back | Back stack berjalan normal |

## Catatan

- Folder ini hanya memuat kode sumber dan README.
- Laporan, PDF, screenshot, dan file pendukung lain tidak disertakan.
- Nama aplikasi pada launcher masih `My Application` (bawaan template), sedangkan judul UI menggunakan `NavigationLab`.
- Fitur lokasi hanya foreground; tidak ada background location, foreground service, geofencing, atau continuous tracking.
- Tidak ada API key yang diperlukan.
- Untuk emulator, gunakan Extended Controls -> Location untuk mengirim titik lokasi uji dan pastikan image mendukung Google Play services.

## Penulis

- **Nama:** Naufal Abiyyu Arhab
- **NIM:** 245150201111029
- **Kelas:** TIF-B
- **Mata Kuliah:** Pengembangan Aplikasi Perangkat Bergerak
- **Asisten:** Rafi Ananta Nugraha, Mohamad Robi Alwan
