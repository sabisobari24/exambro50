package com.example.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.CyanDeep
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldSecure
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalExamColors
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

@Composable
fun BarcodeScannerScreen(
    schoolName: String,
    onBack: () -> Unit,
    onStartExam: (url: String, title: String) -> Unit,
    onSaveExamLink: (title: String, url: String) -> Unit,
    onUseScannedUrl: (title: String, url: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExamColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val clipboardManager = LocalClipboardManager.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var permissionRequestedOnce by remember { mutableStateOf(false) }
    var isTorchOn by remember { mutableStateOf(false) }
    var scannedCode by remember { mutableStateOf<String?>(null) }
    var scannedFormat by remember { mutableStateOf("QR / Barcode") }
    var customExamTitle by remember { mutableStateOf("Soal Ujian Scan QR") }
    var galleryErrorMsg by remember { mutableStateOf<String?>(null) }

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build()
        BarcodeScanning.getClient(options)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionRequestedOnce = true
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            galleryErrorMsg = null
            try {
                val image = InputImage.fromFilePath(context, uri)
                barcodeScanner.process(image)
                    .addOnSuccessListener { barcodes ->
                        val firstValid = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }
                        if (firstValid != null) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            scannedCode = firstValid.rawValue?.trim()
                            scannedFormat = formatBarcodeType(firstValid.format)
                            customExamTitle = suggestTitleFromCode(firstValid.rawValue ?: "")
                        } else {
                            galleryErrorMsg = "Barcode atau QR tidak ditemukan pada gambar tersebut."
                        }
                    }
                    .addOnFailureListener {
                        galleryErrorMsg = "Gagal memindai gambar. Coba gambar QR yang lebih jelas."
                    }
            } catch (e: Exception) {
                galleryErrorMsg = "Tidak dapat membaca file gambar yang dipilih."
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            barcodeScanner.close()
        }
    }

    BackHandler {
        if (scannedCode != null) {
            scannedCode = null
        } else {
            onBack()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (hasCameraPermission) {
            val cameraController = remember {
                LifecycleCameraController(context).apply {
                    cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                }
            }

            DisposableEffect(lifecycleOwner) {
                val mainExecutor = ContextCompat.getMainExecutor(context)
                cameraController.setImageAnalysisAnalyzer(
                    mainExecutor,
                    MlKitAnalyzer(
                        listOf(barcodeScanner),
                        CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                        mainExecutor
                    ) { result ->
                        if (scannedCode != null) return@MlKitAnalyzer
                        val barcodes = result?.getValue(barcodeScanner)
                        val validBarcode = barcodes?.firstOrNull { !it.rawValue.isNullOrBlank() }
                        if (validBarcode != null) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            scannedCode = validBarcode.rawValue?.trim()
                            scannedFormat = formatBarcodeType(validBarcode.format)
                            customExamTitle = suggestTitleFromCode(validBarcode.rawValue ?: "")
                            galleryErrorMsg = null
                        }
                    }
                )
                cameraController.bindToLifecycle(lifecycleOwner)
                onDispose {
                    cameraController.clearImageAnalysisAnalyzer()
                    cameraController.unbind()
                }
            }

            // Camera Preview
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        controller = cameraController
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Animated Scanner Viewfinder Overlay
            ScannerViewfinderOverlay(
                isPaused = scannedCode != null,
                modifier = Modifier.fillMaxSize()
            )

            // Bottom Hint & Gallery Action (when nothing scanned yet)
            AnimatedVisibility(
                visible = scannedCode == null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.widthIn(max = 500.dp)
                ) {
                    if (galleryErrorMsg != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = galleryErrorMsg!!,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ext.cardContainer.copy(alpha = 0.94f),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ext.cardBorder, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Arahkan kamera ke QR Code / Barcode Soal Ujian",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Mendukung QR Google Form, Link CBT, dan Barcode Token",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        isTorchOn = !isTorchOn
                                        cameraController.enableTorch(isTorchOn)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ext.cardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("scanner_torch_button")
                                ) {
                                    Icon(
                                        imageVector = if (isTorchOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                                        contentDescription = "Senter",
                                        tint = if (isTorchOn) ext.warningContent else ext.accentPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isTorchOn) "Senter On" else "Senter",
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        galleryPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ext.cardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("scanner_gallery_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Image,
                                        contentDescription = "Pilih dari Galeri",
                                        tint = ext.accentPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Dari Galeri",
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Permission Request / Fallback UI
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = ext.cardContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 4.dp),
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .border(1.dp, ext.cardBorder, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(CyanDeep, IndigoDeep))
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Izin Kamera",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Izin Kamera Diperlukan",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Izinkan akses kamera untuk memindai QR Code atau Barcode link soal ujian $schoolName secara langsung.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        if (galleryErrorMsg != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = galleryErrorMsg!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanDeep,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("request_camera_permission_button")
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Aktifkan Kamera Sekarang", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = {
                                galleryPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("permission_fallback_gallery_button")
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = ext.accentPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pilih Gambar QR dari Galeri", color = MaterialTheme.colorScheme.onSurface)
                        }

                        if (permissionRequestedOnce) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                    }
                                    context.startActivity(intent)
                                }
                            ) {
                                Text("Buka Pengaturan Izin Aplikasi", color = ext.accentPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Top Floating Header (Matches Light & Dark Themes cleanly)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ext.cardContainer.copy(alpha = if (hasCameraPermission) 0.92f else 1f),
            shadowElevation = if (ext.isDark) 0.dp else 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .border(1.dp, ext.cardBorder, RoundedCornerShape(20.dp))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ext.cardElevated)
                        .testTag("scanner_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Scan Barcode Soal",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = schoolName,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.accentPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Scanned Result Interactive Sheet
        AnimatedVisibility(
            visible = scannedCode != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            val code = scannedCode.orEmpty()
            val isUrlLike = remember(code) { looksLikeUrl(code) }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ext.cardContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = if (ext.isDark) 0.dp else 8.dp),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(ext.successContent, ext.accentPrimary)),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = ext.successContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Berhasil Dipindai",
                                    tint = ext.successContent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Barcode Soal Terdeteksi!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$scannedFormat • ${if (isUrlLike) "Link Ujian Valid" else "Teks / Token Soal"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.successContent
                            )
                        }

                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(code))
                            },
                            modifier = Modifier.testTag("copy_scanned_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Salin Hasil Scan",
                                tint = ext.accentPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.cardElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, ext.cardBorder, RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = code,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = ext.codeText,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customExamTitle,
                        onValueChange = { customExamTitle = it },
                        label = { Text("Judul Mata Pelajaran / Soal") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = ext.accentPrimary,
                            unfocusedBorderColor = ext.cardBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isUrlLike) {
                        Button(
                            onClick = { onStartExam(code, customExamTitle) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanDeep,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("scanner_start_exam_button")
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("MULAI UJIAN SEKARANG", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onSaveExamLink(customExamTitle, code)
                                    onUseScannedUrl(customExamTitle, code)
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("scanner_save_link_button")
                            ) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = ext.accentPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Simpan Link", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = { scannedCode = null },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("scanner_rescan_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = ext.accentPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Scan Ulang", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { onUseScannedUrl(customExamTitle, code) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyanDeep,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("scanner_use_code_button")
                            ) {
                                Text("Gunakan Kode", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { scannedCode = null },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("scanner_rescan_code_button")
                            ) {
                                Text("Scan Ulang", color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerViewfinderOverlay(
    isPaused: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner_laser")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    Canvas(
        modifier = modifier.graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
        }
    ) {
        val frameSize = minOf(size.width, size.height) * 0.68f
        val left = (size.width - frameSize) / 2f
        val top = (size.height - frameSize) / 2f - size.height * 0.05f
        val cornerRadius = 24.dp.toPx()

        // Dimmed background
        drawRect(color = Color.Black.copy(alpha = 0.58f))

        // Transparent scan cutout
        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(frameSize, frameSize),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            blendMode = BlendMode.Clear
        )

        // Subtle frame border
        drawRoundRect(
            color = Color.White.copy(alpha = 0.35f),
            topLeft = Offset(left, top),
            size = Size(frameSize, frameSize),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Glowing corner brackets
        val bracketLen = 34.dp.toPx()
        val strokeW = 4.5.dp.toPx()
        val bracketColor = if (isPaused) EmeraldSecure else CyanPrimary

        // Top-Left
        drawLine(bracketColor, Offset(left, top + cornerRadius), Offset(left, top + bracketLen), strokeW, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + cornerRadius, top), Offset(left + bracketLen, top), strokeW, StrokeCap.Round)
        // Top-Right
        drawLine(bracketColor, Offset(left + frameSize, top + cornerRadius), Offset(left + frameSize, top + bracketLen), strokeW, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + frameSize - cornerRadius, top), Offset(left + frameSize - bracketLen, top), strokeW, StrokeCap.Round)
        // Bottom-Left
        drawLine(bracketColor, Offset(left, top + frameSize - cornerRadius), Offset(left, top + frameSize - bracketLen), strokeW, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + cornerRadius, top + frameSize), Offset(left + bracketLen, top + frameSize), strokeW, StrokeCap.Round)
        // Bottom-Right
        drawLine(bracketColor, Offset(left + frameSize, top + frameSize - cornerRadius), Offset(left + frameSize, top + frameSize - bracketLen), strokeW, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + frameSize - cornerRadius, top + frameSize), Offset(left + frameSize - bracketLen, top + frameSize), strokeW, StrokeCap.Round)

        // Animated laser line when actively scanning
        if (!isPaused) {
            val laserY = top + 16.dp.toPx() + (frameSize - 32.dp.toPx()) * laserProgress
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, CyanPrimary, Color.White, CyanPrimary, Color.Transparent),
                    startX = left + 12.dp.toPx(),
                    endX = left + frameSize - 12.dp.toPx()
                ),
                start = Offset(left + 12.dp.toPx(), laserY),
                end = Offset(left + frameSize - 12.dp.toPx(), laserY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

private fun looksLikeUrl(raw: String): Boolean {
    val trimmed = raw.trim().lowercase()
    return trimmed.startsWith("http://") ||
        trimmed.startsWith("https://") ||
        trimmed.contains("forms.gle") ||
        trimmed.contains("docs.google.com") ||
        (trimmed.contains(".") && !trimmed.contains(" "))
}

private fun suggestTitleFromCode(raw: String): String {
    val lower = raw.lowercase()
    return when {
        lower.contains("docs.google.com/forms") || lower.contains("forms.gle") -> "Ujian Google Form (Scan QR)"
        lower.contains("http") -> "Soal Ujian Online (Scan QR)"
        else -> "Soal Ujian Scan Barcode"
    }
}

private fun formatBarcodeType(format: Int): String = when (format) {
    Barcode.FORMAT_QR_CODE -> "QR Code"
    Barcode.FORMAT_CODE_128 -> "Barcode Code-128"
    Barcode.FORMAT_CODE_39 -> "Barcode Code-39"
    Barcode.FORMAT_EAN_13 -> "Barcode EAN-13"
    Barcode.FORMAT_PDF417 -> "PDF417"
    Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
    Barcode.FORMAT_AZTEC -> "Aztec Code"
    else -> "Barcode Soal"
}
