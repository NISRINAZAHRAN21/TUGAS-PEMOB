# Cara memasang (Android Studio)

1. File > New > New Project > **Empty Activity** (Jetpack Compose).
   Name: SiagaBencana, Package name: **com.example.bencanasiaga**, Kotlin, Min SDK 26 (atau 24).
2. Hapus MainActivity.kt bawaan, lalu salin folder `data/`, `ui/`, `notif/` dan `MainActivity.kt`
   dari zip ke app/src/main/java/com/example/bencanasiaga/ (timpa jika ada).
3. AndroidManifest.xml project Anda: tambahkan semua <uses-permission> dari manifest di zip
   (sebelum <application>) dan tambahkan blok <service ...MonitorService...> DI DALAM <application> Anda.
4. app/build.gradle.kts -> dependencies { }:

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("io.coil-kt:coil-compose:2.6.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.0")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.work:work-runtime-ktx:2.9.0")

5. Sync Gradle, Run di HP/emulator (wajib internet). Buka tab Pengaturan:
   aktifkan notifikasi, izinkan lokasi, lalu tekan "Uji notifikasi".
