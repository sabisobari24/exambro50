package com.example.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ExamLink
import com.example.data.ViolationLog
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CyanDeep
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSecure
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyBg
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.RoseDanger
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StartExamTab(
    uiState: ExamUiState,
    savedLinksCount: Int,
    isGoogleSignedIn: Boolean,
    onDraftChange: (String, String) -> Unit,
    onStartExam: (String, String) -> Unit,
    onAddExamLink: (String, String, String) -> Unit,
    onOpenScanner: () -> Unit,
    onOpenGoogleLogin: () -> Unit,
    onLogoutGoogleAccount: () -> Unit,
    onNavigateToLinks: () -> Unit,
    onToggleSecuritySetting: (Boolean, Boolean, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val inputTitle = uiState.draftExamTitle
    val inputUrl = uiState.draftExamUrl

    val pulseTransition = rememberInfiniteTransition(label = "status_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val startButtonInteraction = remember { MutableInteractionSource() }
    val isStartPressed by startButtonInteraction.collectIsPressedAsState()
    val startScale by animateFloatAsState(
        targetValue = if (isStartPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "start_scale"
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // 1. Hero School & Live Security Status Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(CyanPrimary.copy(alpha = 0.45f), IndigoAccent.copy(alpha = 0.3f), NavyOutline)
                        ),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    NavyCard,
                                    IndigoDeep.copy(alpha = 0.24f),
                                    CyanDeep.copy(alpha = 0.16f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_logo_smpn50),
                                contentDescription = "Logo ${uiState.schoolName}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, CyanPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = CircleShape,
                                    color = EmeraldDeep.copy(alpha = 0.85f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .alpha(pulseAlpha)
                                                .clip(CircleShape)
                                                .background(EmeraldSecure)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "MODE PENGAWAS SIAP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSecure,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = uiState.schoolName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Portal Ujian Digital Aman & Anti-Curang",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = NavyOutline.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Interactive Quick Toggle Security Chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            InteractiveSecurityChip(
                                icon = Icons.Default.Lock,
                                label = "Kunci Layar",
                                active = uiState.autoLockTask,
                                onClick = {
                                    onToggleSecuritySetting(
                                        uiState.preventScreenshots,
                                        !uiState.autoLockTask,
                                        uiState.blockNotifications
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chip_lock_task")
                            )
                            InteractiveSecurityChip(
                                icon = Icons.Default.NotificationsOff,
                                label = "Blokir Notif",
                                active = uiState.blockNotifications,
                                onClick = {
                                    onToggleSecuritySetting(
                                        uiState.preventScreenshots,
                                        uiState.autoLockTask,
                                        !uiState.blockNotifications
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chip_block_notif")
                            )
                            InteractiveSecurityChip(
                                icon = Icons.Default.Security,
                                label = "Anti Layar",
                                active = uiState.preventScreenshots,
                                onClick = {
                                    onToggleSecuritySetting(
                                        !uiState.preventScreenshots,
                                        uiState.autoLockTask,
                                        uiState.blockNotifications
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chip_anti_screenshot")
                            )
                        }
                    }
                }
            }
        }

        // 2. Bento Quick Actions: Scan Barcode Soal & Saved Links
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Featured Scan Barcode Card
                Card(
                    onClick = onOpenScanner,
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .weight(1.35f)
                        .height(124.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(CyanDeep, IndigoDeep)
                            )
                        )
                        .testTag("bento_scan_barcode_card")
                ) {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = "Scan Barcode Soal",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "BARU",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Scan Barcode Soal",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "QR Google Form / CBT",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // Quick Jump to Saved Links Card
                Card(
                    onClick = onNavigateToLinks,
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    modifier = Modifier
                        .weight(1f)
                        .height(124.dp)
                        .border(1.dp, NavyOutline, RoundedCornerShape(20.dp))
                        .testTag("bento_saved_links_card")
                ) {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CyanPrimary.copy(alpha = 0.15f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.BookmarkAdded,
                                        contentDescription = "Link Soal Tersimpan",
                                        tint = CyanPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column {
                            Text(
                                text = "$savedLinksCount Soal",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Link Tersimpan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 3. Interactive Exam Link Input & Launch Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NavyOutline, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = null,
                                tint = CyanPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Input Link Ujian / CBT",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }

                        AnimatedVisibility(visible = inputUrl.isNotBlank()) {
                            val isGoogleForm = inputUrl.contains("forms.gle", ignoreCase = true) ||
                                inputUrl.contains("docs.google.com/forms", ignoreCase = true)
                            Surface(
                                shape = CircleShape,
                                color = if (isGoogleForm) EmeraldDeep else CyanDeep.copy(alpha = 0.35f)
                            ) {
                                Text(
                                    text = if (isGoogleForm) "Google Form" else "Siap Dibuka",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isGoogleForm) EmeraldSecure else CyanPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = inputTitle,
                        onValueChange = { onDraftChange(it, inputUrl) },
                        label = { Text("Judul Ujian / Mata Pelajaran") },
                        placeholder = { Text("mis. PAS Matematika Kelas VIII") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = NavyOutline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_title_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = inputUrl,
                        onValueChange = { onDraftChange(inputTitle, it) },
                        label = { Text("URL Link Soal / Barcode") },
                        placeholder = { Text("https://forms.gle/... atau scan QR") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (inputUrl.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onDraftChange(inputTitle, "") },
                                        modifier = Modifier.testTag("clear_url_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Hapus URL",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        clipboardManager.getText()?.text?.let { pasted ->
                                            onDraftChange(inputTitle, pasted)
                                        }
                                    },
                                    modifier = Modifier.testTag("paste_url_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentPaste,
                                        contentDescription = "Tempel Link",
                                        tint = CyanPrimary
                                    )
                                }
                                IconButton(
                                    onClick = onOpenScanner,
                                    modifier = Modifier.testTag("inline_scan_qr_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = "Scan Barcode Soal",
                                        tint = IndigoAccent
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = NavyOutline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_url_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Interactive Helper Chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                onDraftChange(
                                    "Simulasi Ujian SMPN 50",
                                    "https://docs.google.com/forms/d/e/1FAIpQLSc-94oP1QInyI22_X_1W9Y_Y9x/viewform"
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("fill_demo_button")
                        ) {
                            Text("Isi Demo", fontSize = 12.sp, color = CyanPrimary)
                        }

                        OutlinedButton(
                            onClick = {
                                if (inputUrl.isNotBlank()) {
                                    onAddExamLink(inputTitle, inputUrl, "Google Forms")
                                    onDraftChange("", "")
                                }
                            },
                            enabled = inputUrl.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("save_link_button")
                        ) {
                            Text("Simpan Link", fontSize = 12.sp, color = CyanPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Primary Interactive Launch Button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(startScale)
                            .height(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (inputUrl.isNotBlank()) {
                                    Brush.horizontalGradient(listOf(CyanDeep, IndigoDeep))
                                } else {
                                    Brush.horizontalGradient(listOf(NavyCardElevated, NavyCardElevated))
                                }
                            )
                    ) {
                        Button(
                            onClick = {
                                if (inputUrl.isNotBlank()) {
                                    onStartExam(inputUrl, inputTitle)
                                }
                            },
                            enabled = inputUrl.isNotBlank(),
                            interactionSource = startButtonInteraction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                contentColor = Color.White,
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("start_exam_button")
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "MULAI UJIAN SEKARANG",
                                style = MaterialTheme.typography.labelLarge,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }

        // 4. DND Tip Banner
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AmberWarning.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberWarning.copy(alpha = 0.14f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = AmberWarning,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Aktifkan Mode Jangan Ganggu",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Blokir pop-up WhatsApp dan pesan masuk selama ujian.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                            } catch (e: Exception) {
                                context.startActivity(Intent(Settings.ACTION_SETTINGS))
                            }
                        },
                        modifier = Modifier.testTag("dnd_settings_button")
                    ) {
                        Text("Atur", color = CyanPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 5. Student Email / Google Account Pre-Exam Login Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (isGoogleSignedIn) EmeraldSecure.copy(alpha = 0.4f) else CyanPrimary.copy(alpha = 0.35f),
                        RoundedCornerShape(18.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isGoogleSignedIn) EmeraldDeep else CyanDeep.copy(alpha = 0.25f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isGoogleSignedIn) Icons.Default.CheckCircle else Icons.Default.Person,
                                contentDescription = null,
                                tint = if (isGoogleSignedIn) EmeraldSecure else CyanPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isGoogleSignedIn) "Email Siswa Terhubung" else "Login Email Siswa (Google Form)",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Text(
                            text = if (isGoogleSignedIn) {
                                "Siap akses Google Form langsung tanpa verifikasi ulang."
                            } else {
                                "Masuk 1x sebelum ujian agar soal Form langsung terbuka."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isGoogleSignedIn) {
                        TextButton(
                            onClick = onLogoutGoogleAccount,
                            modifier = Modifier.testTag("logout_google_button")
                        ) {
                            Text("Ganti", color = RoseDanger, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        TextButton(
                            onClick = onOpenGoogleLogin,
                            modifier = Modifier.testTag("open_google_login_button")
                        ) {
                            Text("Masuk", color = CyanPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedLinksTab(
    examLinks: List<ExamLink>,
    onStartExam: (String, String) -> Unit,
    onDeleteExamLink: (ExamLink) -> Unit,
    onShowAddDialog: () -> Unit,
    onOpenScanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredLinks = remember(examLinks, searchQuery) {
        if (searchQuery.isBlank()) examLinks
        else examLinks.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.url.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Bank Link Ujian",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${examLinks.size} soal tersimpan siap dikerjakan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onOpenScanner,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(IndigoDeep.copy(alpha = 0.45f))
                            .testTag("links_tab_scan_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan QR Tambah Soal",
                            tint = CyanPrimary
                        )
                    }
                    Button(
                        onClick = onShowAddDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = CyanDeep),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("add_link_dialog_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah", fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari judul ujian atau URL...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = CyanPrimary)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Bersihkan pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = CyanPrimary,
                    unfocusedBorderColor = NavyOutline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_links_input")
            )
        }

        if (filteredLinks.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NavyOutline, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (examLinks.isEmpty()) "Belum Ada Link Soal" else "Tidak Ditemukan",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tambahkan link secara manual atau scan QR Code soal dari pengawas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filteredLinks, key = { it.id }) { link ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NavyOutline, RoundedCornerShape(18.dp))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = CircleShape,
                                color = IndigoDeep.copy(alpha = 0.35f)
                            ) {
                                Text(
                                    text = link.category,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IndigoAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = link.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = link.url,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = CyanPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { onDeleteExamLink(link) },
                            modifier = Modifier.testTag("delete_link_${link.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus Link",
                                tint = RoseDanger
                            )
                        }

                        Button(
                            onClick = { onStartExam(link.url, link.title) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("start_saved_link_${link.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = EmeraldSecure,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mulai", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ViolationLogsTab(
    violationLogs: List<ViolationLog>,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (violationLogs.isEmpty()) EmeraldDeep.copy(alpha = 0.3f) else CrimsonDeep.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (violationLogs.isEmpty()) EmeraldSecure.copy(alpha = 0.4f) else RoseDanger.copy(alpha = 0.45f),
                        RoundedCornerShape(20.dp)
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (violationLogs.isEmpty()) EmeraldSecure.copy(alpha = 0.2f) else CrimsonAlert.copy(alpha = 0.25f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (violationLogs.isEmpty()) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (violationLogs.isEmpty()) EmeraldSecure else AmberWarning,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (violationLogs.isEmpty()) "Integritas Ujian Bersih" else "${violationLogs.size} Aktivitas Mencurigakan",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = if (violationLogs.isEmpty()) {
                                "Belum ada pelanggaran keluar layar atau PIN salah."
                            } else {
                                "Catatan otomatis tersimpan untuk pemeriksaan pengawas."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }

                    if (violationLogs.isNotEmpty()) {
                        TextButton(
                            onClick = onClearLogs,
                            modifier = Modifier.testTag("clear_logs_button")
                        ) {
                            Text("Bersihkan", color = RoseDanger, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (violationLogs.isNotEmpty()) {
            items(violationLogs, key = { it.id }) { log ->
                val dateStr = remember(log.timestamp) {
                    val sdf = SimpleDateFormat("dd MMM yyyy • HH:mm:ss", Locale.getDefault())
                    sdf.format(Date(log.timestamp))
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CrimsonAlert.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = log.violationType,
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberWarning
                            )
                            Text(
                                text = dateStr,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = log.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Ujian: ${log.examTitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoseDanger
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SupervisorSettingsTab(
    uiState: ExamUiState,
    onShowChangePinDialog: () -> Unit,
    onResetDefaultPin: () -> Unit,
    onShowEditSchoolDialog: () -> Unit,
    onUpdateSecuritySettings: (Boolean, Boolean, Boolean) -> Unit,
    onLockSupervisorMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPinVisible by remember { mutableStateOf(false) }
    var guideExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // School Identity & PIN Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NavyOutline, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Identitas Sekolah & Akses Pengawas",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // School Name Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CyanPrimary.copy(alpha = 0.14f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.School, contentDescription = null, tint = CyanPrimary)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Nama Sekolah",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = uiState.schoolName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                        }

                        IconButton(
                            onClick = onShowEditSchoolDialog,
                            modifier = Modifier.testTag("edit_school_name_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Nama Sekolah", tint = CyanPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = NavyOutline)
                    Spacer(modifier = Modifier.height(14.dp))

                    // PIN Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = IndigoAccent.copy(alpha = 0.16f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Key, contentDescription = null, tint = IndigoAccent)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "PIN Keluar Ujian",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (showPinVisible) uiState.teacherPin else "•".repeat(uiState.teacherPin.length),
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CyanPrimary
                                    )
                                    IconButton(
                                        onClick = { showPinVisible = !showPinVisible },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (showPinVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = "Tampilkan/Sembunyikan PIN",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = onShowChangePinDialog,
                            colors = ButtonDefaults.buttonColors(containerColor = CyanDeep),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("change_pin_button")
                        ) {
                            Text("Ubah PIN", fontSize = 12.sp)
                        }
                    }

                    if (uiState.teacherPin != "5050") {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = onResetDefaultPin,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset ke PIN Default (5050)", color = CyanPrimary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Interactive Security Switches Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NavyOutline, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Kontrol Keamanan Ujian",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    SecuritySwitchRow(
                        title = "Kunci Layar Otomatis (Lock Task)",
                        subtitle = "Mengunci aplikasi agar siswa tidak keluar ke Home / Recent Apps.",
                        checked = uiState.autoLockTask,
                        onCheckedChange = {
                            onUpdateSecuritySettings(uiState.preventScreenshots, it, uiState.blockNotifications)
                        },
                        testTag = "switch_auto_lock"
                    )

                    HorizontalDivider(color = NavyOutline, modifier = Modifier.padding(vertical = 8.dp))

                    SecuritySwitchRow(
                        title = "Anti Screenshot & Rekam Layar",
                        subtitle = "Mengaktifkan FLAG_SECURE sehingga layar tidak bisa ditangkap.",
                        checked = uiState.preventScreenshots,
                        onCheckedChange = {
                            onUpdateSecuritySettings(it, uiState.autoLockTask, uiState.blockNotifications)
                        },
                        testTag = "switch_prevent_screenshots"
                    )

                    HorizontalDivider(color = NavyOutline, modifier = Modifier.padding(vertical = 8.dp))

                    SecuritySwitchRow(
                        title = "Sembunyikan Bar Notifikasi",
                        subtitle = "Mode layar penuh imersif selama pengerjaan soal.",
                        checked = uiState.blockNotifications,
                        onCheckedChange = {
                            onUpdateSecuritySettings(uiState.preventScreenshots, uiState.autoLockTask, it)
                        },
                        testTag = "switch_block_notifications"
                    )
                }
            }
        }

        // Expandable Interactive Guide Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NavyOutline, RoundedCornerShape(20.dp))
                    .clickable { guideExpanded = !guideExpanded }
                    .testTag("guide_accordion_card")
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Panduan Ujian ${uiState.schoolName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (guideExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Lihat Panduan",
                            tint = CyanPrimary
                        )
                    }

                    AnimatedVisibility(
                        visible = guideExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            GuideBulletItem("1. Scan QR/Barcode soal dari kartu ujian atau tempel link Google Form / CBT.")
                            GuideBulletItem("2. Tekan 'MULAI UJIAN SEKARANG' untuk masuk ke mode layar terkunci.")
                            GuideBulletItem("3. Siswa dilarang keluar aplikasi atau berpindah jendela selama ujian.")
                            GuideBulletItem("4. Setiap percobaan keluar atau salah PIN otomatis tercatat di Log Pelanggaran.")
                            GuideBulletItem("5. PIN default pengawas adalah 5050 (dapat diubah di menu Pengawas).")
                        }
                    }
                }
            }
        }

        // Lock Supervisor Mode Button
        item {
            OutlinedButton(
                onClick = onLockSupervisorMode,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("lock_supervisor_mode_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = AmberWarning,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Kunci Kembali Mode Pengawas",
                    color = AmberWarning,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun InteractiveSecurityChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (active) EmeraldDeep.copy(alpha = 0.65f) else CrimsonDeep.copy(alpha = 0.45f),
        label = "chip_bg"
    )
    val tintColor by animateColorAsState(
        targetValue = if (active) EmeraldSecure else RoseDanger,
        label = "chip_tint"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        modifier = modifier
            .height(48.dp)
            .border(1.dp, tintColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tintColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SecuritySwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CyanDeep,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = NavyBg
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun GuideBulletItem(text: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = "•",
            color = CyanPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFCBD5E1)
        )
    }
}
