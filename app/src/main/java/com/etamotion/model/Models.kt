package com.etamotion.model

data class Lokasi(
    val id: Int,
    val nama: String,
    var jarak: String,
    var jarakMeter: Double,
    val tipe: String,
    val icon: String,
    var isFavorit: Boolean,
    val kota: String, // Samarinda atau Balikpapan
    val gambarResId: Int? = null,
    val deskripsi: String = "",
    val alamat: String = "",
    val fasilitas: List<String> = emptyList(),
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)

data class Makanan(
    val id: Int,
    val emoji: String,
    val nama: String,
    val deskripsi: String,
    val protein: Int,
    val karbo: Int,
    val lemak: Int,
    val kalori: Int,
    val kategori: String
)

data class DailyNutrition(
    val protein: Int,
    val carbs: Int,
    val calories: Int,
    val date: String
)

data class Latihan(
    val id: Int,
    val nama: String,
    val targetSet: Int,
    val reps: String,
    val istirahatDetik: Int,
    val grupOtot: String,
    var completedSets: Int = 0
) {
    val isSelesai: Boolean get() = completedSets >= targetSet
    val istirahatText: String get() = "Istirahat ${istirahatDetik} detik"
    val setRepText: String get() = "$targetSet set × $reps"
}

data class HasilLari(
    val id: Int = 0,
    val jarakKm: Double,
    val durasiDetik: Int,
    val kalori: Int,
    val langkah: Int,
    val tanggal: String,
    val waktu: String
) {
    val durasiText: String get() {
        val m = durasiDetik / 60
        val s = durasiDetik % 60
        return "${m}m ${s}s"
    }
    val paceText: String get() {
        if (jarakKm <= 0) return "--'--\""
        val paceS = (durasiDetik / jarakKm).toInt()
        return "${paceS / 60}'${String.format("%02d", paceS % 60)}\""
    }
}
