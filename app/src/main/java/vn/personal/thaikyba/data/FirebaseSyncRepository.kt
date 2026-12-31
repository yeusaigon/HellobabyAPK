package vn.personal.thaikyba.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class CloudSyncSnapshot(
    val motherName: String? = null,
    val dueEpochDay: Long? = null,
    val appMode: String? = null, // "pregnancy" | "postpartum"
    val avatarBase64: String = "",
    val babyAvatarBase64: String = "",
    val weightBeforeKg: Double = 0.0,
    val babyInfo: BabyInfo? = null,
    val menuConfig: List<String> = emptyList(),
    val weightGainLabel: String? = null,
    val examCostVnd: Long = 0L,
    val shoppingCostVnd: Long = 0L,
    val nextAppointmentDate: String? = null,
    val latestMealContent: String? = null,
    val latestBpText: String? = null,
    val latestBsText: String? = null,
    val visits: List<VisitNote> = emptyList(),
    val kickSessions: List<KickSession> = emptyList(),
    val growthEntries: List<GrowthEntry> = emptyList(),
    val motherWeights: List<MotherWeightLog> = emptyList(),
    val healthVitals: List<HealthVitalItem> = emptyList(),
    val financeTxs: List<FinanceTx> = emptyList(),
    val completedVaccines: Map<String, String> = emptyMap(),
    val photos: List<AlbumPhoto> = emptyList(),
    val videos: List<AlbumVideo> = emptyList(),
    val hospitalBagItems: List<HospitalBagItem> = emptyList(),
    val waterGlasses: Int = 0,
    val partnerLinked: Boolean = false,
    val bloodType: String = "",
    val bhyt: String = "",
    val cccd: String = "",
    val phoneWife: String = "",
    val allergy: String = "",
    val syncRole: String = "primary",
    val partnerUid: String = "",
    val partnerName: String = "",
    val babyJournalEntries: List<BabyJournalEntry> = emptyList(),
    val nutritionMeals: List<NutritionMealEntry> = emptyList()
)

class FirebaseSyncRepository {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private var profileListener: ListenerRegistration? = null
    private var visitsListener: ListenerRegistration? = null
    private var kicksListener: ListenerRegistration? = null
    private var financeListener: ListenerRegistration? = null
    private var nutritionListener: ListenerRegistration? = null
    private var vitalsListener: ListenerRegistration? = null
    private var growthListener: ListenerRegistration? = null
    private var waterListener: ListenerRegistration? = null
    private var vaccineListener: ListenerRegistration? = null
    private var photosListener: ListenerRegistration? = null
    private var videosListener: ListenerRegistration? = null
    private var bagListener: ListenerRegistration? = null
    private var babyJournalListener: ListenerRegistration? = null

    private var activeTargetUid: String? = null
    private var bagSeededForUid: String? = null
    private var latestSnapshot = CloudSyncSnapshot()

    fun observeAuthState(onChanged: (FirebaseUser?) -> Unit): FirebaseAuth.AuthStateListener {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            onChanged(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        return listener
    }

    fun removeAuthListener(listener: FirebaseAuth.AuthStateListener) {
        auth.removeAuthStateListener(listener)
    }

    suspend fun signInWithCredential(credential: AuthCredential): FirebaseUser {
        val res = auth.signInWithCredential(credential).await()
        return res.user ?: error("Không lấy được tài khoản Google")
    }

    suspend fun signInWithEmail(email: String, password: String): FirebaseUser {
        val res = auth.signInWithEmailAndPassword(email.trim(), password).await()
        return res.user ?: error("Đăng nhập thất bại")
    }

    suspend fun signUpWithEmail(email: String, password: String): FirebaseUser {
        val res = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        return res.user ?: error("Tạo tài khoản thất bại")
    }

    fun signOut() {
        stopListeners()
        auth.signOut()
    }

    fun startListening(
        uid: String,
        hospitalBagDefaults: List<HospitalBagItem> = emptyList(),
        onUpdate: (CloudSyncSnapshot) -> Unit,
        onError: (String) -> Unit
    ) {
        stopListeners()
        latestSnapshot = CloudSyncSnapshot()

        profileListener = db.collection("users").document(uid)
            .collection("settings").document("profile")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    onError(err.localizedMessage ?: "Lỗi đọc hồ sơ Firebase")
                    return@addSnapshotListener
                }
                var targetUid = uid
                var isPartner = false
                if (snap != null && snap.exists()) {
                    val name = snap.getString("name")
                    val lmp = snap.getString("lmp")
                    val appMode = snap.getString("appMode") ?: snap.getString("mode") ?: "pregnancy"
                    val avatar = snap.getString("avatar") ?: ""
                    val rawBaby = snap.get("babyInfo") as? Map<*, *>
                    val babyAvatar = (snap.getString("babyAvatar")?.takeIf { it.isNotBlank() }
                        ?: (rawBaby?.get("avatar") as? String))
                        ?: ""
                    val syncRole = snap.getString("syncRole") ?: "primary"
                    val partnerUid = snap.getString("partnerUid") ?: ""
                    val partnerName = snap.getString("partnerName") ?: ""
                    if (syncRole == "partner" && partnerUid.isNotBlank()) {
                        targetUid = partnerUid
                        isPartner = true
                    }
                    val menuConfig = (snap.get("menuConfig") as? List<*>)
                        ?.mapNotNull { it as? String }
                        ?: emptyList()

                    val bloodType = snap.getString("bloodType") ?: ""
                    val bhyt = snap.getString("bhyt") ?: ""
                    val cccd = snap.getString("cccd") ?: ""
                    val phoneWife = snap.getString("phoneWife") ?: ""
                    val allergy = snap.getString("allergy") ?: ""

                    val weightBefore = parseFlexibleNumber(snap.get("weightBefore"))
                    val babyInfo = if (rawBaby != null) {
                        val rawBirthW = parseFlexibleNumber(rawBaby["birthWeight"] ?: rawBaby["birthWeightKg"])
                        val birthWKg = if (rawBirthW > 20.0) rawBirthW / 1000.0 else rawBirthW
                        val birthH = parseFlexibleNumber(rawBaby["birthHeight"] ?: rawBaby["birthHeightCm"])
                        BabyInfo(
                            name = (rawBaby["name"] as? String)?.takeIf { it.isNotBlank() } ?: "Em bé đáng yêu",
                            gender = (rawBaby["gender"] as? String) ?: "girl",
                            dob = (rawBaby["dob"] as? String) ?: "",
                            birthWeightKg = birthWKg,
                            birthHeightCm = birthH
                        )
                    } else null

                    val preWeight = parseFlexibleNumber(snap.get("preWeight")).let { if (it > 0) it else weightBefore }
                    val currentWeight = parseFlexibleNumber(snap.get("currentWeight"))
                    val gainLabel = if (preWeight > 0 && currentWeight > 0) {
                        val diff = currentWeight - preWeight
                        val sign = if (diff >= 0) "+" else ""
                        "$sign${String.format(java.util.Locale.US, "%.1f", diff)}"
                    } else null

                    latestSnapshot = latestSnapshot.copy(
                        motherName = name,
                        dueEpochDay = PregnancyCalculator.dueEpochDayFromIsoLmp(lmp) ?: latestSnapshot.dueEpochDay,
                        appMode = appMode,
                        avatarBase64 = avatar,
                        babyAvatarBase64 = babyAvatar,
                        weightBeforeKg = weightBefore,
                        babyInfo = babyInfo,
                        menuConfig = menuConfig,
                        weightGainLabel = gainLabel ?: latestSnapshot.weightGainLabel,
                        partnerLinked = isPartner,
                        bloodType = bloodType,
                        bhyt = bhyt,
                        cccd = cccd,
                        phoneWife = phoneWife,
                        allergy = allergy,
                        syncRole = syncRole,
                        partnerUid = partnerUid,
                        partnerName = partnerName
                    )
                    onUpdate(latestSnapshot)
                }

                if (activeTargetUid != targetUid) {
                    activeTargetUid = targetUid
                    attachDataListeners(targetUid, hospitalBagDefaults, onUpdate)
                }
            }
    }

    private fun attachDataListeners(
        targetUid: String,
        hospitalBagDefaults: List<HospitalBagItem>,
        onUpdate: (CloudSyncSnapshot) -> Unit
    ) {
        visitsListener?.remove()
        kicksListener?.remove()
        financeListener?.remove()
        nutritionListener?.remove()
        vitalsListener?.remove()
        growthListener?.remove()
        waterListener?.remove()
        vaccineListener?.remove()
        photosListener?.remove()
        videosListener?.remove()
        bagListener?.remove()
        babyJournalListener?.remove()

        val userRoot = db.collection("users").document(targetUid)
        val todayIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

        // 1. baby_growth
        growthListener = userRoot.collection("baby_growth")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val rawList = snap.documents.map { doc ->
                    val measured = doc.getString("measuredDate")
                        ?: doc.getString("timestamp")?.take(10)
                        ?: todayIso
                    GrowthEntry(
                        id = doc.id,
                        gender = doc.getString("gender") ?: "girl",
                        ageMonths = (doc.get("ageMonths") as? Number)?.toInt() ?: 0,
                        weight = parseFlexibleNumber(doc.get("weight")),
                        height = parseFlexibleNumber(doc.get("height")),
                        measuredDate = measured,
                        displayDate = formatIsoToVi(measured),
                        notes = doc.getString("notes") ?: ""
                    )
                }.sortedBy { it.measuredDate }

                val withDeltas = rawList.mapIndexed { idx, entry ->
                    val prev = rawList.getOrNull(idx - 1)
                    entry.copy(
                        weightDeltaKg = if (prev != null && entry.weight > 0 && prev.weight > 0) entry.weight - prev.weight else null,
                        heightDeltaCm = if (prev != null && entry.height > 0 && prev.height > 0) entry.height - prev.height else null
                    )
                }
                latestSnapshot = latestSnapshot.copy(growthEntries = withDeltas)
                onUpdate(latestSnapshot)
            }

        // 2. daily_water/{today}
        waterListener = userRoot.collection("daily_water").document(todayIso)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val count = if (snap.exists()) (snap.get("count") as? Number)?.toInt() ?: 0 else 0
                latestSnapshot = latestSnapshot.copy(waterGlasses = count)
                onUpdate(latestSnapshot)
            }

        // 3. visits
        visitsListener = userRoot.collection("visits")
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                var totalCost = 0L
                var nextAppt: String? = null
                val mapped = snap.documents.mapNotNull { doc ->
                    if (doc.get("deletedAt") != null) return@mapNotNull null
                    val cost = parseFlexibleNumber(doc.get("totalCost") ?: doc.get("cost")).toLong()
                    totalCost += cost
                    val dateStr = doc.getString("date") ?: ""
                    val nextDate = doc.getString("nextDate") ?: ""
                    if (nextDate >= todayIso && (nextAppt == null || nextDate < nextAppt!!)) {
                        nextAppt = nextDate
                    }
                    val location = doc.getString("location")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("clinicName")?.takeIf { it.isNotBlank() }
                        ?: ""
                    val doctor = doc.getString("doctorName")?.takeIf { it.isNotBlank() }
                        ?: doc.getString("doctor")?.takeIf { it.isNotBlank() }
                        ?: ""
                    val title = doc.getString("title")?.takeIf { it.isNotBlank() }
                        ?: location.ifBlank { doctor.ifBlank { "Phiếu khám" } }
                    val timeLabel = doc.getString("time") ?: ""
                    val notes = doc.getString("notes") ?: ""
                    val weekNum = (doc.get("week") as? Number)?.toInt()?.let { if (it in 1..42) it else 0 } ?: 0
                    VisitNote(
                        id = doc.id,
                        dateLabel = formatIsoToVi(dateStr),
                        weekNumber = weekNum,
                        title = title,
                        note = notes,
                        timeLabel = timeLabel,
                        location = location,
                        doctorName = doctor,
                        costVnd = cost,
                        visitIsoDate = dateStr.trim().take(10)
                    )
                }
                latestSnapshot = latestSnapshot.copy(
                    examCostVnd = totalCost,
                    nextAppointmentDate = nextAppt?.let { formatIsoToVi(it) },
                    visits = mapped
                )
                onUpdate(latestSnapshot)
            }

        // 4. baby_kicks
        kicksListener = userRoot.collection("baby_kicks")
            .orderBy("startTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val mapped = snap.documents.map { doc ->
                    val dateIso = doc.getString("date") ?: ""
                    val startIso = doc.getString("startTime") ?: ""
                    KickSession(
                        id = doc.id,
                        dateLabel = formatIsoToVi(dateIso),
                        timeLabel = extractTimeFromIso(startIso),
                        durationMinutes = (doc.get("durationMinutes") as? Number)?.toInt() ?: 60,
                        kicksCount = (doc.get("kicksCount") as? Number)?.toInt() ?: 0,
                        status = doc.getString("status") ?: "normal"
                    )
                }
                latestSnapshot = latestSnapshot.copy(kickSessions = mapped)
                onUpdate(latestSnapshot)
            }

        // 5. maternity_finance
        financeListener = userRoot.collection("maternity_finance")
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { doc ->
                    FinanceTx(
                        id = doc.id,
                        category = doc.getString("category") ?: "other",
                        amount = parseFlexibleNumber(doc.get("amount")).toLong(),
                        date = doc.getString("date") ?: "",
                        notes = doc.getString("notes") ?: ""
                    )
                }.sortedByDescending { it.date }
                latestSnapshot = latestSnapshot.copy(
                    shoppingCostVnd = list.sumOf { it.amount },
                    financeTxs = list
                )
                onUpdate(latestSnapshot)
            }

        // 6. nutrition_diary
        nutritionListener = userRoot.collection("nutrition_diary")
            .orderBy("datetime", Query.Direction.DESCENDING)
            .limit(60)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val meals = snap.documents.map { doc ->
                    NutritionMealEntry(
                        id = doc.id,
                        datetime = doc.getString("datetime") ?: "",
                        type = doc.getString("type") ?: "sang",
                        content = doc.getString("content") ?: "",
                        calories = (doc.get("calories") as? Number)?.toInt() ?: 0
                    )
                }
                latestSnapshot = latestSnapshot.copy(
                    nutritionMeals = meals,
                    latestMealContent = meals.firstOrNull()?.content
                )
                onUpdate(latestSnapshot)
            }

        // 7. health_vitals (bp, bs with bloodSugar/glucose, weight)
        vitalsListener = userRoot.collection("health_vitals")
            .orderBy("datetime", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val vitals = snap.documents.map { doc ->
                    val rawSugar = parseFlexibleNumber(doc.get("bloodSugar") ?: doc.get("glucose"))
                    val unit = doc.getString("unit")
                        ?: if (rawSugar > 20.0) "mg/dL" else "mmol/L"
                    HealthVitalItem(
                        id = doc.id,
                        type = doc.getString("type") ?: "bp",
                        datetime = doc.getString("datetime") ?: "",
                        systolic = (doc.get("systolic") as? Number)?.toInt() ?: 0,
                        diastolic = (doc.get("diastolic") as? Number)?.toInt() ?: 0,
                        bloodSugar = rawSugar,
                        sugarUnit = unit,
                        weightKg = parseFlexibleNumber(doc.get("weightKg")),
                        notes = doc.getString("notes") ?: ""
                    )
                }
                val motherWeights = vitals
                    .filter { it.type == "weight" && it.weightKg > 0.0 }
                    .map { MotherWeightLog(it.id, it.datetime, it.weightKg, it.notes) }
                    .sortedBy { it.datetime }

                val latestBp = vitals.firstOrNull { it.type == "bp" && it.systolic > 0 }
                    ?.let { "${it.systolic}/${it.diastolic} mmHg" }
                val latestBs = vitals.firstOrNull { it.type == "bs" && it.bloodSugar > 0 }
                    ?.let { "${it.bloodSugar} ${it.sugarUnit}" }

                latestSnapshot = latestSnapshot.copy(
                    healthVitals = vitals,
                    motherWeights = motherWeights,
                    latestBpText = latestBp,
                    latestBsText = latestBs
                )
                onUpdate(latestSnapshot)
            }

        // 8. immunizations
        vaccineListener = userRoot.collection("immunizations")
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val doneMap = mutableMapOf<String, String>()
                snap.documents.forEach { doc ->
                    val status = doc.getString("status")
                    val completed = doc.getBoolean("completed") == true || status == "completed" || doc.getString("date")?.isNotBlank() == true
                    if (completed) {
                        doneMap[doc.id] = doc.getString("date") ?: todayIso
                    }
                }
                latestSnapshot = latestSnapshot.copy(completedVaccines = doneMap)
                onUpdate(latestSnapshot)
            }

        // 9. photos (Album ảnh — hỗ trợ đa trường chú thích note/caption/description/title)
        photosListener = userRoot.collection("photos")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(120)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val list = snap.documents.mapNotNull { doc ->
                    val img = doc.getString("image") ?: return@mapNotNull null
                    val rawDate = doc.get("takenAt") ?: doc.get("createdAt")
                    val takenAt = formatTimestampOrDate(rawDate)
                    val note = listOf("note", "caption", "description", "title")
                        .firstNotNullOfOrNull { key -> doc.getString(key)?.trim()?.takeIf { it.isNotEmpty() } }
                        ?: ""
                    val driveFileId = doc.getString("driveFileId") ?: ""
                    AlbumPhoto(
                        id = doc.id,
                        imageDataUrl = img,
                        category = doc.getString("category") ?: "khac",
                        note = note,
                        dateLabel = takenAt,
                        createdAtMs = extractEpochMs(rawDate),
                        driveFileId = driveFileId,
                        driveSynced = driveFileId.isNotBlank()
                    )
                }
                latestSnapshot = latestSnapshot.copy(photos = list)
                onUpdate(latestSnapshot)
            }

        // 10. videos (Album video YouTube — tương thích cả trường "note" từ Web và "title" trên Android)
        videosListener = userRoot.collection("videos")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(60)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { doc ->
                    val rawUrl = doc.getString("url") ?: ""
                    val rawYt = (doc.getString("youtubeId") ?: "").trim()
                    val resolvedYt = rawYt.ifBlank { PregnancyCalculator.extractYouTubeId(rawUrl) ?: "" }
                    val resolvedTitle = listOf("title", "note", "caption")
                        .firstNotNullOfOrNull { key -> doc.getString(key)?.trim()?.takeIf { it.isNotEmpty() } }
                        ?: "Video kỷ niệm"
                    AlbumVideo(
                        id = doc.id,
                        title = resolvedTitle,
                        youtubeId = resolvedYt,
                        url = rawUrl.ifBlank { if (resolvedYt.isNotBlank()) "https://www.youtube.com/watch?v=$resolvedYt" else "" },
                        dateLabel = formatTimestampOrDate(doc.get("createdAt"))
                    )
                }
                latestSnapshot = latestSnapshot.copy(videos = list)
                onUpdate(latestSnapshot)
            }

        // 11. checklist_hospital (Đồ đi sinh)
        bagListener = userRoot.collection("checklist_hospital")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                if (snap.isEmpty && bagSeededForUid != targetUid && hospitalBagDefaults.isNotEmpty()) {
                    bagSeededForUid = targetUid
                    val batch = db.batch()
                    val bagCol = userRoot.collection("checklist_hospital")
                    hospitalBagDefaults.forEach { defItem ->
                        val docRef = bagCol.document()
                        batch.set(
                            docRef,
                            hashMapOf(
                                "label" to defItem.label,
                                "category" to defItem.category,
                                "isChecked" to false,
                                "isCustom" to false,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    batch.commit()
                    return@addSnapshotListener
                }
                val list = snap.documents.map { doc ->
                    HospitalBagItem(
                        id = doc.id,
                        label = doc.getString("label") ?: "",
                        category = doc.getString("category") ?: "khac",
                        isChecked = doc.getBoolean("isChecked") == true
                    )
                }
                latestSnapshot = latestSnapshot.copy(hospitalBagItems = list)
                onUpdate(latestSnapshot)
            }

        // 12. baby_journal (Nhật ký ăn/ngủ/tã sơ sinh)
        babyJournalListener = userRoot.collection("baby_journal")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { doc ->
                    BabyJournalEntry(
                        id = doc.id,
                        type = doc.getString("type") ?: "milk_bottle",
                        timestamp = doc.getString("timestamp") ?: "",
                        amount = (doc.get("amount") as? Number)?.toInt() ?: 0,
                        duration = (doc.get("duration") as? Number)?.toInt() ?: 0,
                        notes = doc.getString("notes") ?: ""
                    )
                }
                latestSnapshot = latestSnapshot.copy(babyJournalEntries = list)
                onUpdate(latestSnapshot)
            }
    }

    suspend fun saveProfile(
        uid: String,
        name: String,
        dueEpochDay: Long?,
        appMode: String,
        babyInfo: BabyInfo? = null
    ) {
        val target = activeTargetUid ?: uid
        val data = hashMapOf<String, Any>(
            "name" to name,
            "appMode" to appMode,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (dueEpochDay != null) {
            data["lmp"] = PregnancyCalculator.isoLmpFromDueEpochDay(dueEpochDay)
        }
        if (babyInfo != null) {
            data["babyInfo"] = hashMapOf(
                "name" to babyInfo.name,
                "gender" to babyInfo.gender,
                "dob" to babyInfo.dob,
                "birthWeight" to (babyInfo.birthWeightKg * 1000).toInt(),
                "birthHeight" to babyInfo.birthHeightCm
            )
        }
        db.collection("users").document(target)
            .collection("settings").document("profile")
            .set(data, SetOptions.merge())
            .await()
    }

    suspend fun updateWaterCount(uid: String, nextCount: Int) {
        val target = activeTargetUid ?: uid
        val todayIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        db.collection("users").document(target)
            .collection("daily_water").document(todayIso)
            .set(
                hashMapOf("count" to nextCount.coerceIn(0, 20), "updatedAt" to Instant.now().toString()),
                SetOptions.merge()
            ).await()
    }

    suspend fun saveBabyGrowth(
        uid: String,
        gender: String,
        ageMonths: Int,
        weightKg: Double,
        heightCm: Double,
        measuredDate: String,
        notes: String,
        editId: String? = null
    ) {
        val target = activeTargetUid ?: uid
        val payload = hashMapOf<String, Any>(
            "gender" to gender,
            "ageMonths" to ageMonths,
            "weight" to weightKg,
            "height" to heightCm,
            "measuredDate" to measuredDate,
            "timestamp" to "${measuredDate}T08:00:00.000Z",
            "notes" to notes
        )
        val col = db.collection("users").document(target).collection("baby_growth")
        if (editId.isNullOrBlank()) col.add(payload).await() else col.document(editId).set(payload, SetOptions.merge()).await()
    }

    suspend fun saveMotherWeight(uid: String, weightKg: Double, dateStr: String, notes: String) {
        val target = activeTargetUid ?: uid
        val id = "vital_w_${System.currentTimeMillis()}"
        db.collection("users").document(target)
            .collection("health_vitals").document(id)
            .set(
                hashMapOf(
                    "id" to id,
                    "type" to "weight",
                    "datetime" to "${dateStr}T08:00",
                    "weightKg" to weightKg,
                    "notes" to notes
                )
            ).await()
    }

    suspend fun saveBloodPressure(uid: String, sys: Int, dia: Int, notes: String) {
        val target = activeTargetUid ?: uid
        val id = "vital_bp_${System.currentTimeMillis()}"
        val dt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))
        db.collection("users").document(target)
            .collection("health_vitals").document(id)
            .set(hashMapOf("id" to id, "type" to "bp", "datetime" to dt, "systolic" to sys, "diastolic" to dia, "notes" to notes))
            .await()
    }

    suspend fun saveBloodSugar(uid: String, sugar: Double, notes: String) {
        val target = activeTargetUid ?: uid
        val id = "vital_bs_${System.currentTimeMillis()}"
        val dt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"))
        val unit = if (sugar > 20.0) "mg/dL" else "mmol/L"
        db.collection("users").document(target)
            .collection("health_vitals").document(id)
            .set(hashMapOf("id" to id, "type" to "bs", "datetime" to dt, "bloodSugar" to sugar, "unit" to unit, "notes" to notes))
            .await()
    }

    suspend fun toggleVaccine(uid: String, vaccineId: String, done: Boolean) {
        val target = activeTargetUid ?: uid
        val ref = db.collection("users").document(target).collection("immunizations").document(vaccineId)
        if (done) {
            val todayIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            ref.set(hashMapOf("id" to vaccineId, "status" to "completed", "completed" to true, "date" to todayIso), SetOptions.merge()).await()
        } else {
            ref.delete().await()
        }
    }

    suspend fun addFinanceItem(uid: String, category: String, amount: Long, notes: String) {
        val target = activeTargetUid ?: uid
        val todayIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        db.collection("users").document(target)
            .collection("maternity_finance")
            .add(hashMapOf("category" to category, "amount" to amount, "date" to todayIso, "notes" to notes))
            .await()
    }

    suspend fun addAlbumPhoto(
        uid: String,
        imageDataUrl: String,
        category: String,
        note: String,
        driveFileId: String = ""
    ) {
        val target = activeTargetUid ?: uid
        val payload = hashMapOf<String, Any>(
            "image" to imageDataUrl,
            "format" to if (ImageWebpOptimizer.isWebpDataUrl(imageDataUrl)) "webp" else "jpeg",
            "category" to category,
            "note" to note,
            "takenAt" to FieldValue.serverTimestamp(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        if (driveFileId.isNotBlank()) {
            payload["driveFileId"] = driveFileId
            payload["driveAppData"] = true
        }
        db.collection("users").document(target)
            .collection("photos")
            .add(payload)
            .await()
    }

    suspend fun attachDriveFileToPhoto(uid: String, photoId: String, driveFileId: String) {
        if (driveFileId.isBlank()) return
        val target = activeTargetUid ?: uid
        db.collection("users").document(target)
            .collection("photos").document(photoId)
            .set(
                hashMapOf(
                    "driveFileId" to driveFileId,
                    "driveAppData" to true
                ),
                SetOptions.merge()
            )
            .await()
    }

    suspend fun deleteAllUserCloudData(ownUid: String) {
        val userRoot = db.collection("users").document(ownUid)
        val collections = listOf(
            "visits",
            "baby_kicks",
            "maternity_finance",
            "nutrition_diary",
            "health_vitals",
            "baby_growth",
            "daily_water",
            "immunizations",
            "photos",
            "photo_backups",
            "videos",
            "checklist_hospital",
            "baby_journal",
            "settings"
        )
        collections.forEach { colName ->
            val snap = userRoot.collection(colName).get().await()
            if (!snap.isEmpty) {
                snap.documents.chunked(350).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }
            }
        }
        runCatching { userRoot.delete().await() }
    }

    suspend fun deleteCurrentAuthUser() {
        auth.currentUser?.delete()?.await()
    }

    suspend fun migrateAlbumPhotoToWebpWithBackup(
        uid: String,
        photoId: String,
        originalDataUrl: String,
        category: String,
        note: String,
        webpDataUrl: String,
        originalBytes: Int,
        webpBytes: Int
    ) {
        val target = activeTargetUid ?: uid
        val userRoot = db.collection("users").document(target)
        val backupRef = userRoot.collection("photo_backups").document(photoId)
        val existingBackup = backupRef.get().await()
        if (!existingBackup.exists()) {
            backupRef.set(
                hashMapOf(
                    "originalImage" to originalDataUrl,
                    "originalMime" to ImageWebpOptimizer.extractDataUrlMime(originalDataUrl),
                    "originalBytes" to originalBytes,
                    "webpBytes" to webpBytes,
                    "category" to category,
                    "note" to note,
                    "backedUpAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        userRoot.collection("photos").document(photoId)
            .set(
                hashMapOf(
                    "image" to webpDataUrl,
                    "format" to "webp",
                    "migratedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            .await()
    }

    suspend fun migrateAvatarToWebpWithBackup(
        uid: String,
        isBabyAvatar: Boolean,
        originalDataUrl: String,
        webpDataUrl: String
    ) {
        val target = activeTargetUid ?: uid
        val settingsCol = db.collection("users").document(target).collection("settings")
        val backupRef = settingsCol.document("avatar_backup")
        val fieldKey = if (isBabyAvatar) "babyAvatar" else "motherAvatar"
        val existingBackup = backupRef.get().await()
        if (!existingBackup.exists() || existingBackup.getString(fieldKey).isNullOrBlank()) {
            backupRef.set(
                hashMapOf(
                    fieldKey to originalDataUrl,
                    "backedUpAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
        }
        saveModeAvatar(uid, isBabyAvatar, webpDataUrl)
    }

    suspend fun loadCloudPhotoBackups(uid: String): Map<String, String> {
        val target = activeTargetUid ?: uid
        val snap = db.collection("users").document(target).collection("photo_backups").get().await()
        val result = mutableMapOf<String, String>()
        snap.documents.forEach { doc ->
            val orig = doc.getString("originalImage")
            if (!orig.isNullOrBlank()) {
                result[doc.id] = orig
            }
        }
        return result
    }

    suspend fun loadCloudAvatarBackups(uid: String): Pair<String?, String?> {
        val target = activeTargetUid ?: uid
        val snap = db.collection("users").document(target).collection("settings").document("avatar_backup").get().await()
        if (!snap.exists()) return null to null
        return snap.getString("motherAvatar")?.takeIf { it.isNotBlank() } to
            snap.getString("babyAvatar")?.takeIf { it.isNotBlank() }
    }

    suspend fun restoreAlbumPhotoFromBackup(uid: String, photoId: String, originalDataUrl: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target)
            .collection("photos").document(photoId)
            .set(
                hashMapOf(
                    "image" to originalDataUrl,
                    "format" to ImageWebpOptimizer.extractDataUrlMime(originalDataUrl).substringAfter("/", "jpeg"),
                    "restoredAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            .await()
    }

    suspend fun deleteAlbumPhoto(uid: String, photoId: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target).collection("photos").document(photoId).delete().await()
    }

    suspend fun updateAlbumPhotoNote(uid: String, photoId: String, note: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target)
            .collection("photos").document(photoId)
            .set(hashMapOf("note" to note.trim()), SetOptions.merge())
            .await()
    }

    suspend fun updateAlbumPhotosCategory(uid: String, photoIds: List<String>, category: String) {
        if (photoIds.isEmpty()) return
        val target = activeTargetUid ?: uid
        val batch = db.batch()
        val col = db.collection("users").document(target).collection("photos")
        photoIds.forEach { id -> batch.set(col.document(id), hashMapOf("category" to category), SetOptions.merge()) }
        batch.commit().await()
    }

    suspend fun deleteAlbumPhotosBatch(uid: String, photoIds: List<String>) {
        if (photoIds.isEmpty()) return
        val target = activeTargetUid ?: uid
        val batch = db.batch()
        val col = db.collection("users").document(target).collection("photos")
        photoIds.forEach { id -> batch.delete(col.document(id)) }
        batch.commit().await()
    }

    suspend fun saveModeAvatar(uid: String, isBabyAvatar: Boolean, dataUrl: String) {
        val target = activeTargetUid ?: uid
        val docRef = db.collection("users").document(target).collection("settings").document("profile")
        val payload = if (isBabyAvatar) {
            hashMapOf(
                "babyAvatar" to dataUrl,
                "babyInfo" to hashMapOf("avatar" to dataUrl),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        } else {
            hashMapOf(
                "avatar" to dataUrl,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        }
        docRef.set(payload, SetOptions.merge()).await()
    }

    suspend fun addAlbumVideo(uid: String, title: String, youtubeId: String, url: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target)
            .collection("videos")
            .add(
                hashMapOf(
                    "title" to title,
                    "note" to title,
                    "youtubeId" to youtubeId,
                    "url" to url,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    suspend fun saveMotherMedicalProfile(
        uid: String,
        bloodType: String,
        bhyt: String,
        cccd: String,
        phoneWife: String,
        allergy: String
    ) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target)
            .collection("settings").document("profile")
            .set(
                hashMapOf(
                    "bloodType" to bloodType.trim().uppercase(),
                    "bhyt" to bhyt.trim(),
                    "cccd" to cccd.trim(),
                    "phoneWife" to phoneWife.trim(),
                    "allergy" to allergy.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
    }

    suspend fun saveFamilySyncConfig(
        uid: String,
        syncRole: String,
        partnerUid: String,
        partnerName: String
    ) {
        val cleanRole = if (syncRole == "partner") "partner" else "primary"
        val cleanPartnerUid = if (cleanRole == "primary") "" else partnerUid.trim()
        db.collection("users").document(uid)
            .collection("settings").document("profile")
            .set(
                hashMapOf(
                    "syncRole" to cleanRole,
                    "partnerUid" to cleanPartnerUid,
                    "partnerName" to partnerName.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
    }

    suspend fun deleteHealthVital(uid: String, vitalId: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target).collection("health_vitals").document(vitalId).delete().await()
    }

    suspend fun addBabyJournalEntry(
        uid: String,
        type: String,
        amount: Int,
        duration: Int,
        notes: String
    ): String {
        val target = activeTargetUid ?: uid
        val payload = hashMapOf<String, Any>(
            "type" to type,
            "timestamp" to Instant.now().toString(),
            "notes" to notes.trim()
        )
        if (type == "milk_bottle") {
            payload["amount"] = amount
        } else if (type == "milk_breast" || type == "sleep") {
            payload["duration"] = duration
        }
        return db.collection("users").document(target).collection("baby_journal").add(payload).await().id
    }

    suspend fun deleteBabyJournalEntry(uid: String, entryId: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target).collection("baby_journal").document(entryId).delete().await()
    }

    suspend fun addNutritionMeal(
        uid: String,
        datetime: String,
        type: String,
        content: String,
        calories: Int
    ) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target).collection("nutrition_diary")
            .add(
                hashMapOf(
                    "datetime" to datetime,
                    "type" to type,
                    "content" to content.trim(),
                    "calories" to calories,
                    "timestamp" to FieldValue.serverTimestamp()
                )
            ).await()
    }

    suspend fun deleteNutritionMeal(uid: String, mealId: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target).collection("nutrition_diary").document(mealId).delete().await()
    }

    suspend fun deleteFinanceItem(uid: String, txId: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target).collection("maternity_finance").document(txId).delete().await()
    }

    suspend fun deleteAlbumVideo(uid: String, videoId: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target).collection("videos").document(videoId).delete().await()
    }

    suspend fun toggleHospitalBagItem(uid: String, itemId: String, isChecked: Boolean) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target)
            .collection("checklist_hospital").document(itemId)
            .update("isChecked", isChecked)
            .await()
    }

    suspend fun addHospitalBagItem(uid: String, label: String, category: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target)
            .collection("checklist_hospital")
            .add(hashMapOf("label" to label, "category" to category, "isChecked" to false, "isCustom" to true, "createdAt" to FieldValue.serverTimestamp()))
            .await()
    }

    suspend fun addKickSession(uid: String, session: KickSession) {
        val target = activeTargetUid ?: uid
        val nowIso = Instant.now().toString()
        val data = hashMapOf(
            "id" to session.id,
            "date" to LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
            "startTime" to nowIso,
            "endTime" to nowIso,
            "durationMinutes" to session.durationMinutes,
            "kicksCount" to session.kicksCount,
            "status" to session.status,
            "notes" to ""
        )
        db.collection("users").document(target).collection("baby_kicks").document(session.id).set(data).await()
    }

    suspend fun deleteKickSession(uid: String, sessionId: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target).collection("baby_kicks").document(sessionId).delete().await()
    }

    suspend fun addVisitNote(
        uid: String,
        weekNumber: Int,
        title: String,
        note: String,
        isoDate: String = "",
        timeLabel: String = "",
        location: String = "",
        doctorName: String = "",
        costVnd: Long = 0L
    ) {
        val target = activeTargetUid ?: uid
        val safeIsoDate = isoDate.trim().take(10).takeIf { runCatching { LocalDate.parse(it) }.isSuccess }
            ?: LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val cleanLocation = location.trim()
        val data = hashMapOf<String, Any?>(
            "date" to safeIsoDate,
            "time" to timeLabel.trim(),
            "location" to cleanLocation,
            "clinicName" to cleanLocation.ifBlank { title.trim() },
            "title" to title.trim(),
            "doctor" to doctorName.trim(),
            "doctorName" to doctorName.trim(),
            "week" to weekNumber,
            "notes" to note.trim(),
            "totalCost" to costVnd.coerceAtLeast(0L),
            "createdAt" to FieldValue.serverTimestamp(),
            "deletedAt" to null
        )
        db.collection("users").document(target).collection("visits").add(data).await()
    }

    suspend fun softDeleteVisitNote(uid: String, visitId: String) {
        val target = activeTargetUid ?: uid
        db.collection("users").document(target).collection("visits").document(visitId).update("deletedAt", FieldValue.serverTimestamp()).await()
    }

    fun stopListeners() {
        profileListener?.remove(); visitsListener?.remove(); kicksListener?.remove()
        financeListener?.remove(); nutritionListener?.remove(); vitalsListener?.remove()
        growthListener?.remove(); waterListener?.remove(); vaccineListener?.remove()
        photosListener?.remove(); videosListener?.remove(); bagListener?.remove()
        babyJournalListener?.remove()
        profileListener = null; visitsListener = null; kicksListener = null
        financeListener = null; nutritionListener = null; vitalsListener = null
        growthListener = null; waterListener = null; vaccineListener = null
        photosListener = null; videosListener = null; bagListener = null
        babyJournalListener = null
        activeTargetUid = null
        bagSeededForUid = null
    }

    private fun parseFlexibleNumber(raw: Any?): Double {
        return when (raw) {
            is Number -> raw.toDouble()
            is String -> raw.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
            else -> 0.0
        }
    }

    private fun formatTimestampOrDate(raw: Any?): String {
        return when (raw) {
            is Timestamp -> LocalDateTime.ofInstant(raw.toDate().toInstant(), ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            is String -> formatIsoToVi(raw)
            else -> LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        }
    }

    private fun formatIsoToVi(iso: String): String {
        val clean = iso.trim().take(10)
        return runCatching {
            LocalDate.parse(clean).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        }.getOrDefault(clean.ifBlank { "--/--/----" })
    }

    private fun extractEpochMs(raw: Any?): Long {
        return when (raw) {
            is Timestamp -> raw.toDate().time
            is String -> runCatching { Instant.parse(raw).toEpochMilli() }
                .recoverCatching { LocalDate.parse(raw.trim().take(10)).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() }
                .getOrDefault(0L)
            else -> 0L
        }
    }

    private fun extractTimeFromIso(iso: String): String {
        return runCatching {
            val instant = Instant.parse(iso)
            LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("HH:mm"))
        }.getOrDefault("--:--")
    }
}
