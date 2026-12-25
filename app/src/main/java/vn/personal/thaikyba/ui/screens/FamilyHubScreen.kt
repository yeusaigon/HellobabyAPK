package vn.personal.thaikyba.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import vn.personal.thaikyba.R
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import vn.personal.thaikyba.ui.theme.ScreenWidthTier
import java.text.NumberFormat
import java.util.Locale

private const val RELEASE_SHA1 = "3E:38:33:8E:98:63:AE:41:9C:92:7D:24:25:A0:68:D3:0C:25:42:A2"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyHubScreen(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    onSelectTab: (Int) -> Unit,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    // Samsung Gallery Album & Video
    onAddPhotoUri: (Uri, String, String) -> Unit,
    onUpdatePhotoNote: (String, String) -> Unit,
    onUpdatePhotosCategory: (List<String>, String) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onDeletePhotosBatch: (List<String>) -> Unit,
    onAddVideo: (String, String) -> Unit,
    onDeleteVideo: (String) -> Unit,
    // Finance
    onDeleteFinance: (String) -> Unit,
    // Firebase Auth + Family Sync
    onGoogleIdToken: (String) -> Unit,
    onEmailAuth: (String, String, Boolean) -> Unit,
    onAuthError: (String) -> Unit,
    onSaveFamilySync: (String, String, String) -> Unit,
    onSignOut: () -> Unit
) {
    val tabTitles = listOf("Kỷ niệm", "Tài chính", "Đồng bộ")
    val pagerState = rememberPagerState(initialPage = state.familyTab.coerceIn(0, 2)) { 3 }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.familyTab) {
        val target = state.familyTab.coerceIn(0, 2)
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
                0 -> SamsungGalleryPane(
                    state = state,
                    widthTier = widthTier,
                    onAddPhotoUri = onAddPhotoUri,
                    onUpdatePhotoNote = onUpdatePhotoNote,
                    onUpdatePhotosCategory = onUpdatePhotosCategory,
                    onDeletePhoto = onDeletePhoto,
                    onDeletePhotosBatch = onDeletePhotosBatch,
                    onAddVideo = onAddVideo,
                    onDeleteVideo = onDeleteVideo
                )
                1 -> FinancePane(state, widthTier, onOpenQuickLog, onDeleteFinance)
                else -> AuthAndSyncPane(state, widthTier, onGoogleIdToken, onEmailAuth, onAuthError, onSaveFamilySync, onSignOut)
            }
        }
    }
}

@Composable
private fun FinancePane(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    onDeleteFinance: (String) -> Unit
) {
    val semantic = LocalSemanticColors.current
    val fmt = remember { NumberFormat.getInstance(Locale("vi", "VN")) }
    val totalShop = state.financeTxs.sumOf { it.amount }
    val maxColWidth = if (widthTier >= ScreenWidthTier.TABLET) 820.dp else 960.dp

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = maxColWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = semantic.amberContainer,
                    border = BorderStroke(1.dp, semantic.hairlineBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Tổng chi tiêu", style = MaterialTheme.typography.labelLarge, color = semantic.onAmberContainer)
                            Text("${fmt.format(totalShop)} đ", style = MaterialTheme.typography.headlineMedium, color = semantic.onAmberContainer)
                            Text("Khám thai: ${fmt.format(state.profile.examCostVnd)} đ", style = MaterialTheme.typography.bodySmall, color = semantic.onAmberContainer.copy(alpha = 0.85f))
                        }
                        Button(onClick = { onOpenQuickLog(QuickLogKind.FINANCE, null) }, shape = RoundedCornerShape(14.dp)) {
                            Text("+ Chi")
                        }
                    }
                }
            }
            items(state.financeTxs, key = { it.id }) { tx ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, semantic.hairlineBorder)
                ) {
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
}

@Composable
private fun AuthAndSyncPane(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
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

    val syncMaxWidth = if (widthTier >= ScreenWidthTier.TABLET) 760.dp else 960.dp

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = syncMaxWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.authUid != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, semantic.hairlineBorder)
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(shape = RoundedCornerShape(50), color = semantic.mintContainer) {
                                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Outlined.CloudDone, contentDescription = null, tint = semantic.success, modifier = Modifier.size(16.dp))
                                    Text(if (state.cloudSynced) "Đã đồng bộ" else "Đang đồng bộ...", style = MaterialTheme.typography.labelMedium, color = semantic.success)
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
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, semantic.hairlineBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(18.dp)
                                .animateContentSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.PeopleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Đồng bộ Vợ – Chồng", style = MaterialTheme.typography.titleMedium)
                            }
                            Text("Mã liên kết (UID)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                OutlinedTextField(value = partnerUid, onValueChange = { partnerUid = it }, label = { Text("UID tài khoản chính") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = partnerName, onValueChange = { partnerName = it }, label = { Text("Tên gọi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            }
                            Button(onClick = { onSaveFamilySync(syncRole, partnerUid, partnerName) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Lưu đồng bộ")
                            }
                            if (!state.authMessage.isNullOrBlank()) {
                                Text(state.authMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            } else {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, semantic.hairlineBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(18.dp)
                                .animateContentSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Đồng bộ tài khoản", style = MaterialTheme.typography.titleLarge)
                            Button(onClick = { triggerGoogleSignIn() }, enabled = !state.isAuthBusy, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                if (state.isAuthBusy) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                else {
                                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Tiếp tục với Google")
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
                                Text(if (isSignUp) "Đăng ký" else "Đăng nhập")
                            }
                            TextButton(onClick = { isSignUp = !isSignUp }) {
                                Text(if (isSignUp) "Đã có tài khoản? Đăng nhập" else "Chưa có tài khoản? Đăng ký")
                            }
                            if (!state.authMessage.isNullOrBlank()) {
                                Text(state.authMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, semantic.hairlineBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("SHA-1 Firebase", style = MaterialTheme.typography.labelLarge)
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
}
