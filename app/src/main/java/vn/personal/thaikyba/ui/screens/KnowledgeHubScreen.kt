package vn.personal.thaikyba.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.PlayArrow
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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import vn.personal.thaikyba.R
import vn.personal.thaikyba.data.AlbumVideo
import vn.personal.thaikyba.data.BabyMilestoneData
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.data.NewbornCareGuide
import vn.personal.thaikyba.data.PediatricDiseaseItem
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.data.ThaiGiaoStory
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import vn.personal.thaikyba.ui.theme.ScreenWidthTier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowledgeHubScreen(
    state: ThaiKyUiState,
    widthTier: ScreenWidthTier,
    onSelectTab: (Int) -> Unit,
    onSelectGuideWeek: (Int) -> Unit,
    onOpenQuickLog: (QuickLogKind, GrowthEntry?) -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    val context = LocalContext.current
    val isPostpartum = state.profile.appMode == "postpartum"
    val isTablet = widthTier >= ScreenWidthTier.TABLET
    var searchQuery by remember { mutableStateOf("") }
    var activeStoryDialog by remember { mutableStateOf<ThaiGiaoStory?>(null) }
    var activeNewbornDialog by remember { mutableStateOf<NewbornCareGuide?>(null) }
    var activeDiseaseDialog by remember { mutableStateOf<PediatricDiseaseItem?>(null) }
    var activeVideo by remember { mutableStateOf<AlbumVideo?>(null) }
    var previewIllustration by remember { mutableStateOf<Pair<Int, String>?>(null) }

    val openUrl: (String) -> Unit = { url ->
        if (url.isNotBlank()) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        }
    }
    val playVideo: (String, String, String) -> Unit = { title, url, sourceLabel ->
        val ytId = PregnancyCalculator.extractYouTubeId(url) ?: ""
        activeVideo = AlbumVideo(
            id = "edu_${ytId.ifBlank { title.hashCode() }}",
            title = title,
            youtubeId = ytId,
            url = url,
            dateLabel = sourceLabel.ifBlank { "Video hướng dẫn" }
        )
    }

    val tabTitles = if (isPostpartum) {
        listOf("Chăm bé & Thao tác", "Mốc 0–24 tháng", "Bệnh thường gặp", "Dinh dưỡng & Lợi sữa", "Cảnh báo & Kiêng kỵ")
    } else {
        listOf("42 Tuần thai", "Dinh dưỡng & Ăn", "Kiêng kỵ & Cảnh báo", "Thai giáo", "Chăm bé & Bệnh trẻ")
    }

    val pagerState = rememberPagerState(initialPage = state.knowledgeTab.coerceIn(0, 4)) { 5 }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.knowledgeTab) {
        val target = state.knowledgeTab.coerceIn(0, 4)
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
        state.stories,
        state.pediatricDiseases
    ) {
        PregnancyCalculator.searchKnowledge(
            query = searchQuery,
            weeks = state.weeks,
            foods = state.foods,
            precautions = state.precautions,
            babyMilestones = state.babyMilestones,
            vaccines = state.vaccines,
            newbornGuides = state.newbornGuides,
            stories = state.stories,
            pediatricDiseases = state.pediatricDiseases
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Material 3 Global Search Pill
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 760.dp)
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
                                text = "Tìm tuần thai, ăn uống, chăm bé...",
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
        }

        if (searchQuery.isNotBlank()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 960.dp).fillMaxSize(),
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
                                    "disease" -> {
                                        val match = state.pediatricDiseases.firstOrNull { "dis_${it.id}" == res.id }
                                        if (match != null) activeDiseaseDialog = match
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
                                        scope.launch { pagerState.animateScrollToPage(if (isPostpartum) 3 else 1) }
                                        searchQuery = ""
                                    }
                                    "precaution" -> {
                                        scope.launch { pagerState.animateScrollToPage(if (isPostpartum) 4 else 2) }
                                        searchQuery = ""
                                    }
                                    "milestone" -> {
                                        scope.launch { pagerState.animateScrollToPage(if (isPostpartum) 1 else 4) }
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
            }
        } else {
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
                                0 -> Weeks42Pane(state, onSelectGuideWeek)
                                1 -> FlattenedNutritionPane(state, isTablet, onOpenQuickLog, onDeleteMeal)
                                2 -> PrecautionsAndAlertsPane(state, isPostpartum = false, isTablet = isTablet)
                                3 -> ThaiGiaoPane(state, isTablet, onOpenStory = { activeStoryDialog = it })
                                else -> ExpectantBabyPrepPane(
                                    state = state,
                                    isTablet = isTablet,
                                    onPreviewImage = { resId, cap -> previewIllustration = resId to cap },
                                    onOpenSource = openUrl,
                                    onPlayVideo = playVideo
                                )
                            }
                        } else {
                            when (page) {
                                0 -> NewbornMotherCarePane(
                                    state = state,
                                    isTablet = isTablet,
                                    onPreviewImage = { resId, cap -> previewIllustration = resId to cap },
                                    onOpenSource = openUrl,
                                    onPlayVideo = playVideo
                                )
                                1 -> BabyMilestones0To24Pane(
                                    state = state,
                                    isTablet = isTablet,
                                    onPreviewImage = { resId, cap -> previewIllustration = resId to cap },
                                    onOpenSource = openUrl,
                                    onPlayVideo = playVideo
                                )
                                2 -> PediatricDiseasesPane(
                                    state = state,
                                    isTablet = isTablet,
                                    onPreviewImage = { resId, cap -> previewIllustration = resId to cap },
                                    onOpenSource = openUrl,
                                    onPlayVideo = playVideo
                                )
                                3 -> FlattenedNutritionPane(state, isTablet, onOpenQuickLog, onDeleteMeal)
                                else -> PrecautionsAndAlertsPane(state, isPostpartum = true, isTablet = isTablet)
                            }
                        }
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
                    resolveIllustrationRes(nb.illustrationKey)?.let { resId ->
                        item {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = nb.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White)
                                    .clickable { previewIllustration = resId to nb.title },
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    item {
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(nb.badge, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    item { Text(nb.summary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold) }
                    if (nb.actionSteps.isNotEmpty()) {
                        item { Text("Thao tác thực hiện:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
                        items(nb.actionSteps) { st -> Text(st, style = MaterialTheme.typography.bodySmall) }
                    }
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
                    item {
                        SourceAndVideoActions(
                            sourceName = nb.sourceName,
                            sourceUrl = nb.sourceUrl,
                            youtubeTitle = nb.youtubeTitle,
                            youtubeUrl = nb.youtubeUrl,
                            onOpenSource = openUrl,
                            onPlayVideo = { t, u -> playVideo(t, u, nb.sourceName) }
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { activeNewbornDialog = null }) { Text("Đóng") } }
        )
    }

    val dis = activeDiseaseDialog
    if (dis != null) {
        AlertDialog(
            onDismissRequest = { activeDiseaseDialog = null },
            title = { Text(dis.name) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    resolveIllustrationRes(dis.illustrationKey)?.let { resId ->
                        item {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = dis.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White)
                                    .clickable { previewIllustration = resId to dis.name },
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                    item {
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                            Text("${dis.badge} · ${dis.ageRisk}", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    item { Text(dis.summary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold) }
                    if (dis.symptoms.isNotEmpty()) {
                        item { Text("Triệu chứng nhận biết:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
                        items(dis.symptoms) { s -> Text("• $s", style = MaterialTheme.typography.bodySmall) }
                    }
                    if (dis.homeCareSteps.isNotEmpty()) {
                        item { Text("Cách xử lý tại nhà:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
                        items(dis.homeCareSteps) { h -> Text("• $h", style = MaterialTheme.typography.bodySmall) }
                    }
                    if (dis.avoidActions.isNotEmpty()) {
                        item { Text("Điều tuyệt đối tránh:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary) }
                        items(dis.avoidActions) { a -> Text("• $a", style = MaterialTheme.typography.bodySmall) }
                    }
                    if (dis.redFlags.isNotEmpty()) {
                        item {
                            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.errorContainer) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Dấu hiệu nguy hiểm — Đi viện ngay:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                                    dis.redFlags.forEach { w -> Text("• $w", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer) }
                                }
                            }
                        }
                    }
                    item {
                        SourceAndVideoActions(
                            sourceName = dis.sourceName,
                            sourceUrl = dis.sourceUrl,
                            youtubeTitle = dis.youtubeTitle,
                            youtubeUrl = dis.youtubeUrl,
                            onOpenSource = openUrl,
                            onPlayVideo = { t, u -> playVideo(t, u, dis.sourceName) }
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { activeDiseaseDialog = null }) { Text("Đóng") } }
        )
    }

    val vid = activeVideo
    if (vid != null) {
        InAppVideoPlayerDialog(
            video = vid,
            onDismiss = { activeVideo = null },
            onOpenExternal = { openUrl(vid.url) }
        )
    }

    val prevImg = previewIllustration
    if (prevImg != null) {
        Dialog(
            onDismissRequest = { previewIllustration = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { previewIllustration = null }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = prevImg.first),
                        contentDescription = prevImg.second,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White),
                        contentScale = ContentScale.Fit
                    )
                    Text(prevImg.second, style = MaterialTheme.typography.titleSmall, color = Color.White)
                    Text("Chạm vào màn hình để đóng", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@DrawableRes
private fun resolveIllustrationRes(key: String): Int? = when (key) {
    "baby_m0_newborn" -> R.drawable.ill_baby_m0_newborn
    "baby_m1_swaddle" -> R.drawable.ill_baby_m1_swaddle
    "baby_m2_smile_rattle" -> R.drawable.ill_baby_m2_smile_rattle
    "baby_m3_hands" -> R.drawable.ill_baby_m3_hands
    "baby_m4_tummy" -> R.drawable.ill_baby_m4_tummy
    "baby_m5_playmat" -> R.drawable.ill_baby_m5_playmat
    "baby_m6_7_sit" -> R.drawable.ill_baby_m6_7_sit
    "baby_m8_9_crawl" -> R.drawable.ill_baby_m8_9_crawl
    "baby_m10_11_teeth" -> R.drawable.ill_baby_m10_11_teeth
    "baby_m12_steps" -> R.drawable.ill_baby_m12_steps
    "baby_m18_toddler" -> R.drawable.ill_baby_m18_toddler
    "baby_m24_play" -> R.drawable.ill_baby_m24_play
    "care_latch_diagram" -> R.drawable.ill_care_latch_diagram
    "care_breastfeeding" -> R.drawable.ill_care_breastfeeding
    "care_burp_shoulder" -> R.drawable.ill_care_burp_shoulder
    "care_burp_lap" -> R.drawable.ill_care_burp_lap
    "care_umbilical_diaper" -> R.drawable.ill_care_umbilical_diaper
    "care_bath" -> R.drawable.ill_care_bath
    "care_tummy_time" -> R.drawable.ill_care_tummy_time
    "care_safe_sleep" -> R.drawable.ill_care_safe_sleep
    "care_cpr_chest" -> R.drawable.ill_care_cpr_chest
    "care_cpr_airway" -> R.drawable.ill_care_cpr_airway
    "dis_jaundice_zones" -> R.drawable.ill_dis_jaundice_zones
    "dis_jaundice_photo" -> R.drawable.ill_dis_jaundice_photo
    "dis_bronchiolitis" -> R.drawable.ill_dis_bronchiolitis
    "dis_pneumonia_airway" -> R.drawable.ill_dis_pneumonia_airway
    "dis_fever_thermometer" -> R.drawable.ill_dis_fever_thermometer
    "dis_gerd_reflux" -> R.drawable.ill_dis_gerd_reflux
    "dis_gi_diarrhea" -> R.drawable.ill_dis_gi_diarrhea
    "dis_colon_constipation" -> R.drawable.ill_dis_colon_constipation
    "dis_hfmd" -> R.drawable.ill_dis_hfmd
    "dis_eczema" -> R.drawable.ill_dis_eczema
    "dis_otitis_media" -> R.drawable.ill_dis_otitis_media
    "dis_nasal_rhinitis" -> R.drawable.ill_dis_nasal_rhinitis
    "dis_tooth_oral" -> R.drawable.ill_dis_tooth_oral
    else -> null
}

@Composable
private fun IllustrationPairStrip(
    primaryKey: String,
    secondaryKey: String = "",
    caption: String,
    onPreviewImage: (Int, String) -> Unit
) {
    val pRes = remember(primaryKey) { resolveIllustrationRes(primaryKey) }
    val sRes = remember(secondaryKey) { resolveIllustrationRes(secondaryKey) }
    if (pRes == null && sRes == null) return

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        pRes?.let { res ->
            Image(
                painter = painterResource(id = res),
                contentDescription = caption,
                modifier = Modifier
                    .weight(1f)
                    .height(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .clickable { onPreviewImage(res, caption) },
                contentScale = ContentScale.Crop
            )
        }
        sRes?.let { res ->
            Image(
                painter = painterResource(id = res),
                contentDescription = caption,
                modifier = Modifier
                    .weight(1f)
                    .height(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .clickable { onPreviewImage(res, caption) },
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun SourceAndVideoActions(
    sourceName: String,
    sourceUrl: String,
    youtubeTitle: String,
    youtubeUrl: String,
    onOpenSource: (String) -> Unit,
    onPlayVideo: (String, String) -> Unit
) {
    if (sourceName.isBlank() && youtubeUrl.isBlank()) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (sourceName.isNotBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = sourceUrl.isNotBlank()) { onOpenSource(sourceUrl) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Nguồn: $sourceName",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (sourceUrl.isNotBlank()) {
                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = "Mở nguồn", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        if (youtubeUrl.isNotBlank()) {
            FilledTonalButton(
                onClick = { onPlayVideo(youtubeTitle.ifBlank { "Video hướng dẫn" }, youtubeUrl) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = youtubeTitle.ifBlank { "Xem video YouTube" },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ExpectantBabyPrepPane(
    state: ThaiKyUiState,
    isTablet: Boolean,
    onPreviewImage: (Int, String) -> Unit,
    onOpenSource: (String) -> Unit,
    onPlayVideo: (String, String, String) -> Unit
) {
    var subMode by remember { mutableIntStateOf(0) } // 0 = Thao tác, 1 = Bệnh trẻ em, 2 = Mốc 0-24m
    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            SegmentedButton(selected = subMode == 0, onClick = { subMode = 0 }, shape = SegmentedButtonDefaults.itemShape(0, 3)) {
                Text("Thao tác (${state.newbornGuides.size})", maxLines = 1)
            }
            SegmentedButton(selected = subMode == 1, onClick = { subMode = 1 }, shape = SegmentedButtonDefaults.itemShape(1, 3)) {
                Text("Bệnh trẻ (${state.pediatricDiseases.size})", maxLines = 1)
            }
            SegmentedButton(selected = subMode == 2, onClick = { subMode = 2 }, shape = SegmentedButtonDefaults.itemShape(2, 3)) {
                Text("0–24 tháng", maxLines = 1)
            }
        }
        when (subMode) {
            0 -> NewbornMotherCarePane(state, isTablet, onPreviewImage, onOpenSource, onPlayVideo)
            1 -> PediatricDiseasesPane(state, isTablet, onPreviewImage, onOpenSource, onPlayVideo)
            else -> BabyMilestones0To24Pane(state, isTablet, onPreviewImage, onOpenSource, onPlayVideo)
        }
    }
}

@Composable
private fun NewbornMotherCarePane(
    state: ThaiKyUiState,
    isTablet: Boolean,
    onPreviewImage: (Int, String) -> Unit,
    onOpenSource: (String) -> Unit,
    onPlayVideo: (String, String, String) -> Unit
) {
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
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (babyAge != null) "GỢI Ý ĐÚNG TUỔI BÉ (${babyAge.totalDays} NGÀY TUỔI)" else "GỢI Ý QUAN TRỌNG CHO MẸ & BÉ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IllustrationPairStrip(
                            primaryKey = pinnedGuide.illustrationKey,
                            secondaryKey = pinnedGuide.secondaryIllustrationKey,
                            caption = pinnedGuide.title,
                            onPreviewImage = onPreviewImage
                        )
                        Text(pinnedGuide.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        pinnedGuide.keyPoints.take(3).forEach { pt ->
                            Text("• $pt", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f))
                        }
                        SourceAndVideoActions(
                            sourceName = pinnedGuide.sourceName,
                            sourceUrl = pinnedGuide.sourceUrl,
                            youtubeTitle = pinnedGuide.youtubeTitle,
                            youtubeUrl = pinnedGuide.youtubeUrl,
                            onOpenSource = onOpenSource,
                            onPlayVideo = { t, u -> onPlayVideo(t, u, pinnedGuide.sourceName) }
                        )
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val cats = listOf("all" to "Tất cả (${state.newbornGuides.size})", "feeding" to "Sữa & Bú", "hygiene" to "Rốn & Tắm", "safety" to "Sơ cứu & SIDS", "mother" to "Mẹ sau sinh")
                items(cats) { (key, label) ->
                    FilterChip(selected = catFilter == key, onClick = { catFilter = key }, label = { Text(label) })
                }
            }
        }
        if (!isTablet) {
            items(filtered, key = { it.id }) { guide ->
                NewbornGuideExpandableCard(guide, onPreviewImage, onOpenSource, onPlayVideo)
            }
        } else {
            items(filtered.chunked(2), key = { "ngrow_${it.first().id}" }) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { guide ->
                        Box(modifier = Modifier.weight(1f)) {
                            NewbornGuideExpandableCard(guide, onPreviewImage, onOpenSource, onPlayVideo)
                        }
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun NewbornGuideExpandableCard(
    guide: NewbornCareGuide,
    onPreviewImage: (Int, String) -> Unit,
    onOpenSource: (String) -> Unit,
    onPlayVideo: (String, String, String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val thumbRes = remember(guide.illustrationKey) { resolveIllustrationRes(guide.illustrationKey) }
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable { expanded = !expanded },
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(16.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (thumbRes != null) {
                    Image(
                        painter = painterResource(id = thumbRes),
                        contentDescription = guide.title,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .clickable { onPreviewImage(thumbRes, guide.title) },
                        contentScale = ContentScale.Crop
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(guide.badge, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    Text(guide.title, style = MaterialTheme.typography.titleMedium)
                    Text(guide.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = if (expanded) 10 else 2, overflow = TextOverflow.Ellipsis)
                }
                Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null)
            }

            if (expanded) {
                IllustrationPairStrip(
                    primaryKey = guide.illustrationKey,
                    secondaryKey = guide.secondaryIllustrationKey,
                    caption = guide.title,
                    onPreviewImage = onPreviewImage
                )
                if (guide.actionSteps.isNotEmpty()) {
                    Text("Các bước thực hiện:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    guide.actionSteps.forEach { step -> Text(step, style = MaterialTheme.typography.bodyMedium) }
                }
                guide.keyPoints.forEach { pt -> Text("• $pt", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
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
                SourceAndVideoActions(
                    sourceName = guide.sourceName,
                    sourceUrl = guide.sourceUrl,
                    youtubeTitle = guide.youtubeTitle,
                    youtubeUrl = guide.youtubeUrl,
                    onOpenSource = onOpenSource,
                    onPlayVideo = { t, u -> onPlayVideo(t, u, guide.sourceName) }
                )
            }
        }
    }
}

@Composable
private fun PediatricDiseasesPane(
    state: ThaiKyUiState,
    isTablet: Boolean,
    onPreviewImage: (Int, String) -> Unit,
    onOpenSource: (String) -> Unit,
    onPlayVideo: (String, String, String) -> Unit
) {
    var catFilter by remember { mutableStateOf("all") }
    val filtered = remember(state.pediatricDiseases, catFilter) {
        if (catFilter == "all") state.pediatricDiseases else state.pediatricDiseases.filter { it.category == catFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val cats = listOf(
                    "all" to "Tất cả (${state.pediatricDiseases.size})",
                    "respiratory_fever" to "Hô hấp & Sốt",
                    "digestive" to "Tiêu hóa",
                    "skin_oral" to "Da & Miệng"
                )
                items(cats) { (key, label) ->
                    FilterChip(selected = catFilter == key, onClick = { catFilter = key }, label = { Text(label) })
                }
            }
        }
        if (!isTablet) {
            items(filtered, key = { it.id }) { disease ->
                PediatricDiseaseCard(disease, onPreviewImage, onOpenSource, onPlayVideo)
            }
        } else {
            items(filtered.chunked(2), key = { "disrow_${it.first().id}" }) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { disease ->
                        Box(modifier = Modifier.weight(1f)) {
                            PediatricDiseaseCard(disease, onPreviewImage, onOpenSource, onPlayVideo)
                        }
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PediatricDiseaseCard(
    disease: PediatricDiseaseItem,
    onPreviewImage: (Int, String) -> Unit,
    onOpenSource: (String) -> Unit,
    onPlayVideo: (String, String, String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val thumbRes = remember(disease.illustrationKey) { resolveIllustrationRes(disease.illustrationKey) }
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable { expanded = !expanded },
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(16.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (thumbRes != null) {
                    Image(
                        painter = painterResource(id = thumbRes),
                        contentDescription = disease.name,
                        modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .clickable { onPreviewImage(thumbRes, disease.name) },
                        contentScale = ContentScale.Crop
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.tertiaryContainer) {
                        Text(disease.badge, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                    Text(disease.name, style = MaterialTheme.typography.titleMedium)
                    Text(disease.ageRisk, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(disease.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = if (expanded) 10 else 2, overflow = TextOverflow.Ellipsis)
                }
                Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null)
            }

            if (expanded) {
                IllustrationPairStrip(
                    primaryKey = disease.illustrationKey,
                    secondaryKey = disease.secondaryIllustrationKey,
                    caption = disease.name,
                    onPreviewImage = onPreviewImage
                )
                if (disease.symptoms.isNotEmpty()) {
                    Text("Nhận biết:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    disease.symptoms.forEach { s -> Text("• $s", style = MaterialTheme.typography.bodySmall) }
                }
                if (disease.homeCareSteps.isNotEmpty()) {
                    Text("Xử lý tại nhà:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    disease.homeCareSteps.forEach { step -> Text("• $step", style = MaterialTheme.typography.bodyMedium) }
                }
                if (disease.avoidActions.isNotEmpty()) {
                    Text("Tuyệt đối tránh:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                    disease.avoidActions.forEach { a -> Text("• $a", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                if (disease.redFlags.isNotEmpty()) {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.errorContainer) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Dấu hiệu nguy hiểm — Đi cấp cứu ngay:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                            disease.redFlags.forEach { rf -> Text("• $rf", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer) }
                        }
                    }
                }
                SourceAndVideoActions(
                    sourceName = disease.sourceName,
                    sourceUrl = disease.sourceUrl,
                    youtubeTitle = disease.youtubeTitle,
                    youtubeUrl = disease.youtubeUrl,
                    onOpenSource = onOpenSource,
                    onPlayVideo = { t, u -> onPlayVideo(t, u, disease.sourceName) }
                )
            }
        }
    }
}

@Composable
private fun BabyMilestones0To24Pane(
    state: ThaiKyUiState,
    isTablet: Boolean,
    onPreviewImage: (Int, String) -> Unit,
    onOpenSource: (String) -> Unit,
    onPlayVideo: (String, String, String) -> Unit
) {
    var bandFilter by remember { mutableStateOf("all") }
    val filtered = remember(state.babyMilestones, bandFilter) {
        when (bandFilter) {
            "0_3" -> state.babyMilestones.filter { it.month in 0..3 }
            "4_6" -> state.babyMilestones.filter { it.month in 4..6 }
            "7_12" -> state.babyMilestones.filter { it.month in 7..12 }
            "18_24" -> state.babyMilestones.filter { it.month > 12 }
            else -> state.babyMilestones
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val bands = listOf("all" to "Tất cả", "0_3" to "0–3 tháng", "4_6" to "4–6 tháng", "7_12" to "7–12 tháng", "18_24" to "18–24 tháng")
                items(bands) { (k, lbl) ->
                    FilterChip(selected = bandFilter == k, onClick = { bandFilter = k }, label = { Text(lbl) })
                }
            }
        }
        if (!isTablet) {
            items(filtered, key = { it.month }) { m ->
                BabyMilestoneCard(m, onPreviewImage, onOpenSource, onPlayVideo)
            }
        } else {
            items(filtered.chunked(2), key = { "bm_${it.first().month}" }) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { m ->
                        Box(modifier = Modifier.weight(1f)) {
                            BabyMilestoneCard(m, onPreviewImage, onOpenSource, onPlayVideo)
                        }
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BabyMilestoneCard(
    m: BabyMilestoneData,
    onPreviewImage: (Int, String) -> Unit,
    onOpenSource: (String) -> Unit,
    onPlayVideo: (String, String, String) -> Unit
) {
    val imgRes = remember(m.illustrationKey) { resolveIllustrationRes(m.illustrationKey) }
    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (imgRes != null) {
                    Image(
                        painter = painterResource(id = imgRes),
                        contentDescription = m.title,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onPreviewImage(imgRes, m.title) },
                        contentScale = ContentScale.Crop
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(m.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(m.headline, style = MaterialTheme.typography.titleSmall)
                }
            }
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
            if (m.careTips.isNotEmpty()) {
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f)) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Kiến thức chăm bé tháng này:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        m.careTips.forEach { tip ->
                            Text("• $tip", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            if (m.redFlags.isNotEmpty()) Text("Cảnh báo chậm mốc: ${m.redFlags.joinToString("; ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            SourceAndVideoActions(
                sourceName = m.sourceName,
                sourceUrl = m.sourceUrl,
                youtubeTitle = m.youtubeTitle,
                youtubeUrl = m.youtubeUrl,
                onOpenSource = onOpenSource,
                onPlayVideo = { t, u -> onPlayVideo(t, u, m.sourceName) }
            )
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
    isTablet: Boolean,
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

        if (!isTablet) {
            items(filteredFoods, key = { it.name }) { f ->
                val (bg, fg, lbl) = when (f.status) {
                    "safe" -> Triple(semantic.mintContainer, semantic.onMintContainer, "Nên ăn")
                    "limit" -> Triple(semantic.amberContainer, semantic.onAmberContainer, "Hạn chế")
                    else -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer, "Tránh")
                }
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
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
        } else {
            items(filteredFoods.chunked(2), key = { "fdrow_${it.first().name}" }) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { f ->
                        val (bg, fg, lbl) = when (f.status) {
                            "safe" -> Triple(semantic.mintContainer, semantic.onMintContainer, "Nên ăn")
                            "limit" -> Triple(semantic.amberContainer, semantic.onAmberContainer, "Hạn chế")
                            else -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer, "Tránh")
                        }
                        Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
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
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PrecautionsAndAlertsPane(state: ThaiKyUiState, isPostpartum: Boolean, isTablet: Boolean) {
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
        if (!isTablet) {
            items(state.precautions, key = { it.title }) { p ->
                Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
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
        } else {
            items(state.precautions.chunked(2), key = { "prow_${it.first().title}" }) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { p ->
                        Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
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
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ThaiGiaoPane(state: ThaiKyUiState, isTablet: Boolean, onOpenStory: (ThaiGiaoStory) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.story_cover),
                        contentDescription = "Thai giáo",
                        modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Text("Truyện kể Thai giáo (${state.stories.size})", style = MaterialTheme.typography.titleMedium)
                    Text("Đọc cho bé nghe mỗi tối.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (!isTablet) {
            items(state.stories, key = { it.id }) { s ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable { onOpenStory(s) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text(s.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(state.stories.chunked(2), key = { "strow_${it.first().id}" }) { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { s ->
                        Surface(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).clickable { onOpenStory(s) },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(s.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text(s.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
