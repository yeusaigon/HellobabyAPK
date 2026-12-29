package vn.personal.thaikyba.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.personal.thaikyba.data.AlbumPhoto
import vn.personal.thaikyba.data.AlbumVideo
import vn.personal.thaikyba.data.AppThemeMode
import vn.personal.thaikyba.data.BabyInfo
import vn.personal.thaikyba.data.BabyJournalEntry
import vn.personal.thaikyba.data.BabyMilestoneData
import vn.personal.thaikyba.data.CheckupMilestone
import vn.personal.thaikyba.data.FinanceTx
import vn.personal.thaikyba.data.FirebaseSyncRepository
import vn.personal.thaikyba.data.FoodItem
import vn.personal.thaikyba.data.GitHubReleaseInfo
import vn.personal.thaikyba.data.GitHubUpdateChecker
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.data.GrowthStandardMode
import vn.personal.thaikyba.data.HealthVitalItem
import vn.personal.thaikyba.data.HospitalBagItem
import vn.personal.thaikyba.data.KickSession
import vn.personal.thaikyba.data.LocalTrackerStore
import vn.personal.thaikyba.data.MotherWeightLog
import vn.personal.thaikyba.data.NewbornCareGuide
import vn.personal.thaikyba.data.NutritionMealEntry
import vn.personal.thaikyba.data.PediatricDiseaseItem
import vn.personal.thaikyba.data.PrecautionItem
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.data.PregnancyProfile
import vn.personal.thaikyba.data.PregnancyProgress
import vn.personal.thaikyba.data.PregnancyWeek
import vn.personal.thaikyba.data.ThaiGiaoStory
import vn.personal.thaikyba.data.ThaiKyDataRepository
import vn.personal.thaikyba.data.VaccineItem
import vn.personal.thaikyba.data.VisitNote
import vn.personal.thaikyba.data.WhoTables
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.roundToInt

enum class MainHub {
    TODAY,     // Hôm nay
    TRACKING,  // Theo dõi (HorizontalPager)
    FINANCE,   // Sổ khám & Chi tiêu (gộp lịch sử khám bệnh + chi tiêu mua sắm)
    KNOWLEDGE, // Cẩm nang (Global SearchBar + Sơ sinh / 42 tuần / Dinh dưỡng / Thai giáo)
    FAMILY,    // Kỷ niệm & Đồng bộ (Samsung Gallery, Video, Tài khoản & Đồng bộ)
    SETTINGS   // Cài đặt & Hồ sơ (Tách riêng, 2 Avatar chế độ, khóa bảo vệ Y tế/CCCD)
}

data class ThaiKyUiState(
    val activeHub: MainHub = MainHub.TODAY,
    val trackingTab: Int = 0,
    val financeTab: Int = 0,
    val knowledgeTab: Int = 0,
    val settingsTab: Int = 0,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = false,
    val showQuickCareLog: Boolean = false,
    val growthStandard: GrowthStandardMode = GrowthStandardMode.VIETNAM_MOH,
    val profile: PregnancyProfile = PregnancyProfile(),
    val progress: PregnancyProgress = PregnancyCalculator.calculateProgress(null),
    val selectedGuideWeek: Int = 12,
    val weeks: List<PregnancyWeek> = emptyList(),
    val foods: List<FoodItem> = emptyList(),
    val precautions: List<PrecautionItem> = emptyList(),
    val milestones: List<CheckupMilestone> = emptyList(),
    val quotes: List<String> = emptyList(),
    val babyMilestones: List<BabyMilestoneData> = emptyList(),
    val newbornGuides: List<NewbornCareGuide> = emptyList(),
    val pediatricDiseases: List<PediatricDiseaseItem> = emptyList(),
    val whoTables: WhoTables = WhoTables(),
    val vaccines: List<VaccineItem> = emptyList(),
    val stories: List<ThaiGiaoStory> = emptyList(),
    val dailyQuote: String = "",
    // Pregnancy tools
    val kickRunning: Boolean = false,
    val kickSecondsLeft: Int = 3600,
    val kickCount: Int = 0,
    val kickHistory: List<KickSession> = emptyList(),
    val completedMilestones: Set<Int> = emptySet(),
    val visitNotes: List<VisitNote> = emptyList(),
    // Postpartum & Health & Finance & Album & Bag
    val growthEntries: List<GrowthEntry> = emptyList(),
    val babyJournalEntries: List<BabyJournalEntry> = emptyList(),
    val nutritionMeals: List<NutritionMealEntry> = emptyList(),
    val motherWeights: List<MotherWeightLog> = emptyList(),
    val healthVitals: List<HealthVitalItem> = emptyList(),
    val financeTxs: List<FinanceTx> = emptyList(),
    val completedVaccines: Map<String, String> = emptyMap(),
    val photos: List<AlbumPhoto> = emptyList(),
    val videos: List<AlbumVideo> = emptyList(),
    val hospitalBagItems: List<HospitalBagItem> = emptyList(),
    val waterGlasses: Int = 0,
    val selectedBabyMilestoneMonth: Int? = null,
    // Firebase Auth + Cloud Sync state
    val authUid: String? = null,
    val authEmail: String? = null,
    val authDisplayName: String? = null,
    val isAuthBusy: Boolean = false,
    val authMessage: String? = null,
    val cloudSynced: Boolean = false,
    val partnerLinked: Boolean = false,
    val nextAppointmentDate: String? = null,
    val latestMealContent: String? = null,
    val latestBpText: String? = null,
    val latestBsText: String? = null,
    // 1-tap Live Timer, Snackbar Undo & GitHub Updates (v8)
    val activeTimerType: String? = null, // "milk_breast" | "sleep"
    val activeTimerSeconds: Int = 0,
    val snackbarEventId: Long = 0L,
    val snackbarMessage: String? = null,
    val lastCreatedJournalId: String? = null,
    val availableUpdate: GitHubReleaseInfo? = null,
    val isCheckingUpdate: Boolean = false,
    val updateStatusMessage: String? = null,
    val showUpdateDialog: Boolean = false
)

class ThaiKyViewModel(application: Application) : AndroidViewModel(application) {
    private val store = LocalTrackerStore(application)
    private val firebaseRepo = FirebaseSyncRepository()
    private var defaultHospitalBag: List<HospitalBagItem> = emptyList()
    private var kickTimerJob: Job? = null
    private var liveTimerJob: Job? = null
    private var authListener: FirebaseAuth.AuthStateListener? = null
    private var promptedSettingsUpdateTag: String? = null

    private val _uiState = MutableStateFlow(ThaiKyUiState())
    val uiState: StateFlow<ThaiKyUiState> = _uiState.asStateFlow()

    init {
        val dataset = ThaiKyDataRepository.loadFromAssets(application)
        defaultHospitalBag = dataset.hospitalBagDefaults
        val profile = store.loadProfile()
        val progress = PregnancyCalculator.calculateProgress(profile.dueEpochDay)
        val dayIndex = LocalDate.now().dayOfYear
        val quote = if (dataset.quotes.isNotEmpty()) {
            dataset.quotes[dayIndex % dataset.quotes.size]
        } else {
            "Chúc mẹ bầu và bé yêu một ngày thật bình an!"
        }
        _uiState.value = ThaiKyUiState(
            themeMode = store.loadThemeMode(),
            dynamicColorEnabled = store.loadDynamicColor(),
            showQuickCareLog = store.loadShowQuickCareLog(),
            growthStandard = store.loadGrowthStandard(),
            profile = profile,
            progress = progress,
            selectedGuideWeek = progress.currentWeek,
            weeks = dataset.weeks,
            foods = dataset.foods,
            precautions = dataset.precautions,
            milestones = dataset.milestones,
            quotes = dataset.quotes,
            babyMilestones = dataset.babyMilestones,
            newbornGuides = dataset.newbornGuides,
            pediatricDiseases = dataset.pediatricDiseases,
            whoTables = dataset.whoTables,
            vaccines = dataset.vaccines,
            stories = dataset.stories,
            hospitalBagItems = dataset.hospitalBagDefaults,
            dailyQuote = quote,
            kickHistory = store.loadKickSessions(),
            completedMilestones = store.loadCompletedMilestones(),
            visitNotes = store.loadVisitNotes()
        )

        authListener = firebaseRepo.observeAuthState { user ->
            handleAuthUserChanged(user)
        }
        checkForUpdates(manual = false)
    }

    private fun handleAuthUserChanged(user: FirebaseUser?) {
        if (user == null) {
            firebaseRepo.stopListeners()
            val localProfile = store.loadProfile()
            _uiState.update {
                it.copy(
                    authUid = null,
                    authEmail = null,
                    authDisplayName = null,
                    cloudSynced = false,
                    partnerLinked = false,
                    nextAppointmentDate = null,
                    latestMealContent = null,
                    latestBpText = null,
                    latestBsText = null,
                    growthEntries = emptyList(),
                    babyJournalEntries = emptyList(),
                    nutritionMeals = emptyList(),
                    motherWeights = emptyList(),
                    healthVitals = emptyList(),
                    financeTxs = emptyList(),
                    completedVaccines = emptyMap(),
                    photos = emptyList(),
                    videos = emptyList(),
                    waterGlasses = 0,
                    profile = localProfile,
                    progress = PregnancyCalculator.calculateProgress(localProfile.dueEpochDay),
                    kickHistory = store.loadKickSessions(),
                    visitNotes = store.loadVisitNotes()
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                authUid = user.uid,
                authEmail = user.email,
                authDisplayName = user.displayName ?: user.email,
                authMessage = null
            )
        }

        firebaseRepo.startListening(
            uid = user.uid,
            hospitalBagDefaults = defaultHospitalBag,
            onUpdate = { cloud ->
                _uiState.update { current ->
                    val mergedName = cloud.motherName?.takeIf { it.isNotBlank() }
                        ?: user.displayName?.takeIf { it.isNotBlank() }
                        ?: current.profile.motherName
                    val mergedDue = cloud.dueEpochDay ?: current.profile.dueEpochDay
                    val mergedMode = cloud.appMode ?: current.profile.appMode
                    val mergedAvatar = cloud.avatarBase64.ifBlank { current.profile.avatarBase64 }
                    val mergedBabyAvatar = cloud.babyAvatarBase64.ifBlank { current.profile.babyAvatarBase64 }
                    val mergedBaby = cloud.babyInfo ?: current.profile.babyInfo
                    val mergedBefore = if (cloud.weightBeforeKg > 0.0) cloud.weightBeforeKg else current.profile.weightBeforeKg
                    val mergedGain = cloud.weightGainLabel ?: current.profile.motherWeightGainKg
                    val mergedExam = if (cloud.examCostVnd > 0L) cloud.examCostVnd else current.profile.examCostVnd
                    val mergedShop = if (cloud.shoppingCostVnd > 0L) cloud.shoppingCostVnd else current.profile.shoppingCostVnd
                    val mergedMenu = if (cloud.menuConfig.isNotEmpty()) cloud.menuConfig else current.profile.menuConfig

                    val updatedProfile = current.profile.copy(
                        motherName = mergedName,
                        dueEpochDay = mergedDue,
                        appMode = mergedMode,
                        avatarBase64 = mergedAvatar,
                        babyAvatarBase64 = mergedBabyAvatar,
                        weightBeforeKg = mergedBefore,
                        babyInfo = mergedBaby,
                        motherWeightGainKg = mergedGain,
                        examCostVnd = mergedExam,
                        shoppingCostVnd = mergedShop,
                        menuConfig = mergedMenu,
                        bloodType = cloud.bloodType.ifBlank { current.profile.bloodType },
                        bhyt = cloud.bhyt.ifBlank { current.profile.bhyt },
                        cccd = cloud.cccd.ifBlank { current.profile.cccd },
                        phoneWife = cloud.phoneWife.ifBlank { current.profile.phoneWife },
                        allergy = cloud.allergy.ifBlank { current.profile.allergy },
                        syncRole = cloud.syncRole.ifBlank { current.profile.syncRole },
                        partnerUid = cloud.partnerUid,
                        partnerName = cloud.partnerName
                    )
                    store.saveProfile(updatedProfile)
                    val progress = PregnancyCalculator.calculateProgress(mergedDue)
                    current.copy(
                        profile = updatedProfile,
                        progress = progress,
                        cloudSynced = true,
                        partnerLinked = cloud.partnerLinked,
                        nextAppointmentDate = cloud.nextAppointmentDate,
                        latestMealContent = cloud.latestMealContent,
                        latestBpText = cloud.latestBpText,
                        latestBsText = cloud.latestBsText,
                        visitNotes = if (cloud.visits.isNotEmpty()) cloud.visits else current.visitNotes,
                        kickHistory = if (cloud.kickSessions.isNotEmpty()) cloud.kickSessions else current.kickHistory,
                        growthEntries = buildGrowthTimelineWithBirth(cloud.growthEntries, mergedBaby),
                        babyJournalEntries = cloud.babyJournalEntries,
                        nutritionMeals = cloud.nutritionMeals,
                        motherWeights = cloud.motherWeights,
                        healthVitals = cloud.healthVitals,
                        financeTxs = cloud.financeTxs,
                        completedVaccines = cloud.completedVaccines,
                        photos = cloud.photos,
                        videos = cloud.videos,
                        hospitalBagItems = if (cloud.hospitalBagItems.isNotEmpty()) cloud.hospitalBagItems else current.hospitalBagItems,
                        waterGlasses = cloud.waterGlasses
                    )
                }
            },
            onError = { err ->
                _uiState.update { it.copy(authMessage = err) }
            }
        )
    }

    private fun buildGrowthTimelineWithBirth(entries: List<GrowthEntry>, baby: BabyInfo): List<GrowthEntry> {
        val rawCustom = entries.filterNot { it.isBirthBaseline }.map { item ->
            val exact = PregnancyCalculator.computeExactAgeMonths(baby.dob, item.measuredDate)
            val resolvedAge = exact?.let { kotlin.math.floor(it + 1e-6).toInt().coerceIn(0, 120) } ?: item.ageMonths
            item.copy(
                gender = baby.gender.ifBlank { item.gender },
                ageMonths = resolvedAge,
                exactAgeMonths = exact ?: item.exactAgeMonths
            )
        }
        val shouldIncludeBirth = baby.dob.isNotBlank() &&
            (baby.birthWeightKg > 0.0 || baby.birthHeightCm > 0.0) &&
            rawCustom.none { it.measuredDate == baby.dob }

        val combined = buildList {
            if (shouldIncludeBirth) {
                add(
                    GrowthEntry(
                        id = "birth_baseline",
                        gender = baby.gender,
                        ageMonths = 0,
                        weight = baby.birthWeightKg,
                        height = baby.birthHeightCm,
                        measuredDate = baby.dob,
                        displayDate = runCatching {
                            LocalDate.parse(baby.dob.take(10)).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        }.getOrDefault(baby.dob),
                        notes = "Chỉ số lúc bé chào đời (từ Hồ sơ)",
                        isBirthBaseline = true,
                        exactAgeMonths = 0.0
                    )
                )
            }
            addAll(rawCustom)
        }.sortedWith(compareBy<GrowthEntry> { it.measuredDate }.thenByDescending { it.isBirthBaseline })

        return combined.mapIndexed { idx, item ->
            val prev = combined.getOrNull(idx - 1)
            item.copy(
                weightDeltaKg = if (prev != null && item.weight > 0 && prev.weight > 0) item.weight - prev.weight else null,
                heightDeltaCm = if (prev != null && item.height > 0 && prev.height > 0) item.height - prev.height else null
            )
        }
    }

    fun signInWithGoogleIdToken(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authMessage = null) }
            runCatching {
                val cred = GoogleAuthProvider.getCredential(idToken, null)
                firebaseRepo.signInWithCredential(cred)
            }.onSuccess {
                _uiState.update { it.copy(isAuthBusy = false, authMessage = "Đăng nhập Google thành công!") }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isAuthBusy = false, authMessage = e.localizedMessage ?: "Lỗi đăng nhập Google")
                }
            }
        }
    }

    fun signInWithEmail(email: String, password: String, isSignUp: Boolean) {
        if (email.isBlank() || password.length < 6) {
            _uiState.update { it.copy(authMessage = "Nhập Email hợp lệ và mật khẩu ít nhất 6 ký tự.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authMessage = null) }
            runCatching {
                if (isSignUp) firebaseRepo.signUpWithEmail(email, password)
                else firebaseRepo.signInWithEmail(email, password)
            }.onSuccess {
                _uiState.update { it.copy(isAuthBusy = false, authMessage = "Đã kết nối Firebase!") }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isAuthBusy = false, authMessage = e.localizedMessage ?: "Không thể đăng nhập")
                }
            }
        }
    }

    fun reportAuthError(message: String) {
        _uiState.update { it.copy(isAuthBusy = false, authMessage = message) }
    }

    fun signOut() {
        firebaseRepo.signOut()
        _uiState.update { it.copy(authMessage = "Đã đăng xuất, đang dùng dữ liệu offline trên máy.") }
    }

    fun navigateHub(hub: MainHub) {
        _uiState.update { it.copy(activeHub = hub) }
    }

    fun openTrackingTab(tabIndex: Int) {
        _uiState.update { it.copy(activeHub = MainHub.TRACKING, trackingTab = tabIndex.coerceIn(0, 3)) }
    }

    fun setTrackingTab(tabIndex: Int) {
        _uiState.update { it.copy(trackingTab = tabIndex.coerceIn(0, 3)) }
    }

    fun openFinanceTab(tabIndex: Int) {
        _uiState.update { it.copy(activeHub = MainHub.FINANCE, financeTab = tabIndex.coerceIn(0, 1)) }
    }

    fun setFinanceTab(tabIndex: Int) {
        _uiState.update { it.copy(financeTab = tabIndex.coerceIn(0, 1)) }
    }

    fun openKnowledgeTab(tabIndex: Int) {
        _uiState.update { it.copy(activeHub = MainHub.KNOWLEDGE, knowledgeTab = tabIndex.coerceIn(0, 4)) }
    }

    fun setKnowledgeTab(tabIndex: Int) {
        _uiState.update { it.copy(knowledgeTab = tabIndex.coerceIn(0, 4)) }
    }

    fun openSettingsTab(tabIndex: Int) {
        _uiState.update { it.copy(activeHub = MainHub.SETTINGS, settingsTab = tabIndex.coerceIn(0, 1)) }
    }

    fun setSettingsTab(tabIndex: Int) {
        _uiState.update { it.copy(settingsTab = tabIndex.coerceIn(0, 1)) }
    }

    fun openSettings() {
        _uiState.update { it.copy(activeHub = MainHub.SETTINGS, settingsTab = 0) }
    }

    fun openGuideForWeek(week: Int) {
        _uiState.update {
            it.copy(
                activeHub = MainHub.KNOWLEDGE,
                knowledgeTab = 0,
                selectedGuideWeek = week.coerceIn(1, 42)
            )
        }
    }

    fun selectGuideWeek(week: Int) {
        _uiState.update { it.copy(selectedGuideWeek = week.coerceIn(1, 42)) }
    }

    fun selectBabyMilestoneMonth(month: Int) {
        _uiState.update { it.copy(selectedBabyMilestoneMonth = month) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        store.saveThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        store.saveDynamicColor(enabled)
        _uiState.update { it.copy(dynamicColorEnabled = enabled) }
    }

    fun setGrowthStandardMode(mode: GrowthStandardMode) {
        store.saveGrowthStandard(mode)
        _uiState.update { it.copy(growthStandard = mode) }
    }

    fun setShowQuickCareLog(enabled: Boolean) {
        store.saveShowQuickCareLog(enabled)
        if (!enabled) {
            liveTimerJob?.cancel()
            liveTimerJob = null
        }
        _uiState.update {
            it.copy(
                showQuickCareLog = enabled,
                activeTimerType = if (enabled) it.activeTimerType else null,
                activeTimerSeconds = if (enabled) it.activeTimerSeconds else 0
            )
        }
    }

    fun toggleMode() {
        val nextMode = if (_uiState.value.profile.appMode == "postpartum") "pregnancy" else "postpartum"
        val updated = _uiState.value.profile.copy(appMode = nextMode)
        store.saveProfile(updated)
        _uiState.update {
            it.copy(
                profile = updated,
                activeHub = MainHub.TODAY,
                trackingTab = 0,
                knowledgeTab = 0
            )
        }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch {
                runCatching {
                    firebaseRepo.saveProfile(uid, updated.motherName, updated.dueEpochDay, updated.appMode)
                }
            }
        }
    }

    fun updateProfileByWeek(motherName: String, weekNumber: Int) {
        val dueDay = PregnancyCalculator.dueEpochDayFromWeek(weekNumber)
        saveProfileInternal(motherName, dueDay)
    }

    fun updateProfileByDueDate(motherName: String, dueEpochDay: Long) {
        saveProfileInternal(motherName, dueEpochDay)
    }

    fun updateBabyProfile(babyName: String, gender: String, dobIso: String, birthWeightGrams: Double = 0.0, birthHeightCm: Double = 0.0) {
        val cur = _uiState.value.profile.babyInfo
        val updatedBaby = cur.copy(
            name = babyName.trim().ifBlank { "Em bé đáng yêu" },
            gender = gender,
            dob = dobIso.trim(),
            birthWeightKg = if (birthWeightGrams > 0) birthWeightGrams / 1000.0 else cur.birthWeightKg,
            birthHeightCm = if (birthHeightCm > 0) birthHeightCm else cur.birthHeightCm
        )
        val updated = _uiState.value.profile.copy(babyInfo = updatedBaby)
        store.saveProfile(updated)
        _uiState.update { curState ->
            curState.copy(
                profile = updated,
                growthEntries = buildGrowthTimelineWithBirth(curState.growthEntries, updatedBaby)
            )
        }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch {
                runCatching {
                    firebaseRepo.saveProfile(uid, updated.motherName, updated.dueEpochDay, updated.appMode, updatedBaby)
                }
            }
        }
    }

    fun updateWater(delta: Int) {
        val nextCount = (_uiState.value.waterGlasses + delta).coerceIn(0, 20)
        _uiState.update { it.copy(waterGlasses = nextCount) }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.updateWaterCount(uid, nextCount) } }
        }
    }

    fun saveBabyGrowthEntry(weightKg: Double, heightCm: Double, dateIso: String, notes: String, editId: String? = null) {
        val state = _uiState.value
        val exactAge = PregnancyCalculator.computeExactAgeMonths(state.profile.babyInfo.dob, dateIso)
        val ageMonths = exactAge?.let { kotlin.math.floor(it + 1e-6).toInt().coerceIn(0, 120) } ?: 0
        val gender = state.profile.babyInfo.gender
        val uid = state.authUid
        if (uid != null) {
            viewModelScope.launch {
                runCatching {
                    firebaseRepo.saveBabyGrowth(uid, gender, ageMonths, weightKg, heightCm, dateIso, notes, editId)
                }
            }
        } else {
            val newItem = GrowthEntry(
                id = editId ?: "g_${System.currentTimeMillis()}",
                gender = gender,
                ageMonths = ageMonths,
                weight = weightKg,
                height = heightCm,
                measuredDate = dateIso,
                displayDate = runCatching {
                    LocalDate.parse(dateIso.take(10)).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                }.getOrDefault(dateIso),
                notes = notes,
                exactAgeMonths = exactAge ?: 0.0
            )
            val baseList = state.growthEntries.filterNot { it.id == newItem.id || it.isBirthBaseline } + newItem
            val timeline = buildGrowthTimelineWithBirth(baseList, state.profile.babyInfo)
            _uiState.update { it.copy(growthEntries = timeline) }
        }
    }

    fun saveMotherWeight(weightKg: Double, dateIso: String, notes: String) {
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.saveMotherWeight(uid, weightKg, dateIso, notes) } }
        } else {
            val log = MotherWeightLog("w_${System.currentTimeMillis()}", "${dateIso}T08:00", weightKg, notes)
            _uiState.update { it.copy(motherWeights = it.motherWeights + log) }
        }
    }

    fun saveBloodPressure(sys: Int, dia: Int, notes: String) {
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.saveBloodPressure(uid, sys, dia, notes) } }
        } else {
            val item = HealthVitalItem("bp_${System.currentTimeMillis()}", "bp", LocalDate.now().toString(), systolic = sys, diastolic = dia, notes = notes)
            _uiState.update { it.copy(healthVitals = listOf(item) + it.healthVitals, latestBpText = "$sys/$dia mmHg") }
        }
    }

    fun saveBloodSugar(sugar: Double, notes: String) {
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.saveBloodSugar(uid, sugar, notes) } }
        } else {
            val unit = if (sugar > 20.0) "mg/dL" else "mmol/L"
            val item = HealthVitalItem("bs_${System.currentTimeMillis()}", "bs", LocalDate.now().toString(), bloodSugar = sugar, sugarUnit = unit, notes = notes)
            _uiState.update { it.copy(healthVitals = listOf(item) + it.healthVitals, latestBsText = "$sugar $unit") }
        }
    }

    fun deleteHealthVital(id: String) {
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.deleteHealthVital(uid, id) } }
        } else {
            _uiState.update { it.copy(healthVitals = it.healthVitals.filterNot { v -> v.id == id }) }
        }
    }

    fun updateMotherMedicalProfile(
        bloodType: String,
        bhyt: String,
        cccd: String,
        phoneWife: String,
        allergy: String
    ) {
        val updated = _uiState.value.profile.copy(
            bloodType = bloodType.trim().uppercase(),
            bhyt = bhyt.trim(),
            cccd = cccd.trim(),
            phoneWife = phoneWife.trim(),
            allergy = allergy.trim()
        )
        store.saveProfile(updated)
        _uiState.update { it.copy(profile = updated) }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch {
                runCatching {
                    firebaseRepo.saveMotherMedicalProfile(uid, updated.bloodType, updated.bhyt, updated.cccd, updated.phoneWife, updated.allergy)
                }
            }
        }
    }

    fun saveFamilySyncConfig(syncRole: String, partnerUid: String, partnerName: String) {
        val cleanRole = if (syncRole == "partner") "partner" else "primary"
        val cleanPartnerUid = if (cleanRole == "primary") "" else partnerUid.trim()
        val updated = _uiState.value.profile.copy(
            syncRole = cleanRole,
            partnerUid = cleanPartnerUid,
            partnerName = partnerName.trim()
        )
        store.saveProfile(updated)
        _uiState.update { it.copy(profile = updated) }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch {
                runCatching {
                    firebaseRepo.saveFamilySyncConfig(uid, cleanRole, cleanPartnerUid, partnerName)
                }.onSuccess {
                    _uiState.update { it.copy(authMessage = "Đã lưu cấu hình đồng bộ gia đình!") }
                }.onFailure { err ->
                    _uiState.update { it.copy(authMessage = err.localizedMessage ?: "Lỗi lưu cấu hình đồng bộ") }
                }
            }
        }
    }

    fun addBabyJournalEntry(type: String, amount: Int, duration: Int, notes: String, showSnackbar: Boolean = false) {
        val label = when (type) {
            "milk_bottle" -> "Bú bình $amount ml"
            "milk_breast" -> "Bú mẹ $duration phút"
            "sleep" -> "Giấc ngủ $duration phút"
            else -> "Thay tã"
        }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch {
                runCatching {
                    firebaseRepo.addBabyJournalEntry(uid, type, amount, duration, notes)
                }.onSuccess { docId ->
                    if (showSnackbar) {
                        _uiState.update {
                            it.copy(
                                snackbarEventId = System.currentTimeMillis(),
                                snackbarMessage = "Đã lưu $label",
                                lastCreatedJournalId = docId
                            )
                        }
                    }
                }
            }
        } else {
            val newId = "bj_${System.currentTimeMillis()}"
            val entry = BabyJournalEntry(
                id = newId,
                type = type,
                timestamp = java.time.Instant.now().toString(),
                amount = if (type == "milk_bottle") amount else 0,
                duration = if (type == "milk_breast" || type == "sleep") duration else 0,
                notes = notes.trim()
            )
            _uiState.update {
                it.copy(
                    babyJournalEntries = listOf(entry) + it.babyJournalEntries,
                    snackbarEventId = if (showSnackbar) System.currentTimeMillis() else it.snackbarEventId,
                    snackbarMessage = if (showSnackbar) "Đã lưu $label" else it.snackbarMessage,
                    lastCreatedJournalId = if (showSnackbar) newId else it.lastCreatedJournalId
                )
            }
        }
    }

    fun quickLogBottle(amountMl: Int) {
        addBabyJournalEntry(type = "milk_bottle", amount = amountMl.coerceAtLeast(10), duration = 0, notes = "", showSnackbar = true)
    }

    fun quickLogDiaper() {
        addBabyJournalEntry(type = "diaper", amount = 0, duration = 0, notes = "", showSnackbar = true)
    }

    fun startLiveTimer(type: String) {
        liveTimerJob?.cancel()
        _uiState.update { it.copy(activeTimerType = type, activeTimerSeconds = 0) }
        liveTimerJob = viewModelScope.launch {
            while (_uiState.value.activeTimerType == type) {
                delay(1000L)
                _uiState.update { state ->
                    if (state.activeTimerType == type) state.copy(activeTimerSeconds = state.activeTimerSeconds + 1)
                    else state
                }
            }
        }
    }

    fun stopAndSaveLiveTimer() {
        liveTimerJob?.cancel()
        liveTimerJob = null
        val state = _uiState.value
        val type = state.activeTimerType ?: return
        val minutes = max(1, (state.activeTimerSeconds + 30) / 60)
        _uiState.update { it.copy(activeTimerType = null, activeTimerSeconds = 0) }
        addBabyJournalEntry(type = type, amount = 0, duration = minutes, notes = "Đo tự động", showSnackbar = true)
    }

    fun cancelLiveTimer() {
        liveTimerJob?.cancel()
        liveTimerJob = null
        _uiState.update { it.copy(activeTimerType = null, activeTimerSeconds = 0) }
    }

    fun undoLastJournalEntry() {
        val targetId = _uiState.value.lastCreatedJournalId ?: return
        deleteBabyJournalEntry(targetId)
        _uiState.update { it.copy(snackbarMessage = null, lastCreatedJournalId = null) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun checkForUpdates(manual: Boolean) {
        checkForUpdatesInternal(
            manual = manual,
            ignoreThrottle = manual,
            showDialogIfFound = manual
        )
    }

    fun checkForUpdatesOnSettingsOpen() {
        val existing = _uiState.value.availableUpdate
        if (existing != null) {
            if (promptedSettingsUpdateTag != existing.tagName) {
                promptedSettingsUpdateTag = existing.tagName
                _uiState.update { it.copy(showUpdateDialog = true) }
            }
            return
        }
        checkForUpdatesInternal(
            manual = false,
            ignoreThrottle = true,
            showDialogIfFound = true
        )
    }

    private fun checkForUpdatesInternal(
        manual: Boolean,
        ignoreThrottle: Boolean,
        showDialogIfFound: Boolean
    ) {
        if (_uiState.value.isCheckingUpdate) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCheckingUpdate = true,
                    updateStatusMessage = if (manual) "Đang kiểm tra…" else it.updateStatusMessage
                )
            }
            val app = getApplication<Application>()
            val (verName, verCode) = runCatching {
                val info = app.packageManager.getPackageInfo(app.packageName, 0)
                (info.versionName ?: "2.7.0") to PackageInfoCompat.getLongVersionCode(info)
            }.getOrDefault("2.7.0" to 16L)

            val result = withContext(Dispatchers.IO) {
                GitHubUpdateChecker.checkLatestRelease(app, verName, verCode, manual, ignoreThrottle)
            }
            when (result) {
                is GitHubUpdateChecker.CheckResult.UpdateAvailable -> {
                    val shouldOpenDialog = showDialogIfFound && (manual || promptedSettingsUpdateTag != result.release.tagName)
                    if (shouldOpenDialog) {
                        promptedSettingsUpdateTag = result.release.tagName
                    }
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            availableUpdate = result.release,
                            updateStatusMessage = "Có phiên bản mới ${result.release.tagName}",
                            showUpdateDialog = shouldOpenDialog
                        )
                    }
                }
                GitHubUpdateChecker.CheckResult.UpToDate -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            availableUpdate = null,
                            updateStatusMessage = if (manual) "Đã là bản mới nhất" else null
                        )
                    }
                }
                GitHubUpdateChecker.CheckResult.SkippedOrThrottled -> {
                    _uiState.update { it.copy(isCheckingUpdate = false) }
                }
                is GitHubUpdateChecker.CheckResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            updateStatusMessage = if (manual) "Không kiểm tra được (${result.reason})" else it.updateStatusMessage
                        )
                    }
                }
            }
        }
    }

    fun openUpdateDialog() {
        _uiState.update { it.copy(showUpdateDialog = true) }
    }

    fun dismissUpdateDialog() {
        _uiState.update { it.copy(showUpdateDialog = false) }
    }

    fun skipAvailableUpdate() {
        val tag = _uiState.value.availableUpdate?.tagName ?: return
        GitHubUpdateChecker.markTagSkipped(getApplication(), tag)
        _uiState.update {
            it.copy(
                availableUpdate = null,
                showUpdateDialog = false,
                updateStatusMessage = "Đã bỏ qua $tag"
            )
        }
    }

    fun deleteBabyJournalEntry(id: String) {
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.deleteBabyJournalEntry(uid, id) } }
        } else {
            _uiState.update { it.copy(babyJournalEntries = it.babyJournalEntries.filterNot { e -> e.id == id }) }
        }
    }

    fun addNutritionMeal(type: String, content: String, calories: Int) {
        val clean = content.trim()
        if (clean.isBlank()) return
        val dt = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.addNutritionMeal(uid, dt, type, clean, calories) } }
        } else {
            val meal = NutritionMealEntry(
                id = "meal_${System.currentTimeMillis()}",
                datetime = dt,
                type = type,
                content = clean,
                calories = calories
            )
            _uiState.update {
                it.copy(
                    nutritionMeals = listOf(meal) + it.nutritionMeals,
                    latestMealContent = clean
                )
            }
        }
    }

    fun deleteNutritionMeal(id: String) {
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.deleteNutritionMeal(uid, id) } }
        } else {
            _uiState.update { it.copy(nutritionMeals = it.nutritionMeals.filterNot { m -> m.id == id }) }
        }
    }

    fun toggleVaccine(vaccineId: String) {
        val currentlyDone = _uiState.value.completedVaccines.containsKey(vaccineId)
        val nextDone = !currentlyDone
        val updatedMap = _uiState.value.completedVaccines.toMutableMap()
        if (nextDone) updatedMap[vaccineId] = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        else updatedMap.remove(vaccineId)
        _uiState.update { it.copy(completedVaccines = updatedMap) }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.toggleVaccine(uid, vaccineId, nextDone) } }
        }
    }

    fun addFinanceTx(category: String, amount: Long, notes: String) {
        if (amount <= 0L) return
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.addFinanceItem(uid, category, amount, notes) } }
        } else {
            val tx = FinanceTx("tx_${System.currentTimeMillis()}", category, amount, LocalDate.now().toString(), notes)
            _uiState.update { it.copy(financeTxs = listOf(tx) + it.financeTxs) }
        }
    }

    fun deleteFinanceTx(id: String) {
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.deleteFinanceItem(uid, id) } }
        } else {
            _uiState.update { it.copy(financeTxs = it.financeTxs.filterNot { t -> t.id == id }) }
        }
    }

    fun deleteVideo(id: String) {
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.deleteAlbumVideo(uid, id) } }
        } else {
            _uiState.update { it.copy(videos = it.videos.filterNot { v -> v.id == id }) }
        }
    }

    fun updateModeAvatar(uri: Uri, isBabyAvatar: Boolean) {
        viewModelScope.launch {
            val dataUrl = withContext(Dispatchers.IO) { compressSquareAvatarDataUrl(uri) } ?: return@launch
            val updated = if (isBabyAvatar) {
                _uiState.value.profile.copy(babyAvatarBase64 = dataUrl)
            } else {
                _uiState.value.profile.copy(avatarBase64 = dataUrl)
            }
            store.saveProfile(updated)
            _uiState.update {
                it.copy(
                    profile = updated,
                    snackbarEventId = System.currentTimeMillis(),
                    snackbarMessage = if (isBabyAvatar) "Đã cập nhật ảnh đại diện Bé" else "Đã cập nhật ảnh đại diện Mẹ",
                    lastCreatedJournalId = null
                )
            }
            val uid = _uiState.value.authUid
            if (uid != null) {
                runCatching { firebaseRepo.saveModeAvatar(uid, isBabyAvatar, dataUrl) }
            }
        }
    }

    fun updatePhotoNote(photoId: String, note: String) {
        val clean = note.trim()
        _uiState.update { st ->
            st.copy(
                photos = st.photos.map { if (it.id == photoId) it.copy(note = clean) else it },
                snackbarEventId = System.currentTimeMillis(),
                snackbarMessage = "Đã cập nhật chú thích ảnh",
                lastCreatedJournalId = null
            )
        }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.updateAlbumPhotoNote(uid, photoId, clean) } }
        }
    }

    fun updatePhotosCategory(photoIds: List<String>, category: String) {
        if (photoIds.isEmpty()) return
        val idSet = photoIds.toSet()
        _uiState.update { st ->
            st.copy(
                photos = st.photos.map { if (idSet.contains(it.id)) it.copy(category = category) else it },
                snackbarEventId = System.currentTimeMillis(),
                snackbarMessage = "Đã chuyển ${photoIds.size} ảnh sang mục mới",
                lastCreatedJournalId = null
            )
        }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.updateAlbumPhotosCategory(uid, photoIds, category) } }
        }
    }

    fun deletePhotosBatch(photoIds: List<String>) {
        if (photoIds.isEmpty()) return
        val idSet = photoIds.toSet()
        _uiState.update { st ->
            st.copy(
                photos = st.photos.filterNot { idSet.contains(it.id) },
                snackbarEventId = System.currentTimeMillis(),
                snackbarMessage = "Đã xóa ${photoIds.size} ảnh",
                lastCreatedJournalId = null
            )
        }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.deleteAlbumPhotosBatch(uid, photoIds) } }
        }
    }

    fun addPhotoFromUri(uri: Uri, category: String, note: String) {
        viewModelScope.launch {
            val dataUrl = withContext(Dispatchers.IO) { compressUriToDataUrl(uri) } ?: return@launch
            val uid = _uiState.value.authUid
            if (uid != null) {
                runCatching { firebaseRepo.addAlbumPhoto(uid, dataUrl, category, note) }
            } else {
                val photo = AlbumPhoto(
                    id = "photo_${System.currentTimeMillis()}",
                    imageDataUrl = dataUrl,
                    category = category,
                    note = note,
                    dateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    createdAtMs = System.currentTimeMillis()
                )
                _uiState.update { it.copy(photos = listOf(photo) + it.photos) }
            }
        }
    }

    fun deletePhoto(id: String) {
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.deleteAlbumPhoto(uid, id) } }
        } else {
            _uiState.update { it.copy(photos = it.photos.filterNot { p -> p.id == id }) }
        }
    }

    fun addVideoByUrl(title: String, rawUrl: String) {
        val ytId = PregnancyCalculator.extractYouTubeId(rawUrl) ?: return
        viewModelScope.launch {
            val cleanUrl = rawUrl.trim()
            val resolvedTitle = title.trim().ifBlank {
                withContext(Dispatchers.IO) { fetchYouTubeTitle(cleanUrl) } ?: "Video kỷ niệm"
            }
            val uid = _uiState.value.authUid
            if (uid != null) {
                runCatching { firebaseRepo.addAlbumVideo(uid, resolvedTitle, ytId, cleanUrl) }
            } else {
                val v = AlbumVideo(
                    id = "vid_${System.currentTimeMillis()}",
                    title = resolvedTitle,
                    youtubeId = ytId,
                    url = cleanUrl,
                    dateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                )
                _uiState.update { it.copy(videos = listOf(v) + it.videos) }
            }
        }
    }

    private fun fetchYouTubeTitle(rawUrl: String): String? {
        return runCatching {
            val encoded = java.net.URLEncoder.encode(rawUrl, "UTF-8")
            val conn = (java.net.URL("https://noembed.com/embed?url=$encoded").openConnection() as java.net.HttpURLConnection).apply {
                connectTimeout = 4_000
                readTimeout = 4_000
            }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return null
            }
            val json = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            org.json.JSONObject(json).optString("title").trim().takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    fun toggleHospitalBag(id: String) {
        val targetItem = _uiState.value.hospitalBagItems.firstOrNull { it.id == id } ?: return
        val nextChecked = !targetItem.isChecked
        _uiState.update { state ->
            state.copy(
                hospitalBagItems = state.hospitalBagItems.map {
                    if (it.id == id) it.copy(isChecked = nextChecked) else it
                }
            )
        }
        val uid = _uiState.value.authUid
        if (uid != null && !id.startsWith("def_")) {
            viewModelScope.launch { runCatching { firebaseRepo.toggleHospitalBagItem(uid, id, nextChecked) } }
        }
    }

    fun addHospitalBag(label: String, category: String) {
        val clean = label.trim()
        if (clean.isBlank()) return
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.addHospitalBagItem(uid, clean, category) } }
        } else {
            val item = HospitalBagItem("bag_${System.currentTimeMillis()}", clean, category, false)
            _uiState.update { it.copy(hospitalBagItems = it.hospitalBagItems + item) }
        }
    }

    private fun compressUriToDataUrl(uri: Uri): String? {
        return runCatching {
            val resolver = getApplication<Application>().contentResolver
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, opts)
            var sample = 1
            while (opts.outWidth / sample > 1400 || opts.outHeight / sample > 1400) {
                sample *= 2
            }
            val decoded = BitmapFactory.decodeByteArray(
                rawBytes,
                0,
                rawBytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample }
            ) ?: return null

            val maxDim = 1080f
            val scale = minOf(maxDim / decoded.width, maxDim / decoded.height, 1f)
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).roundToInt(),
                    (decoded.height * scale).roundToInt(),
                    true
                )
            } else decoded

            var quality = 80
            var jpegBytes: ByteArray
            do {
                val baos = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                jpegBytes = baos.toByteArray()
                quality -= 10
            } while (jpegBytes.size > 200_000 && quality >= 30)

            val b64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
            "data:image/jpeg;base64,$b64"
        }.getOrNull()
    }

    private fun compressSquareAvatarDataUrl(uri: Uri): String? {
        return runCatching {
            val resolver = getApplication<Application>().contentResolver
            val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, opts)
            var sample = 1
            while (opts.outWidth / sample > 800 || opts.outHeight / sample > 800) sample *= 2
            val decoded = BitmapFactory.decodeByteArray(
                rawBytes, 0, rawBytes.size, BitmapFactory.Options().apply { inSampleSize = sample }
            ) ?: return null

            val side = minOf(decoded.width, decoded.height)
            val startX = (decoded.width - side) / 2
            val startY = (decoded.height - side) / 2
            val square = Bitmap.createBitmap(decoded, startX, startY, side, side)
            val finalBmp = Bitmap.createScaledBitmap(square, 320, 320, true)

            var quality = 85
            var jpegBytes: ByteArray
            do {
                val baos = ByteArrayOutputStream()
                finalBmp.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                jpegBytes = baos.toByteArray()
                quality -= 10
            } while (jpegBytes.size > 120_000 && quality >= 40)

            val b64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
            "data:image/jpeg;base64,$b64"
        }.getOrNull()
    }

    fun updateVitalsAndCosts(weightGainKg: String, examCostVnd: Long, shoppingCostVnd: Long) {
        val updated = _uiState.value.profile.copy(
            motherWeightGainKg = weightGainKg.trim(),
            examCostVnd = examCostVnd.coerceAtLeast(0L),
            shoppingCostVnd = shoppingCostVnd.coerceAtLeast(0L)
        )
        store.saveProfile(updated)
        _uiState.update { it.copy(profile = updated) }
    }

    private fun saveProfileInternal(motherName: String, dueEpochDay: Long) {
        val updatedProfile = _uiState.value.profile.copy(
            motherName = motherName.trim().ifBlank { "Mẹ bầu xinh đẹp" },
            dueEpochDay = dueEpochDay
        )
        store.saveProfile(updatedProfile)
        val progress = PregnancyCalculator.calculateProgress(dueEpochDay)
        _uiState.update {
            it.copy(
                profile = updatedProfile,
                progress = progress,
                selectedGuideWeek = progress.currentWeek
            )
        }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch {
                runCatching {
                    firebaseRepo.saveProfile(uid, updatedProfile.motherName, updatedProfile.dueEpochDay, updatedProfile.appMode)
                }
            }
        }
    }

    fun startKickSession() {
        if (_uiState.value.kickRunning) return
        _uiState.update { it.copy(kickRunning = true, kickSecondsLeft = 3600, kickCount = 0) }
        kickTimerJob?.cancel()
        kickTimerJob = viewModelScope.launch {
            while (_uiState.value.kickRunning && _uiState.value.kickSecondsLeft > 0) {
                delay(1000L)
                _uiState.update { state ->
                    val nextSec = (state.kickSecondsLeft - 1).coerceAtLeast(0)
                    state.copy(kickSecondsLeft = nextSec)
                }
                if (_uiState.value.kickSecondsLeft == 0) finishAndSaveKickSession()
            }
        }
    }

    fun incrementKick() {
        if (!_uiState.value.kickRunning) startKickSession()
        _uiState.update { it.copy(kickCount = it.kickCount + 1) }
    }

    fun finishAndSaveKickSession() {
        kickTimerJob?.cancel()
        kickTimerJob = null
        val state = _uiState.value
        val elapsedSec = 3600 - state.kickSecondsLeft
        val durationMin = max(1, (elapsedSec + 30) / 60)
        val status = PregnancyCalculator.evaluateKickStatus(state.kickCount, durationMin)
        val newSession = KickSession(
            id = "session_${System.currentTimeMillis()}",
            dateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            timeLabel = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
            durationMinutes = durationMin,
            kicksCount = state.kickCount,
            status = status
        )
        val updated = listOf(newSession) + state.kickHistory
        store.saveKickSessions(updated)
        _uiState.update { it.copy(kickRunning = false, kickSecondsLeft = 3600, kickCount = 0, kickHistory = updated) }
        val uid = state.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.addKickSession(uid, newSession) } }
        }
    }

    fun cancelKickSession() {
        kickTimerJob?.cancel()
        kickTimerJob = null
        _uiState.update { it.copy(kickRunning = false, kickSecondsLeft = 3600, kickCount = 0) }
    }

    fun deleteKickSession(id: String) {
        val updated = _uiState.value.kickHistory.filterNot { it.id == id }
        store.saveKickSessions(updated)
        _uiState.update { it.copy(kickHistory = updated) }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.deleteKickSession(uid, id) } }
        }
    }

    fun toggleMilestoneDone(week: Int) {
        val current = _uiState.value.completedMilestones.toMutableSet()
        if (!current.add(week)) current.remove(week)
        store.saveCompletedMilestones(current)
        _uiState.update { it.copy(completedMilestones = current) }
    }

    fun addVisitNote(
        weekNumber: Int,
        title: String,
        note: String,
        isoDate: String = "",
        timeLabel: String = "",
        location: String = "",
        doctorName: String = "",
        costVnd: Long = 0L
    ) {
        val cleanTitle = title.trim()
        val cleanNote = note.trim()
        val cleanLocation = location.trim()
        val cleanDoctor = doctorName.trim()
        val cleanTime = timeLabel.trim()
        val safeCost = costVnd.coerceAtLeast(0L)
        if (cleanTitle.isBlank() && cleanNote.isBlank() && cleanLocation.isBlank()) return

        val isPostpartum = _uiState.value.profile.appMode == "postpartum"
        val resolvedWeek = if (isPostpartum) weekNumber.coerceIn(0, 42) else weekNumber.coerceIn(1, 42)
        val parsedDate = runCatching { LocalDate.parse(isoDate.trim().take(10)) }.getOrDefault(LocalDate.now())
        val resolvedIso = parsedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val resolvedLabel = parsedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        val resolvedTitle = cleanTitle.ifBlank {
            cleanLocation.ifBlank {
                if (isPostpartum) "Phiếu khám mẹ & bé" else "Ghi chú khám tuần $resolvedWeek"
            }
        }
        val resolvedTime = cleanTime.ifBlank { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) }

        val item = VisitNote(
            id = "visit_${System.currentTimeMillis()}",
            dateLabel = resolvedLabel,
            weekNumber = resolvedWeek,
            title = resolvedTitle,
            note = cleanNote,
            timeLabel = resolvedTime,
            location = cleanLocation,
            doctorName = cleanDoctor,
            costVnd = safeCost,
            visitIsoDate = resolvedIso
        )
        val updated = (listOf(item) + _uiState.value.visitNotes)
            .sortedByDescending { "${it.visitIsoDate.ifBlank { "0000-00-00" }}_${it.timeLabel}" }
        store.saveVisitNotes(updated)
        val updatedTotalCost = updated.sumOf { it.costVnd }
        _uiState.update {
            it.copy(
                visitNotes = updated,
                profile = it.profile.copy(examCostVnd = updatedTotalCost),
                snackbarMessage = "Đã lưu phiếu khám",
                snackbarEventId = it.snackbarEventId + 1,
                lastCreatedJournalId = null
            )
        }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch {
                runCatching {
                    firebaseRepo.addVisitNote(
                        uid = uid,
                        weekNumber = item.weekNumber,
                        title = resolvedTitle,
                        note = cleanNote,
                        isoDate = resolvedIso,
                        timeLabel = resolvedTime,
                        location = cleanLocation,
                        doctorName = cleanDoctor,
                        costVnd = safeCost
                    )
                }
            }
        }
    }

    fun deleteVisitNote(id: String) {
        val updated = _uiState.value.visitNotes.filterNot { it.id == id }
        store.saveVisitNotes(updated)
        _uiState.update {
            it.copy(
                visitNotes = updated,
                profile = it.profile.copy(examCostVnd = updated.sumOf { v -> v.costVnd })
            )
        }
        val uid = _uiState.value.authUid
        if (uid != null) {
            viewModelScope.launch { runCatching { firebaseRepo.softDeleteVisitNote(uid, id) } }
        }
    }

    override fun onCleared() {
        super.onCleared()
        kickTimerJob?.cancel()
        liveTimerJob?.cancel()
        authListener?.let { firebaseRepo.removeAuthListener(it) }
        firebaseRepo.stopListeners()
    }
}
