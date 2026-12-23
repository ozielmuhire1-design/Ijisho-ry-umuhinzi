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
        validateRecord(record)

        val values = ContentValues().apply {
            put("image_path", record.imagePath)
            put("crop", record.crop)
            put("disease", record.disease)
            putConfidence(record.confidence)
            put("status", record.status)
            put("created_at", record.createdAt)
            put("notes", record.notes)
        }

        return database.writableDatabase.insertOrThrow(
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
                val confidenceIndex =
                    it.getColumnIndexOrThrow("confidence")

                records.add(
                    DiagnosisRecord(
                        id = it.getLong(
                            it.getColumnIndexOrThrow("id")
                        ),
                        imagePath = it.getString(
                            it.getColumnIndexOrThrow("image_path")
                        ),
                        crop = it.getString(
                            it.getColumnIndexOrThrow("crop")
                        ),
                        disease = it.getString(
                            it.getColumnIndexOrThrow("disease")
                        ),
                        confidence = if (it.isNull(confidenceIndex)) {
                            null
                        } else {
                            it.getFloat(confidenceIndex)
                        },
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
        require(id > 0) { "Invalid diagnosis ID." }
        validateText(crop, "Crop")
        validateText(disease, "Disease")
        validateStatus(status)
        validateConfidence(confidence)

        val values = ContentValues().apply {
            put("crop", crop)
            put("disease", disease)
            putConfidence(confidence)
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
        require(id > 0) { "Invalid diagnosis ID." }

        return database.writableDatabase.delete(
            "diagnoses",
            "id = ?",
            arrayOf(id.toString())
        )
    }

    fun close() {
        database.close()
    }

    private fun validateRecord(record: DiagnosisRecord) {
        require(record.imagePath.isNotBlank()) {
            "Image path cannot be empty."
        }
        validateText(record.crop, "Crop")
        validateText(record.disease, "Disease")
        validateStatus(record.status)
        validateConfidence(record.confidence)
        require(record.createdAt > 0) {
            "Invalid diagnosis date."
        }
    }

    private fun validateText(value: String, field: String) {
        require(value.isNotBlank()) {
            "$field cannot be empty."
        }
        require(value.length <= 500) {
            "$field is too long."
        }
    }

    private fun validateStatus(status: String) {
        require(
            status == DiagnosisRecord.STATUS_PENDING ||
            status == DiagnosisRecord.STATUS_COMPLETED ||
            status == DiagnosisRecord.STATUS_INCONCLUSIVE ||
            status == DiagnosisRecord.STATUS_FAILED
        ) {
            "Unsupported diagnosis status."
        }
    }

    private fun validateConfidence(confidence: Float?) {
        if (confidence != null) {
            require(
                confidence.isFinite() &&
                confidence in 0f..1f
            ) {
                "Confidence must be between 0 and 1."
            }
        }
    }

    private fun ContentValues.putConfidence(value: Float?) {
        if (value == null) {
            putNull("confidence")
        } else {
            put("confidence", value)
        }
    }
}
