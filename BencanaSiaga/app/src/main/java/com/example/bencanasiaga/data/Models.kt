package com.example.bencanasiaga.data

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class GempaResponse(@SerializedName("Infogempa") val infogempa: InfoGempa)
data class InfoGempa(val gempa: JsonElement)

data class Gempa(
    @SerializedName("Tanggal") val tanggal: String?,
    @SerializedName("Jam") val jam: String?,
    @SerializedName("DateTime") val dateTime: String?,
    @SerializedName("Coordinates") val coordinates: String?,
    @SerializedName("Lintang") val lintang: String?,
    @SerializedName("Bujur") val bujur: String?,
    @SerializedName("Magnitude") val magnitude: String?,
    @SerializedName("Kedalaman") val kedalaman: String?,
    @SerializedName("Wilayah") val wilayah: String?,
    @SerializedName("Potensi") val potensi: String?,
    @SerializedName("Dirasakan") val dirasakan: String?,
    @SerializedName("Shakemap") val shakemap: String?
) {
    val shakemapUrl get() = shakemap?.let { "https://static.bmkg.go.id/$it" }
    val mag get() = magnitude?.toDoubleOrNull() ?: 0.0
}
