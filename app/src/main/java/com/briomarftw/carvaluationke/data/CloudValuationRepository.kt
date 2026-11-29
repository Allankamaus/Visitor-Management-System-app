package com.briomarftw.carvaluationke.data

import android.content.Context
import com.briomarftw.carvaluationke.models.SavedValuationRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class CloudValuationRepository (context: Context){

    private val dbHelper = ValuationDatabaseHelper(context)

    companion object {
        const val FIREBASE_REALTIME_DB_URL = ""
    }

    val isFirebaseConfigured: Boolean
        get() = FIREBASE_REALTIME_DB_URL.startsWith("https://")

    suspend fun saveValuation(record: SavedValuationRecord, isOnline: Boolean): Boolean = withContext(Dispatchers.IO){
        dbHelper.upsertValuation(record.copy(isSynced = false))

        if(isOnline && isFirebaseConfigured){
            val synced = pushRecordToFirebase(record)
            if(synced) {
                dbHelper.markAsSynced(record.id)
                return@withContext true
            }
        }

        false
    }

    suspend fun syncUnsyncedRecords(): Int = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) return@withContext 0
        var syncedCount = 0
        dbHelper.getUnsyncedValuations().forEach { pending ->
            if (pushRecordToFirebase(pending)) {
                dbHelper.markAsSynced(pending.id)
                syncedCount++
            }
        }
        syncedCount
    }
    suspend fun pullCloudRecordsToSQLite(): Int = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured) return@withContext 0
        val endpoint = "${FIREBASE_REALTIME_DB_URL.trimEnd('/')}/valuations.json"
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6000
            readTimeout = 6000
        }
        try {
            if (conn.responseCode !in 200..299) return@withContext 0
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            if (body == "null" || body.isBlank()) return@withContext 0
            val root = JSONObject(body)
            var imported = 0
            root.keys().forEach { key ->
                val obj = root.optJSONObject(key) ?: return@forEach
                val record = SavedValuationRecord(
                    id = key,
                    brand = obj.optString("brand", "Toyota"),
                    modelName = obj.optString("modelName", "Unknown"),
                    year = obj.optInt("year", 2016),
                    mileageKm = obj.optInt("mileageKm", 65000),
                    fuelType = obj.optString("fuelType", "Petrol"),
                    transmission = obj.optString("transmission", "Automatic"),
                    pricingMode = obj.optString("pricingMode", "Kenyan Landed"),
                    estimatedKes = obj.optDouble("estimatedKes", 0.0),
                    lowerKes = obj.optDouble("lowerKes", 0.0),
                    upperKes = obj.optDouble("upperKes", 0.0),
                    isSynced = true,
                    timestampMillis = obj.optLong("timestampMillis", System.currentTimeMillis())
                )
                dbHelper.upsertValuation(record)
                imported++
            }
            imported
        } catch (_: Exception) {
            0
        } finally {
            conn.disconnect()
        }
    }
    private fun pushRecordToFirebase(record: SavedValuationRecord): Boolean {
        val endpoint = "${FIREBASE_REALTIME_DB_URL.trimEnd('/')}/valuations/${record.id}.json"
        val payload = JSONObject().apply {
            put("brand", record.brand)
            put("modelName", record.modelName)
            put("year", record.year)
            put("mileageKm", record.mileageKm)
            put("fuelType", record.fuelType)
            put("transmission", record.transmission)
            put("pricingMode", record.pricingMode)
            put("estimatedKes", record.estimatedKes)
            put("lowerKes", record.lowerKes)
            put("upperKes", record.upperKes)
            put("timestampMillis", record.timestampMillis)
        }.toString()
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"
            doOutput = true
            connectTimeout = 6000
            readTimeout = 6000
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }
        return try {
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        } finally {
            conn.disconnect()
        }
    }
    fun getLocalValuations(): List<SavedValuationRecord> = dbHelper.getAllValuations()
    fun deleteLocalValuation(id: String) = dbHelper.deleteValuation(id)
    fun clearLocalValuations() = dbHelper.clearAll()
}

