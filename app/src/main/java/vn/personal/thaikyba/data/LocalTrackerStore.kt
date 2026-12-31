package vn.personal.thaikyba.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LocalTrackerStore(context: Context) {
    private val prefs = context.getSharedPreferences("thaikyba_local_v1", Context.MODE_PRIVATE)

    fun loadProfile(): PregnancyProfile {
        val name = prefs.getString(KEY_MOTHER_NAME, "Mẹ bầu xinh đẹp") ?: "Mẹ bầu xinh đẹp"
        val due = if (prefs.contains(KEY_DUE_EPOCH_DAY)) prefs.getLong(KEY_DUE_EPOCH_DAY, 0L) else null
        val mode = prefs.getString(KEY_APP_MODE, "pregnancy") ?: "pregnancy"
        val avatar = prefs.getString(KEY_MOTHER_AVATAR, "") ?: ""
        val babyAvatar = prefs.getString(KEY_BABY_AVATAR, "") ?: ""
        val babyInfo = BabyInfo(
            name = (prefs.getString(KEY_BABY_NAME, "Em bé đáng yêu") ?: "Em bé đáng yêu").ifBlank { "Em bé đáng yêu" },
            gender = prefs.getString(KEY_BABY_GENDER, "girl") ?: "girl",
            dob = prefs.getString(KEY_BABY_DOB, "") ?: "",
            birthWeightKg = prefs.getFloat(KEY_BABY_BIRTH_W, 0f).toDouble(),
            birthHeightCm = prefs.getFloat(KEY_BABY_BIRTH_H, 0f).toDouble()
        )
        val gain = prefs.getString(KEY_WEIGHT_GAIN, "") ?: ""
        val examCost = prefs.getLong(KEY_EXAM_COST, 0L)
        val shoppingCost = prefs.getLong(KEY_SHOPPING_COST, 0L)
        val mealSummary = prefs.getString(KEY_MEAL_SUMMARY, "") ?: ""
        val bloodType = prefs.getString(KEY_BLOOD_TYPE, "") ?: ""
        val bhyt = prefs.getString(KEY_BHYT, "") ?: ""
        val cccd = prefs.getString(KEY_CCCD, "") ?: ""
        val phoneWife = prefs.getString(KEY_PHONE_WIFE, "") ?: ""
        val allergy = prefs.getString(KEY_ALLERGY, "") ?: ""
        val syncRole = prefs.getString(KEY_SYNC_ROLE, "primary") ?: "primary"
        val partnerUid = prefs.getString(KEY_PARTNER_UID, "") ?: ""
        val partnerName = prefs.getString(KEY_PARTNER_NAME, "") ?: ""
        return PregnancyProfile(
            motherName = name,
            dueEpochDay = due,
            appMode = mode,
            avatarBase64 = avatar,
            babyAvatarBase64 = babyAvatar,
            babyInfo = babyInfo,
            motherWeightGainKg = gain,
            examCostVnd = examCost,
            shoppingCostVnd = shoppingCost,
            lastMealSummary = mealSummary,
            bloodType = bloodType,
            bhyt = bhyt,
            cccd = cccd,
            phoneWife = phoneWife,
            allergy = allergy,
            syncRole = syncRole,
            partnerUid = partnerUid,
            partnerName = partnerName
        )
    }

    fun saveProfile(profile: PregnancyProfile) {
        prefs.edit().apply {
            putString(KEY_MOTHER_NAME, profile.motherName.ifBlank { "Mẹ bầu xinh đẹp" })
            putString(KEY_APP_MODE, profile.appMode)
            putString(KEY_MOTHER_AVATAR, profile.avatarBase64)
            putString(KEY_BABY_AVATAR, profile.babyAvatarBase64)
            putString(KEY_BABY_NAME, profile.babyInfo.name)
            putString(KEY_BABY_GENDER, profile.babyInfo.gender)
            putString(KEY_BABY_DOB, profile.babyInfo.dob)
            putFloat(KEY_BABY_BIRTH_W, profile.babyInfo.birthWeightKg.toFloat())
            putFloat(KEY_BABY_BIRTH_H, profile.babyInfo.birthHeightCm.toFloat())
            putString(KEY_WEIGHT_GAIN, profile.motherWeightGainKg)
            putLong(KEY_EXAM_COST, profile.examCostVnd)
            putLong(KEY_SHOPPING_COST, profile.shoppingCostVnd)
            putString(KEY_MEAL_SUMMARY, profile.lastMealSummary)
            putString(KEY_BLOOD_TYPE, profile.bloodType)
            putString(KEY_BHYT, profile.bhyt)
            putString(KEY_CCCD, profile.cccd)
            putString(KEY_PHONE_WIFE, profile.phoneWife)
            putString(KEY_ALLERGY, profile.allergy)
            putString(KEY_SYNC_ROLE, profile.syncRole)
            putString(KEY_PARTNER_UID, profile.partnerUid)
            putString(KEY_PARTNER_NAME, profile.partnerName)
            if (profile.dueEpochDay != null) {
                putLong(KEY_DUE_EPOCH_DAY, profile.dueEpochDay)
            } else {
                remove(KEY_DUE_EPOCH_DAY)
            }
        }.apply()
    }

    fun loadKickSessions(): List<KickSession> {
        val raw = prefs.getString(KEY_KICK_SESSIONS, "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    KickSession(
                        id = obj.getString("id"),
                        dateLabel = obj.getString("dateLabel"),
                        timeLabel = obj.getString("timeLabel"),
                        durationMinutes = obj.getInt("durationMinutes"),
                        kicksCount = obj.getInt("kicksCount"),
                        status = obj.getString("status")
                    )
                )
            }
        }
    }

    fun saveKickSessions(list: List<KickSession>) {
        val arr = JSONArray()
        list.take(50).forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("dateLabel", item.dateLabel)
                    put("timeLabel", item.timeLabel)
                    put("durationMinutes", item.durationMinutes)
                    put("kicksCount", item.kicksCount)
                    put("status", item.status)
                }
            )
        }
        prefs.edit().putString(KEY_KICK_SESSIONS, arr.toString()).apply()
    }

    fun loadCompletedMilestones(): Set<Int> {
        val raw = prefs.getStringSet(KEY_DONE_MILESTONES, emptySet()) ?: emptySet()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun saveCompletedMilestones(weeks: Set<Int>) {
        prefs.edit().putStringSet(KEY_DONE_MILESTONES, weeks.map { it.toString() }.toSet()).apply()
    }

    fun loadVisitNotes(): List<VisitNote> {
        val raw = prefs.getString(KEY_VISIT_NOTES, "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    VisitNote(
                        id = obj.optString("id"),
                        dateLabel = obj.optString("dateLabel"),
                        weekNumber = obj.optInt("weekNumber", 0),
                        title = obj.optString("title"),
                        note = obj.optString("note"),
                        timeLabel = obj.optString("timeLabel", ""),
                        location = obj.optString("location", ""),
                        doctorName = obj.optString("doctorName", ""),
                        costVnd = obj.optLong("costVnd", 0L),
                        visitIsoDate = obj.optString("visitIsoDate", "")
                    )
                )
            }
        }
    }

    fun saveVisitNotes(notes: List<VisitNote>) {
        val arr = JSONArray()
        notes.take(150).forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("dateLabel", item.dateLabel)
                    put("weekNumber", item.weekNumber)
                    put("title", item.title)
                    put("note", item.note)
                    put("timeLabel", item.timeLabel)
                    put("location", item.location)
                    put("doctorName", item.doctorName)
                    put("costVnd", item.costVnd)
                    put("visitIsoDate", item.visitIsoDate)
                }
            )
        }
        prefs.edit().putString(KEY_VISIT_NOTES, arr.toString()).apply()
    }

    fun loadThemeMode(): AppThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name
        return runCatching { AppThemeMode.valueOf(raw) }.getOrDefault(AppThemeMode.SYSTEM)
    }

    fun saveThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun loadDynamicColor(): Boolean = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)

    fun saveDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
    }

    fun loadGrowthStandard(): GrowthStandardMode {
        val raw = prefs.getString(KEY_GROWTH_STANDARD, GrowthStandardMode.VIETNAM_MOH.name)
            ?: GrowthStandardMode.VIETNAM_MOH.name
        return runCatching { GrowthStandardMode.valueOf(raw) }.getOrDefault(GrowthStandardMode.VIETNAM_MOH)
    }

    fun saveGrowthStandard(mode: GrowthStandardMode) {
        prefs.edit().putString(KEY_GROWTH_STANDARD, mode.name).apply()
    }

    fun loadShowQuickCareLog(): Boolean = prefs.getBoolean(KEY_SHOW_QUICK_CARE_LOG, false)

    fun saveShowQuickCareLog(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_QUICK_CARE_LOG, enabled).apply()
    }

    fun loadAutoWebpMigrationPaused(): Boolean = prefs.getBoolean(KEY_AUTO_WEBP_PAUSED, false)

    fun saveAutoWebpMigrationPaused(paused: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_WEBP_PAUSED, paused).apply()
    }

    fun loadDriveSyncEnabled(): Boolean = prefs.getBoolean(KEY_DRIVE_SYNC_ENABLED, false)

    fun saveDriveSyncEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DRIVE_SYNC_ENABLED, enabled).apply()
    }

    fun clearAllLocalData() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_MOTHER_NAME = "mother_name"
        const val KEY_DUE_EPOCH_DAY = "due_epoch_day"
        const val KEY_APP_MODE = "app_mode"
        const val KEY_WEIGHT_GAIN = "mother_weight_gain"
        const val KEY_EXAM_COST = "exam_cost_vnd"
        const val KEY_SHOPPING_COST = "shopping_cost_vnd"
        const val KEY_MEAL_SUMMARY = "last_meal_summary"
        const val KEY_KICK_SESSIONS = "kick_sessions_json"
        const val KEY_DONE_MILESTONES = "done_milestones"
        const val KEY_VISIT_NOTES = "visit_notes_json"
        const val KEY_BLOOD_TYPE = "blood_type"
        const val KEY_BHYT = "bhyt"
        const val KEY_CCCD = "cccd"
        const val KEY_PHONE_WIFE = "phone_wife"
        const val KEY_ALLERGY = "allergy"
        const val KEY_SYNC_ROLE = "sync_role"
        const val KEY_PARTNER_UID = "partner_uid"
        const val KEY_PARTNER_NAME = "partner_name"
        const val KEY_THEME_MODE = "ui_theme_mode"
        const val KEY_DYNAMIC_COLOR = "ui_dynamic_color"
        const val KEY_GROWTH_STANDARD = "growth_standard_mode"
        const val KEY_SHOW_QUICK_CARE_LOG = "show_quick_care_log"
        const val KEY_AUTO_WEBP_PAUSED = "auto_webp_migration_paused"
        const val KEY_DRIVE_SYNC_ENABLED = "drive_appdata_sync_enabled"
        const val KEY_MOTHER_AVATAR = "mother_avatar_b64"
        const val KEY_BABY_AVATAR = "baby_avatar_b64"
        const val KEY_BABY_NAME = "baby_name"
        const val KEY_BABY_GENDER = "baby_gender"
        const val KEY_BABY_DOB = "baby_dob"
        const val KEY_BABY_BIRTH_W = "baby_birth_w_kg"
        const val KEY_BABY_BIRTH_H = "baby_birth_h_cm"
    }
}
