package vn.personal.thaikyba.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream

object ThaiKyDataRepository {

    fun loadFromAssets(context: Context): ThaiKyDataset {
        return context.assets.open("thaiky_data.json").use { parseJsonStream(it) }
    }

    fun parseJsonStream(stream: InputStream): ThaiKyDataset {
        val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)

        val weeksJson = root.getJSONArray("weeks")
        val weeks = buildList {
            for (i in 0 until weeksJson.length()) {
                val obj = weeksJson.getJSONObject(i)
                add(
                    PregnancyWeek(
                        week = obj.getInt("week"),
                        size = obj.getString("size"),
                        weight = obj.getString("weight"),
                        emoji = obj.getString("emoji"),
                        baby = obj.getString("baby"),
                        mom = obj.getString("mom"),
                        advice = obj.getString("advice"),
                        symptoms = obj.optStringList("symptoms"),
                        toDoList = obj.optStringList("toDoList"),
                        detail = obj.optStringList("detail")
                    )
                )
            }
        }

        val foodsJson = root.getJSONArray("foods")
        val foods = buildList {
            for (i in 0 until foodsJson.length()) {
                val obj = foodsJson.getJSONObject(i)
                add(
                    FoodItem(
                        name = obj.getString("name"),
                        status = obj.getString("status"),
                        desc = obj.getString("desc"),
                        cat = obj.getString("cat"),
                        calories = obj.optInt("calories", 0)
                    )
                )
            }
        }

        val precautionsJson = root.getJSONArray("precautions")
        val precautions = buildList {
            for (i in 0 until precautionsJson.length()) {
                val obj = precautionsJson.getJSONObject(i)
                add(
                    PrecautionItem(
                        category = obj.getString("category"),
                        title = obj.getString("title"),
                        status = obj.getString("status"),
                        statusText = obj.getString("statusText"),
                        description = obj.optString("description", ""),
                        folkBelief = obj.optString("folkBelief", ""),
                        scienceExplain = obj.optString("scienceExplain", "")
                    )
                )
            }
        }

        val milestonesJson = root.getJSONArray("milestones")
        val milestones = buildList {
            for (i in 0 until milestonesJson.length()) {
                val obj = milestonesJson.getJSONObject(i)
                val med = obj.optJSONObject("medDetails")
                add(
                    CheckupMilestone(
                        week = obj.getInt("week"),
                        title = obj.getString("title"),
                        desc = obj.getString("desc"),
                        timeWindow = med?.optString("timeWindow", "") ?: "",
                        tests = med?.optStringList("tests") ?: emptyList(),
                        screenings = med?.optStringList("screenings") ?: emptyList(),
                        preparation = med?.optString("preparation", "") ?: ""
                    )
                )
            }
        }

        val quotesJson = root.getJSONArray("quotes")
        val quotes = buildList {
            for (i in 0 until quotesJson.length()) {
                add(quotesJson.getString(i))
            }
        }

        val babyMilestonesJson = root.optJSONArray("babyMilestones") ?: JSONArray()
        val babyMilestones = buildList {
            for (i in 0 until babyMilestonesJson.length()) {
                val obj = babyMilestonesJson.getJSONObject(i)
                val easy = obj.optJSONObject("easyRoutine")
                add(
                    BabyMilestoneData(
                        month = obj.getInt("month"),
                        title = obj.getString("title"),
                        headline = obj.getString("headline"),
                        motorGross = obj.optStringList("motorGross"),
                        motorFine = obj.optStringList("motorFine"),
                        sensoryCognitive = obj.optStringList("sensoryCognitive"),
                        socialLanguage = obj.optStringList("socialLanguage"),
                        easyName = easy?.optString("name", "") ?: "",
                        easyWakeWindow = easy?.optString("wakeWindow", "") ?: "",
                        easyNapCount = easy?.optString("napCount", "") ?: "",
                        easyNightSleep = easy?.optString("nightSleep", "") ?: "",
                        easyDesc = easy?.optString("description", "") ?: "",
                        feedingSleep = obj.optString("feedingSleep", ""),
                        playTips = obj.optStringList("playTips"),
                        redFlags = obj.optStringList("redFlags"),
                        illustrationKey = obj.optString("illustrationKey", ""),
                        careTips = obj.optStringList("careTips"),
                        sourceName = obj.optString("sourceName", ""),
                        sourceUrl = obj.optString("sourceUrl", ""),
                        youtubeTitle = obj.optString("youtubeTitle", ""),
                        youtubeUrl = obj.optString("youtubeUrl", "")
                    )
                )
            }
        }

        val whoObj = root.optJSONObject("whoTables")
        val whoTables = if (whoObj != null) {
            WhoTables(
                weightBoys = parseWhoMap(whoObj.optJSONObject("weightBoys")),
                weightGirls = parseWhoMap(whoObj.optJSONObject("weightGirls")),
                heightBoys = parseWhoMap(whoObj.optJSONObject("heightBoys")),
                heightGirls = parseWhoMap(whoObj.optJSONObject("heightGirls")),
                weightBoysLms = parseWhoLmsList(whoObj.optJSONArray("weightBoysLms")),
                weightGirlsLms = parseWhoLmsList(whoObj.optJSONArray("weightGirlsLms")),
                heightBoysLms = parseWhoLmsList(whoObj.optJSONArray("heightBoysLms")),
                heightGirlsLms = parseWhoLmsList(whoObj.optJSONArray("heightGirlsLms")),
                heightStandingBoysLms = parseWhoLmsList(whoObj.optJSONArray("heightStandingBoysLms")),
                heightStandingGirlsLms = parseWhoLmsList(whoObj.optJSONArray("heightStandingGirlsLms")),
                wflBoysLms = parseWhoLmsList(whoObj.optJSONArray("wflBoysLms")),
                wflGirlsLms = parseWhoLmsList(whoObj.optJSONArray("wflGirlsLms")),
                wfhBoysLms = parseWhoLmsList(whoObj.optJSONArray("wfhBoysLms")),
                wfhGirlsLms = parseWhoLmsList(whoObj.optJSONArray("wfhGirlsLms")),
                bmiBoysLms = parseWhoLmsList(whoObj.optJSONArray("bmiBoysLms")),
                bmiGirlsLms = parseWhoLmsList(whoObj.optJSONArray("bmiGirlsLms"))
            )
        } else {
            WhoTables()
        }

        val vaccinesJson = root.optJSONArray("vaccines") ?: JSONArray()
        val vaccines = buildList {
            for (i in 0 until vaccinesJson.length()) {
                val obj = vaccinesJson.getJSONObject(i)
                add(
                    VaccineItem(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        ageGroup = obj.getString("ageGroup"),
                        disease = obj.getString("disease"),
                        description = obj.getString("description")
                    )
                )
            }
        }

        val storiesJson = root.optJSONArray("stories") ?: JSONArray()
        val stories = buildList {
            for (i in 0 until storiesJson.length()) {
                val obj = storiesJson.getJSONObject(i)
                add(
                    ThaiGiaoStory(
                        id = obj.getInt("id"),
                        title = obj.getString("title"),
                        summary = obj.getString("summary"),
                        content = obj.getString("content")
                    )
                )
            }
        }

        val bagJson = root.optJSONArray("hospitalBagDefaults") ?: JSONArray()
        val hospitalBagDefaults = buildList {
            for (i in 0 until bagJson.length()) {
                val obj = bagJson.getJSONObject(i)
                add(
                    HospitalBagItem(
                        id = "def_$i",
                        label = obj.getString("label"),
                        category = obj.getString("category"),
                        isChecked = false
                    )
                )
            }
        }

        val guidesJson = root.optJSONArray("newbornGuides") ?: JSONArray()
        val newbornGuides = buildList {
            for (i in 0 until guidesJson.length()) {
                val obj = guidesJson.getJSONObject(i)
                add(
                    NewbornCareGuide(
                        id = obj.getString("id"),
                        category = obj.getString("category"),
                        title = obj.getString("title"),
                        badge = obj.getString("badge"),
                        summary = obj.getString("summary"),
                        keyPoints = obj.optStringList("keyPoints"),
                        warningSigns = obj.optStringList("warningSigns"),
                        illustrationKey = obj.optString("illustrationKey", ""),
                        secondaryIllustrationKey = obj.optString("secondaryIllustrationKey", ""),
                        actionSteps = obj.optStringList("actionSteps"),
                        sourceName = obj.optString("sourceName", ""),
                        sourceUrl = obj.optString("sourceUrl", ""),
                        youtubeTitle = obj.optString("youtubeTitle", ""),
                        youtubeUrl = obj.optString("youtubeUrl", "")
                    )
                )
            }
        }

        val diseasesJson = root.optJSONArray("pediatricDiseases") ?: JSONArray()
        val pediatricDiseases = buildList {
            for (i in 0 until diseasesJson.length()) {
                val obj = diseasesJson.getJSONObject(i)
                add(
                    PediatricDiseaseItem(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        badge = obj.optString("badge", ""),
                        category = obj.optString("category", "respiratory_fever"),
                        ageRisk = obj.optString("ageRisk", ""),
                        summary = obj.optString("summary", ""),
                        symptoms = obj.optStringList("symptoms"),
                        homeCareSteps = obj.optStringList("homeCareSteps"),
                        avoidActions = obj.optStringList("avoidActions"),
                        redFlags = obj.optStringList("redFlags"),
                        illustrationKey = obj.optString("illustrationKey", ""),
                        secondaryIllustrationKey = obj.optString("secondaryIllustrationKey", ""),
                        sourceName = obj.optString("sourceName", ""),
                        sourceUrl = obj.optString("sourceUrl", ""),
                        youtubeTitle = obj.optString("youtubeTitle", ""),
                        youtubeUrl = obj.optString("youtubeUrl", "")
                    )
                )
            }
        }

        return ThaiKyDataset(
            weeks = weeks,
            foods = foods,
            precautions = precautions,
            milestones = milestones,
            quotes = quotes,
            babyMilestones = babyMilestones,
            whoTables = whoTables,
            vaccines = vaccines,
            stories = stories,
            hospitalBagDefaults = hospitalBagDefaults,
            newbornGuides = newbornGuides,
            pediatricDiseases = pediatricDiseases
        )
    }

    private fun parseWhoMap(obj: JSONObject?): Map<Int, WhoRecord> {
        if (obj == null) return emptyMap()
        val result = mutableMapOf<Int, WhoRecord>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val month = k.toIntOrNull() ?: continue
            val rec = obj.getJSONObject(k)
            result[month] = WhoRecord(
                m3 = rec.getDouble("m3"),
                m15 = rec.getDouble("m15"),
                m50 = rec.getDouble("m50"),
                m85 = rec.getDouble("m85"),
                m97 = rec.getDouble("m97")
            )
        }
        return result
    }

    private fun parseWhoLmsList(arr: JSONArray?): List<WhoLmsPoint> {
        if (arr == null) return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                add(
                    WhoLmsPoint(
                        x = obj.optDouble("x", 0.0),
                        l = obj.optDouble("l", 1.0),
                        m = obj.optDouble("m", 0.0),
                        s = obj.optDouble("s", 0.0)
                    )
                )
            }
        }.sortedBy { it.x }
    }

    private fun JSONObject.optStringList(key: String): List<String> {
        val arr: JSONArray = optJSONArray(key) ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                add(arr.getString(i))
            }
        }
    }
}
