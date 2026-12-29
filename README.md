# NEXLOCK 2.0

Versi 2 memperbarui tampilan utama, membaca daftar aplikasi yang dapat dibuka di perangkat, menyimpan pilihan aplikasi, membuat/mengganti PIN, dan memeriksa status Accessibility Service.

## Build APK via GitHub Actions
1. Upload seluruh isi folder ini ke root repository GitHub.
2. Pastikan `.github/workflows/build.yml` ikut ter-upload.
3. Buka tab **Actions** lalu jalankan **NEXLOCK Android APK Builder**.
4. Unduh artifact `NEXLOCK-APK`; file di dalamnya bernama `NEXLOCK.apk`.

## Aktivasi di Android
1. Instal APK.
2. Buat PIN 4–6 angka.
3. Aktifkan aplikasi yang ingin dikunci pada daftar.
4. Tekan tombol izin dan aktifkan `NEXLOCK App Protection` di Pengaturan > Aksesibilitas.
5. Uji dengan membuka aplikasi yang dipilih.

## Batasan dan keamanan
- Android meminta pengguna mengaktifkan Accessibility Service secara manual. GitHub Actions tidak dapat memberikan izin di HP.
- Daftar yang tampil adalah aplikasi yang menyediakan launcher activity.
- PIN disimpan lokal di SharedPreferences privat aplikasi; versi ini belum memakai Android Keystore untuk hashing PIN.
- Setelah PIN benar, akses ke aplikasi yang sama diberi kelonggaran sesi maksimal 2 menit atau sampai pengguna berpindah aplikasi. Uji perilaku pada perangkat Xiaomi/MIUI karena manajemen latar belakang dapat berbeda.
- Belum ada biometrik, pemulihan PIN, perlindungan dari force-stop/uninstall, maupun jaminan perlindungan terhadap Safe Mode atau ADB.
- Permission `QUERY_ALL_PACKAGES` digunakan untuk menampilkan aplikasi launcher yang terpasang. Penggunaan distribusi melalui Google Play memiliki kebijakan khusus.
- Ini prototipe awal; jangan jadikan satu-satunya perlindungan untuk informasi sensitif.
