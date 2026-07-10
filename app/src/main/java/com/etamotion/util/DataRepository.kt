package com.etamotion.util

import com.etamotion.model.Latihan
import com.etamotion.model.Lokasi
import com.etamotion.model.Makanan

object DataRepository {

    val lokasiList = mutableListOf(
        // Balikpapan
        Lokasi(1,  "Stadion Balikpapan", "1.2 km", 1200.0, "Track Lari", "🏟", false, "Balikpapan",
            deskripsi = "Stadion utama di Balikpapan dengan fasilitas track lari sintetis standar internasional. Cocok untuk lari cepat maupun jogging santai di pagi atau sore hari.",
            alamat = "Jl. Syarifuddin Yoes, Balikpapan Selatan",
            fasilitas = listOf("Parkir Luas", "Toilet", "Air Minum", "Lampu Penerangan"),
            latitude = -1.2464, longitude = 116.8941),
        Lokasi(2,  "Pantai Melawai", "2.5 km", 2500.0, "Jogging", "🏖", true, "Balikpapan",
            deskripsi = "Ikon kota Balikpapan dengan pemandangan sunset yang indah. Track lari di pinggir pantai memberikan udara segar yang menenangkan.",
            alamat = "Jl. Sudirman, Prapatan, Balikpapan Kota",
            fasilitas = listOf("Area Parkir", "Pusat Kuliner", "Tempat Duduk"),
            latitude = -1.2789, longitude = 116.8174),
        Lokasi(3,  "GOR Patrich Kluivert", "3.1 km", 3100.0, "Gym & Lap.", "🏋", false, "Balikpapan",
            deskripsi = "Pusat kebugaran lengkap dengan berbagai alat gym dan lapangan indoor. Pilihan tepat untuk latihan kekuatan dan kardio di dalam ruangan.",
            alamat = "Kawasan Balikpapan Baru",
            fasilitas = listOf("Gym", "Locker Room", "Kantin Sehat"),
            latitude = -1.2384, longitude = 116.8722),
        Lokasi(4,  "Taman Bekapai", "0.8 km", 800.0, "Jogging", "🌳", false, "Balikpapan",
            deskripsi = "Taman di tengah kota yang asri dengan air mancur. Memiliki lintasan jogging pendek yang cocok untuk olahraga ringan di sela kesibukan.",
            alamat = "Jl. Sudirman, pusat kota Balikpapan",
            fasilitas = listOf("Wi-Fi Gratis", "Bangku Taman", "Air Mancur"),
            latitude = -1.2687, longitude = 116.8335),
        Lokasi(5,  "Hutan Lindung Sg. Wain", "8.4 km", 8400.0, "Trail Run", "🌲", false, "Balikpapan",
            deskripsi = "Bagi pecinta alam, rute lari di sini sangat menantang dengan medan hutan hujan tropis yang masih alami dan udara yang sangat bersih.",
            alamat = "KM 15, Balikpapan Utara",
            fasilitas = listOf("Pemandu", "Papan Informasi", "Area Konservasi"),
            latitude = -1.1354, longitude = 116.8523),
        Lokasi(6,  "Pantai Banua Patra", "4.0 km", 4000.0, "Jogging", "🏖", false, "Balikpapan",
            deskripsi = "Pantai yang tenang dengan akses jalan yang bagus untuk lari sore sambil menikmati angin laut.",
            alamat = "Jl. Jenderal Sudirman, Balikpapan Kota",
            fasilitas = listOf("Jogging Track", "Parkir", "Warung Terdekat"),
            latitude = -1.2825, longitude = 116.8122),
        Lokasi(7,  "Lapangan Merdeka", "1.8 km", 1800.0, "Lari & Futsal", "⚽", false, "Balikpapan",
            deskripsi = "Tempat kumpul warga Balikpapan untuk berolahraga. Memiliki area rumput yang luas dan aspal keliling yang pas untuk lari.",
            alamat = "Jl. Jenderal Sudirman, Prapatan",
            fasilitas = listOf("Penyewaan Sepatu", "Toilet", "Pedagang Kaki Lima"),
            latitude = -1.2721, longitude = 116.8155),
        
        // Samarinda
        Lokasi(11, "Stadion Palaran", "2.1 km", 2100.0, "Track Lari", "🏟", false, "Samarinda",
            deskripsi = "Kompleks olahraga termegah di Kalimantan Timur. Memiliki berbagai rute lari, dari track stadion hingga jalan aspal yang luas dan sepi kendaraan.",
            alamat = "Palaran, Samarinda Seberang",
            fasilitas = listOf("Stadion Utama", "Gedung Olahraga", "Parkir"),
            latitude = -0.5847, longitude = 117.1472),
        Lokasi(12, "Taman Samarendah", "0.5 km", 500.0, "Jogging", "🌳", true, "Samarinda",
            deskripsi = "Lokasi terpopuler di pusat kota Samarinda. Memiliki lintasan jogging aspal halus mengelilingi taman dengan lampu warna-warni di malam hari.",
            alamat = "Jl. Bhayangkara, Bugis, Samarinda Kota",
            fasilitas = listOf("Jogging Track", "Menara Pandang", "Toilet Umum"),
            latitude = -0.4952, longitude = 117.1439),
        Lokasi(13, "GOR Segiri", "1.5 km", 1500.0, "Gym & Lap.", "🏋", false, "Samarinda",
            deskripsi = "Pusat olahraga yang aktif setiap hari. Selain track lari di luar stadion, tersedia juga area gym dan lapangan tenis.",
            alamat = "Jl. Kesuma Bangsa, Samarinda Kota",
            fasilitas = listOf("Musholla", "Kantin", "Area Parkir"),
            latitude = -0.4891, longitude = 117.1512),
        Lokasi(14, "Polder Air Hitam", "3.2 km", 3200.0, "Jogging", "🌊", false, "Samarinda",
            deskripsi = "Track lari yang mengelilingi kolam retensi air besar. Suasana sejuk di pagi hari dengan angin yang bertiup dari permukaan air.",
            alamat = "Air Hitam, Samarinda Ulu",
            fasilitas = listOf("Lintasan Lari", "Penjual Minuman", "Sewa Sepeda"),
            latitude = -0.4735, longitude = 117.1264),
        Lokasi(15, "Bukit Steling", "4.5 km", 4500.0, "Trail Run", "⛰", false, "Samarinda",
            deskripsi = "Rute lari mendaki yang cukup menguras tenaga namun terbayar dengan pemandangan kota Samarinda dan Sungai Mahakam dari ketinggian.",
            alamat = "Selili, Samarinda Ilir",
            fasilitas = listOf("Spot Foto", "Warung Lokal", "Jalur Pendakian"),
            latitude = -0.5055, longitude = 117.1728),
        Lokasi(16, "Stadion Sempaja", "2.8 km", 2800.0, "Track Lari", "🏃", false, "Samarinda",
            deskripsi = "Kompleks olahraga di Samarinda Utara yang sering digunakan untuk Car Free Day pada hari Minggu.",
            alamat = "Jl. M. Yamin, Sempaja Selatan",
            fasilitas = listOf("Atletik Track", "Gym Center", "Food Court"),
            latitude = -0.4578, longitude = 117.1412),
        Lokasi(17, "Mahakam Riverside", "1.2 km", 1200.0, "Jogging", "🌉", false, "Samarinda",
            deskripsi = "Menawarkan sensasi lari di pinggir Sungai Mahakam. Sangat direkomendasikan saat sore hari.",
            alamat = "Jl. Gajah Mada, Samarinda Kota",
            fasilitas = listOf("Taman", "Bangku", "Pemandangan Jembatan"),
            latitude = -0.5012, longitude = 117.1354)
    )

    val makananList = listOf(
        Makanan(1,  "🥚", "Telur Rebus + Sayur",       "Tinggi protein, cocok sebelum lari pagi",      13, 2,  9,  140, "Protein"),
        Makanan(2,  "🍌", "Pisang + Oatmeal",           "Energi tahan lama untuk aktivitas pagi",       5,  45, 3,  230, "Karbohidrat"),
        Makanan(3,  "🍗", "Ayam Rebus + Nasi Merah",   "Makan siang seimbang pasca-olahraga",          32, 40, 6,  340, "Protein"),
        Makanan(4,  "🥗", "Salad Sayur + Tahu",        "Ringan, kaya serat untuk malam hari",          10, 12, 4,  125, "Recovery"),
        Makanan(5,  "🍠", "Ubi Merah Rebus",           "Karbohidrat kompleks pre-workout alami",       2,  28, 0,  118, "Pre-workout"),
        Makanan(6,  "🥛", "Susu Protein + Pisang",     "Recovery shake setelah latihan berat",         25, 30, 5,  265, "Recovery"),
        Makanan(7,  "🥜", "Kacang Almond + Kurma",     "Snack energi cepat sebelum latihan",           6,  22, 14, 236, "Pre-workout"),
        Makanan(8,  "🐟", "Ikan Tongkol + Tempe",      "Omega-3 tinggi untuk recovery otot",           36, 15, 8,  276, "Protein"),
        Makanan(9,  "🍚", "Nasi + Pecel Sayur",        "Sarapan tradisional kaya serat & vitamin",     8,  55, 5,  297, "Karbohidrat"),
        Makanan(10, "🍋", "Infused Water Lemon Jahe",  "Hidrasi & antiinflamasi pasca olahraga",       0,  3,  0,   12, "Recovery")
    )

    fun getLatihanByGrup(grup: String): List<Latihan> = when (grup) {
        "Dada" -> listOf(
            Latihan(1,  "Push Up Standar",    3, "12 reps", 60, "Dada"),
            Latihan(2,  "Incline Push Up",    3, "15 reps", 45, "Dada"),
            Latihan(3,  "Chest Press",        4, "10 reps", 90, "Dada"),
            Latihan(4,  "Chest Fly",          3, "12 reps", 60, "Dada"),
            Latihan(5,  "Diamond Push Up",    3, "10 reps", 60, "Dada")
        )
        "Kaki" -> listOf(
            Latihan(10, "Squat",              4, "15 reps", 60, "Kaki"),
            Latihan(11, "Lunges",             3, "12 reps per kaki", 45, "Kaki"),
            Latihan(12, "Calf Raise",         3, "20 reps", 30, "Kaki"),
            Latihan(13, "Wall Sit",           3, "30 detik", 45, "Kaki"),
            Latihan(14, "Glute Bridge",       3, "15 reps", 30, "Kaki")
        )
        "Perut" -> listOf(
            Latihan(20, "Sit Up",             3, "20 reps", 30, "Perut"),
            Latihan(21, "Plank",              3, "30 detik", 30, "Perut"),
            Latihan(22, "Leg Raise",          3, "15 reps", 45, "Perut"),
            Latihan(23, "Bicycle Crunch",     3, "20 reps", 30, "Perut"),
            Latihan(24, "Russian Twist",      3, "20 reps", 30, "Perut")
        )
        "Punggung" -> listOf(
            Latihan(30, "Pull Up / Tarikan",  3, "8 reps",  90, "Punggung"),
            Latihan(31, "Superman",           3, "15 reps", 30, "Punggung"),
            Latihan(32, "Deadlift Ringan",    4, "10 reps", 90, "Punggung"),
            Latihan(33, "Seated Row",         3, "12 reps", 60, "Punggung"),
            Latihan(34, "Back Extension",     3, "15 reps", 45, "Punggung")
        )
        "Bahu" -> listOf(
            Latihan(40, "Shoulder Press",     3, "12 reps", 60, "Bahu"),
            Latihan(41, "Lateral Raise",      3, "15 reps", 45, "Bahu"),
            Latihan(42, "Front Raise",        3, "12 reps", 45, "Bahu"),
            Latihan(43, "Upright Row",        3, "10 reps", 60, "Bahu"),
            Latihan(44, "Arnold Press",       3, "10 reps", 75, "Bahu")
        )
        "Lengan" -> listOf(
            Latihan(50, "Bicep Curl",         3, "12 reps", 45, "Lengan"),
            Latihan(51, "Tricep Dip",         3, "12 reps", 45, "Lengan"),
            Latihan(52, "Hammer Curl",        3, "10 reps", 45, "Lengan"),
            Latihan(53, "Tricep Kickback",    3, "12 reps", 45, "Lengan"),
            Latihan(54, "Wrist Curl",         3, "20 reps", 30, "Lengan")
        )
        else -> emptyList()
    }
}
