package com.example.bencanasiaga.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bencanasiaga.data.*

@Composable
fun EdukasiScreen() {
    var sub by remember { mutableIntStateOf(0) }
    val titles = listOf("Mitigasi", "Tingkat Siaga", "Terparah", "Skala", "P3K")
    Column {
        ScrollableTabRow(selectedTabIndex = sub, edgePadding = 8.dp) {
            titles.forEachIndexed { i, t -> Tab(sub == i, { sub = i }, text = { Text(t) }) }
        }
        when (sub) {
            0 -> MitigasiScreen()
            1 -> TingkatList(daftarSiaga)
            2 -> TerparahList()
            3 -> TingkatList(daftarSkala)
            else -> P3kList()
        }
    }
}

@Composable
fun TingkatList(data: List<Tingkat>) {
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(data) { t ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(t.judul, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(t.catatan, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    t.baris.forEach { (k, v) ->
                        Row(Modifier.padding(vertical = 3.dp)) {
                            Text(k, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.38f), fontSize = 13.sp)
                            Text(v, modifier = Modifier.weight(0.62f), fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TerparahList() {
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text(CATATAN_DATA, fontSize = 12.sp) }
        items(daftarTerparah) { t ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("${t.tahun} • ${t.nama}", fontWeight = FontWeight.Bold)
                    Text("Skala: ${t.skala}", fontSize = 13.sp)
                    Text("Korban: ${t.korban}", fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                    Text(t.ket, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun P3kList() {
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Penanganan Pertama pada Korban Bencana", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(CATATAN_P3K, fontSize = 12.sp) }
        items(daftarP3k) { p ->
            var open by remember { mutableStateOf(false) }
            Card(Modifier.fillMaxWidth().clickable { open = !open }) {
                Column(Modifier.padding(14.dp)) {
                    Text("🩹 ${p.judul}", fontWeight = FontWeight.SemiBold)
                    if (open) p.langkah.forEachIndexed { i, s -> Text("${i + 1}. $s", fontSize = 14.sp) }
                }
            }
        }
    }
}
