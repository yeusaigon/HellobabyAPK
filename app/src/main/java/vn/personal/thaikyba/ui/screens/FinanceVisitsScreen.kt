package vn.personal.thaikyba.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import vn.personal.thaikyba.data.CheckupMilestone
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.data.VisitNote
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import vn.personal.thaikyba.ui.theme.ScreenWidthTier
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceVisitsScreen(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    onSelectTab: (Int) -> Unit,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    onAddVisitNote: (Int, String, String, String, String, String, String, Long) -> Unit,
    onDeleteVisitNote: (String) -> Unit,
    onToggleMilestone: (Int) -> Unit,
    onDeleteFinance: (String) -> Unit
) {
    val tabTitles = listOf("Sổ khám", "Chi tiêu")
    val pagerState = rememberPagerState(initialPage = state.financeTab.coerceIn(0, 1)) { 2 }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.financeTab) {
        val target = state.financeTab.coerceIn(0, 1)
        if (pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        if (state.financeTab != pagerState.currentPage) {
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
                0 -> VisitsBookPane(
                    state = state,
                    widthTier = widthTier,
                    onAddVisitNote = onAddVisitNote,
                    onDeleteVisitNote = onDeleteVisitNote,
                    onToggleMilestone = onToggleMilestone
                )
                else -> ExpensesPane(
                    state = state,
                    widthTier = widthTier,
                    onOpenQuickLog = onOpenQuickLog,
                    onDeleteFinance = onDeleteFinance
                )
            }
        }
    }
}

@Composable
private fun FinanceVisitsSummaryCard(
    visitCount: Int,
    visitCost: Long,
    expenseCount: Int,
    expenseCost: Long,
    vndFmt: NumberFormat,
    addContentDescription: String,
    onAddClick: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val grandTotal = visitCost + expenseCost

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = semantic.amberContainer,
        border = BorderStroke(1.dp, semantic.hairlineBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Tổng chi khám & mua sắm",
                        style = MaterialTheme.typography.labelLarge,
                        color = semantic.onAmberContainer
                    )
                Text(
                    text = "${vndFmt.format(grandTotal)} đ",
                    style = MaterialTheme.typography.headlineMedium,
                    color = semantic.onAmberContainer
                )
            }
            FilledTonalIconButton(
                onClick = onAddClick,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = addContentDescription, modifier = Modifier.size(22.dp))
            }
        }

        if (grandTotal > 0L) {
            val visitPct = ((visitCost.toDouble() / grandTotal.toDouble()) * 100.0).toInt().coerceIn(0, 100)
            val expPct = 100 - visitPct
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50)),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (visitCost > 0L) {
                        Box(modifier = Modifier.weight(visitCost.toFloat()).height(9.dp).background(MaterialTheme.colorScheme.primary))
                    }
                    if (expenseCost > 0L) {
                        Box(modifier = Modifier.weight(expenseCost.toFloat()).height(9.dp).background(semantic.goldAccent))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Khám bệnh $visitPct%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text("Mua sắm $expPct%", style = MaterialTheme.typography.labelSmall, color = semantic.onAmberContainer)
                }
            }
        }

        Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MedicalServices,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text("Khám bệnh ($visitCount)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "${vndFmt.format(visitCost)} đ",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingBag,
                                contentDescription = null,
                                tint = semantic.onAmberContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Text("Chi tiêu ($expenseCount)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "${vndFmt.format(expenseCost)} đ",
                            style = MaterialTheme.typography.labelLarge,
                            color = semantic.onAmberContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VisitsBookPane(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    onAddVisitNote: (Int, String, String, String, String, String, String, Long) -> Unit,
    onDeleteVisitNote: (String) -> Unit,
    onToggleMilestone: (Int) -> Unit
) {
    val isPostpartum = state.profile.appMode == "postpartum"
    val isTablet = widthTier >= ScreenWidthTier.TABLET
    val maxColWidth = if (isTablet) 860.dp else 960.dp
    val vndFmt = remember { NumberFormat.getNumberInstance(Locale("vi", "VN")) }
    val visitCost = remember(state.visitNotes) { state.visitNotes.sumOf { it.costVnd } }
    val expenseCost = remember(state.financeTxs) { state.financeTxs.sumOf { it.amount } }
    val semantic = LocalSemanticColors.current

    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<VisitNote?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = maxColWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FinanceVisitsSummaryCard(
                    visitCount = state.visitNotes.size,
                    visitCost = visitCost,
                    expenseCount = state.financeTxs.size,
                    expenseCost = expenseCost,
                    vndFmt = vndFmt,
                    addContentDescription = "Thêm phiếu khám",
                    onAddClick = { showAddDialog = true }
                )
            }

            if (state.visitNotes.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MedicalServices,
                                contentDescription = null,
                                tint = semantic.goldAccent,
                                modifier = Modifier.size(28.dp)
                            )
                            Text("Chưa có lượt khám nào", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Bấm nút + để lưu ngày giờ, phòng khám, bác sĩ, dặn dò và chi phí khám.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(state.visitNotes, key = { "fv_${it.id}" }) { note ->
                    VisitNoteRichCard(
                        note = note,
                        showWeekBadge = note.weekNumber > 0,
                        vndFmt = vndFmt,
                        onRequestDelete = { pendingDelete = note }
                    )
                }
            }

            if (!isPostpartum && state.milestones.isNotEmpty()) {
                item {
                    Text(
                        text = "10 mốc khám chuẩn thai kỳ",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                if (!isTablet) {
                    items(state.milestones, key = { "ms_${it.week}" }) { milestone ->
                        MilestoneExpandableCard(
                            milestone = milestone,
                            isDone = state.completedMilestones.contains(milestone.week),
                            onToggleDone = { onToggleMilestone(milestone.week) }
                        )
                    }
                } else {
                    items(state.milestones.chunked(2), key = { "msrow_${it.first().week}" }) { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowItems.forEach { milestone ->
                                Box(modifier = Modifier.weight(1f)) {
                                    MilestoneExpandableCard(
                                        milestone = milestone,
                                        isDone = state.completedMilestones.contains(milestone.week),
                                        onToggleDone = { onToggleMilestone(milestone.week) }
                                    )
                                }
                            }
                            if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddVisitNoteDialog(
            isPostpartum = isPostpartum,
            defaultWeek = state.progress.currentWeek,
            onDismiss = { showAddDialog = false },
            onSave = { week, title, noteText, isoDate, time, location, doctor, cost ->
                onAddVisitNote(week, title, noteText, isoDate, time, location, doctor, cost)
                showAddDialog = false
            }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Xóa phiếu khám?") },
            text = { Text("Phiếu \"${target.title}\" (${target.dateLabel}) sẽ bị xóa khỏi sổ khám.") },
            confirmButton = {
                Button(onClick = {
                    onDeleteVisitNote(target.id)
                    pendingDelete = null
                }) { Text("Xóa") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun ExpensesPane(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    onDeleteFinance: (String) -> Unit
) {
    val semantic = LocalSemanticColors.current
    val vndFmt = remember { NumberFormat.getNumberInstance(Locale("vi", "VN")) }
    val visitCost = remember(state.visitNotes) { state.visitNotes.sumOf { it.costVnd } }
    val expenseCost = remember(state.financeTxs) { state.financeTxs.sumOf { it.amount } }
    val maxColWidth = if (widthTier >= ScreenWidthTier.TABLET) 860.dp else 960.dp

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = maxColWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                FinanceVisitsSummaryCard(
                    visitCount = state.visitNotes.size,
                    visitCost = visitCost,
                    expenseCount = state.financeTxs.size,
                    expenseCost = expenseCost,
                    vndFmt = vndFmt,
                    addContentDescription = "Thêm khoản chi",
                    onAddClick = { onOpenQuickLog(QuickLogKind.FINANCE, null) }
                )
            }

            if (state.financeTxs.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingBag,
                                contentDescription = null,
                                tint = semantic.onAmberContainer,
                                modifier = Modifier.size(28.dp)
                            )
                            Text("Chưa có khoản chi mua sắm nào", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Bấm nút + để ghi tã, sữa, đồ dùng cho mẹ & bé.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(state.financeTxs, key = { it.id }) { tx ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, semantic.hairlineBorder)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.notes.ifBlank { tx.category }, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = buildString {
                                        append(tx.date)
                                        if (tx.category.isNotBlank() && tx.notes.isNotBlank()) append(" · ${tx.category}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${vndFmt.format(tx.amount)} đ",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(onClick = { onDeleteFinance(tx.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisitNoteRichCard(
    note: VisitNote,
    showWeekBadge: Boolean,
    vndFmt: NumberFormat,
    onRequestDelete: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, semantic.hairlineBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = buildString {
                                        if (showWeekBadge) append("Tuần ${note.weekNumber} · ")
                                        append(note.dateLabel)
                                        if (note.timeLabel.isNotBlank()) append(" ${note.timeLabel}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (note.costVnd > 0L) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = semantic.amberContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Payments,
                                        contentDescription = null,
                                        tint = semantic.onAmberContainer,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "${vndFmt.format(note.costVnd)} đ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = semantic.onAmberContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                IconButton(onClick = onRequestDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa", modifier = Modifier.size(18.dp))
                }
            }

            if (note.location.isNotBlank() || note.doctorName.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (note.location.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = note.location,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (note.doctorName.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PersonOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Bác sĩ: ${note.doctorName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (note.note.isNotBlank()) {
                HorizontalDivider(color = semantic.hairlineBorder)
                Text(
                    text = note.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun AddVisitNoteDialog(
    isPostpartum: Boolean,
    defaultWeek: Int,
    onDismiss: () -> Unit,
    onSave: (
        week: Int,
        title: String,
        note: String,
        isoDate: String,
        timeLabel: String,
        location: String,
        doctorName: String,
        costVnd: Long
    ) -> Unit
) {
    var dateInput by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var timeInput by remember { mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))) }
    var weekInput by remember { mutableStateOf(defaultWeek.takeIf { it > 0 }?.toString() ?: "") }
    var titleInput by remember { mutableStateOf("") }
    var locationInput by remember { mutableStateOf("") }
    var doctorInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var costInput by remember { mutableStateOf("") }
    var showMoreDetails by remember { mutableStateOf(false) }

    val quickTitles = if (isPostpartum) {
        listOf("Khám định kỳ", "Tiêm phòng", "Khám bệnh", "Mua thuốc")
    } else {
        listOf("Khám định kỳ", "Siêu âm", "Xét nghiệm", "Mua thuốc")
    }
    val quickCosts = listOf("200000" to "200k", "500000" to "500k", "1000000" to "1tr", "1500000" to "1.5tr")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isPostpartum) "Thêm phiếu khám nhanh" else "Thêm phiếu khám thai") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickTitles) { label ->
                            FilterChip(
                                selected = titleInput == label,
                                onClick = { titleInput = label },
                                label = { Text(label, maxLines = 1) }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Lý do / Tiêu đề khám") },
                        placeholder = { Text(if (isPostpartum) "Vd: Bé sốt, tiêm nhắc..." else "Vd: Khám định kỳ") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickCosts) { (raw, lbl) ->
                            FilterChip(
                                selected = costInput == raw,
                                onClick = { costInput = raw },
                                label = { Text(lbl, maxLines = 1) }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = costInput,
                        onValueChange = { costInput = it.filter(Char::isDigit).take(10) },
                        label = { Text("Chi phí (VNĐ)") },
                        placeholder = { Text("0") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showMoreDetails = !showMoreDetails }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showMoreDetails) "Thu gọn bác sĩ / phòng khám" else "+ Thêm bác sĩ, phòng khám, dặn dò",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = if (showMoreDetails) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (showMoreDetails) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = dateInput,
                                onValueChange = { dateInput = it.take(10) },
                                label = { Text("Ngày (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier.weight(1.4f)
                            )
                            OutlinedTextField(
                                value = timeInput,
                                onValueChange = { timeInput = it.take(5) },
                                label = { Text("Giờ") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (!isPostpartum) {
                        item {
                            OutlinedTextField(
                                value = weekInput,
                                onValueChange = { weekInput = it.filter(Char::isDigit).take(2) },
                                label = { Text("Tuần thai") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = locationInput,
                            onValueChange = { locationInput = it },
                            label = { Text("Địa điểm / Phòng khám") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = doctorInput,
                            onValueChange = { doctorInput = it },
                            label = { Text("Bác sĩ (tùy chọn)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            label = { Text("Dặn dò bác sĩ / Nội dung") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val safeWeek = if (isPostpartum) 0 else (weekInput.toIntOrNull() ?: defaultWeek.coerceAtLeast(1))
                val safeCost = costInput.toLongOrNull() ?: 0L
                onSave(safeWeek, titleInput, noteInput, dateInput, timeInput, locationInput, doctorInput, safeCost)
            }) { Text("Lưu") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}

@Composable
private fun MilestoneExpandableCard(milestone: CheckupMilestone, isDone: Boolean, onToggleDone: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable { expanded = !expanded },
        shape = RoundedCornerShape(20.dp),
        color = if (isDone) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(14.dp).animateContentSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isDone, onCheckedChange = { onToggleDone() })
                Column(modifier = Modifier.weight(1f)) {
                    Text(milestone.title, style = MaterialTheme.typography.titleSmall)
                    Text(milestone.timeWindow.ifBlank { "Tuần ${milestone.week}" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null)
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(milestone.desc, style = MaterialTheme.typography.bodyMedium)
                if (milestone.tests.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Xét nghiệm: ${milestone.tests.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
