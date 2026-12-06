package com.zeinatsu.aiovideodownloader

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

// Theme Colors (Claymorphism Soft Palette)
val PrimaryBlue = Color(0xFF0066FF)
val AccentIndigo = Color(0xFF4F46E5)
val AccentPurple = Color(0xFF5B21B6)
val SuccessGreen = Color(0xFF10B981)
val WarningAmber = Color(0xFFF59E0B)
val DangerRed = Color(0xFFEF4444)

val LightBg = Color(0xFFEDF1F7)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceSubtle = Color(0xFFF4F7FC)
val LightBorder = Color(0xFFE2E8F0)
val LightTextPrimary = Color(0xFF1A2130)
val LightTextSecondary = Color(0xFF8A97AA)

val DarkBg = Color(0xFF0F172A)
val DarkSurface = Color(0xFF1E293B)
val DarkSurfaceSubtle = Color(0xFF334155)
val DarkBorder = Color(0xFF334155)
val DarkTextPrimary = Color(0xFFF8FAFC)
val DarkTextSecondary = Color(0xFF94A3B8)

private const val PREFS_NAME = "vidgrab_prefs"
private const val KEY_DARK_MODE = "is_dark_mode"
private const val KEY_USERNAME = "display_username"
private const val KEY_HAS_UPDATED_USERNAME = "has_updated_username"
private const val KEY_COOKIES_FILE_NAME = "imported_cookies_name"

data class AppThemeColors(
    val bg: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean
)

val LocalAppColors = compositionLocalOf {
    AppThemeColors(LightBg, LightSurface, LightSurfaceSubtle, LightBorder, LightTextPrimary, LightTextSecondary, false)
}

enum class NavTab(val title: String) {
    HOME("Home"),
    FILES("Files"),
    ALERTS("Alerts"),
    ACCOUNT("Account")
}

enum class SidebarNavItem(val title: String, val icon: ImageVector) {
    PROFILE("Profil Akun", Icons.Outlined.Home),
    DOWNLOADS("Unduhan & Jaringan", Icons.Outlined.Download),
    STORAGE("Folder Penyimpanan", Icons.Outlined.Folder),
    SUBTITLE("Subtitle", Icons.Outlined.Subtitles),
    SETTINGS("Pengaturan", Icons.Outlined.Settings)
}

@Composable
fun rememberAnimatedThemeColors(isDarkMode: Boolean): AppThemeColors {
    val animSpec = tween<Color>(durationMillis = 360)

    val bg by animateColorAsState(
        targetValue = if (isDarkMode) DarkBg else LightBg,
        animationSpec = animSpec,
        label = "theme_bg"
    )
    val surface by animateColorAsState(
        targetValue = if (isDarkMode) DarkSurface else LightSurface,
        animationSpec = animSpec,
        label = "theme_surface"
    )
    val surfaceSubtle by animateColorAsState(
        targetValue = if (isDarkMode) DarkSurfaceSubtle else LightSurfaceSubtle,
        animationSpec = animSpec,
        label = "theme_surface_subtle"
    )
    val border by animateColorAsState(
        targetValue = if (isDarkMode) DarkBorder else LightBorder,
        animationSpec = animSpec,
        label = "theme_border"
    )
    val textPrimary by animateColorAsState(
        targetValue = if (isDarkMode) DarkTextPrimary else LightTextPrimary,
        animationSpec = animSpec,
        label = "theme_text_primary"
    )
    val textSecondary by animateColorAsState(
        targetValue = if (isDarkMode) DarkTextSecondary else LightTextSecondary,
        animationSpec = animSpec,
        label = "theme_text_secondary"
    )

    return AppThemeColors(
        bg = bg,
        surface = surface,
        surfaceSubtle = surfaceSubtle,
        border = border,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        isDark = isDarkMode
    )
}

@Composable
fun vidGrabTextFieldColors(): TextFieldColors {
    val colors = LocalAppColors.current
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        disabledTextColor = colors.textSecondary,
        focusedContainerColor = colors.surfaceSubtle,
        unfocusedContainerColor = colors.surfaceSubtle,
        disabledContainerColor = colors.surfaceSubtle,
        cursorColor = PrimaryBlue,
        focusedBorderColor = PrimaryBlue,
        unfocusedBorderColor = colors.border,
        focusedLabelColor = PrimaryBlue,
        unfocusedLabelColor = colors.textSecondary,
        focusedPlaceholderColor = colors.textSecondary,
        unfocusedPlaceholderColor = colors.textSecondary
    )
}

private fun getInternalCookiesFile(context: Context): File {
    val cookiesDir = File(context.filesDir, "cookies").apply { mkdirs() }
    return File(cookiesDir, "cookies.txt")
}

private fun importCookiesFile(context: Context, uri: Uri): String? {
    return try {
        val targetFile = getInternalCookiesFile(context)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                input.copyTo(output)
            }
        } ?: return null

        var displayName = "cookies.txt"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                val resolved = cursor.getString(nameIndex)
                if (!resolved.isNullOrBlank()) displayName = resolved
            }
        }
        displayName
    } catch (_: Exception) {
        null
    }
}

private fun exportCookiesFile(context: Context, destinationUri: Uri): Boolean {
    return try {
        val sourceFile = getInternalCookiesFile(context)
        if (!sourceFile.exists()) return false
        FileInputStream(sourceFile).use { input ->
            context.contentResolver.openOutputStream(destinationUri)?.use { output ->
                input.copyTo(output)
            } ?: return false
        }
        true
    } catch (_: Exception) {
        false
    }
}

private fun removeImportedCookiesFile(context: Context) {
    try {
        val targetFile = getInternalCookiesFile(context)
        if (targetFile.exists()) targetFile.delete()
    } catch (_: Exception) {
    }
}

@Composable
fun VidGrabApp(viewModel: DownloaderViewModel) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    var isDarkMode by remember {
        mutableStateOf(prefs.getBoolean(KEY_DARK_MODE, false))
    }
    var currentTab by remember { mutableStateOf(NavTab.HOME) }
    var isAccountDrawerOpen by remember { mutableStateOf(false) }
    var showAccountSettingsSubView by remember { mutableStateOf(false) }

    // User & Cookies State (Persisted via SharedPreferences)
    var displayUsername by remember {
        mutableStateOf(prefs.getString(KEY_USERNAME, "") ?: "")
    }
    var hasUpdatedUsername by remember {
        mutableStateOf(prefs.getBoolean(KEY_HAS_UPDATED_USERNAME, false))
    }
    var importedCookiesName by remember {
        mutableStateOf(prefs.getString(KEY_COOKIES_FILE_NAME, null))
    }

    val cookiesImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedName = importCookiesFile(context, uri)
            if (savedName != null) {
                importedCookiesName = savedName
                prefs.edit().putString(KEY_COOKIES_FILE_NAME, savedName).apply()
                Toast.makeText(context, "Cookies diimport: $savedName", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Gagal membaca file cookies", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cookiesExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        if (uri != null) {
            val success = exportCookiesFile(context, uri)
            if (success) {
                Toast.makeText(context, "Cookies berhasil diexport!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Gagal mengexport file cookies", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Settings Sub-View Interactive States
    var parallelDownloadsCount by remember { mutableIntStateOf(3) }
    var notifyOnComplete by remember { mutableStateOf(true) }
    var playSuccessSound by remember { mutableStateOf(true) }

    val storagePath by viewModel.storagePath.collectAsState()
    val advancedOptions by viewModel.advancedOptions.collectAsState()
    val urlFocusRequester = remember { FocusRequester() }

    // Bottom Sheets & Dialogs
    var showStorageModal by remember { mutableStateOf(false) }
    var showAdvancedOptionsModal by remember { mutableStateOf(false) }
    var showProfileBottomSheet by remember { mutableStateOf(false) }
    var showDonateDialog by remember { mutableStateOf(false) }

    val themeColors = rememberAnimatedThemeColors(isDarkMode = isDarkMode)

    val isCustomNameActive = hasUpdatedUsername && displayUsername.isNotBlank() && displayUsername != "Pengguna VidGrab"
    val panelHeaderTitle = if (isCustomNameActive) displayUsername else "VidGrab Panel"
    val panelHeaderSubtitle = if (isCustomNameActive) "Selamat datang kembali" else "Selamat datang"
    val panelAvatarInitials = if (isCustomNameActive) displayUsername.take(2).uppercase() else "VG"

    CompositionLocalProvider(LocalAppColors provides themeColors) {
        Box(modifier = Modifier.fillMaxSize()) {
            val blurModifier = if (isAccountDrawerOpen && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(8.dp)
            } else {
                Modifier
            }

            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurModifier),
                containerColor = themeColors.bg,
                topBar = {
                    VidGrabHeader(
                        isDark = isDarkMode,
                        onToggleDark = {
                            val nextDark = !isDarkMode
                            isDarkMode = nextDark
                            prefs.edit().putBoolean(KEY_DARK_MODE, nextDark).apply()
                        }
                    )
                },
                bottomBar = {
                    FloatingVidGrabBottomNav(
                        currentTab = if (isAccountDrawerOpen) NavTab.ACCOUNT else currentTab,
                        onTabSelected = { selected ->
                            when (selected) {
                                NavTab.ACCOUNT -> {
                                    showAccountSettingsSubView = false
                                    isAccountDrawerOpen = true
                                }
                                NavTab.HOME -> {
                                    isAccountDrawerOpen = false
                                    currentTab = NavTab.HOME
                                }
                                NavTab.FILES -> {
                                    isAccountDrawerOpen = false
                                    currentTab = NavTab.FILES
                                    viewModel.refreshFilesList()
                                }
                                NavTab.ALERTS -> {
                                    isAccountDrawerOpen = false
                                    currentTab = NavTab.ALERTS
                                }
                            }
                        },
                        onPlusClick = {
                            isAccountDrawerOpen = false
                            currentTab = NavTab.HOME
                            try {
                                urlFocusRequester.requestFocus()
                            } catch (_: Exception) {
                            }
                        }
                    )
                }
            ) { paddingValues ->
                val activeContentTab = if (currentTab == NavTab.ACCOUNT) NavTab.HOME else currentTab

                AnimatedContent(
                    targetState = activeContentTab,
                    transitionSpec = {
                        val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                        (slideInHorizontally(
                            animationSpec = tween(260),
                            initialOffsetX = { fullWidth -> direction * (fullWidth / 5) }
                        ) + fadeIn(animationSpec = tween(260)))
                            .togetherWith(
                                slideOutHorizontally(
                                    animationSpec = tween(220),
                                    targetOffsetX = { fullWidth -> -direction * (fullWidth / 6) }
                                ) + fadeOut(animationSpec = tween(180))
                            )
                    },
                    label = "tab_transition",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) { targetTab ->
                    when (targetTab) {
                        NavTab.HOME, NavTab.ACCOUNT -> HomeScreen(
                            viewModel = viewModel,
                            storagePath = storagePath,
                            urlFocusRequester = urlFocusRequester,
                            importedCookiesName = importedCookiesName,
                            onImportCookiesClick = { cookiesImportLauncher.launch("*/*") },
                            onOpenStorageModal = { showStorageModal = true },
                            onOpenAdvancedOptions = { showAdvancedOptionsModal = true }
                        )
                        NavTab.FILES -> FilesHistoryScreen(viewModel = viewModel)
                        NavTab.ALERTS -> AlertsScreen(viewModel = viewModel)
                    }
                }
            }

            // Left 25% Dimmed & Blurred Backdrop (Tap to close drawer)
            AnimatedVisibility(
                visible = isAccountDrawerOpen,
                enter = fadeIn(tween(240)),
                exit = fadeOut(tween(240))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0F172A).copy(alpha = if (isDarkMode) 0.50f else 0.22f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            isAccountDrawerOpen = false
                        }
                )
            }

            // Right 75% Account Drawer Overlay
            AnimatedVisibility(
                visible = isAccountDrawerOpen,
                enter = slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(280)
                ),
                exit = slideOutHorizontally(
                    targetOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(250)
                ),
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.75f)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(start = 6.dp, end = 10.dp, top = 8.dp, bottom = 84.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    if (!showAccountSettingsSubView) {
                        AccountDrawerProfilePanel(
                            headerTitle = panelHeaderTitle,
                            headerSubtitle = panelHeaderSubtitle,
                            avatarInitials = panelAvatarInitials,
                            importedCookiesName = importedCookiesName,
                            onImportCookies = { cookiesImportLauncher.launch("*/*") },
                            onExportCookies = {
                                cookiesExportLauncher.launch(importedCookiesName ?: "cookies.txt")
                            },
                            onClearCookies = {
                                removeImportedCookiesFile(context)
                                importedCookiesName = null
                                prefs.edit().remove(KEY_COOKIES_FILE_NAME).apply()
                                Toast.makeText(context, "Cookies dihapus", Toast.LENGTH_SHORT).show()
                            },
                            onCloseDrawer = { isAccountDrawerOpen = false },
                            onOpenProfileSheet = { showProfileBottomSheet = true },
                            onOpenSettingsSubView = { showAccountSettingsSubView = true },
                            onOpenDonate = { showDonateDialog = true }
                        )
                    } else {
                        AccountDrawerSettingsSubView(
                            viewModel = viewModel,
                            storagePath = storagePath,
                            advancedOptions = advancedOptions,
                            parallelCount = parallelDownloadsCount,
                            onParallelCountChange = { parallelDownloadsCount = it },
                            notifyOnComplete = notifyOnComplete,
                            onNotifyOnCompleteChange = { notifyOnComplete = it },
                            playSuccessSound = playSuccessSound,
                            onPlaySuccessSoundChange = { playSuccessSound = it },
                            onOpenStorageModal = { showStorageModal = true },
                            onBackToProfile = { showAccountSettingsSubView = false }
                        )
                    }
                }
            }

            if (showStorageModal) {
                StoragePickerModal(
                    currentPath = storagePath,
                    onDismiss = { showStorageModal = false },
                    onSavePath = {
                        viewModel.updateStoragePath(it)
                        showStorageModal = false
                    }
                )
            }

            if (showAdvancedOptionsModal) {
                AdvancedFormatOptionsModal(
                    currentOptions = advancedOptions,
                    onApply = {
                        viewModel.updateAdvancedOptions(it)
                        showAdvancedOptionsModal = false
                    },
                    onDismiss = { showAdvancedOptionsModal = false }
                )
            }

            if (showProfileBottomSheet) {
                ProfilVidGrabBottomSheet(
                    currentUsername = displayUsername,
                    onDismiss = { showProfileBottomSheet = false },
                    onSave = { newName ->
                        val trimmed = newName.trim()
                        val hasCustom = trimmed.isNotEmpty() && trimmed != "Pengguna VidGrab"
                        displayUsername = if (hasCustom) trimmed else ""
                        hasUpdatedUsername = hasCustom
                        prefs.edit()
                            .putString(KEY_USERNAME, displayUsername)
                            .putBoolean(KEY_HAS_UPDATED_USERNAME, hasCustom)
                            .apply()
                        showProfileBottomSheet = false
                    }
                )
            }

            if (showDonateDialog) {
                DonateDialog(onDismiss = { showDonateDialog = false })
            }
        }
    }
}

// =============================================================================
// ACCOUNT DRAWER: 1. PROFILE & IMPORT/EXPORT COOKIES PANEL (75% Width)
// =============================================================================

@Composable
fun AccountDrawerProfilePanel(
    headerTitle: String,
    headerSubtitle: String,
    avatarInitials: String,
    importedCookiesName: String?,
    onImportCookies: () -> Unit,
    onExportCookies: () -> Unit,
    onClearCookies: () -> Unit,
    onCloseDrawer: () -> Unit,
    onOpenProfileSheet: () -> Unit,
    onOpenSettingsSubView: () -> Unit,
    onOpenDonate: () -> Unit
) {
    val colors = LocalAppColors.current
    var activeMenu by remember { mutableStateOf(SidebarNavItem.PROFILE) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(28.dp),
        color = colors.surface,
        shadowElevation = 18.dp,
        border = BorderStroke(1.5.dp, if (colors.isDark) Color(0xFF475569).copy(alpha = 0.5f) else Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sidebar Header: "VidGrab Panel" -> berganti menjadi Username jika sudah diisi
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenProfileSheet() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(PrimaryBlue, AccentIndigo))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = avatarInitials,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = headerTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = colors.textPrimary
                        )
                        Text(
                            text = headerSubtitle,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = colors.textSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onCloseDrawer,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceSubtle)
                        .border(1.dp, colors.border, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardDoubleArrowRight,
                        contentDescription = "Tutup Panel Akun",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Main Navigation Menu
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SidebarNavItem.entries.forEach { item ->
                    val isSelected = activeMenu == item
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .then(
                                if (isSelected) {
                                    Modifier.background(
                                        Brush.horizontalGradient(
                                            listOf(AccentPurple, AccentIndigo, PrimaryBlue)
                                        )
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable {
                                activeMenu = item
                                if (item == SidebarNavItem.PROFILE) {
                                    onOpenProfileSheet()
                                } else {
                                    onOpenSettingsSubView()
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = if (isSelected) Color.White else colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = item.title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (isSelected) Color.White else colors.textPrimary
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.border.copy(alpha = 0.7f))

            // Grouped List: COOKIES (IMPORT & EXPORT)
            Text(
                text = "COOKIES (IMPORT / EXPORT)",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = AccentIndigo,
                modifier = Modifier.padding(horizontal = 2.dp)
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceSubtle,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (importedCookiesName != null) SuccessGreen else WarningAmber)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = importedCookiesName ?: "Belum ada cookies.txt",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (importedCookiesName != null) "Aktif untuk video privat / terbatas" else "Import file Netscape cookies.txt",
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = colors.textSecondary
                            )
                        }
                    }

                    // Tombol Import Cookies
                    Button(
                        onClick = onImportCookies,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                    ) {
                        Icon(Icons.Outlined.UploadFile, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (importedCookiesName != null) "Ganti / Import Ulang" else "Import Cookies",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Tombol Export & Hapus (muncul jika file cookies sudah ada)
                    if (importedCookiesName != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = onExportCookies,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.6f)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Export", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            }

                            OutlinedButton(
                                onClick = onClearCookies,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = null, tint = DangerRed, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hapus", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DangerRed)
                            }
                        }
                    }
                }
            }

            // Donate untuk Author Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AccentIndigo.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, AccentIndigo.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(AccentIndigo, AccentPurple))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Donate untuk Author",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Dukung pengembangan",
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = colors.textSecondary
                        )
                    }
                    Button(
                        onClick = onOpenDonate,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Donate", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// =============================================================================
// ACCOUNT DRAWER: 2. COMPREHENSIVE SETTINGS SUB-VIEW
// =============================================================================

@Composable
fun AccountDrawerSettingsSubView(
    viewModel: DownloaderViewModel,
    storagePath: String,
    advancedOptions: AdvancedDownloadOptions,
    parallelCount: Int,
    onParallelCountChange: (Int) -> Unit,
    notifyOnComplete: Boolean,
    onNotifyOnCompleteChange: (Boolean) -> Unit,
    playSuccessSound: Boolean,
    onPlaySuccessSoundChange: (Boolean) -> Unit,
    onOpenStorageModal: () -> Unit,
    onBackToProfile: () -> Unit
) {
    val colors = LocalAppColors.current
    val context = LocalContext.current
    val updateStatus by viewModel.engineUpdateStatus.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(28.dp),
        color = colors.bg,
        shadowElevation = 18.dp,
        border = BorderStroke(1.5.dp, colors.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(
                        onClick = onBackToProfile,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .border(1.dp, colors.border, CircleShape)
                    ) {
                        Icon(Icons.Filled.ChevronLeft, contentDescription = "Kembali", tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Pengaturan", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Text("Preferensi unduhan", fontSize = 10.sp, color = colors.textSecondary)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PrimaryBlue.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "v2.0.0",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            SettingsCategoryCard(title = "UNDUHAN & JARINGAN", icon = Icons.Outlined.Download, iconTint = PrimaryBlue) {
                SettingsSwitchRow(
                    title = "Unduh Hanya Wi-Fi",
                    subtitle = "Hemat kuota data seluler",
                    checked = advancedOptions.wifiOnly,
                    onCheckedChange = { viewModel.updateAdvancedOptions(advancedOptions.copy(wifiOnly = it)) }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceSubtle)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Unduhan Bersamaan", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        Text("Antrean paralel", fontSize = 9.sp, color = colors.textSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SmallCounterButton("-") { if (parallelCount > 1) onParallelCountChange(parallelCount - 1) }
                        Text("$parallelCount", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        SmallCounterButton("+") { if (parallelCount < 8) onParallelCountChange(parallelCount + 1) }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceSubtle)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Lokasi Penyimpanan", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        Text(storagePath, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = colors.textSecondary)
                    }
                    TextButton(onClick = onOpenStorageModal, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                        Text("Ubah", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }
            }

            SettingsCategoryCard(title = "FORMAT & SUBTITLE", icon = Icons.Outlined.Movie, iconTint = SuccessGreen) {
                SettingsSwitchRow(
                    title = "Auto-Convert Subtitle",
                    subtitle = "Simpan terjemahan .SRT",
                    checked = advancedOptions.includeSubtitles,
                    onCheckedChange = { viewModel.updateAdvancedOptions(advancedOptions.copy(includeSubtitles = it)) }
                )
            }

            SettingsCategoryCard(title = "PRIVASI & KEAMANAN", icon = Icons.Outlined.Lock, iconTint = WarningAmber) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceSubtle)
                        .clickable {
                            val bytesCleared = context.cacheDir?.walkTopDown()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
                            context.cacheDir?.deleteRecursively()
                            val mbCleared = bytesCleared / (1024f * 1024f)
                            Toast.makeText(context, "Cache ${String.format("%.1f", mbCleared)} MB dibersihkan", Toast.LENGTH_SHORT).show()
                        }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hapus Cache Sementara", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DangerRed)
                        Text("Kosongkan berkas sisa", fontSize = 9.sp, color = colors.textSecondary)
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = DangerRed.copy(alpha = 0.12f)) {
                        Text("Bersihkan", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = DangerRed, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }

            SettingsCategoryCard(title = "NOTIFIKASI & ENGINE", icon = Icons.Outlined.Notifications, iconTint = Color(0xFFD946EF)) {
                SettingsSwitchRow(
                    title = "Notifikasi Selesai",
                    subtitle = "Peringatan saat file siap",
                    checked = notifyOnComplete,
                    onCheckedChange = onNotifyOnCompleteChange
                )
                SettingsSwitchRow(
                    title = "Suara Sukses",
                    subtitle = "Nada notifikasi selesai",
                    checked = playSuccessSound,
                    onCheckedChange = onPlaySuccessSoundChange
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceSubtle)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Engine yt-dlp", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        Text(updateStatus ?: viewModel.getEngineVersion(), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = colors.textSecondary)
                    }
                    TextButton(onClick = { viewModel.updateYtDlpEngine() }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                        Text("Periksa", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsCategoryCard(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(iconTint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(13.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            }
            content()
        }
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceSubtle)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
            Text(subtitle, fontSize = 9.sp, color = colors.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PrimaryBlue)
        )
    }
}

@Composable
fun SmallCounterButton(label: String, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
    }
}

// =============================================================================
// BOTTOM SHEET: PROFIL VIDGRAB (DARK MODE SAFE TEXT COLORS)
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilVidGrabBottomSheet(
    currentUsername: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val colors = LocalAppColors.current
    var nameInput by remember { mutableStateOf(currentUsername) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(PrimaryBlue, AccentIndigo))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(nameInput.trim().take(2).ifBlank { "VG" }.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Profil VidGrab", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Text("Isi username untuk mengganti judul panel", fontSize = 11.sp, color = colors.textSecondary)
                }
            }

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Username") },
                placeholder = { Text("Masukkan username...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = vidGrabTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSave(nameInput) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Simpan Profil", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// =============================================================================
// HEADER, HOME SCREEN, FILES, ALERTS & FLOATING BOTTOM NAV
// =============================================================================

@Composable
fun VidGrabHeader(isDark: Boolean, onToggleDark: () -> Unit) {
    val colors = LocalAppColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text("VidGrab", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text("Fast Link Downloader", fontSize = 11.sp, color = colors.textSecondary)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(SuccessGreen))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Online 4K", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                }
            }

            IconButton(
                onClick = onToggleDark,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.border, CircleShape)
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "Toggle Dark Mode",
                    tint = if (isDark) WarningAmber else colors.textPrimary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: DownloaderViewModel,
    storagePath: String,
    urlFocusRequester: FocusRequester,
    importedCookiesName: String?,
    onImportCookiesClick: () -> Unit,
    onOpenStorageModal: () -> Unit,
    onOpenAdvancedOptions: () -> Unit
) {
    val colors = LocalAppColors.current
    val clipboardManager = LocalClipboardManager.current
    val urlText by viewModel.urlInput.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    var selectedQualityIndex by remember { mutableIntStateOf(0) }

    val qualityMeta = listOf(
        Pair("Ultra HD", "2160p"),
        Pair("Quad HD", "1440p"),
        Pair("Full HD", "1080p"),
        Pair("Cepat", "720p"),
        Pair("Hemat kuota", "480p"),
        Pair("Suara jernih", "Audio")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.border, RoundedCornerShape(30.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color.White, Color(0xFFE1ECFF), Color(0xFFC7DCFF)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(26.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Tempel tautan video di sini", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = colors.textPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Mendukung YouTube, TikTok, Instagram & Facebook hingga resolusi 1080p / 4K.",
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = colors.textSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceSubtle,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Link, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))

                            Box(modifier = Modifier.weight(1f)) {
                                if (urlText.isEmpty()) {
                                    Text("https://...", fontSize = 12.sp, color = colors.textSecondary)
                                }
                                BasicTextField(
                                    value = urlText,
                                    onValueChange = { viewModel.onUrlChanged(it) },
                                    singleLine = true,
                                    textStyle = TextStyle(fontSize = 12.sp, color = colors.textPrimary),
                                    cursorBrush = SolidColor(PrimaryBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(urlFocusRequester)
                                )
                            }

                            if (urlText.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        viewModel.onUrlChanged("")
                                        viewModel.resetState()
                                    },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear", tint = colors.textSecondary, modifier = Modifier.size(15.dp))
                                }
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            Button(
                                onClick = {
                                    clipboardManager.getText()?.text?.let { pasted ->
                                        viewModel.handleSharedText(pasted)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue.copy(alpha = 0.1f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                elevation = ButtonDefaults.buttonElevation(0.dp)
                            ) {
                                Text("Paste", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { viewModel.analyzeUrl() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        enabled = uiState !is DownloadUiState.FetchingInfo && uiState !is DownloadUiState.Downloading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cek Video", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        when (val state = uiState) {
            is DownloadUiState.Idle -> {}

            is DownloadUiState.FetchingInfo -> {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = PrimaryBlue, strokeWidth = 3.dp)
                            Column {
                                Text("Menganalisis tautan...", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.textPrimary)
                                Text("Mengambil thumbnail & daftar resolusi", fontSize = 11.sp, color = colors.textSecondary)
                            }
                        }
                    }
                }
            }

            is DownloadUiState.InfoReady -> {
                val details = state.details
                val platformInfo = detectPlatform(details.url)

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 88.dp, height = 72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF1E1B4B)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!details.thumbnailUrl.isNullOrEmpty()) {
                                    AsyncImage(
                                        model = details.thumbnailUrl,
                                        contentDescription = "Thumbnail",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                                }

                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(details.durationText, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = platformInfo.second.copy(alpha = 0.14f)) {
                                        Text(
                                            text = platformInfo.first,
                                            color = platformInfo.second,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (importedCookiesName != null) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = SuccessGreen.copy(alpha = 0.15f)) {
                                            Text(
                                                text = "Cookies Aktif",
                                                color = SuccessGreen,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = details.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = colors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "@${details.uploader}",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("PILIH KUALITAS FILE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.textSecondary)
                        TextButton(onClick = onOpenAdvancedOptions, contentPadding = PaddingValues(0.dp)) {
                            Icon(Icons.Filled.Tune, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Opsi Lanjutan", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = PrimaryBlue)
                        }
                    }
                }

                item {
                    val formats = details.formats
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (rowIndex in 0 until formats.size step 2) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                for (colIndex in 0..1) {
                                    val idx = rowIndex + colIndex
                                    if (idx < formats.size) {
                                        val item = formats[idx]
                                        val meta = qualityMeta.getOrElse(idx) { Pair("MP4", "Auto") }
                                        ResolutionCard(
                                            label = item.label,
                                            formatExt = if (item.isAudioOnly) "M4A" else "MP4",
                                            note = meta.first,
                                            badge = meta.second,
                                            isSelected = selectedQualityIndex == idx,
                                            modifier = Modifier.weight(1f),
                                            onClick = { selectedQualityIndex = idx }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { viewModel.resetState() },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp)
                        ) {
                            Text("Cancel", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        }

                        Button(
                            onClick = {
                                val chosenFormat = details.formats.getOrElse(selectedQualityIndex) { details.formats.first() }
                                viewModel.startDownload(details, chosenFormat)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Download", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            is DownloadUiState.Downloading -> {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (state.isPaused) WarningAmber.copy(alpha = 0.15f) else Color(0xFFDBEAFE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (state.isPaused) Icons.Filled.Pause else Icons.Filled.Videocam,
                                        contentDescription = null,
                                        tint = if (state.isPaused) WarningAmber else PrimaryBlue,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = state.details.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = colors.textPrimary
                                    )
                                    Row {
                                        Text(
                                            text = if (state.isPaused) "Dijeda • ${state.progress.toInt()}%" else "${state.progress.toInt()}% • ",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (state.isPaused) WarningAmber else PrimaryBlue
                                        )
                                        if (!state.isPaused && state.etaSeconds > 0) {
                                            Text("${state.etaSeconds} sec left", fontSize = 11.sp, color = colors.textSecondary)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            LinearProgressIndicator(
                                progress = { state.progress / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (state.isPaused) WarningAmber else PrimaryBlue,
                                trackColor = colors.surfaceSubtle
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = state.statusLine,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = colors.textSecondary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.cancelCurrentDownload() },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, tint = DangerRed, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Batal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DangerRed)
                                }

                                Button(
                                    onClick = {
                                        if (state.isPaused) viewModel.resumeCurrentDownload()
                                        else viewModel.pauseCurrentDownload()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (state.isPaused) SuccessGreen else WarningAmber
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                ) {
                                    Icon(
                                        imageVector = if (state.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (state.isPaused) "Lanjut" else "Jeda",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            is DownloadUiState.Success -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SuccessGreen.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Unduhan Selesai!", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.textPrimary)
                                Text(state.filePath, fontSize = 11.sp, color = colors.textSecondary)
                            }
                        }
                    }
                }
            }

            is DownloadUiState.Error -> {
                val isAuthRelated = state.message.contains("login", true) ||
                        state.message.contains("private", true) ||
                        state.message.contains("sign in", true) ||
                        state.message.contains("403", true)

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = DangerRed.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Error, contentDescription = null, tint = DangerRed, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Terjadi Kesalahan", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DangerRed)
                                    Text(state.message, fontSize = 11.sp, color = colors.textPrimary)
                                }
                            }
                        }

                        if (isAuthRelated) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = WarningAmber.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(20.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Video privat / butuh akses", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                        Text("Import cookies.txt untuk mengunduh video ini", fontSize = 10.sp, color = colors.textSecondary)
                                    }
                                    Button(
                                        onClick = onImportCookiesClick,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Cookies", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Outlined.Folder, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Penyimpanan: ", fontSize = 11.sp, color = colors.textSecondary)
                    Text(
                        text = storagePath,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = colors.textPrimary
                    )
                }
                TextButton(onClick = onOpenStorageModal, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                    Text("Ubah", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

private fun detectPlatform(url: String): Pair<String, Color> {
    val lower = url.lowercase()
    return when {
        lower.contains("youtube.com") || lower.contains("youtu.be") -> Pair("YouTube", Color(0xFFE11D48))
        lower.contains("tiktok.com") -> Pair("TikTok", Color(0xFF06B6D4))
        lower.contains("instagram.com") -> Pair("Instagram", Color(0xFFD946EF))
        lower.contains("facebook.com") || lower.contains("fb.watch") -> Pair("Facebook", Color(0xFF2563EB))
        else -> Pair("Web Video", PrimaryBlue)
    }
}

@Composable
fun ResolutionCard(
    label: String,
    formatExt: String,
    note: String,
    badge: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) PrimaryBlue.copy(alpha = 0.08f) else colors.surface,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) PrimaryBlue else colors.border
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (isSelected) PrimaryBlue else colors.textPrimary
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSelected) PrimaryBlue else colors.surfaceSubtle
                ) {
                    Text(
                        text = badge,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("$formatExt • $note", fontSize = 10.sp, color = colors.textSecondary)
        }
    }
}

@Composable
fun FilesHistoryScreen(viewModel: DownloaderViewModel) {
    val colors = LocalAppColors.current
    val context = LocalContext.current
    val files by viewModel.downloadedFiles.collectAsState()
    var filePendingDelete by remember { mutableStateOf<RealDownloadedFile?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Riwayat Unduhan (${files.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colors.textPrimary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        if (files.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.FolderOpen, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Belum ada file terunduh di folder ini", color = colors.textSecondary, fontSize = 13.sp)
                    }
                }
            }
        }

        items(files) { item ->
            var showMenu by remember { mutableStateOf(false) }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.border, RoundedCornerShape(22.dp))
                    .clickable { openMediaFile(context, item.file) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (item.format == "M4A" || item.format == "MP3")
                                    Brush.linearGradient(listOf(SuccessGreen, Color(0xFF0D9488)))
                                else
                                    Brush.linearGradient(listOf(PrimaryBlue, AccentIndigo))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (item.format == "M4A" || item.format == "MP3") Icons.Filled.Audiotrack else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("${item.format} • ${item.sizeText} • ${item.dateText}", fontSize = 10.sp, color = colors.textSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(shape = RoundedCornerShape(6.dp), color = SuccessGreen.copy(alpha = 0.14f)) {
                            Text("Selesai", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SuccessGreen, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Options", tint = colors.textSecondary, modifier = Modifier.size(20.dp))
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            containerColor = colors.surface
                        ) {
                            DropdownMenuItem(
                                text = { Text("Putar", color = colors.textPrimary) },
                                onClick = {
                                    showMenu = false
                                    openMediaFile(context, item.file)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Bagikan", color = colors.textPrimary) },
                                onClick = {
                                    showMenu = false
                                    shareMediaFile(context, item.file)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Hapus...", color = DangerRed) },
                                onClick = {
                                    showMenu = false
                                    filePendingDelete = item
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    filePendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { filePendingDelete = null },
            containerColor = colors.surface,
            title = {
                Text("Hapus Item Unduhan?", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.textPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = target.title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Pilih apakah ingin menghapus catatan histori saja atau menghapus file media secara permanen dari penyimpanan.",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedButton(
                        onClick = {
                            viewModel.removeHistoryOnly(target.file)
                            Toast.makeText(context, "Dihapus dari histori (file tetap tersimpan)", Toast.LENGTH_SHORT).show()
                            filePendingDelete = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.HistoryToggleOff, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Hapus Histori Saja", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PrimaryBlue)
                    }

                    Button(
                        onClick = {
                            viewModel.deleteFileAndHistory(target.file)
                            Toast.makeText(context, "Histori & file berhasil dihapus", Toast.LENGTH_SHORT).show()
                            filePendingDelete = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Hapus Histori & File", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { filePendingDelete = null }) {
                    Text("Batal", color = colors.textSecondary)
                }
            }
        )
    }
}

private fun openMediaFile(context: Context, file: File) {
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val mime = if (file.extension.equals("m4a", true) || file.extension.equals("mp3", true)) "audio/*" else "video/*"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Putar dengan"))
    } catch (e: Exception) {
        Toast.makeText(context, "Tidak ada aplikasi pemutar media", Toast.LENGTH_SHORT).show()
    }
}

private fun shareMediaFile(context: Context, file: File) {
    try {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val mime = if (file.extension.equals("m4a", true) || file.extension.equals("mp3", true)) "audio/*" else "video/*"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan file"))
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal membagikan file", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun AlertsScreen(viewModel: DownloaderViewModel) {
    val colors = LocalAppColors.current
    val alerts by viewModel.alerts.collectAsState()

    if (alerts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Tidak ada notifikasi baru", fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(alerts) { alert ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (alert.isError) Icons.Filled.Error else Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (alert.isError) DangerRed else SuccessGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(alert.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.textPrimary)
                            Text(alert.message, fontSize = 11.sp, color = colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoragePickerModal(
    currentPath: String,
    onDismiss: () -> Unit,
    onSavePath: (String) -> Unit
) {
    val colors = LocalAppColors.current
    val sheetState = rememberModalBottomSheetState()
    var selectedPath by remember { mutableStateOf(currentPath) }
    var customPathInput by remember { mutableStateOf("") }

    val presetPaths = listOf(
        "/Download/VidGrab/",
        "/Movies/VidGrab/",
        "/Documents/VidGrab/"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text("Ubah Folder Penyimpanan", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(14.dp))

            presetPaths.forEach { path ->
                val isChosen = selectedPath == path
                Surface(
                    onClick = {
                        selectedPath = path
                        customPathInput = ""
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isChosen) PrimaryBlue.copy(alpha = 0.08f) else colors.surfaceSubtle,
                    border = BorderStroke(1.dp, if (isChosen) PrimaryBlue else colors.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Folder, contentDescription = null, tint = if (isChosen) PrimaryBlue else colors.textSecondary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(path, fontSize = 13.sp, fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal, color = colors.textPrimary, modifier = Modifier.weight(1f))
                        if (isChosen) Icon(Icons.Filled.Check, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = customPathInput,
                onValueChange = {
                    customPathInput = it
                    if (it.isNotBlank()) selectedPath = it
                },
                placeholder = { Text("/Download/FolderCustom/") },
                colors = vidGrabTextFieldColors(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onSavePath(selectedPath) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Simpan Lokasi", color = Color.White)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedFormatOptionsModal(
    currentOptions: AdvancedDownloadOptions,
    onApply: (AdvancedDownloadOptions) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    var selectedCodec by remember { mutableStateOf(currentOptions.codec) }
    var selectedAudioBitrate by remember { mutableStateOf(currentOptions.audioBitrate) }
    var includeSubtitles by remember { mutableStateOf(currentOptions.includeSubtitles) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text("Opsi Format Lanjutan", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(14.dp))

            Text("Video Codec", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("H.264", "VP9", "AV1").forEach { codec ->
                    FilterChip(selected = selectedCodec == codec, onClick = { selectedCodec = codec }, label = { Text(codec) })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Bitrate Audio", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("320 kbps", "256 kbps", "128 kbps").forEach { bitrate ->
                    FilterChip(selected = selectedAudioBitrate == bitrate, onClick = { selectedAudioBitrate = bitrate }, label = { Text(bitrate) })
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Sertakan Subtitle (.srt)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                Switch(checked = includeSubtitles, onCheckedChange = { includeSubtitles = it })
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    onApply(currentOptions.copy(codec = selectedCodec, audioBitrate = selectedAudioBitrate, includeSubtitles = includeSubtitles))
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Terapkan", color = Color.White)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun DonateDialog(onDismiss: () -> Unit) {
    val colors = LocalAppColors.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val donateUrl = "https://saweria.co/zeinatsu"
    val danaNumber = "https://saweria.co/zeinatsu"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        icon = { Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color(0xFFE11D48)) },
        title = { Text("Dukung Developer VidGrab", fontWeight = FontWeight.Bold, color = colors.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Terima kasih telah menggunakan VidGrab! Dukungan Anda membantu pengembangan aplikasi agar tetap gratis & tanpa iklan.",
                    fontSize = 13.sp,
                    color = colors.textPrimary
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF008CEB).copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, Color(0xFF008CEB).copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Copy Link Ini", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF008CEB))
                            Text(danaNumber, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        }
                        TextButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(danaNumber))
                                Toast.makeText(context, "Link Telah disalin!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text("Salin", fontWeight = FontWeight.Bold, color = Color(0xFF008CEB))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(donateUrl))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Tidak dapat membuka browser", Toast.LENGTH_SHORT).show()
                    }
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
            ) {
                Text("Via Saweria / QRIS", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", color = colors.textSecondary) }
        }
    )
}

@Composable
fun FloatingVidGrabBottomNav(
    currentTab: NavTab,
    onTabSelected: (NavTab) -> Unit,
    onPlusClick: () -> Unit
) {
    val colors = LocalAppColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = colors.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(Icons.Outlined.Home, "Home", currentTab == NavTab.HOME) { onTabSelected(NavTab.HOME) }
                BottomNavItem(Icons.Filled.Folder, "Files", currentTab == NavTab.FILES) { onTabSelected(NavTab.FILES) }
                Spacer(modifier = Modifier.width(52.dp))
                BottomNavItem(Icons.Outlined.Notifications, "Alerts", currentTab == NavTab.ALERTS) { onTabSelected(NavTab.ALERTS) }
                BottomNavItem(Icons.Outlined.AccountBox, "Account", currentTab == NavTab.ACCOUNT) { onTabSelected(NavTab.ACCOUNT) }
            }
        }

        Surface(
            onClick = onPlusClick,
            shape = CircleShape,
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = 8.dp,
            modifier = Modifier
                .size(52.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-14).dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Tautan", tint = colors.textPrimary, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
fun BottomNavItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    val itemColor by animateColorAsState(
        targetValue = if (isSelected) colors.textPrimary else colors.textSecondary,
        animationSpec = tween(220),
        label = "nav_item_color"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Icon(icon, contentDescription = label, tint = itemColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = itemColor
        )
    }
}
