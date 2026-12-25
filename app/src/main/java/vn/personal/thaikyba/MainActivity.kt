package vn.personal.thaikyba

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import vn.personal.thaikyba.data.AppThemeMode
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.ui.MainHub
import vn.personal.thaikyba.ui.ThaiKyViewModel
import vn.personal.thaikyba.ui.screens.FamilyHubScreen
import vn.personal.thaikyba.ui.screens.KnowledgeHubScreen
import vn.personal.thaikyba.ui.screens.QuickLogBottomSheet
import vn.personal.thaikyba.ui.screens.QuickLogKind
import vn.personal.thaikyba.ui.screens.SettingsScreen
import vn.personal.thaikyba.ui.screens.TodayScreen
import vn.personal.thaikyba.ui.screens.TrackingHubScreen
import vn.personal.thaikyba.ui.theme.HelloBabyTheme
import vn.personal.thaikyba.ui.theme.LocalSemanticColors
import vn.personal.thaikyba.ui.theme.ProfileAvatarOrLogo
import vn.personal.thaikyba.ui.theme.luminousHeroBrush

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HelloBabyNativeApp(activity = this)
        }
    }
}

private data class DrawerDestination(
    val hub: MainHub,
    val label: String,
    val subtitle: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private data class QuickLogRequest(
    val initialKind: QuickLogKind? = null,
    val editingGrowth: GrowthEntry? = null
)

@Composable
fun HelloBabyNativeApp(
    activity: ComponentActivity,
    vm: ThaiKyViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()
    val isPostpartum = state.profile.appMode == "postpartum"
    val isDark = when (state.themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    var quickLogRequest by remember { mutableStateOf<QuickLogRequest?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val appVersionLabel = remember(activity) {
        runCatching {
            val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
            "v${info.versionName ?: "2.2.0"} (build ${PackageInfoCompat.getLongVersionCode(info)})"
        }.getOrDefault("v2.2.0 (build 9)")
    }

    LaunchedEffect(isDark) {
        activity.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { isDark },
            navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { isDark }
        )
    }

    LaunchedEffect(state.snackbarEventId, state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        val res = snackbarHostState.showSnackbar(
            message = msg,
            actionLabel = if (state.lastCreatedJournalId != null) "Hoàn tác" else null,
            duration = SnackbarDuration.Short
        )
        if (res == SnackbarResult.ActionPerformed) {
            vm.undoLastJournalEntry()
        } else {
            vm.consumeSnackbar()
        }
    }

    BackHandler(enabled = drawerState.isOpen || state.activeHub != MainHub.TODAY) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            vm.navigateHub(MainHub.TODAY)
        }
    }

    val destinations = remember {
        listOf(
            DrawerDestination(MainHub.TODAY, "Hôm nay", "Tổng quan & ghi nhanh", Icons.Filled.Home, Icons.Outlined.Home),
            DrawerDestination(MainHub.TRACKING, "Theo dõi", "Sức khỏe, WHO & Nhật ký", Icons.Filled.Assessment, Icons.Outlined.Assessment),
            DrawerDestination(MainHub.KNOWLEDGE, "Cẩm nang", "42 tuần, Sơ sinh & Dinh dưỡng", Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
            DrawerDestination(MainHub.FAMILY, "Kỷ niệm & Gia đình", "Album Samsung, Video & Đồng bộ", Icons.Filled.FamilyRestroom, Icons.Outlined.FamilyRestroom),
            DrawerDestination(MainHub.SETTINGS, "Cài đặt & Hồ sơ", "2 Avatar, Y tế (CCCD) & Giao diện", Icons.Filled.Settings, Icons.Outlined.Settings)
        )
    }

    HelloBabyTheme(
        themeMode = state.themeMode,
        dynamicColor = state.dynamicColorEnabled,
        isPostpartum = isPostpartum
    ) {
        val semantic = LocalSemanticColors.current
        val activeAvatar = state.profile.activeAvatarBase64()
        val babyAge = PregnancyCalculator.computeBabyAgeDetails(state.profile.babyInfo.dob)

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(308.dp),
                    drawerContainerColor = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .navigationBarsPadding(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Brand Identity Drawer Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(luminousHeroBrush())
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                                border = BorderStroke(1.dp, semantic.heroBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ProfileAvatarOrLogo(
                                            avatarBase64 = activeAvatar,
                                            contentDescription = "Avatar chế độ hiện tại",
                                            modifier = Modifier.size(54.dp),
                                            ringBorder = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isPostpartum) state.profile.babyInfo.name else state.profile.motherName,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isPostpartum) {
                                                    babyAge?.ageDisplay ?: "Chế độ Nuôi con"
                                                } else {
                                                    "Tuần ${state.progress.currentWeek} · Dự sinh ${state.progress.dueDateFormatted}"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                        SegmentedButton(
                                            selected = !isPostpartum,
                                            onClick = { if (isPostpartum) vm.toggleMode() },
                                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                                        ) { Text("Thai kỳ") }
                                        SegmentedButton(
                                            selected = isPostpartum,
                                            onClick = { if (!isPostpartum) vm.toggleMode() },
                                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                                        ) { Text("Nuôi con") }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = semantic.hairlineBorder)

                        destinations.forEach { dest ->
                            val selected = state.activeHub == dest.hub
                            val hasUpdateDot = dest.hub == MainHub.SETTINGS && state.availableUpdate != null
                            NavigationDrawerItem(
                                selected = selected,
                                onClick = {
                                    vm.navigateHub(dest.hub)
                                    scope.launch { drawerState.close() }
                                },
                                icon = {
                                    BadgedBox(badge = { if (hasUpdateDot) Badge() }) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = null
                                        )
                                    }
                                },
                                label = {
                                    Column {
                                        Text(
                                            text = dest.label,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                        )
                                        Text(
                                            text = dest.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                badge = {
                                    if (hasUpdateDot) {
                                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.tertiary) {
                                            Text(
                                                "Mới",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onTertiary
                                            )
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))
                        HorizontalDivider(color = semantic.hairlineBorder)

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    vm.checkForUpdates(manual = true)
                                    vm.openSettings()
                                    scope.launch { drawerState.close() }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Outlined.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Hello Baby $appVersionLabel", style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        text = state.updateStatusMessage ?: "Nhấn để kiểm tra bản mới trên GitHub",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp
                val showFab = state.activeHub == MainHub.TODAY || state.activeHub == MainHub.TRACKING
                val activeDest = destinations.first { it.hub == state.activeHub }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier.navigationBarsPadding()
                        )
                    },
                    topBar = {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            tonalElevation = 0.dp
                        ) {
                            Column(modifier = Modifier.statusBarsPadding()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // 3-STRIPE HAMBURGER MENU BUTTON
                                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                        BadgedBox(badge = { if (state.availableUpdate != null) Badge() }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Menu,
                                                contentDescription = "Mở menu",
                                                tint = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    // DISTINCT HELLO BABY WORDMARK + SCREEN CONTEXT
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = buildAnnotatedString {
                                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                                                    append("Hello ")
                                                }
                                                withStyle(SpanStyle(color = semantic.goldAccent)) {
                                                    append("Baby")
                                                }
                                            },
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 19.sp,
                                            lineHeight = 22.sp
                                        )
                                        Text(
                                            text = activeDest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // SYNC INDICATOR
                                    Surface(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { vm.openFamilyTab(2) },
                                        shape = CircleShape,
                                        color = if (state.cloudSynced) semantic.mintContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(1.dp, semantic.hairlineBorder)
                                    ) {
                                        Icon(
                                            imageVector = if (state.cloudSynced) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                                            contentDescription = "Đồng bộ",
                                            tint = if (state.cloudSynced) semantic.success else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(7.dp).size(17.dp)
                                        )
                                    }

                                    // QUICK MODE TOGGLE CHIP
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { vm.toggleMode() },
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        border = BorderStroke(1.dp, semantic.heroBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Outlined.SwapHoriz,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = if (isPostpartum) "Nuôi con" else "Thai kỳ",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }

                                    // ACTIVE MODE AVATAR -> OPEN SETTINGS
                                    ProfileAvatarOrLogo(
                                        avatarBase64 = activeAvatar,
                                        contentDescription = "Mở Cài đặt & Hồ sơ",
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clickable { vm.openSettings() },
                                        ringBorder = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                    )
                                }
                                HorizontalDivider(color = semantic.hairlineBorder.copy(alpha = 0.7f))
                            }
                        }
                    },
                    floatingActionButton = {
                        if (showFab) {
                            ExtendedFloatingActionButton(
                                onClick = { quickLogRequest = QuickLogRequest() },
                                modifier = Modifier.navigationBarsPadding(),
                                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                                text = { Text(if (isPostpartum) "Ghi nhanh" else "Ghi nhanh", fontWeight = FontWeight.Bold) },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .navigationBarsPadding()
                    ) {
                        AnimatedContent(
                            targetState = state.activeHub,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "HubTransition"
                        ) { hub ->
                            when (hub) {
                                MainHub.TODAY -> TodayScreen(
                                    state = state,
                                    isWideScreen = isWideScreen,
                                    onOpenSettings = vm::openSettings,
                                    onOpenWeekGuide = vm::openGuideForWeek,
                                    onOpenTrackingTab = vm::openTrackingTab,
                                    onOpenKnowledgeTab = vm::openKnowledgeTab,
                                    onOpenFamilyTab = vm::openFamilyTab,
                                    onOpenQuickLog = { kind, edit -> quickLogRequest = QuickLogRequest(kind, edit) },
                                    onQuickBottle = vm::quickLogBottle,
                                    onQuickDiaper = vm::quickLogDiaper,
                                    onStartLiveTimer = vm::startLiveTimer,
                                    onStopLiveTimer = vm::stopAndSaveLiveTimer,
                                    onCancelLiveTimer = vm::cancelLiveTimer,
                                    onUpdateWater = vm::updateWater
                                )

                                MainHub.TRACKING -> TrackingHubScreen(
                                    state = state,
                                    onSelectTab = vm::setTrackingTab,
                                    onOpenQuickLog = { kind, edit -> quickLogRequest = QuickLogRequest(kind, edit) },
                                    onIncrementKick = vm::incrementKick,
                                    onFinishKick = vm::finishAndSaveKickSession,
                                    onCancelKick = vm::cancelKickSession,
                                    onDeleteKick = vm::deleteKickSession,
                                    onToggleMilestone = vm::toggleMilestoneDone,
                                    onAddVisitNote = vm::addVisitNote,
                                    onDeleteVisitNote = vm::deleteVisitNote,
                                    onDeleteVital = vm::deleteHealthVital,
                                    onToggleBagItem = vm::toggleHospitalBag,
                                    onAddBagItem = vm::addHospitalBag,
                                    onDeleteJournal = vm::deleteBabyJournalEntry,
                                    onToggleVaccine = vm::toggleVaccine
                                )

                                MainHub.KNOWLEDGE -> KnowledgeHubScreen(
                                    state = state,
                                    onSelectTab = vm::setKnowledgeTab,
                                    onSelectGuideWeek = vm::selectGuideWeek,
                                    onOpenQuickLog = { kind, edit -> quickLogRequest = QuickLogRequest(kind, edit) },
                                    onDeleteMeal = vm::deleteNutritionMeal
                                )

                                MainHub.FAMILY -> FamilyHubScreen(
                                    state = state,
                                    onSelectTab = vm::setFamilyTab,
                                    onOpenQuickLog = { kind, edit -> quickLogRequest = QuickLogRequest(kind, edit) },
                                    onAddPhotoUri = vm::addPhotoFromUri,
                                    onUpdatePhotoNote = vm::updatePhotoNote,
                                    onUpdatePhotosCategory = vm::updatePhotosCategory,
                                    onDeletePhoto = vm::deletePhoto,
                                    onDeletePhotosBatch = vm::deletePhotosBatch,
                                    onAddVideo = vm::addVideoByUrl,
                                    onDeleteVideo = vm::deleteVideo,
                                    onDeleteFinance = vm::deleteFinanceTx,
                                    onGoogleIdToken = vm::signInWithGoogleIdToken,
                                    onEmailAuth = vm::signInWithEmail,
                                    onAuthError = vm::reportAuthError,
                                    onSaveFamilySync = vm::saveFamilySyncConfig,
                                    onSignOut = vm::signOut
                                )

                                MainHub.SETTINGS -> SettingsScreen(
                                    state = state,
                                    appVersionLabel = appVersionLabel,
                                    onToggleMode = vm::toggleMode,
                                    onSetThemeMode = vm::setThemeMode,
                                    onSetDynamicColor = vm::setDynamicColor,
                                    onUpdateModeAvatar = vm::updateModeAvatar,
                                    onSaveMotherByWeek = vm::updateProfileByWeek,
                                    onSaveMotherMedical = vm::updateMotherMedicalProfile,
                                    onSaveBabyProfile = vm::updateBabyProfile,
                                    onCheckUpdates = { vm.checkForUpdates(manual = true) },
                                    onOpenUpdateDialog = vm::openUpdateDialog
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val req = quickLogRequest
    if (req != null) {
        HelloBabyTheme(
            themeMode = state.themeMode,
            dynamicColor = state.dynamicColorEnabled,
            isPostpartum = isPostpartum
        ) {
            QuickLogBottomSheet(
                state = state,
                initialKind = req.initialKind,
                editingGrowth = req.editingGrowth,
                onDismiss = { quickLogRequest = null },
                onAddBabyJournal = { t, a, d, n -> vm.addBabyJournalEntry(t, a, d, n, showSnackbar = true) },
                onSaveBabyGrowth = vm::saveBabyGrowthEntry,
                onAddMotherWeight = vm::saveMotherWeight,
                onAddBp = vm::saveBloodPressure,
                onAddBs = vm::saveBloodSugar,
                onAddMeal = vm::addNutritionMeal,
                onAddFinance = vm::addFinanceTx
            )
        }
    }

    val release = state.availableUpdate
    if (state.showUpdateDialog && release != null) {
        HelloBabyTheme(
            themeMode = state.themeMode,
            dynamicColor = state.dynamicColorEnabled,
            isPostpartum = isPostpartum
        ) {
            AlertDialog(
                onDismissRequest = vm::dismissUpdateDialog,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.hello_baby_logo),
                            contentDescription = null,
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text("Cập nhật mới từ GitHub", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text("Phiên bản ${release.tagName}", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (release.notes.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                                Text(release.notes, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Text("Nguồn: yeusaigon/HellobabyAPK", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val url = release.apkDownloadUrl ?: release.htmlUrl
                        runCatching {
                            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                        vm.dismissUpdateDialog()
                    }) {
                        Text("Tải APK mới")
                    }
                },
                dismissButton = {
                    TextButton(onClick = vm::skipAvailableUpdate) {
                        Text("Bỏ qua bản này")
                    }
                }
            )
        }
    }
}
