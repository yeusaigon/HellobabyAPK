package vn.personal.thaikyba.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import vn.personal.thaikyba.R
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import vn.personal.thaikyba.ui.theme.ScreenWidthTier

@Composable
internal fun AuthAndSyncPane(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    onGoogleIdToken: (String) -> Unit,
    onEmailAuth: (String, String, Boolean) -> Unit,
    onAuthError: (String) -> Unit,
    onSaveFamilySync: (String, String, String) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccountAndData: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val semantic = LocalSemanticColors.current
    val webClientId = stringResource(R.string.default_web_client_id)

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isSignUp by remember { mutableStateOf(false) }
    var copiedUid by remember { mutableStateOf(false) }
    var syncRole by remember(state.profile.syncRole) { mutableStateOf(state.profile.syncRole.ifBlank { "primary" }) }
    var partnerUid by remember(state.profile.partnerUid) { mutableStateOf(state.profile.partnerUid) }
    var partnerName by remember(state.profile.partnerName) { mutableStateOf(state.profile.partnerName) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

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
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.authUid != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, semantic.hairlineBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Outlined.CloudDone, contentDescription = null, tint = semantic.success, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = state.authDisplayName ?: state.profile.motherName,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (!state.authEmail.isNullOrBlank()) {
                                        Text(
                                            text = state.authEmail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = onSignOut,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Đăng xuất", maxLines = 1)
                                }
                            }
                        }
                    }
                }

                item {
                    val savedRole = state.profile.syncRole.ifBlank { "primary" }
                    val syncDirty = syncRole != savedRole ||
                        (syncRole == "partner" && (partnerUid != state.profile.partnerUid || partnerName != state.profile.partnerName))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, semantic.hairlineBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(14.dp)
                                .animateContentSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.PeopleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text("Đồng bộ Vợ – Chồng", style = MaterialTheme.typography.titleMedium)
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "UID: ${state.authUid}",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    IconButton(
                                        onClick = {
                                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cb.setPrimaryClip(ClipData.newPlainText("HelloBabyUID", state.authUid))
                                            copiedUid = true
                                        },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(if (copiedUid) Icons.Outlined.CheckCircle else Icons.Outlined.ContentCopy, contentDescription = "Sao chép UID", modifier = Modifier.size(16.dp))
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
                            if (syncDirty || syncRole == "partner") {
                                Button(onClick = { onSaveFamilySync(syncRole, partnerUid, partnerName) }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Lưu đồng bộ")
                                }
                            }
                            if (!state.authMessage.isNullOrBlank()) {
                                Text(state.authMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !state.isDeletingAccount) { showDeleteAccountDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (state.isDeletingAccount) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.error)
                            } else {
                                Icon(Icons.Outlined.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = if (state.isDeletingAccount) "Đang xóa tài khoản & dữ liệu…" else "Xóa tài khoản & toàn bộ dữ liệu",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    state.deleteAccountStatus?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                        )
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
            }
        }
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
