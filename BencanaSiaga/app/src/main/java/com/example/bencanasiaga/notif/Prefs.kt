package com.example.bencanasiaga.notif

import android.content.Context

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("siaga", Context.MODE_PRIVATE)
    var lat: Double get() = sp.getString("lat", "-6.2088")!!.toDouble(); set(v) = sp.edit().putString("lat", v.toString()).apply()
    var lon: Double get() = sp.getString("lon", "106.8456")!!.toDouble(); set(v) = sp.edit().putString("lon", v.toString()).apply()
    var prov: String get() = sp.getString("prov", "DKI Jakarta")!!; set(v) = sp.edit().putString("prov", v).apply()
    var kota: String get() = sp.getString("kota", "Jakarta")!!; set(v) = sp.edit().putString("kota", v).apply()
    var lastGempa: String get() = sp.getString("lastGempa", "")!!; set(v) = sp.edit().putString("lastGempa", v).apply()
    var lastFelt: String get() = sp.getString("lastFelt", "")!!; set(v) = sp.edit().putString("lastFelt", v).apply()
    var notifOn: Boolean get() = sp.getBoolean("notifOn", true); set(v) = sp.edit().putBoolean("notifOn", v).apply()
    var monitor: Boolean get() = sp.getBoolean("monitor", false); set(v) = sp.edit().putBoolean("monitor", v).apply()
    var minMag: Float get() = sp.getFloat("minMag", 5.0f); set(v) = sp.edit().putFloat("minMag", v).apply()
    var seenAlerts: Set<String>
        get() = sp.getStringSet("seenAlerts", emptySet())!!
        set(v) = sp.edit().putStringSet("seenAlerts", v.toList().takeLast(60).toSet()).apply()
}
