package com.sandeepmaxpayne.sandeep.findmyage.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandeepmaxpayne.sandeep.findmyage.domain.AgeBreakdown
import com.sandeepmaxpayne.sandeep.findmyage.domain.AgeCalculatorEngine
import com.sandeepmaxpayne.sandeep.findmyage.domain.BirthIdentityEngine
import com.sandeepmaxpayne.sandeep.findmyage.domain.BirthIdentityReport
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
    )
)

class FindMyAgeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        recompute(FindMyAgeUiState(), LocalDateTime.now())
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
            recompute(current.copy(birthDate = date), LocalDateTime.now())
        }
    }

    fun updateBirthTime(time: LocalTime?) {
        _uiState.update { current ->
            recompute(current.copy(birthTime = time), LocalDateTime.now())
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
                    selectedPlaceId = matchedOption?.id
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
