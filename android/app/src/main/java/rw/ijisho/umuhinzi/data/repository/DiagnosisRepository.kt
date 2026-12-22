package rw.ijisho.umuhinzi.data.repository

import android.content.ContentValues
import android.content.Context
import rw.ijisho.umuhinzi.data.local.DiagnosisDatabase
import rw.ijisho.umuhinzi.domain.model.DiagnosisRecord

class DiagnosisRepository(context: Context) {

    private val database = DiagnosisDatabase(
        context.applicationContext
    )

    fun save(record: DiagnosisRecord): Long {
        val values = ContentValues().apply {
            put("image_path", record.imagePath)
            put("crop", record.crop)
            put("disease", record.disease)
            put("confidence", record.confidence)
            put("status", record.status)
            put("created_at", record.createdAt)
            put("notes", record.notes)
        }

        return database.writableDatabase.insert(
            "diagnoses",
            null,
            values
        )
    }

    fun getAll(): List<DiagnosisRecord> {
        val records = mutableListOf<DiagnosisRecord>()

        val cursor = database.readableDatabase.query(
            "diagnoses",
            null,
            null,
            null,
            null,
            null,
            "created_at DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                records.add(
                    DiagnosisRecord(
                        id = it.getLong(it.getColumnIndexOrThrow("id")),
                        imagePath = it.getString(
                            it.getColumnIndexOrThrow("image_path")
                        ),
                        crop = it.getString(
                            it.getColumnIndexOrThrow("crop")
                        ),
                        disease = it.getString(
                            it.getColumnIndexOrThrow("disease")
                        ),
                        confidence = if (
                            it.isNull(it.getColumnIndexOrThrow("confidence"))
                        ) null else it.getFloat(
                            it.getColumnIndexOrThrow("confidence")
                        ),
                        status = it.getString(
                            it.getColumnIndexOrThrow("status")
                        ),
                        createdAt = it.getLong(
                            it.getColumnIndexOrThrow("created_at")
                        ),
                        notes = it.getString(
                            it.getColumnIndexOrThrow("notes")
                        )
                    )
                )
            }
        }

        return records
    }

    fun updateResult(
        id: Long,
        crop: String,
        disease: String,
        confidence: Float?,
        status: String,
        notes: String = ""
    ): Int {
        val values = ContentValues().apply {
            put("crop", crop)
            put("disease", disease)
            if (confidence == null) {
                putNull("confidence")
            } else {
                put("confidence", confidence)
            }
            put("status", status)
            put("notes", notes)
        }

        return database.writableDatabase.update(
            "diagnoses",
            values,
            "id = ?",
            arrayOf(id.toString())
        )
    }

    fun delete(id: Long): Int {
        return database.writableDatabase.delete(
            "diagnoses",
            "id = ?",
            arrayOf(id.toString())
        )
    }

    fun close() {
        database.close()
    }
}
