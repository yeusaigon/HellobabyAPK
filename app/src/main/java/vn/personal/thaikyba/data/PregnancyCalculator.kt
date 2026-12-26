package vn.personal.thaikyba.data

import java.text.Normalizer
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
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
        val exact = computeExactAgeMonths(dobIso, measureDateIso) ?: return 0
        return kotlin.math.floor(exact + 1e-6).toInt().coerceIn(0, 24)
    }

    /**
     * Tính số tháng tuổi chính xác đến từng ngày (`diffDays / 30.4375`),
     * trả về `null` nếu thiếu hoặc sai định dạng ngày sinh.
     */
    fun computeExactAgeMonths(dobIso: String?, measureDateIso: String?): Double? {
        if (dobIso.isNullOrBlank() || measureDateIso.isNullOrBlank()) return null
        val dob = runCatching { LocalDate.parse(dobIso.trim().take(10)) }.getOrNull() ?: return null
        val measure = runCatching { LocalDate.parse(measureDateIso.trim().take(10)) }.getOrNull() ?: return null
        val diffDays = ChronoUnit.DAYS.between(dob, measure).coerceAtLeast(0L)
        return (diffDays.toDouble() / 30.4375).coerceIn(0.0, 24.0)
    }

    fun formatAgeAtMeasurement(dobIso: String?, measureDateIso: String?, fallbackAgeMonths: Int = 0): String {
        val dob = dobIso?.trim()?.take(10)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val measure = measureDateIso?.trim()?.take(10)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        if (dob == null || measure == null) {
            return if (fallbackAgeMonths <= 0) "Sơ sinh" else "$fallbackAgeMonths tháng"
        }
        val totalDays = ChronoUnit.DAYS.between(dob, measure).coerceAtLeast(0L).toInt()
        if (totalDays == 0) return "Lúc chào đời"
        val period = if (measure.isAfter(dob)) Period.between(dob, measure) else Period.ZERO
        val months = period.years * 12 + period.months
        val days = period.days
        return when {
            months == 0 -> "$totalDays ngày tuổi"
            days == 0 -> "$months tháng tuổi"
            else -> "$months tháng $days ngày"
        }
    }

    fun interpolateLms(points: List<WhoLmsPoint>, x: Double): WhoLmsPoint? {
        if (points.isEmpty()) return null
        if (points.size == 1 || x <= points.first().x) return points.first()
        if (x >= points.last().x) return points.last()
        for (i in 0 until points.lastIndex) {
            val a = points[i]
            val b = points[i + 1]
            if (x >= a.x && x <= b.x) {
                val span = b.x - a.x
                if (span <= 1e-9) return a
                val t = ((x - a.x) / span).coerceIn(0.0, 1.0)
                return WhoLmsPoint(
                    x = x,
                    l = a.l + (b.l - a.l) * t,
                    m = a.m + (b.m - a.m) * t,
                    s = a.s + (b.s - a.s) * t
                )
            }
        }
        return points.last()
    }

    fun computeLmsZScore(value: Double, l: Double, m: Double, s: Double): Double? {
        if (value <= 0.0 || m <= 0.0 || s <= 0.0) return null
        return if (abs(l) < 1e-6) {
            ln(value / m) / s
        } else {
            ((value / m).pow(l) - 1.0) / (l * s)
        }
    }

    fun valueAtLmsZScore(z: Double, l: Double, m: Double, s: Double): Double {
        if (m <= 0.0 || s <= 0.0) return m
        return if (abs(l) < 1e-6) {
            m * exp(s * z)
        } else {
            m * (1.0 + l * s * z).coerceAtLeast(0.01).pow(1.0 / l)
        }
    }

    fun normalCdfPercent(z: Double): Double {
        val t = 1.0 / (1.0 + 0.2316419 * abs(z))
        val poly = t * (0.319381530 + t * (-0.356563782 + t * (1.781477937 + t * (-1.821255978 + t * 1.330274429))))
        val pdf = exp(-0.5 * z * z) / 2.5066282746310002
        val cdf = if (z >= 0.0) 1.0 - pdf * poly else pdf * poly
        return (cdf * 100.0).coerceIn(0.1, 99.9)
    }

    fun computeWeightReferenceBand(
        tables: WhoTables,
        gender: String,
        exactAgeMonths: Double
    ): Triple<Double, Double, Double>? {
        val isBoy = gender == "boy" || gender == "male"
        val lmsList = if (isBoy) tables.weightBoysLms else tables.weightGirlsLms
        val pt = interpolateLms(lmsList, exactAgeMonths)
        if (pt != null) {
            return Triple(
                valueAtLmsZScore(-2.0, pt.l, pt.m, pt.s),
                pt.m,
                valueAtLmsZScore(2.0, pt.l, pt.m, pt.s)
            )
        }
        val legacyMap = if (isBoy) tables.weightBoys else tables.weightGirls
        val clamped = exactAgeMonths.coerceIn(0.0, 24.0)
        val lo = kotlin.math.floor(clamped).toInt()
        val hi = kotlin.math.ceil(clamped).toInt()
        val a = legacyMap[lo] ?: legacyMap[hi] ?: return null
        val b = legacyMap[hi] ?: a
        val t = clamped - lo
        return Triple(
            a.m3 + (b.m3 - a.m3) * t,
            a.m50 + (b.m50 - a.m50) * t,
            a.m97 + (b.m97 - a.m97) * t
        )
    }

    fun computeLengthReferenceBand(
        tables: WhoTables,
        gender: String,
        exactAgeMonths: Double
    ): Triple<Double, Double, Double>? {
        val isBoy = gender == "boy" || gender == "male"
        val lmsList = if (isBoy) tables.heightBoysLms else tables.heightGirlsLms
        val pt = interpolateLms(lmsList, exactAgeMonths)
        if (pt != null) {
            return Triple(
                valueAtLmsZScore(-2.0, pt.l, pt.m, pt.s),
                pt.m,
                valueAtLmsZScore(2.0, pt.l, pt.m, pt.s)
            )
        }
        val legacyMap = if (isBoy) tables.heightBoys else tables.heightGirls
        val clamped = exactAgeMonths.coerceIn(0.0, 24.0)
        val lo = kotlin.math.floor(clamped).toInt()
        val hi = kotlin.math.ceil(clamped).toInt()
        val a = legacyMap[lo] ?: legacyMap[hi] ?: return null
        val b = legacyMap[hi] ?: a
        val t = clamped - lo
        return Triple(
            a.m3 + (b.m3 - a.m3) * t,
            a.m50 + (b.m50 - a.m50) * t,
            a.m97 + (b.m97 - a.m97) * t
        )
    }

    private fun estimateZFromLegacyRecord(value: Double, rec: WhoRecord): Double {
        return when {
            value <= rec.m3 -> {
                val span = (rec.m15 - rec.m3).coerceAtLeast(0.1)
                -2.0 - (rec.m3 - value) / span
            }
            value <= rec.m15 -> -2.0 + (value - rec.m3) / (rec.m15 - rec.m3).coerceAtLeast(0.1)
            value <= rec.m50 -> -1.0 + (value - rec.m15) / (rec.m50 - rec.m15).coerceAtLeast(0.1)
            value <= rec.m85 -> (value - rec.m50) / (rec.m85 - rec.m50).coerceAtLeast(0.1)
            value <= rec.m97 -> 1.0 + (value - rec.m85) / (rec.m97 - rec.m85).coerceAtLeast(0.1)
            else -> 2.0 + (value - rec.m97) / (rec.m97 - rec.m85).coerceAtLeast(0.1)
        }
    }

    private fun formatZLabel(z: Double): String =
        String.format(Locale.US, "%+.2f SD", z)

    private fun classifyByStandard(
        z: Double,
        isWeight: Boolean,
        isProportion: Boolean,
        mode: GrowthStandardMode,
        wflZ: Double? = null
    ): PercentileAnalysis {
        val pct = normalCdfPercent(z)
        if (mode == GrowthStandardMode.WHO_PERCENTILE) {
            val pctBadge = if (pct < 1.0) "< 1st" else "P${pct.roundToInt().coerceIn(1, 99)}"
            return when {
                z < -3.0 -> PercentileAnalysis(
                    shortBadge = "< -3 SD ($pctBadge)",
                    label = if (isProportion) "Severe wasting" else if (isWeight) "Dưới -3 SD" else "Thấp còi nặng",
                    colorHex = 0xFFDC2626L,
                    desc = "Dưới -3 SD ($pctBadge WHO). Cần kiểm tra dinh dưỡng / nhi khoa sớm.",
                    zScore = z,
                    percentile = pct
                )
                z < -2.0 -> PercentileAnalysis(
                    shortBadge = "$pctBadge (< -2 SD)",
                    label = if (isProportion) "Gầy còm vừa" else if (isWeight) "Dưới chuẩn (-2 SD)" else "Thấp so với tuổi",
                    colorHex = 0xFFEA580CL,
                    desc = "Nằm dưới -2 SD WHO ($pctBadge). Cần theo dõi sát tốc độ tăng trưởng.",
                    zScore = z,
                    percentile = pct
                )
                z <= 2.0 -> {
                    val badge = if (z in -1.0..1.0) "Chuẩn WHO" else "$pctBadge · Đạt chuẩn"
                    PercentileAnalysis(
                        shortBadge = badge,
                        label = "Bình thường ($pctBadge)",
                        colorHex = if (z in -1.0..1.0) 0xFF10B981L else 0xFF0D9488L,
                        desc = "Nằm trong vùng bình thường -2 SD đến +2 SD của WHO ($pctBadge, ${formatZLabel(z)}).",
                        zScore = z,
                        percentile = pct
                    )
                }
                z <= 3.0 -> PercentileAnalysis(
                    shortBadge = "$pctBadge (> +2 SD)",
                    label = if (isProportion) "Nguy cơ thừa cân" else "Trên +2 SD",
                    colorHex = 0xFFD97706L,
                    desc = if (isWeight && wflZ != null && wflZ <= 2.0) {
                        "Cân nặng > +2 SD ($pctBadge) nhưng cân đối với chiều dài (${formatZLabel(wflZ)})."
                    } else {
                        "Vượt +2 SD chuẩn WHO ($pctBadge, ${formatZLabel(z)})."
                    },
                    zScore = z,
                    percentile = pct
                )
                else -> PercentileAnalysis(
                    shortBadge = "$pctBadge (> +3 SD)",
                    label = if (isProportion) "Thừa cân / Béo phì" else "Vượt +3 SD",
                    colorHex = 0xFF9333EAL,
                    desc = "Vượt +3 SD chuẩn WHO ($pctBadge, ${formatZLabel(z)}).",
                    zScore = z,
                    percentile = pct
                )
            }
        }

        // VIETNAM_MOH (Bộ Y tế Việt Nam / Viện Dinh dưỡng Quốc gia — QĐ 3777/QĐ-BYT & Sổ Bà mẹ - Trẻ em)
        if (isProportion) {
            return when {
                z < -3.0 -> PercentileAnalysis(
                    shortBadge = "< -3 SD",
                    label = "Gầy còm nặng",
                    colorHex = 0xFFDC2626L,
                    desc = "Cân nặng theo chiều dài < -3 SD (${formatZLabel(z)}): suy dinh dưỡng cấp nặng, cần đi khám ngay.",
                    zScore = z,
                    percentile = pct
                )
                z < -2.0 -> PercentileAnalysis(
                    shortBadge = "-3..-2 SD",
                    label = "Gầy còm vừa",
                    colorHex = 0xFFEA580CL,
                    desc = "Cân nặng theo chiều dài < -2 SD (${formatZLabel(z)}): có dấu hiệu gầy còm cấp tính.",
                    zScore = z,
                    percentile = pct
                )
                z <= 2.0 -> PercentileAnalysis(
                    shortBadge = "Cân đối",
                    label = "Cân đối Bộ Y tế",
                    colorHex = 0xFF10B981L,
                    desc = "Tỷ lệ Cân nặng / Chiều dài đạt chuẩn cân đối (${formatZLabel(z)}).",
                    zScore = z,
                    percentile = pct
                )
                z <= 3.0 -> PercentileAnalysis(
                    shortBadge = "+2..+3 SD",
                    label = "Thừa cân",
                    colorHex = 0xFFD97706L,
                    desc = "Cân nặng theo chiều dài từ +2 đến +3 SD (${formatZLabel(z)}): ngưỡng thừa cân theo Bộ Y tế VN.",
                    zScore = z,
                    percentile = pct
                )
                else -> PercentileAnalysis(
                    shortBadge = "> +3 SD",
                    label = "Béo phì",
                    colorHex = 0xFFBE185DL,
                    desc = "Cân nặng theo chiều dài > +3 SD (${formatZLabel(z)}): cảnh báo béo phì, cần tư vấn dinh dưỡng.",
                    zScore = z,
                    percentile = pct
                )
            }
        }

        if (!isWeight) {
            return when {
                z < -3.0 -> PercentileAnalysis(
                    shortBadge = "< -3 SD",
                    label = "Thấp còi nặng",
                    colorHex = 0xFFDC2626L,
                    desc = "Chiều dài dưới -3 SD (${formatZLabel(z)}): suy dinh dưỡng thấp còi nặng (Độ II).",
                    zScore = z,
                    percentile = pct
                )
                z < -2.0 -> PercentileAnalysis(
                    shortBadge = "-3..-2 SD",
                    label = "Thấp còi vừa",
                    colorHex = 0xFFEA580CL,
                    desc = "Chiều dài từ -3 đến -2 SD (${formatZLabel(z)}): thấp còi Độ I theo chuẩn Bộ Y tế.",
                    zScore = z,
                    percentile = pct
                )
                z < -1.0 -> PercentileAnalysis(
                    shortBadge = "-2..-1 SD",
                    label = "Đạt chuẩn Bộ Y tế",
                    colorHex = 0xFF0D9488L,
                    desc = "Chiều dài trong giới hạn bình thường Bộ Y tế (-2 đến +2 SD, ${formatZLabel(z)}).",
                    zScore = z,
                    percentile = pct
                )
                z <= 2.0 -> PercentileAnalysis(
                    shortBadge = "Chuẩn · ${formatZLabel(z)}",
                    label = if (z > 1.0) "Chiều dài tốt" else "Đạt chuẩn Bộ Y tế",
                    colorHex = 0xFF10B981L,
                    desc = "Chiều dài phát triển tốt trong dải chuẩn Bộ Y tế (${formatZLabel(z)}).",
                    zScore = z,
                    percentile = pct
                )
                else -> PercentileAnalysis(
                    shortBadge = "> +2 SD",
                    label = "Cao vượt trội",
                    colorHex = 0xFF2563EBL,
                    desc = "Chiều dài vượt +2 SD so với tuổi (${formatZLabel(z)}).",
                    zScore = z,
                    percentile = pct
                )
            }
        }

        // Weight-for-Age VIETNAM_MOH
        return when {
            z < -3.0 -> PercentileAnalysis(
                shortBadge = "< -3 SD",
                label = "Nhẹ cân nặng (Độ II)",
                colorHex = 0xFFDC2626L,
                desc = "Cân nặng dưới -3 SD (${formatZLabel(z)}): nhẹ cân độ II theo Bộ Y tế VN, nên khám dinh dưỡng.",
                zScore = z,
                percentile = pct
            )
            z < -2.0 -> PercentileAnalysis(
                shortBadge = "-3..-2 SD",
                label = "Nhẹ cân vừa (Độ I)",
                colorHex = 0xFFEA580CL,
                desc = "Cân nặng dưới -2 SD (${formatZLabel(z)}): nhẹ cân độ I theo Bộ Y tế VN, cần theo dõi sát.",
                zScore = z,
                percentile = pct
            )
            z < -1.0 -> PercentileAnalysis(
                shortBadge = "-2..-1 SD",
                label = "Bình thường (Gọn)",
                colorHex = 0xFF0D9488L,
                desc = "Đạt chuẩn Bộ Y tế (-2 đến +2 SD, ${formatZLabel(z)}). Dáng gọn lành mạnh, miễn bé tăng cân đều.",
                zScore = z,
                percentile = pct
            )
            z <= 1.0 -> PercentileAnalysis(
                shortBadge = "Chuẩn · ${formatZLabel(z)}",
                label = "Đạt chuẩn Bộ Y tế",
                colorHex = 0xFF10B981L,
                desc = "Đạt chuẩn tối ưu quanh trung vị Bộ Y tế VN / WHO (${formatZLabel(z)}).",
                zScore = z,
                percentile = pct
            )
            z <= 2.0 -> PercentileAnalysis(
                shortBadge = "+1..+2 SD",
                label = "Bình thường (Khá)",
                colorHex = 0xFF0284C7L,
                desc = "Đạt chuẩn Bộ Y tế (-2 đến +2 SD, ${formatZLabel(z)}), tăng trưởng khá tốt.",
                zScore = z,
                percentile = pct
            )
            else -> {
                if (wflZ != null && wflZ <= 2.0) {
                    PercentileAnalysis(
                        shortBadge = "> +2 SD · Cân đối",
                        label = "To cao cân đối",
                        colorHex = 0xFF2563EBL,
                        desc = "Cân nặng > +2 SD tuổi (${formatZLabel(z)}) nhưng Cân/Chiều dài vẫn cân đối (${formatZLabel(wflZ)}).",
                        zScore = z,
                        percentile = pct
                    )
                } else {
                    PercentileAnalysis(
                        shortBadge = "> +2 SD",
                        label = "Cân nặng cao hơn tuổi",
                        colorHex = 0xFF9333EAL,
                        desc = if (wflZ != null) {
                            "Cân nặng vượt +2 SD tuổi (${formatZLabel(z)}) và Cân/Chiều dài = ${formatZLabel(wflZ)}."
                        } else {
                            "Cân nặng vượt +2 SD tuổi (${formatZLabel(z)}). Nên đo kèm chiều dài để kiểm tra độ cân đối."
                        },
                        zScore = z,
                        percentile = pct
                    )
                }
            }
        }
    }

    fun evaluateBabyGrowth(
        entry: GrowthEntry,
        baby: BabyInfo,
        tables: WhoTables,
        standardMode: GrowthStandardMode = GrowthStandardMode.VIETNAM_MOH
    ): BabyGrowthAssessment {
        val exactAge = computeExactAgeMonths(baby.dob, entry.measuredDate)
        val hasValidDob = exactAge != null
        val resolvedAge = exactAge ?: entry.ageMonths.toDouble().coerceIn(0.0, 24.0)
        val isBoy = baby.gender == "boy" || baby.gender == "male"
        val ageLabel = if (entry.isBirthBaseline) "Lúc chào đời" else formatAgeAtMeasurement(baby.dob, entry.measuredDate, entry.ageMonths)

        val weightLms = interpolateLms(if (isBoy) tables.weightBoysLms else tables.weightGirlsLms, resolvedAge)
        val lengthLms = interpolateLms(if (isBoy) tables.heightBoysLms else tables.heightGirlsLms, resolvedAge)
        val wflLms = if (entry.height in 45.0..110.0) {
            interpolateLms(if (isBoy) tables.wflBoysLms else tables.wflGirlsLms, entry.height)
        } else null

        val wZ = if (entry.weight > 0.0) {
            weightLms?.let { computeLmsZScore(entry.weight, it.l, it.m, it.s) }
                ?: (if (isBoy) tables.weightBoys else tables.weightGirls)[resolvedAge.roundToInt().coerceIn(0, 24)]
                    ?.let { estimateZFromLegacyRecord(entry.weight, it) }
        } else null

        val lZ = if (entry.height > 0.0) {
            lengthLms?.let { computeLmsZScore(entry.height, it.l, it.m, it.s) }
                ?: (if (isBoy) tables.heightBoys else tables.heightGirls)[resolvedAge.roundToInt().coerceIn(0, 24)]
                    ?.let { estimateZFromLegacyRecord(entry.height, it) }
        } else null

        val wflZ = if (entry.weight > 0.0 && wflLms != null) {
            computeLmsZScore(entry.weight, wflLms.l, wflLms.m, wflLms.s)
        } else null

        val wBand = computeWeightReferenceBand(tables, baby.gender, resolvedAge)
        val lBand = computeLengthReferenceBand(tables, baby.gender, resolvedAge)

        val wSummary = wZ?.let { classifyByStandard(it, isWeight = true, isProportion = false, mode = standardMode, wflZ = wflZ) }
        val lSummary = lZ?.let { classifyByStandard(it, isWeight = false, isProportion = false, mode = standardMode) }
        val pSummary = wflZ?.let { classifyByStandard(it, isWeight = false, isProportion = true, mode = standardMode) }

        val wRefLabel = wBand?.let { (lo, med, hi) ->
            String.format(Locale.US, "TB chuẩn %.1f kg · Dải -2..+2 SD: %.1f–%.1f kg", med, lo, hi)
        } ?: ""
        val lRefLabel = lBand?.let { (lo, med, hi) ->
            String.format(Locale.US, "TB chuẩn %.1f cm · Dải -2..+2 SD: %.1f–%.1f cm", med, lo, hi)
        } ?: ""

        val ageDays = if (hasValidDob) {
            runCatching {
                val d1 = LocalDate.parse(baby.dob.trim().take(10))
                val d2 = LocalDate.parse(entry.measuredDate.trim().take(10))
                ChronoUnit.DAYS.between(d1, d2).coerceAtLeast(0L).toInt()
            }.getOrNull()
        } else null

        val milestoneNote = when {
            !hasValidDob -> "Chưa nhập ngày sinh của bé trong Cài đặt nên kết quả tạm tính theo mốc sơ sinh."
            ageDays != null && ageDays in 1..14 && baby.birthWeightKg > 0.0 && entry.weight > 0.0 ->
                "Trong 7–14 ngày đầu, bé có thể sụt cân sinh lý 5–10% rồi hồi lại cân nặng lúc sinh (${String.format(Locale.US, "%.2f", baby.birthWeightKg)} kg)."
            resolvedAge in 4.5..7.5 && baby.birthWeightKg > 0.0 && entry.weight >= baby.birthWeightKg * 2.0 ->
                "Đạt mốc Nhi khoa VN: Bé đã tăng gấp ${String.format(Locale.US, "%.1f", entry.weight / baby.birthWeightKg)}x cân nặng lúc sinh (chuẩn 5–6 tháng ≥ 2x)."
            resolvedAge in 11.0..14.0 && baby.birthWeightKg > 0.0 && entry.weight >= baby.birthWeightKg * 3.0 ->
                "Đạt mốc Nhi khoa VN: Tròn 1 tuổi tăng gấp ${String.format(Locale.US, "%.1f", entry.weight / baby.birthWeightKg)}x cân nặng lúc sinh (chuẩn 12 tháng ≥ 3x)."
            else -> null
        }

        return BabyGrowthAssessment(
            exactAgeMonths = resolvedAge,
            ageLabel = ageLabel,
            missingDobWarning = !hasValidDob,
            weightAnalysis = wSummary,
            lengthAnalysis = lSummary,
            proportionAnalysis = pSummary,
            weightRefSummary = wRefLabel,
            lengthRefSummary = lRefLabel,
            vnMilestoneNote = milestoneNote
        )
    }

    fun analyzeWhoPercentile(
        value: Double,
        tables: WhoTables,
        gender: String,
        ageMonths: Int,
        isWeight: Boolean,
        exactAgeMonths: Double = ageMonths.toDouble(),
        standardMode: GrowthStandardMode = GrowthStandardMode.WHO_PERCENTILE
    ): PercentileAnalysis? {
        if (value <= 0.0) return null
        val isBoy = gender == "boy" || gender == "male"
        val lmsList = when {
            isWeight && isBoy -> tables.weightBoysLms
            isWeight -> tables.weightGirlsLms
            isBoy -> tables.heightBoysLms
            else -> tables.heightGirlsLms
        }
        val z = interpolateLms(lmsList, exactAgeMonths)?.let { pt ->
            computeLmsZScore(value, pt.l, pt.m, pt.s)
        } ?: run {
            val map = when {
                isWeight && isBoy -> tables.weightBoys
                isWeight -> tables.weightGirls
                isBoy -> tables.heightBoys
                else -> tables.heightGirls
            }
            val ref = map[ageMonths.coerceIn(0, 24)] ?: return null
            estimateZFromLegacyRecord(value, ref)
        }
        return classifyByStandard(z, isWeight = isWeight, isProportion = false, mode = standardMode)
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
