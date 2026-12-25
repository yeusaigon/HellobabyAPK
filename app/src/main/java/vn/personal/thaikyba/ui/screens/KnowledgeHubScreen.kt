package vn.personal.thaikyba.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import vn.personal.thaikyba.R
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.data.NewbornCareGuide
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.data.ThaiGiaoStory
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.LocalSemanticColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowledgeHubScreen(
    state: ThaiKyUiState,
    onSelectTab: (Int) -> Unit,
    onSelectGuideWeek: (Int) -> Unit,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    val isPostpartum = state.profile.appMode == "postpartum"
    var searchQuery by remember { mutableStateOf("") }
    var activeStoryDialog by remember { mutableStateOf<ThaiGiaoStory?>(null) }
    var activeNewbornDialog by remember { mutableStateOf<NewbornCareGuide?>(null) }

    val tabTitles = if (isPostpartum) {
        listOf("Chăm bé & Hậu sản", "Mốc 0–24 tháng", "Dinh dưỡng & Lợi sữa", "Cảnh báo & Kiêng kỵ")
    } else {
        listOf("42 Tuần thai", "Dinh dưỡng & Ăn", "Kiêng kỵ & Cảnh báo", "Thai giáo")
    }

    val pagerState = rememberPagerState(initialPage = state.knowledgeTab.coerceIn(0, 3)) { 4 }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.knowledgeTab) {
        val target = state.knowledgeTab.coerceIn(0, 3)
        if (pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        if (state.knowledgeTab != pagerState.currentPage) {
            onSelectTab(pagerState.currentPage)
        }
    }

    val searchResults = remember(
        searchQuery,
        state.weeks,
        state.foods,
        state.precautions,
        state.babyMilestones,
        state.vaccines,
        state.newbornGuides,
        state.stories
    ) {
        PregnancyCalculator.searchKnowledge(
            query = searchQuery,
            weeks = state.weeks,
            foods = state.foods,
            precautions = state.precautions,
            babyMilestones = state.babyMilestones,
            vaccines = state.vaccines,
            newbornGuides = state.newbornGuides,
            stories = state.stories
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Material 3 Global Search Pill
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Tìm tuần thai, sữa mẹ, vàng da, món ăn, vắc-xin...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Xóa tìm kiếm",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable { searchQuery = "" }
                    )
                }
            }
        }

        if (searchQuery.isNotBlank()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Tìm thấy ${searchResults.size} kết quả",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(searchResults, key = { it.id }) { res ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                when (res.kind) {
                                    "week" -> {
                                        onSelectGuideWeek(res.payloadInt)
                                        if (!isPostpartum) scope.launch { pagerState.animateScrollToPage(0) }
                                        searchQuery = ""
                                    }
                                    "newborn" -> {
                                        val match = state.newbornGuides.firstOrNull { "nb_${it.id}" == res.id }
                                        if (match != null) activeNewbornDialog = match
                                    }
                                    "story" -> {
                                        val st = state.stories.firstOrNull { it.id == res.payloadInt }
                                        if (st != null) activeStoryDialog = st
                                    }
                                    "food" -> {
                                        scope.launch { pagerState.animateScrollToPage(if (isPostpartum) 2 else 1) }
                                        searchQuery = ""
                                    }
                                    "precaution" -> {
                                        scope.launch { pagerState.animateScrollToPage(if (isPostpartum) 3 else 2) }
                                        searchQuery = ""
                                    }
                                    "milestone" -> {
                                        if (isPostpartum) scope.launch { pagerState.animateScrollToPage(1) }
                                        searchQuery = ""
                                    }
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(res.title, style = MaterialTheme.typography.titleSmall)
                                Text(res.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                                Text(res.badge, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
            }
        } else {
            SecondaryScrollableTabRow(
                selectedTabIndex = pagerState.currentPage,
                edgePadding = 12.dp,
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
                if (!isPostpartum) {
                    when (page) {
                        0 -> Weeks42Pane(state, onSelectGuideWeek)
                        1 -> FlattenedNutritionPane(state, onOpenQuickLog, onDeleteMeal)
                        2 -> PrecautionsAndAlertsPane(state, isPostpartum = false)
                        else -> ThaiGiaoPane(state, onOpenStory = { activeStoryDialog = it })
                    }
                } else {
                    when (page) {
                        0 -> NewbornMotherCarePane(state)
                        1 -> BabyMilestones0To24Pane(state)
                        2 -> FlattenedNutritionPane(state, onOpenQuickLog, onDeleteMeal)
                        else -> PrecautionsAndAlertsPane(state, isPostpartum = true)
                    }
                }
            }
        }
    }

    val story = activeStoryDialog
    if (story != null) {
        AlertDialog(
            onDismissRequest = { activeStoryDialog = null },
            title = { Text(story.title) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Image(
                            painter = painterResource(id = R.drawable.story_cover),
                            contentDescription = story.title,
                            modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    item { Text(story.content, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp) }
                }
            },
            confirmButton = { TextButton(onClick = { activeStoryDialog = null }) { Text("Đóng") } }
        )
    }

    val nb = activeNewbornDialog
    if (nb != null) {
        AlertDialog(
            onDismissRequest = { activeNewbornDialog = null },
            title = { Text(nb.title) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(nb.badge, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    item { Text(nb.summary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold) }
                    items(nb.keyPoints) { pt -> Text("• $pt", style = MaterialTheme.typography.bodySmall) }
                    if (nb.warningSigns.isNotEmpty()) {
                        item {
                            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.errorContainer) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Cảnh báo cần đi khám:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                                    nb.warningSigns.forEach { w -> Text("• $w", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer) }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { activeNewbornDialog = null }) { Text("Đóng") } }
        )
    }
}

@Composable
private fun NewbornMotherCarePane(state: ThaiKyUiState) {
    var catFilter by remember { mutableStateOf("all") }
    val babyAge = remember(state.profile.babyInfo.dob) {
        PregnancyCalculator.computeBabyAgeDetails(state.profile.babyInfo.dob)
    }
    val pinnedId = remember(babyAge) { PregnancyCalculator.recommendedNewbornGuideId(babyAge) }
    val pinnedGuide = remember(state.newbornGuides, pinnedId) {
        state.newbornGuides.firstOrNull { it.id == pinnedId }
    }

    val filtered = remember(state.newbornGuides, catFilter, pinnedGuide) {
        val base = if (catFilter == "all") state.newbornGuides else state.newbornGuides.filter { it.category == catFilter }
        if (catFilter == "all" && pinnedGuide != null) base.filterNot { it.id == pinnedGuide.id } else base
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // PINNED AGE-APPROPRIATE GUIDE CARD
        if (pinnedGuide != null && catFilter == "all") {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (babyAge != null) "GỢI Ý ĐÚNG TUỔI BÉ (${babyAge.totalDays} NGÀY TUỔI)" else "GỢI Ý QUAN TRỌNG CHO MẸ & BÉ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(pinnedGuide.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        pinnedGuide.keyPoints.take(3).forEach { pt ->
                            Text("• $pt", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f))
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val cats = listOf("all" to "Tất cả (${state.newbornGuides.size})", "feeding" to "Sữa & Bú", "hygiene" to "Rốn & Tắm", "safety" to "Vàng da & SIDS", "mother" to "Mẹ sau sinh")
                items(cats) { (key, label) ->
                    FilterChip(selected = catFilter == key, onClick = { catFilter = key }, label = { Text(label) })
                }
            }
        }
        items(filtered, key = { it.id }) { guide ->
            NewbornGuideExpandableCard(guide)
        }
    }
}

@Composable
private fun NewbornGuideExpandableCard(guide: NewbornCareGuide) {
    var expanded by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable { expanded = !expanded },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(guide.badge, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    Text(guide.title, style = MaterialTheme.typography.titleMedium)
                    Text(guide.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null)
            }

            if (expanded) {
                guide.keyPoints.forEach { pt -> Text("• $pt", style = MaterialTheme.typography.bodyMedium) }
                if (guide.warningSigns.isNotEmpty()) {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.errorContainer) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Dấu hiệu cần đưa đi khám ngay:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                            guide.warningSigns.forEach { warn ->
                                Text("• $warn", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BabyMilestones0To24Pane(state: ThaiKyUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(state.babyMilestones, key = { it.month }) { m ->
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(m.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(m.headline, style = MaterialTheme.typography.titleSmall)
                    if (m.easyName.isNotBlank()) {
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                            Text(
                                text = "${m.easyName} · Thức ${m.easyWakeWindow} · ${m.easyNapCount}",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    if (m.feedingSleep.isNotBlank()) Text("Ăn & Ngủ: ${m.feedingSleep}", style = MaterialTheme.typography.bodySmall)
                    if (m.motorGross.isNotEmpty()) Text("Vận động thô: ${m.motorGross.joinToString("; ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (m.socialLanguage.isNotEmpty()) Text("Giao tiếp: ${m.socialLanguage.joinToString("; ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (m.redFlags.isNotEmpty()) Text("Cảnh báo chậm mốc: ${m.redFlags.joinToString("; ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun Weeks42Pane(state: ThaiKyUiState, onSelectWeek: (Int) -> Unit) {
    val weekRowState = rememberLazyListState()
    val selectedWeek = state.selectedGuideWeek
    val weekData = state.weeks.firstOrNull { it.week == selectedWeek } ?: state.weeks.firstOrNull()

    LaunchedEffect(selectedWeek) {
        weekRowState.animateScrollToItem((selectedWeek - 1).coerceAtLeast(0))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Cẩm nang 42 tuần", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (selectedWeek > 1) onSelectWeek(selectedWeek - 1) }, enabled = selectedWeek > 1) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "Trước")
                    }
                    Text("Tuần $selectedWeek", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    IconButton(onClick = { if (selectedWeek < 42) onSelectWeek(selectedWeek + 1) }, enabled = selectedWeek < 42) {
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "Sau")
                    }
                }
            }
        }
        item {
            LazyRow(state = weekRowState, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.weeks, key = { it.week }) { item ->
                    val isSelected = item.week == selectedWeek
                    Surface(
                        modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { onSelectWeek(item.week) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("T${item.week}", style = MaterialTheme.typography.labelMedium, color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                            Text(item.emoji, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
        if (weekData != null) {
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(weekData.emoji, fontSize = 42.sp)
                        Column {
                            Text("Tuần ${weekData.week} · ${weekData.size}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Ước tính: ${weekData.weight}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            }
            item { GuideTonalBlock("Sự phát triển của bé", weekData.baby) }
            item { GuideTonalBlock("Thay đổi của mẹ", weekData.mom) }
            item { GuideTonalBlock("Lời khuyên hữu ích", weekData.advice) }
            if (weekData.toDoList.isNotEmpty()) item { GuideTonalBlock("Việc cần làm tuần này", weekData.toDoList.joinToString("\n• ", prefix = "• ")) }
        }
    }
}

@Composable
private fun GuideTonalBlock(title: String, body: String) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun FlattenedNutritionPane(
    state: ThaiKyUiState,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    val semantic = LocalSemanticColors.current
    var showMealsHistory by remember { mutableStateOf(false) }
    var foodFilter by remember { mutableStateOf("all") }

    val filteredFoods = remember(state.foods, foodFilter) {
        PregnancyCalculator.filterFoods(state.foods, "", foodFilter)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Latest meal + direct + Ghi bữa (opens QuickLogBottomSheet) + toggle meal diary inline
        item {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("NHẬT KÝ BỮA ĂN (${state.nutritionMeals.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = state.latestMealContent ?: "Chưa ghi bữa ăn hôm nay",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        FilledTonalButton(onClick = { onOpenQuickLog(QuickLogKind.MEAL, null) }) {
                            Text("+ Ghi bữa")
                        }
                    }
                    if (state.nutritionMeals.isNotEmpty()) {
                        Text(
                            text = if (showMealsHistory) "Ẩn lịch sử bữa ăn" else "Xem ${state.nutritionMeals.size} bữa đã ghi",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { showMealsHistory = !showMealsHistory }
                        )
                    }
                }
            }
        }

        if (showMealsHistory) {
            items(state.nutritionMeals, key = { "meal_${it.id}" }) { meal ->
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${meal.type.uppercase()} · ${meal.calories} kcal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(meal.content, style = MaterialTheme.typography.titleSmall)
                            Text(meal.datetime.replace("T", " "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteMeal(meal.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Xóa")
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("all" to "Tất cả (${state.foods.size})", "safe" to "Nên ăn", "limit" to "Hạn chế", "avoid" to "Tránh")) { (k, lbl) ->
                    FilterChip(selected = foodFilter == k, onClick = { foodFilter = k }, label = { Text(lbl) })
                }
            }
        }

        items(filteredFoods, key = { it.name }) { f ->
            val (bg, fg, lbl) = when (f.status) {
                "safe" -> Triple(semantic.mintContainer, semantic.onMintContainer, "Nên ăn")
                "limit" -> Triple(semantic.amberContainer, semantic.onAmberContainer, "Hạn chế")
                else -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer, "Tránh")
            }
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(f.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(50), color = bg) {
                            Text("$lbl · ${f.calories} kcal", modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, color = fg)
                        }
                    }
                    Text(f.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun PrecautionsAndAlertsPane(state: ThaiKyUiState, isPostpartum: Boolean) {
    val alerts = if (isPostpartum) {
        listOf(
            "Bé sốt >= 38°C hoặc hạ nhiệt < 36.5°C" to "Trẻ sơ sinh dưới 2–3 tháng sốt >= 38°C là tình huống cấp cứu nhi khoa, cần đi khám ngay.",
            "Bé thở nhanh (>= 60 lần/phút), rút lõm ngực hoặc tím tái" to "Dấu hiệu suy hô hấp sơ sinh cần hỗ trợ y tế khẩn cấp.",
            "Vàng da sớm < 24h hoặc lan xuống lòng bàn tay, chân / phân bạc màu" to "Cảnh báo tăng Bilirubin nặng hoặc tắc mật bẩm sinh.",
            "Bé bỏ bú, li bì khó đánh thức hoặc nôn vọt liên tục" to "Nguy cơ nhiễm trùng huyết sơ sinh và mất nước.",
            "Mẹ sốt >= 38°C, sản dịch hôi hoặc thấm > 1 băng dày/giờ suốt 2 giờ" to "Nguy cơ nhiễm khuẩn hậu sản hoặc băng huyết sau sinh muộn.",
            "Mẹ đau đầu dữ dội, mờ mắt, huyết áp >= 140/90 hoặc sưng đau 1 bắp chân" to "Cảnh báo tiền sản giật sau sinh hoặc huyết khối tĩnh mạch sâu."
        )
    } else {
        listOf(
            "Ra máu âm đạo hoặc rỉ nước ối bất thường" to "Đi khám sản khoa ngay để loại trừ dọa sảy, nhau tiền đạo hoặc vỡ ối non.",
            "Huyết áp >= 140/90 mmHg, đau đầu dữ dội, hoa mắt" to "Dấu hiệu nguy cơ Tiền sản giật — cần liên hệ bác sĩ ngay.",
            "Thai máy yếu rõ rệt (< 4 lần/giờ)" to "Nằm nghiêng trái đếm lại thai máy; nếu vẫn yếu cần đo tim thai Monitor ngay.",
            "Đau bụng từng cơn đều đặn < 10 phút/cơn trước tuần 37" to "Dấu hiệu chuyển dạ sinh non cần nhập viện kịp thời."
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text("Cảnh báo đỏ cần đi khám ngay", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
            }
        }
        items(alerts) { (title, desc) ->
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.errorContainer) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Outlined.LocalHospital, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }
        item { Text("Kiêng kỵ: Dân gian vs Y khoa (${state.precautions.size})", style = MaterialTheme.typography.titleMedium) }
        items(state.precautions, key = { it.title }) { p ->
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(p.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Text(p.statusText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    if (p.folkBelief.isNotBlank()) Text("Dân gian: ${p.folkBelief}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (p.scienceExplain.isNotBlank()) Text("Y khoa: ${p.scienceExplain}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun ThaiGiaoPane(state: ThaiKyUiState, onOpenStory: (ThaiGiaoStory) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.story_cover),
                        contentDescription = "Thai giáo",
                        modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Text("Truyện kể Thai giáo (${state.stories.size})", style = MaterialTheme.typography.titleMedium)
                    Text("Đọc truyện giúp kích thích thính giác và gắn kết mẹ – bé mỗi tối.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        items(state.stories, key = { it.id }) { s ->
            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { onOpenStory(s) },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(s.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text(s.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
