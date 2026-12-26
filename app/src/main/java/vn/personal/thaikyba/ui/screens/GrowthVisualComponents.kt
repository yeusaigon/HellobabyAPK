package vn.personal.thaikyba.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Boy
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Girl
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.personal.thaikyba.data.PercentileAnalysis
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.data.WhoReferenceRow
import vn.personal.thaikyba.data.WhoTables
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import java.util.Locale

/**
 * Thẻ đối chiếu 3 ngưỡng (-2SD | TB | +2SD) theo mô hình bảng chuẩn WHO:
 * chạm mắt 1 giây biết ngay bé đang ở vùng Nhẹ/Thấp, Bình thường, hay Vượt +2SD.
 */
@Composable
fun WhoThreeZoneBandStrip(
    title: String,
    unit: String,
    measuredValue: Double?,
    band: Triple<Double, Double, Double>,
    analysis: PercentileAnalysis?,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val (neg2Sd, median, pos2Sd) = band
    val z = analysis?.zScore
    val activeZone = when {
        z == null -> -1
        z < -2.0 -> 0
        z <= 2.0 -> 1
        else -> 2
    }

    val fmt: (Double) -> String = { v -> String.format(Locale.US, "%.1f", v) }
    val statusColor = analysis?.let { Color(it.colorHex) } ?: MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (measuredValue != null && measuredValue > 0.0) {
                    "$title: ${fmt(measuredValue)} $unit"
                } else {
                    "$title chuẩn ($unit)"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (analysis != null) {
                Text(
                    text = analysis.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = statusColor,
                    maxLines = 1
                )
            }
        }

        // Flush 3-zone bar (-2SD | TB | +2SD) — zero nested rounded cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, semantic.hairlineBorder, RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLowest),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WhoZoneCell(
                zoneLabel = "-2 SD",
                valueText = "${fmt(neg2Sd)} $unit",
                hintText = "Ngưỡng thấp",
                isActive = activeZone == 0,
                activeBg = semantic.amberContainer,
                activeFg = semantic.danger,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(38.dp)
                    .background(semantic.hairlineBorder)
            )
            WhoZoneCell(
                zoneLabel = "TB chuẩn",
                valueText = "${fmt(median)} $unit",
                hintText = "Trung vị",
                isActive = activeZone == 1,
                activeBg = semantic.mintContainer,
                activeFg = semantic.onMintContainer,
                modifier = Modifier.weight(1.08f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(38.dp)
                    .background(semantic.hairlineBorder)
            )
            WhoZoneCell(
                zoneLabel = "+2 SD",
                valueText = "${fmt(pos2Sd)} $unit",
                hintText = "Ngưỡng cao",
                isActive = activeZone == 2,
                activeBg = semantic.blueContainer,
                activeFg = semantic.onBlueContainer,
                modifier = Modifier.weight(1f)
            )
        }

        if (z != null) {
            val targetFrac = ((z + 3.5) / 7.0).toFloat().coerceIn(0.03f, 0.97f)
            val animFrac by animateFloatAsState(
                targetValue = targetFrac,
                animationSpec = spring(stiffness = 280f),
                label = "whoNeedle"
            )
            val trackLow = semantic.warning.copy(alpha = 0.25f)
            val trackSafe = semantic.success.copy(alpha = 0.34f)
            val trackHigh = semantic.goldAccent.copy(alpha = 0.28f)
            val dotRing = MaterialTheme.colorScheme.surfaceContainerLowest
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val barY = size.height / 2f - 2.5.dp.toPx()
                val barH = 5.dp.toPx()
                // Zones across [-3.5 .. +3.5] SD -> -2SD sits at 1.5/7 (~0.214), +2SD sits at 5.5/7 (~0.786)
                val xNeg2 = size.width * (1.5f / 7f)
                val xPos2 = size.width * (5.5f / 7f)
                drawRoundRect(
                    color = trackLow,
                    topLeft = Offset(0f, barY),
                    size = Size(xNeg2, barH),
                    cornerRadius = CornerRadius(barH / 2f, barH / 2f)
                )
                drawRect(
                    color = trackSafe,
                    topLeft = Offset(xNeg2, barY),
                    size = Size(xPos2 - xNeg2, barH)
                )
                drawRoundRect(
                    color = trackHigh,
                    topLeft = Offset(xPos2, barY),
                    size = Size(size.width - xPos2, barH),
                    cornerRadius = CornerRadius(barH / 2f, barH / 2f)
                )
                val pinX = size.width * animFrac
                val pinY = size.height / 2f
                drawCircle(color = dotRing, radius = 6.dp.toPx(), center = Offset(pinX, pinY))
                drawCircle(color = statusColor, radius = 4.2.dp.toPx(), center = Offset(pinX, pinY))
            }
        }
    }
}

@Composable
private fun WhoZoneCell(
    zoneLabel: String,
    valueText: String,
    hintText: String,
    isActive: Boolean,
    activeBg: Color,
    activeFg: Color,
    modifier: Modifier = Modifier
) {
    val bg = if (isActive) activeBg else Color.Transparent
    val fg = if (isActive) activeFg else MaterialTheme.colorScheme.onSurface
    val subFg = if (isActive) activeFg.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(
            text = zoneLabel,
            style = MaterialTheme.typography.labelSmall,
            color = subFg,
            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            text = valueText,
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.ExtraBold,
            color = fg,
            maxLines = 1
        )
        Text(
            text = if (isActive) "Đang ở vùng này" else hintText,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = subFg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Hai hình minh họa vẽ vector sắc nét giúp cha mẹ hiểu ngay cách đo & quy tắc đọc bảng WHO trong 10 giây:
 * 1) Dưới 24 tháng đo nằm vs Từ 2 tuổi đo đứng (chênh 0.7 cm)
 * 2) Nặng > +2SD kèm cao vượt -> To cao cân đối (không coi là béo phì)
 */
@Composable
fun PostureAndProportionIllustrations(modifier: Modifier = Modifier) {
    val semantic = LocalSemanticColors.current
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val compact = maxWidth < 360.dp
        val content: @Composable (Modifier, Modifier) -> Unit = { m1, m2 ->
            // Illustration 1: Lying (< 24m) vs Standing (>= 24m, 0.7 cm difference)
            Column(
                modifier = m1
                    .clip(RoundedCornerShape(16.dp))
                    .background(semantic.mintContainer.copy(alpha = 0.75f))
                    .border(1.dp, semantic.hairlineBorder, RoundedCornerShape(16.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    // Left side: baby lying on mat (< 24m)
                    drawRoundRect(
                        color = semantic.onMintContainer.copy(alpha = 0.16f),
                        topLeft = Offset(w * 0.04f, h * 0.68f),
                        size = Size(w * 0.48f, 6.dp.toPx()),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Ruler ticks under mat
                    for (i in 0..4) {
                        val tx = w * (0.07f + i * 0.105f)
                        drawLine(
                            color = semantic.onMintContainer.copy(alpha = 0.55f),
                            start = Offset(tx, h * 0.68f),
                            end = Offset(tx, h * 0.80f),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                    // Lying baby head + body
                    drawCircle(
                        color = primary,
                        radius = 8.dp.toPx(),
                        center = Offset(w * 0.14f, h * 0.50f)
                    )
                    drawRoundRect(
                        color = primary.copy(alpha = 0.78f),
                        topLeft = Offset(w * 0.21f, h * 0.42f),
                        size = Size(w * 0.22f, 15.dp.toPx()),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    // Divider dashed
                    drawLine(
                        color = muted.copy(alpha = 0.35f),
                        start = Offset(w * 0.58f, h * 0.14f),
                        end = Offset(w * 0.58f, h * 0.86f),
                        strokeWidth = 1.dp.toPx()
                    )
                    // Right side: toddler standing next to wall ruler (>= 24m)
                    drawLine(
                        color = semantic.onBlueContainer.copy(alpha = 0.65f),
                        start = Offset(w * 0.88f, h * 0.10f),
                        end = Offset(w * 0.88f, h * 0.84f),
                        strokeWidth = 2.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    for (i in 0..4) {
                        val ty = h * (0.16f + i * 0.15f)
                        drawLine(
                            color = semantic.onBlueContainer.copy(alpha = 0.65f),
                            start = Offset(w * 0.84f, ty),
                            end = Offset(w * 0.88f, ty),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                    // Standing toddler head + torso + legs
                    drawCircle(
                        color = semantic.onBlueContainer,
                        radius = 7.dp.toPx(),
                        center = Offset(w * 0.73f, h * 0.26f)
                    )
                    drawRoundRect(
                        color = semantic.onBlueContainer.copy(alpha = 0.82f),
                        topLeft = Offset(w * 0.68f, h * 0.39f),
                        size = Size(13.dp.toPx(), 20.dp.toPx()),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawLine(
                        color = semantic.onBlueContainer,
                        start = Offset(w * 0.71f, h * 0.66f),
                        end = Offset(w * 0.71f, h * 0.84f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = semantic.onBlueContainer,
                        start = Offset(w * 0.76f, h * 0.66f),
                        end = Offset(w * 0.76f, h * 0.84f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                Text(
                    text = "Tư thế đo theo tuổi",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = onSurface
                )
                Text(
                    text = "< 2 tuổi đo nằm (chiều dài). Từ 2 tuổi đo đứng (chiều cao, chênh ~0.7 cm).",
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.onMintContainer
                )
            }

            // Illustration 2: Weight > +2SD balanced by Height vs true excess
            Column(
                modifier = m2
                    .clip(RoundedCornerShape(16.dp))
                    .background(semantic.amberContainer.copy(alpha = 0.72f))
                    .border(1.dp, semantic.hairlineBorder, RoundedCornerShape(16.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    // Left: Tall & balanced boy (> +2SD W + High H -> OK!)
                    drawCircle(color = semantic.success, radius = 7.dp.toPx(), center = Offset(w * 0.25f, h * 0.18f))
                    drawRoundRect(
                        color = semantic.success.copy(alpha = 0.82f),
                        topLeft = Offset(w * 0.19f, h * 0.30f),
                        size = Size(16.dp.toPx(), 28.dp.toPx()),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawLine(
                        color = semantic.success,
                        start = Offset(w * 0.23f, h * 0.67f),
                        end = Offset(w * 0.23f, h * 0.86f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = semantic.success,
                        start = Offset(w * 0.28f, h * 0.67f),
                        end = Offset(w * 0.28f, h * 0.86f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    // Checkmark arc next to tall balanced figure
                    val checkPath = Path().apply {
                        moveTo(w * 0.36f, h * 0.42f)
                        lineTo(w * 0.40f, h * 0.48f)
                        lineTo(w * 0.47f, h * 0.36f)
                    }
                    drawPath(checkPath, color = semantic.success, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))

                    // Divider
                    drawLine(
                        color = muted.copy(alpha = 0.35f),
                        start = Offset(w * 0.54f, h * 0.14f),
                        end = Offset(w * 0.54f, h * 0.86f),
                        strokeWidth = 1.dp.toPx()
                    )

                    // Right: Heavy (> +2SD W) + shorter/average height -> Watch W/H or BMI
                    drawCircle(color = semantic.warning, radius = 7.dp.toPx(), center = Offset(w * 0.74f, h * 0.34f))
                    drawRoundRect(
                        color = semantic.warning.copy(alpha = 0.85f),
                        topLeft = Offset(w * 0.65f, h * 0.45f),
                        size = Size(23.dp.toPx(), 20.dp.toPx()),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawLine(
                        color = semantic.warning,
                        start = Offset(w * 0.71f, h * 0.72f),
                        end = Offset(w * 0.71f, h * 0.86f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = semantic.warning,
                        start = Offset(w * 0.78f, h * 0.72f),
                        end = Offset(w * 0.78f, h * 0.86f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    // Exclamation dot/line
                    drawLine(
                        color = semantic.danger,
                        start = Offset(w * 0.89f, h * 0.36f),
                        end = Offset(w * 0.89f, h * 0.50f),
                        strokeWidth = 2.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = semantic.danger, radius = 1.6.dp.toPx(), center = Offset(w * 0.89f, h * 0.57f))
                }
                Text(
                    text = "Vượt +2 SD phải xét Chiều cao",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = onSurface
                )
                Text(
                    text = "Bé vừa nặng vừa cao không bị coi là béo phì. Luôn xét kèm Cân/Cao hoặc BMI.",
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.onAmberContainer
                )
            }
        }

        if (compact) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                content(Modifier.fillMaxWidth(), Modifier.fillMaxWidth())
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                content(Modifier.weight(1f), Modifier.weight(1f))
            }
        }
    }
}

/**
 * Bảng tra cứu chuẩn WHO (Sơ sinh → 10 tuổi) mô phỏng trực quan bảng Bé trai / Bé gái -2SD · TB · +2SD:
 * mở 1 chạm, tự đánh dấu dòng tuổi hiện tại của bé.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhoReferenceTableSheet(
    tables: WhoTables,
    defaultGender: String,
    babyExactAgeMonths: Double?,
    onDismiss: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedGender by remember(defaultGender) {
        mutableStateOf(if (defaultGender == "boy" || defaultGender == "male") "boy" else "girl")
    }
    var selectedGroup by remember { mutableStateOf("all") } // all | infant | toddler | preschool | school
    var showVisualGuide by remember { mutableStateOf(false) }

    val allRows = remember(tables, selectedGender) {
        PregnancyCalculator.buildWhoReferenceTable(tables, selectedGender)
    }
    val filteredRows = remember(allRows, selectedGroup) {
        when (selectedGroup) {
            "all" -> allRows
            else -> allRows.filter { it.groupKey == selectedGroup }
        }
    }

    val currentMilestoneMonths = remember(allRows, babyExactAgeMonths) {
        if (babyExactAgeMonths == null || allRows.isEmpty()) {
            null
        } else {
            allRows.minByOrNull { kotlin.math.abs(it.ageMonths - babyExactAgeMonths) }?.ageMonths
        }
    }
    var inspectedRow by remember { mutableStateOf<WhoReferenceRow?>(null) }

    val listState = rememberLazyListState()
    LaunchedEffect(filteredRows, currentMilestoneMonths) {
        val targetM = currentMilestoneMonths ?: return@LaunchedEffect
        val idx = filteredRows.indexOfFirst { it.ageMonths == targetM }
        if (idx >= 2) {
            listState.scrollToItem((idx - 1).coerceAtLeast(0))
        }
    }

    val isBoySelected = selectedGender == "boy"
    val genderHeaderBg = if (isBoySelected) semantic.blueContainer else semantic.pinkContainer
    val genderHeaderFg = if (isBoySelected) semantic.onBlueContainer else semantic.onPinkContainer

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bảng chuẩn WHO (0 – 10 tuổi)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Chuẩn Bộ Y tế VN & WHO 2006/2007 · Chạm dòng để xem giải thích",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Đóng")
                }
            }

            // Gender segmented control + 1-tap guide toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                    SegmentedButton(
                        selected = isBoySelected,
                        onClick = { selectedGender = "boy" },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = semantic.blueContainer,
                            activeContentColor = semantic.onBlueContainer
                        ),
                        icon = { Icon(Icons.Outlined.Boy, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    ) {
                        Text("Bé trai", maxLines = 1)
                    }
                    SegmentedButton(
                        selected = !isBoySelected,
                        onClick = { selectedGender = "girl" },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = semantic.pinkContainer,
                            activeContentColor = semantic.onPinkContainer
                        ),
                        icon = { Icon(Icons.Outlined.Girl, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    ) {
                        Text("Bé gái", maxLines = 1)
                    }
                }

                FilterChip(
                    selected = showVisualGuide,
                    onClick = { showVisualGuide = !showVisualGuide },
                    label = { Text("Cách đọc", maxLines = 1) },
                    leadingIcon = {
                        Icon(
                            imageVector = if (showVisualGuide) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }

            AnimatedVisibility(visible = showVisualGuide) {
                PostureAndProportionIllustrations()
            }

            // Quick age group chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val groups = listOf(
                    "all" to "Tất cả (41 mốc)",
                    "infant" to "0–12 tháng",
                    "toddler" to "13–24 tháng",
                    "preschool" to "2,5–5 tuổi",
                    "school" to "5,5–10 tuổi"
                )
                items(groups) { (key, label) ->
                    FilterChip(
                        selected = selectedGroup == key,
                        onClick = { selectedGroup = key },
                        label = { Text(label, maxLines = 1) }
                    )
                }
            }

            // Active row explainer strip (highlights selected or baby's current row like the video pop-up)
            val focusRow = inspectedRow ?: allRows.firstOrNull { it.ageMonths == currentMilestoneMonths }
            if (focusRow != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = semantic.amberContainer,
                    border = BorderStroke(1.dp, semantic.goldAccent.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${if (isBoySelected) "Bé trai" else "Bé gái"} · ${focusRow.ageLabel} (${if (focusRow.isStanding) "Đo đứng" else "Đo nằm"})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = semantic.onAmberContainer
                        )
                        Text(
                            text = "Cân nặng: < ${focusRow.weightNeg2Sd} kg là nhẹ cân · ${focusRow.weightNeg2Sd}–${focusRow.weightPos2Sd} kg là bình thường (TB ${focusRow.weightMedian} kg) · > ${focusRow.weightPos2Sd} kg xét kèm chiều cao (${focusRow.heightNeg2Sd}–${focusRow.heightPos2Sd} cm).",
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = semantic.onAmberContainer
                        )
                    }
                }
            }

            // Table header matching the video: Tuổi | Cân nặng (-2SD TB +2SD) | Chiều cao (-2SD TB +2SD)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, semantic.hairlineBorder, RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(genderHeaderBg)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tuổi",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = genderHeaderFg,
                        modifier = Modifier.weight(0.95f)
                    )
                    Column(modifier = Modifier.weight(1.55f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Cân nặng (kg)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = genderHeaderFg)
                        Text("-2SD · TB · +2SD", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = genderHeaderFg.copy(alpha = 0.85f))
                    }
                    Column(modifier = Modifier.weight(1.65f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Chiều cao (cm)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = genderHeaderFg)
                        Text("-2SD · TB · +2SD", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = genderHeaderFg.copy(alpha = 0.85f))
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredRows, key = { it.ageMonths }) { row ->
                        val isBabyRow = currentMilestoneMonths == row.ageMonths
                        val isInspected = inspectedRow?.ageMonths == row.ageMonths
                        val rowBg = when {
                            isInspected -> semantic.amberContainer
                            isBabyRow -> semantic.mintContainer
                            else -> Color.Transparent
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBg)
                                .clickable { inspectedRow = row }
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(0.95f)) {
                                Text(
                                    text = row.ageLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isBabyRow || isInspected) FontWeight.ExtraBold else FontWeight.Bold,
                                    color = if (isBabyRow) semantic.onMintContainer else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                if (isBabyRow) {
                                    Text(
                                        text = "Mốc bé",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = semantic.success,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                } else if (row.ageMonths == 24) {
                                    Text(
                                        text = "Đo đứng",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.weight(1.55f),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text(fmt1(row.weightNeg2Sd), style = numStyle(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(fmt1(row.weightMedian), style = numStyle(), fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(fmt1(row.weightPos2Sd), style = numStyle(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(
                                modifier = Modifier.weight(1.65f),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text(fmt1(row.heightNeg2Sd), style = numStyle(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(fmt1(row.heightMedian), style = numStyle(), fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(fmt1(row.heightPos2Sd), style = numStyle(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider(color = semantic.hairlineBorder.copy(alpha = 0.55f), thickness = 0.5.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun numStyle() = MaterialTheme.typography.labelMedium.copy(
    fontFeatureSettings = "tnum",
    textAlign = TextAlign.Center
)

private fun fmt1(v: Double): String = String.format(Locale.US, "%.1f", v)

@Composable
fun OpenWhoTablePillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = semantic.blueContainer,
        border = BorderStroke(1.dp, semantic.hairlineBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                contentDescription = null,
                tint = semantic.onBlueContainer,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "Bảng WHO",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = semantic.onBlueContainer,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
