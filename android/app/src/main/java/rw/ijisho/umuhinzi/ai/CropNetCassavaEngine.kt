package rw.ijisho.umuhinzi.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToInt

data class CropNetPrediction(
    val diseaseCode: String,
    val diseaseName: String,
    val confidence: Float,
    val isUnknown: Boolean
)

class CropNetCassavaEngine(context: Context) : AutoCloseable {

    companion object {
        private const val MODEL_FILE = "cropnet_cassava.tflite"
        private const val IMAGE_SIZE = 224

        private val LABELS = listOf(
            "cbb",
            "cbsd",
            "cgm",
            "cmd",
            "healthy",
            "unknown"
        )

        private val LABEL_NAMES = listOf(
            "Cassava Bacterial Blight",
            "Cassava Brown Streak Disease",
            "Cassava Green Mite",
            "Cassava Mosaic Disease",
            "Cassava Healthy",
            "Unknown"
        )
    }

    private val interpreter: Interpreter

    init {
        val modelBuffer = context.assets.open(MODEL_FILE).use { stream ->
            val buffer = ByteBuffer.allocateDirect(stream.available())
                .order(ByteOrder.nativeOrder())

            val chunk = ByteArray(8192)
            while (true) {
                val count = stream.read(chunk)
                if (count == -1) break
                buffer.put(chunk, 0, count)
            }

            buffer.rewind()
            buffer
        }

        val createdInterpreter = Interpreter(
            modelBuffer,
            Interpreter.Options().apply {
                setNumThreads(2)
            }
        )

        try {
            validateModel(createdInterpreter)
        } catch (error: Throwable) {
            createdInterpreter.close()
            throw error
        }

        interpreter = createdInterpreter
    }

    private fun validateModel(model: Interpreter) {
        val input = model.getInputTensor(0)
        val output = model.getOutputTensor(0)

        val inputShape = input.shape()
        val outputShape = output.shape()

        require(
            inputShape.contentEquals(intArrayOf(1, 224, 224, 3))
        ) {
            "Model input shape ntiyitezwe: ${inputShape.contentToString()}"
        }

        require(output.numElements() == LABELS.size) {
            "Model igomba kugira outputs 6. Yabonetse: ${outputShape.contentToString()}"
        }

        require(
            input.dataType() == DataType.FLOAT32 ||
            input.dataType() == DataType.UINT8 ||
            input.dataType() == DataType.INT8
        ) {
            "Input data type ntishyigikiwe: ${input.dataType()}"
        }

        require(output.dataType() == DataType.FLOAT32) {
            "Output data type ntiyitezwe: ${output.dataType()}"
        }
    }

    fun diagnose(imageFile: File): CropNetPrediction {
        require(imageFile.exists() && imageFile.length() > 0) {
            "Ifoto ntibonetse cyangwa irimo ubusa."
        }

        val original = BitmapFactory.decodeFile(imageFile.absolutePath)
            ?: throw IllegalArgumentException("Ifoto ntishobora gusomwa.")

        val resized = Bitmap.createScaledBitmap(
            original,
            IMAGE_SIZE,
            IMAGE_SIZE,
            true
        )

        try {
            val input = prepareInput(resized)
            val output = ByteBuffer.allocateDirect(6 * 4)
                .order(ByteOrder.nativeOrder())

            interpreter.run(input, output)
            output.rewind()

            val scores = FloatArray(6) {
                output.float
            }

            require(scores.all { it.isFinite() }) {
                "AI yasubije imibare itari valid."
            }

            val bestIndex = scores.indices.maxByOrNull {
                scores[it]
            } ?: throw IllegalStateException("AI nta gisubizo yatanze.")

            val confidence = scores[bestIndex]

            require(confidence in 0f..1f) {
                "AI output ntabwo ari probabilities zemewe."
            }

            return CropNetPrediction(
                diseaseCode = LABELS[bestIndex],
                diseaseName = LABEL_NAMES[bestIndex],
                confidence = confidence,
                isUnknown = bestIndex == 5
            )
        } finally {
            if (resized !== original) resized.recycle()
            original.recycle()
        }
    }

    private fun prepareInput(bitmap: Bitmap): ByteBuffer {
        val tensor = interpreter.getInputTensor(0)
        val type = tensor.dataType()
        val quantization = tensor.quantizationParams()

        val bytesPerPixel = if (type == DataType.FLOAT32) 4 else 1

        val buffer = ByteBuffer.allocateDirect(
            IMAGE_SIZE * IMAGE_SIZE * 3 * bytesPerPixel
        ).order(ByteOrder.nativeOrder())

        val pixels = IntArray(IMAGE_SIZE * IMAGE_SIZE)

        bitmap.getPixels(
            pixels,
            0,
            IMAGE_SIZE,
            0,
            0,
            IMAGE_SIZE,
            IMAGE_SIZE
        )

        for (pixel in pixels) {
            val channels = intArrayOf(
                (pixel shr 16) and 0xFF,
                (pixel shr 8) and 0xFF,
                pixel and 0xFF
            )

            for (channel in channels) {
                when (type) {
                    DataType.FLOAT32 -> buffer.putFloat(channel.toFloat())

                    DataType.UINT8 -> buffer.put(channel.toByte())

                    DataType.INT8 -> {
                        require(quantization.scale > 0f) {
                            "Model INT8 quantization parameters ntizwi."
                        }

                        val quantized =
                            (channel / quantization.scale).roundToInt() +
                                quantization.zeroPoint

                        buffer.put(
                            quantized.coerceIn(-128, 127).toByte()
                        )
                    }

                    else -> error("Input type ntishyigikiwe.")
                }
            }
        }

        buffer.rewind()
        return buffer
    }

    override fun close() {
        interpreter.close()
    }
}
