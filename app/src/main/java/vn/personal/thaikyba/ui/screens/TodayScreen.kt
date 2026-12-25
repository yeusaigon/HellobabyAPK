package vn.personal.thaikyba.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BabyChangingStation
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import vn.personal.thaikyba.ui.theme.ProfileAvatarOrLogo
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import kotlin.math.roundToInt

private val MILESTONE_KEYS = listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 18, 24)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    state: ThaiKyUiState,
    isWideScreen: Boolean,
    onToggleMode: () -> Unit,
    onOpenWeekGuide: (Int) -> Unit,
    onOpenTrackingTab: (Int) -> Unit,
    onOpenKnowledgeTab: (Int) -> Unit,
    onOpenFamilyTab: (Int) -> Unit,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    onQuickBottle: (Int) -> Unit,
    onQuickDiaper: () -> Unit,
    onStartLiveTimer: (String) -> Unit,
    onStopLiveTimer: () -> Unit,
    onCancelLiveTimer: () -> Unit,
    onSaveProfileByWeek: (String, Int) -> Unit,
    onSaveProfileByDueDate: (String, Long) -> Unit,
    onUpdateBabyProfile: (String, String, String) -> Unit,
    onUpdateWater: (Int) -> Unit
) {
    val isPostpartum = state.profile.appMode == "postpartum"
    val semantic = LocalSemanticColors.current
    val haptic = LocalHapticFeedback.current
    val vndFmt = remember { NumberFormat.getInstance(Locale("vi", "VN")) }

    val todayPrefix = remember { LocalDate.now().toString() }
    val todayJournal = remember(state.babyJournalEntries, todayPrefix) {
        state.babyJournalEntries.filter { it.timestamp.startsWith(todayPrefix) }
    }

    var showMotherEditDialog by remember { mutableStateOf(false) }
    var showDueDatePicker by remember { mutableStateOf(false) }
    var showBabyEditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. COMPACT NATIVE TOP BAR
        item {
            val babyAge = PregnancyCalculator.computeBabyAgeDetails(state.profile.babyInfo.dob)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            if (isPostpartum) showBabyEditDialog = true else showMotherEditDialog = true
                        }
                ) {
                    ProfileAvatarOrLogo(
                        avatarBase64 = state.profile.avatarBase64,
                        contentDescription = "Ảnh đại diện",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = if (isPostpartum) state.profile.babyInfo.name else state.profile.motherName,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Sửa hồ sơ",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = if (isPostpartum) {
                                babyAge?.ageDisplay ?: "Nhấn để thêm ngày sinh bé"
                            } else {
                                "Dự sinh ${state.progress.dueDateFormatted} · Tuần ${state.progress.currentWeek}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onOpenFamilyTab(2) },
                        shape = CircleShape,
                        color = if (state.cloudSynced) semantic.mintContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Icon(
                            imageVector = if (state.cloudSynced) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                            contentDescription = "Trạng thái đồng bộ",
                            tint = if (state.cloudSynced) semantic.success else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(8.dp).size(18.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleMode),
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isPostpartum) "Nuôi con" else "Thai kỳ",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }

        if (!isPostpartum) {
            // ================= PREGNANCY TODAY HUB =================
            val weekData = state.weeks.firstOrNull { it.week == state.progress.currentWeek }
            val nextMilestone = state.milestones.firstOrNull {
                it.week >= state.progress.currentWeek && !state.completedMilestones.contains(it.week)
            } ?: state.milestones.lastOrNull()
            val focusKicks = state.progress.currentWeek >= 28

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            ArcProgressGauge(
                                fraction = state.progress.progressFraction,
                                primaryLabel = "${state.progress.currentWeek}w${state.progress.dayInWeek}d",
                                secondaryLabel = "${(state.progress.progressFraction * 100).roundToInt()}%",
                                activeColor = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
                                textColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "TAM CÁ NGUYỆT ${state.progress.trimester} · CÒN ${state.progress.daysRemaining} NGÀY",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${weekData?.emoji ?: "👶"} Bé cỡ ${weekData?.size ?: "đang lớn"}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Ước tính ${weekData?.weight ?: "--"} · Khám kế: ${state.nextAppointmentDate ?: "Tuần ${nextMilestone?.week ?: state.progress.currentWeek}"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (focusKicks) {
                                Button(
                                    onClick = { onOpenTrackingTab(0) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Đếm thai máy ngay")
                                }
                                FilledTonalButton(
                                    onClick = { onOpenWeekGuide(state.progress.currentWeek) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text("Tuần ${state.progress.currentWeek}")
                                }
                            } else {
                                Button(
                                    onClick = { onOpenWeekGuide(state.progress.currentWeek) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Cẩm nang tuần ${state.progress.currentWeek}", maxLines = 1)
                                }
                                FilledTonalButton(
                                    onClick = { onOpenTrackingTab(0) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Đếm thai máy")
                                }
                            }
                        }
                    }
                }
            }

            // Advice Strip
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenTrackingTab(1) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "LỜI KHUYÊN TUẦN ${state.progress.currentWeek} · MỐC ${nextMilestone?.title ?: "KHÁM ĐỊNH KỲ"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = weekData?.advice ?: state.dailyQuote,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Dense 2x2 Bento
            item {
                val totalCost = state.profile.examCostVnd + state.profile.shoppingCostVnd
                val bagDone = state.hospitalBagItems.count { it.isChecked }
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Sức khỏe & Chuẩn bị", style = MaterialTheme.typography.titleMedium)
                    if (isWideScreen) {
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            BentoMetricTile("HUYẾT ÁP", state.latestBpText ?: "Chưa đo", "Ghi hoặc xem HD", semantic.pinkContainer, semantic.onPinkContainer, Modifier.weight(1f)) {
                                onOpenTrackingTab(2)
                            }
                            BentoMetricTile("ĐƯỜNG HUYẾT", state.latestBsText ?: "Chưa đo", "Tiểu đường thai kỳ", semantic.blueContainer, semantic.onBlueContainer, Modifier.weight(1f)) {
                                onOpenTrackingTab(2)
                            }
                            BentoMetricTile("KHÁM & SẮM ĐỒ", "${vndFmt.format(totalCost)} đ", "${state.financeTxs.size} khoản chi", semantic.amberContainer, semantic.onAmberContainer, Modifier.weight(1f)) {
                                onOpenFamilyTab(1)
                            }
                            BentoMetricTile("ĐỒ ĐI SINH", "$bagDone / ${state.hospitalBagItems.size} món", "Chạm kiểm tra", semantic.mintContainer, semantic.onMintContainer, Modifier.weight(1f)) {
                                onOpenTrackingTab(3)
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            BentoMetricTile("HUYẾT ÁP", state.latestBpText ?: "Chưa đo", "Theo dõi mỗi tuần", semantic.pinkContainer, semantic.onPinkContainer, Modifier.weight(1f)) {
                                onOpenTrackingTab(2)
                            }
                            BentoMetricTile("ĐƯỜNG HUYẾT", state.latestBsText ?: "Chưa đo", "Kiểm soát thai kỳ", semantic.blueContainer, semantic.onBlueContainer, Modifier.weight(1f)) {
                                onOpenTrackingTab(2)
                            }
                        }
                        Spacer(modifier = Modifier.height(9.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            BentoMetricTile("KHÁM & SẮM ĐỒ", "${vndFmt.format(totalCost)} đ", "Khám ${vndFmt.format(state.profile.examCostVnd)} đ", semantic.amberContainer, semantic.onAmberContainer, Modifier.weight(1f)) {
                                onOpenFamilyTab(1)
                            }
                            BentoMetricTile("ĐỒ ĐI SINH", "$bagDone / ${state.hospitalBagItems.size} món", state.latestMealContent ?: "Bữa ăn & Đồ sinh", semantic.mintContainer, semantic.onMintContainer, Modifier.weight(1f)) {
                                onOpenTrackingTab(3)
                            }
                        }
                    }
                }
            }

            // Compact 1-Line Red Alert Strip
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenKnowledgeTab(2) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            Text("Cảnh báo đỏ sản khoa & Kiêng kỵ", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                        Text("Xem nhanh", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        } else {
            // ================= POSTPARTUM ZERO-FRICTION HUB =================
            val baby = state.profile.babyInfo
            val babyAge = PregnancyCalculator.computeBabyAgeDetails(baby.dob)
            val latestPoint = state.growthEntries.lastOrNull()
            val latestWeightWho = latestPoint?.let {
                PregnancyCalculator.analyzeWhoPercentile(it.weight, state.whoTables, baby.gender, it.ageMonths, isWeight = true)
            }
            val latestMotherWeight = state.motherWeights.lastOrNull()

            val lastBottleMl = state.babyJournalEntries.firstOrNull { it.type == "milk_bottle" && it.amount > 0 }?.amount ?: 120
            val lastFeedEntry = state.babyJournalEntries.firstOrNull { it.type == "milk_bottle" || it.type == "milk_breast" }
            val lastDiaperEntry = state.babyJournalEntries.firstOrNull { it.type == "diaper" }

            val lastFeedAgo = lastFeedEntry?.let { PregnancyCalculator.formatRelativeTimeAgo(it.timestamp) }
            val lastDiaperAgo = lastDiaperEntry?.let { PregnancyCalculator.formatRelativeTimeAgo(it.timestamp) }

            val todayBottleMl = todayJournal.filter { it.type == "milk_bottle" }.sumOf { it.amount }
            val todayBreastMin = todayJournal.filter { it.type == "milk_breast" }.sumOf { it.duration }
            val todaySleepMin = todayJournal.filter { it.type == "sleep" }.sumOf { it.duration }
            val todayDiapers = todayJournal.count { it.type == "diaper" }

            // 1. LIVE TIMER ACTIVE BANNER (When Breastfeeding or Sleep timer is running)
            item {
                AnimatedVisibility(visible = state.activeTimerType != null) {
                    val isBreast = state.activeTimerType == "milk_breast"
                    val mins = state.activeTimerSeconds / 60
                    val secs = state.activeTimerSeconds % 60
                    val timeFmt = String.format(Locale.US, "%02d:%02d", mins, secs)

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Outlined.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBreast) "ĐANG TÍNH GIỜ BÚ MẸ" else "ĐANG TÍNH GIẤC NGỦ BÉ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = timeFmt,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            IconButton(onClick = onCancelLiveTimer) {
                                Icon(Icons.Outlined.Close, contentDescription = "Hủy đếm", tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            }
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onStopLiveTimer()
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Dừng & Lưu")
                            }
                        }
                    }
                }
            }

            // 2. HERO WHO GROWTH + RELATIVE FEEDING CONTEXT
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = if (latestPoint != null) "${latestPoint.weight} kg · ${latestPoint.height} cm" else "Chưa đo bé",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    if (latestWeightWho != null) {
                                        Surface(shape = RoundedCornerShape(50), color = Color(latestWeightWho.colorHex)) {
                                            Text(
                                                text = latestWeightWho.shortBadge,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = buildString {
                                        append(if (lastFeedAgo != null) "Bú cách đây $lastFeedAgo" else "Chưa có cữ bú")
                                        if (lastDiaperAgo != null) append(" · Tã $lastDiaperAgo")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            FilledTonalButton(
                                onClick = { onOpenQuickLog(QuickLogKind.BABY_GROWTH, null) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("+ Đo bé", maxLines = 1)
                            }
                        }

                        if (state.growthEntries.size >= 2) {
                            BabyGrowthCanvasCurve(entries = state.growthEntries)
                        }
                    }
                }
            }

            // 3. ONE-TAP ZERO-FRICTION ACTIONS
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Ghi nhanh 1 chạm", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Xem Nhật ký",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { onOpenTrackingTab(0) }
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OneTapActionPill(
                            icon = Icons.Outlined.LocalDrink,
                            title = "+${lastBottleMl}ml",
                            sub = "Sữa bình",
                            active = false,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onQuickBottle(lastBottleMl)
                        }
                        OneTapActionPill(
                            icon = Icons.Outlined.BabyChangingStation,
                            title = "+1 Tã",
                            sub = "Nay: $todayDiapers",
                            active = false,
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onQuickDiaper()
                        }
                        OneTapActionPill(
                            icon = Icons.Outlined.ChildCare,
                            title = "Bú mẹ",
                            sub = if (state.activeTimerType == "milk_breast") "Đang đo" else "Bấm giờ",
                            active = state.activeTimerType == "milk_breast",
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (state.activeTimerType == "milk_breast") onStopLiveTimer() else onStartLiveTimer("milk_breast")
                        }
                        OneTapActionPill(
                            icon = Icons.Outlined.Bedtime,
                            title = "Ngủ",
                            sub = if (state.activeTimerType == "sleep") "Đang đo" else "Bấm giờ",
                            active = state.activeTimerType == "sleep",
                            modifier = Modifier.weight(1f)
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (state.activeTimerType == "sleep") onStopLiveTimer() else onStartLiveTimer("sleep")
                        }
                    }
                }
            }

            // 4. COMPACT 1-LINE WATER TRACKER
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = semantic.blueContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = semantic.onBlueContainer, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Nước lợi sữa: ${state.waterGlasses}/12 ly (${state.waterGlasses * 250} ml)",
                                style = MaterialTheme.typography.labelLarge,
                                color = semantic.onBlueContainer
                            )
                            LinearProgressIndicator(
                                progress = { (state.waterGlasses / 12f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                                color = semantic.onBlueContainer,
                                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                            )
                        }
                        if (state.waterGlasses > 0) {
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateWater(-1)
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Outlined.Remove, contentDescription = "Giảm 1 ly", tint = semantic.onBlueContainer, modifier = Modifier.size(18.dp))
                            }
                        }
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateWater(1)
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("+1 Ly")
                        }
                    }
                }
            }

            // 5. DENSE BENTO: TODAY SUMMARY + AGE KNOWLEDGE + MOTHER WEIGHT
            val activeMonth = state.selectedBabyMilestoneMonth ?: (babyAge?.months ?: 0).coerceIn(0, 24)
            val resolvedKey = MILESTONE_KEYS.lastOrNull { it <= activeMonth } ?: 0
            val milestone = state.babyMilestones.firstOrNull { it.month == resolvedKey }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        BentoMetricTile(
                            label = "TỔNG HÔM NAY",
                            value = "${todayBottleMl}ml + ${todayBreastMin}p",
                            sub = "Ngủ ${todaySleepMin / 60}h${todaySleepMin % 60}p · $todayDiapers tã",
                            containerColor = semantic.blueContainer,
                            labelColor = semantic.onBlueContainer,
                            modifier = Modifier.weight(1f)
                        ) { onOpenTrackingTab(0) }

                        BentoMetricTile(
                            label = "SƠ SINH & CỘT MỐC",
                            value = "Tháng $resolvedKey · WHO",
                            sub = milestone?.easyName?.ifBlank { milestone.headline } ?: "12 chuyên đề chuẩn",
                            containerColor = semantic.mintContainer,
                            labelColor = semantic.onMintContainer,
                            modifier = Modifier.weight(1f)
                        ) { onOpenKnowledgeTab(0) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        BentoMetricTile(
                            label = "CÂN NẶNG MẸ",
                            value = latestMotherWeight?.let { "${it.weightKg} kg" } ?: "Chưa ghi",
                            sub = if (state.profile.weightBeforeKg > 0) "Trước bầu ${state.profile.weightBeforeKg} kg" else "Chạm ghi cân",
                            containerColor = semantic.amberContainer,
                            labelColor = semantic.onAmberContainer,
                            modifier = Modifier.weight(1f)
                        ) { onOpenQuickLog(QuickLogKind.MOTHER_WEIGHT, null) }

                        BentoMetricTile(
                            label = "TIÊM CHỦNG",
                            value = "${state.completedVaccines.size}/${state.vaccines.size} mũi",
                            sub = "Mở lịch tiêm chủng",
                            containerColor = semantic.pinkContainer,
                            labelColor = semantic.onPinkContainer,
                            modifier = Modifier.weight(1f)
                        ) { onOpenTrackingTab(2) }
                    }
                }
            }

            // 6. COMPACT POSTPARTUM RED ALERT STRIP
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenKnowledgeTab(3) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            Text("Cảnh báo đỏ Mẹ & Bé sơ sinh", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                        Text("Xem nhanh", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    // Profile quick edit dialogs (unique to profile metadata, not metric logs)
    if (showMotherEditDialog) {
        var nameInput by remember { mutableStateOf(state.profile.motherName) }
        var sliderWeek by remember { mutableFloatStateOf(state.progress.currentWeek.toFloat()) }
        AlertDialog(
            onDismissRequest = { showMotherEditDialog = false },
            title = { Text("Hồ sơ Mẹ bầu") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Tên mẹ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Tuần thai: Tuần ${sliderWeek.roundToInt()}", fontWeight = FontWeight.Bold)
                    Slider(value = sliderWeek, onValueChange = { sliderWeek = it }, valueRange = 1f..42f)
                    OutlinedButton(onClick = { showMotherEditDialog = false; showDueDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Chọn Ngày dự sinh (${state.progress.dueDateFormatted})")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveProfileByWeek(nameInput, sliderWeek.roundToInt())
                    showMotherEditDialog = false
                }) { Text("Lưu") }
            },
            dismissButton = { TextButton(onClick = { showMotherEditDialog = false }) { Text("Đóng") } }
        )
    }

    if (showDueDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDueDatePicker = false },
            confirmButton = {
                Button(onClick = {
                    val ms = datePickerState.selectedDateMillis
                    if (ms != null) {
                        val epoch = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                        onSaveProfileByDueDate(state.profile.motherName, epoch)
                    }
                    showDueDatePicker = false
                }) { Text("Xác nhận") }
            },
            dismissButton = { TextButton(onClick = { showDueDatePicker = false }) { Text("Hủy") } }
        ) { DatePicker(state = datePickerState) }
    }

    if (showBabyEditDialog) {
        var nameInput by remember { mutableStateOf(state.profile.babyInfo.name) }
        var genderInput by remember { mutableStateOf(state.profile.babyInfo.gender) }
        var dobInput by remember { mutableStateOf(state.profile.babyInfo.dob) }
        AlertDialog(
            onDismissRequest = { showBabyEditDialog = false },
            title = { Text("Hồ sơ Em bé") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Tên bé") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(selected = genderInput == "boy", onClick = { genderInput = "boy" }, shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text("Bé trai") }
                        SegmentedButton(selected = genderInput != "boy", onClick = { genderInput = "girl" }, shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text("Bé gái") }
                    }
                    OutlinedTextField(value = dobInput, onValueChange = { dobInput = it }, label = { Text("Ngày sinh (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateBabyProfile(nameInput, genderInput, dobInput)
                    showBabyEditDialog = false
                }) { Text("Lưu") }
            },
            dismissButton = { TextButton(onClick = { showBabyEditDialog = false }) { Text("Đóng") } }
        )
    }
}

@Composable
private fun OneTapActionPill(
    icon: ImageVector,
    title: String,
    sub: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (active) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceContainerLow,
        border = if (!active) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)) else null
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (active) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ArcProgressGauge(
    fraction: Float,
    primaryLabel: String,
    secondaryLabel: String,
    activeColor: Color,
    trackColor: Color,
    textColor: Color
) {
    Box(modifier = Modifier.size(88.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(primaryLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = textColor)
            Text(secondaryLabel, style = MaterialTheme.typography.labelSmall, color = activeColor)
        }
    }
}

@Composable
private fun BentoMetricTile(
    label: String,
    value: String,
    sub: String,
    containerColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = containerColor
    ) {
        Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = labelColor, fontWeight = FontWeight.ExtraBold)
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun BabyGrowthCanvasCurve(entries: List<GrowthEntry>) {
    val points = entries.filter { it.weight > 0.0 }.takeLast(8)
    if (points.size < 2) return
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.18f)
    val dotCenter = MaterialTheme.colorScheme.surface

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
                val minW = (points.minOf { it.weight } - 0.5).coerceAtLeast(0.0)
                val maxW = (points.maxOf { it.weight } + 0.5).coerceAtLeast(minW + 1.0)
                val padX = 12.dp.toPx()
                val padY = 8.dp.toPx()
                val plotW = size.width - padX * 2
                val plotH = size.height - padY * 2

                for (i in 0..2) {
                    val y = padY + (plotH * i / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                    )
                }

                val path = Path()
                points.forEachIndexed { idx, pt ->
                    val x = padX + (plotW * idx / (points.size - 1).toFloat())
                    val normY = ((pt.weight - minW) / (maxW - minW)).toFloat()
                    val y = padY + plotH * (1f - normY)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path = path, color = lineColor, style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round))

                points.forEachIndexed { idx, pt ->
                    val x = padX + (plotW * idx / (points.size - 1).toFloat())
                    val normY = ((pt.weight - minW) / (maxW - minW)).toFloat()
                    val y = padY + plotH * (1f - normY)
                    drawCircle(color = dotCenter, radius = 5.dp.toPx(), center = Offset(x, y))
                    drawCircle(color = lineColor, radius = 3.2.dp.toPx(), center = Offset(x, y))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(points.first().displayDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${points.first().weight}kg → ${points.last().weight}kg", style = MaterialTheme.typography.labelSmall, color = lineColor)
                Text(points.last().displayDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
