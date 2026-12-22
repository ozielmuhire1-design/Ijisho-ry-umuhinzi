package rw.ijisho.umuhinzi.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DiagnosisDatabase(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE diagnoses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                image_path TEXT NOT NULL,
                crop TEXT NOT NULL DEFAULT 'unknown',
                disease TEXT NOT NULL DEFAULT 'unknown',
                confidence REAL,
                status TEXT NOT NULL DEFAULT 'pending',
                created_at INTEGER NOT NULL,
                notes TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )

        db.execSQL(
            "CREATE INDEX index_diagnoses_created_at ON diagnoses(created_at)"
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2) {
            // Future database migrations belong here.
        }
    }

    companion object {
        private const val DATABASE_NAME = "ijisho_diagnoses.db"
        private const val DATABASE_VERSION = 1
    }
}
