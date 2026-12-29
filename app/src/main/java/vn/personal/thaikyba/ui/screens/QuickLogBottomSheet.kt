package vn.personal.thaikyba.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BabyChangingStation
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Bloodtype
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class QuickLogKind(val label: String, val icon: ImageVector) {
    MILK_BOTTLE("Bú bình", Icons.Outlined.LocalDrink),
    MILK_BREAST("Bú mẹ", Icons.Outlined.ChildCare),
    SLEEP("Giấc ngủ", Icons.Outlined.Bedtime),
    DIAPER("Thay tã", Icons.Outlined.BabyChangingStation),
    BABY_GROWTH("Cân/Cao bé", Icons.Outlined.MonitorWeight),
    BP("Huyết áp", Icons.Outlined.MonitorHeart),
    BS("Đường huyết", Icons.Outlined.Bloodtype),
    MOTHER_WEIGHT("Cân mẹ", Icons.Outlined.FavoriteBorder),
    MEAL("Bữa ăn", Icons.Outlined.Restaurant),
    FINANCE("Chi tiêu", Icons.Outlined.Wallet)
}

fun quickLogKindsFor(
    isPostpartum: Boolean,
    showQuickCareLog: Boolean,
    initialKind: QuickLogKind? = null,
    editingGrowth: GrowthEntry? = null
): List<QuickLogKind> {
    val base = when {
        isPostpartum && showQuickCareLog -> listOf(
            QuickLogKind.MILK_BOTTLE,
            QuickLogKind.MILK_BREAST,
            QuickLogKind.SLEEP,
            QuickLogKind.DIAPER,
            QuickLogKind.BABY_GROWTH,
            QuickLogKind.MOTHER_WEIGHT,
            QuickLogKind.MEAL,
            QuickLogKind.FINANCE
        )
        isPostpartum -> listOf(
            QuickLogKind.BABY_GROWTH,
            QuickLogKind.MOTHER_WEIGHT,
            QuickLogKind.BP,
            QuickLogKind.BS,
            QuickLogKind.MEAL,
            QuickLogKind.FINANCE
        )
        showQuickCareLog -> listOf(
            QuickLogKind.BP,
            QuickLogKind.BS,
            QuickLogKind.MEAL,
            QuickLogKind.FINANCE,
            QuickLogKind.MOTHER_WEIGHT,
            QuickLogKind.MILK_BOTTLE,
            QuickLogKind.SLEEP,
            QuickLogKind.DIAPER
        )
        else -> listOf(
            QuickLogKind.BP,
            QuickLogKind.BS,
            QuickLogKind.MEAL,
            QuickLogKind.FINANCE,
            QuickLogKind.MOTHER_WEIGHT
        )
    }
    val required = if (editingGrowth != null) QuickLogKind.BABY_GROWTH else initialKind
    return if (required != null && !base.contains(required)) {
        listOf(required) + base.dropLast(1)
    } else {
        base
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLogBottomSheet(
    state: ThaiKyUiState,
    initialKind: QuickLogKind? = null,
    editingGrowth: GrowthEntry? = null,
    onDismiss: () -> Unit,
    onAddBabyJournal: (String, Int, Int, String) -> Unit,
    onSaveBabyGrowth: (Double, Double, String, String, String?) -> Unit,
    onAddMotherWeight: (Double, String, String) -> Unit,
    onAddBp: (Int, Int, String) -> Unit,
    onAddBs: (Double, String) -> Unit,
    onAddMeal: (String, String, Int) -> Unit,
    onAddFinance: (String, Long, String) -> Unit
) {
    val isPostpartum = state.profile.appMode == "postpartum"
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current

    val orderedOptions = remember(isPostpartum, state.showQuickCareLog, initialKind, editingGrowth) {
        quickLogKindsFor(
            isPostpartum = isPostpartum,
            showQuickCareLog = state.showQuickCareLog,
            initialKind = initialKind,
            editingGrowth = editingGrowth
        )
    }

    var selectedKind by remember(initialKind, editingGrowth, isPostpartum) {
        mutableStateOf(
            when {
                editingGrowth != null -> QuickLogKind.BABY_GROWTH
                initialKind != null -> initialKind
                else -> orderedOptions.first()
            }
        )
    }

    val latestBottleMl = remember(state.babyJournalEntries) {
        state.babyJournalEntries.firstOrNull { it.type == "milk_bottle" && it.amount > 0 }?.amount ?: 120
    }

    var primaryInput by remember(selectedKind, editingGrowth) {
        mutableStateOf(
            when (selectedKind) {
                QuickLogKind.MILK_BOTTLE -> latestBottleMl.toString()
                QuickLogKind.MILK_BREAST -> "15"
                QuickLogKind.SLEEP -> "60"
                QuickLogKind.BP -> "115"
                QuickLogKind.BS -> "5.0"
                QuickLogKind.BABY_GROWTH -> editingGrowth?.weight?.takeIf { it > 0 }?.toString() ?: ""
                QuickLogKind.MOTHER_WEIGHT -> state.motherWeights.lastOrNull()?.weightKg?.toString() ?: ""
                QuickLogKind.MEAL -> ""
                QuickLogKind.FINANCE -> ""
                QuickLogKind.DIAPER -> ""
            }
        )
    }
    var secondaryInput by remember(selectedKind, editingGrowth) {
        mutableStateOf(
            when (selectedKind) {
                QuickLogKind.BP -> "75"
                QuickLogKind.MEAL -> "sang"
                QuickLogKind.BABY_GROWTH -> editingGrowth?.height?.takeIf { it > 0 }?.toString() ?: ""
                QuickLogKind.FINANCE -> "shopping"
                else -> ""
            }
        )
    }
    var dateInput by remember(selectedKind, editingGrowth) {
        mutableStateOf(editingGrowth?.measuredDate ?: LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
    }
    var notesInput by remember(selectedKind, editingGrowth) {
        mutableStateOf(editingGrowth?.notes ?: "")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (editingGrowth != null) "Sửa số đo bé" else "Ghi nhanh",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (state.cloudSynced) "Đồng bộ đám mây" else "Lưu trên máy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (editingGrowth == null) {
                val columns = if (orderedOptions.size <= 6) 3 else 4
                orderedOptions.chunked(columns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            val active = selectedKind == item
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedKind = item },
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = if (active) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (selectedKind) {
                        QuickLogKind.MILK_BOTTLE -> {
                            Text("Lượng sữa bé bú (ml)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("60", "90", "120", "150", "180")) { preset ->
                                    FilterChip(selected = primaryInput == preset, onClick = { primaryInput = preset }, label = { Text("$preset ml") })
                                }
                            }
                            OutlinedTextField(
                                value = primaryInput,
                                onValueChange = { primaryInput = it.filter(Char::isDigit) },
                                label = { Text("Số ml") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        QuickLogKind.MILK_BREAST -> {
                            Text("Thời gian bú mẹ (phút)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("10", "15", "20", "30")) { preset ->
                                    FilterChip(selected = primaryInput == preset, onClick = { primaryInput = preset }, label = { Text("$preset phút") })
                                }
                            }
                            OutlinedTextField(
                                value = primaryInput,
                                onValueChange = { primaryInput = it.filter(Char::isDigit) },
                                label = { Text("Số phút") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        QuickLogKind.SLEEP -> {
                            Text("Thời lượng giấc ngủ (phút)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("30", "60", "90", "120", "180")) { preset ->
                                    FilterChip(selected = primaryInput == preset, onClick = { primaryInput = preset }, label = { Text("$preset p") })
                                }
                            }
                            OutlinedTextField(
                                value = primaryInput,
                                onValueChange = { primaryInput = it.filter(Char::isDigit) },
                                label = { Text("Tổng thời gian ngủ (phút)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        QuickLogKind.DIAPER -> {
                            Text("Ghi nhận lần thay tã", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("Tã ướt", "Phân vàng sệt", "Thay đêm")) { tag ->
                                    FilterChip(selected = notesInput == tag, onClick = { notesInput = tag }, label = { Text(tag) })
                                }
                            }
                        }

                        QuickLogKind.BABY_GROWTH -> {
                            val previewExactAge = remember(dateInput, state.profile.babyInfo.dob) {
                                PregnancyCalculator.computeExactAgeMonths(state.profile.babyInfo.dob, dateInput) ?: 0.0
                            }
                            val heightFieldLabel = if (previewExactAge >= 24.0) "Chiều cao đứng (cm)" else "Chiều dài nằm (cm)"
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(value = primaryInput, onValueChange = { primaryInput = it }, label = { Text("Cân nặng (kg)") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = secondaryInput, onValueChange = { secondaryInput = it }, label = { Text(heightFieldLabel) }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(value = dateInput, onValueChange = { dateInput = it }, label = { Text("Ngày đo (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                            val previewWeight = primaryInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                            val previewHeight = secondaryInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                            val previewEntry = GrowthEntry(
                                id = "preview",
                                gender = state.profile.babyInfo.gender,
                                weight = previewWeight,
                                height = previewHeight,
                                measuredDate = dateInput
                            )
                            val assessment = remember(
                                previewWeight,
                                previewHeight,
                                dateInput,
                                state.profile.babyInfo,
                                state.whoTables,
                                state.growthStandard
                            ) {
                                PregnancyCalculator.evaluateBabyGrowth(
                                    entry = previewEntry,
                                    baby = state.profile.babyInfo,
                                    tables = state.whoTables,
                                    standardMode = state.growthStandard
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "${assessment.ageLabel} · ${state.growthStandard.shortLabel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    assessment.weightBand?.let { wb ->
                                        WhoThreeZoneBandStrip(
                                            title = "Cân nặng",
                                            unit = "kg",
                                            measuredValue = previewWeight.takeIf { it > 0.0 },
                                            band = wb,
                                            analysis = assessment.weightAnalysis
                                        )
                                    }
                                    assessment.heightBand?.let { hb ->
                                        WhoThreeZoneBandStrip(
                                            title = if (assessment.isStandingMeasurement) "Chiều cao đứng" else "Chiều dài nằm",
                                            unit = "cm",
                                            measuredValue = previewHeight.takeIf { it > 0.0 },
                                            band = hb,
                                            analysis = assessment.lengthAnalysis
                                        )
                                    }
                                    assessment.proportionAnalysis?.let { pa ->
                                        Text(
                                            text = "${assessment.proportionKindLabel}: ${pa.shortBadge} — ${pa.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(pa.colorHex)
                                        )
                                    }
                                    if (assessment.missingDobWarning) {
                                        Text(
                                            text = "Chưa có ngày sinh bé trong Cài đặt nên đang tạm tính theo mốc sơ sinh.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        QuickLogKind.BP -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(value = primaryInput, onValueChange = { primaryInput = it.filter(Char::isDigit) }, label = { Text("Tâm thu (mmHg)") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = secondaryInput, onValueChange = { secondaryInput = it.filter(Char::isDigit) }, label = { Text("Tâm trương (mmHg)") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                        }

                        QuickLogKind.BS -> {
                            OutlinedTextField(value = primaryInput, onValueChange = { primaryInput = it }, label = { Text("Đường huyết (mmol/L hoặc mg/dL)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }

                        QuickLogKind.MOTHER_WEIGHT -> {
                            OutlinedTextField(value = primaryInput, onValueChange = { primaryInput = it }, label = { Text("Cân nặng mẹ (kg)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = dateInput, onValueChange = { dateInput = it }, label = { Text("Ngày cân (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }

                        QuickLogKind.MEAL -> {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("sang" to "Sáng", "trua" to "Trưa", "chieu" to "Chiều", "toi" to "Tối", "phu" to "Phụ")) { (key, label) ->
                                    FilterChip(selected = secondaryInput == key, onClick = { secondaryInput = key }, label = { Text(label) })
                                }
                            }
                            OutlinedTextField(value = primaryInput, onValueChange = { primaryInput = it }, label = { Text("Món mẹ vừa ăn") }, modifier = Modifier.fillMaxWidth())
                        }

                        QuickLogKind.FINANCE -> {
                            OutlinedTextField(value = primaryInput, onValueChange = { primaryInput = it.filter(Char::isDigit) }, label = { Text("Số tiền (VNĐ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                    }

                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text(if (selectedKind == QuickLogKind.MEAL) "Năng lượng (kcal, tùy chọn)" else "Ghi chú (tùy chọn)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    when (selectedKind) {
                        QuickLogKind.MILK_BOTTLE -> onAddBabyJournal("milk_bottle", primaryInput.toIntOrNull() ?: latestBottleMl, 0, notesInput)
                        QuickLogKind.MILK_BREAST -> onAddBabyJournal("milk_breast", 0, primaryInput.toIntOrNull() ?: 15, notesInput)
                        QuickLogKind.SLEEP -> onAddBabyJournal("sleep", 0, primaryInput.toIntOrNull() ?: 60, notesInput)
                        QuickLogKind.DIAPER -> onAddBabyJournal("diaper", 0, 0, notesInput)
                        QuickLogKind.BABY_GROWTH -> {
                            val w = primaryInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                            val h = secondaryInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                            if (w > 0 || h > 0) onSaveBabyGrowth(w, h, dateInput, notesInput, editingGrowth?.id)
                        }
                        QuickLogKind.BP -> onAddBp(primaryInput.toIntOrNull() ?: 115, secondaryInput.toIntOrNull() ?: 75, notesInput)
                        QuickLogKind.BS -> {
                            val g = primaryInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                            if (g > 0) onAddBs(g, notesInput)
                        }
                        QuickLogKind.MOTHER_WEIGHT -> {
                            val kg = primaryInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                            if (kg > 0) onAddMotherWeight(kg, dateInput, notesInput)
                        }
                        QuickLogKind.MEAL -> {
                            if (primaryInput.isNotBlank()) {
                                onAddMeal(secondaryInput.ifBlank { "sang" }, primaryInput, notesInput.filter(Char::isDigit).toIntOrNull() ?: 0)
                            }
                        }
                        QuickLogKind.FINANCE -> {
                            val amt = primaryInput.toLongOrNull() ?: 0L
                            if (amt > 0L) onAddFinance("shopping", amt, notesInput.ifBlank { "Mua sắm mẹ & bé" })
                        }
                    }
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Text(if (editingGrowth != null) "Cập nhật" else "Lưu", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        }
    }
}
