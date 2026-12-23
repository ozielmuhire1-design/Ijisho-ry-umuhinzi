package rw.ijisho.umuhinzi.data.repository

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import rw.ijisho.umuhinzi.domain.model.DiagnosisRecord
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.atomic.AtomicBoolean

class DiagnosisExecutor(context: Context) {

    private val repository = DiagnosisRepository(
        context.applicationContext
    )

    private val executor: ExecutorService =
        Executors.newSingleThreadExecutor()

    private val mainHandler = Handler(Looper.getMainLooper())
    private val closed = AtomicBoolean(false)

    fun save(
        record: DiagnosisRecord,
        onError: (Exception) -> Unit = {},
        onComplete: (Long) -> Unit
    ) {
        executeSafely(
            operation = { repository.save(record) },
            onError = onError,
            onComplete = onComplete
        )
    }

    fun updateResult(
        id: Long,
        crop: String,
        disease: String,
        confidence: Float?,
        status: String,
        notes: String = "",
        onError: (Exception) -> Unit = {},
        onComplete: (Int) -> Unit
    ) {
        executeSafely(
            operation = {
                repository.updateResult(
                    id,
                    crop,
                    disease,
                    confidence,
                    status,
                    notes
                )
            },
            onError = onError,
            onComplete = onComplete
        )
    }

    fun getAll(
        onError: (Exception) -> Unit = {},
        onComplete: (List<DiagnosisRecord>) -> Unit
    ) {
        executeSafely(
            operation = { repository.getAll() },
            onError = onError,
            onComplete = onComplete
        )
    }

    private fun <T> executeSafely(
        operation: () -> T,
        onError: (Exception) -> Unit,
        onComplete: (T) -> Unit
    ) {
        if (closed.get()) return

        try {
            executor.execute {
                try {
                    val result = operation()

                    mainHandler.post {
                        if (!closed.get()) {
                            onComplete(result)
                        }
                    }
                } catch (error: Exception) {
                    Log.e(
                        "DiagnosisExecutor",
                        "Database operation failed",
                        error
                    )

                    mainHandler.post {
                        if (!closed.get()) {
                            onError(error)
                        }
                    }
                }
            }
        } catch (error: RejectedExecutionException) {
            Log.e(
                "DiagnosisExecutor",
                "Operation rejected",
                error
            )

            mainHandler.post {
                if (!closed.get()) {
                    onError(error)
                }
            }
        }
    }

    fun shutdown() {
        if (!closed.compareAndSet(false, true)) return

        try {
            // Close the database after already queued operations finish.
            executor.execute {
                try {
                    repository.close()
                } catch (error: Exception) {
                    Log.e(
                        "DiagnosisExecutor",
                        "Could not close database",
                        error
                    )
                }
            }

            executor.shutdown()
        } catch (error: RejectedExecutionException) {
            Log.e(
                "DiagnosisExecutor",
                "Executor was already stopped",
                error
            )
        }
    }
}
