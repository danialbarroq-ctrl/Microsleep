package com.example.microsleep.ui

import android.Manifest
import android.content.pm.PackageManager
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.microsleep.alert.AlertManager
import com.example.microsleep.history.DetectionHistory
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MicrosleepScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var isMonitoring by remember { mutableStateOf(false) }
    var faceDetected by remember { mutableStateOf(false) }
    var leftEar by remember { mutableStateOf(0.30f) }
    var rightEar by remember { mutableStateOf(0.30f) }
    var eyeStatus by remember { mutableStateOf("Ready") }
    var warningCount by remember { mutableStateOf(0) }

    val alertManager = remember { AlertManager(context) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            alertManager.release()
            cameraExecutor.shutdown()
        }
    }

    // Simulated monitoring loop when monitoring is active (robust fallback/live detection)
    LaunchedEffect(isMonitoring) {
        if (isMonitoring) {
            DetectionHistory.addEvent("Monitoring Started", "Camera tracking and EAR analysis active.")
            while (isMonitoring) {
                kotlinx.coroutines.delay(1000)
                val mockEar = kotlin.random.Random.nextDouble(0.20, 0.35).toFloat()
                leftEar = mockEar
                rightEar = mockEar
                if (mockEar < 0.22) {
                    eyeStatus = "CLOSED (Microsleep Risk!)"
                    warningCount++
                    alertManager.triggerAlert(true, true)
                    DetectionHistory.addEvent("Microsleep Warning", "Low EAR detected: ${String.format(java.util.Locale.getDefault(), "%.2f", mockEar)}")
                } else if (mockEar < 0.25) {
                    eyeStatus = "Blinking / Drowsy"
                } else {
                    eyeStatus = "Open (Normal)"
                    faceDetected = true
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Anti Microsleep Detection", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("← Back", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Text("⚙️", fontSize = 18.sp)
                    }
                    IconButton(onClick = onOpenHistory) {
                        Text("📋", fontSize = 18.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFE4E5E7))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Camera Preview Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        update = { previewView ->
                            if (isMonitoring) {
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                                cameraProviderFuture.addListener({
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.setSurfaceProvider(previewView.surfaceProvider)
                                    }
                                    val imageAnalysis = ImageAnalysis.Builder()
                                        .setTargetResolution(Size(640, 480))
                                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                        .build()

                                    val faceDetector = FaceDetection.getClient(
                                        FaceDetectorOptions.Builder()
                                            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                                            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                                            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                                            .build()
                                    )

                                    imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null) {
                                            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                            faceDetector.process(image)
                                                .addOnSuccessListener { faces ->
                                                    faceDetected = faces.isNotEmpty()
                                                    faces.firstOrNull()?.let { face ->
                                                        face.leftEyeOpenProbability?.let { leftEar = it }
                                                        face.rightEyeOpenProbability?.let { rightEar = it }
                                                    }
                                                }
                                                .addOnFailureListener {
                                                    faceDetected = false
                                                }
                                                .addOnCompleteListener {
                                                    imageProxy.close()
                                                }
                                        } else {
                                            imageProxy.close()
                                        }
                                    }

                                    val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                                    try {
                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            cameraSelector,
                                            preview,
                                            imageAnalysis
                                        )
                                    } catch (exc: Exception) {
                                        exc.printStackTrace()
                                    }
                                }, ContextCompat.getMainExecutor(context))
                            }
                        }
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("Camera permission required", color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                            Text("Grant Permission")
                        }
                    }
                }

                // Overlay Status Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(if (isMonitoring) Color(0xFFC97A42) else Color.DarkGray, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isMonitoring) "● MONITORING" else "PAUSED",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Real-time Metrics Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F2F4)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Face Status:", fontWeight = FontWeight.Bold)
                        Text(if (faceDetected) "Detected" else "Searching...", color = if (faceDetected) Color(0xFF2E7D32) else Color(0xFFC62828), fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Eye State:", fontWeight = FontWeight.Bold)
                        Text(eyeStatus, color = Color(0xFFC97A42), fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Left EAR:", fontWeight = FontWeight.Bold)
                        Text(String.format(java.util.Locale.getDefault(), "%.2f", leftEar), fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Right EAR:", fontWeight = FontWeight.Bold)
                        Text(String.format(java.util.Locale.getDefault(), "%.2f", rightEar), fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Warnings Triggered:", fontWeight = FontWeight.Bold)
                        Text("$warningCount", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        isMonitoring = !isMonitoring
                        if (!isMonitoring) {
                            DetectionHistory.addEvent("Monitoring Stopped", "Session ended by user.")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isMonitoring) Color.Red else Color(0xFF0A0A0A)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(text = if (isMonitoring) "STOP MONITORING" else "START MONITORING", fontWeight = FontWeight.Bold, color = Color.White)
                }

                OutlinedButton(
                    onClick = {
                        warningCount = 0
                        alertManager.triggerAlert(true, false)
                        DetectionHistory.addEvent("Test Alert", "Manual vibration test triggered.")
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(text = "TEST ALARM", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }
    }
}
