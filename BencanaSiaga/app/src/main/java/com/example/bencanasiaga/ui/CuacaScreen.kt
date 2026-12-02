package com.example.bencanasiaga.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bencanasiaga.data.kodeCuaca

@Composable
fun CuacaScreen(vm: GempaViewModel) {
    val ctx = LocalContext.current
    val c = vm.cuaca
    val (emoji, kondisi) = kodeCuaca(c?.current?.weather_code)
    val alerts = vm.peringatan.sortedByDescending { "${it.title} ${it.desc}".contains(vm.provinsi, true) }

    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("📍 ${vm.lokasiNama}, ${vm.provinsi}", fontWeight = FontWeight.SemiBold)
                    if (c?.current == null) Text("Memuat cuaca…") else {
                        val n = c.current
                        Text("$emoji ${n.temperature_2m?.toInt() ?: "-"}°C", fontSize = 48.sp, fontWeight = FontWeight.Bold)
                        Text("$kondisi • terasa ${n.apparent_temperature?.toInt() ?: "-"}°C")
                        Spacer(Modifier.height(8.dp))
                        Text("💧 Kelembapan ${n.relative_humidity_2m?.toInt() ?: "-"}%   💨 Angin ${n.wind_speed_10m ?: "-"} km/j   🌧️ Hujan ${n.precipitation ?: 0} mm")
                    }
                }
            }
        }
        val d = c?.daily
        if (d?.time != null) {
            item { Text("Prakiraan 5 hari", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            items(d.time.take(5).indices.toList()) { i ->
                val (e, k) = kodeCuaca(d.weather_code?.getOrNull(i))
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp)) {
                        Column(Modifier.weight(1f)) { Text(d.time[i]); Text("$e $k", fontSize = 13.sp) }
                        Column {
                            Text("${d.temperature_2m_min?.getOrNull(i)?.toInt()}° – ${d.temperature_2m_max?.getOrNull(i)?.toInt()}°C")
                            Text("🌧️ ${d.precipitation_sum?.getOrNull(i) ?: 0} mm", fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        item { Text("Peringatan Dini Cuaca BMKG", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        if (alerts.isEmpty()) item { Text("Tidak ada peringatan aktif / data belum termuat.", fontSize = 13.sp) }
        items(alerts.take(15)) { a ->
            val lokal = "${a.title} ${a.desc}".contains(vm.provinsi, true)
            Card(Modifier.fillMaxWidth().clickable {
                if (a.link.startsWith("http")) ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(a.link)))
            }) {
                Column(Modifier.padding(12.dp)) {
                    if (lokal) Text("⚠️ Di provinsi Anda", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    Text(a.title, fontWeight = FontWeight.SemiBold)
                    if (a.desc.isNotEmpty()) Text(a.desc.take(200), fontSize = 13.sp)
                    Text(a.date, fontSize = 11.sp)
                }
            }
        }
        item { Text("Sumber: Open-Meteo (cuaca saat ini & prakiraan), BMKG (peringatan dini).", fontSize = 11.sp) }
    }
}
