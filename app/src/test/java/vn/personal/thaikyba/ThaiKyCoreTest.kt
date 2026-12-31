package vn.personal.thaikyba

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.personal.thaikyba.data.BabyInfo
import vn.personal.thaikyba.data.FoodItem
import vn.personal.thaikyba.data.GitHubUpdateChecker
import vn.personal.thaikyba.data.GalleryImageCache
import vn.personal.thaikyba.data.GalleryThumbDiskCache
import vn.personal.thaikyba.data.GrowthEntry
import vn.personal.thaikyba.data.GrowthStandardMode
import vn.personal.thaikyba.data.ImageBackupStore
import vn.personal.thaikyba.data.ImageWebpOptimizer
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.data.PregnancyProfile
import vn.personal.thaikyba.data.ThaiKyDataRepository
import vn.personal.thaikyba.data.VisitNote
import vn.personal.thaikyba.ui.ThaiKyUiState
import vn.personal.thaikyba.ui.screens.QuickLogKind
import vn.personal.thaikyba.ui.screens.quickLogKindsFor
import vn.personal.thaikyba.ui.screens.shouldConsumeViewerTransform
import vn.personal.thaikyba.ui.theme.ScreenWidthTier
import vn.personal.thaikyba.ui.theme.computeScreenWidthTier
import java.io.File
import java.time.Instant
import java.time.LocalDate

class ThaiKyCoreTest {

    @Test
    fun `calculateProgress returns accurate week and trimester from due date`() {
        val today = LocalDate.of(2026, 12, 24)
        val dueFromWeek20 = PregnancyCalculator.dueEpochDayFromWeek(20, today)
        val progress = PregnancyCalculator.calculateProgress(dueFromWeek20, today)

        assertEquals(20, progress.currentWeek)
        assertEquals(0, progress.dayInWeek)
        assertEquals(2, progress.trimester)
        assertEquals(147L, progress.daysRemaining)
    }

    @Test
    fun `calculateProgress assigns trimester 1 and 3 boundaries properly`() {
        val today = LocalDate.of(2026, 12, 24)
        val p1 = PregnancyCalculator.calculateProgress(today.plusDays(230).toEpochDay(), today)
        val p3 = PregnancyCalculator.calculateProgress(today.plusDays(40).toEpochDay(), today)

        assertEquals(1, p1.trimester)
        assertEquals(3, p3.trimester)
    }

    @Test
    fun `evaluateKickStatus matches 4 kicks per hour threshold`() {
        assertEquals("normal", PregnancyCalculator.evaluateKickStatus(kicksCount = 4, durationMinutes = 60))
        assertEquals("low", PregnancyCalculator.evaluateKickStatus(kicksCount = 3, durationMinutes = 60))
        assertEquals("normal", PregnancyCalculator.evaluateKickStatus(kicksCount = 2, durationMinutes = 30))
        assertEquals("low", PregnancyCalculator.evaluateKickStatus(kicksCount = 0, durationMinutes = 15))
    }

    @Test
    fun `filterFoods supports Vietnamese accent-insensitive search and status filter`() {
        val sample = listOf(
            FoodItem("Rau ngót", "limit", "Chứa Papaverin", "rau", 40),
            FoodItem("Cá hồi", "safe", "Giàu DHA", "thit", 200),
            FoodItem("Đu đủ xanh", "avoid", "Gây co thắt", "qua", 40)
        )

        val noAccentMatch = PregnancyCalculator.filterFoods(sample, "rau ngot", "all")
        assertEquals(1, noAccentMatch.size)
        assertEquals("Rau ngót", noAccentMatch.first().name)

        val dMatch = PregnancyCalculator.filterFoods(sample, "du du", "avoid")
        assertEquals(1, dMatch.size)
        assertEquals("Đu đủ xanh", dMatch.first().name)

        val safeMatch = PregnancyCalculator.filterFoods(sample, "", "safe")
        assertEquals(1, safeMatch.size)
        assertEquals("Cá hồi", safeMatch.first().name)
    }

    @Test
    fun `bundled thaiky_data json parses all 42 weeks foods precautions milestones and quotes`() {
        val candidates = listOf(
            File("src/main/assets/thaiky_data.json"),
            File("app/src/main/assets/thaiky_data.json")
        )
        val assetFile = candidates.first { it.exists() }
        val dataset = assetFile.inputStream().use { ThaiKyDataRepository.parseJsonStream(it) }

        assertEquals(42, dataset.weeks.size)
        assertEquals(1, dataset.weeks.first().week)
        assertEquals(42, dataset.weeks.last().week)
        assertEquals(45, dataset.foods.size)
        assertEquals(16, dataset.precautions.size)
        assertEquals(10, dataset.milestones.size)
        assertEquals(100, dataset.quotes.size)
        assertEquals(15, dataset.babyMilestones.size)
        assertEquals(33, dataset.vaccines.size)
        assertEquals(25, dataset.whoTables.weightBoys.size)
        assertEquals(121, dataset.whoTables.weightBoysLms.size)
        assertEquals(121, dataset.whoTables.weightGirlsLms.size)
        assertEquals(25, dataset.whoTables.heightBoysLms.size)
        assertEquals(25, dataset.whoTables.heightGirlsLms.size)
        assertEquals(97, dataset.whoTables.heightStandingBoysLms.size)
        assertEquals(97, dataset.whoTables.heightStandingGirlsLms.size)
        assertEquals(131, dataset.whoTables.wflBoysLms.size)
        assertEquals(131, dataset.whoTables.wflGirlsLms.size)
        assertEquals(111, dataset.whoTables.wfhBoysLms.size)
        assertEquals(111, dataset.whoTables.wfhGirlsLms.size)
        assertEquals(60, dataset.whoTables.bmiBoysLms.size)
        assertEquals(60, dataset.whoTables.bmiGirlsLms.size)
        assertEquals(13, dataset.stories.size)
        assertEquals(21, dataset.hospitalBagDefaults.size)
        assertEquals(14, dataset.newbornGuides.size)
        assertEquals(10, dataset.pediatricDiseases.size)
        assertTrue(dataset.weeks.all { it.baby.isNotBlank() && it.mom.isNotBlank() })
        assertTrue(dataset.newbornGuides.all { it.title.isNotBlank() && it.keyPoints.isNotEmpty() && it.illustrationKey.isNotBlank() && it.sourceUrl.startsWith("https://") })
        assertTrue(dataset.babyMilestones.all { it.illustrationKey.isNotBlank() && it.careTips.isNotEmpty() && it.sourceUrl.startsWith("https://") })
        assertTrue(dataset.pediatricDiseases.all { it.homeCareSteps.isNotEmpty() && it.redFlags.isNotEmpty() && it.illustrationKey.isNotBlank() && it.sourceUrl.startsWith("https://") })
        val allYtUrls = dataset.babyMilestones.map { it.youtubeUrl } +
            dataset.newbornGuides.map { it.youtubeUrl } +
            dataset.pediatricDiseases.map { it.youtubeUrl }
        assertTrue(allYtUrls.filter { it.isNotBlank() }.all { PregnancyCalculator.extractYouTubeId(it) != null })
    }

    @Test
    fun `searchKnowledge finds newborn care pediatric diseases and milestones without Vietnamese accents`() {
        val candidates = listOf(
            File("src/main/assets/thaiky_data.json"),
            File("app/src/main/assets/thaiky_data.json")
        )
        val dataset = candidates.first { it.exists() }.inputStream().use { ThaiKyDataRepository.parseJsonStream(it) }

        val milkHits = PregnancyCalculator.searchKnowledge(
            query = "sua me",
            weeks = dataset.weeks,
            foods = dataset.foods,
            precautions = dataset.precautions,
            babyMilestones = dataset.babyMilestones,
            vaccines = dataset.vaccines,
            newbornGuides = dataset.newbornGuides,
            stories = dataset.stories,
            pediatricDiseases = dataset.pediatricDiseases
        )
        assertTrue(milkHits.any { it.kind == "newborn" && it.title.contains("Sữa mẹ") })

        val diseaseHits = PregnancyCalculator.searchKnowledge(
            query = "tay chan mieng",
            weeks = dataset.weeks,
            foods = dataset.foods,
            precautions = dataset.precautions,
            babyMilestones = dataset.babyMilestones,
            vaccines = dataset.vaccines,
            newbornGuides = dataset.newbornGuides,
            stories = dataset.stories,
            pediatricDiseases = dataset.pediatricDiseases
        )
        assertTrue(diseaseHits.any { it.kind == "disease" && it.title.contains("Tay Chân Miệng") })

        val jaundiceHits = PregnancyCalculator.searchKnowledge(
            query = "vang da",
            weeks = dataset.weeks,
            foods = dataset.foods,
            precautions = dataset.precautions,
            babyMilestones = dataset.babyMilestones,
            vaccines = dataset.vaccines,
            newbornGuides = dataset.newbornGuides,
            stories = dataset.stories
        )
        assertTrue(jaundiceHits.any { it.kind == "newborn" && it.title.contains("Vàng da") })
    }

    @Test
    fun `iso lmp converts cleanly to and from dueEpochDay for Firestore sync`() {
        val sampleDue = PregnancyCalculator.dueEpochDayFromIsoLmp("2026-06-01")
        assertTrue(sampleDue != null)
        assertEquals("2026-06-01", PregnancyCalculator.isoLmpFromDueEpochDay(sampleDue!!))
    }

    @Test
    fun `baby age and WHO percentile analyze accurately for postpartum mode`() {
        val dob = LocalDate.of(2026, 6, 1)
        val today = LocalDate.of(2026, 12, 24)
        val age = PregnancyCalculator.computeBabyAgeDetails(dob.toString(), today)
        assertTrue(age != null)
        assertEquals(6, age!!.months)

        val candidates = listOf(
            File("src/main/assets/thaiky_data.json"),
            File("app/src/main/assets/thaiky_data.json")
        )
        val dataset = candidates.first { it.exists() }.inputStream().use { ThaiKyDataRepository.parseJsonStream(it) }
        val pct = PregnancyCalculator.analyzeWhoPercentile(
            value = 7.9,
            tables = dataset.whoTables,
            gender = "boy",
            ageMonths = 6,
            isWeight = true
        )
        assertTrue(pct != null)
        assertEquals("Chuẩn WHO", pct!!.shortBadge)
    }

    @Test
    fun `GitHubUpdateChecker parses valid release JSON with apk asset and skips drafts`() {
        val sampleJson = """
            {
              "tag_name": "v2.2.0",
              "name": "Hello Baby 2.2.0",
              "body": "Bổ sung biểu đồ tăng trưởng nâng cao.",
              "draft": false,
              "prerelease": false,
              "html_url": "https://github.com/yeusaigon/HellobabyAPK/releases/tag/v2.2.0",
              "assets": [
                {
                  "name": "Hello-Baby_v2.2.0_release.apk",
                  "browser_download_url": "https://github.com/yeusaigon/HellobabyAPK/releases/download/v2.2.0/Hello-Baby_v2.2.0_release.apk"
                }
              ]
            }
        """.trimIndent()
        val parsed = GitHubUpdateChecker.parseReleaseJson(sampleJson)
        assertNotNull(parsed)
        assertEquals("v2.2.0", parsed!!.tagName)
        assertEquals("Hello Baby 2.2.0", parsed.title)
        assertEquals(
            "https://github.com/yeusaigon/HellobabyAPK/releases/download/v2.2.0/Hello-Baby_v2.2.0_release.apk",
            parsed.apkDownloadUrl
        )

        val draftJson = sampleJson.replace("\"draft\": false", "\"draft\": true")
        assertNull(GitHubUpdateChecker.parseReleaseJson(draftJson))
    }

    @Test
    fun `GitHubUpdateChecker compares semantic versions accurately`() {
        assertTrue(GitHubUpdateChecker.isNewerVersion("v2.2.0", "2.1.0", 8L))
        assertTrue(GitHubUpdateChecker.isNewerVersion("2.1.1", "2.1.0", 8L))
        assertFalse(GitHubUpdateChecker.isNewerVersion("v2.1.0", "2.1.0", 8L))
        assertFalse(GitHubUpdateChecker.isNewerVersion("v2.0.5", "2.1.0", 8L))
        assertFalse(GitHubUpdateChecker.isNewerVersion("1.9.9", "2.1.0", 8L))
    }

    @Test
    fun `recommendedNewbornGuideId adapts by newborn age milestones`() {
        val today = LocalDate.of(2026, 12, 25)
        val day3 = PregnancyCalculator.computeBabyAgeDetails(today.minusDays(3).toString(), today)
        val day14 = PregnancyCalculator.computeBabyAgeDetails(today.minusDays(14).toString(), today)
        val day45 = PregnancyCalculator.computeBabyAgeDetails(today.minusDays(45).toString(), today)
        val day120 = PregnancyCalculator.computeBabyAgeDetails(today.minusDays(120).toString(), today)

        assertEquals("stomach_volume", PregnancyCalculator.recommendedNewbornGuideId(null))
        assertEquals("stomach_volume", PregnancyCalculator.recommendedNewbornGuideId(day3))
        assertEquals("umbilical_cord", PregnancyCalculator.recommendedNewbornGuideId(day14))
        assertEquals("safe_sleep", PregnancyCalculator.recommendedNewbornGuideId(day45))
        assertEquals("milk_storage", PregnancyCalculator.recommendedNewbornGuideId(day120))
    }

    @Test
    fun `formatRelativeTimeAgo produces concise relative text and handles invalid input`() {
        val nowMs = Instant.parse("2026-12-25T10:00:00Z").toEpochMilli()
        assertNull(PregnancyCalculator.formatRelativeTimeAgo("not-an-iso-date", nowMs))

        val justNow = PregnancyCalculator.formatRelativeTimeAgo("2026-12-25T09:59:30Z", nowMs)
        val minsAgo = PregnancyCalculator.formatRelativeTimeAgo("2026-12-25T09:45:00Z", nowMs)
        val hoursAgo = PregnancyCalculator.formatRelativeTimeAgo("2026-12-25T07:00:00Z", nowMs)
        val daysAgo = PregnancyCalculator.formatRelativeTimeAgo("2026-12-23T10:00:00Z", nowMs)

        assertNotNull(justNow)
        assertTrue(minsAgo!!.contains("15"))
        assertTrue(hoursAgo!!.contains("3"))
        assertTrue(daysAgo!!.contains("2"))
    }

    @Test
    fun `extractYouTubeId and youtubeThumbnailUrl handle all common YouTube URL formats`() {
        assertEquals("dQw4w9WgXcQ", PregnancyCalculator.extractYouTubeId("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=10s"))
        assertEquals("dQw4w9WgXcQ", PregnancyCalculator.extractYouTubeId("https://youtu.be/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", PregnancyCalculator.extractYouTubeId("https://www.youtube.com/shorts/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", PregnancyCalculator.extractYouTubeId("https://www.youtube.com/live/dQw4w9WgXcQ?feature=share"))
        assertEquals("dQw4w9WgXcQ", PregnancyCalculator.extractYouTubeId("dQw4w9WgXcQ"))
        assertNull(PregnancyCalculator.extractYouTubeId("https://example.com/not-youtube"))

        assertEquals(
            "https://img.youtube.com/vi/dQw4w9WgXcQ/hqdefault.jpg",
            PregnancyCalculator.youtubeThumbnailUrl("dQw4w9WgXcQ", highQuality = true)
        )
        assertNull(PregnancyCalculator.youtubeThumbnailUrl("bad"))
    }

    @Test
    fun `PregnancyProfile resolves active mode avatar with graceful fallback`() {
        val both = PregnancyProfile(
            appMode = "pregnancy",
            avatarBase64 = "mother_b64",
            babyAvatarBase64 = "baby_b64"
        )
        assertEquals("mother_b64", both.activeAvatarBase64())
        assertEquals("baby_b64", both.copy(appMode = "postpartum").activeAvatarBase64())
        assertEquals(
            "mother_b64",
            both.copy(appMode = "postpartum", babyAvatarBase64 = "").activeAvatarBase64()
        )
    }

    @Test
    fun `maskSensitiveCode hides middle digits of CCCD and BHYT`() {
        assertEquals("Chưa cập nhật", PregnancyCalculator.maskSensitiveCode("  "))
        val maskedCccd = PregnancyCalculator.maskSensitiveCode("079095001234")
        assertTrue(maskedCccd.startsWith("079"))
        assertTrue(maskedCccd.endsWith("1234"))
        assertTrue(maskedCccd.contains("•"))
        assertEquals(maskedCccd.length, 12)
    }

    @Test
    fun `shouldConsumeViewerTransform lets single-finger swipe reach HorizontalPager at 1x zoom`() {
        assertFalse(shouldConsumeViewerTransform(scale = 1.0f, activePointerCount = 1))
        assertFalse(shouldConsumeViewerTransform(scale = 1.01f, activePointerCount = 1))
        assertTrue(shouldConsumeViewerTransform(scale = 1.0f, activePointerCount = 2))
        assertTrue(shouldConsumeViewerTransform(scale = 2.0f, activePointerCount = 1))
    }

    @Test
    fun `computeScreenWidthTier classifies compact phones, phones, and tablets accurately`() {
        assertEquals(ScreenWidthTier.COMPACT_PHONE, computeScreenWidthTier(320.dp))
        assertEquals(ScreenWidthTier.COMPACT_PHONE, computeScreenWidthTier(359.dp))
        assertEquals(ScreenWidthTier.PHONE, computeScreenWidthTier(360.dp))
        assertEquals(ScreenWidthTier.PHONE, computeScreenWidthTier(599.dp))
        assertEquals(ScreenWidthTier.TABLET, computeScreenWidthTier(600.dp))
        assertEquals(ScreenWidthTier.TABLET, computeScreenWidthTier(839.dp))
        assertEquals(ScreenWidthTier.LARGE_TABLET, computeScreenWidthTier(840.dp))
        assertEquals(ScreenWidthTier.LARGE_TABLET, computeScreenWidthTier(1200.dp))
    }

    @Test
    fun `VisitNote supports postpartum fields and aggregates total clinic cost accurately`() {
        val legacyNote = VisitNote(
            id = "legacy_1",
            dateLabel = "20/12/2026",
            weekNumber = 36,
            title = "Khám thai tuần 36",
            note = "Tim thai ổn"
        )
        assertEquals("", legacyNote.timeLabel)
        assertEquals("", legacyNote.location)
        assertEquals("", legacyNote.doctorName)
        assertEquals(0L, legacyNote.costVnd)

        val postpartumVisit1 = VisitNote(
            id = "pp_1",
            dateLabel = "24/12/2026",
            weekNumber = 0,
            title = "Bé sốt nhẹ",
            note = "Uống hạ sốt theo cân nặng, theo dõi thêm",
            timeLabel = "09:15",
            location = "BV Nhi Đồng 1",
            doctorName = "BS. Minh",
            costVnd = 350_000L,
            visitIsoDate = "2026-12-24"
        )
        val postpartumVisit2 = VisitNote(
            id = "pp_2",
            dateLabel = "25/12/2026",
            weekNumber = 0,
            title = "Tái khám hô hấp",
            note = "Phổi sạch, vệ sinh mũi bằng nước muối sinh lý",
            timeLabel = "14:00",
            location = "Phòng khám Nhi",
            costVnd = 220_000L,
            visitIsoDate = "2026-12-25"
        )

        val visits = listOf(legacyNote, postpartumVisit1, postpartumVisit2)
        assertEquals(570_000L, visits.sumOf { it.costVnd })
        assertEquals("09:15", postpartumVisit1.timeLabel)
        assertEquals("BV Nhi Đồng 1", postpartumVisit1.location)
        assertEquals("BS. Minh", postpartumVisit1.doctorName)
    }

    @Test
    fun `GitHubUpdateChecker extracts tag and APK link from web redirect fallback`() {
        assertEquals(
            "v2.4.1",
            GitHubUpdateChecker.extractTagFromLocationUrl("https://github.com/yeusaigon/HellobabyAPK/releases/tag/v2.4.1")
        )
        assertEquals(
            "v2.4.0",
            GitHubUpdateChecker.extractTagFromLocationUrl("https://github.com/yeusaigon/HellobabyAPK/releases/tag/v2.4.0?ref=app")
        )
        assertNull(GitHubUpdateChecker.extractTagFromLocationUrl("https://github.com/yeusaigon/HellobabyAPK"))

        val html = """
            <ul>
              <li><a href="/yeusaigon/HellobabyAPK/releases/download/v2.4.1/Hello-Baby_2026-12-25_v12_release.apk">APK</a></li>
            </ul>
        """.trimIndent()
        assertEquals(
            "https://github.com/yeusaigon/HellobabyAPK/releases/download/v2.4.1/Hello-Baby_2026-12-25_v12_release.apk",
            GitHubUpdateChecker.extractApkUrlFromExpandedAssetsHtml(html)
        )
    }

    @Test
    fun `evaluateBabyGrowth interpolates WHO LMS accurately and supports Vietnam MOH plus WHO modes`() {
        val candidates = listOf(
            File("src/main/assets/thaiky_data.json"),
            File("app/src/main/assets/thaiky_data.json")
        )
        val dataset = candidates.first { it.exists() }.inputStream().use { ThaiKyDataRepository.parseJsonStream(it) }

        // 1. 16-day-old baby must use exact ~0.53 months (not rounded to 1m!)
        val dob = "2026-12-01"
        val day16 = PregnancyCalculator.computeExactAgeMonths(dob, "2026-12-17")!!
        assertTrue(day16 in 0.5..0.56)
        assertEquals(0, PregnancyCalculator.computeAgeMonthsAtDate(dob, "2026-12-17"))

        val newbornAssessment = PregnancyCalculator.evaluateBabyGrowth(
            entry = GrowthEntry(id = "n1", gender = "boy", weight = 3.9, height = 52.0, measuredDate = "2026-12-17"),
            baby = BabyInfo(name = "Bi", gender = "boy", dob = dob, birthWeightKg = 3.2, birthHeightCm = 50.0),
            tables = dataset.whoTables,
            standardMode = GrowthStandardMode.VIETNAM_MOH
        )
        assertFalse(newbornAssessment.missingDobWarning)
        assertTrue((newbornAssessment.weightAnalysis?.zScore ?: 9.0) in -0.5..0.5)
        assertEquals("Đạt chuẩn Bộ Y tế", newbornAssessment.weightAnalysis?.label)

        // 2. 6-month boy weighing 6.8 kg (-1.35 SD): Normal under Vietnam MOH (-2..+2 SD)
        val sixMonthDob = "2026-06-01"
        val leanNormalVn = PregnancyCalculator.evaluateBabyGrowth(
            entry = GrowthEntry(id = "g6", gender = "boy", weight = 6.8, height = 67.0, measuredDate = "2026-12-01"),
            baby = BabyInfo(name = "Bi", gender = "boy", dob = sixMonthDob, birthWeightKg = 3.1, birthHeightCm = 49.5),
            tables = dataset.whoTables,
            standardMode = GrowthStandardMode.VIETNAM_MOH
        )
        assertEquals("-2..-1 SD", leanNormalVn.weightAnalysis?.shortBadge)
        assertEquals("Bình thường (Gọn)", leanNormalVn.weightAnalysis?.label)
        assertEquals("Cân đối Bộ Y tế", leanNormalVn.proportionAnalysis?.label)
        assertTrue(leanNormalVn.vnMilestoneNote?.contains("≥ 2x") == true)

        val leanWho = PregnancyCalculator.evaluateBabyGrowth(
            entry = GrowthEntry(id = "g6w", gender = "boy", weight = 6.8, height = 67.0, measuredDate = "2026-12-01"),
            baby = BabyInfo(name = "Bi", gender = "boy", dob = sixMonthDob),
            tables = dataset.whoTables,
            standardMode = GrowthStandardMode.WHO_PERCENTILE
        )
        assertTrue(leanWho.weightAnalysis?.label?.startsWith("Bình thường") == true)

        // 3. Severe underweight (< -3 SD) flagged as Grade II under Vietnam MOH
        val severe = PregnancyCalculator.evaluateBabyGrowth(
            entry = GrowthEntry(id = "s1", gender = "boy", weight = 5.4, height = 62.0, measuredDate = "2026-12-01"),
            baby = BabyInfo(name = "Bi", gender = "boy", dob = sixMonthDob),
            tables = dataset.whoTables,
            standardMode = GrowthStandardMode.VIETNAM_MOH
        )
        assertEquals("< -3 SD", severe.weightAnalysis?.shortBadge)
        assertEquals("Nhẹ cân nặng (Độ II)", severe.weightAnalysis?.label)

        // 4. Heavy & tall 12-month boy (12.5 kg, 83.0 cm -> >+2SD for age, but balanced Weight-for-Length!)
        val tallDob = "2025-12-01"
        val tallBalanced = PregnancyCalculator.evaluateBabyGrowth(
            entry = GrowthEntry(id = "t1", gender = "boy", weight = 12.5, height = 83.0, measuredDate = "2026-12-01"),
            baby = BabyInfo(name = "Bi", gender = "boy", dob = tallDob, birthWeightKg = 3.5),
            tables = dataset.whoTables,
            standardMode = GrowthStandardMode.VIETNAM_MOH
        )
        assertEquals("To cao cân đối", tallBalanced.weightAnalysis?.label)
        assertEquals("Cân đối Bộ Y tế", tallBalanced.proportionAnalysis?.label)
        assertTrue(tallBalanced.vnMilestoneNote?.contains("≥ 3x") == true)

        // 5. Missing DOB warning triggered safely
        val noDob = PregnancyCalculator.evaluateBabyGrowth(
            entry = GrowthEntry(id = "nd", gender = "girl", weight = 6.5, height = 64.0, measuredDate = "2026-12-01"),
            baby = BabyInfo(name = "Bông", gender = "girl", dob = ""),
            tables = dataset.whoTables,
            standardMode = GrowthStandardMode.VIETNAM_MOH
        )
        assertTrue(noDob.missingDobWarning)
    }

    @Test
    fun `WHO 0 to 10 years reference table matches video chart benchmarks and age-specific proportion rules`() {
        val candidates = listOf(
            File("src/main/assets/thaiky_data.json"),
            File("app/src/main/assets/thaiky_data.json")
        )
        val dataset = candidates.first { it.exists() }.inputStream().use { ThaiKyDataRepository.parseJsonStream(it) }
        val tables = dataset.whoTables

        val boyRows = PregnancyCalculator.buildWhoReferenceTable(tables, "boy")
        val girlRows = PregnancyCalculator.buildWhoReferenceTable(tables, "girl")
        assertEquals(41, boyRows.size)
        assertEquals(41, girlRows.size)
        assertEquals("Sơ sinh", boyRows.first().ageLabel)
        assertEquals("10 tuổi", boyRows.last().ageLabel)

        // Exact benchmark from reference chart: 10-month-old boy
        val boy10m = boyRows.first { it.ageMonths == 10 }
        assertEquals(7.4, boy10m.weightNeg2Sd, 0.01)
        assertEquals(9.2, boy10m.weightMedian, 0.01)
        assertEquals(11.4, boy10m.weightPos2Sd, 0.01)
        assertEquals(68.7, boy10m.heightNeg2Sd, 0.01)
        assertEquals(73.3, boy10m.heightMedian, 0.01)
        assertEquals(77.9, boy10m.heightPos2Sd, 0.01)

        // Exact benchmark: 24-month standing height (0.7 cm below lying length)
        val boy24m = boyRows.first { it.ageMonths == 24 }
        assertTrue(boy24m.isStanding)
        assertEquals(81.0, boy24m.heightNeg2Sd, 0.01)
        assertEquals(87.1, boy24m.heightMedian, 0.01)
        assertEquals(93.2, boy24m.heightPos2Sd, 0.01)
        val lying24m = PregnancyCalculator.computeLengthReferenceBand(tables, "boy", 24.0, forceStanding = false)!!
        assertEquals(87.8, lying24m.second, 0.05)

        val girl24m = girlRows.first { it.ageMonths == 24 }
        assertEquals(9.0, girl24m.weightNeg2Sd, 0.01)
        assertEquals(11.5, girl24m.weightMedian, 0.01)
        assertEquals(14.8, girl24m.weightPos2Sd, 0.01)
        assertEquals(79.3, girl24m.heightNeg2Sd, 0.01)
        assertEquals(85.7, girl24m.heightMedian, 0.01)
        assertEquals(92.2, girl24m.heightPos2Sd, 0.01)

        // Exact benchmark: 10-year (120 months) boy & girl
        val boy10y = boyRows.last()
        assertEquals(23.2, boy10y.weightNeg2Sd, 0.01)
        assertEquals(31.2, boy10y.weightMedian, 0.01)
        assertEquals(45.0, boy10y.weightPos2Sd, 0.01)
        assertEquals(125.0, boy10y.heightNeg2Sd, 0.01)
        assertEquals(137.8, boy10y.heightMedian, 0.01)
        assertEquals(150.5, boy10y.heightPos2Sd, 0.01)

        val girl10y = girlRows.last()
        assertEquals(23.3, girl10y.weightNeg2Sd, 0.01)
        assertEquals(31.9, girl10y.weightMedian, 0.01)
        assertEquals(46.9, girl10y.weightPos2Sd, 0.01)
        assertEquals(125.8, girl10y.heightNeg2Sd, 0.01)
        assertEquals(138.6, girl10y.heightMedian, 0.01)
        assertEquals(151.4, girl10y.heightPos2Sd, 0.01)

        // 10-month boy at 7.5 kg (>= 7.4) is still normal ("Bình thường (Gọn)"), not underweight
        val dob10m = "2026-02-01"
        val boy75 = PregnancyCalculator.evaluateBabyGrowth(
            entry = GrowthEntry(id = "b75", gender = "boy", weight = 7.5, height = 72.0, measuredDate = "2026-12-01"),
            baby = BabyInfo(name = "Bi", gender = "boy", dob = dob10m),
            tables = tables,
            standardMode = GrowthStandardMode.VIETNAM_MOH
        )
        assertEquals("-2..-1 SD", boy75.weightAnalysis?.shortBadge)
        assertEquals("Bình thường (Gọn)", boy75.weightAnalysis?.label)

        // 4-year preschooler (48m) uses standing height + WFH 2–5y
        val dob4y = "2022-12-01"
        val kid4y = PregnancyCalculator.evaluateBabyGrowth(
            entry = GrowthEntry(id = "k4", gender = "girl", weight = 16.2, height = 103.0, measuredDate = "2026-12-01"),
            baby = BabyInfo(name = "Bông", gender = "girl", dob = dob4y),
            tables = tables,
            standardMode = GrowthStandardMode.VIETNAM_MOH
        )
        assertTrue(kid4y.isStandingMeasurement)
        assertEquals("CN/Cao", kid4y.proportionKindLabel)
        assertEquals("Đạt chuẩn Bộ Y tế", kid4y.weightAnalysis?.label)
        assertEquals("Cân đối Bộ Y tế", kid4y.proportionAnalysis?.label)

        // 8-year schoolchild (96m) uses WHO 2007 BMI-for-age (+1 SD overweight, +2 SD obesity)
        val dob8y = "2018-12-01"
        val tallHeavyBoy8y = PregnancyCalculator.evaluateBabyGrowth(
            entry = GrowthEntry(id = "k8", gender = "boy", weight = 36.0, height = 144.0, measuredDate = "2026-12-01"),
            baby = BabyInfo(name = "Ken", gender = "boy", dob = dob8y),
            tables = tables,
            standardMode = GrowthStandardMode.VIETNAM_MOH
        )
        assertEquals("BMI/Tuổi", tallHeavyBoy8y.proportionKindLabel)
        assertEquals("To cao cân đối", tallHeavyBoy8y.weightAnalysis?.label)
    }

    @Test
    fun `showQuickCareLog defaults to false and quickLogKindsFor omits bottle breast sleep diaper when hidden`() {
        val defaultState = ThaiKyUiState()
        assertFalse(defaultState.showQuickCareLog)

        val hiddenPostpartum = quickLogKindsFor(isPostpartum = true, showQuickCareLog = false)
        assertFalse(hiddenPostpartum.contains(QuickLogKind.MILK_BOTTLE))
        assertFalse(hiddenPostpartum.contains(QuickLogKind.MILK_BREAST))
        assertFalse(hiddenPostpartum.contains(QuickLogKind.SLEEP))
        assertFalse(hiddenPostpartum.contains(QuickLogKind.DIAPER))
        assertTrue(hiddenPostpartum.contains(QuickLogKind.BABY_GROWTH))
        assertTrue(hiddenPostpartum.contains(QuickLogKind.BP))

        val visiblePostpartum = quickLogKindsFor(isPostpartum = true, showQuickCareLog = true)
        assertTrue(visiblePostpartum.contains(QuickLogKind.MILK_BOTTLE))
        assertTrue(visiblePostpartum.contains(QuickLogKind.MILK_BREAST))
        assertTrue(visiblePostpartum.contains(QuickLogKind.SLEEP))
        assertTrue(visiblePostpartum.contains(QuickLogKind.DIAPER))
    }

    @Test
    fun `pickPriorityVaccines parses Vietnamese age strings and prioritizes due vaccines for baby age`() {
        val candidates = listOf(
            File("src/main/assets/thaiky_data.json"),
            File("app/src/main/assets/thaiky_data.json")
        )
        val dataset = candidates.first { it.exists() }.inputStream().use { ThaiKyDataRepository.parseJsonStream(it) }

        assertEquals(0, PregnancyCalculator.parseVaccineMinAgeMonths("Sơ sinh"))
        assertEquals(9, PregnancyCalculator.parseVaccineMinAgeMonths("9 tháng"))
        assertEquals(108, PregnancyCalculator.parseVaccineMinAgeMonths("9 - 17 tuổi"))

        val completed = mapOf("bcg" to "2026-02-01", "hepb_0" to "2026-02-01")
        val priorityAt9m = PregnancyCalculator.pickPriorityVaccines(dataset.vaccines, completed, babyAgeMonths = 9)
        assertTrue(priorityAt9m.none { it.id == "bcg" || it.id == "hepb_0" })
        assertTrue(priorityAt9m.any { it.ageGroup == "9 tháng" })
        assertTrue(priorityAt9m.none { PregnancyCalculator.parseVaccineMinAgeMonths(it.ageGroup) > 10 })
    }

    @Test
    fun `ImageWebpOptimizer targets 90 quality under 300KB cap and detects legacy formats`() {
        val jpegUrl = "data:image/jpeg;base64,/9j/4AAQSkZJRg=="
        val webpUrl = "data:image/webp;base64,UklGRh4AAABXRUJQ"
        val pngUrl = "data:image/png;base64,iVBORw0KGgo="

        assertTrue(ImageWebpOptimizer.isWebpDataUrl(webpUrl))
        assertFalse(ImageWebpOptimizer.isWebpDataUrl(jpegUrl))
        assertTrue(ImageWebpOptimizer.isConvertibleLegacyDataUrl(jpegUrl))
        assertTrue(ImageWebpOptimizer.isConvertibleLegacyDataUrl(pngUrl))
        assertFalse(ImageWebpOptimizer.isConvertibleLegacyDataUrl(webpUrl))
        assertEquals("WebP", ImageWebpOptimizer.extractImageFormatLabel(webpUrl))
        assertEquals("JPEG", ImageWebpOptimizer.extractImageFormatLabel(jpegUrl))
        assertEquals("PNG", ImageWebpOptimizer.extractImageFormatLabel(pngUrl))

        val schedule = ImageWebpOptimizer.buildPhotoCompressionSchedule(1440)
        assertEquals(1440, schedule.first().maxDim)
        assertEquals(90, schedule.first().quality)
        assertTrue(schedule.any { it.maxDim == 1280 })
        assertTrue(schedule.any { it.maxDim == 1080 })
        assertTrue(ImageWebpOptimizer.MAX_PHOTO_BINARY_BYTES * 4 / 3 < ImageWebpOptimizer.MAX_PHOTO_DATA_URL_BYTES)
        assertEquals(300 * 1024, ImageWebpOptimizer.MAX_PHOTO_DATA_URL_BYTES)
        assertEquals("142 KB", ImageWebpOptimizer.formatReadableSize(142 * 1024L))
    }

    @Test
    fun `ImageBackupStore preserves original image without overwriting and supports clean restore`() {
        val tempDir = File(System.getProperty("java.io.tmpdir"), "hellobaby_bkp_test_${System.currentTimeMillis()}")
        try {
            val store = ImageBackupStore(tempDir)
            val originalPayload = ByteArray(180_000) { (it % 127).toByte() }
            val originalDataUrl = "data:image/jpeg;base64," + java.util.Base64.getEncoder().encodeToString(originalPayload)

            val saved = store.saveBackupIfAbsent(
                key = "photo_p1",
                kind = "photo",
                targetId = "p1",
                originalDataUrl = originalDataUrl,
                webpBytes = 110_000
            )
            assertTrue(saved)

            // Re-running with WebP payload or different size must NOT overwrite original backup
            val fakeWebp = "data:image/webp;base64,UklGRh4AAABXRUJQ"
            assertFalse(store.saveBackupIfAbsent("photo_p1", "photo", "p1", fakeWebp, 100))

            val summary = store.loadSummary()
            assertEquals(1, summary.count)
            assertEquals(180_000L, summary.totalOriginalBytes)
            assertEquals(70_000L, summary.savedBytes)
            assertEquals(originalDataUrl, store.readBackupDataUrl(summary.entries.first()))

            val cleared = store.clearAllBackups()
            assertEquals(1, cleared)
            assertEquals(0, store.loadSummary().count)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `GalleryThumbDiskCache enforces LRU budget and fastPhotoKey differentiates O1 payloads cleanly`() {
        val cacheDir = File(System.getProperty("java.io.tmpdir"), "hellobaby_gallery_cache_${System.currentTimeMillis()}")
        try {
            val cache = GalleryThumbDiskCache(cacheDir, maxCacheBytes = 100L)
            assertTrue(cache.putBytes("photo_1", ByteArray(60) { 1 }))
            Thread.sleep(15)
            assertTrue(cache.putBytes("photo_2", ByteArray(60) { 2 }))
            // Oldest (photo_1) must be evicted to keep disk cache within 100B budget
            assertFalse(cache.hasCached("photo_1"))
            assertTrue(cache.hasCached("photo_2"))
            assertEquals(60L, cache.computeStats().diskThumbBytes)
            assertEquals(1, cache.clearAll())
            assertEquals(0, cache.computeStats().diskThumbCount)
        } finally {
            cacheDir.deleteRecursively()
        }

        val longA = "data:image/webp;base64," + "A".repeat(200_000)
        val longB = "data:image/webp;base64," + "A".repeat(100_000) + "B".repeat(100_000)
        val keyA = GalleryImageCache.fastPhotoKey("p1", longA)
        val keyB = GalleryImageCache.fastPhotoKey("p1", longB)
        assertTrue(keyA.isNotBlank() && keyB.isNotBlank())
        assertNotEquals(keyA, keyB)
        assertNotEquals(keyA, GalleryImageCache.fastPhotoKey("p2", longA))
        assertNotEquals(
            GalleryImageCache.fastDataUrlKey("avt", longA, 256),
            GalleryImageCache.fastDataUrlKey("avt", longA, 512)
        )
    }
}
