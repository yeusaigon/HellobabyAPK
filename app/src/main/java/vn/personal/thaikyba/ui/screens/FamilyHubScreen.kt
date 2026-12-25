package vn.personal.thaikyba.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryScrollableTabRow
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import vn.personal.thaikyba.R
import vn.personal.thaikyba.data.AlbumPhoto
import vn.personal.thaikyba.data.AppThemeMode
import vn.personal.thaikyba.data.GitHubUpdateChecker
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import vn.personal.thaikyba.ui.theme.decodeDataUrlBitmap
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private const val RELEASE_SHA1 = "3E:38:33:8E:98:63:AE:41:9C:92:7D:24:25:A0:68:D3:0C:25:42:A2"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyHubScreen(
    state: ThaiKyUiState,
    appVersionLabel: String,
    onSelectTab: (Int) -> Unit,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    // Album
    onAddPhotoUri: (Uri, String, String) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onAddVideo: (String, String) -> Unit,
    onDeleteVideo: (String) -> Unit,
    // Finance
    onDeleteFinance: (String) -> Unit,
    // Firebase Auth + Family Sync
    onGoogleIdToken: (String) -> Unit,
    onEmailAuth: (String, String, Boolean) -> Unit,
    onAuthError: (String) -> Unit,
    onSaveFamilySync: (String, String, String) -> Unit,
    onSignOut: () -> Unit,
    // Profile, Theme & Updates
    onToggleMode: () -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSaveMotherByWeek: (String, Int) -> Unit,
    onSaveMotherMedical: (String, String, String, String, String) -> Unit,
    onSaveBabyProfile: (String, String, String, Double, Double) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit
) {
    val tabTitles = listOf("Kỷ niệm", "Tài chính", "Đồng bộ", "Hồ sơ & Cài đặt")
    val pagerState = rememberPagerState(initialPage = state.familyTab.coerceIn(0, 3)) { 4 }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.familyTab) {
        val target = state.familyTab.coerceIn(0, 3)
        if (pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        if (state.familyTab != pagerState.currentPage) {
            onSelectTab(pagerState.currentPage)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text("Gia đình & Hệ thống", style = MaterialTheme.typography.headlineSmall)
        }

        SecondaryScrollableTabRow(
            selectedTabIndex = pagerState.currentPage,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    text = { Text(title, fontWeight = if (pagerState.currentPage == index) FontWeight.ExtraBold else FontWeight.SemiBold) }
                )
            }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            when (page) {
                0 -> AlbumGridPane(state, onAddPhotoUri, onDeletePhoto, onAddVideo, onDeleteVideo)
                1 -> FinancePane(state, onOpenQuickLog, onDeleteFinance)
                2 -> AuthAndSyncPane(state, onGoogleIdToken, onEmailAuth, onAuthError, onSaveFamilySync, onSignOut)
                else -> ProfileAndSettingsPane(
                    state = state,
                    appVersionLabel = appVersionLabel,
                    onToggleMode = onToggleMode,
                    onSetThemeMode = onSetThemeMode,
                    onSetDynamicColor = onSetDynamicColor,
                    onSaveMotherByWeek = onSaveMotherByWeek,
                    onSaveMotherMedical = onSaveMotherMedical,
                    onSaveBabyProfile = onSaveBabyProfile,
                    onCheckUpdates = onCheckUpdates,
                    onOpenUpdateDialog = onOpenUpdateDialog
                )
            }
        }
    }
}

@Composable
private fun AlbumGridPane(
    state: ThaiKyUiState,
    onAddPhotoUri: (Uri, String, String) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onAddVideo: (String, String) -> Unit,
    onDeleteVideo: (String) -> Unit
) {
    val context = LocalContext.current
    var mediaTab by remember { mutableIntStateOf(0) }
    var catFilter by remember { mutableStateOf("all") }
    var lightboxPhoto by remember { mutableStateOf<AlbumPhoto?>(null) }
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var uploadCat by remember { mutableStateOf("sieu-am") }
    var uploadNote by remember { mutableStateOf("") }
    var showVideoDialog by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            pendingPhotoUri = uri
            uploadCat = "sieu-am"
            uploadNote = ""
        }
    }

    val filteredPhotos = remember(state.photos, catFilter) {
        if (catFilter == "all") state.photos else state.photos.filter { it.category == catFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                    SegmentedButton(selected = mediaTab == 0, onClick = { mediaTab = 0 }, shape = SegmentedButtonDefaults.itemShape(0, 2)) {
                        Text("Ảnh (${state.photos.size})")
                    }
                    SegmentedButton(selected = mediaTab == 1, onClick = { mediaTab = 1 }, shape = SegmentedButtonDefaults.itemShape(1, 2)) {
                        Text("Video (${state.videos.size})")
                    }
                }
                FilledTonalButton(onClick = {
                    if (mediaTab == 0) picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    else showVideoDialog = true
                }) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Thêm")
                }
            }
        }

        if (mediaTab == 0) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("all" to "Tất cả", "sieu-am" to "Siêu âm", "don-thuoc" to "Đơn thuốc", "khac" to "Khác")) { (k, lbl) ->
                        FilterChip(selected = catFilter == k, onClick = { catFilter = k }, label = { Text(lbl) })
                    }
                }
            }
            if (filteredPhotos.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Text("Chưa có ảnh trong mục này. Bấm + Thêm để lưu ảnh kỷ niệm.", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(filteredPhotos.chunked(3)) { rowPhotos ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowPhotos.forEach { photo ->
                            val bmp = remember(photo.id) { decodeDataUrlBitmap(photo.imageDataUrl) }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .clickable { lightboxPhoto = photo }
                            ) {
                                if (bmp != null) {
                                    Image(bitmap = bmp, contentDescription = photo.note, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                }
                                Surface(
                                    modifier = Modifier.align(Alignment.BottomStart).padding(5.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.Black.copy(alpha = 0.55f)
                                ) {
                                    Text(
                                        text = when (photo.category) {
                                            "sieu-am" -> "Siêu âm"
                                            "don-thuoc" -> "Đơn thuốc"
                                            else -> "Kỷ niệm"
                                        },
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        repeat(3 - rowPhotos.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        } else {
            if (state.videos.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        Text("Chưa có video YouTube nào. Bấm + Thêm để dán link.", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(state.videos, key = { it.id }) { vid ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                val target = vid.url.ifBlank { "https://www.youtube.com/watch?v=${vid.youtubeId}" }
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target))) }
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.errorContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.PlayCircleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(vid.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("YouTube · ${vid.dateLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteVideo(vid.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa")
                            }
                        }
                    }
                }
            }
        }
    }

    val active = lightboxPhoto
    if (active != null) {
        val bmp = remember(active.id) { decodeDataUrlBitmap(active.imageDataUrl) }
        Dialog(onDismissRequest = { lightboxPhoto = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.94f))) {
                if (bmp != null) {
                    Image(bitmap = bmp, contentDescription = active.note, modifier = Modifier.fillMaxSize().padding(16.dp), contentScale = ContentScale.Fit)
                }
                Row(modifier = Modifier.fillMaxWidth().padding(18.dp).align(Alignment.TopCenter), horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = { onDeletePhoto(active.id); lightboxPhoto = null }, modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.2f))) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa", tint = Color.White)
                    }
                    IconButton(onClick = { lightboxPhoto = null }, modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.2f))) {
                        Icon(Icons.Outlined.Close, contentDescription = "Đóng", tint = Color.White)
                    }
                }
                Column(modifier = Modifier.fillMaxWidth().align(Alignment.BottomStart).background(Color.Black.copy(alpha = 0.6f)).padding(16.dp)) {
                    Text(active.dateLabel, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                    if (active.note.isNotBlank()) Text(active.note, style = MaterialTheme.typography.titleSmall, color = Color.White)
                }
            }
        }
    }

    if (pendingPhotoUri != null) {
        AlertDialog(
            onDismissRequest = { pendingPhotoUri = null },
            title = { Text("Lưu ảnh vào Album") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("sieu-am" to "Siêu âm", "don-thuoc" to "Đơn thuốc", "khac" to "Khác")) { (k, lbl) ->
                            FilterChip(selected = uploadCat == k, onClick = { uploadCat = k }, label = { Text(lbl) })
                        }
                    }
                    OutlinedTextField(value = uploadNote, onValueChange = { uploadNote = it }, label = { Text("Ghi chú ảnh") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    pendingPhotoUri?.let { onAddPhotoUri(it, uploadCat, uploadNote) }
                    pendingPhotoUri = null
                }) { Text("Lưu ảnh") }
            },
            dismissButton = { TextButton(onClick = { pendingPhotoUri = null }) { Text("Hủy") } }
        )
    }

    if (showVideoDialog) {
        var title by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showVideoDialog = false },
            title = { Text("Thêm video YouTube") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tiêu đề") }, singleLine = true)
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Link YouTube") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = { onAddVideo(title, url); showVideoDialog = false }) { Text("Thêm") }
            },
            dismissButton = { TextButton(onClick = { showVideoDialog = false }) { Text("Hủy") } }
        )
    }
}

@Composable
private fun FinancePane(
    state: ThaiKyUiState,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    onDeleteFinance: (String) -> Unit
) {
    val semantic = LocalSemanticColors.current
    val fmt = remember { NumberFormat.getInstance(Locale("vi", "VN")) }
    val totalShop = state.financeTxs.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = semantic.amberContainer) {
                Row(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("TỔNG CHI TIÊU ĐÃ GHI", style = MaterialTheme.typography.labelSmall, color = semantic.onAmberContainer)
                        Text("${fmt.format(totalShop)} đ", style = MaterialTheme.typography.headlineMedium, color = semantic.onAmberContainer)
                        Text("Khám thai: ${fmt.format(state.profile.examCostVnd)} đ", style = MaterialTheme.typography.bodySmall, color = semantic.onAmberContainer.copy(alpha = 0.85f))
                    }
                    Button(onClick = { onOpenQuickLog(QuickLogKind.FINANCE, null) }) { Text("+ Chi") }
                }
            }
        }
        items(state.financeTxs, key = { it.id }) { tx ->
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.notes.ifBlank { tx.category }, style = MaterialTheme.typography.titleSmall)
                        Text(tx.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${fmt.format(tx.amount)} đ", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { onDeleteFinance(tx.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa")
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthAndSyncPane(
    state: ThaiKyUiState,
    onGoogleIdToken: (String) -> Unit,
    onEmailAuth: (String, String, Boolean) -> Unit,
    onAuthError: (String) -> Unit,
    onSaveFamilySync: (String, String, String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val semantic = LocalSemanticColors.current
    val webClientId = stringResource(R.string.default_web_client_id)

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }
    var copiedSha by remember { mutableStateOf(false) }
    var copiedUid by remember { mutableStateOf(false) }
    var syncRole by remember(state.profile.syncRole) { mutableStateOf(state.profile.syncRole.ifBlank { "primary" }) }
    var partnerUid by remember(state.profile.partnerUid) { mutableStateOf(state.profile.partnerUid) }
    var partnerName by remember(state.profile.partnerName) { mutableStateOf(state.profile.partnerName) }

    fun triggerGoogleSignIn() {
        scope.launch {
            runCatching {
                val cm = CredentialManager.create(context)
                val opt = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val req = GetCredentialRequest.Builder().addCredentialOption(opt).build()
                val resp = cm.getCredential(context = context, request = req)
                val cred = resp.credential
                if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    onGoogleIdToken(GoogleIdTokenCredential.createFrom(cred.data).idToken)
                } else {
                    onAuthError("Không nhận được Google ID Token hợp lệ.")
                }
            }.onFailure { err ->
                onAuthError("Lỗi Google Sign-In: ${err.localizedMessage ?: err.javaClass.simpleName}")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.authUid != null) {
            item {
                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(shape = RoundedCornerShape(50), color = semantic.mintContainer) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Outlined.CloudDone, contentDescription = null, tint = semantic.success, modifier = Modifier.size(16.dp))
                                Text(if (state.cloudSynced) "Đã đồng bộ 13 bảng Firestore (mebau-926a7)" else "Đang tải...", style = MaterialTheme.typography.labelMedium, color = semantic.success)
                            }
                        }
                        Text(state.authDisplayName ?: state.profile.motherName, style = MaterialTheme.typography.titleLarge)
                        if (!state.authEmail.isNullOrBlank()) Text(state.authEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Đăng xuất")
                        }
                    }
                }
            }

            item {
                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.PeopleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Đồng bộ Vợ – Chồng", style = MaterialTheme.typography.titleMedium)
                        }
                        Text("Mã liên kết của bạn (My Link Code)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(state.authUid, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                IconButton(onClick = {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cb.setPrimaryClip(ClipData.newPlainText("HelloBabyUID", state.authUid))
                                    copiedUid = true
                                }) {
                                    Icon(if (copiedUid) Icons.Outlined.CheckCircle else Icons.Outlined.ContentCopy, contentDescription = "Sao chép", modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(selected = syncRole != "partner", onClick = { syncRole = "primary" }, shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text("Chính (Mẹ)") }
                            SegmentedButton(selected = syncRole == "partner", onClick = { syncRole = "partner" }, shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text("Bạn đời") }
                        }

                        if (syncRole == "partner") {
                            OutlinedTextField(value = partnerUid, onValueChange = { partnerUid = it }, label = { Text("Dán UID tài khoản chính") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = partnerName, onValueChange = { partnerName = it }, label = { Text("Tên gợi nhớ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                        Button(onClick = { onSaveFamilySync(syncRole, partnerUid, partnerName) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Lưu cấu hình đồng bộ")
                        }
                        if (!state.authMessage.isNullOrBlank()) {
                            Text(state.authMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        } else {
            item {
                Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Đăng nhập & Đồng bộ Web", style = MaterialTheme.typography.titleLarge)
                        Button(onClick = { triggerGoogleSignIn() }, enabled = !state.isAuthBusy, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            if (state.isAuthBusy) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            else {
                                Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Đăng nhập bằng Google")
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HorizontalDivider(modifier = Modifier.weight(1f))
                            Text("hoặc Email", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            HorizontalDivider(modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Mật khẩu") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedButton(onClick = { onEmailAuth(email, password, isSignUp) }, enabled = !state.isAuthBusy, modifier = Modifier.fillMaxWidth()) {
                            Text(if (isSignUp) "Tạo tài khoản Email" else "Đăng nhập bằng Email")
                        }
                        TextButton(onClick = { isSignUp = !isSignUp }) {
                            Text(if (isSignUp) "Đã có tài khoản? Đăng nhập" else "Chưa có tài khoản? Tạo mới")
                        }
                        if (!state.authMessage.isNullOrBlank()) {
                            Text(state.authMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Mã SHA-1 Firebase Console", style = MaterialTheme.typography.labelLarge)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(RELEASE_SHA1, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            IconButton(onClick = {
                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cb.setPrimaryClip(ClipData.newPlainText("SHA-1", RELEASE_SHA1))
                                copiedSha = true
                            }) {
                                Icon(if (copiedSha) Icons.Outlined.CheckCircle else Icons.Outlined.ContentCopy, contentDescription = "Sao chép SHA-1", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileAndSettingsPane(
    state: ThaiKyUiState,
    appVersionLabel: String,
    onToggleMode: () -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSaveMotherByWeek: (String, Int) -> Unit,
    onSaveMotherMedical: (String, String, String, String, String) -> Unit,
    onSaveBabyProfile: (String, String, String, Double, Double) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit
) {
    val isPostpartum = state.profile.appMode == "postpartum"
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
    var savedBanner by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // App Version & GitHub Release Updater Card
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hello Baby $appVersionLabel", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(GitHubUpdateChecker.REPO_URL.removePrefix("https://"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    if (!state.updateStatusMessage.isNullOrBlank()) {
                        Text(state.updateStatusMessage, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onCheckUpdates,
                            enabled = !state.isCheckingUpdate,
                            modifier = Modifier.weight(1f)
                        ) {
                            if (state.isCheckingUpdate) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            } else {
                                Text("Kiểm tra cập nhật")
                            }
                        }
                        if (state.availableUpdate != null) {
                            FilledTonalButton(onClick = onOpenUpdateDialog, modifier = Modifier.weight(1f)) {
                                Text("Tải ${state.availableUpdate.tagName}")
                            }
                        }
                    }
                }
            }
        }

        // Material 3 Native Appearance Settings
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Giao diện Google Material 3", style = MaterialTheme.typography.titleMedium)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(selected = state.themeMode == AppThemeMode.SYSTEM, onClick = { onSetThemeMode(AppThemeMode.SYSTEM) }, shape = SegmentedButtonDefaults.itemShape(0, 3)) {
                            Text("Hệ thống")
                        }
                        SegmentedButton(selected = state.themeMode == AppThemeMode.LIGHT, onClick = { onSetThemeMode(AppThemeMode.LIGHT) }, shape = SegmentedButtonDefaults.itemShape(1, 3)) {
                            Text("Sáng")
                        }
                        SegmentedButton(selected = state.themeMode == AppThemeMode.DARK, onClick = { onSetThemeMode(AppThemeMode.DARK) }, shape = SegmentedButtonDefaults.itemShape(2, 3)) {
                            Text("Tối OLED")
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Material You (Dynamic Color)", style = MaterialTheme.typography.titleSmall)
                                Text("Tự động lấy bảng màu theo hình nền máy", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = state.dynamicColorEnabled, onCheckedChange = onSetDynamicColor)
                        }
                    }

                    Text("Chế độ theo dõi (đồng bộ Web)", style = MaterialTheme.typography.titleSmall)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(selected = !isPostpartum, onClick = { if (isPostpartum) onToggleMode() }, shape = SegmentedButtonDefaults.itemShape(0, 2)) {
                            Text("Thai kỳ")
                        }
                        SegmentedButton(selected = isPostpartum, onClick = { if (!isPostpartum) onToggleMode() }, shape = SegmentedButtonDefaults.itemShape(1, 2)) {
                            Text("Nuôi con")
                        }
                    }
                }
            }
        }

        // Mother Profile
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Hồ sơ Mẹ bầu", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(value = motherName, onValueChange = { motherName = it }, label = { Text("Tên mẹ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Tuần thai: Tuần ${weekSlider.roundToInt()}", style = MaterialTheme.typography.bodyMedium)
                    Slider(value = weekSlider, onValueChange = { weekSlider = it }, valueRange = 1f..42f)
                    Button(onClick = { onSaveMotherByWeek(motherName, weekSlider.roundToInt()); savedBanner = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Lưu hồ sơ mẹ")
                    }
                }
            }
        }

        // Medical Records
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Thông tin y tế & Giấy tờ", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = bloodType, onValueChange = { bloodType = it.uppercase() }, label = { Text("Nhóm máu") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = phoneWife, onValueChange = { phoneWife = it.filter(Char::isDigit).take(11) }, label = { Text("SĐT Mẹ") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = bhyt, onValueChange = { bhyt = it }, label = { Text("Số thẻ BHYT") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cccd, onValueChange = { cccd = it }, label = { Text("Số CCCD") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = allergy, onValueChange = { allergy = it }, label = { Text("Dị ứng") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    FilledTonalButton(onClick = { onSaveMotherMedical(bloodType, bhyt, cccd, phoneWife, allergy); savedBanner = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Lưu thông tin y tế")
                    }
                }
            }
        }

        // Baby Profile
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Hồ sơ Em bé", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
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
                    Button(onClick = {
                        onSaveBabyProfile(babyName, babyGender, babyDob, birthW.toDoubleOrNull() ?: 0.0, birthH.replace(',', '.').toDoubleOrNull() ?: 0.0)
                        savedBanner = true
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Lưu hồ sơ bé")
                    }
                }
            }
        }

        if (savedBanner) {
            item {
                val semantic = LocalSemanticColors.current
                Surface(shape = RoundedCornerShape(14.dp), color = semantic.mintContainer) {
                    Text("Đã lưu thay đổi và đồng bộ!", modifier = Modifier.padding(12.dp), color = semantic.onMintContainer, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
