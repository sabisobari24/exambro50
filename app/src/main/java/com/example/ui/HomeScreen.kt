package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ExamLink
import com.example.data.ViolationLog
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanDeep
import com.example.ui.theme.LocalExamColors
import com.example.ui.theme.ThemeMode
import com.example.util.NetworkStatus

private data class HomeNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: ExamUiState,
    examLinks: List<ExamLink>,
    violationLogs: List<ViolationLog>,
    networkStatus: NetworkStatus,
    onRefreshNetwork: () -> Unit,
    onUpdateThemeMode: (ThemeMode) -> Unit,
    onToggleThemeQuick: () -> Unit,
    onDraftChange: (String, String) -> Unit,
    onStartExam: (String, String) -> Unit,
    onAddExamLink: (String, String, String) -> Unit,
    onDeleteExamLink: (ExamLink) -> Unit,
    onUpdateTeacherPin: (String) -> Unit,
    onResetDefaultPin: () -> Unit,
    onUpdateSchoolName: (String) -> Unit,
    onUpdateSecuritySettings: (Boolean, Boolean, Boolean) -> Unit,
    onClearLogs: () -> Unit,
    onOpenScanner: () -> Unit,
    isGoogleSignedIn: Boolean,
    onOpenGoogleLogin: () -> Unit,
    onLogoutGoogleAccount: () -> Unit,
    onRequireSupervisorVerification: (() -> Unit) -> Unit,
    onLockSupervisorMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExamColors.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddLinkDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showEditSchoolDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSupervisorUnlocked) {
        if (!uiState.isSupervisorUnlocked && selectedTab == 3) {
            selectedTab = 0
        }
    }

    val openSupervisorTab = {
        onRequireSupervisorVerification {
            selectedTab = 3
        }
    }

    val navItems = remember {
        listOf(
            HomeNavItem("Beranda", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            HomeNavItem("Soal", Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks, "nav_links"),
            HomeNavItem("Log", Icons.Filled.Shield, Icons.Outlined.Shield, "nav_logs"),
            HomeNavItem("Pengawas", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_admin")
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_logo_smpn50),
                                contentDescription = "Logo ${uiState.schoolName}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, ext.accentPrimary.copy(alpha = 0.6f), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = uiState.schoolName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Exam Browser • CBT & Google Form",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.accentPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onToggleThemeQuick,
                            modifier = Modifier.testTag("topbar_theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (ext.isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (ext.isDark) "Aktifkan Mode Terang" else "Aktifkan Mode Gelap",
                                tint = ext.warningContent
                            )
                        }
                        IconButton(
                            onClick = onOpenScanner,
                            modifier = Modifier.testTag("topbar_scan_qr_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan Barcode Soal",
                                tint = ext.accentPrimary
                            )
                        }
                        IconButton(
                            onClick = openSupervisorTab,
                            modifier = Modifier.testTag("topbar_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Mode Pengawas",
                                tint = if (uiState.isSupervisorUnlocked) ext.successContent else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                    )
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 6.dp
                    ) {
                        navItems.forEachIndexed { index, item ->
                            val selected = selectedTab == index
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (index == 3) {
                                        openSupervisorTab()
                                    } else {
                                        selectedTab = index
                                    }
                                },
                                icon = {
                                    NavItemBadgeIcon(
                                        index = index,
                                        selected = selected,
                                        item = item,
                                        linksCount = examLinks.size,
                                        violationsCount = violationLogs.size
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ext.accentPrimary,
                                    selectedTextColor = ext.accentPrimary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        navItems.forEachIndexed { index, item ->
                            val selected = selectedTab == index
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (index == 3) {
                                        openSupervisorTab()
                                    } else {
                                        selectedTab = index
                                    }
                                },
                                icon = {
                                    NavItemBadgeIcon(
                                        index = index,
                                        selected = selected,
                                        item = item,
                                        linksCount = examLinks.size,
                                        violationsCount = violationLogs.size
                                    )
                                },
                                label = { Text(item.label, fontSize = 11.sp) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ext.accentPrimary,
                                    selectedTextColor = ext.accentPrimary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "home_tab_transition",
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxSize()
                    ) { tabIndex ->
                        when (tabIndex) {
                            0 -> StartExamTab(
                                uiState = uiState,
                                savedLinksCount = examLinks.size,
                                isGoogleSignedIn = isGoogleSignedIn,
                                networkStatus = networkStatus,
                                onRefreshNetwork = onRefreshNetwork,
                                onDraftChange = onDraftChange,
                                onStartExam = onStartExam,
                                onAddExamLink = onAddExamLink,
                                onOpenScanner = onOpenScanner,
                                onOpenGoogleLogin = onOpenGoogleLogin,
                                onLogoutGoogleAccount = onLogoutGoogleAccount,
                                onNavigateToLinks = { selectedTab = 1 },
                                onToggleSecuritySetting = { screenshots, lockTask, notifications ->
                                    onRequireSupervisorVerification {
                                        onUpdateSecuritySettings(screenshots, lockTask, notifications)
                                    }
                                }
                            )

                            1 -> SavedLinksTab(
                                examLinks = examLinks,
                                onStartExam = onStartExam,
                                onDeleteExamLink = onDeleteExamLink,
                                onShowAddDialog = { showAddLinkDialog = true },
                                onOpenScanner = onOpenScanner
                            )

                            2 -> ViolationLogsTab(
                                violationLogs = violationLogs,
                                onClearLogs = {
                                    onRequireSupervisorVerification {
                                        onClearLogs()
                                    }
                                }
                            )

                            else -> if (uiState.isSupervisorUnlocked) {
                                SupervisorSettingsTab(
                                    uiState = uiState,
                                    onShowChangePinDialog = { showChangePinDialog = true },
                                    onResetDefaultPin = onResetDefaultPin,
                                    onShowEditSchoolDialog = { showEditSchoolDialog = true },
                                    onUpdateSecuritySettings = onUpdateSecuritySettings,
                                    onUpdateThemeMode = onUpdateThemeMode,
                                    onLockSupervisorMode = {
                                        onLockSupervisorMode()
                                        selectedTab = 0
                                    }
                                )
                            } else {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp)
                                ) {
                                    Button(
                                        onClick = openSupervisorTab,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CyanDeep,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text("Verifikasi PIN Pengawas")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Link Dialog
    if (showAddLinkDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newUrl by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddLinkDialog = false },
            title = {
                Text(
                    "Tambah Link Ujian Baru",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            containerColor = ext.cardContainer,
            shape = RoundedCornerShape(22.dp),
            text = {
                Column {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Judul Ujian") },
                        placeholder = { Text("mis. Ujian IPA Terpadu") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = ext.accentPrimary,
                            unfocusedBorderColor = ext.cardBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newUrl,
                        onValueChange = { newUrl = it },
                        label = { Text("URL Link Google Form / CBT") },
                        placeholder = { Text("https://forms.gle/...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = ext.accentPrimary,
                            unfocusedBorderColor = ext.cardBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newUrl.isNotBlank()) {
                            onAddExamLink(newTitle, newUrl, "Google Forms")
                            showAddLinkDialog = false
                        }
                    },
                    enabled = newUrl.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanDeep,
                        contentColor = Color.White
                    )
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLinkDialog = false }) {
                    Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // Change PIN Dialog
    if (showChangePinDialog) {
        var newPin by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            title = {
                Text(
                    "Ubah PIN Pengawas",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            containerColor = ext.cardContainer,
            shape = RoundedCornerShape(22.dp),
            text = {
                Column {
                    Text(
                        text = "Masukkan PIN Pengawas Baru (Minimal 4 Angka):",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 12 && it.all { ch -> ch.isDigit() }) newPin = it },
                        label = { Text("PIN Baru") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = ext.accentPrimary,
                            unfocusedBorderColor = ext.cardBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPin.length >= 4) {
                            onUpdateTeacherPin(newPin)
                            showChangePinDialog = false
                        }
                    },
                    enabled = newPin.length >= 4,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanDeep,
                        contentColor = Color.White
                    )
                ) {
                    Text("Simpan PIN")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePinDialog = false }) {
                    Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // Edit School Name Dialog
    if (showEditSchoolDialog) {
        var newSchoolName by remember { mutableStateOf(uiState.schoolName) }

        AlertDialog(
            onDismissRequest = { showEditSchoolDialog = false },
            title = {
                Text(
                    "Ubah Nama Sekolah / Instansi",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            containerColor = ext.cardContainer,
            shape = RoundedCornerShape(22.dp),
            text = {
                OutlinedTextField(
                    value = newSchoolName,
                    onValueChange = { newSchoolName = it },
                    label = { Text("Nama Sekolah") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = ext.accentPrimary,
                        unfocusedBorderColor = ext.cardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newSchoolName.isNotBlank()) {
                            onUpdateSchoolName(newSchoolName.trim())
                            showEditSchoolDialog = false
                        }
                    },
                    enabled = newSchoolName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanDeep,
                        contentColor = Color.White
                    )
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditSchoolDialog = false }) {
                    Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun NavItemBadgeIcon(
    index: Int,
    selected: Boolean,
    item: HomeNavItem,
    linksCount: Int,
    violationsCount: Int
) {
    val iconVector = if (selected) item.selectedIcon else item.unselectedIcon
    when {
        index == 1 && linksCount > 0 -> {
            BadgedBox(
                badge = {
                    Badge(containerColor = CyanDeep, contentColor = Color.White) {
                        Text(linksCount.toString())
                    }
                }
            ) {
                Icon(iconVector, contentDescription = item.label)
            }
        }
        index == 2 && violationsCount > 0 -> {
            BadgedBox(
                badge = {
                    Badge(containerColor = CrimsonAlert, contentColor = Color.White) {
                        Text(violationsCount.toString())
                    }
                }
            ) {
                Icon(iconVector, contentDescription = item.label)
            }
        }
        else -> {
            Icon(iconVector, contentDescription = item.label)
        }
    }
}
