package com.example.bencanasiaga.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.bencanasiaga.data.*

fun magColor(m: Double) = when {
    m >= 7 -> Color(0xFF7B1FA2)
    m >= 6 -> Color(0xFFD32F2F)
    m >= 5 -> Color(0xFFF57C00)
    m >= 4 -> Color(0xFFFBC02D)
    else -> Color(0xFF388E3C)
}

@Composable
fun GempaScreen(vm: GempaViewModel, onClick: (Gempa) -> Unit) {
    var sub by remember { mutableIntStateOf(0) }
    val titles = listOf("Terbaru", "M 5.0+", "Dirasakan")
    Column {
        TabRow(selectedTabIndex = sub) {
            titles.forEachIndexed { i, t -> Tab(sub == i, { sub = i }, text = { Text(t) }) }
        }
        if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(12.dp)) }
        Text("Realtime • diperbarui ${vm.updatedAt} • Sumber: BMKG",
            fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
        val list = when (sub) { 0 -> vm.terbaru; 1 -> vm.m5; else -> vm.dirasakan }
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list) { g -> GempaCard(g) { onClick(g) } }
        }
    }
}

@Composable
fun GempaCard(g: Gempa, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).clip(CircleShape).background(magColor(g.mag)), contentAlignment = Alignment.Center) {
                Text(g.magnitude ?: "-", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(g.wilayah ?: "-", fontWeight = FontWeight.SemiBold)
                Text("${g.tanggal}, ${g.jam}", fontSize = 12.sp)
                Text("Kedalaman ${g.kedalaman}", fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailGempa(g: Gempa, onBack: () -> Unit) {
    val ctx = LocalContext.current
    androidx.activity.compose.BackHandler(onBack = onBack)
    Scaffold(topBar = {
        TopAppBar(title = { Text("Detail Gempa") },
            navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") } })
    }) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("M ${g.magnitude}", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = magColor(g.mag))
                Text(g.wilayah ?: "-", fontSize = 18.sp)
            }
            item { Info("Waktu", "${g.tanggal}, ${g.jam}") }
            item { Info("Kedalaman", g.kedalaman) }
            item { Info("Koordinat", "${g.lintang}, ${g.bujur}") }
            g.potensi?.let { item { Info("Potensi", it) } }
            g.dirasakan?.let { item { Info("Dirasakan (MMI)", it) } }
            g.shakemapUrl?.let {
                item { AsyncImage(it, "Shakemap", Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.FillWidth) }
            }
            item {
                Button({
                    val uri = Uri.parse("geo:${g.coordinates}?q=${g.coordinates}(Pusat gempa)")
                    ctx.startActivity(Intent(Intent.ACTION_VIEW, uri))
                }, Modifier.fillMaxWidth()) { Text("Buka di Peta") }
            }
            item { Text("Sumber data: BMKG", fontSize = 12.sp) }
        }
    }
}

@Composable
fun Info(label: String, value: String?) {
    Column { Text(label, fontSize = 12.sp, color = Color.Gray); Text(value ?: "-") }
}

@Composable
fun MitigasiScreen() {
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(daftarMitigasi) { m ->
            var open by remember { mutableStateOf(false) }
            Card(Modifier.fillMaxWidth().clickable { open = !open }) {
                Column(Modifier.padding(14.dp)) {
                    Text("${m.ikon}  ${m.judul}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(m.ringkasan, fontSize = 13.sp)
                    if (open) {
                        Fase("Sebelum bencana", m.sebelum)
                        Fase("Saat bencana", m.saat)
                        Fase("Setelah bencana", m.sesudah)
                    }
                }
            }
        }
    }
}

@Composable
fun Fase(judul: String, isi: List<String>) {
    Spacer(Modifier.height(10.dp))
    Text(judul, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
    isi.forEach { Text("• $it", fontSize = 14.sp) }
}

@Composable
fun DaruratScreen() {
    val ctx = LocalContext.current
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Kontak Darurat", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        items(daftarKontak) { k ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(k.nama, fontWeight = FontWeight.SemiBold); Text(k.nomor)
                    }
                    Button({ ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${k.nomor}"))) }) { Text("Telepon") }
                }
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            Text("Isi tas siaga: air minum, makanan tahan lama, senter, baterai, P3K, obat pribadi, peluit, salinan dokumen, uang tunai, power bank.", fontSize = 14.sp)
        }
    }
}
