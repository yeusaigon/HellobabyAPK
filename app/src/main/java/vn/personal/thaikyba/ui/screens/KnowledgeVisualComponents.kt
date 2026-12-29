package vn.personal.thaikyba.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AccessibleForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.personal.thaikyba.data.BabyMilestoneData
import vn.personal.thaikyba.data.FoodItem
import vn.personal.thaikyba.data.PrecautionItem
import vn.personal.thaikyba.data.PregnancyWeek
import vn.personal.thaikyba.ui.theme.LocalSemanticColors

/**
 * Vòng tròn nhịp sinh hoạt 24h E.A.S.Y (Ăn - Thức/Chơi - Ngủ) & 4 ô mốc phát triển 2x2:
 * chuyển khối chữ dài của mỗi tháng tuổi thành infographic nhìn 3 giây hiểu ngay.
 */
@Composable
fun EasyCycle24hCard(
    milestone: BabyMilestoneData,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val eatColor = semantic.goldAccent
    val wakeColor = semantic.success
    val sleepColor = MaterialTheme.colorScheme.tertiary

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (milestone.easyName.isNotBlank() || milestone.easyWakeWindow.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, semantic.hairlineBorder)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(84.dp)) {
                            val strokeW = 10.dp.toPx()
                            val inset = strokeW / 2f
                            val arcSize = Size(size.width - strokeW, size.height - strokeW)
                            val stroke = Stroke(width = strokeW, cap = StrokeCap.Round)
                            drawArc(
                                color = eatColor,
                                startAngle = -85f,
                                sweepAngle = 80f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = stroke
                            )
                            drawArc(
                                color = wakeColor,
                                startAngle = 10f,
                                sweepAngle = 115f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = stroke
                            )
                            drawArc(
                                color = sleepColor,
                                startAngle = 140f,
                                sweepAngle = 120f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = stroke
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "E.A.S.Y",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "T${milestone.month}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = milestone.easyName.ifBlank { "Nhịp sinh hoạt" },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        EasyLegendRow(
                            icon = Icons.Outlined.Restaurant,
                            tint = eatColor,
                            label = "Ăn / Sữa: ${milestone.feedingSleep.ifBlank { "Theo nhu cầu" }}"
                        )
                        if (milestone.easyWakeWindow.isNotBlank()) {
                            EasyLegendRow(
                                icon = Icons.Outlined.WbSunny,
                                tint = wakeColor,
                                label = "Thức & chơi: ${milestone.easyWakeWindow}"
                            )
                        }
                        if (milestone.easyNapCount.isNotBlank() || milestone.easyNightSleep.isNotBlank()) {
                            EasyLegendRow(
                                icon = Icons.Outlined.Bedtime,
                                tint = sleepColor,
                                label = listOfNotNull(
                                    milestone.easyNapCount.takeIf { it.isNotBlank() },
                                    milestone.easyNightSleep.takeIf { it.isNotBlank() }?.let { "Đêm $it" }
                                ).joinToString(" · ")
                            )
                        }
                    }
                }
            }
        }

        // 2x2 Compact Skill Quadrants (replaces stacked text paragraphs)
        val quadrants = buildList {
            if (milestone.motorGross.isNotEmpty()) {
                add(Triple("Vận động thô", milestone.motorGross.first(), Icons.AutoMirrored.Outlined.AccessibleForward to semantic.mintContainer))
            }
            if (milestone.motorFine.isNotEmpty()) {
                add(Triple("Vận động tinh", milestone.motorFine.first(), Icons.Outlined.PanTool to semantic.blueContainer))
            }
            if (milestone.sensoryCognitive.isNotEmpty()) {
                add(Triple("Nhận thức", milestone.sensoryCognitive.first(), Icons.Outlined.Psychology to semantic.amberContainer))
            }
            if (milestone.socialLanguage.isNotEmpty()) {
                add(Triple("Giao tiếp", milestone.socialLanguage.first(), Icons.Outlined.Forum to semantic.pinkContainer))
            }
        }
        quadrants.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (title, value, iconBg) ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = iconBg.second
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(iconBg.first, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurface)
                                Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
                            }
                            Text(
                                text = value,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EasyLegendRow(icon: ImageVector, tint: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Thước nhiệt kế 3 vùng màu trực quan dùng cho bệnh Sốt & Co giật.
 */
@Composable
fun FeverTemperatureScale(modifier: Modifier = Modifier) {
    val semantic = LocalSemanticColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, semantic.hairlineBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Thermostat, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                Text("Ngưỡng nhiệt độ xử trí nhanh", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                FeverZoneChip(
                    temp = "< 37.5°C",
                    sub = "Bình thường",
                    bg = semantic.mintContainer,
                    fg = semantic.onMintContainer,
                    modifier = Modifier.weight(1f)
                )
                FeverZoneChip(
                    temp = "37.5–38.4°C",
                    sub = "Lau ấm · Theo dõi",
                    bg = semantic.amberContainer,
                    fg = semantic.onAmberContainer,
                    modifier = Modifier.weight(1.1f)
                )
                FeverZoneChip(
                    temp = "≥ 38.5°C",
                    sub = "Hạ sốt (≥38° đi khám)",
                    bg = MaterialTheme.colorScheme.errorContainer,
                    fg = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1.2f)
                )
            }
        }
    }
}

@Composable
private fun FeverZoneChip(temp: String, sub: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.background(bg).padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(temp, style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.ExtraBold, color = fg, maxLines = 1)
        Text(sub, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Sơ đồ từng bước (Timeline 1 -> 2 -> 3) giúp mẹ bận lướt nhanh trình tự thao tác sơ cứu / xử lý tại nhà.
 */
@Composable
fun CareStepsTimeline(
    title: String,
    steps: List<String>,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    if (steps.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = accentColor, fontWeight = FontWeight.ExtraBold)
        steps.forEachIndexed { idx, raw ->
            val clean = raw.replace(Regex("^Bước\\s*\\d+[:.]?\\s*", RegexOption.IGNORE_CASE), "").trim()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    modifier = Modifier.size(22.dp),
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.16f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor
                        )
                    }
                }
                Text(
                    text = clean.ifBlank { raw },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f).padding(top = 2.dp)
                )
            }
        }
    }
}

/**
 * Thẻ tách đôi 2 cột Nên làm (Xanh) vs Tránh tuyệt đối (Đỏ) nhìn 1 giây phân biệt rạch ròi.
 */
@Composable
fun DoVsDontSplitPanel(
    doTitle: String,
    doItems: List<String>,
    dontTitle: String,
    dontItems: List<String>
) {
    if (doItems.isEmpty() && dontItems.isEmpty()) return
    val semantic = LocalSemanticColors.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (doItems.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(semantic.mintContainer)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = semantic.success, modifier = Modifier.size(14.dp))
                    Text(doTitle, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = semantic.onMintContainer)
                }
                doItems.take(4).forEach { item ->
                    Text("• $item", style = MaterialTheme.typography.bodySmall, color = semantic.onMintContainer)
                }
            }
        }
        if (dontItems.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                    Text(dontTitle, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onErrorContainer)
                }
                dontItems.take(4).forEach { item ->
                    Text("• $item", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
    }
}

/**
 * Thẻ đối chiếu 2 cột Dân gian vs Y khoa cho tab Kiêng kỵ.
 */
@Composable
fun FolkVsScienceComparisonCard(item: PrecautionItem, modifier: Modifier = Modifier) {
    val semantic = LocalSemanticColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, semantic.hairlineBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(item.statusText, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = null, tint = semantic.danger, modifier = Modifier.size(13.dp))
                        Text("Dân gian", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = item.folkBelief.ifBlank { item.description },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(semantic.mintContainer.copy(alpha = 0.85f))
                        .padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = semantic.success, modifier = Modifier.size(13.dp))
                        Text("Y khoa", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = semantic.onMintContainer)
                    }
                    Text(
                        text = item.scienceExplain.ifBlank { item.description },
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.onMintContainer
                    )
                }
            }
        }
    }
}

/**
 * Thanh Tam cá nguyệt (1 - 2 - 3) + 3 ô thông số nổi bật cho Cẩm nang 42 tuần.
 */
@Composable
fun PregnancyTrimesterVisualHeader(weekData: PregnancyWeek) {
    val semantic = LocalSemanticColors.current
    val activeTrim = when {
        weekData.week <= 13 -> 1
        weekData.week <= 27 -> 2
        else -> 3
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, semantic.heroBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(56.dp), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerLowest) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(weekData.emoji, fontSize = 32.sp)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Tuần ${weekData.week} / 42 · Tam cá nguyệt $activeTrim",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(weekData.size, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("Ước tính: ${weekData.weight}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f))
                }
            }
            // 3 Trimester Segments
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1 to "T1 (1–13t)", 2 to "T2 (14–27t)", 3 to "T3 (28–42t)").forEach { (idx, lbl) ->
                    val active = idx == activeTrim
                    val passed = idx < activeTrim
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        color = when {
                            active -> MaterialTheme.colorScheme.primary
                            passed -> semantic.success.copy(alpha = 0.25f)
                            else -> MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f)
                        }
                    ) {
                        Text(
                            text = lbl,
                            modifier = Modifier.padding(vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Thanh tỷ lệ 3 nhóm thực phẩm (Nên ăn · Hạn chế · Tránh) cho mẹ lướt nhanh danh sách Dinh dưỡng.
 */
@Composable
fun FoodStatusDistributionBar(foods: List<FoodItem>) {
    if (foods.isEmpty()) return
    val semantic = LocalSemanticColors.current
    val safeCount = foods.count { it.status == "safe" }
    val limitCount = foods.count { it.status == "limit" }
    val avoidCount = (foods.size - safeCount - limitCount).coerceAtLeast(0)
    val total = foods.size.toFloat()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, semantic.hairlineBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Bản đồ ${foods.size} thực phẩm", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "$safeCount Nên · $limitCount Hạn chế · $avoidCount Tránh",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (safeCount > 0) Box(modifier = Modifier.weight(safeCount / total).height(8.dp).background(semantic.success))
                if (limitCount > 0) Box(modifier = Modifier.weight(limitCount / total).height(8.dp).background(semantic.goldAccent))
                if (avoidCount > 0) Box(modifier = Modifier.weight(avoidCount / total).height(8.dp).background(semantic.danger))
            }
        }
    }
}
