package com.example.bencanasiaga.data

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.io.StringReader

data class CuacaResponse(val current: CuacaNow?, val daily: CuacaDaily?)
data class CuacaNow(
    val time: String?, val temperature_2m: Double?, val relative_humidity_2m: Double?,
    val apparent_temperature: Double?, val precipitation: Double?,
    val weather_code: Double?, val wind_speed_10m: Double?
)
data class CuacaDaily(
    val time: List<String>?, val weather_code: List<Double>?,
    val temperature_2m_max: List<Double>?, val temperature_2m_min: List<Double>?,
    val precipitation_sum: List<Double>?
)

interface WeatherApi {
    @GET("v1/forecast")
    suspend fun get(
        @Query("latitude") lat: Double, @Query("longitude") lon: Double,
        @Query("current") current: String, @Query("daily") daily: String,
        @Query("timezone") tz: String
    ): CuacaResponse
}

data class AlertItem(val title: String, val link: String, val desc: String, val date: String)

fun kodeCuaca(c: Double?): Pair<String, String> = when (c?.toInt()) {
    0 -> "☀️" to "Cerah"
    1 -> "🌤️" to "Cerah berawan"
    2 -> "⛅" to "Berawan sebagian"
    3 -> "☁️" to "Berawan"
    45, 48 -> "🌫️" to "Kabut"
    in 51..57 -> "🌦️" to "Gerimis"
    in 61..67 -> "🌧️" to "Hujan"
    in 80..82 -> "🌧️" to "Hujan lebat lokal"
    95 -> "⛈️" to "Badai petir"
    96, 99 -> "⛈️" to "Badai petir & es"
    else -> "🌡️" to "-"
}

class CuacaRepository {
    private val api = Retrofit.Builder().baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create()).build().create(WeatherApi::class.java)
    private val http = OkHttpClient()

    suspend fun cuaca(lat: Double, lon: Double) = api.get(
        lat, lon,
        "temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m",
        "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum", "auto"
    )

    // Feed peringatan dini cuaca resmi BMKG (CAP)
    suspend fun peringatan(): List<AlertItem> = withContext(Dispatchers.IO) {
        val req = Request.Builder().url("https://cuaca.bmkg.go.id/data/public/cap/feed/id/rss.xml").build()
        http.newCall(req).execute().use { parseFeed(it.body?.string() ?: "") }
    }

    private fun parseFeed(xml: String): List<AlertItem> {
        val p = Xml.newPullParser(); p.setInput(StringReader(xml))
        val out = mutableListOf<AlertItem>()
        var inItem = false
        var title = ""; var link = ""; var desc = ""; var date = ""
        var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            if (ev == XmlPullParser.START_TAG) {
                when (p.name) {
                    "item", "entry" -> { inItem = true; title = ""; link = ""; desc = ""; date = "" }
                    "title" -> if (inItem) title = p.nextText()
                    "link" -> if (inItem) { val h = p.getAttributeValue(null, "href"); link = h ?: p.nextText() }
                    "description", "summary" -> if (inItem) desc = p.nextText()
                    "pubDate", "updated" -> if (inItem) date = p.nextText()
                }
            } else if (ev == XmlPullParser.END_TAG && (p.name == "item" || p.name == "entry")) {
                out.add(AlertItem(title.trim(), link.trim(), desc.trim(), date.trim())); inItem = false
            }
            ev = p.next()
        }
        return out
    }
}
