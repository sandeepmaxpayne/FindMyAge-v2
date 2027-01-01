package com.sandeepmaxpayne.sandeep.findmyage.data

import android.content.Context
import com.sandeepmaxpayne.sandeep.findmyage.domain.BirthProfile
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

class ProfileRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProfiles(): List<BirthProfile> {
        val raw = prefs.getString(KEY_PROFILES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val date = LocalDate.parse(obj.getString("birthDate"))
                    val time = obj.optString("birthTime", "").takeIf { it.isNotBlank() }?.let {
                        runCatching { LocalTime.parse(it) }.getOrNull()
                    }
                    add(
                        BirthProfile(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            name = obj.optString("name", "Profile"),
                            birthDate = date,
                            birthTime = time,
                            birthPlace = obj.optString("birthPlace", ""),
                            selectedPlaceId = obj.optString("selectedPlaceId", "").ifBlank { null }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveProfiles(profiles: List<BirthProfile>) {
        val array = JSONArray()
        profiles.forEach { profile ->
            val obj = JSONObject().apply {
                put("id", profile.id)
                put("name", profile.name)
                put("birthDate", profile.birthDate.toString())
                put("birthTime", profile.birthTime?.toString() ?: "")
                put("birthPlace", profile.birthPlace)
                put("selectedPlaceId", profile.selectedPlaceId ?: "")
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_PROFILES, array.toString()).apply()
    }

    fun upsertProfile(profile: BirthProfile): List<BirthProfile> {
        val existing = loadProfiles().toMutableList()
        val index = existing.indexOfFirst { it.id == profile.id }
        if (index >= 0) {
            existing[index] = profile
        } else {
            existing.add(0, profile)
        }
        val capped = existing.take(20)
        saveProfiles(capped)
        return capped
    }

    fun deleteProfile(profileId: String): List<BirthProfile> {
        val updated = loadProfiles().filterNot { it.id == profileId }
        saveProfiles(updated)
        return updated
    }

    fun clearAll() {
        prefs.edit().remove(KEY_PROFILES).apply()
    }

    companion object {
        private const val PREFS_NAME = "find_my_age_prefs"
        private const val KEY_PROFILES = "saved_profiles_json"
    }
}
