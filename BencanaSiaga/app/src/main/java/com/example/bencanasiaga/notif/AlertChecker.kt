package com.example.bencanasiaga.notif

import android.content.Context
import com.example.bencanasiaga.data.CuacaRepository
import com.example.bencanasiaga.data.GempaRepository
import kotlin.math.*

object AlertChecker {
    fun distanceKm(lat1: Double, lon1: Double, coords: String?): Double? {
        val parts = coords?.split(",") ?: return null
        val lat2 = parts.getOrNull(0)?.trim()?.toDoubleOrNull() ?: return null
        val lon2 = parts.getOrNull(1)?.trim()?.toDoubleOrNull() ?: return null
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1); val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * r * asin(sqrt(a))
    }

    // radius peringatan menurut magnitudo
    private fun radius(m: Double) = when { m >= 7 -> 1000.0; m >= 6 -> 500.0; m >= 5 -> 250.0; else -> 100.0 }

    suspend fun check(ctx: Context) {
        val p = Prefs(ctx)
        if (!p.notifOn) return
        val repo = GempaRepository()

        // 1) Gempa terbaru, dekat lokasi pengguna
        try {
            val g = repo.terbaru().firstOrNull()
            val dt = g?.dateTime
            if (g != null && dt != null && dt != p.lastGempa) {
                val first = p.lastGempa.isEmpty()
                p.lastGempa = dt
                if (!first) {
                    val dist = distanceKm(p.lat, p.lon, g.coordinates)
                    val dekat = dist != null && dist <= radius(g.mag)
                    val pot = g.potensi.orEmpty()
                    val tsunami = pot.contains("berpotensi tsunami", true) && !pot.contains("tidak", true)
                    if (g.mag >= p.minMag && (dekat || g.mag >= 7.0 || tsunami)) {
                        val judul = if (tsunami) "⚠️ GEMPA M${g.magnitude} – POTENSI TSUNAMI" else "⚠️ Gempa M${g.magnitude}"
                        val jarak = dist?.let { " (±${it.roundToInt()} km dari lokasi Anda)" } ?: ""
                        Notif.show(ctx, 100, judul,
                            "${g.wilayah}$jarak. Kedalaman ${g.kedalaman}. ${g.potensi ?: ""}\nBerlindung, jauhi bangunan rusak, ikuti info resmi BMKG.")
                    }
                }
            }
        } catch (_: Exception) {}

        // 2) Gempa dirasakan di kota/provinsi pengguna
        try {
            val felt = repo.dirasakan().filter { (it.dateTime ?: "") > p.lastFelt }
            if (felt.isNotEmpty()) {
                val first = p.lastFelt.isEmpty()
                p.lastFelt = felt.maxOf { it.dateTime ?: "" }
                if (!first) felt.firstOrNull { f ->
                    val t = "${f.dirasakan} ${f.wilayah}"
                    t.contains(p.kota, true) || t.contains(p.prov, true)
                }?.let { f ->
                    Notif.show(ctx, 101, "Gempa dirasakan di daerah Anda",
                        "M${f.magnitude} – ${f.wilayah}\nDirasakan: ${f.dirasakan}")
                }
            }
        } catch (_: Exception) {}

        // 3) Peringatan dini cuaca BMKG untuk provinsi pengguna
        try {
            val seen = p.seenAlerts.toMutableSet()
            val baru = CuacaRepository().peringatan().filter { a ->
                val key = a.link.ifEmpty { a.title }
                key !in seen && "${a.title} ${a.desc}".contains(p.prov, true)
            }
            baru.take(2).forEachIndexed { i, a ->
                Notif.show(ctx, 200 + i, "Peringatan dini cuaca", "${a.title}\n${a.desc.take(160)}")
            }
            baru.forEach { seen.add(it.link.ifEmpty { it.title }) }
            p.seenAlerts = seen
        } catch (_: Exception) {}
    }
}
