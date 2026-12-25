package vn.personal.thaikyba.data

import java.text.Normalizer
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object PregnancyCalculator {
    private const val FULL_TERM_DAYS = 280L
    private val VN_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    fun dueEpochDayFromWeek(currentWeek: Int, today: LocalDate = LocalDate.now()): Long {
        val clampedWeek = currentWeek.coerceIn(1, 42)
        val elapsedDays = (clampedWeek - 1) * 7L
        return today.minusDays(elapsedDays).plusDays(FULL_TERM_DAYS).toEpochDay()
    }

    fun dueEpochDayFromLmp(lmpDate: LocalDate): Long {
        return lmpDate.plusDays(FULL_TERM_DAYS).toEpochDay()
    }

    fun dueEpochDayFromIsoLmp(lmpIso: String?): Long? {
        if (lmpIso.isNullOrBlank()) return null
        return runCatching {
            val lmpDate = LocalDate.parse(lmpIso.trim().take(10))
            dueEpochDayFromLmp(lmpDate)
        }.getOrNull()
    }

    fun isoLmpFromDueEpochDay(dueEpochDay: Long): String {
        return LocalDate.ofEpochDay(dueEpochDay)
            .minusDays(FULL_TERM_DAYS)
            .format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    fun calculateProgress(dueEpochDay: Long?, today: LocalDate = LocalDate.now()): PregnancyProgress {
        val resolvedDue = if (dueEpochDay != null) {
            LocalDate.ofEpochDay(dueEpochDay)
        } else {
            today.plusWeeks(28)
        }
        val lmp = resolvedDue.minusDays(FULL_TERM_DAYS)
        val elapsedDays = ChronoUnit.DAYS.between(lmp, today).coerceAtLeast(0L)
        val week = ((elapsedDays / 7L).toInt() + 1).coerceIn(1, 42)
        val dayInWeek = (elapsedDays % 7L).toInt()
        val remaining = ChronoUnit.DAYS.between(today, resolvedDue).coerceAtLeast(0L)
        val trimester = when {
            week <= 13 -> 1
            week <= 27 -> 2
            else -> 3
        }
        val fraction = min(1f, max(0f, elapsedDays.toFloat() / FULL_TERM_DAYS.toFloat()))
        return PregnancyProgress(
            currentWeek = week,
            dayInWeek = dayInWeek,
            daysRemaining = remaining,
            trimester = trimester,
            progressFraction = fraction,
            dueDateFormatted = resolvedDue.format(VN_DATE_FORMAT)
        )
    }

    fun computeBabyAgeDetails(dobIso: String?, today: LocalDate = LocalDate.now()): BabyAgeDetails? {
        if (dobIso.isNullOrBlank()) return null
        val dob = runCatching { LocalDate.parse(dobIso.trim().take(10)) }.getOrNull() ?: return null
        val totalDays = ChronoUnit.DAYS.between(dob, today).coerceAtLeast(0L).toInt()
        val totalWeeks = totalDays / 7
        val period = if (today.isAfter(dob)) Period.between(dob, today) else Period.ZERO
        val months = period.years * 12 + period.months
        val days = period.days
        val display = if (months == 0) {
            "$totalDays ngày tuổi ($totalWeeks tuần)"
        } else {
            "$months tháng $days ngày tuổi ($totalWeeks tuần)"
        }
        return BabyAgeDetails(
            months = months,
            days = days,
            totalDays = totalDays,
            totalWeeks = totalWeeks,
            ageDisplay = display
        )
    }

    fun computeAgeMonthsAtDate(dobIso: String?, measureDateIso: String?): Int {
        if (dobIso.isNullOrBlank() || measureDateIso.isNullOrBlank()) return 0
        val dob = runCatching { LocalDate.parse(dobIso.trim().take(10)) }.getOrNull() ?: return 0
        val measure = runCatching { LocalDate.parse(measureDateIso.trim().take(10)) }.getOrNull() ?: return 0
        val diffDays = ChronoUnit.DAYS.between(dob, measure).coerceAtLeast(0L)
        return (diffDays / 30.4375).roundToInt().coerceIn(0, 24)
    }

    fun analyzeWhoPercentile(
        value: Double,
        tables: WhoTables,
        gender: String,
        ageMonths: Int,
        isWeight: Boolean
    ): PercentileAnalysis? {
        if (value <= 0.0) return null
        val map = when {
            isWeight && (gender == "boy" || gender == "male") -> tables.weightBoys
            isWeight -> tables.weightGirls
            gender == "boy" || gender == "male" -> tables.heightBoys
            else -> tables.heightGirls
        }
        val ref = map[ageMonths.coerceIn(0, 24)] ?: return null
        return when {
            value <= ref.m3 -> PercentileAnalysis(
                shortBadge = "< 3rd",
                label = "Dưới 3rd",
                colorHex = 0xFFEF4444L,
                desc = if (isWeight) "Cần theo dõi thêm cân nặng của bé." else "Chiều cao thấp hơn chuẩn, cần bổ sung dinh dưỡng."
            )
            value <= ref.m15 -> PercentileAnalysis(
                shortBadge = "3rd-15th",
                label = "Cận dưới",
                colorHex = 0xFFF59E0BL,
                desc = "Ở ngưỡng cận dưới chuẩn WHO."
            )
            value <= ref.m85 -> PercentileAnalysis(
                shortBadge = "Chuẩn WHO",
                label = "Đạt chuẩn WHO",
                colorHex = 0xFF10B981L,
                desc = "Chỉ số nằm trong khoảng phát triển khỏe mạnh chuẩn WHO."
            )
            value <= ref.m97 -> PercentileAnalysis(
                shortBadge = "85th-97th",
                label = "Cận trên",
                colorHex = 0xFF3B82F6L,
                desc = "Bé phát triển tốt ở ngưỡng trên chuẩn WHO."
            )
            else -> PercentileAnalysis(
                shortBadge = "> 97th",
                label = "Vượt chuẩn",
                colorHex = 0xFFA855F7L,
                desc = "Vượt ngưỡng 97th chuẩn WHO."
            )
        }
    }

    fun formatSignedWeightDelta(deltaKg: Double?): String {
        if (deltaKg == null || deltaKg.isNaN()) return "--"
        if (abs(deltaKg) < 0.001) return "0 g"
        val sign = if (deltaKg > 0) "+" else "-"
        val absKg = abs(deltaKg)
        return if (absKg < 1.0) {
            "$sign${(absKg * 1000).roundToInt()} g"
        } else {
            "$sign${String.format(Locale.US, "%.2f", absKg).trimEnd('0').trimEnd('.')} kg"
        }
    }

    fun formatSignedCmDelta(deltaCm: Double?): String {
        if (deltaCm == null || deltaCm.isNaN()) return "--"
        if (abs(deltaCm) < 0.05) return "0 cm"
        val sign = if (deltaCm > 0) "+" else "-"
        return "$sign${String.format(Locale.US, "%.1f", abs(deltaCm))} cm"
    }

    fun evaluateKickStatus(kicksCount: Int, durationMinutes: Int): String {
        val safeDuration = durationMinutes.coerceAtLeast(1)
        val ratio = kicksCount.toDouble() / safeDuration.toDouble()
        return if (ratio >= (4.0 / 60.0)) "normal" else "low"
    }

    fun normalizeVietnamese(input: String): String {
        val replaced = input
            .replace('đ', 'd')
            .replace('Đ', 'D')
        val decomposed = Normalizer.normalize(replaced, Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()
            .trim()
    }

    fun filterFoods(
        foods: List<FoodItem>,
        query: String,
        statusFilter: String = "all"
    ): List<FoodItem> {
        val normalizedQuery = normalizeVietnamese(query)
        return foods.filter { item ->
            val matchesStatus = statusFilter == "all" || item.status == statusFilter
            val matchesQuery = normalizedQuery.isEmpty() ||
                normalizeVietnamese(item.name).contains(normalizedQuery) ||
                normalizeVietnamese(item.desc).contains(normalizedQuery)
            matchesStatus && matchesQuery
        }
    }

    fun searchKnowledge(
        query: String,
        weeks: List<PregnancyWeek>,
        foods: List<FoodItem>,
        precautions: List<PrecautionItem>,
        babyMilestones: List<BabyMilestoneData>,
        vaccines: List<VaccineItem>,
        newbornGuides: List<NewbornCareGuide>,
        stories: List<ThaiGiaoStory>,
        pediatricDiseases: List<PediatricDiseaseItem> = emptyList()
    ): List<UnifiedSearchResult> {
        val q = normalizeVietnamese(query)
        if (q.isBlank()) return emptyList()
        val results = mutableListOf<UnifiedSearchResult>()

        pediatricDiseases.forEach { d ->
            val blob = "${d.name} ${d.summary} ${d.symptoms.joinToString(" ")} ${d.homeCareSteps.joinToString(" ")} ${d.redFlags.joinToString(" ")}"
            if (normalizeVietnamese(blob).contains(q)) {
                results.add(
                    UnifiedSearchResult(
                        id = "dis_${d.id}",
                        kind = "disease",
                        title = d.name,
                        subtitle = d.summary,
                        badge = d.badge.ifBlank { "Bệnh trẻ em" }
                    )
                )
            }
        }

        newbornGuides.forEach { g ->
            val blob = "${g.title} ${g.summary} ${g.keyPoints.joinToString(" ")} ${g.actionSteps.joinToString(" ")} ${g.warningSigns.joinToString(" ")}"
            if (normalizeVietnamese(blob).contains(q)) {
                results.add(
                    UnifiedSearchResult(
                        id = "nb_${g.id}",
                        kind = "newborn",
                        title = g.title,
                        subtitle = g.summary,
                        badge = g.badge
                    )
                )
            }
        }

        foods.forEach { f ->
            if (normalizeVietnamese("${f.name} ${f.desc}").contains(q)) {
                val label = when (f.status) {
                    "safe" -> "Nên ăn"
                    "limit" -> "Hạn chế"
                    else -> "Tránh"
                }
                results.add(
                    UnifiedSearchResult(
                        id = "food_${f.name}",
                        kind = "food",
                        title = f.name,
                        subtitle = f.desc,
                        badge = "$label · ${f.calories} kcal"
                    )
                )
            }
        }

        precautions.forEach { p ->
            if (normalizeVietnamese("${p.title} ${p.description} ${p.scienceExplain}").contains(q)) {
                results.add(
                    UnifiedSearchResult(
                        id = "prec_${p.title}",
                        kind = "precaution",
                        title = p.title,
                        subtitle = p.scienceExplain.ifBlank { p.description },
                        badge = p.statusText
                    )
                )
            }
        }

        babyMilestones.forEach { m ->
            val blob = "${m.title} ${m.headline} ${m.feedingSleep} ${m.motorGross.joinToString(" ")} ${m.careTips.joinToString(" ")}"
            if (normalizeVietnamese(blob).contains(q)) {
                results.add(
                    UnifiedSearchResult(
                        id = "bm_${m.month}",
                        kind = "milestone",
                        title = m.title,
                        subtitle = m.headline,
                        badge = "Tháng ${m.month}",
                        payloadInt = m.month
                    )
                )
            }
        }

        vaccines.forEach { v ->
            if (normalizeVietnamese("${v.name} ${v.disease} ${v.ageGroup}").contains(q)) {
                results.add(
                    UnifiedSearchResult(
                        id = "vac_${v.id}",
                        kind = "vaccine",
                        title = v.name,
                        subtitle = "${v.ageGroup} · Phòng ${v.disease}",
                        badge = "Vắc-xin"
                    )
                )
            }
        }

        weeks.forEach { w ->
            val blob = "tuan ${w.week} ${w.size} ${w.baby} ${w.mom} ${w.advice}"
            if (normalizeVietnamese(blob).contains(q)) {
                results.add(
                    UnifiedSearchResult(
                        id = "week_${w.week}",
                        kind = "week",
                        title = "Tuần thai ${w.week} (${w.size})",
                        subtitle = w.baby,
                        badge = "Tuần ${w.week}",
                        payloadInt = w.week
                    )
                )
            }
        }

        stories.forEach { s ->
            if (normalizeVietnamese("${s.title} ${s.summary}").contains(q)) {
                results.add(
                    UnifiedSearchResult(
                        id = "story_${s.id}",
                        kind = "story",
                        title = s.title,
                        subtitle = s.summary,
                        badge = "Thai giáo",
                        payloadInt = s.id
                    )
                )
            }
        }

        return results.take(40)
    }

    fun formatRelativeTimeAgo(timestampIso: String, nowMs: Long = System.currentTimeMillis()): String? {
        if (timestampIso.isBlank()) return null
        val epochMs = runCatching { java.time.Instant.parse(timestampIso).toEpochMilli() }.getOrNull() ?: return null
        val diffMin = ((nowMs - epochMs) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 1L -> "vừa xong"
            diffMin < 60L -> "$diffMin phút trước"
            diffMin < 1440L -> {
                val h = diffMin / 60L
                val m = diffMin % 60L
                if (m == 0L) "$h giờ trước" else "${h}h ${m}p trước"
            }
            else -> "${diffMin / 1440L} ngày trước"
        }
    }

    fun recommendedNewbornGuideId(babyAge: BabyAgeDetails?): String {
        val days = babyAge?.totalDays ?: return "stomach_volume"
        return when {
            days <= 7 -> "stomach_volume"
            days <= 21 -> "umbilical_cord"
            days <= 90 -> "safe_sleep"
            else -> "milk_storage"
        }
    }

    fun extractYouTubeId(rawUrl: String): String? {
        val clean = rawUrl.trim()
        if (clean.isBlank()) return null
        if (clean.matches(Regex("^[A-Za-z0-9_-]{11}$"))) return clean
        val regex = Regex("""^.*(?:youtu\.be/|youtube\.com/(?:v/|u/\w/|embed/|live/|shorts/|watch\?(?:.*&)?v=))([A-Za-z0-9_-]{11}).*""")
        return regex.find(clean)?.groupValues?.getOrNull(1)
    }

    fun youtubeThumbnailUrl(youtubeId: String, highQuality: Boolean = true): String? {
        val id = youtubeId.trim()
        if (!id.matches(Regex("^[A-Za-z0-9_-]{11}$"))) return null
        val variant = if (highQuality) "hqdefault.jpg" else "mqdefault.jpg"
        return "https://img.youtube.com/vi/$id/$variant"
    }

    fun maskSensitiveCode(raw: String, visibleEnd: Int = 4): String {
        val clean = raw.trim()
        if (clean.isEmpty()) return "Chưa cập nhật"
        if (clean.length <= visibleEnd) return "•".repeat(clean.length)
        val prefixKeep = if (clean.length >= 9) 3 else 0
        val maskedLen = (clean.length - prefixKeep - visibleEnd).coerceAtLeast(3)
        return clean.take(prefixKeep) + "•".repeat(maskedLen) + clean.takeLast(visibleEnd)
    }
}
