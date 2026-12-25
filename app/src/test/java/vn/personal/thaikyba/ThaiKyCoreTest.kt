package vn.personal.thaikyba

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.personal.thaikyba.data.FoodItem
import vn.personal.thaikyba.data.GitHubUpdateChecker
import vn.personal.thaikyba.data.PregnancyCalculator
import vn.personal.thaikyba.data.PregnancyProfile
import vn.personal.thaikyba.data.ThaiKyDataRepository
import vn.personal.thaikyba.data.VisitNote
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
}
