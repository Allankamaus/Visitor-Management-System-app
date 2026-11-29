package com.briomarftw.carvaluationke.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.briomarftw.carvaluationke.models.SavedValuationRecord

class ValuationDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_VALUATIONS (
                id TEXT PRIMARY KEY,
                brand TEXT NOT NULL,
                model_name TEXT NOT NULL,
                manufacture_year INTEGER NOT NULL,
                mileage_km INTEGER NOT NULL,
                fuel_type TEXT NOT NULL,
                transmission TEXT NOT NULL,
                pricing_mode TEXT NOT NULL,
                estimated_kes REAL NOT NULL,
                lower_kes REAL NOT NULL,
                upper_kes REAL NOT NULL,
                is_synced INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        seedBenchmarks(db)
    }

    private fun seedBenchmarks(db: SQLiteDatabase) {
        val samples = listOf(
            SavedValuationRecord(
                id = "seed-premio-2018",
                brand = "Toyota",
                modelName = "Toyota Premio (NZT / ZRT)",
                year = 2018,
                mileageKm = 72_000,
                fuelType = "Petrol",
                transmission = "Automatic",
                pricingMode = "Kenyan Landed",
                estimatedKes = 2_180_000.0,
                lowerKes = 2_005_600.0,
                upperKes = 2_354_400.0,
                isSynced = true
            ),
            SavedValuationRecord(
                id = "seed-forester-2019",
                brand = "Subaru & Euro",
                modelName = "Subaru Forester",
                year = 2019,
                mileageKm = 68_000,
                fuelType = "Petrol",
                transmission = "Automatic",
                pricingMode = "Kenyan Landed",
                estimatedKes = 3_620_000.0,
                lowerKes = 3_330_400.0,
                upperKes = 3_909_600.0,
                isSynced = true
            )
        )
        samples.forEach { record ->
            db.insertWithOnConflict(TABLE_VALUATIONS, null, record.toContentValues(), SQLiteDatabase.CONFLICT_IGNORE)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_VALUATIONS")
        onCreate(db)
    }

    fun upsertValuation(record: SavedValuationRecord) {
        writableDatabase.insertWithOnConflict(
            TABLE_VALUATIONS,
            null,
            record.toContentValues(),
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getAllValuations(): List<SavedValuationRecord> {
        val list = mutableListOf<SavedValuationRecord>()
        readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_VALUATIONS ORDER BY created_at DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    SavedValuationRecord(
                        id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        brand = cursor.getString(cursor.getColumnIndexOrThrow("brand")),
                        modelName = cursor.getString(cursor.getColumnIndexOrThrow("model_name")),
                        year = cursor.getInt(cursor.getColumnIndexOrThrow("manufacture_year")),
                        mileageKm = cursor.getInt(cursor.getColumnIndexOrThrow("mileage_km")),
                        fuelType = cursor.getString(cursor.getColumnIndexOrThrow("fuel_type")),
                        transmission = cursor.getString(cursor.getColumnIndexOrThrow("transmission")),
                        pricingMode = cursor.getString(cursor.getColumnIndexOrThrow("pricing_mode")),
                        estimatedKes = cursor.getDouble(cursor.getColumnIndexOrThrow("estimated_kes")),
                        lowerKes = cursor.getDouble(cursor.getColumnIndexOrThrow("lower_kes")),
                        upperKes = cursor.getDouble(cursor.getColumnIndexOrThrow("upper_kes")),
                        isSynced = cursor.getInt(cursor.getColumnIndexOrThrow("is_synced")) == 1,
                        timestampMillis = cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))
                    )
                )
            }
        }
        return list
    }

    fun getUnsyncedValuations(): List<SavedValuationRecord> =
        getAllValuations().filter { !it.isSynced }

    fun markAsSynced(id: String) {
        val cv = ContentValues().apply { put("is_synced", 1) }
        writableDatabase.update(TABLE_VALUATIONS, cv, "id = ?", arrayOf(id))
    }

    fun deleteValuation(id: String) {
        writableDatabase.delete(TABLE_VALUATIONS, "id = ?", arrayOf(id))
    }

    fun clearAll() {
        writableDatabase.delete(TABLE_VALUATIONS, null, null)
    }

    private fun SavedValuationRecord.toContentValues(): ContentValues = ContentValues().apply {
        put("id", id)
        put("brand", brand)
        put("model_name", modelName)
        put("manufacture_year", year)
        put("mileage_km", mileageKm)
        put("fuel_type", fuelType)
        put("transmission", transmission)
        put("pricing_mode", pricingMode)
        put("estimated_kes", estimatedKes)
        put("lower_kes", lowerKes)
        put("upper_kes", upperKes)
        put("is_synced", if (isSynced) 1 else 0)
        put("created_at", timestampMillis)
    }

    companion object {
        private const val DB_NAME = "car_valuations_ke.db"
        private const val DB_VERSION = 1
        private const val TABLE_VALUATIONS = "valuations"
    }
}