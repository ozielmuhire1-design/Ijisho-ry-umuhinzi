package rw.ijisho.umuhinzi.ai

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.atomic.AtomicBoolean

class CropDiagnosisExecutor(context: Context) : AutoCloseable {

    private val appContext = context.applicationContext
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val closed = AtomicBoolean(false)

    // The engine is created and used only on the background thread.
    private var engine: CropNetCassavaEngine? = null

    fun diagnoseCassava(
        imageFile: File,
        onError: (Exception) -> Unit = {},
        onComplete: (CropNetPrediction) -> Unit
    ) {
        if (closed.get()) return

        try {
            executor.execute {
                try {
                    check(imageFile.exists() && imageFile.length() > 0) {
                        "Ifoto ntiyabonetse cyangwa irimo ubusa."
                    }

                    val ai = engine ?: CropNetCassavaEngine(appContext)
                        .also { engine = it }

                    val prediction = ai.diagnose(imageFile)

                    mainHandler.post {
                        if (!closed.get()) {
                            onComplete(prediction)
                        }
                    }
                } catch (error: Exception) {
                    mainHandler.post {
                        if (!closed.get()) {
                            onError(error)
                        }
                    }
                }
            }
        } catch (error: RejectedExecutionException) {
            if (!closed.get()) {
                mainHandler.post {
                    if (!closed.get()) onError(error)
                }
            }
        }
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return

        try {
            executor.execute {
                engine?.close()
                engine = null
            }
            executor.shutdown()
        } catch (_: RejectedExecutionException) {
            executor.shutdownNow()
        }
    }
}
