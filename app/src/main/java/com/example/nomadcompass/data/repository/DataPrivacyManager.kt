package com.example.nomadcompass.data.repository

import android.content.Context
import android.database.Cursor
import android.net.Uri
import com.example.nomadcompass.data.local.NomadDatabase
import com.example.nomadcompass.widget.PackingWidgetProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles GDPR / DPDP data portability (JSON export) and right-to-erasure (full local wipe).
 */
@Singleton
class DataPrivacyManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: NomadDatabase,
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend fun exportAllDataAsJson(outputUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val db = database.openHelper.readableDatabase
            val prefs = userPreferencesRepository.preferencesFlow.first()
            val aiConsent = userPreferencesRepository.aiConsentFlow.first()

            val root = JSONObject().apply {
                put("exportedAtEpochMs", System.currentTimeMillis())
                put("app", "NomadCompass")
                put("preferences", JSONObject().apply {
                    put("travelMood", prefs.mood.name)
                    put("travelPace", prefs.pace.name)
                    put("travelBudget", prefs.budget.name)
                    put("dietaryPref", prefs.dietary.name)
                    put("aiCloudConsentGranted", aiConsent)
                })
                put("userProfile", tableToJsonArray(db, "user_profile", redactedColumns = setOf("accessCode")))
                put("trips", tableToJsonArray(db, "trips"))
                put("expenses", tableToJsonArray(db, "expenses"))
                put("itineraryEvents", tableToJsonArray(db, "itinerary_events"))
                put("packingItems", tableToJsonArray(db, "packing_items"))
                put("tripAttachments", tableToJsonArray(db, "trip_attachments"))
            }

            context.contentResolver.openOutputStream(outputUri)?.use { out ->
                out.write(root.toString(2).toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open output stream for export.")
            Unit
        }
    }

    suspend fun deleteAllUserData(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val db = database.openHelper.writableDatabase
            database.runInTransaction {
                listOf(
                    "trip_attachments",
                    "expenses",
                    "packing_items",
                    "itinerary_events",
                    "trips",
                    "user_profile",
                ).forEach { table ->
                    db.execSQL("DELETE FROM $table")
                }
            }
            userPreferencesRepository.clearAll()
            context.filesDir.listFiles()?.forEach { file ->
                if (file.name != "datastore") {
                    file.deleteRecursively()
                }
            }
            PackingWidgetProvider.notifyDataChanged(context)
        }
    }

    private fun tableToJsonArray(
        db: androidx.sqlite.db.SupportSQLiteDatabase,
        tableName: String,
        redactedColumns: Set<String> = emptySet(),
    ): JSONArray {
        val array = JSONArray()
        db.query("SELECT * FROM $tableName").use { cursor ->
            val colCount = cursor.columnCount
            while (cursor.moveToNext()) {
                val obj = JSONObject()
                for (i in 0 until colCount) {
                    val colName = cursor.getColumnName(i)
                    if (colName in redactedColumns) {
                        obj.put(colName, "[REDACTED]")
                        continue
                    }
                    when (cursor.getType(i)) {
                        Cursor.FIELD_TYPE_NULL -> obj.put(colName, JSONObject.NULL)
                        Cursor.FIELD_TYPE_INTEGER -> obj.put(colName, cursor.getLong(i))
                        Cursor.FIELD_TYPE_FLOAT -> obj.put(colName, cursor.getDouble(i))
                        Cursor.FIELD_TYPE_STRING -> obj.put(colName, cursor.getString(i))
                        Cursor.FIELD_TYPE_BLOB -> obj.put(colName, "[BLOB]")
                    }
                }
                array.put(obj)
            }
        }
        return array
    }
}
