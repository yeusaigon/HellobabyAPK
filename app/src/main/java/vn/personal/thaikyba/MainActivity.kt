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
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import vn.personal.thaikyba.data.AppThemeMode
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.ui.MainHub
import vn.personal.thaikyba.ui.ThaiKyViewModel
import vn.personal.thaikyba.ui.screens.FamilyHubScreen
import vn.personal.thaikyba.ui.screens.KnowledgeHubScreen
import vn.personal.thaikyba.ui.screens.QuickLogBottomSheet
import vn.personal.thaikyba.ui.screens.QuickLogKind
import vn.personal.thaikyba.ui.screens.TodayScreen
import vn.personal.thaikyba.ui.screens.TrackingHubScreen
import vn.personal.thaikyba.ui.theme.HelloBabyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HelloBabyNativeApp(activity = this)
        }
    }
}

private data class NavDestination(
    val hub: MainHub,
    val label: String,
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

    val appVersionLabel = remember(activity) {
        runCatching {
            val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
            "v${info.versionName ?: "2.1.0"} (build ${PackageInfoCompat.getLongVersionCode(info)})"
        }.getOrDefault("v2.1.0 (build 8)")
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

    BackHandler(enabled = state.activeHub != MainHub.TODAY) {
        vm.navigateHub(MainHub.TODAY)
    }

    val destinations = remember {
        listOf(
            NavDestination(MainHub.TODAY, "Hôm nay", Icons.Filled.Home, Icons.Outlined.Home),
            NavDestination(MainHub.TRACKING, "Theo dõi", Icons.Filled.Assessment, Icons.Outlined.Assessment),
            NavDestination(MainHub.KNOWLEDGE, "Cẩm nang", Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
            NavDestination(MainHub.FAMILY, "Gia đình", Icons.Filled.FamilyRestroom, Icons.Outlined.FamilyRestroom)
        )
    }

    HelloBabyTheme(
        themeMode = state.themeMode,
        dynamicColor = state.dynamicColorEnabled,
        isPostpartum = isPostpartum
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 600.dp
            val showFab = state.activeHub == MainHub.TODAY || state.activeHub == MainHub.TRACKING

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            destinations.forEach { dest ->
                                val selected = state.activeHub == dest.hub
                                val showDot = dest.hub == MainHub.FAMILY && state.availableUpdate != null
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.navigateHub(dest.hub) },
                                    icon = {
                                        BadgedBox(badge = { if (showDot) Badge() }) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                        )
                                    }
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (showFab) {
                        ExtendedFloatingActionButton(
                            onClick = { quickLogRequest = QuickLogRequest() },
                            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                            text = { Text(if (isPostpartum) "Ghi khác" else "Ghi nhanh", fontWeight = FontWeight.Bold) },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                ) {
                    if (isWideScreen) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Image(
                                painter = painterResource(id = R.drawable.hello_baby_logo),
                                contentDescription = "Hello Baby",
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            destinations.forEach { dest ->
                                val selected = state.activeHub == dest.hub
                                val showDot = dest.hub == MainHub.FAMILY && state.availableUpdate != null
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { vm.navigateHub(dest.hub) },
                                    icon = {
                                        BadgedBox(badge = { if (showDot) Badge() }) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        }
                                    },
                                    label = { Text(dest.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        AnimatedContent(
                            targetState = state.activeHub,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "HubTransition"
                        ) { hub ->
                            when (hub) {
                                MainHub.TODAY -> TodayScreen(
                                    state = state,
                                    isWideScreen = isWideScreen,
                                    onToggleMode = vm::toggleMode,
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
                                    onSaveProfileByWeek = vm::updateProfileByWeek,
                                    onSaveProfileByDueDate = vm::updateProfileByDueDate,
                                    onUpdateBabyProfile = { n, g, d -> vm.updateBabyProfile(n, g, d, 0.0, 0.0) },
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
                                    appVersionLabel = appVersionLabel,
                                    onSelectTab = vm::setFamilyTab,
                                    onOpenQuickLog = { kind, edit -> quickLogRequest = QuickLogRequest(kind, edit) },
                                    onAddPhotoUri = vm::addPhotoFromUri,
                                    onDeletePhoto = vm::deletePhoto,
                                    onAddVideo = vm::addVideoByUrl,
                                    onDeleteVideo = vm::deleteVideo,
                                    onDeleteFinance = vm::deleteFinanceTx,
                                    onGoogleIdToken = vm::signInWithGoogleIdToken,
                                    onEmailAuth = vm::signInWithEmail,
                                    onAuthError = vm::reportAuthError,
                                    onSaveFamilySync = vm::saveFamilySyncConfig,
                                    onSignOut = vm::signOut,
                                    onToggleMode = vm::toggleMode,
                                    onSetThemeMode = vm::setThemeMode,
                                    onSetDynamicColor = vm::setDynamicColor,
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
                            Text("CẬP NHẬT TỪ GITHUB", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text("Có bản mới ${release.tagName}", style = MaterialTheme.typography.titleLarge)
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
