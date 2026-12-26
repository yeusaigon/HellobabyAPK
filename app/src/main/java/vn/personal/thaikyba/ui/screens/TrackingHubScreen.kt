package vn.personal.thaikyba.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Vaccines
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryScrollableTabRow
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import vn.personal.thaikyba.R
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.data.GrowthStandardMode
import vn.personal.thaikyba.data.PercentileAnalysis
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import vn.personal.thaikyba.ui.theme.ScreenWidthTier
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingHubScreen(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    onSelectTab: (Int) -> Unit,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    // Pregnancy
    onIncrementKick: () -> Unit,
    onFinishKick: () -> Unit,
    onCancelKick: () -> Unit,
    onDeleteKick: (String) -> Unit,
    onDeleteVital: (String) -> Unit,
    onToggleBagItem: (String) -> Unit,
    onAddBagItem: (String, String) -> Unit,
    // Postpartum
    onToggleVaccine: (String) -> Unit,
    onSetGrowthStandard: (GrowthStandardMode) -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val isPostpartum = state.profile.appMode == "postpartum"
    val isTablet = widthTier >= ScreenWidthTier.TABLET
    val tabTitles = if (isPostpartum) {
        listOf("Tăng trưởng & Cân mẹ", "Tiêm chủng", "Huyết áp / Đường")
    } else {
        listOf("Thai máy", "Huyết áp / Đường", "Đồ đi sinh")
    }

    key(isPostpartum) {
        val pagerState = rememberPagerState(initialPage = state.trackingTab.coerceIn(0, tabTitles.lastIndex)) { tabTitles.size }
        val scope = rememberCoroutineScope()

        LaunchedEffect(state.trackingTab, tabTitles.size) {
            val target = state.trackingTab.coerceIn(0, tabTitles.lastIndex)
            if (pagerState.currentPage != target) {
                pagerState.animateScrollToPage(target)
            }
        }
        LaunchedEffect(pagerState.currentPage) {
            if (state.trackingTab != pagerState.currentPage) {
                onSelectTab(pagerState.currentPage)
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            SecondaryScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                edgePadding = if (isTablet) 24.dp else 12.dp,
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
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Box(
                        modifier = if (isTablet) Modifier.widthIn(max = 960.dp).fillMaxSize() else Modifier.fillMaxSize()
                    ) {
                        if (!isPostpartum) {
                            when (page) {
                                0 -> KickCounterPane(state, onIncrementKick, onFinishKick, onCancelKick, onDeleteKick)
                                1 -> UnifiedHealthAndCheckupsPane(state, onOpenQuickLog = onOpenQuickLog, onDeleteVital = onDeleteVital)
                                else -> HospitalBagPane(state, isTablet, onToggleBagItem, onAddBagItem)
                            }
                        } else {
                            when (page) {
                                0 -> GrowthAndMotherWeightPane(state, onOpenQuickLog, onSetGrowthStandard, onOpenSettings)
                                1 -> VaccinesPane(state, isTablet, onToggleVaccine)
                                else -> UnifiedHealthAndCheckupsPane(state, onOpenQuickLog = onOpenQuickLog, onDeleteVital = onDeleteVital)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KickCounterPane(
    state: ThaiKyUiState,
    onIncrementKick: () -> Unit,
    onFinishKick: () -> Unit,
    onCancelKick: () -> Unit,
    onDeleteKick: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val semantic = LocalSemanticColors.current
    val mins = state.kickSecondsLeft / 60
    val secs = state.kickSecondsLeft % 60
    val timerText = String.format(Locale.US, "%02d:%02d", mins, secs)
    var pulseTrigger by remember { mutableStateOf(false) }
    LaunchedEffect(state.kickCount) {
        if (state.kickCount > 0) {
            pulseTrigger = true
            kotlinx.coroutines.delay(130)
            pulseTrigger = false
        }
    }
    val heartScale by animateFloatAsState(
        targetValue = if (pulseTrigger) 1.09f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "kickPulse"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (state.kickRunning) "ĐANG ĐẾM THAI MÁY (1 GIỜ)" else "CHẠM KHI BÉ ĐẠP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(text = timerText, fontSize = 36.sp, fontWeight = FontWeight.Black)

                    Box(
                        modifier = Modifier
                            .size(138.dp)
                            .graphicsLayer {
                                scaleX = heartScale
                                scaleY = heartScale
                            }
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary.copy(alpha = if (state.kickRunning) 1f else 0.9f))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onIncrementKick()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                            Text("${state.kickCount}", fontSize = 36.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Text("lần đạp", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.9f))
                        }
                    }

                    Text("Chuẩn: >= 4 lần/giờ là bình thường", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    if (state.kickRunning) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = onCancelKick, modifier = Modifier.weight(1f)) { Text("Hủy") }
                            Button(onClick = onFinishKick, modifier = Modifier.weight(1f)) { Text("Lưu phiên") }
                        }
                    }
                }
            }
        }

        item { Text("Lịch sử (${state.kickHistory.size})", style = MaterialTheme.typography.titleMedium) }
        if (state.kickHistory.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Text(
                        text = "Chưa có phiên đếm nào. Mẹ nên đếm sau bữa ăn tối khi bé thức nhiều nhất.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.kickHistory, key = { it.id }) { session ->
                val isNormal = session.status == "normal"
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${session.kicksCount} cử động · ${session.durationMinutes} phút", style = MaterialTheme.typography.titleSmall)
                            Text("${session.dateLabel} lúc ${session.timeLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = (if (isNormal) semantic.success else semantic.danger).copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = if (isNormal) "Bình thường" else "Theo dõi",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = if (isNormal) semantic.success else semantic.danger,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        IconButton(onClick = { onDeleteKick(session.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnifiedHealthAndCheckupsPane(
    state: ThaiKyUiState,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    onDeleteVital: (String) -> Unit
) {
    var showBpGuide by remember { mutableStateOf(false) }
    var showBsGuide by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { onOpenQuickLog(QuickLogKind.BP, null) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Outlined.MonitorHeart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("+ Huyết áp")
                }
                FilledTonalButton(onClick = { onOpenQuickLog(QuickLogKind.BS, null) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                    Text("+ Đường huyết")
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable { showBpGuide = true },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.bp_guide),
                            contentDescription = "Cách đo huyết áp",
                            modifier = Modifier.fillMaxWidth().height(84.dp).clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Text("Cách đo Huyết áp", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable { showBsGuide = true },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.bs_guide),
                            contentDescription = "Cách đo đường huyết",
                            modifier = Modifier.fillMaxWidth().height(84.dp).clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Text("Cách đo Đường huyết", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        if (state.healthVitals.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Text("Chưa có chỉ số Huyết áp / Đường huyết nào.", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(state.healthVitals, key = { it.id }) { item ->
                val title = when (item.type) {
                    "bp" -> "Huyết áp: ${item.systolic}/${item.diastolic} mmHg"
                    "bs" -> "Đường huyết: ${item.bloodSugar} ${item.sugarUnit}"
                    "weight" -> "Cân nặng mẹ: ${item.weightKg} kg"
                    else -> item.type
                }
                Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall)
                            Text(item.datetime.replace("T", " "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (item.notes.isNotBlank()) Text(item.notes, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { onDeleteVital(item.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa")
                        }
                    }
                }
            }
        }
    }

    if (showBpGuide) {
        AlertDialog(
            onDismissRequest = { showBpGuide = false },
            title = { Text("Hướng dẫn đo Huyết áp") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(painter = painterResource(id = R.drawable.bp_guide), contentDescription = null, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.FillWidth)
                    Text("• Nghỉ yên tĩnh 5 phút trước đo.\n• Bình thường: < 120/80 mmHg.\n• Cảnh báo: >= 140/90 mmHg (cần khám ngay).", style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = { TextButton(onClick = { showBpGuide = false }) { Text("Đóng") } }
        )
    }

    if (showBsGuide) {
        AlertDialog(
            onDismissRequest = { showBsGuide = false },
            title = { Text("Hướng dẫn đo Đường huyết") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(painter = painterResource(id = R.drawable.bs_guide), contentDescription = null, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)), contentScale = ContentScale.FillWidth)
                    Text("• Lúc đói: < 5.1 mmol/L (< 92 mg/dL).\n• Sau ăn 1h: < 7.8 mmol/L.\n• Sau ăn 2h: < 6.7 mmol/L.", style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = { TextButton(onClick = { showBsGuide = false }) { Text("Đóng") } }
        )
    }
}

@Composable
private fun HospitalBagPane(
    state: ThaiKyUiState,
    isTablet: Boolean,
    onToggleItem: (String) -> Unit,
    onAddItem: (String, String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    val done = state.hospitalBagItems.count { it.isChecked }
    val total = state.hospitalBagItems.size.coerceAtLeast(1)
    val animatedProgress by animateFloatAsState(
        targetValue = (done.toFloat() / total.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "bagProgress"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Giỏ đồ đi sinh", style = MaterialTheme.typography.titleMedium)
                            Text("Đã chuẩn bị $done/${state.hospitalBagItems.size} món", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        FilledTonalIconButton(onClick = { showAdd = true }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Outlined.Add, contentDescription = "Thêm món")
                        }
                    }
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                    )
                }
            }
        }

        if (!isTablet) {
            items(state.hospitalBagItems, key = { it.id }) { item ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { onToggleItem(item.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = item.isChecked, onCheckedChange = { onToggleItem(item.id) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.label, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = when (item.category) {
                                    "giay-to" -> "Giấy tờ"
                                    "cho-me" -> "Cho Mẹ"
                                    "cho-be" -> "Cho Bé"
                                    else -> "Khác"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            items(state.hospitalBagItems.chunked(2), key = { "brow_${it.first().id}" }) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { item ->
                        Surface(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable { onToggleItem(item.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = item.isChecked, onCheckedChange = { onToggleItem(item.id) })
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.label, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = when (item.category) {
                                            "giay-to" -> "Giấy tờ"
                                            "cho-me" -> "Cho Mẹ"
                                            "cho-be" -> "Cho Bé"
                                            else -> "Khác"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    if (showAdd) {
        var label by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Thêm đồ đi sinh") },
            text = { OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Tên đồ dùng") }, singleLine = true) },
            confirmButton = {
                Button(onClick = { onAddItem(label, "khac"); showAdd = false }) { Text("Thêm") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Hủy") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrowthAndMotherWeightPane(
    state: ThaiKyUiState,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    onSetGrowthStandard: (GrowthStandardMode) -> Unit,
    onOpenSettings: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val baby = state.profile.babyInfo
    var showWhoTableSheet by remember { mutableStateOf(false) }
    var showGuideIllustrations by remember { mutableStateOf(false) }
    val todayIso = remember { LocalDate.now().toString() }
    val currentExactAge = remember(baby.dob, todayIso) {
        PregnancyCalculator.computeExactAgeMonths(baby.dob, todayIso)
    }
    val latestPoint = remember(state.growthEntries) {
        state.growthEntries.lastOrNull { it.weight > 0.0 || it.height > 0.0 }
    }
    val latestAssessment = remember(latestPoint, baby, state.whoTables, state.growthStandard) {
        latestPoint?.let {
            PregnancyCalculator.evaluateBabyGrowth(
                entry = it,
                baby = baby,
                tables = state.whoTables,
                standardMode = state.growthStandard
            )
        }
    }
    val fallbackWeightBand = remember(baby.gender, currentExactAge, state.whoTables) {
        PregnancyCalculator.computeWeightReferenceBand(state.whoTables, baby.gender, currentExactAge ?: 0.0)
    }
    val fallbackHeightBand = remember(baby.gender, currentExactAge, state.whoTables) {
        PregnancyCalculator.computeLengthReferenceBand(state.whoTables, baby.gender, currentExactAge ?: 0.0)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { onOpenQuickLog(QuickLogKind.BABY_GROWTH, null) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                    Text("+ Đo cho bé")
                }
                FilledTonalButton(onClick = { onOpenQuickLog(QuickLogKind.MOTHER_WEIGHT, null) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                    Text("+ Cân mẹ")
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, semantic.hairlineBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tiêu chuẩn đánh giá (0 – 10 tuổi)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        OpenWhoTablePillButton(onClick = { showWhoTableSheet = true })
                    }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = state.growthStandard == GrowthStandardMode.VIETNAM_MOH,
                            onClick = { onSetGrowthStandard(GrowthStandardMode.VIETNAM_MOH) },
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) {
                            Text("Bộ Y tế VN (SD)", maxLines = 1)
                        }
                        SegmentedButton(
                            selected = state.growthStandard == GrowthStandardMode.WHO_PERCENTILE,
                            onClick = { onSetGrowthStandard(GrowthStandardMode.WHO_PERCENTILE) },
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) {
                            Text("WHO (Phân vị)", maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.growthStandard == GrowthStandardMode.VIETNAM_MOH) {
                                "Chuẩn QĐ 3777/QĐ-BYT & WHO 2006/2007: đạt chuẩn từ -2 SD đến +2 SD. Chạm \"Bảng WHO\" để tra toàn bộ 41 mốc tuổi."
                            } else {
                                "Tính theo từng ngày bằng LMS WHO (0–10 tuổi), hỗ trợ Bách phân vị (P1–P99), Cân/Cao và BMI từ 5 tuổi."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        FilterChip(
                            selected = showGuideIllustrations,
                            onClick = { showGuideIllustrations = !showGuideIllustrations },
                            label = { Text("Minh họa", maxLines = 1) }
                        )
                    }
                    AnimatedVisibility(visible = showGuideIllustrations) {
                        PostureAndProportionIllustrations()
                    }
                }
            }
        }

        val liveWeightBand = latestAssessment?.weightBand ?: fallbackWeightBand
        val liveHeightBand = latestAssessment?.heightBand ?: fallbackHeightBand
        if (liveWeightBand != null || liveHeightBand != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, semantic.hairlineBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val isStanding = latestAssessment?.isStandingMeasurement ?: ((currentExactAge ?: 0.0) >= 24.0)
                        val titleAge = latestAssessment?.ageLabel ?: PregnancyCalculator.formatMilestoneMonthLabel((currentExactAge ?: 0.0).toInt())
                        Text(
                            text = "Đối chiếu nhanh · $titleAge (${if (isStanding) "Đo đứng" else "Đo nằm"})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        liveWeightBand?.let { band ->
                            WhoThreeZoneBandStrip(
                                title = "Cân nặng",
                                unit = "kg",
                                measuredValue = latestPoint?.weight?.takeIf { it > 0.0 },
                                band = band,
                                analysis = latestAssessment?.weightAnalysis
                            )
                        }
                        liveHeightBand?.let { band ->
                            WhoThreeZoneBandStrip(
                                title = if (isStanding) "Chiều cao đứng" else "Chiều dài nằm",
                                unit = "cm",
                                measuredValue = latestPoint?.height?.takeIf { it > 0.0 },
                                band = band,
                                analysis = latestAssessment?.lengthAnalysis
                            )
                        }
                    }
                }
            }
        }

        if (baby.dob.isBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Chưa nhập ngày sinh bé trong Cài đặt nên kết quả chưa đối chiếu đúng tháng tuổi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        FilledTonalButton(onClick = onOpenSettings) {
                            Text("Cài đặt")
                        }
                    }
                }
            }
        }

        if (state.growthEntries.size >= 2) {
            item {
                BabyGrowthCanvasCurve(
                    entries = state.growthEntries,
                    baby = baby,
                    whoTables = state.whoTables
                )
            }
        }

        items(state.growthEntries.reversed(), key = { it.id }) { pt ->
            val assessment = PregnancyCalculator.evaluateBabyGrowth(
                entry = pt,
                baby = baby,
                tables = state.whoTables,
                standardMode = state.growthStandard
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, semantic.hairlineBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${pt.displayDate} · ${assessment.ageLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val wDelta = pt.weightDeltaKg?.let { PregnancyCalculator.formatSignedWeightDelta(it) }
                            val hDelta = pt.heightDeltaCm?.let { PregnancyCalculator.formatSignedCmDelta(it) }
                            Text(
                                text = buildString {
                                    append(if (pt.weight > 0) "${pt.weight} kg" else "-- kg")
                                    if (!wDelta.isNullOrBlank()) append(" ($wDelta)")
                                    append(" · ")
                                    append(if (pt.height > 0) "${pt.height} cm" else "-- cm")
                                    if (!hDelta.isNullOrBlank()) append(" ($hDelta)")
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        if (!pt.isBirthBaseline) {
                            IconButton(onClick = { onOpenQuickLog(QuickLogKind.BABY_GROWTH, pt) }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Sửa")
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        assessment.weightAnalysis?.let {
                            GrowthBadgePill(prefix = "CN/Tuổi", analysis = it)
                        }
                        assessment.lengthAnalysis?.let {
                            GrowthBadgePill(prefix = if (assessment.isStandingMeasurement) "Cao/Tuổi" else "Dài/Tuổi", analysis = it)
                        }
                        assessment.proportionAnalysis?.let {
                            GrowthBadgePill(prefix = assessment.proportionKindLabel, analysis = it)
                        }
                    }

                    assessment.weightAnalysis?.let { wa ->
                        Text(wa.desc, style = MaterialTheme.typography.bodySmall, color = Color(wa.colorHex))
                    }
                    if (assessment.weightRefSummary.isNotBlank()) {
                        Text(
                            text = assessment.weightRefSummary,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (assessment.lengthRefSummary.isNotBlank()) {
                        Text(
                            text = assessment.lengthRefSummary,
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    assessment.vnMilestoneNote?.let { note ->
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (state.motherWeights.isNotEmpty()) {
            item { Text("Cân nặng mẹ sau sinh", style = MaterialTheme.typography.titleMedium) }
            items(state.motherWeights.reversed(), key = { it.id }) { mw ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(mw.datetime.take(10), style = MaterialTheme.typography.bodyMedium)
                        Text("${mw.weightKg} kg", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    if (showWhoTableSheet) {
        WhoReferenceTableSheet(
            tables = state.whoTables,
            defaultGender = baby.gender,
            babyExactAgeMonths = currentExactAge,
            onDismiss = { showWhoTableSheet = false }
        )
    }
}

@Composable
private fun GrowthBadgePill(prefix: String, analysis: PercentileAnalysis) {
    val badgeColor = Color(analysis.colorHex)
    Surface(
        shape = RoundedCornerShape(50),
        color = badgeColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f))
    ) {
        Text(
            text = "$prefix: ${analysis.shortBadge}",
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = badgeColor,
            maxLines = 1
        )
    }
}

@Composable
private fun VaccinesPane(state: ThaiKyUiState, isTablet: Boolean, onToggleVaccine: (String) -> Unit) {
    val semantic = LocalSemanticColors.current
    var filterMode by remember { mutableStateOf("all") }
    val filtered = remember(state.vaccines, state.completedVaccines, filterMode) {
        when (filterMode) {
            "todo" -> state.vaccines.filter { !state.completedVaccines.containsKey(it.id) }
            "done" -> state.vaccines.filter { state.completedVaccines.containsKey(it.id) }
            else -> state.vaccines
        }
    }
    val vaccineProgress by animateFloatAsState(
        targetValue = (state.completedVaccines.size.toFloat() / state.vaccines.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "vaccineProgress"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Vaccines, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Tiêm chủng đã xong ${state.completedVaccines.size}/${state.vaccines.size} mũi", style = MaterialTheme.typography.titleSmall)
                    }
                    LinearProgressIndicator(
                        progress = { vaccineProgress },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = filterMode == "all", onClick = { filterMode = "all" }, label = { Text("Tất cả") })
                FilterChip(selected = filterMode == "todo", onClick = { filterMode = "todo" }, label = { Text("Chưa tiêm") })
                FilterChip(selected = filterMode == "done", onClick = { filterMode = "done" }, label = { Text("Đã tiêm") })
            }
        }
        if (!isTablet) {
            items(filtered, key = { it.id }) { v ->
                val doneDate = state.completedVaccines[v.id]
                Surface(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable { onToggleVaccine(v.id) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (doneDate != null) semantic.mintContainer else MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = doneDate != null, onCheckedChange = { onToggleVaccine(v.id) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${v.ageGroup} · ${v.name}", style = MaterialTheme.typography.titleSmall)
                            Text("Phòng: ${v.disease}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(v.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (doneDate != null) {
                                Text("Đã tiêm $doneDate", style = MaterialTheme.typography.labelSmall, color = semantic.success)
                            }
                        }
                    }
                }
            }
        } else {
            items(filtered.chunked(2), key = { "vacrow_${it.first().id}" }) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { v ->
                        val doneDate = state.completedVaccines[v.id]
                        Surface(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).clickable { onToggleVaccine(v.id) },
                            shape = RoundedCornerShape(20.dp),
                            color = if (doneDate != null) semantic.mintContainer else MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = doneDate != null, onCheckedChange = { onToggleVaccine(v.id) })
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${v.ageGroup} · ${v.name}", style = MaterialTheme.typography.titleSmall)
                                    Text("Phòng: ${v.disease}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(v.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (doneDate != null) {
                                        Text("Đã tiêm $doneDate", style = MaterialTheme.typography.labelSmall, color = semantic.success)
                                    }
                                }
                            }
                        }
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
