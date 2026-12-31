package vn.personal.thaikyba.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BabyChangingStation
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.personal.thaikyba.data.BabyInfo
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.data.WhoTables
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.CandyCloudBackdrop
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import vn.personal.thaikyba.ui.theme.ProfileAvatarOrLogo
import vn.personal.thaikyba.ui.theme.ScreenWidthTier
import vn.personal.thaikyba.ui.theme.bouncyClick
import vn.personal.thaikyba.ui.theme.luminousHeroBrush
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val MILESTONE_KEYS = listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 18, 24)

@Composable
fun TodayScreen(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    onOpenSettings: () -> Unit,
    onOpenWeekGuide: (Int) -> Unit,
    onOpenTrackingTab: (Int) -> Unit,
    onOpenFinanceTab: (Int) -> Unit,
    onOpenKnowledgeTab: (Int) -> Unit,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    onQuickBottle: (Int) -> Unit,
    onQuickDiaper: () -> Unit,
    onStartLiveTimer: (String) -> Unit,
    onStopLiveTimer: () -> Unit,
    onCancelLiveTimer: () -> Unit
) {
    val isPostpartum = state.profile.appMode == "postpartum"
    val isTablet = widthTier == ScreenWidthTier.TABLET || widthTier == ScreenWidthTier.LARGE_TABLET
    val isCompactPhone = widthTier == ScreenWidthTier.COMPACT_PHONE
    val semantic = LocalSemanticColors.current
    val haptic = LocalHapticFeedback.current
    val vndFmt = remember { NumberFormat.getInstance(Locale("vi", "VN")) }

    val todayPrefix = remember { LocalDate.now().toString() }
    var showWhoTableSheet by remember { mutableStateOf(false) }
    var showAvatarZoomDialog by remember { mutableStateOf(false) }
    val babyCurrentExactAgeMonths = remember(state.profile.babyInfo.dob, todayPrefix) {
        PregnancyCalculator.computeExactAgeMonths(state.profile.babyInfo.dob, todayPrefix)
    }
    val todayJournal = remember(state.babyJournalEntries, todayPrefix) {
        state.babyJournalEntries.filter { it.timestamp.startsWith(todayPrefix) }
    }
    val babyAge = remember(state.profile.babyInfo.dob) {
        PregnancyCalculator.computeBabyAgeDetails(state.profile.babyInfo.dob)
    }
    val latestPoint = remember(state.growthEntries) {
        state.growthEntries.lastOrNull { it.weight > 0.0 || it.height > 0.0 }
    }
    val latestAssessment = remember(latestPoint, state.profile.babyInfo, state.whoTables, state.growthStandard) {
        latestPoint?.let {
            PregnancyCalculator.evaluateBabyGrowth(
                entry = it,
                baby = state.profile.babyInfo,
                tables = state.whoTables,
                standardMode = state.growthStandard
            )
        }
    }
    val fallbackWeightBand = remember(state.profile.babyInfo, state.whoTables, babyCurrentExactAgeMonths) {
        PregnancyCalculator.computeWeightReferenceBand(
            tables = state.whoTables,
            gender = state.profile.babyInfo.gender,
            exactAgeMonths = babyCurrentExactAgeMonths ?: 0.0
        )
    }
    val fallbackHeightBand = remember(state.profile.babyInfo, state.whoTables, babyCurrentExactAgeMonths) {
        PregnancyCalculator.computeLengthReferenceBand(
            tables = state.whoTables,
            gender = state.profile.babyInfo.gender,
            exactAgeMonths = babyCurrentExactAgeMonths ?: 0.0
        )
    }

    val horizontalPad = if (isCompactPhone) 12.dp else 16.dp

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp),
            contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. SINGLE BIG CENTERPIECE AVATAR STRIP (NO duplicate TopBar avatar, NO external mode pill!)
            item {
                val avatarSize = when (widthTier) {
                    ScreenWidthTier.COMPACT_PHONE -> 82.dp
                    ScreenWidthTier.PHONE -> 92.dp
                    else -> 102.dp
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .bouncyClick(pressedScale = 0.94f) { showAvatarZoomDialog = true },
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        ProfileAvatarOrLogo(
                            avatarBase64 = state.profile.activeAvatarBase64(),
                            contentDescription = "Ảnh đại diện — chạm để phóng to",
                            modifier = Modifier.size(avatarSize),
                            rainbowRing = true
                        )
                        Surface(
                            modifier = Modifier.size(26.dp),
                            shape = CircleShape,
                            color = if (isPostpartum) semantic.goldAccent else MaterialTheme.colorScheme.primary,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.background)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .bouncyClick(pressedScale = 0.98f, onClick = onOpenSettings)
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (isPostpartum) state.profile.babyInfo.name else state.profile.motherName,
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isPostpartum) {
                                babyAge?.ageDisplay ?: "Chưa có ngày sinh bé"
                            } else {
                                "Tuần ${state.progress.currentWeek} · Dự sinh ${state.progress.dueDateFormatted}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isPostpartum) "Hồ sơ bé" else "Hồ sơ mẹ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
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

                val heroCard: @Composable () -> Unit = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(luminousHeroBrush())
                    ) {
                        CandyCloudBackdrop(modifier = Modifier.matchParentSize())
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(26.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, semantic.heroBorder)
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
                                        trackColor = Color.White.copy(alpha = 0.65f),
                                        textColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Tam cá nguyệt ${state.progress.trimester} · Còn ${state.progress.daysRemaining} ngày",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${weekData?.emoji ?: ""} Bé cỡ ${weekData?.size ?: "đang lớn"}".trim(),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "Nặng ~${weekData?.weight ?: "--"} · Khám: ${state.nextAppointmentDate ?: "Tuần ${nextMilestone?.week ?: state.progress.currentWeek}"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (focusKicks) {
                                        Button(
                                            onClick = { onOpenTrackingTab(0) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Đếm thai máy", maxLines = 1, softWrap = false)
                                        }
                                        FilledTonalButton(
                                            onClick = { onOpenWeekGuide(state.progress.currentWeek) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                contentColor = MaterialTheme.colorScheme.primary
                                            )
                                        ) {
                                            Text("Tuần ${state.progress.currentWeek}", maxLines = 1, softWrap = false)
                                        }
                                    } else {
                                        Button(
                                            onClick = { onOpenWeekGuide(state.progress.currentWeek) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Text("Tuần ${state.progress.currentWeek}", maxLines = 1, softWrap = false)
                                        }
                                        FilledTonalButton(
                                            onClick = { onOpenTrackingTab(0) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                contentColor = MaterialTheme.colorScheme.primary
                                            )
                                        ) {
                                            Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Đếm thai máy", maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val adviceCard: @Composable () -> Unit = {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .bouncyClick { onOpenFinanceTab(0) },
                        shape = RoundedCornerShape(22.dp),
                        color = semantic.amberContainer,
                        border = BorderStroke(1.dp, semantic.hairlineBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Lời khuyên tuần ${state.progress.currentWeek}",
                                style = MaterialTheme.typography.labelLarge,
                                color = semantic.onAmberContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = weekData?.advice ?: state.dailyQuote,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                val bentoSection: @Composable () -> Unit = {
                    val examCost = remember(state.visitNotes, state.profile.examCostVnd) {
                        state.visitNotes.sumOf { it.costVnd }.takeIf { it > 0L } ?: state.profile.examCostVnd
                    }
                    val shopCost = remember(state.financeTxs, state.profile.shoppingCostVnd) {
                        state.financeTxs.sumOf { it.amount }.takeIf { it > 0L } ?: state.profile.shoppingCostVnd
                    }
                    val totalCost = examCost + shopCost
                    val bagDone = state.hospitalBagItems.count { it.isChecked }
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("Sức khỏe", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            BentoMetricTile("Huyết áp", state.latestBpText ?: "Chưa đo", "Chuẩn < 120/80", semantic.pinkContainer, semantic.onPinkContainer, Modifier.weight(1f)) {
                                onOpenTrackingTab(1)
                            }
                            BentoMetricTile("Đường huyết", state.latestBsText ?: "Chưa đo", "Đói < 5.1 mmol/L", semantic.blueContainer, semantic.onBlueContainer, Modifier.weight(1f)) {
                                onOpenTrackingTab(1)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            BentoMetricTile("Chi tiêu & Khám", "${vndFmt.format(totalCost)} đ", "${state.financeTxs.size} khoản · ${state.visitNotes.size} lượt", semantic.amberContainer, semantic.onAmberContainer, Modifier.weight(1f)) {
                                onOpenFinanceTab(1)
                            }
                            BentoMetricTile("Đồ đi sinh", "$bagDone / ${state.hospitalBagItems.size}", "Kiểm tra", semantic.mintContainer, semantic.onMintContainer, Modifier.weight(1f)) {
                                onOpenTrackingTab(2)
                            }
                        }
                    }
                }

                val alertStrip: @Composable () -> Unit = {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .bouncyClick { onOpenKnowledgeTab(2) },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Text("Cảnh báo đỏ & Kiêng kỵ", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                            Text("Xem", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                if (isTablet) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                heroCard()
                                adviceCard()
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                bentoSection()
                                alertStrip()
                            }
                        }
                    }
                } else {
                    item { heroCard() }
                    item { adviceCard() }
                    item { bentoSection() }
                    item { alertStrip() }
                }
            } else {
                // ================= POSTPARTUM ZERO-FRICTION HUB =================
                val baby = state.profile.babyInfo
                val latestWeightWho = latestAssessment?.weightAnalysis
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

                // 1. LIVE TIMER ACTIVE BANNER WITH BREATHING PULSE
                item {
                    AnimatedVisibility(
                        visible = state.showQuickCareLog && state.activeTimerType != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        val isBreast = state.activeTimerType == "milk_breast"
                        val mins = state.activeTimerSeconds / 60
                        val secs = state.activeTimerSeconds % 60
                        val timeFmt = String.format(Locale.US, "%02d:%02d", mins, secs)
                        val pulseTransition = rememberInfiniteTransition(label = "TimerPulse")
                        val pulseAlpha by pulseTransition.animateFloat(
                            initialValue = 0.45f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
                            label = "PulseAlpha"
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Timer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.alpha(pulseAlpha)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBreast) "Đang đếm bú mẹ" else "Đang đếm giấc ngủ",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                    Text(
                                        text = timeFmt,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                                IconButton(onClick = onCancelLiveTimer) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Hủy", tint = MaterialTheme.colorScheme.onTertiaryContainer)
                                }
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onStopLiveTimer()
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text("Lưu", maxLines = 1)
                                }
                            }
                        }
                    }
                }

                val whoHeroCard: @Composable () -> Unit = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(luminousHeroBrush())
                    ) {
                        CandyCloudBackdrop(modifier = Modifier.matchParentSize())
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(26.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, semantic.heroBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = if (latestPoint != null) "${latestPoint.weight} kg · ${latestPoint.height} cm" else "Chưa đo bé",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                maxLines = 1
                                            )
                                            if (latestWeightWho != null) {
                                                Surface(shape = RoundedCornerShape(50), color = Color(latestWeightWho.colorHex)) {
                                                    Text(
                                                        text = latestWeightWho.shortBadge,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = buildString {
                                                val statusPart = when {
                                                    latestAssessment?.missingDobWarning == true -> "Chưa nhập ngày sinh bé"
                                                    latestWeightWho != null -> {
                                                        val prop = latestAssessment?.proportionAnalysis?.label
                                                        val ageStr = latestAssessment?.ageLabel?.takeIf { it.isNotBlank() }
                                                        listOfNotNull(ageStr, prop ?: latestWeightWho.label).joinToString(" · ")
                                                    }
                                                    else -> null
                                                }
                                                if (!statusPart.isNullOrBlank()) {
                                                    append(statusPart)
                                                    if (state.showQuickCareLog) append(" · ")
                                                }
                                                if (state.showQuickCareLog) {
                                                    append(if (lastFeedAgo != null) "Bú $lastFeedAgo" else "Chưa ghi cữ bú")
                                                    if (lastDiaperAgo != null) append(" · Tã $lastDiaperAgo")
                                                } else if (statusPart.isNullOrBlank()) {
                                                    append("Cập nhật cân nặng & chiều cao cho bé")
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FilledTonalButton(
                                            onClick = { onOpenQuickLog(QuickLogKind.BABY_GROWTH, null) },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                contentColor = MaterialTheme.colorScheme.primary
                                            )
                                        ) {
                                            Text("Đo bé", maxLines = 1, softWrap = false)
                                        }
                                        OpenWhoTablePillButton(onClick = { showWhoTableSheet = true })
                                    }
                                }

                                val heroWeightBand = latestAssessment?.weightBand ?: fallbackWeightBand
                                if (heroWeightBand != null) {
                                    WhoThreeZoneBandStrip(
                                        title = if (latestPoint != null) "Cân nặng (${latestAssessment?.ageLabel ?: ""})" else "Chuẩn cân nặng tháng tuổi",
                                        unit = "kg",
                                        measuredValue = latestPoint?.weight?.takeIf { it > 0.0 },
                                        band = heroWeightBand,
                                        analysis = latestWeightWho,
                                        showStatusLabel = false
                                    )
                                }
                                val heroHeightBand = latestAssessment?.heightBand ?: fallbackHeightBand
                                if (heroHeightBand != null) {
                                    val hTitle = if ((babyCurrentExactAgeMonths ?: 0.0) >= 24.0) "Cao chuẩn" else "Dài chuẩn"
                                    val hSummary = String.format(
                                        Locale.US,
                                        "%s: %.1f–%.1f cm (TB %.1f)",
                                        hTitle,
                                        heroHeightBand.first,
                                        heroHeightBand.third,
                                        heroHeightBand.second
                                    )
                                    Text(
                                        text = buildString {
                                            append(hSummary)
                                            latestAssessment?.lengthAnalysis?.let { append(" · ${it.shortBadge}") }
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (state.growthEntries.size >= 2) {
                                    BabyGrowthCanvasCurve(
                                        entries = state.growthEntries,
                                        baby = baby,
                                        whoTables = state.whoTables
                                    )
                                }
                            }
                        }
                    }
                }

                val quickTapSection: @Composable () -> Unit = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Ghi nhanh", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Tăng trưởng & Cân mẹ",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .bouncyClick { onOpenTrackingTab(0) }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }

                        val pills: List<@Composable (Modifier) -> Unit> = listOf(
                            { mod ->
                                OneTapActionPill(Icons.Outlined.LocalDrink, "+${lastBottleMl}ml", "Bú bình", semantic.blueContainer, semantic.onBlueContainer, false, mod) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onQuickBottle(lastBottleMl)
                                }
                            },
                            { mod ->
                                OneTapActionPill(Icons.Outlined.BabyChangingStation, "+1 Tã", "Nay: $todayDiapers", semantic.mintContainer, semantic.onMintContainer, false, mod) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onQuickDiaper()
                                }
                            },
                            { mod ->
                                val active = state.activeTimerType == "milk_breast"
                                OneTapActionPill(Icons.Outlined.ChildCare, "Bú mẹ", if (active) "Đang đo" else "Bấm giờ", semantic.pinkContainer, semantic.onPinkContainer, active, mod) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (active) onStopLiveTimer() else onStartLiveTimer("milk_breast")
                                }
                            },
                            { mod ->
                                val active = state.activeTimerType == "sleep"
                                OneTapActionPill(Icons.Outlined.Bedtime, "Ngủ", if (active) "Đang đo" else "Bấm giờ", semantic.purpleContainer, semantic.onPurpleContainer, active, mod) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (active) onStopLiveTimer() else onStartLiveTimer("sleep")
                                }
                            }
                        )

                        if (isCompactPhone) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pills[0](Modifier.weight(1f))
                                pills[1](Modifier.weight(1f))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pills[2](Modifier.weight(1f))
                                pills[3](Modifier.weight(1f))
                            }
                        } else {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pills.forEach { renderPill -> renderPill(Modifier.weight(1f)) }
                            }
                        }
                    }
                }

                val visitSummaryStrip: @Composable () -> Unit = {
                    val totalVisitCost = remember(state.visitNotes) { state.visitNotes.sumOf { it.costVnd } }
                    val totalExpenseCost = remember(state.financeTxs) { state.financeTxs.sumOf { it.amount } }
                    val grandTotal = totalVisitCost + totalExpenseCost
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .bouncyClick { onOpenFinanceTab(0) },
                        shape = RoundedCornerShape(20.dp),
                        color = semantic.purpleContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Outlined.MedicalServices,
                                    contentDescription = null,
                                    tint = semantic.onPurpleContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "Sổ khám & Chi tiêu (${state.visitNotes.size} lượt)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = semantic.onPurpleContainer
                                    )
                                    Text(
                                        text = if (grandTotal > 0L) "Tổng: ${vndFmt.format(grandTotal)} đ (Khám ${vndFmt.format(totalVisitCost)} đ)" else "Lưu lịch khám, bác sĩ, dặn dò & chi tiêu",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text("Mở", style = MaterialTheme.typography.labelLarge, color = semantic.onPurpleContainer)
                        }
                    }
                }

                val activeMonth = state.selectedBabyMilestoneMonth ?: (babyAge?.months ?: 0).coerceIn(0, 24)
                val resolvedKey = MILESTONE_KEYS.lastOrNull { it <= activeMonth } ?: 0
                val milestone = state.babyMilestones.firstOrNull { it.month == resolvedKey }
                val guideCount = state.newbornGuides.size.takeIf { it > 0 } ?: 14

                val bentoSection: @Composable () -> Unit = {
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            if (state.showQuickCareLog) {
                                BentoMetricTile(
                                    label = "Hôm nay",
                                    value = "${todayBottleMl}ml + ${todayBreastMin}p",
                                    sub = "Ngủ ${todaySleepMin / 60}h${todaySleepMin % 60}p · $todayDiapers tã",
                                    containerColor = semantic.blueContainer,
                                    labelColor = semantic.onBlueContainer,
                                    modifier = Modifier.weight(1f)
                                ) { onOpenTrackingTab(0) }
                            } else {
                                BentoMetricTile(
                                    label = "Huyết áp / Đường",
                                    value = state.latestBpText ?: state.latestBsText ?: "Chưa đo",
                                    sub = if (state.latestBpText != null && state.latestBsText != null) "ĐH ${state.latestBsText}" else "Theo dõi mẹ",
                                    containerColor = semantic.blueContainer,
                                    labelColor = semantic.onBlueContainer,
                                    modifier = Modifier.weight(1f)
                                ) { onOpenTrackingTab(2) }
                            }

                            BentoMetricTile(
                                label = "Sơ sinh",
                                value = "Tháng $resolvedKey · WHO",
                                sub = milestone?.easyName?.ifBlank { milestone.headline } ?: "$guideCount chuyên đề",
                                containerColor = semantic.mintContainer,
                                labelColor = semantic.onMintContainer,
                                modifier = Modifier.weight(1f)
                            ) { onOpenKnowledgeTab(0) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            BentoMetricTile(
                                label = "Cân nặng mẹ",
                                value = latestMotherWeight?.let { "${it.weightKg} kg" } ?: "Chưa ghi",
                                sub = if (state.profile.weightBeforeKg > 0) "Trước bầu ${state.profile.weightBeforeKg} kg" else "Ghi cân",
                                containerColor = semantic.amberContainer,
                                labelColor = semantic.onAmberContainer,
                                modifier = Modifier.weight(1f)
                            ) { onOpenQuickLog(QuickLogKind.MOTHER_WEIGHT, null) }

                            BentoMetricTile(
                                label = "Tiêm chủng",
                                value = "${state.completedVaccines.size}/${state.vaccines.size} mũi",
                                sub = "Xem lịch",
                                containerColor = semantic.pinkContainer,
                                labelColor = semantic.onPinkContainer,
                                modifier = Modifier.weight(1f)
                            ) { onOpenTrackingTab(1) }
                        }
                    }
                }

                val redAlertCard: @Composable () -> Unit = {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .bouncyClick { onOpenKnowledgeTab(4) },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Outlined.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Text("Cảnh báo đỏ Mẹ & Bé", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                            Text("Xem", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                if (isTablet) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                whoHeroCard()
                                if (state.showQuickCareLog) {
                                    quickTapSection()
                                } else {
                                    visitSummaryStrip()
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                if (state.showQuickCareLog) {
                                    visitSummaryStrip()
                                }
                                bentoSection()
                                redAlertCard()
                            }
                        }
                    }
                } else {
                    item { whoHeroCard() }
                    if (state.showQuickCareLog) {
                        item { quickTapSection() }
                    }
                    item { visitSummaryStrip() }
                    item { bentoSection() }
                    item { redAlertCard() }
                }
            }
        }

        if (showWhoTableSheet) {
            WhoReferenceTableSheet(
                tables = state.whoTables,
                defaultGender = state.profile.babyInfo.gender,
                babyExactAgeMonths = babyCurrentExactAgeMonths,
                onDismiss = { showWhoTableSheet = false }
            )
        }

        if (showAvatarZoomDialog) {
            AvatarSpringZoomDialog(
                avatarBase64 = state.profile.activeAvatarBase64(),
                displayName = if (isPostpartum) state.profile.babyInfo.name else state.profile.motherName,
                subtitle = if (isPostpartum) {
                    val genderLbl = if (state.profile.babyInfo.gender == "boy") "Bé trai" else "Bé gái"
                    listOfNotNull(babyAge?.ageDisplay, genderLbl).joinToString(" · ")
                } else {
                    "Tuần ${state.progress.currentWeek} · Dự sinh ${state.progress.dueDateFormatted}"
                },
                onDismiss = { showAvatarZoomDialog = false },
                onChangeAvatar = {
                    showAvatarZoomDialog = false
                    onOpenSettings()
                }
            )
        }
    }
}

@Composable
private fun AvatarSpringZoomDialog(
    avatarBase64: String,
    displayName: String,
    subtitle: String,
    onDismiss: () -> Unit,
    onChangeAvatar: () -> Unit
) {
    var popped by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { popped = true }
    val popScale by animateFloatAsState(
        targetValue = if (popped) 1f else 0.58f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "avatarSpringPop"
    )
    val semantic = LocalSemanticColors.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .bouncyClick(pressedScale = 1f, onClick = onDismiss)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = popScale
                        scaleY = popScale
                    },
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, semantic.heroBorder)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileAvatarOrLogo(
                        avatarBase64 = avatarBase64,
                        contentDescription = displayName,
                        modifier = Modifier.size(210.dp),
                        rainbowRing = true,
                        targetPx = 512
                    )
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Đóng")
                        }
                        Button(
                            onClick = onChangeAvatar,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Đổi ảnh")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OneTapActionPill(
    icon: ImageVector,
    title: String,
    sub: String,
    badgeBg: Color,
    badgeFg: Color,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
        animationSpec = tween(220),
        label = "OneTapBg"
    )
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (active) 1.5.dp else 1.dp,
            color = if (active) MaterialTheme.colorScheme.tertiary else LocalSemanticColors.current.hairlineBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (active) MaterialTheme.colorScheme.tertiary else badgeBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (active) Color.White else badgeFg,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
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
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "WeekArcSweep"
    )
    Box(modifier = Modifier.size(88.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 9.dp.toPx()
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
            val sweep = 360f * animatedFraction
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            // Tiny glowing tip star-dot on arc end
            val angleRad = Math.toRadians((-90f + sweep).toDouble())
            val radius = (size.width - strokeWidth) / 2f
            val cx = center.x + (radius * cos(angleRad)).toFloat()
            val cy = center.y + (radius * sin(angleRad)).toFloat()
            drawCircle(color = Color.White, radius = 3.5.dp.toPx(), center = Offset(cx, cy))
        }
        Surface(
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(primaryLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = textColor)
                Text(secondaryLabel, style = MaterialTheme.typography.labelSmall, color = activeColor)
            }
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
            .clip(RoundedCornerShape(22.dp))
            .bouncyClick(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = containerColor
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = labelColor, fontWeight = FontWeight.ExtraBold)
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun BabyGrowthCanvasCurve(
    entries: List<GrowthEntry>,
    baby: BabyInfo? = null,
    whoTables: WhoTables? = null
) {
    val points = entries.filter { it.weight > 0.0 }.takeLast(8)
    if (points.size < 2) return
    val lineColor = MaterialTheme.colorScheme.primary
    val dotAccent = LocalSemanticColors.current.goldAccent
    val gridColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)
    val bandFillColor = LocalSemanticColors.current.success.copy(alpha = 0.16f)
    val medianLineColor = LocalSemanticColors.current.success.copy(alpha = 0.6f)
    val dotCenter = MaterialTheme.colorScheme.surfaceContainerLowest
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(8f, 8f)) }

    val refBands = remember(points, baby, whoTables) {
        if (baby != null && whoTables != null && baby.dob.isNotBlank()) {
            points.map { pt ->
                PregnancyCalculator.computeWeightReferenceBand(whoTables, baby.gender, pt.exactAgeMonths)
            }
        } else {
            emptyList()
        }
    }
    val hasValidBands = refBands.size == points.size && refBands.all { it != null }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.78f)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Canvas(modifier = Modifier.fillMaxWidth().height(86.dp)) {
                val allValues = buildList {
                    points.forEach { add(it.weight) }
                    if (hasValidBands) {
                        refBands.filterNotNull().forEach { (lo, _, hi) ->
                            add(lo)
                            add(hi)
                        }
                    }
                }
                val minW = ((allValues.minOrNull() ?: 2.0) - 0.4).coerceAtLeast(0.0)
                val maxW = ((allValues.maxOrNull() ?: 12.0) + 0.4).coerceAtLeast(minW + 1.0)
                val padX = 12.dp.toPx()
                val padY = 8.dp.toPx()
                val plotW = size.width - padX * 2
                val plotH = size.height - padY * 2

                fun yFor(v: Double): Float {
                    val normY = ((v - minW) / (maxW - minW)).toFloat().coerceIn(0f, 1f)
                    return padY + plotH * (1f - normY)
                }

                for (i in 0..2) {
                    val y = padY + (plotH * i / 2f)
                    drawLine(
                        color = gridColor,
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                }

                if (hasValidBands) {
                    val bands = refBands.filterNotNull()
                    val bandPath = Path()
                    val medianPath = Path()
                    bands.forEachIndexed { idx, (_, med, hi) ->
                        val x = padX + (plotW * idx / (bands.size - 1).toFloat())
                        val yHi = yFor(hi)
                        val yMed = yFor(med)
                        if (idx == 0) {
                            bandPath.moveTo(x, yHi)
                            medianPath.moveTo(x, yMed)
                        } else {
                            bandPath.lineTo(x, yHi)
                            medianPath.lineTo(x, yMed)
                        }
                    }
                    for (idx in bands.lastIndex downTo 0) {
                        val x = padX + (plotW * idx / (bands.size - 1).toFloat())
                        val yLo = yFor(bands[idx].first)
                        bandPath.lineTo(x, yLo)
                    }
                    bandPath.close()
                    drawPath(path = bandPath, color = bandFillColor)
                    drawPath(
                        path = medianPath,
                        color = medianLineColor,
                        style = Stroke(width = 1.5.dp.toPx(), pathEffect = dashEffect)
                    )
                }

                val path = Path()
                points.forEachIndexed { idx, pt ->
                    val x = padX + (plotW * idx / (points.size - 1).toFloat())
                    val y = yFor(pt.weight)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path = path, color = lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

                points.forEachIndexed { idx, pt ->
                    val x = padX + (plotW * idx / (points.size - 1).toFloat())
                    val y = yFor(pt.weight)
                    val isLast = idx == points.lastIndex
                    drawCircle(color = dotCenter, radius = if (isLast) 6.dp.toPx() else 4.5.dp.toPx(), center = Offset(x, y))
                    drawCircle(color = if (isLast) dotAccent else lineColor, radius = if (isLast) 4.dp.toPx() else 3.dp.toPx(), center = Offset(x, y))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(points.first().displayDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${points.first().weight}kg → ${points.last().weight}kg", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = lineColor)
                Text(points.last().displayDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (hasValidBands) {
                Text(
                    text = "Vùng xanh: dải chuẩn -2 SD đến +2 SD · Đường nét đứt: trung vị 0 SD",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
