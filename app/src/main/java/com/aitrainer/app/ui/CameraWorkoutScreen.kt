package com.aitrainer.app.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.aitrainer.app.domain.SquatRepCounter
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import kotlin.math.acos
import kotlin.math.sqrt

@Composable
@OptIn(markerClass = [ExperimentalGetImage::class])
fun CameraWorkoutScreen(
    onSave: (Int, Long) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val counter = remember { SquatRepCounter() }
    val startedAt = remember { System.currentTimeMillis() }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var angle by remember { mutableStateOf<Float?>(null) }
    var reps by remember { mutableIntStateOf(0) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    DisposableEffect(lifecycleOwner, hasPermission) {
        var provider: ProcessCameraProvider? = null
        var detector: PoseDetector? = null
        var disposed = false
        if (hasPermission) {
            val currentDetector = PoseDetection.getClient(PoseDetectorOptions.Builder().build())
            detector = currentDetector
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                if (disposed) return@addListener
                val cameraProvider = cameraProviderFuture.get()
                provider = cameraProvider
                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(previewView.surfaceProvider)
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                analysis.setAnalyzer(ContextCompat.getMainExecutor(context)) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage == null) {
                        imageProxy.close()
                        return@setAnalyzer
                    }
                    val inputImage = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )
                    currentDetector.process(inputImage)
                        .addOnSuccessListener { pose ->
                            val currentAngle = pose?.let(::averageKneeAngle)
                            angle = currentAngle
                            if (currentAngle != null) {
                                counter.onSample(currentAngle)
                                reps = counter.reps
                            }
                        }
                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            }, ContextCompat.getMainExecutor(context))
        }
        onDispose {
            disposed = true
            provider?.unbindAll()
            detector?.close()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Приседания с камерой",
            style = MaterialTheme.typography.headlineSmall
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )
            if (!hasPermission) {
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                    Text(text = "Разрешить камеру")
                }
            }
        }
        Text(text = "Угол колена: ${angle?.let { "%.0f°".format(it) } ?: "—"}")
        Text(
            text = "Повторения: $reps",
            style = MaterialTheme.typography.titleLarge
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    onSave(reps, (System.currentTimeMillis() - startedAt) / 1000)
                },
                enabled = reps > 0,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Сохранить")
            }
            TextButton(
                onClick = onBack,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Назад")
            }
        }
    }
}

private fun averageKneeAngle(pose: Pose): Float? {
    val leftAngle = kneeAngle(
        pose.getPoseLandmark(PoseLandmark.LEFT_HIP),
        pose.getPoseLandmark(PoseLandmark.LEFT_KNEE),
        pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE)
    )
    val rightAngle = kneeAngle(
        pose.getPoseLandmark(PoseLandmark.RIGHT_HIP),
        pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE),
        pose.getPoseLandmark(PoseLandmark.RIGHT_ANKLE)
    )
    return listOfNotNull(leftAngle, rightAngle)
        .takeIf { it.isNotEmpty() }
        ?.average()
        ?.toFloat()
}

private fun kneeAngle(
    hip: PoseLandmark?,
    knee: PoseLandmark?,
    ankle: PoseLandmark?
): Float? {
    if (hip == null || knee == null || ankle == null) return null
    val hipPoint = hip.position
    val kneePoint = knee.position
    val anklePoint = ankle.position
    val abX = hipPoint.x - kneePoint.x
    val abY = hipPoint.y - kneePoint.y
    val cbX = anklePoint.x - kneePoint.x
    val cbY = anklePoint.y - kneePoint.y
    val dot = abX * cbX + abY * cbY
    val magnitude = sqrt((abX * abX + abY * abY).toDouble()) *
        sqrt((cbX * cbX + cbY * cbY).toDouble())
    if (magnitude == 0.0) return null
    val cosine = (dot / magnitude).coerceIn(-1.0, 1.0)
    return Math.toDegrees(acos(cosine)).toFloat()
}
