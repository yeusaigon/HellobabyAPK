package vn.personal.thaikyba.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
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
    val semantic = LocalSemanticColors.current
    var showBpGuide by remember { mutableStateOf(false) }
    var showBsGuide by remember { mutableStateOf(false) }
    val bpLogs = remember(state.healthVitals) {
        state.healthVitals.filter { it.type == "bp" && it.systolic > 0 }.takeLast(8)
    }
    val latestBp = bpLogs.lastOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Visual Blood Pressure Color-Zone Scale + Inline Blood Sugar Reference
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, semantic.hairlineBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = latestBp?.let { "Huyết áp gần nhất: ${it.systolic}/${it.diastolic} mmHg" } ?: "Ngưỡng Huyết áp & Đường huyết",
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = when {
                                    latestBp == null -> "Chạm nút bên dưới để ghi chỉ số"
                                    latestBp.systolic >= 140 || latestBp.diastolic >= 90 -> "Cảnh báo ≥ 140/90 — liên hệ bác sĩ sớm"
                                    latestBp.systolic >= 120 || latestBp.diastolic >= 80 -> "Cận cao — theo dõi lại sau nghỉ ngơi"
                                    else -> "Bình thường (< 120/80 mmHg)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = when {
                                    latestBp == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                    latestBp.systolic >= 140 || latestBp.diastolic >= 90 -> MaterialTheme.colorScheme.error
                                    latestBp.systolic >= 120 || latestBp.diastolic >= 80 -> semantic.warning
                                    else -> semantic.success
                                }
                            )
                        }
                    }

                    // 3-zone Blood Pressure Scale Bar
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val bpZone = when {
                            latestBp == null -> -1
                            latestBp.systolic >= 140 || latestBp.diastolic >= 90 -> 2
                            latestBp.systolic >= 120 || latestBp.diastolic >= 80 -> 1
                            else -> 0
                        }
                        listOf(
                            Triple("< 120/80", "Bình thường", semantic.mintContainer to semantic.onMintContainer),
                            Triple("120–139", "Theo dõi", semantic.amberContainer to semantic.onAmberContainer),
                            Triple("≥ 140/90", "Nguy cơ cao", MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer)
                        ).forEachIndexed { idx, (num, desc, colors) ->
                            val active = bpZone == idx
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(colors.first)
                                    .then(if (active) Modifier.border(1.5.dp, colors.second, RoundedCornerShape(6.dp)) else Modifier)
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(num, style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.ExtraBold, color = colors.second, maxLines = 1)
                                Text(desc, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = colors.second, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    if (bpLogs.size >= 2) {
                        val lineCol = MaterialTheme.colorScheme.primary
                        val dotCol = MaterialTheme.colorScheme.tertiary
                        Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                            val minSys = (bpLogs.minOf { it.systolic } - 10).coerceAtLeast(60).toFloat()
                            val maxSys = (bpLogs.maxOf { it.systolic } + 10).coerceAtLeast(150).toFloat()
                            val pad = 8.dp.toPx()
                            val w = size.width - pad * 2
                            val h = size.height - pad * 2
                            val path = Path()
                            bpLogs.forEachIndexed { idx, item ->
                                val x = pad + w * idx / (bpLogs.size - 1).toFloat()
                                val y = pad + h * (1f - ((item.systolic - minSys) / (maxSys - minSys)).coerceIn(0f, 1f))
                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, color = lineCol, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
                            bpLogs.forEachIndexed { idx, item ->
                                val x = pad + w * idx / (bpLogs.size - 1).toFloat()
                                val y = pad + h * (1f - ((item.systolic - minSys) / (maxSys - minSys)).coerceIn(0f, 1f))
                                drawCircle(color = if (idx == bpLogs.lastIndex) dotCol else lineCol, radius = if (idx == bpLogs.lastIndex) 4.dp.toPx() else 2.8.dp.toPx(), center = Offset(x, y))
                            }
                        }
                    }

                    // Inline Blood Sugar Reference Strip (3 pills always visible without needing modal)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Đói < 5.1" to "mmol/L", "Sau 1h < 7.8" to "mmol/L", "Sau 2h < 6.7" to "mmol/L").forEach { (title, unit) ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(title, style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                                    Text(unit, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    "Cách đo Huyết áp" to { showBpGuide = true },
                    "Cách đo Đường huyết" to { showBsGuide = true }
                ).forEach { (label, onOpenGuide) ->
                    Surface(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).clickable(onClick = onOpenGuide),
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, semantic.hairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    var catFilter by remember { mutableStateOf("all") }
    val done = state.hospitalBagItems.count { it.isChecked }
    val total = state.hospitalBagItems.size.coerceAtLeast(1)
    val animatedProgress by animateFloatAsState(
        targetValue = (done.toFloat() / total.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "bagProgress"
    )
    val filteredBag = remember(state.hospitalBagItems, catFilter) {
        if (catFilter == "all") state.hospitalBagItems else state.hospitalBagItems.filter { it.category == catFilter }
    }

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

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val cats = listOf(
                    "all" to "Tất cả (${state.hospitalBagItems.size})",
                    "giay-to" to "Giấy tờ",
                    "cho-me" to "Cho Mẹ",
                    "cho-be" to "Cho Bé",
                    "khac" to "Khác"
                )
                items(cats) { (k, lbl) ->
                    val catDone = if (k == "all") done else state.hospitalBagItems.count { it.category == k && it.isChecked }
                    val catTotal = if (k == "all") state.hospitalBagItems.size else state.hospitalBagItems.count { it.category == k }
                    FilterChip(
                        selected = catFilter == k,
                        onClick = { catFilter = k },
                        label = { Text(if (k == "all") lbl else "$lbl ($catDone/$catTotal)", maxLines = 1) }
                    )
                }
            }
        }

        if (!isTablet) {
            items(filteredBag, key = { it.id }) { item ->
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
            items(filteredBag.chunked(2), key = { "brow_${it.first().id}" }) { rowItems ->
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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Chuẩn (0–10t)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OpenWhoTablePillButton(onClick = { showWhoTableSheet = true })
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showGuideIllustrations = !showGuideIllustrations },
                                shape = RoundedCornerShape(50),
                                color = if (showGuideIllustrations) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, if (showGuideIllustrations) MaterialTheme.colorScheme.primary else semantic.hairlineBorder)
                            ) {
                                Text(
                                    text = "Minh họa",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (showGuideIllustrations) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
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
    var filterMode by remember { mutableStateOf("priority") }
    val babyAge = remember(state.profile.babyInfo.dob) {
        PregnancyCalculator.computeBabyAgeDetails(state.profile.babyInfo.dob)
    }
    val priorityVaccines = remember(state.vaccines, state.completedVaccines, babyAge) {
        PregnancyCalculator.pickPriorityVaccines(state.vaccines, state.completedVaccines, babyAge?.months)
    }
    val pinnedNextVaccine = priorityVaccines.firstOrNull()
    val remainingPriority = remember(state.vaccines, state.completedVaccines, priorityVaccines) {
        val pinnedId = priorityVaccines.firstOrNull()?.id
        priorityVaccines.drop(1).ifEmpty {
            state.vaccines.filter { !state.completedVaccines.containsKey(it.id) && it.id != pinnedId }
        }
    }
    val filtered = remember(state.vaccines, state.completedVaccines, filterMode, remainingPriority) {
        when (filterMode) {
            "priority" -> remainingPriority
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
        if (pinnedNextVaccine != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = semantic.mintContainer,
                    border = BorderStroke(1.5.dp, semantic.heroBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Outlined.Vaccines, contentDescription = null, modifier = Modifier.size(16.dp), tint = semantic.onMintContainer)
                                Text(
                                    text = "Đã xong ${state.completedVaccines.size}/${state.vaccines.size} mũi",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    color = semantic.onMintContainer,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Text(
                                text = if (babyAge != null) "Ưu tiên · ${pinnedNextVaccine.ageGroup}" else pinnedNextVaccine.ageGroup,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { vaccineProgress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                        )
                        Text(pinnedNextVaccine.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text("Phòng: ${pinnedNextVaccine.disease}", style = MaterialTheme.typography.bodySmall, color = semantic.onMintContainer)
                        Button(
                            onClick = { onToggleVaccine(pinnedNextVaccine.id) },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Đã tiêm hôm nay")
                        }
                    }
                }
            }
        } else {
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
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val tabs = listOf(
                    "priority" to "Kế tiếp (${remainingPriority.size})",
                    "all" to "Tất cả (${state.vaccines.size})",
                    "todo" to "Chưa tiêm",
                    "done" to "Đã tiêm"
                )
                items(tabs) { (k, lbl) ->
                    FilterChip(selected = filterMode == k, onClick = { filterMode = k }, label = { Text(lbl, maxLines = 1) })
                }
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
