package com.sandeepmaxpayne.sandeep.findmyage

import com.sandeepmaxpayne.sandeep.findmyage.domain.AgeCalculatorEngine
import com.sandeepmaxpayne.sandeep.findmyage.domain.BirthIdentityEngine
import com.sandeepmaxpayne.sandeep.findmyage.domain.Hemisphere
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Month

class AgeAndIdentityTest {

    @Test
    fun exactAge_standardDate_returnsExpectedBreakdown() {
        val birth = LocalDate.of(1996, 8, 15)
        val ref = LocalDateTime.of(2027, 1, 1, 12, 30, 45)
        val age = AgeCalculatorEngine.calculateExactAge(birth, LocalTime.MIDNIGHT, ref)

        assertFalse(age.isFuture)
        assertEquals(30, age.years)
        assertEquals(4, age.months)
        assertEquals(17, age.days)
        assertEquals(12, age.hours)
        assertEquals(30, age.minutes)
        assertEquals(45, age.seconds)
    }

    @Test
    fun leapDayBirthday_nonLeapYear_nextBirthdayUsesFeb28() {
        val leapBirth = LocalDate.of(2000, 2, 29)
        val ref = LocalDateTime.of(2027, 1, 1, 0, 0, 0)
        val next = AgeCalculatorEngine.calculateNextBirthday(leapBirth, ref)

        assertEquals(LocalDate.of(2027, 2, 28), next.nextBirthdayDate)
        assertEquals(27, next.turningAge)
        assertEquals(58, next.daysRemaining)
    }

    @Test
    fun chineseZodiac_respectsLunarNewYearBoundary() {
        // 2000 Lunar New Year was Feb 5, 2000.
        val beforeCny = BirthIdentityEngine.getChineseZodiac(LocalDate.of(2000, 1, 20))
        val afterCny = BirthIdentityEngine.getChineseZodiac(LocalDate.of(2000, 2, 10))

        assertEquals("Rabbit", beforeCny.animal)
        assertEquals(1999, beforeCny.lunarYear)
        assertEquals("Dragon", afterCny.animal)
        assertEquals("Metal", afterCny.element)
        assertEquals(2000, afterCny.lunarYear)
    }

    @Test
    fun westernZodiac_birthstone_flower_and_generation_match() {
        val dob = LocalDate.of(1996, 8, 15)
        val report = BirthIdentityEngine.buildReport(dob, referenceDate = LocalDate.of(2027, 1, 1))

        assertEquals("Leo", report.zodiac.name)
        assertEquals("Peridot", report.birthstone.primaryStone)
        assertEquals("Gladiolus", report.birthFlower.primaryFlower)
        assertEquals("Millennial (Gen Y)", report.generation.name)
        assertEquals(DayOfWeek.THURSDAY, report.weekday.dayOfWeek)
        assertTrue(report.birthColor.hexCode.startsWith("#"))
        assertTrue(report.historicalEvents.isNotEmpty())
        assertNull(report.resolvedPlaceLabel)
        assertFalse(report.horoscope.isPlaceEnhanced)
    }

    @Test
    fun optionalPlace_southernHemisphere_flipsBirthSeasonAndEnablesPlaceHoroscope() {
        val dob = LocalDate.of(1996, 8, 15)
        val report = BirthIdentityEngine.buildReport(
            birthDate = dob,
            birthTime = LocalTime.of(14, 15),
            birthPlace = "Sydney, Australia",
            selectedPlaceId = "au_syd",
            referenceDate = LocalDate.of(2027, 1, 1)
        )

        assertEquals(Hemisphere.SOUTHERN, report.resolvedHemisphere)
        assertEquals("Winter", report.horoscope.birthSeason)
        assertTrue(report.horoscope.isPlaceEnhanced)
        assertNotNull(report.horoscope.placeContextNote)
    }

    @Test
    fun compareDates_computesExactGapAndCompatibility() {
        val cmp = AgeCalculatorEngine.compareDates(
            "A", LocalDate.of(1996, 8, 15),
            "B", LocalDate.of(1998, 3, 21)
        )
        assertEquals("A is older", cmp.olderLabel)
        assertEquals(1, cmp.gapYears)
        assertEquals(7, cmp.gapMonths)
        assertEquals(6, cmp.gapDays)
        assertTrue(cmp.compatibilityScore in 52..98)
    }

    @Test
    fun birthstones_coverAllTwelveMonths() {
        Month.entries.forEach { month ->
            val stone = BirthIdentityEngine.getBirthstone(month)
            val flower = BirthIdentityEngine.getBirthFlower(month)
            assertTrue(stone.primaryStone.isNotBlank())
            assertTrue(flower.primaryFlower.isNotBlank())
        }
    }
}
