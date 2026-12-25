# kalender2027

Aplikasi Android native berbasis **Kotlin**, **Jetpack Compose**, dan **Material Design 3** untuk Kalender Indonesia Tahun 2027.

## Fitur Utama
1. **Kalender 2027 Lengkap (Senin – Minggu)**
   - Desain Navy Blue (`#0B1F3A` → `#0F2544`) & Corporate Dark Green (`#0F3D2E` → `#14533E`, border `#10B981`, aksen `#6EE7B7`).
   - 18 Hari Libur Nasional & 8 Cuti Bersama resmi berdasarkan **SKB 3 Menteri No. 1205 Tahun 2026, No. 3 Tahun 2026, dan No. 2 Tahun 2026**.
   - Ketuk tanggal libur atau agenda untuk membuka **Modal Bottom Sheet** berisi sejarah & latar belakang lengkap.
   - Tombol **"Cek Pembaruan SKB 3 Menteri"** yang menarik pembaruan dari `data/holidays_2027.json` dengan penyimpanan lokal Room dan fallback offline.
2. **Jakarta & Event**
   - Pemantauan informasi aksi unjuk rasa (demo), konser musik, pameran, dan event besar Jakarta dari RSS feed publik dengan filter kategori (`Semua`, `Demo`, `Konser`, `Lainnya`).
3. **Tech & Security Radar**
   - Agenda teknologi (`AI`, `Security`, `OS`, `DB`) dan pemantauan berita insiden siber besar (`Breach/Ransomware`) dari feed publik dengan tingkat urgensi.
4. **Info & Kurs (USD/IDR)**
   - Kurs Dollar AS ke Rupiah (USD/IDR) real-time menggunakan **Frankfurter API** (keyless) dengan fallback ke **Open ExchangeRate API** dan cache lokal DataStore untuk mode offline.

## Keamanan & Audit
- **HTTPS-only** (`network_security_config.xml` dengan `cleartextTrafficPermitted="false"` dan interceptor OkHttp).
- `android:allowBackup="false"` dan aturan `data_extraction_rules.xml` / `backup_rules.xml`.
- Hanya `MainActivity` yang di-export (`android:exported="true"`).
- Sanitasi ketat URL eksternal (hanya `https://`) sebelum dibuka melalui Chrome Custom Tabs.
- R8/ProGuard aktif (`isMinifyEnabled = true`, `isShrinkResources = true`) pada release build dan stripping log debug.
- Workflow GitHub Actions menjalankan **Gitleaks**, **Unit Test**, **Android Lint**, serta membangun `kalender2027.apk` dan `kalender2027-debug.apk`.
