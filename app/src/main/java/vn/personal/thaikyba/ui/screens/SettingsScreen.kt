package vn.personal.thaikyba.ui.screens

import android.app.Activity
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.identity.Identity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.personal.thaikyba.BuildConfig
import vn.personal.thaikyba.R
import vn.personal.thaikyba.data.AppThemeMode
import vn.personal.thaikyba.data.DriveAuthResult
import vn.personal.thaikyba.data.GoogleDriveAppDataClient
import vn.personal.thaikyba.data.ImageWebpOptimizer
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import vn.personal.thaikyba.ui.theme.ProfileAvatarOrLogo
import vn.personal.thaikyba.ui.theme.ScreenWidthTier
import vn.personal.thaikyba.ui.theme.luminousHeroBrush
import kotlin.math.roundToInt

private enum class ProtectedSection(
    val title: String,
    val unlockMessage: String,
    val saveMessage: String
) {
    MOTHER(
        title = "Hồ sơ Mẹ bầu",
        unlockMessage = "Thay đổi tên mẹ hoặc tuần thai sẽ tính lại toàn bộ lộ trình 40 tuần và ngày dự sinh. Bạn muốn mở khóa để chỉnh sửa?",
        saveMessage = "Xác nhận lưu thay đổi Hồ sơ Mẹ bầu và đồng bộ với gia đình?"
    ),
    MEDICAL(
        title = "Thông tin Y tế & Giấy tờ (CCCD / BHYT)",
        unlockMessage = "Đây là thông tin y tế và giấy tờ quan trọng (Nhóm máu, SĐT, BHYT, CCCD, Dị ứng) dùng khi đi khám và sinh nở. Bạn chắc chắn muốn mở khóa để chỉnh sửa?",
        saveMessage = "Vui lòng kiểm tra kỹ số CCCD, thẻ BHYT, nhóm máu và dị ứng. Bạn chắc chắn muốn lưu các thay đổi này?"
    ),
    BABY(
        title = "Hồ sơ Em bé",
        unlockMessage = "Thay đổi tên, giới tính, ngày sinh hoặc cân dài sơ sinh của bé sẽ cập nhật lại biểu đồ WHO và gợi ý chăm sóc theo tháng tuổi. Bạn muốn mở khóa chỉnh sửa?",
        saveMessage = "Xác nhận lưu thay đổi Hồ sơ Em bé?"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    appVersionLabel: String,
    onSelectTab: (Int) -> Unit,
    onToggleMode: () -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetShowQuickCareLog: (Boolean) -> Unit,
    onUpdateModeAvatar: (Uri, Boolean) -> Unit,
    onRunWebpMigration: () -> Unit,
    onRestoreImageBackups: () -> Unit,
    onClearImageBackups: () -> Unit,
    onEnableDriveWithToken: (String) -> Unit,
    onDisableDriveSync: () -> Unit,
    onReportDriveAuthMessage: (String) -> Unit,
    onClearDriveDiskCache: () -> Unit,
    onDeleteAccountAndData: () -> Unit,
    onSaveMotherByWeek: (String, Int) -> Unit,
    onSaveMotherMedical: (String, String, String, String, String) -> Unit,
    onSaveBabyProfile: (String, String, String, Double, Double) -> Unit,
    onAutoCheckUpdates: () -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onGoogleIdToken: (String) -> Unit,
    onEmailAuth: (String, String, Boolean) -> Unit,
    onAuthError: (String) -> Unit,
    onSaveFamilySync: (String, String, String) -> Unit,
    onSignOut: () -> Unit
) {
    val tabTitles = listOf("Hồ sơ & Giao diện", "Tài khoản & Đồng bộ")
    val pagerState = rememberPagerState(initialPage = state.settingsTab.coerceIn(0, 1)) { 2 }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        onAutoCheckUpdates()
    }

    LaunchedEffect(state.settingsTab) {
        val target = state.settingsTab.coerceIn(0, 1)
        if (pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        if (state.settingsTab != pagerState.currentPage) {
            onSelectTab(pagerState.currentPage)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (pagerState.currentPage == index) FontWeight.ExtraBold else FontWeight.SemiBold
                        )
                    }
                )
            }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            when (page) {
                0 -> SettingsProfilePane(
                    state = state,
                    widthTier = widthTier,
                    appVersionLabel = appVersionLabel,
                    onToggleMode = onToggleMode,
                    onSetThemeMode = onSetThemeMode,
                    onSetDynamicColor = onSetDynamicColor,
                    onSetShowQuickCareLog = onSetShowQuickCareLog,
                    onUpdateModeAvatar = onUpdateModeAvatar,
                    onRunWebpMigration = onRunWebpMigration,
                    onRestoreImageBackups = onRestoreImageBackups,
                    onClearImageBackups = onClearImageBackups,
                    onEnableDriveWithToken = onEnableDriveWithToken,
                    onDisableDriveSync = onDisableDriveSync,
                    onReportDriveAuthMessage = onReportDriveAuthMessage,
                    onClearDriveDiskCache = onClearDriveDiskCache,
                    onDeleteAccountAndData = onDeleteAccountAndData,
                    onSaveMotherByWeek = onSaveMotherByWeek,
                    onSaveMotherMedical = onSaveMotherMedical,
                    onSaveBabyProfile = onSaveBabyProfile,
                    onCheckUpdates = onCheckUpdates,
                    onOpenUpdateDialog = onOpenUpdateDialog
                )
                else -> AuthAndSyncPane(
                    state = state,
                    widthTier = widthTier,
                    onGoogleIdToken = onGoogleIdToken,
                    onEmailAuth = onEmailAuth,
                    onAuthError = onAuthError,
                    onSaveFamilySync = onSaveFamilySync,
                    onSignOut = onSignOut,
                    onDeleteAccountAndData = onDeleteAccountAndData
                )
            }
        }
    }
}

@Composable
private fun SettingsProfilePane(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    appVersionLabel: String,
    onToggleMode: () -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetShowQuickCareLog: (Boolean) -> Unit,
    onUpdateModeAvatar: (Uri, Boolean) -> Unit,
    onRunWebpMigration: () -> Unit,
    onRestoreImageBackups: () -> Unit,
    onClearImageBackups: () -> Unit,
    onEnableDriveWithToken: (String) -> Unit,
    onDisableDriveSync: () -> Unit,
    onReportDriveAuthMessage: (String) -> Unit,
    onClearDriveDiskCache: () -> Unit,
    onDeleteAccountAndData: () -> Unit,
    onSaveMotherByWeek: (String, Int) -> Unit,
    onSaveMotherMedical: (String, String, String, String, String) -> Unit,
    onSaveBabyProfile: (String, String, String, Double, Double) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit
) {
    val isPostpartum = state.profile.appMode == "postpartum"
    val semantic = LocalSemanticColors.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val driveAuthLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { actRes ->
        if (actRes.resultCode == Activity.RESULT_OK && actRes.data != null) {
            runCatching {
                val res = Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(actRes.data)
                val token = res.accessToken
                if (!token.isNullOrBlank()) {
                    onEnableDriveWithToken(token)
                } else {
                    onReportDriveAuthMessage("Chưa nhận được quyền truy cập Google Drive.")
                }
            }.onFailure { err ->
                onReportDriveAuthMessage("Không thể cấp quyền Drive: ${err.localizedMessage ?: "Thử lại sau"}")
            }
        } else {
            onReportDriveAuthMessage("Bạn đã hủy cấp quyền Google Drive.")
        }
    }

    fun requestDriveAuthorization() {
        coroutineScope.launch {
            when (val res = withContext(Dispatchers.IO) {
                GoogleDriveAppDataClient.authorizeDriveAppData(context, state.authEmail)
            }) {
                is DriveAuthResult.Authorized -> onEnableDriveWithToken(res.accessToken)
                is DriveAuthResult.NeedsConsent -> {
                    runCatching {
                        driveAuthLauncher.launch(IntentSenderRequest.Builder(res.pendingIntent.intentSender).build())
                    }.onFailure { err ->
                        onReportDriveAuthMessage("Không mở được màn hình cấp quyền Drive: ${err.localizedMessage ?: "Lỗi"}")
                    }
                }
                is DriveAuthResult.Error -> onReportDriveAuthMessage(res.reason)
            }
        }
    }

    // Dual-Mode Avatar Picker target: false = Pregnancy (Mother), true = Postpartum (Baby)
    var avatarPickForBaby by remember { mutableStateOf(false) }
    var pendingAvatarPromptForBaby by remember { mutableStateOf<Boolean?>(null) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onUpdateModeAvatar(uri, avatarPickForBaby)
        }
    }

    // Read-only locked flags + Confirmation dialogs
    var motherUnlocked by remember { mutableStateOf(false) }
    var medicalUnlocked by remember { mutableStateOf(false) }
    var babyUnlocked by remember { mutableStateOf(false) }
    var revealSensitiveIds by remember { mutableStateOf(false) }

    var pendingUnlockSection by remember { mutableStateOf<ProtectedSection?>(null) }
    var pendingSaveSection by remember { mutableStateOf<ProtectedSection?>(null) }
    var showRestoreBackupConfirm by remember { mutableStateOf(false) }
    var showClearBackupConfirm by remember { mutableStateOf(false) }
    var showMedicalDisclaimerDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    // Editable local states
    var motherName by remember(state.profile.motherName) { mutableStateOf(state.profile.motherName) }
    var weekSlider by remember(state.progress.currentWeek) { mutableFloatStateOf(state.progress.currentWeek.toFloat()) }

    var bloodType by remember(state.profile.bloodType) { mutableStateOf(state.profile.bloodType) }
    var phoneWife by remember(state.profile.phoneWife) { mutableStateOf(state.profile.phoneWife) }
    var bhyt by remember(state.profile.bhyt) { mutableStateOf(state.profile.bhyt) }
    var cccd by remember(state.profile.cccd) { mutableStateOf(state.profile.cccd) }
    var allergy by remember(state.profile.allergy) { mutableStateOf(state.profile.allergy) }

    var babyName by remember(state.profile.babyInfo.name) { mutableStateOf(state.profile.babyInfo.name) }
    var babyGender by remember(state.profile.babyInfo.gender) { mutableStateOf(state.profile.babyInfo.gender) }
    var babyDob by remember(state.profile.babyInfo.dob) { mutableStateOf(state.profile.babyInfo.dob) }
    var birthW by remember(state.profile.babyInfo.birthWeightKg) {
        mutableStateOf(if (state.profile.babyInfo.birthWeightKg > 0) (state.profile.babyInfo.birthWeightKg * 1000).roundToInt().toString() else "")
    }
    var birthH by remember(state.profile.babyInfo.birthHeightCm) {
        mutableStateOf(if (state.profile.babyInfo.birthHeightCm > 0) state.profile.babyInfo.birthHeightCm.toString() else "")
    }

    val maxFormWidth = if (widthTier >= ScreenWidthTier.TABLET) 760.dp else 960.dp

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = maxFormWidth)
            .fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. DUAL-MODE AVATAR STUDIO
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(luminousHeroBrush())
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.0f),
                    border = BorderStroke(1.dp, semantic.heroBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Ảnh đại diện 2 chế độ", style = MaterialTheme.typography.headlineSmall)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AvatarModeCard(
                                title = "Chế độ Thai kỳ",
                                subtitle = state.profile.motherName,
                                avatarBase64 = state.profile.avatarBase64,
                                isCurrentMode = !isPostpartum,
                                buttonLabel = "Đổi ảnh Mẹ",
                                modifier = Modifier.weight(1f),
                                onPick = { pendingAvatarPromptForBaby = false }
                            )
                            AvatarModeCard(
                                title = "Chế độ Nuôi con",
                                subtitle = state.profile.babyInfo.name,
                                avatarBase64 = state.profile.babyAvatarBase64.ifBlank { state.profile.avatarBase64 },
                                isCurrentMode = isPostpartum,
                                buttonLabel = "Đổi ảnh Bé",
                                modifier = Modifier.weight(1f),
                                onPick = { pendingAvatarPromptForBaby = true }
                            )
                        }
                    }
                }
            }
        }

        // 1.5 WEBP IMAGE OPTIMIZATION & SAFETY BACKUP
        item {
            val webpPhotoCount = remember(state.photos) { state.photos.count { ImageWebpOptimizer.isWebpDataUrl(it.imageDataUrl) } }
            val legacyPhotoCount = remember(state.photos) { state.photos.count { ImageWebpOptimizer.isConvertibleLegacyDataUrl(it.imageDataUrl) } }
            val hasLegacyAvatar = remember(state.profile.avatarBase64, state.profile.babyAvatarBase64) {
                ImageWebpOptimizer.isConvertibleLegacyDataUrl(state.profile.avatarBase64) ||
                    ImageWebpOptimizer.isConvertibleLegacyDataUrl(state.profile.babyAvatarBase64)
            }
            val pendingLegacyCount = legacyPhotoCount + if (hasLegacyAvatar) 1 else 0

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, semantic.hairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.AutoFixHigh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ảnh WebP & Sao lưu an toàn", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Tự chuyển WebP 90% (≤ 300 KB/ảnh), giữ bản gốc phòng lỗi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Chuẩn WebP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = if (state.photos.isEmpty()) "Sẵn sàng" else "$webpPhotoCount/${state.photos.size} ảnh",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Bản sao lưu gốc", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = if (state.backupCount > 0) {
                                        "${state.backupCount} ảnh · -${ImageWebpOptimizer.formatReadableSize(state.backupSavedBytes)}"
                                    } else {
                                        "Chưa có"
                                    },
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }

                    if (state.isMigratingImages) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)))
                    }
                    state.imageMigrationMessage?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }

                    if (pendingLegacyCount > 0 || state.autoWebpMigrationPaused) {
                        FilledTonalButton(
                            onClick = onRunWebpMigration,
                            enabled = !state.isMigratingImages,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (pendingLegacyCount > 0) "Chuyển $pendingLegacyCount mục cũ sang WebP" else "Bật lại tự chuyển WebP"
                            )
                        }
                    }

                    if (state.backupCount > 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { showRestoreBackupConfirm = true },
                                enabled = !state.isMigratingImages,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Khôi phục gốc", maxLines = 1)
                            }
                            TextButton(
                                onClick = { showClearBackupConfirm = true },
                                enabled = !state.isMigratingImages,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Dọn bản sao lưu", color = MaterialTheme.colorScheme.error, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 1.6 GOOGLE DRIVE (drive.appdata) + DISK CACHE (OPT-IN TOGGLE, FIRESTORE WEBP <= 300KB FALLBACK)
        item {
            val drivePhotoCount = remember(state.photos) { state.photos.count { it.driveFileId.isNotBlank() } }
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, semantic.hairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        ) {
                            Icon(Icons.Outlined.CloudUpload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Google Drive (appDataFolder)", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Tùy chọn lưu thêm ảnh nét 2048px vào vùng ẩn Drive + Disk Cache. Firestore WebP ≤ 300 KB luôn giữ làm dự phòng.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = state.driveSyncEnabled,
                            enabled = !state.driveSyncBusy && state.authUid != null,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable) requestDriveAuthorization() else onDisableDriveSync()
                            }
                        )
                    }

                    if (state.authUid == null) {
                        Text(
                            text = "Đăng nhập Google ở tab Tài khoản & Đồng bộ để bật sao lưu Google Drive.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Ảnh trên Drive", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = if (state.photos.isEmpty()) "0 ảnh" else "$drivePhotoCount/${state.photos.size} ảnh",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Disk Cache máy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = if (state.driveCacheCount > 0) {
                                        "${state.driveCacheCount} file · ${ImageWebpOptimizer.formatReadableSize(state.driveCacheBytes)}"
                                    } else {
                                        "Trống"
                                    },
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }

                    if (state.driveSyncBusy) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)))
                    }
                    state.driveSyncMessage?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }

                    if (state.authUid != null && (state.driveSyncEnabled || state.driveCacheCount > 0)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (state.driveSyncEnabled) {
                                FilledTonalButton(
                                    onClick = { requestDriveAuthorization() },
                                    enabled = !state.driveSyncBusy,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Đồng bộ Drive ngay", maxLines = 1)
                                }
                            }
                            if (state.driveCacheCount > 0) {
                                OutlinedButton(
                                    onClick = onClearDriveDiskCache,
                                    enabled = !state.driveSyncBusy,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Dọn Disk Cache", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. MODE & APPEARANCE SETTINGS
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, semantic.hairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Chế độ & Giao diện", style = MaterialTheme.typography.titleMedium)
                    }

                    Text("Chế độ hiện tại", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(selected = !isPostpartum, onClick = { if (isPostpartum) onToggleMode() }, shape = SegmentedButtonDefaults.itemShape(0, 2)) {
                            Text("Thai kỳ")
                        }
                        SegmentedButton(selected = isPostpartum, onClick = { if (!isPostpartum) onToggleMode() }, shape = SegmentedButtonDefaults.itemShape(1, 2)) {
                            Text("Nuôi con")
                        }
                    }

                    Text("Giao diện", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(selected = state.themeMode == AppThemeMode.SYSTEM, onClick = { onSetThemeMode(AppThemeMode.SYSTEM) }, shape = SegmentedButtonDefaults.itemShape(0, 3)) {
                            Text("Hệ thống")
                        }
                        SegmentedButton(selected = state.themeMode == AppThemeMode.LIGHT, onClick = { onSetThemeMode(AppThemeMode.LIGHT) }, shape = SegmentedButtonDefaults.itemShape(1, 3)) {
                            Text("Sáng")
                        }
                        SegmentedButton(selected = state.themeMode == AppThemeMode.DARK, onClick = { onSetThemeMode(AppThemeMode.DARK) }, shape = SegmentedButtonDefaults.itemShape(2, 3)) {
                            Text("Đêm")
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Material You", style = MaterialTheme.typography.titleSmall)
                                Text("Màu theo máy", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = state.dynamicColorEnabled, onCheckedChange = onSetDynamicColor)
                        }
                    }

                    HorizontalDivider(color = semantic.hairlineBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("Ghi nhanh Bú / Tã / Giấc ngủ", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Hiện nút Bú bình, Bú mẹ, Thay tã, Ngủ trên trang chủ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = state.showQuickCareLog, onCheckedChange = onSetShowQuickCareLog)
                    }
                }
            }
        }

        // 3. MEDICAL & PERSONAL DOCUMENTS (DEFAULT LOCKED + MASKED + CONFIRMATION BEFORE EDIT & SAVE)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, if (medicalUnlocked) MaterialTheme.colorScheme.primary else semantic.hairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Thông tin Y tế & CCCD", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (medicalUnlocked) "Đang chỉnh sửa" else "Đã khóa",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (medicalUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (!medicalUnlocked) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { revealSensitiveIds = !revealSensitiveIds }) {
                                    Icon(
                                        imageVector = if (revealSensitiveIds) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = "Hiện/ẩn số giấy tờ"
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { pendingUnlockSection = ProtectedSection.MEDICAL },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Sửa")
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = semantic.hairlineBorder)

                    if (!medicalUnlocked) {
                        ProtectedInfoRow("Nhóm máu", state.profile.bloodType.ifBlank { "Chưa cập nhật" })
                        ProtectedInfoRow("SĐT Mẹ", state.profile.phoneWife.ifBlank { "Chưa cập nhật" })
                        ProtectedInfoRow(
                            "Số thẻ BHYT",
                            if (revealSensitiveIds) state.profile.bhyt.ifBlank { "Chưa cập nhật" }
                            else PregnancyCalculator.maskSensitiveCode(state.profile.bhyt)
                        )
                        ProtectedInfoRow(
                            "Số CCCD",
                            if (revealSensitiveIds) state.profile.cccd.ifBlank { "Chưa cập nhật" }
                            else PregnancyCalculator.maskSensitiveCode(state.profile.cccd)
                        )
                        ProtectedInfoRow("Dị ứng", state.profile.allergy.ifBlank { "Không ghi nhận" })
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = bloodType, onValueChange = { bloodType = it.uppercase() }, label = { Text("Nhóm máu") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = phoneWife, onValueChange = { phoneWife = it.filter(Char::isDigit).take(11) }, label = { Text("SĐT Mẹ") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = bhyt, onValueChange = { bhyt = it }, label = { Text("Số thẻ BHYT") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = cccd, onValueChange = { cccd = it }, label = { Text("Số CCCD") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = allergy, onValueChange = { allergy = it }, label = { Text("Tiền sử dị ứng") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    bloodType = state.profile.bloodType
                                    phoneWife = state.profile.phoneWife
                                    bhyt = state.profile.bhyt
                                    cccd = state.profile.cccd
                                    allergy = state.profile.allergy
                                    medicalUnlocked = false
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Hủy") }
                            Button(
                                onClick = { pendingSaveSection = ProtectedSection.MEDICAL },
                                modifier = Modifier.weight(1f)
                            ) { Text("Lưu Y tế") }
                        }
                    }
                }
            }
        }

        // 4. MOTHER PROFILE (LOCKED + CONFIRM)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, if (motherUnlocked) MaterialTheme.colorScheme.primary else semantic.hairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Hồ sơ Mẹ bầu", style = MaterialTheme.typography.titleMedium)
                        }
                        if (!motherUnlocked) {
                            FilledTonalButton(
                                onClick = { pendingUnlockSection = ProtectedSection.MOTHER },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sửa")
                            }
                        }
                    }

                    HorizontalDivider(color = semantic.hairlineBorder)

                    if (!motherUnlocked) {
                        ProtectedInfoRow("Tên mẹ", state.profile.motherName)
                        ProtectedInfoRow("Tuần thai hiện tại", "Tuần ${state.progress.currentWeek} (+${state.progress.dayInWeek} ngày)")
                        ProtectedInfoRow("Ngày dự sinh", state.progress.dueDateFormatted)
                    } else {
                        OutlinedTextField(value = motherName, onValueChange = { motherName = it }, label = { Text("Tên mẹ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Text("Điều chỉnh tuần thai: Tuần ${weekSlider.roundToInt()}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Slider(value = weekSlider, onValueChange = { weekSlider = it }, valueRange = 1f..42f)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    motherName = state.profile.motherName
                                    weekSlider = state.progress.currentWeek.toFloat()
                                    motherUnlocked = false
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Hủy") }
                            Button(
                                onClick = { pendingSaveSection = ProtectedSection.MOTHER },
                                modifier = Modifier.weight(1f)
                            ) { Text("Lưu hồ sơ mẹ") }
                        }
                    }
                }
            }
        }

        // 5. BABY PROFILE (LOCKED + CONFIRM)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, if (babyUnlocked) MaterialTheme.colorScheme.primary else semantic.hairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.ChildCare, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Text("Hồ sơ Em bé", style = MaterialTheme.typography.titleMedium)
                        }
                        if (!babyUnlocked) {
                            FilledTonalButton(
                                onClick = { pendingUnlockSection = ProtectedSection.BABY },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sửa")
                            }
                        }
                    }

                    HorizontalDivider(color = semantic.hairlineBorder)

                    if (!babyUnlocked) {
                        ProtectedInfoRow("Tên bé", state.profile.babyInfo.name)
                        ProtectedInfoRow("Giới tính", if (state.profile.babyInfo.gender == "boy") "Bé trai" else "Bé gái")
                        ProtectedInfoRow("Ngày sinh", state.profile.babyInfo.dob.ifBlank { "Chưa cập nhật" })
                        ProtectedInfoRow(
                            "Lúc chào đời",
                            buildString {
                                val w = state.profile.babyInfo.birthWeightKg
                                val h = state.profile.babyInfo.birthHeightCm
                                append(if (w > 0) "${(w * 1000).roundToInt()} g" else "-- g")
                                append(" · ")
                                append(if (h > 0) "$h cm" else "-- cm")
                            }
                        )
                    } else {
                        OutlinedTextField(value = babyName, onValueChange = { babyName = it }, label = { Text("Tên bé") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(selected = babyGender == "boy", onClick = { babyGender = "boy" }, shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text("Bé trai") }
                            SegmentedButton(selected = babyGender != "boy", onClick = { babyGender = "girl" }, shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text("Bé gái") }
                        }
                        OutlinedTextField(value = babyDob, onValueChange = { babyDob = it }, label = { Text("Ngày sinh (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(value = birthW, onValueChange = { birthW = it.filter(Char::isDigit) }, label = { Text("Cân sinh (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = birthH, onValueChange = { birthH = it }, label = { Text("Dài sinh (cm)") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    babyName = state.profile.babyInfo.name
                                    babyGender = state.profile.babyInfo.gender
                                    babyDob = state.profile.babyInfo.dob
                                    birthW = if (state.profile.babyInfo.birthWeightKg > 0) (state.profile.babyInfo.birthWeightKg * 1000).roundToInt().toString() else ""
                                    birthH = if (state.profile.babyInfo.birthHeightCm > 0) state.profile.babyInfo.birthHeightCm.toString() else ""
                                    babyUnlocked = false
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Hủy") }
                            Button(
                                onClick = { pendingSaveSection = ProtectedSection.BABY },
                                modifier = Modifier.weight(1f)
                            ) { Text("Lưu hồ sơ bé") }
                        }
                    }
                }
            }
        }

        // 6.5 MEDICAL DISCLAIMER, PRIVACY & ACCOUNT DELETION (GOOGLE PLAY COMPLIANCE)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, semantic.hairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.HealthAndSafety, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Tuyên bố miễn trừ Y khoa & Quyền riêng tư", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Nội dung theo dõi thai kỳ, chỉ số WHO và cẩm nang Mẹ & Bé chỉ mang tính tham khảo, không thay thế tư vấn, chẩn đoán hoặc chỉ định điều trị của bác sĩ.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    state.deleteAccountStatus?.let { statusMsg ->
                        Text(statusMsg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = { showMedicalDisclaimerDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Xem chi tiết", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showDeleteAccountDialog = true },
                            enabled = !state.isDeletingAccount,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (state.authUid != null) "Xóa tài khoản" else "Xóa dữ liệu", maxLines = 1)
                        }
                    }
                }
            }
        }

        // 7. AUTHOR, VERSION & AUTO UPDATE
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, semantic.hairlineBorder)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .animateContentSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.hello_baby_logo),
                            contentDescription = "Hello Baby",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = "Hello Baby",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.availableUpdate != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "Mới ${state.availableUpdate.tagName}",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = semantic.hairlineBorder)

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ProtectedInfoRow("Tác giả", "Phan Minh Trí")
                        ProtectedInfoRow("Phiên bản", appVersionLabel)
                        ProtectedInfoRow("Ngày cập nhật", BuildConfig.UPDATE_DATE)
                    }

                    val status = state.updateStatusMessage
                    if (!status.isNullOrBlank() && state.availableUpdate == null && !state.isCheckingUpdate) {
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (state.availableUpdate != null) {
                        Button(
                            onClick = onOpenUpdateDialog,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cập nhật ${state.availableUpdate.tagName}")
                        }
                    } else {
                        FilledTonalButton(
                            onClick = onCheckUpdates,
                            enabled = !state.isCheckingUpdate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (state.isCheckingUpdate) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Đang kiểm tra…")
                            } else {
                                Icon(Icons.Outlined.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Kiểm tra cập nhật")
                            }
                        }
                    }
                }
            }
        }
    }
    }

    // CONFIRMATION BEFORE CHANGING AVATAR
    pendingAvatarPromptForBaby?.let { targetIsBaby ->
        AlertDialog(
            onDismissRequest = { pendingAvatarPromptForBaby = null },
            icon = { Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(if (targetIsBaby) "Đổi ảnh đại diện Em bé?" else "Đổi ảnh đại diện Mẹ bầu?") },
            text = {
                Text(
                    if (targetIsBaby) {
                        "Ảnh này sẽ hiển thị khi app ở chế độ Nuôi con và được đồng bộ với tài khoản gia đình."
                    } else {
                        "Ảnh này sẽ hiển thị khi app ở chế độ Thai kỳ và được đồng bộ với tài khoản gia đình."
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    avatarPickForBaby = targetIsBaby
                    pendingAvatarPromptForBaby = null
                    avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Chọn ảnh") }
            },
            dismissButton = {
                TextButton(onClick = { pendingAvatarPromptForBaby = null }) { Text("Hủy") }
            }
        )
    }

    // CONFIRMATION BEFORE UNLOCKING PROTECTED SECTIONS (ESPECIALLY MEDICAL / CCCD)
    pendingUnlockSection?.let { section ->
        AlertDialog(
            onDismissRequest = { pendingUnlockSection = null },
            icon = { Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Mở khóa ${section.title}?") },
            text = { Text(section.unlockMessage) },
            confirmButton = {
                Button(onClick = {
                    when (section) {
                        ProtectedSection.MOTHER -> motherUnlocked = true
                        ProtectedSection.MEDICAL -> medicalUnlocked = true
                        ProtectedSection.BABY -> babyUnlocked = true
                    }
                    pendingUnlockSection = null
                }) { Text("Đồng ý mở khóa") }
            },
            dismissButton = { TextButton(onClick = { pendingUnlockSection = null }) { Text("Giữ nguyên khóa") } }
        )
    }

    // CONFIRMATION BEFORE SAVING CHANGES
    pendingSaveSection?.let { section ->
        AlertDialog(
            onDismissRequest = { pendingSaveSection = null },
            icon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Xác nhận lưu thay đổi?") },
            text = { Text(section.saveMessage) },
            confirmButton = {
                Button(onClick = {
                    when (section) {
                        ProtectedSection.MOTHER -> {
                            onSaveMotherByWeek(motherName, weekSlider.roundToInt())
                            motherUnlocked = false
                        }
                        ProtectedSection.MEDICAL -> {
                            onSaveMotherMedical(bloodType, bhyt, cccd, phoneWife, allergy)
                            medicalUnlocked = false
                        }
                        ProtectedSection.BABY -> {
                            onSaveBabyProfile(
                                babyName,
                                babyGender,
                                babyDob,
                                birthW.toDoubleOrNull() ?: 0.0,
                                birthH.replace(',', '.').toDoubleOrNull() ?: 0.0
                            )
                            babyUnlocked = false
                        }
                    }
                    pendingSaveSection = null
                }) { Text("Xác nhận lưu") }
            },
            dismissButton = { TextButton(onClick = { pendingSaveSection = null }) { Text("Xem lại") } }
        )
    }

    if (showRestoreBackupConfirm) {
        AlertDialog(
            onDismissRequest = { showRestoreBackupConfirm = false },
            icon = { Icon(Icons.Outlined.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Khôi phục ảnh gốc từ Backup?") },
            text = {
                Text("Hệ thống sẽ khôi phục ${state.backupCount} ảnh gốc trước khi nén sang WebP và tạm dừng tự chuyển đổi để giữ nguyên trạng thái gốc.")
            },
            confirmButton = {
                Button(onClick = {
                    showRestoreBackupConfirm = false
                    onRestoreImageBackups()
                }) { Text("Khôi phục") }
            },
            dismissButton = { TextButton(onClick = { showRestoreBackupConfirm = false }) { Text("Hủy") } }
        )
    }

    if (showClearBackupConfirm) {
        AlertDialog(
            onDismissRequest = { showClearBackupConfirm = false },
            title = { Text("Dọn bản sao lưu trên máy?") },
            text = { Text("Xóa ${state.backupCount} bản sao lưu ảnh gốc lưu trên máy sau khi bạn đã kiểm tra ảnh WebP rõ đẹp. Ảnh trong Album và Firebase vẫn giữ nguyên.") },
            confirmButton = {
                Button(onClick = {
                    showClearBackupConfirm = false
                    onClearImageBackups()
                }) { Text("Dọn sao lưu") }
            },
            dismissButton = { TextButton(onClick = { showClearBackupConfirm = false }) { Text("Hủy") } }
        )
    }

    if (showMedicalDisclaimerDialog) {
        AlertDialog(
            onDismissRequest = { showMedicalDisclaimerDialog = false },
            icon = { Icon(Icons.Outlined.HealthAndSafety, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Miễn trừ Y khoa & Quyền riêng tư") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "1. Tuyên bố miễn trừ trách nhiệm y khoa",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Hello Baby cung cấp công cụ ghi chép hành trình thai kỳ, bảng đối chiếu tăng trưởng WHO / Bộ Y tế Việt Nam và kiến thức chăm sóc tham khảo từ WHO, CDC, AAP, Bệnh viện Từ Dũ và Nhi Đồng. Ứng dụng không phải thiết bị y tế và không thay thế khám, chẩn đoán hoặc đơn thuốc của bác sĩ. Khi mẹ hoặc bé có dấu hiệu bất thường (huyết áp ≥ 140/90 mmHg, giảm thai máy, sốt cao co giật, khó thở...), hãy liên hệ cơ sở y tế gần nhất.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "2. Quyền riêng tư & Xóa dữ liệu",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Dữ liệu hồ sơ, sổ khám và ảnh gia đình chỉ được lưu cục bộ trên máy, trên tài khoản Firebase của bạn và (nếu bạn tự bật) trong vùng ẩn appDataFolder trên Google Drive cá nhân — không chia sẻ hoặc bán dữ liệu cho bên thứ ba. Bạn có thể xóa vĩnh viễn toàn bộ tài khoản và dữ liệu bất kỳ lúc nào qua nút Xóa tài khoản trong Cài đặt.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showMedicalDisclaimerDialog = false }) { Text("Đã hiểu") }
            }
        )
    }

    if (showDeleteAccountDialog) {
        DeleteAccountConfirmDialog(
            hasAccount = state.authUid != null,
            isBusy = state.isDeletingAccount,
            onDismiss = { showDeleteAccountDialog = false },
            onConfirmDelete = {
                showDeleteAccountDialog = false
                onDeleteAccountAndData()
            }
        )
    }
}

@Composable
internal fun DeleteAccountConfirmDialog(
    hasAccount: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    var confirmInput by remember { mutableStateOf("") }
    val confirmed = confirmInput.trim().equals("XOA", ignoreCase = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
        title = { Text(if (hasAccount) "Xóa vĩnh viễn tài khoản & dữ liệu?" else "Xóa toàn bộ dữ liệu trên máy?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (hasAccount) {
                        "Thao tác này sẽ xóa toàn bộ dữ liệu trên Cloud Firestore, xóa ảnh trong vùng ẩn Google Drive (nếu đã cấp quyền), xóa bản sao lưu trên máy và xóa tài khoản đăng nhập. Không thể khôi phục sau khi xóa."
                    } else {
                        "Thao tác này sẽ xóa toàn bộ hồ sơ, sổ khám, ảnh sao lưu và bộ nhớ đệm trên máy."
                    },
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = confirmInput,
                    onValueChange = { confirmInput = it },
                    label = { Text("Nhập chữ XOA để xác nhận") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                enabled = confirmed && !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Xóa vĩnh viễn")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}

@Composable
private fun AvatarModeCard(
    title: String,
    subtitle: String,
    avatarBase64: String,
    isCurrentMode: Boolean,
    buttonLabel: String,
    modifier: Modifier = Modifier,
    onPick: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(if (isCurrentMode) 1.5.dp else 1.dp, if (isCurrentMode) MaterialTheme.colorScheme.primary else semantic.hairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProfileAvatarOrLogo(
                avatarBase64 = avatarBase64,
                contentDescription = title,
                modifier = Modifier.size(68.dp),
                ringBorder = BorderStroke(2.dp, if (isCurrentMode) MaterialTheme.colorScheme.primary else semantic.hairlineBorder)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = if (isCurrentMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            FilledTonalButton(
                onClick = onPick,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(buttonLabel, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun ProtectedInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}
