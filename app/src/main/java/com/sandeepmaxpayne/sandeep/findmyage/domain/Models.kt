package com.sandeepmaxpayne.sandeep.findmyage.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class PlaceOption(
    val id: String,
    val city: String,
    val country: String,
    val hemisphere: Hemisphere,
    val regionFlavor: String,
    val utcOffsetLabel: String,
    val latitudeBand: String
)

enum class Hemisphere(val label: String) {
    NORTHERN("Northern Hemisphere"),
    SOUTHERN("Southern Hemisphere"),
    EQUATORIAL("Equatorial Belt")
}

data class BirthProfile(
    val id: String,
    val name: String,
    val birthDate: LocalDate,
    val birthTime: LocalTime? = null,
    val birthPlace: String = "",
    val selectedPlaceId: String? = null
)

data class AgeBreakdown(
    val years: Int,
    val months: Int,
    val days: Int,
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val isFuture: Boolean = false
)

data class LifeStats(
    val totalYearsDecimal: Double,
    val totalMonths: Long,
    val totalWeeks: Long,
    val totalDays: Long,
    val totalHours: Long,
    val totalMinutes: Long,
    val totalSeconds: Long,
    val estimatedHeartbeats: Long,
    val estimatedBreaths: Long,
    val estimatedSleepDays: Long,
    val leapYearsLived: Int,
    val earthOrbits: Double
)

data class NextBirthdayInfo(
    val nextBirthdayDate: LocalDate,
    val turningAge: Int,
    val dayOfWeek: DayOfWeek,
    val daysRemaining: Long,
    val hoursRemaining: Long,
    val minutesRemaining: Long,
    val secondsRemaining: Long,
    val monthsRemaining: Int,
    val remainingDaysAfterMonths: Int,
    val progressFraction: Float,
    val isBirthdayToday: Boolean
)

data class MilestoneItem(
    val title: String,
    val subtitle: String,
    val date: LocalDate,
    val isAchieved: Boolean,
    val daysDelta: Long,
    val category: String
)

data class WesternZodiac(
    val name: String,
    val symbol: String,
    val dateRange: String,
    val element: String,
    val modality: String,
    val rulingPlanet: String,
    val summary: String,
    val strengths: List<String>,
    val compatibleSigns: List<String>,
    val luckyNumbers: List<Int>,
    val accentColorHex: Long
)

data class BirthstoneInfo(
    val monthName: String,
    val primaryStone: String,
    val alternateStones: List<String>,
    val colorName: String,
    val colorHex: Long,
    val meaning: String,
    val lore: String
)

data class BirthFlowerInfo(
    val monthName: String,
    val primaryFlower: String,
    val secondaryFlower: String,
    val colorHex: Long,
    val seasonNote: String,
    val symbolism: String,
    val description: String
)

data class GenerationInfo(
    val name: String,
    val yearRange: String,
    val microGeneration: String?,
    val tagline: String,
    val characteristics: List<String>,
    val culturalTouchstones: List<String>
)

data class ChineseZodiacInfo(
    val animal: String,
    val symbol: String,
    val element: String,
    val polarity: String,
    val lunarYear: Int,
    val summary: String,
    val traits: List<String>,
    val compatibleAnimals: List<String>,
    val luckyColors: List<String>,
    val luckyNumbers: List<Int>
)

data class BirthWeekdayInfo(
    val dayOfWeek: DayOfWeek,
    val dayName: String,
    val planetaryRuler: String,
    val traditionalRhyme: String,
    val funFact: String,
    val occurrencesLived: Long
)

data class BirthColorInfo(
    val colorName: String,
    val hexCode: String,
    val colorValue: Long,
    val monthlyFamily: String,
    val emotionalTone: String,
    val meaning: String,
    val paletteComplements: List<Long>
)

data class HoroscopeOutlook(
    val headline: String,
    val dailyInsight: String,
    val focusArea: String,
    val luckyTimeWindow: String,
    val moodLabel: String,
    val placeContextNote: String?,
    val birthSeason: String,
    val isPlaceEnhanced: Boolean
)

data class HistoricalEvent(
    val year: Int,
    val title: String,
    val category: String,
    val matchType: String
)

data class BirthIdentityReport(
    val zodiac: WesternZodiac,
    val birthstone: BirthstoneInfo,
    val birthFlower: BirthFlowerInfo,
    val generation: GenerationInfo,
    val chineseZodiac: ChineseZodiacInfo,
    val weekday: BirthWeekdayInfo,
    val birthColor: BirthColorInfo,
    val horoscope: HoroscopeOutlook,
    val historicalEvents: List<HistoricalEvent>,
    val resolvedPlaceLabel: String?,
    val resolvedHemisphere: Hemisphere
)

data class ComparisonResult(
    val olderLabel: String,
    val gapYears: Int,
    val gapMonths: Int,
    val gapDays: Int,
    val totalDaysApart: Long,
    val totalHoursApart: Long,
    val zodiacA: WesternZodiac,
    val zodiacB: WesternZodiac,
    val chineseA: ChineseZodiacInfo,
    val chineseB: ChineseZodiacInfo,
    val compatibilityScore: Int,
    val compatibilityNote: String,
    val sameGeneration: Boolean
)
