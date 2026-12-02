package com.example.bencanasiaga.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bencanasiaga.notif.*

@Composable
fun SettingsScreen(vm: GempaViewModel) {
    val ctx = LocalContext.current
    val p = vm.prefs
    var notifOn by remember { mutableStateOf(p.notifOn) }
    var monitor by remember { mutableStateOf(p.monitor) }
    var minMag by remember { mutableFloatStateOf(p.minMag) }
    var menu by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }

    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    val locPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        if (r.values.any { it }) msg = if (vm.useGps()) "Lokasi diperbarui." else "Lokasi belum tersedia, pilih kota manual."
    }

    Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Notifikasi Bencana", fontWeight = FontWeight.Bold, fontSize = 18.sp)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Aktifkan peringatan"); Text("Gempa di dekat Anda, tsunami, cuaca ekstrem di provinsi Anda", fontSize = 12.sp) }
            Switch(notifOn, { on ->
                notifOn = on; p.notifOn = on
                if (on) {
                    scheduleWorker(ctx)
                    if (Build.VERSION.SDK_INT >= 33) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else { cancelWorker(ctx); ctx.stopService(Intent(ctx, MonitorService::class.java)); monitor = false; p.monitor = false }
            })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Mode Siaga (cek tiap 60 detik)"); Text("Menampilkan notifikasi tetap; lebih cepat tetapi lebih boros baterai", fontSize = 12.sp) }
            Switch(monitor, { on ->
                monitor = on; p.monitor = on
                val i = Intent(ctx, MonitorService::class.java)
                if (on) { p.notifOn = true; notifOn = true; ctx.startForegroundService(i) } else ctx.stopService(i)
            })
        }
        Column {
            Text("Batas magnitudo notifikasi: M ${"%.1f".format(minMag)}+")
            Slider(minMag, { minMag = it; p.minMag = it }, valueRange = 4f..7f, steps = 5)
        }

        HorizontalDivider()
        Text("Lokasi Anda", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("Saat ini: ${vm.lokasiNama}, ${vm.provinsi}")
        Button({ locPerm.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)) },
            Modifier.fillMaxWidth()) { Text("📍 Gunakan lokasi saya (GPS)") }
        Box {
            OutlinedButton({ menu = true }, Modifier.fillMaxWidth()) { Text("Pilih kota manual") }
            DropdownMenu(menu, { menu = false }) {
                daftarKota.forEach { k ->
                    DropdownMenuItem({ Text("${k.nama} – ${k.prov}") }, { vm.setLocation(k.nama, k.prov, k.lat, k.lon); menu = false })
                }
            }
        }
        if (msg.isNotEmpty()) Text(msg, fontSize = 12.sp)

        HorizontalDivider()
        OutlinedButton({ Notif.show(ctx, 999, "⚠️ Uji notifikasi", "Jika Anda melihat ini, notifikasi berfungsi.") }, Modifier.fillMaxWidth()) { Text("Uji notifikasi") }

        Text("Catatan: aplikasi ini memberi informasi cepat SETELAH BMKG merilis data, bukan peringatan dini detik-detik sebelum guncangan seperti sistem di Jepang. Selalu ikuti arahan resmi BMKG, BNPB, dan BPBD. Data: BMKG, Open-Meteo.", fontSize = 11.sp)
    }
}
