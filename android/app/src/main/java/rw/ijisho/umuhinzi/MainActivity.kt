package rw.ijisho.umuhinzi

import android.Manifest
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
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.app.AlertDialog
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import rw.ijisho.umuhinzi.ai.CropDiagnosisExecutor
import rw.ijisho.umuhinzi.ai.CropNetPrediction
import rw.ijisho.umuhinzi.data.repository.DiagnosisExecutor
import rw.ijisho.umuhinzi.domain.model.DiagnosisRecord
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val forest = Color.rgb(16, 41, 29)
    private val green = Color.rgb(32, 139, 80)
    private val cream = Color.rgb(247, 249, 243)
    private val muted = Color.rgb(104, 119, 108)

    private var imageCapture: ImageCapture? = null
    private var cameraProvider: ProcessCameraProvider? = null

    private lateinit var diagnosisExecutor: DiagnosisExecutor
    private lateinit var cropDiagnosisExecutor: CropDiagnosisExecutor

    private var selectedCrop = "cassava"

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

    private val galleryPicker =
        registerForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                importGalleryImage(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = forest
        window.navigationBarColor = forest

        diagnosisExecutor = DiagnosisExecutor(this)
        cropDiagnosisExecutor = CropDiagnosisExecutor(this)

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

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, height)
        )
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            setOnClickListener { action() }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
    }

    private fun showHome() {
        cameraProvider?.unbindAll()
        imageCapture = null

        val scroll = ScrollView(this).apply {
            setBackgroundColor(cream)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
        }

        root.addView(text("IJISHO RY'UMUHINZI", 25f, forest, true))
        root.addView(text("SMART POCKET CROP DOCTOR", 12f, green, true))

        addSpace(root, 28)

        root.addView(text("Murakaza neza! 🌱", 25f, forest, true))
        root.addView(
            text(
                "Umufasha wawe mu gusuzuma ubuzima bw'ibihingwa.",
                15f,
                muted
            )
        )

        addSpace(root, 22)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 22, 20, 22)
            setBackgroundColor(forest)
        }

        hero.addView(text("🌿", 38f, Color.WHITE))
        hero.addView(text("AI CROP HEALTH SCANNER", 20f, Color.WHITE, true))
        hero.addView(
            text(
                "Fata ifoto y'ikibabi cyangwa uhitemo ifoto iri muri telefone.",
                14f,
                Color.WHITE
            )
        )

        addSpace(hero, 15)

        val cameraButton = Button(this).apply {
            text = "FOTORA IKIBABI"
            setOnClickListener {
                chooseCrop("camera")
            }
        }
        hero.addView(cameraButton)

        val galleryButton = Button(this).apply {
            text = "HITAMO IFOTO MURI GALLERY"
            setOnClickListener {
                chooseCrop("gallery")
            }
        }
        hero.addView(galleryButton)

        root.addView(hero)

        addSpace(root, 18)

        addButton(root, "AMATEKA Y'ISUZUMA  •  DIAGNOSIS HISTORY") {
            showHistory()
        }

        addSpace(root, 24)

        root.addView(text("IBIHINGWA DUSHYIGIKIRA", 17f, forest, true))
        addSpace(root, 10)

        val crops = listOf(
            "🌽  Ibigori  •  Maize",
            "🫘  Ibishyimbo  •  Beans",
            "🌿  Imyumbati  •  Cassava",
            "🍅  Inyanya  •  Tomatoes",
            "🥔  Ibirayi  •  Irish potatoes"
        )

        crops.forEach { crop ->
            val item = text(crop, 16f, forest, true)
            item.setPadding(15, 15, 15, 15)
            item.setBackgroundColor(Color.WHITE)

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 8
            root.addView(item, params)
        }

        addSpace(root, 15)

        root.addView(
            text(
                "AI MODEL IRIHO UBU: CASSAVA ONLY",
                13f,
                green,
                true
            )
        )
        root.addView(
            text(
                "AI y'ibindi bihingwa ntirashyirwamo. Ntituzakoresha model y'imyumbati ku bigori, ibishyimbo cyangwa ibindi bihingwa.",
                13f,
                muted
            )
        )

        addSpace(root, 18)

        root.addView(
            text(
                "Ibisubizo bya AI ni ubufasha bw'ibanze, si isuzuma ryemejwe n'umuhanga mu buhinzi.",
                12f,
                muted
            )
        )

        addDeveloperBranding(root)

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun chooseCrop(source: String) {
        val crops = arrayOf(
            "Ibigori • Maize",
            "Ibishyimbo • Beans",
            "Imyumbati • Cassava",
            "Inyanya • Tomatoes",
            "Ibirayi • Irish potatoes"
        )

        AlertDialog.Builder(this)
            .setTitle("Hitamo igihingwa")
            .setItems(crops) { _, which ->
                if (which != 2) {
                    showMessage(
                        "AI model y'iki gihingwa ntirashyirwamo. Ubu AI isuzuma imyumbati gusa."
                    )
                    return@setItems
                }

                selectedCrop = "cassava"

                if (source == "camera") {
                    requestCamera()
                } else {
                    galleryPicker.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                }
            }
            .setNegativeButton("REKA", null)
            .show()
    }

    private fun requestCamera() {
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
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
            "FOTORA IKIBABI CY'IMYUMBATI",
            19f,
            Color.WHITE,
            true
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
            setOnClickListener { takePhoto() }
        }
        screen.addView(captureButton)

        val backButton = Button(this).apply {
            text = "SUBIRA AHABANZA"
            setOnClickListener { showHome() }
        }
        screen.addView(backButton)

        setContentView(screen)

        val providerFuture = ProcessCameraProvider.getInstance(this)

        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider

                val preview = Preview.Builder()
                    .build()
                    .also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                val capture = ImageCapture.Builder()
                    .setCaptureMode(
                        ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
                    )
                    .build()

                provider.unbindAll()

                provider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    capture
                )

                imageCapture = capture
                captureButton.isEnabled = true

            } catch (error: Exception) {
                showMessage("Camera ntiyafungutse: ${error.message}")
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun createPhotoFile(prefix: String): File {
        val directory =
            getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                ?: filesDir

        if (!directory.exists() && !directory.mkdirs()) {
            throw IllegalStateException("Ntibyashobotse gukora folder y'amafoto.")
        }

        return File(
            directory,
            "${prefix}_${System.currentTimeMillis()}.jpg"
        )
    }

    private fun takePhoto() {
        val capture = imageCapture

        if (capture == null) {
            showMessage("Camera iracyitegura. Ongera ugerageze.")
            return
        }

        val photoFile = try {
            createPhotoFile("ijisho_camera")
        } catch (error: Exception) {
            showMessage(error.message ?: "Ntibyashobotse kubika ifoto.")
            return
        }

        val options = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        capture.takePicture(
            options,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(
                    output: ImageCapture.OutputFileResults
                ) {
                    cameraProvider?.unbindAll()
                    imageCapture = null
                    startDiagnosis(photoFile)
                }

                override fun onError(exception: ImageCaptureException) {
                    showMessage("Ifoto ntiyafashwe: ${exception.message}")
                }
            }
        )
    }

    private fun importGalleryImage(uri: android.net.Uri) {
        try {
            val photoFile = createPhotoFile("ijisho_gallery")
            val input = contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Ntibyashobotse gusoma ifoto.")

            input.use { source ->
                photoFile.outputStream().use { destination ->
                    source.copyTo(destination)
                }
            }

            if (photoFile.length() == 0L) {
                photoFile.delete()
                throw IllegalStateException("Ifoto wahisemo irimo ubusa.")
            }

            startDiagnosis(photoFile)

        } catch (error: Exception) {
            showMessage("Ifoto ntiyafungutse: ${error.message}")
        }
    }

    private fun startDiagnosis(photoFile: File) {
        val waiting = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(25, 35, 25, 35)
            setBackgroundColor(cream)
        }

        waiting.addView(
            text("IJISHO RY'UMUHINZI", 23f, forest, true)
        )
        addSpace(waiting, 18)
        waiting.addView(
            text("AI irimo gusuzuma ifoto...", 19f, green, true)
        )
        waiting.addView(
            text(
                "Tegereza gato. Ntufunge app.",
                14f,
                muted
            )
        )

        setContentView(waiting)

        val record = DiagnosisRecord(
            imagePath = photoFile.absolutePath,
            crop = selectedCrop,
            disease = "pending",
            status = DiagnosisRecord.STATUS_PENDING,
            notes = "Ifoto yabitswe. Isuzuma rya offline AI ririmo gutangira."
        )

        diagnosisExecutor.save(
            record,
            onError = { error ->
                showMessage("Kubika ifoto byanze: ${error.message}")
                showHome()
            }
        ) { id ->
            if (id <= 0) {
                showMessage("Ifoto ntiyabitswe muri history.")
                showHome()
                return@save
            }

            cropDiagnosisExecutor.diagnoseCassava(
                photoFile,
                onError = { error ->
                    val note =
                        "AI yananiwe gusuzuma ifoto: ${error.message ?: "Ikosa ritazwi"}"

                    diagnosisExecutor.updateResult(
                        id = id,
                        crop = selectedCrop,
                        disease = "Isuzuma ryatsinzwe",
                        confidence = null,
                        status = DiagnosisRecord.STATUS_FAILED,
                        notes = note,
                        onComplete = {
                            showFailure(note)
                        },
                        onError = {
                            showFailure(note)
                        }
                    )
                }
            ) { prediction ->
                savePrediction(id, prediction)
            }
        }
    }

    private fun savePrediction(
        id: Long,
        prediction: CropNetPrediction
    ) {
        val lowScoreThreshold = 0.60f

        val inconclusive =
            prediction.isUnknown ||
            prediction.confidence < lowScoreThreshold

        val status = if (inconclusive) {
            DiagnosisRecord.STATUS_INCONCLUSIVE
        } else {
            DiagnosisRecord.STATUS_COMPLETED
        }

        val disease = if (prediction.isUnknown) {
            "Unknown - AI ntiyamenye indwara"
        } else {
            prediction.diseaseName
        }

        val notes = buildString {
            append(
                "Ikoreshwa rya CropNet cassava model. Model yatojwe ku mashusho yo muri Uganda; "
            )
            append(
                "ntiraremezwa mu igerageza ryihariye ry'imirima yo mu Rwanda. "
            )
            append(
                "Igipimo cya 60% ni umupaka w'agateganyo wo kwirinda kwemeza igisubizo kidafite imbaraga; "
            )
            append("si igipimo cyemejwe n'ubushakashatsi bwo mu Rwanda.")
        }

        diagnosisExecutor.updateResult(
            id = id,
            crop = selectedCrop,
            disease = disease,
            confidence = prediction.confidence,
            status = status,
            notes = notes,
            onError = { error ->
                showMessage("AI yarangije ariko kubika igisubizo byanze: ${error.message}")
                showResult(prediction, inconclusive, false)
            }
        ) { rowsUpdated ->
            showResult(
                prediction,
                inconclusive,
                rowsUpdated > 0
            )
        }
    }

    private fun showFailure(message: String) {
        val root = createPage()

        root.addView(text("ISUZUMA NTIRYAKUNZE", 22f, forest, true))
        addSpace(root, 15)
        root.addView(text(message, 15f, muted))
        addSpace(root, 15)
        root.addView(
            text(
                "Gerageza indi foto isobanutse y'ikibabi, cyangwa ubaze umuhanga mu buhinzi.",
                14f,
                muted
            )
        )

        addButton(root, "SUBIRA AHABANZA") { showHome() }
        setPage(root)
    }

    private fun showResult(
        prediction: CropNetPrediction,
        inconclusive: Boolean,
        saved: Boolean
    ) {
        val root = createPage()

        root.addView(text("IGISUBIZO CYA AI", 23f, forest, true))
        addSpace(root, 15)

        val resultTitle = if (inconclusive) {
            "IGISUBIZO NTICYEJWE"
        } else if (prediction.diseaseCode == "healthy") {
            "IKIBABI KIGARAGAZA KO GIFITE UBUZIMA"
        } else {
            "IBIMENYETSO BYASHOBORA KUBA INDIWARA"
        }

        root.addView(
            text(
                resultTitle,
                19f,
                if (inconclusive) Color.rgb(170, 100, 20) else green,
                true
            )
        )

        addSpace(root, 12)

        root.addView(text("Igihingwa: Imyumbati • Cassava", 15f, forest))
        root.addView(
            text(
                "AI yagaragaje: ${prediction.diseaseName}",
                17f,
                forest,
                true
            )
        )
        root.addView(
            text(
                "AI score: ${(prediction.confidence * 100).toInt()}%",
                15f,
                muted
            )
        )

        addSpace(root, 15)

        root.addView(
            text(
                guidanceFor(prediction.diseaseCode, inconclusive),
                15f,
                forest
            )
        )

        addSpace(root, 18)

        root.addView(
            text(
                "ICYITONDERWA CY'INGENZI",
                15f,
                Color.rgb(170, 100, 20),
                true
            )
        )

        root.addView(
            text(
                "Iki ni igitekerezo cya model ya AI, si icyemezo cy'umuhanga. Model yatojwe ku mashusho yo muri Uganda kandi ntirageragezwa bihagije mu Rwanda. AI score si igipimo cyizewe cy'amahirwe yo kuba indwara ihari.",
                13f,
                muted
            )
        )

        addSpace(root, 12)

        root.addView(
            text(
                if (saved) {
                    "Igisubizo cyabitswe muri History."
                } else {
                    "Icyitonderwa: igisubizo nticyabitswe neza muri History."
                },
                13f,
                if (saved) green else Color.RED,
                true
            )
        )

        addSpace(root, 18)

        addButton(root, "REBA AMATEKA Y'ISUZUMA") {
            showHistory()
        }

        addButton(root, "SUBIRA AHABANZA") {
            showHome()
        }

        addDeveloperBranding(root)

        setPage(root)
    }

    private fun guidanceFor(
        code: String,
        inconclusive: Boolean
    ): String {
        if (inconclusive) {
            return """
                AI ntiyatanze igisubizo gihagije.

                • Fata indi foto y'ikibabi kigaragara neza.
                • Irinde igicucu n'ifoto itagaragaza neza ibimenyetso.
                • Reba niba ibimenyetso bigaragara no ku bindi bibabi.
                • Baza umukozi ushinzwe ubuhinzi mbere yo gufata icyemezo cyo kuvura.
            """.trimIndent()
        }

        return when (code) {
            "cbb" -> """
                Cassava Bacterial Blight (CBB)

                Icyo wakora:
                • Koresha imbuto z'imyumbati zituruka ku bimera bizima.
                • Irinde kwimura ibice by'igihingwa gishobora kuba kirwaye.
                • Sukura ibikoresho ukoresha mu murima.
                • Saba umukozi w'ubuhinzi kugenzura igihingwa mbere yo gufata ingamba zo kukivura.
            """.trimIndent()

            "cbsd" -> """
                Cassava Brown Streak Disease (CBSD)

                Icyo wakora:
                • Koresha ibice byo gutera biva ku myumbati izima.
                • Ntukwirakwize ibice byo gutera biva ku gihingwa gikekwa ko kirwaye.
                • Saba umukozi w'ubuhinzi kugenzura ibimenyetso ku mababi no ku mizi.
            """.trimIndent()

            "cgm" -> """
                Cassava Green Mite (CGM)

                Icyo wakora:
                • Reba neza munsi y'amababi n'ibice bishya by'igihingwa.
                • Kurikirana niba ibimenyetso bikomeje kwiyongera.
                • Saba umukozi w'ubuhinzi kugenzura niba koko ari udukoko twa cassava green mite.
                • Ntukoreshe umuti utagiriwe inama n'umuhanga.
            """.trimIndent()

            "cmd" -> """
                Cassava Mosaic Disease (CMD)

                Icyo wakora:
                • Koresha ibice byo gutera biva ku myumbati izima.
                • Irinde gukwirakwiza ibice byo gutera bikekwa ko birwaye.
                • Saba umukozi w'ubuhinzi kugenzura ibimenyetso no kukugira inama ku bwoko bw'imyumbati bwihanganira indwara.
            """.trimIndent()

            "healthy" -> """
                AI yagaragaje ikibabi gisa n'ikizima.

                • Komeza kugenzura ibihingwa byawe buri gihe.
                • Koresha ibice byo gutera bizima.
                • Niba hari ibindi bimenyetso ku gihingwa, saba umukozi w'ubuhinzi kukigenzura.
            """.trimIndent()

            else -> "Nta nama yihariye iboneka kuri iki gisubizo. Saba umukozi w'ubuhinzi kugenzura igihingwa."
        }
    }


    private fun addDeveloperBranding(parent: LinearLayout) {
        addSpace(parent, 22)

        val divider = View(this).apply {
            setBackgroundColor(Color.rgb(210, 220, 210))
        }
        parent.addView(
            divider,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                1
            )
        )

        addSpace(parent, 12)
        parent.addView(
            text("Developed by MUHIRE Technologies", 14f, forest, true)
        )
        parent.addView(
            text("Founder & Developer: MUHIRE Oziel", 12f, muted)
        )
        parent.addView(
            text("IJISHO RY'UMUHINZI • Smart Pocket Crop Doctor", 11f, muted)
        )
    }

    private fun createPage(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 25, 22, 25)
            setBackgroundColor(cream)
        }
    }

    private fun setPage(root: LinearLayout) {
        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun showHistory() {
        cameraProvider?.unbindAll()
        imageCapture = null

        val root = createPage()

        root.addView(text("AMATEKA Y'ISUZUMA", 23f, forest, true))
        root.addView(
            text(
                "Amafoto n'ibisubizo by'isuzuma rya AI.",
                14f,
                muted
            )
        )

        addSpace(root, 15)

        val loading = text("Turimo gufungura amateka...", 15f, muted)
        root.addView(loading)

        addButton(root, "SUBIRA AHABANZA") { showHome() }
        setPage(root)

        diagnosisExecutor.getAll(
            onError = { error ->
                showMessage("Amateka ntiyafungutse: ${error.message}")
            }
        ) { records ->
            root.removeView(loading)

            if (records.isEmpty()) {
                root.addView(
                    text(
                        "Nta foto irabikwa. Tangira isuzuma kugira ngo amateka agaragare hano.",
                        15f,
                        muted
                    )
                )
            } else {
                root.addView(
                    text(
                        "Amafoto yabitswe: ${records.size}",
                        17f,
                        green,
                        true
                    )
                )

                records.forEach { record ->
                    addSpace(root, 12)

                    val date = SimpleDateFormat(
                        "dd/MM/yyyy HH:mm",
                        Locale.getDefault()
                    ).format(Date(record.createdAt))

                    val statusText = when (record.status) {
                        DiagnosisRecord.STATUS_PENDING -> "Itegereje AI"
                        DiagnosisRecord.STATUS_COMPLETED -> "Isuzuma ryarangiye"
                        DiagnosisRecord.STATUS_INCONCLUSIVE -> "Igisubizo nticyizewe"
                        DiagnosisRecord.STATUS_FAILED -> "Isuzuma ryatsinzwe"
                        else -> record.status
                    }

                    val item = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(14, 14, 14, 14)
                        setBackgroundColor(Color.WHITE)
                    }

                    item.addView(text(date, 15f, forest, true))
                    item.addView(
                        text("Igihingwa: ${record.crop}", 14f, muted)
                    )
                    item.addView(
                        text("Igisubizo: ${record.disease}", 14f, forest)
                    )
                    item.addView(
                        text("Imiterere: $statusText", 14f, green, true)
                    )

                    if (record.confidence != null) {
                        item.addView(
                            text(
                                "AI score: ${(record.confidence * 100).toInt()}%",
                                13f,
                                muted
                            )
                        )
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

    override fun onDestroy() {
        if (::cropDiagnosisExecutor.isInitialized) {
            cropDiagnosisExecutor.close()
        }

        if (::diagnosisExecutor.isInitialized) {
            diagnosisExecutor.shutdown()
        }

        cameraProvider?.unbindAll()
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
