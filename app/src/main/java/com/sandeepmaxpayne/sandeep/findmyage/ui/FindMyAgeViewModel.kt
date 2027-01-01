package com.sandeepmaxpayne.sandeep.findmyage.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sandeepmaxpayne.sandeep.findmyage.data.ProfileRepository
import com.sandeepmaxpayne.sandeep.findmyage.domain.AgeBreakdown
import com.sandeepmaxpayne.sandeep.findmyage.domain.AgeCalculatorEngine
import com.sandeepmaxpayne.sandeep.findmyage.domain.BirthIdentityEngine
import com.sandeepmaxpayne.sandeep.findmyage.domain.BirthIdentityReport
import com.sandeepmaxpayne.sandeep.findmyage.domain.BirthProfile
import com.sandeepmaxpayne.sandeep.findmyage.domain.ComparisonResult
import com.sandeepmaxpayne.sandeep.findmyage.domain.LifeStats
import com.sandeepmaxpayne.sandeep.findmyage.domain.MilestoneItem
import com.sandeepmaxpayne.sandeep.findmyage.domain.NextBirthdayInfo
import com.sandeepmaxpayne.sandeep.findmyage.domain.PlaceOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

data class FindMyAgeUiState(
    val profileName: String = "My Profile",
    val birthDate: LocalDate = LocalDate.of(1996, 8, 15),
    val birthTime: LocalTime? = null,
    val birthPlace: String = "",
    val selectedPlaceId: String? = null,
    val referenceDateTime: LocalDateTime = LocalDateTime.now(),
    val age: AgeBreakdown = AgeCalculatorEngine.calculateExactAge(LocalDate.of(1996, 8, 15)),
    val stats: LifeStats = AgeCalculatorEngine.calculateLifeStats(LocalDate.of(1996, 8, 15)),
    val nextBirthday: NextBirthdayInfo = AgeCalculatorEngine.calculateNextBirthday(LocalDate.of(1996, 8, 15)),
    val milestones: List<MilestoneItem> = AgeCalculatorEngine.calculateMilestones(LocalDate.of(1996, 8, 15)),
    val identity: BirthIdentityReport = BirthIdentityEngine.buildReport(LocalDate.of(1996, 8, 15)),
    val compareName: String = "Friend / Partner",
    val compareDate: LocalDate = LocalDate.of(1998, 3, 21),
    val comparison: ComparisonResult = AgeCalculatorEngine.compareDates(
        "My Profile", LocalDate.of(1996, 8, 15),
        "Friend / Partner", LocalDate.of(1998, 3, 21)
    ),
    val savedProfiles: List<BirthProfile> = emptyList(),
    val statusBanner: String? = null
)

class FindMyAgeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProfileRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        run {
            val saved = repository.loadProfiles()
            val initial = saved.firstOrNull()
            val baseDate = initial?.birthDate ?: LocalDate.of(1996, 8, 15)
            val baseTime = initial?.birthTime
            val baseName = initial?.name ?: "My Profile"
            val basePlace = initial?.birthPlace ?: ""
            val basePlaceId = initial?.selectedPlaceId
            recompute(
                FindMyAgeUiState(
                    profileName = baseName,
                    birthDate = baseDate,
                    birthTime = baseTime,
                    birthPlace = basePlace,
                    selectedPlaceId = basePlaceId,
                    savedProfiles = saved
                ),
                LocalDateTime.now()
            )
        }
    )
    val uiState: StateFlow<FindMyAgeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                val now = LocalDateTime.now()
                _uiState.update { current ->
                    current.copy(
                        referenceDateTime = now,
                        age = AgeCalculatorEngine.calculateExactAge(current.birthDate, current.birthTime, now),
                        stats = AgeCalculatorEngine.calculateLifeStats(current.birthDate, current.birthTime, now),
                        nextBirthday = AgeCalculatorEngine.calculateNextBirthday(current.birthDate, now)
                    )
                }
            }
        }
    }

    fun updateBirthDate(date: LocalDate) {
        _uiState.update { current ->
            recompute(current.copy(birthDate = date, statusBanner = null), LocalDateTime.now())
        }
    }

    fun updateBirthTime(time: LocalTime?) {
        _uiState.update { current ->
            recompute(current.copy(birthTime = time, statusBanner = null), LocalDateTime.now())
        }
    }

    fun updateProfileName(name: String) {
        _uiState.update { current ->
            recompute(current.copy(profileName = name), LocalDateTime.now())
        }
    }

    fun updateBirthPlace(place: String, matchedOption: PlaceOption? = null) {
        _uiState.update { current ->
            recompute(
                current.copy(
                    birthPlace = matchedOption?.let { "${it.city}, ${it.country}" } ?: place,
                    selectedPlaceId = matchedOption?.id,
                    statusBanner = null
                ),
                LocalDateTime.now()
            )
        }
    }

    fun clearBirthPlace() {
        _uiState.update { current ->
            recompute(current.copy(birthPlace = "", selectedPlaceId = null), LocalDateTime.now())
        }
    }

    fun updateCompareProfile(name: String, date: LocalDate) {
        _uiState.update { current ->
            recompute(current.copy(compareName = name, compareDate = date), LocalDateTime.now())
        }
    }

    fun saveCurrentProfile() {
        val state = _uiState.value
        val displayName = state.profileName.trim().ifEmpty { "Saved Profile" }
        val profile = BirthProfile(
            id = UUID.randomUUID().toString(),
            name = displayName,
            birthDate = state.birthDate,
            birthTime = state.birthTime,
            birthPlace = state.birthPlace.trim(),
            selectedPlaceId = state.selectedPlaceId
        )
        val updated = repository.upsertProfile(profile)
        _uiState.update {
            it.copy(
                savedProfiles = updated,
                statusBanner = "Saved \"$displayName\" locally on this device."
            )
        }
    }

    fun loadProfile(profile: BirthProfile) {
        _uiState.update { current ->
            recompute(
                current.copy(
                    profileName = profile.name,
                    birthDate = profile.birthDate,
                    birthTime = profile.birthTime,
                    birthPlace = profile.birthPlace,
                    selectedPlaceId = profile.selectedPlaceId,
                    statusBanner = "Loaded \"${profile.name}\"."
                ),
                LocalDateTime.now()
            )
        }
    }

    fun deleteProfile(profileId: String) {
        val updated = repository.deleteProfile(profileId)
        _uiState.update {
            it.copy(
                savedProfiles = updated,
                statusBanner = "Profile removed from this device."
            )
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun buildShareSummary(): String {
        val s = _uiState.value
        val fmt = DateTimeFormatter.ofPattern("MMMM d, yyyy")
        val id = s.identity
        return buildString {
            appendLine("✨ ${s.profileName.ifBlank { "My" }} — Birth Identity Summary")
            appendLine("Born: ${s.birthDate.format(fmt)} (${id.weekday.dayName})")
            appendLine("Exact Age: ${s.age.years}y ${s.age.months}m ${s.age.days}d")
            appendLine("Next Birthday: Turning ${s.nextBirthday.turningAge} in ${s.nextBirthday.daysRemaining} days")
            appendLine()
            appendLine("• Western Zodiac: ${id.zodiac.symbol} ${id.zodiac.name} (${id.zodiac.element})")
            appendLine("• Chinese Zodiac: ${id.chineseZodiac.symbol} ${id.chineseZodiac.element} ${id.chineseZodiac.animal} (${id.chineseZodiac.polarity})")
            appendLine("• Birthstone: ${id.birthstone.primaryStone} (${id.birthstone.colorName})")
            appendLine("• Birth Flower: ${id.birthFlower.primaryFlower} / ${id.birthFlower.secondaryFlower}")
            appendLine("• Generation: ${id.generation.name}")
            appendLine("• Birth Color: ${id.birthColor.colorName} (${id.birthColor.hexCode})")
            if (id.resolvedPlaceLabel != null) {
                appendLine("• Birthplace: ${id.resolvedPlaceLabel} (${id.horoscope.birthSeason})")
            }
            appendLine()
            append("Calculated offline with Find My Age v2.0")
        }
    }

    private fun recompute(state: FindMyAgeUiState, now: LocalDateTime): FindMyAgeUiState {
        return state.copy(
            referenceDateTime = now,
            age = AgeCalculatorEngine.calculateExactAge(state.birthDate, state.birthTime, now),
            stats = AgeCalculatorEngine.calculateLifeStats(state.birthDate, state.birthTime, now),
            nextBirthday = AgeCalculatorEngine.calculateNextBirthday(state.birthDate, now),
            milestones = AgeCalculatorEngine.calculateMilestones(state.birthDate, now.toLocalDate()),
            identity = BirthIdentityEngine.buildReport(
                birthDate = state.birthDate,
                birthTime = state.birthTime,
                birthPlace = state.birthPlace,
                selectedPlaceId = state.selectedPlaceId,
                referenceDate = now.toLocalDate()
            ),
            comparison = AgeCalculatorEngine.compareDates(
                firstName = state.profileName.ifBlank { "Profile A" },
                firstDate = state.birthDate,
                secondName = state.compareName.ifBlank { "Profile B" },
                secondDate = state.compareDate
            )
        )
    }
}
