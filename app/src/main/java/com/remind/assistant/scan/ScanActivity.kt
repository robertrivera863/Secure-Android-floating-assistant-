package com.remind.assistant.scan

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.remind.assistant.ai.AiClient
import com.remind.assistant.settings.AiSettingsStore
import com.remind.assistant.ui.theme.ReminAssistantTheme
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

class ScanActivity : ComponentActivity() {

    val cameraExecutor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val settings = AiSettingsStore(this)
        val aiClient = AiClient(settings)

        setContent {
            ReminAssistantTheme {
                ScanScreen(
                    settings = settings,
                    aiClient = aiClient,
                    onCapture = { imageProxy, onText, onError ->
                        runOcr(imageProxy, onText, onError)
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }

    private fun runOcr(
        imageProxy: ImageProxy,
        onText: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            onError("Could not read camera frame.")
            return
        }

        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener { result ->
                val text = result.text.trim()
                imageProxy.close()
                if (text.isBlank()) {
                    onError("No text found. Try better lighting and hold steady.")
                } else {
                    onText(text)
                }
            }
            .addOnFailureListener { error ->
                imageProxy.close()
                onError(error.message ?: "OCR failed.")
            }
    }
}

@Composable
private fun ScanScreen(
    settings: AiSettingsStore,
    aiClient: AiClient,
    onCapture: (ImageProxy, (String) -> Unit, (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var scannedText by remember { mutableStateOf("") }
    var aiAnswer by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var answerAll by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Scan page", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Point at a worksheet, quiz, or notes. Capture text, then ask AI to answer one or all questions.",
            style = MaterialTheme.typography.bodyMedium
        )

        if (!settings.isConfigured()) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(
                    "Add your API key in Settings before using AI answers.",
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (hasCameraPermission) {
            CameraPreview(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                executor = (LocalContext.current as ScanActivity).cameraExecutor,
                onCaptureClick = { imageCapture ->
                    busy = true
                    status = "Reading text..."
                    imageCapture.takePicture(
                        executor,
                        object : ImageCapture.OnImageCapturedCallback() {
                            override fun onCaptureSuccess(image: ImageProxy) {
                                onCapture(
                                    image,
                                    { text ->
                                        scannedText = text
                                        aiAnswer = null
                                        status = "Text captured."
                                        busy = false
                                    },
                                    { error ->
                                        status = error
                                        busy = false
                                    }
                                )
                            }

                            override fun onError(exception: ImageCaptureException) {
                                status = exception.message ?: "Capture failed."
                                busy = false
                            }
                        }
                    )
                }
            )
        } else {
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Text("Allow camera")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !answerAll,
                onClick = { answerAll = false },
                label = { Text("One question") }
            )
            FilterChip(
                selected = answerAll,
                onClick = { answerAll = true },
                label = { Text("All questions") }
            )
        }

        if (scannedText.isNotBlank()) {
            SectionCard(
                title = "Scanned text",
                body = scannedText,
                onCopy = { copyText(context, scannedText) }
            )
        }

        Button(
            onClick = {
                scope.launch {
                    busy = true
                    status = "Asking AI..."
                    aiClient.answerQuestions(scannedText, answerAll)
                        .onSuccess { answer ->
                            aiAnswer = answer
                            status = "AI answer ready."
                        }
                        .onFailure { error ->
                            status = error.message
                        }
                    busy = false
                }
            },
            enabled = scannedText.isNotBlank() && settings.isConfigured() && !busy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (answerAll) "Answer all questions" else "Answer main question")
        }

        aiAnswer?.let { answer ->
            SectionCard(
                title = "AI answer",
                body = answer,
                onCopy = { copyText(context, answer) }
            )
        }

        if (scannedText.isNotBlank() || aiAnswer != null) {
            Button(
                onClick = {
                    scannedText = ""
                    aiAnswer = null
                    status = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear for new page")
            }
        }

        status?.let {
            Text(it, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun CameraPreview(
    modifier: Modifier = Modifier,
    executor: java.util.concurrent.Executor,
    onCaptureClick: (ImageCapture) -> Unit
) {
    val context = LocalContext.current
    val previewView = remember { PreviewView(context) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    LaunchedEffect(Unit) {
        val provider = ProcessCameraProvider.getInstance(context).get()
        val preview = Preview.Builder().build().also {
            it.surfaceProvider = previewView.surfaceProvider
        }
        val capture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
        imageCapture = capture

        provider.unbindAll()
        provider.bindToLifecycle(
            context as ComponentActivity,
            CameraSelector.DEFAULT_BACK_CAMERA,
            preview,
            capture
        )
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        Button(
            onClick = { imageCapture?.let(onCaptureClick) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Capture page")
        }
    }
}

@Composable
private fun SectionCard(title: String, body: String, onCopy: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onCopy) { Text("Copy") }
            }
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun copyText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("study_overlay", text))
    Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
}
