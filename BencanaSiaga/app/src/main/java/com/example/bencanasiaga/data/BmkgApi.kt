package com.example.bencanasiaga.data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface BmkgApi {
    @GET("DataMKG/TEWS/autogempa.json") suspend fun autogempa(): GempaResponse
    @GET("DataMKG/TEWS/gempaterkini.json") suspend fun gempaTerkini(): GempaResponse
    @GET("DataMKG/TEWS/gempadirasakan.json") suspend fun gempaDirasakan(): GempaResponse
}

class GempaRepository {
    private val gson = Gson()
    private val api = Retrofit.Builder()
        .baseUrl("https://data.bmkg.go.id/")
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(BmkgApi::class.java)

    // autogempa.json berisi 1 objek, sedangkan dua lainnya berisi array
    private fun GempaResponse.toList(): List<Gempa> {
        val el = infogempa.gempa
        return if (el.isJsonArray)
            gson.fromJson(el, object : TypeToken<List<Gempa>>() {}.type)
        else listOf(gson.fromJson(el, Gempa::class.java))
    }

    suspend fun terbaru() = api.autogempa().toList()
    suspend fun m5Plus() = api.gempaTerkini().toList()
    suspend fun dirasakan() = api.gempaDirasakan().toList()
}
