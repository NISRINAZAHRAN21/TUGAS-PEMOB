package com.example.bencanasiaga.ui

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import java.util.Locale

data class Kota(val nama: String, val prov: String, val lat: Double, val lon: Double)

val daftarKota = listOf(
    Kota("Jakarta", "DKI Jakarta", -6.2088, 106.8456), Kota("Bandung", "Jawa Barat", -6.9175, 107.6191),
    Kota("Semarang", "Jawa Tengah", -6.9667, 110.4167), Kota("Yogyakarta", "DI Yogyakarta", -7.7956, 110.3695),
    Kota("Surabaya", "Jawa Timur", -7.2575, 112.7521), Kota("Medan", "Sumatera Utara", 3.5952, 98.6722),
    Kota("Padang", "Sumatera Barat", -0.9471, 100.4172), Kota("Banda Aceh", "Aceh", 5.5483, 95.3238),
    Kota("Makassar", "Sulawesi Selatan", -5.1477, 119.4327), Kota("Palu", "Sulawesi Tengah", -0.8917, 119.8707),
    Kota("Denpasar", "Bali", -8.6705, 115.2126), Kota("Mataram", "Nusa Tenggara Barat", -8.5833, 116.1167),
    Kota("Manado", "Sulawesi Utara", 1.4748, 124.8421), Kota("Ambon", "Maluku", -3.6954, 128.1814),
    Kota("Jayapura", "Papua", -2.5337, 140.7181),
)

@SuppressLint("MissingPermission")
fun getLastLocation(ctx: Context): Location? {
    val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return lm.getProviders(true).mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }.maxByOrNull { it.time }
}

@Suppress("DEPRECATION")
fun reverseGeocode(ctx: Context, lat: Double, lon: Double): Pair<String, String> = try {
    val a = Geocoder(ctx, Locale("id", "ID")).getFromLocation(lat, lon, 1)?.firstOrNull()
    (a?.adminArea ?: "") to (a?.subAdminArea ?: a?.locality ?: "Lokasi saya")
} catch (e: Exception) { "" to "Lokasi saya" }
