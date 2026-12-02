package com.example.bencanasiaga.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bencanasiaga.data.*
import com.example.bencanasiaga.notif.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GempaViewModel(private val app: Application) : AndroidViewModel(app) {
    private val repo = GempaRepository()
    private val cuacaRepo = CuacaRepository()
    val prefs = Prefs(app)

    var terbaru by mutableStateOf<List<Gempa>>(emptyList()); private set
    var m5 by mutableStateOf<List<Gempa>>(emptyList()); private set
    var dirasakan by mutableStateOf<List<Gempa>>(emptyList()); private set
    var cuaca by mutableStateOf<CuacaResponse?>(null); private set
    var peringatan by mutableStateOf<List<AlertItem>>(emptyList()); private set
    var lokasiNama by mutableStateOf(prefs.kota); private set
    var provinsi by mutableStateOf(prefs.prov); private set
    var loading by mutableStateOf(true); private set
    var error by mutableStateOf<String?>(null); private set
    var updatedAt by mutableStateOf(""); private set

    init {
        // Realtime: polling otomatis setiap 60 detik
        viewModelScope.launch { while (true) { load(); delay(60_000) } }
    }

    fun refresh() { viewModelScope.launch { load() } }

    fun setLocation(nama: String, prov: String, lat: Double, lon: Double) {
        prefs.kota = nama; prefs.prov = prov; prefs.lat = lat; prefs.lon = lon
        lokasiNama = nama; provinsi = prov
        refresh()
    }

    fun useGps(): Boolean {
        val loc = getLastLocation(app) ?: return false
        viewModelScope.launch {
            val (prov, kota) = withContext(Dispatchers.IO) { reverseGeocode(app, loc.latitude, loc.longitude) }
            setLocation(kota, prov, loc.latitude, loc.longitude)
        }
        return true
    }

    private suspend fun load() {
        loading = true
        try {
            terbaru = repo.terbaru(); m5 = repo.m5Plus(); dirasakan = repo.dirasakan()
            error = null
            updatedAt = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        } catch (e: Exception) { error = "Gagal memuat data gempa. Periksa koneksi internet." }
        try { cuaca = cuacaRepo.cuaca(prefs.lat, prefs.lon) } catch (_: Exception) {}
        try { peringatan = cuacaRepo.peringatan() } catch (_: Exception) {}
        loading = false
    }
}
