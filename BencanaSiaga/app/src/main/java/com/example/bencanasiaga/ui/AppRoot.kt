package com.example.bencanasiaga.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.example.bencanasiaga.notif.Prefs
import com.example.bencanasiaga.data.Gempa
import com.example.bencanasiaga.notif.Notif
import com.example.bencanasiaga.notif.scheduleWorker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(vm: GempaViewModel) {
    val ctx = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Gempa?>(null) }

    LaunchedEffect(Unit) {
        Notif.ensureChannels(ctx)
        if (Prefs(ctx).notifOn) scheduleWorker(ctx)
    }

    if (selected != null) { DetailGempa(selected!!) { selected = null }; return }

    val titles = listOf("Gempa", "Cuaca", "Edukasi", "Darurat", "Pengaturan")
    val icons = listOf("🌋", "🌦️", "📘", "📞", "⚙️")
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Siaga Bencana", fontWeight = FontWeight.Bold) },
                actions = { if (tab <= 1) TextButton({ vm.refresh() }) { Text("Muat ulang") } }
            )
        },
        bottomBar = {
            NavigationBar {
                titles.forEachIndexed { i, t ->
                    NavigationBarItem(tab == i, { tab = i }, { Text(icons[i]) }, label = { Text(t) })
                }
            }
        }
    ) { pad ->
        androidx.compose.foundation.layout.Box(Modifier.padding(pad)) {
            when (tab) {
                0 -> GempaScreen(vm) { selected = it }
                1 -> CuacaScreen(vm)
                2 -> EdukasiScreen()
                3 -> DaruratScreen()
                else -> SettingsScreen(vm)
            }
        }
    }
}
