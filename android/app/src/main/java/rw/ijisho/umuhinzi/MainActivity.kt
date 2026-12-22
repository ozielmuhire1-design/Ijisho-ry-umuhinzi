package rw.ijisho.umuhinzi

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import rw.ijisho.umuhinzi.domain.model.DiagnosisRecord
import rw.ijisho.umuhinzi.data.repository.DiagnosisExecutor

class MainActivity : ComponentActivity() {

    private val forest = Color.rgb(16, 41, 29)
    private val green = Color.rgb(32, 139, 80)
    private val cream = Color.rgb(247, 249, 243)
    private val muted = Color.rgb(104, 119, 108)

    private var imageCapture: ImageCapture? = null
    private lateinit var diagnosisExecutor: DiagnosisExecutor

    private val cameraPermission =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                openCamera()
            } else {
                showMessage("Ugomba kwemerera app gukoresha camera.")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = forest
        window.navigationBarColor = forest
        diagnosisExecutor = DiagnosisExecutor(this)
        showHome()
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun showHome() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(cream)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
        }

        root.addView(text("IJISHO RY'UMUHINZI", 23f, forest, true))
        root.addView(text("SMART POCKET CROP DOCTOR", 11f, green, true))

        addSpace(root, 30)

        root.addView(text("Murakaza neza! 🌱", 25f, forest, true))
        root.addView(text(
            "Umufasha wawe mu kumenya ubuzima bw'ibihingwa.",
            15f, muted
        ))

        addSpace(root, 26)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(forest)
        }

        hero.addView(text("🌿", 38f, Color.WHITE))
        hero.addView(text("Crop Health Scanner", 21f, Color.WHITE, true))
        hero.addView(text(
            "Fata ifoto y'ikibabi kugira ngo dutangire kugisuzuma.",
            14f, Color.WHITE
        ))

        addSpace(hero, 20)

        val scanButton = Button(this).apply {
            text = "START CROP SCAN"
            setOnClickListener {
                requestCamera()
            }
        }

        hero.addView(scanButton)
        root.addView(hero)

        addSpace(root, 14)

        val historyButton = Button(this).apply {
            text = "AMATEKA Y'ISUZUMA  •  DIAGNOSIS HISTORY"
            setOnClickListener {
                showHistory()
            }
        }
        root.addView(
            historyButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        addSpace(root, 26)
        root.addView(text("IBIHINGWA DUSHYIGIKIRA", 16f, forest, true))
        addSpace(root, 12)

        val crops = listOf(
            "🌽  Ibigori  •  Maize",
            "🫘  Ibishyimbo  •  Beans",
            "🌿  Imyumbati  •  Cassava",
            "🍅  Inyanya  •  Tomatoes",
            "🥔  Ibirayi  •  Irish potatoes"
        )

        crops.forEach { crop ->
            val item = text(crop, 16f, forest, true)
            item.setPadding(15, 16, 15, 16)
            item.setBackgroundColor(Color.WHITE)

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 9
            root.addView(item, params)
        }

        addSpace(root, 20)
        root.addView(text("OFFLINE-FIRST AGRICULTURAL AI", 12f, green, true))
        root.addView(text(
            "Built to bring crop health intelligence closer to every farmer.",
            13f, muted
        ))

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun showHistory() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(cream)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 24, 22, 24)
        }

        root.addView(text("AMATEKA Y'ISUZUMA", 23f, forest, true))
        root.addView(text(
            "Amafoto wafashe n'uko isuzuma ryayo rihagaze.",
            14f, muted
        ))

        addSpace(root, 18)

        val loading = text("Turimo gufungura amateka...", 15f, muted)
        root.addView(loading)

        val back = Button(this).apply {
            text = "SUBIRA AHABANZA"
            setOnClickListener { showHome() }
        }
        root.addView(back)

        scroll.addView(root)
        setContentView(scroll)

        diagnosisExecutor.getAll { records ->
            root.removeView(loading)

            if (records.isEmpty()) {
                root.addView(text(
                    "Nta foto irabikwa. Fata ifoto y'ikibabi kugira ngo itangire kugaragara hano.",
                    15f, muted
                ))
            } else {
                root.addView(text(
                    "Amafoto yabitswe: ${records.size}",
                    17f, green, true
                ))

                records.forEach { record ->
                    addSpace(root, 10)

                    val date = SimpleDateFormat(
                        "dd/MM/yyyy HH:mm",
                        Locale.getDefault()
                    ).format(Date(record.createdAt))

                    val statusText = when (record.status) {
                        DiagnosisRecord.STATUS_PENDING -> "Itegereje isuzuma rya AI"
                        DiagnosisRecord.STATUS_COMPLETED -> "Isuzuma ryarangiye"
                        DiagnosisRecord.STATUS_INCONCLUSIVE -> "Nta gisubizo gihamye"
                        DiagnosisRecord.STATUS_FAILED -> "Isuzuma ntiryakunze"
                        else -> record.status
                    }

                    val item = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(14, 14, 14, 14)
                        setBackgroundColor(Color.WHITE)
                    }

                    item.addView(text("🌱 $date", 15f, forest, true))
                    item.addView(text(
                        "Igihingwa: ${record.crop}",
                        14f, muted
                    ))
                    item.addView(text(
                        "Indwara: ${record.disease}",
                        14f, muted
                    ))
                    item.addView(text(
                        "Imiterere: $statusText",
                        14f, green, true
                    ))

                    if (record.confidence != null) {
                        item.addView(text(
                            "Confidence: ${(record.confidence * 100).toInt()}%",
                            13f, muted
                        ))
                    }

                    root.addView(
                        item,
                        LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    )
                }
            }
        }
    }

    private fun requestCamera() {
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openCamera() {
        imageCapture = null

        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(forest)
            setPadding(12, 12, 12, 12)
        }

        val heading = text(
            "FOTORA IKIBABI CY'IGIHINGWA",
            19f, Color.WHITE, true
        )
        heading.gravity = Gravity.CENTER
        screen.addView(heading)

        addSpace(screen, 10)

        val previewView = PreviewView(this).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }

        screen.addView(
            previewView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        addSpace(screen, 12)

        val captureButton = Button(this).apply {
            text = "FOTORA IKIBABI"
            isEnabled = false
            setOnClickListener {
                takePhoto()
            }
        }

        screen.addView(
            captureButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        val backButton = Button(this).apply {
            text = "SUBIRA AHABANZA"
            setOnClickListener {
                showHome()
            }
        }

        screen.addView(backButton)
        setContentView(screen)

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }

                val capture = ImageCapture.Builder()
                    .setCaptureMode(
                        ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
                    )
                    .build()

                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    capture
                )

                imageCapture = capture
                captureButton.isEnabled = true

            } catch (e: Exception) {
                showMessage("Camera ntiyafungutse: ${e.message}")
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val capture = imageCapture

        if (capture == null) {
            showMessage("Camera iracyitegura. Ongera ugerageze.")
            return
        }

        val picturesDirectory =
            getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                ?: filesDir

        if (!picturesDirectory.exists()) {
            picturesDirectory.mkdirs()
        }

        val photoFile = File(
            picturesDirectory,
            "ijisho_${System.currentTimeMillis()}.jpg"
        )

        val outputOptions =
            ImageCapture.OutputFileOptions.Builder(photoFile).build()

        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(
                    output: ImageCapture.OutputFileResults
                ) {
                    val record = DiagnosisRecord(
                        imagePath = photoFile.absolutePath,
                        status = DiagnosisRecord.STATUS_PENDING,
                        notes = "Ifoto yafashwe na camera. Itegereje AI model."
                    )

                    diagnosisExecutor.save(record) { id ->
                        if (id > 0) {
                            showMessage("Ifoto yabitswe muri History. Isuzuma rya AI rirategerejwe.")
                            showHistory()
                        } else {
                            showMessage("Ifoto yabitswe, ariko kuyandika muri History byanze.")
                            showHome()
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    showMessage(
                        "Ifoto ntiyafashwe: ${exception.message}"
                    )
                }
            }
        )
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, height)
        )
    }

    override fun onDestroy() {
        if (::diagnosisExecutor.isInitialized) {
            diagnosisExecutor.shutdown()
        }
        super.onDestroy()
    }

    private fun showMessage(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}
