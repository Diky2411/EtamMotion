package com.etamotion.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.etamotion.model.HasilLari
import java.text.SimpleDateFormat
import java.util.*

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "etamotion.db"
        const val DATABASE_VERSION = 1

        const val TABLE_LARI = "hasil_lari"
        const val COL_ID = "_id"
        const val COL_JARAK = "jarak_km"
        const val COL_DURASI = "durasi_detik"
        const val COL_KALORI = "kalori"
        const val COL_LANGKAH = "langkah"
        const val COL_TANGGAL = "tanggal"
        const val COL_WAKTU = "waktu"

        const val TABLE_STREAK = "streak_data"
        const val COL_STREAK_TANGGAL = "tanggal"
        const val COL_STREAK_COUNT = "streak_count"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_LARI (
                $COL_ID      INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_JARAK   REAL    NOT NULL DEFAULT 0,
                $COL_DURASI  INTEGER NOT NULL DEFAULT 0,
                $COL_KALORI  INTEGER NOT NULL DEFAULT 0,
                $COL_LANGKAH INTEGER NOT NULL DEFAULT 0,
                $COL_TANGGAL TEXT    NOT NULL,
                $COL_WAKTU   TEXT    NOT NULL
            )
        """)
        db.execSQL("""
            CREATE TABLE $TABLE_STREAK (
                $COL_STREAK_TANGGAL TEXT PRIMARY KEY,
                $COL_STREAK_COUNT   INTEGER NOT NULL DEFAULT 1
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LARI")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_STREAK")
        onCreate(db)
    }

    fun insertRun(jarak: Double, durasiDetik: Int, kalori: Int, langkah: Int): Long {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        val stf = SimpleDateFormat("HH:mm", Locale.getDefault())
        val now = Date()
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_JARAK, jarak)
            put(COL_DURASI, durasiDetik)
            put(COL_KALORI, kalori)
            put(COL_LANGKAH, langkah)
            put(COL_TANGGAL, sdf.format(now))
            put(COL_WAKTU, stf.format(now))
        }
        updateStreak()
        return db.insert(TABLE_LARI, null, values)
    }

    fun getAllRuns(): List<HasilLari> {
        val list = mutableListOf<HasilLari>()
        val db = readableDatabase
        val cursor = db.query(TABLE_LARI, null, null, null, null, null, "$COL_ID DESC")
        cursor.use {
            while (it.moveToNext()) {
                list.add(HasilLari(
                    id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                    jarakKm = it.getDouble(it.getColumnIndexOrThrow(COL_JARAK)),
                    durasiDetik = it.getInt(it.getColumnIndexOrThrow(COL_DURASI)),
                    kalori = it.getInt(it.getColumnIndexOrThrow(COL_KALORI)),
                    langkah = it.getInt(it.getColumnIndexOrThrow(COL_LANGKAH)),
                    tanggal = it.getString(it.getColumnIndexOrThrow(COL_TANGGAL)),
                    waktu = it.getString(it.getColumnIndexOrThrow(COL_WAKTU))
                ))
            }
        }
        return list
    }

    fun deleteRun(id: Int) {
        writableDatabase.delete(TABLE_LARI, "$COL_ID = ?", arrayOf(id.toString()))
    }

    /** Stats for today */
    fun getTodayStats(): Triple<Double, Int, Int> {
        val today = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM($COL_JARAK), SUM($COL_DURASI), SUM($COL_KALORI) FROM $TABLE_LARI WHERE $COL_TANGGAL = ?",
            arrayOf(today)
        )
        var jarak = 0.0; var durasi = 0; var kalori = 0
        cursor.use { if (it.moveToFirst()) { jarak = it.getDouble(0); durasi = it.getInt(1); kalori = it.getInt(2) } }
        return Triple(jarak, durasi, kalori)
    }

    /** Weekly data for chart: list of 7 values (Mon–Sun) */
    fun getWeeklyDistances(): List<Double> {
        val result = MutableList(7) { 0.0 }
        val db = readableDatabase
        val cal = Calendar.getInstance()
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        for (i in 6 downTo 0) {
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val dayStr = sdf.format(cal.time)
            val c = db.rawQuery("SELECT SUM($COL_JARAK) FROM $TABLE_LARI WHERE $COL_TANGGAL = ?", arrayOf(dayStr))
            c.use { if (it.moveToFirst()) result[6 - i] = it.getDouble(0) }
        }
        return result
    }

    fun getCurrentStreak(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT MAX($COL_STREAK_COUNT) FROM $TABLE_STREAK", null)
        var count = 0
        cursor.use { if (it.moveToFirst()) count = it.getInt(0) }
        return count
    }

    private fun updateStreak() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val db = writableDatabase
        val existing = db.rawQuery("SELECT $COL_STREAK_COUNT FROM $TABLE_STREAK WHERE $COL_STREAK_TANGGAL = ?", arrayOf(today))
        if (!existing.moveToFirst()) {
            val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
            val yd = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(yesterday.time)
            val yc = db.rawQuery("SELECT $COL_STREAK_COUNT FROM $TABLE_STREAK WHERE $COL_STREAK_TANGGAL = ?", arrayOf(yd))
            val prevCount = if (yc.moveToFirst()) yc.getInt(0) else 0
            yc.close()
            val cv = ContentValues().apply {
                put(COL_STREAK_TANGGAL, today)
                put(COL_STREAK_COUNT, prevCount + 1)
            }
            db.insert(TABLE_STREAK, null, cv)
        }
        existing.close()
    }
}
