package vn.personal.thaikyba.data

data class PregnancyWeek(
    val week: Int,
    val size: String,
    val weight: String,
    val emoji: String,
    val baby: String,
    val mom: String,
    val advice: String,
    val symptoms: List<String>,
    val toDoList: List<String>,
    val detail: List<String>
)

data class FoodItem(
    val name: String,
    val status: String, // "safe" | "limit" | "avoid"
    val desc: String,
    val cat: String, // "rau" | "qua" | "thit" | "khac"
    val calories: Int
)

data class PrecautionItem(
    val category: String, // "folk" | "food" | "activity" | "beauty"
    val title: String,
    val status: String, // "safe" | "limit" | "ban"
    val statusText: String,
    val description: String,
    val folkBelief: String,
    val scienceExplain: String
)

data class CheckupMilestone(
    val week: Int,
    val title: String,
    val desc: String,
    val timeWindow: String,
    val tests: List<String>,
    val screenings: List<String>,
    val preparation: String
)

data class BabyMilestoneData(
    val month: Int,
    val title: String,
    val headline: String,
    val motorGross: List<String>,
    val motorFine: List<String>,
    val sensoryCognitive: List<String>,
    val socialLanguage: List<String>,
    val easyName: String,
    val easyWakeWindow: String,
    val easyNapCount: String,
    val easyNightSleep: String,
    val easyDesc: String,
    val feedingSleep: String,
    val playTips: List<String>,
    val redFlags: List<String>,
    val illustrationKey: String = "",
    val careTips: List<String> = emptyList(),
    val sourceName: String = "",
    val sourceUrl: String = "",
    val youtubeTitle: String = "",
    val youtubeUrl: String = ""
)

data class WhoRecord(
    val m3: Double,
    val m15: Double,
    val m50: Double,
    val m85: Double,
    val m97: Double
)

data class WhoLmsPoint(
    val x: Double, // month (0..120), length/height cm
    val l: Double,
    val m: Double,
    val s: Double
)

data class WhoTables(
    val weightBoys: Map<Int, WhoRecord> = emptyMap(),
    val weightGirls: Map<Int, WhoRecord> = emptyMap(),
    val heightBoys: Map<Int, WhoRecord> = emptyMap(),
    val heightGirls: Map<Int, WhoRecord> = emptyMap(),
    val weightBoysLms: List<WhoLmsPoint> = emptyList(),
    val weightGirlsLms: List<WhoLmsPoint> = emptyList(),
    val heightBoysLms: List<WhoLmsPoint> = emptyList(),
    val heightGirlsLms: List<WhoLmsPoint> = emptyList(),
    val heightStandingBoysLms: List<WhoLmsPoint> = emptyList(),
    val heightStandingGirlsLms: List<WhoLmsPoint> = emptyList(),
    val wflBoysLms: List<WhoLmsPoint> = emptyList(),
    val wflGirlsLms: List<WhoLmsPoint> = emptyList(),
    val wfhBoysLms: List<WhoLmsPoint> = emptyList(),
    val wfhGirlsLms: List<WhoLmsPoint> = emptyList(),
    val bmiBoysLms: List<WhoLmsPoint> = emptyList(),
    val bmiGirlsLms: List<WhoLmsPoint> = emptyList()
)

enum class GrowthStandardMode(val shortLabel: String, val fullLabel: String) {
    VIETNAM_MOH("Bộ Y tế VN", "Chuẩn Bộ Y tế Việt Nam (Z-score SD)"),
    WHO_PERCENTILE("WHO Quốc tế", "Chuẩn WHO Quốc tế (Bách phân vị)")
}

data class PercentileAnalysis(
    val shortBadge: String,
    val label: String,
    val colorHex: Long,
    val desc: String,
    val zScore: Double? = null,
    val percentile: Double? = null
)

data class BabyGrowthAssessment(
    val exactAgeMonths: Double,
    val ageLabel: String,
    val missingDobWarning: Boolean = false,
    val weightAnalysis: PercentileAnalysis? = null,
    val lengthAnalysis: PercentileAnalysis? = null,
    val proportionAnalysis: PercentileAnalysis? = null,
    val weightRefSummary: String = "",
    val lengthRefSummary: String = "",
    val vnMilestoneNote: String? = null,
    val weightBand: Triple<Double, Double, Double>? = null, // (-2SD, TB, +2SD)
    val heightBand: Triple<Double, Double, Double>? = null, // (-2SD, TB, +2SD)
    val isStandingMeasurement: Boolean = false,
    val proportionKindLabel: String = "CN/Dài"
)

data class WhoReferenceRow(
    val ageMonths: Int,
    val ageLabel: String,
    val groupKey: String, // "infant" | "toddler" | "preschool" | "school"
    val isStanding: Boolean,
    val weightNeg2Sd: Double,
    val weightMedian: Double,
    val weightPos2Sd: Double,
    val heightNeg2Sd: Double,
    val heightMedian: Double,
    val heightPos2Sd: Double
)

data class VaccineItem(
    val id: String,
    val name: String,
    val ageGroup: String,
    val disease: String,
    val description: String
)

data class ThaiGiaoStory(
    val id: Int,
    val title: String,
    val summary: String,
    val content: String
)

data class HospitalBagItem(
    val id: String,
    val label: String,
    val category: String, // "giay-to" | "cho-me" | "cho-be" | "khac"
    val isChecked: Boolean = false
)

data class NewbornCareGuide(
    val id: String,
    val category: String, // "feeding" | "hygiene" | "safety" | "mother"
    val title: String,
    val badge: String,
    val summary: String,
    val keyPoints: List<String>,
    val warningSigns: List<String> = emptyList(),
    val illustrationKey: String = "",
    val secondaryIllustrationKey: String = "",
    val actionSteps: List<String> = emptyList(),
    val sourceName: String = "",
    val sourceUrl: String = "",
    val youtubeTitle: String = "",
    val youtubeUrl: String = ""
)

data class PediatricDiseaseItem(
    val id: String,
    val name: String,
    val badge: String,
    val category: String, // "respiratory_fever" | "digestive" | "skin_oral"
    val ageRisk: String,
    val summary: String,
    val symptoms: List<String>,
    val homeCareSteps: List<String>,
    val avoidActions: List<String>,
    val redFlags: List<String>,
    val illustrationKey: String = "",
    val secondaryIllustrationKey: String = "",
    val sourceName: String = "",
    val sourceUrl: String = "",
    val youtubeTitle: String = "",
    val youtubeUrl: String = ""
)

data class UnifiedSearchResult(
    val id: String,
    val kind: String, // "week" | "food" | "precaution" | "milestone" | "vaccine" | "newborn" | "story" | "disease"
    val title: String,
    val subtitle: String,
    val badge: String,
    val payloadInt: Int = 0
)

enum class AppThemeMode { SYSTEM, LIGHT, DARK }

data class BabyJournalEntry(
    val id: String,
    val type: String, // "milk_bottle" | "milk_breast" | "sleep" | "diaper"
    val timestamp: String,
    val amount: Int = 0, // ml
    val duration: Int = 0, // phút
    val notes: String = ""
)

data class NutritionMealEntry(
    val id: String,
    val datetime: String, // YYYY-MM-DDTHH:mm
    val type: String, // "sang" | "trua" | "chieu" | "toi" | "phu"
    val content: String,
    val calories: Int = 0
)

data class AlbumPhoto(
    val id: String,
    val imageDataUrl: String,
    val category: String, // "sieu-am" | "don-thuoc" | "khac"
    val note: String,
    val dateLabel: String,
    val createdAtMs: Long = 0L,
    val driveFileId: String = "",
    val driveSynced: Boolean = false
)

data class AlbumVideo(
    val id: String,
    val title: String,
    val youtubeId: String,
    val url: String,
    val dateLabel: String
)

data class ThaiKyDataset(
    val weeks: List<PregnancyWeek>,
    val foods: List<FoodItem>,
    val precautions: List<PrecautionItem>,
    val milestones: List<CheckupMilestone>,
    val quotes: List<String>,
    val babyMilestones: List<BabyMilestoneData> = emptyList(),
    val whoTables: WhoTables = WhoTables(),
    val vaccines: List<VaccineItem> = emptyList(),
    val stories: List<ThaiGiaoStory> = emptyList(),
    val hospitalBagDefaults: List<HospitalBagItem> = emptyList(),
    val newbornGuides: List<NewbornCareGuide> = emptyList(),
    val pediatricDiseases: List<PediatricDiseaseItem> = emptyList()
)

data class BabyInfo(
    val name: String = "Em bé đáng yêu",
    val gender: String = "girl", // "boy" | "girl" | "twins"
    val dob: String = "", // YYYY-MM-DD
    val birthWeightKg: Double = 0.0,
    val birthHeightCm: Double = 0.0
)

data class BabyAgeDetails(
    val months: Int,
    val days: Int,
    val totalDays: Int,
    val totalWeeks: Int,
    val ageDisplay: String
)

data class GrowthEntry(
    val id: String,
    val gender: String = "girl",
    val ageMonths: Int = 0,
    val weight: Double = 0.0,
    val height: Double = 0.0,
    val measuredDate: String = "", // YYYY-MM-DD
    val displayDate: String = "", // dd/MM/yyyy
    val weightDeltaKg: Double? = null,
    val heightDeltaCm: Double? = null,
    val notes: String = "",
    val isBirthBaseline: Boolean = false,
    val exactAgeMonths: Double = ageMonths.toDouble()
)

data class MotherWeightLog(
    val id: String,
    val datetime: String,
    val weightKg: Double,
    val notes: String = ""
)

data class HealthVitalItem(
    val id: String,
    val type: String, // "bp" | "bs" | "weight"
    val datetime: String,
    val systolic: Int = 0,
    val diastolic: Int = 0,
    val bloodSugar: Double = 0.0,
    val sugarUnit: String = "mmol/L",
    val weightKg: Double = 0.0,
    val notes: String = ""
)

data class FinanceTx(
    val id: String,
    val category: String,
    val amount: Long,
    val date: String,
    val notes: String
)

data class PregnancyProfile(
    val motherName: String = "Mẹ bầu xinh đẹp",
    val dueEpochDay: Long? = null,
    val appMode: String = "pregnancy", // "pregnancy" | "postpartum"
    val avatarBase64: String = "",
    val babyAvatarBase64: String = "",
    val weightBeforeKg: Double = 0.0,
    val babyInfo: BabyInfo = BabyInfo(),
    val motherWeightGainKg: String = "",
    val examCostVnd: Long = 0L,
    val shoppingCostVnd: Long = 0L,
    val lastMealSummary: String = "",
    val menuConfig: List<String> = emptyList(),
    val bloodType: String = "",
    val bhyt: String = "",
    val cccd: String = "",
    val phoneWife: String = "",
    val allergy: String = "",
    val syncRole: String = "primary",
    val partnerUid: String = "",
    val partnerName: String = ""
) {
    fun activeAvatarBase64(): String {
        return if (appMode == "postpartum") {
            babyAvatarBase64.ifBlank { avatarBase64 }
        } else {
            avatarBase64
        }
    }
}

data class PregnancyProgress(
    val currentWeek: Int,
    val dayInWeek: Int,
    val daysRemaining: Long,
    val trimester: Int,
    val progressFraction: Float,
    val dueDateFormatted: String
)

data class KickSession(
    val id: String,
    val dateLabel: String,
    val timeLabel: String,
    val durationMinutes: Int,
    val kicksCount: Int,
    val status: String // "normal" | "low"
)

data class VisitNote(
    val id: String,
    val dateLabel: String,
    val weekNumber: Int,
    val title: String,
    val note: String,
    val timeLabel: String = "",
    val location: String = "",
    val doctorName: String = "",
    val costVnd: Long = 0L,
    val visitIsoDate: String = ""
)
