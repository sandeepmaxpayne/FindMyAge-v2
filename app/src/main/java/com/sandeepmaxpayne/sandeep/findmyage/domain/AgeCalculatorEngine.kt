package com.sandeepmaxpayne.sandeep.findmyage.domain

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Period
import java.time.Year
import java.time.temporal.ChronoUnit

object AgeCalculatorEngine {

    fun calculateExactAge(
        birthDate: LocalDate,
        birthTime: LocalTime? = null,
        referenceDateTime: LocalDateTime = LocalDateTime.now()
    ): AgeBreakdown {
        val effectiveBirth = LocalDateTime.of(birthDate, birthTime ?: LocalTime.MIDNIGHT)
        val isFuture = effectiveBirth.isAfter(referenceDateTime)
        val start = if (isFuture) referenceDateTime else effectiveBirth
        val end = if (isFuture) effectiveBirth else referenceDateTime

        val adjustedEndDate = if (end.toLocalTime().isBefore(start.toLocalTime())) {
            end.toLocalDate().minusDays(1)
        } else {
            end.toLocalDate()
        }

        val period = Period.between(start.toLocalDate(), adjustedEndDate)
        val anchorDateTime = start
            .plusYears(period.years.toLong())
            .plusMonths(period.months.toLong())
            .plusDays(period.days.toLong())

        val remainder = Duration.between(anchorDateTime, end)
        val totalSeconds = remainder.seconds.coerceAtLeast(0)
        val hours = (totalSeconds / 3600).toInt()
        val minutes = ((totalSeconds % 3600) / 60).toInt()
        val seconds = (totalSeconds % 60).toInt()

        return AgeBreakdown(
            years = period.years,
            months = period.months,
            days = period.days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            isFuture = isFuture
        )
    }

    fun calculateLifeStats(
        birthDate: LocalDate,
        birthTime: LocalTime? = null,
        referenceDateTime: LocalDateTime = LocalDateTime.now()
    ): LifeStats {
        val effectiveBirth = LocalDateTime.of(birthDate, birthTime ?: LocalTime.MIDNIGHT)
        val duration = Duration.between(effectiveBirth, referenceDateTime)
        val clampedSeconds = duration.seconds.coerceAtLeast(0)
        val totalMinutes = clampedSeconds / 60
        val totalHours = totalMinutes / 60
        val totalDays = ChronoUnit.DAYS.between(birthDate, referenceDateTime.toLocalDate()).coerceAtLeast(0)
        val totalWeeks = totalDays / 7
        val totalMonths = ChronoUnit.MONTHS.between(birthDate, referenceDateTime.toLocalDate()).coerceAtLeast(0)
        val totalYearsDecimal = totalDays / 365.2425

        // Average resting estimates for fun educational trivia: ~72 bpm, ~16 breaths/min, ~8h sleep/day.
        val estimatedHeartbeats = totalMinutes * 72L
        val estimatedBreaths = totalMinutes * 16L
        val estimatedSleepDays = totalDays / 3L

        val endYear = referenceDateTime.year
        val leapYearsLived = if (birthDate.year <= endYear) {
            (birthDate.year..endYear).count { year ->
                if (!Year.isLeap(year.toLong())) return@count false
                val feb29 = LocalDate.of(year, 2, 29)
                !feb29.isBefore(birthDate) && !feb29.isAfter(referenceDateTime.toLocalDate())
            }
        } else 0

        return LifeStats(
            totalYearsDecimal = totalYearsDecimal,
            totalMonths = totalMonths,
            totalWeeks = totalWeeks,
            totalDays = totalDays,
            totalHours = totalHours,
            totalMinutes = totalMinutes,
            totalSeconds = clampedSeconds,
            estimatedHeartbeats = estimatedHeartbeats,
            estimatedBreaths = estimatedBreaths,
            estimatedSleepDays = estimatedSleepDays,
            leapYearsLived = leapYearsLived,
            earthOrbits = totalYearsDecimal
        )
    }

    fun calculateNextBirthday(
        birthDate: LocalDate,
        referenceDateTime: LocalDateTime = LocalDateTime.now()
    ): NextBirthdayInfo {
        val today = referenceDateTime.toLocalDate()
        val isBirthdayToday = isBirthdayMatch(birthDate, today)

        val nextBirthday = if (isBirthdayToday) {
            today
        } else {
            val candidate = birthdayInYear(birthDate, today.year)
            if (candidate.isAfter(today)) candidate else birthdayInYear(birthDate, today.year + 1)
        }

        val lastBirthday = if (isBirthdayToday) {
            birthdayInYear(birthDate, today.year - 1)
        } else {
            val candidate = birthdayInYear(birthDate, today.year)
            if (candidate.isBefore(today)) candidate else birthdayInYear(birthDate, today.year - 1)
        }

        val turningAge = (nextBirthday.year - birthDate.year).coerceAtLeast(0)
        val periodToNext = Period.between(today, nextBirthday)

        val nextStartOfDay = LocalDateTime.of(nextBirthday, LocalTime.MIDNIGHT)
        val duration = if (isBirthdayToday) Duration.ZERO else Duration.between(referenceDateTime, nextStartOfDay)
        val totalSecondsRemaining = duration.seconds.coerceAtLeast(0)
        val daysRemaining = ChronoUnit.DAYS.between(today, nextBirthday).coerceAtLeast(0)
        val hoursRemaining = (totalSecondsRemaining % 86400) / 3600
        val minutesRemaining = (totalSecondsRemaining % 3600) / 60
        val secondsRemaining = totalSecondsRemaining % 60

        val cycleLength = ChronoUnit.DAYS.between(lastBirthday, nextBirthday).coerceAtLeast(1)
        val elapsedInCycle = ChronoUnit.DAYS.between(lastBirthday, today).coerceIn(0, cycleLength)
        val progress = if (isBirthdayToday) 1f else (elapsedInCycle.toFloat() / cycleLength.toFloat())

        return NextBirthdayInfo(
            nextBirthdayDate = nextBirthday,
            turningAge = turningAge,
            dayOfWeek = nextBirthday.dayOfWeek,
            daysRemaining = daysRemaining,
            hoursRemaining = hoursRemaining,
            minutesRemaining = minutesRemaining,
            secondsRemaining = secondsRemaining,
            monthsRemaining = periodToNext.months,
            remainingDaysAfterMonths = periodToNext.days,
            progressFraction = progress,
            isBirthdayToday = isBirthdayToday
        )
    }

    fun calculateMilestones(
        birthDate: LocalDate,
        today: LocalDate = LocalDate.now()
    ): List<MilestoneItem> {
        val raw = mutableListOf<MilestoneItem>()

        fun addDayMilestone(days: Long, label: String, subtitle: String) {
            val date = birthDate.plusDays(days)
            val delta = ChronoUnit.DAYS.between(today, date)
            raw.add(
                MilestoneItem(
                    title = label,
                    subtitle = subtitle,
                    date = date,
                    isAchieved = !date.isAfter(today),
                    daysDelta = delta,
                    category = "Days"
                )
            )
        }

        addDayMilestone(1_000, "1,000 Days Old", "First major thousand-day mark")
        addDayMilestone(5_000, "5,000 Days Old", "Roughly 13.7 years of life")
        addDayMilestone(10_000, "10,000 Days Old", "Iconic ~27.4-year milestone")
        addDayMilestone(15_000, "15,000 Days Old", "Over four decades of memories")
        addDayMilestone(20_000, "20,000 Days Old", "Nearly 55 orbits around the Sun")
        addDayMilestone(25_000, "25,000 Days Old", "Over 68 years lived")
        addDayMilestone(30_000, "30,000 Days Old", "82+ remarkable years")

        val oneBillionDate = birthDate.atStartOfDay().plusSeconds(1_000_000_000L).toLocalDate()
        raw.add(
            MilestoneItem(
                title = "1 Billion Seconds",
                subtitle = "Exact cosmic odometer flip (~31.7 years)",
                date = oneBillionDate,
                isAchieved = !oneBillionDate.isAfter(today),
                daysDelta = ChronoUnit.DAYS.between(today, oneBillionDate),
                category = "Seconds"
            )
        )

        val twoBillionDate = birthDate.atStartOfDay().plusSeconds(2_000_000_000L).toLocalDate()
        raw.add(
            MilestoneItem(
                title = "2 Billion Seconds",
                subtitle = "Double-billion milestone (~63.4 years)",
                date = twoBillionDate,
                isAchieved = !twoBillionDate.isAfter(today),
                daysDelta = ChronoUnit.DAYS.between(today, twoBillionDate),
                category = "Seconds"
            )
        )

        val goldenDate = birthdayInYear(birthDate, birthDate.year + birthDate.dayOfMonth)
        raw.add(
            MilestoneItem(
                title = "Golden Birthday (Age ${birthDate.dayOfMonth})",
                subtitle = "Turning the same age as your birth day",
                date = goldenDate,
                isAchieved = !goldenDate.isAfter(today),
                daysDelta = ChronoUnit.DAYS.between(today, goldenDate),
                category = "Special"
            )
        )

        return raw.sortedBy { it.date }
    }

    fun compareDates(
        firstName: String,
        firstDate: LocalDate,
        secondName: String,
        secondDate: LocalDate
    ): ComparisonResult {
        val olderIsFirst = !firstDate.isAfter(secondDate)
        val earlier = if (olderIsFirst) firstDate else secondDate
        val later = if (olderIsFirst) secondDate else firstDate

        val period = Period.between(earlier, later)
        val totalDays = ChronoUnit.DAYS.between(earlier, later)
        val olderLabel = when {
            firstDate == secondDate -> "Same exact birthday!"
            olderIsFirst -> "$firstName is older"
            else -> "$secondName is older"
        }

        val zA = BirthIdentityEngine.getWesternZodiac(firstDate)
        val zB = BirthIdentityEngine.getWesternZodiac(secondDate)
        val cA = BirthIdentityEngine.getChineseZodiac(firstDate)
        val cB = BirthIdentityEngine.getChineseZodiac(secondDate)
        val gA = BirthIdentityEngine.getGeneration(firstDate.year)
        val gB = BirthIdentityEngine.getGeneration(secondDate.year)

        val score = BirthIdentityEngine.calculateCompatibilityScore(zA, zB, cA, cB)
        val note = when {
            score >= 88 -> "Cosmic harmony — your elements and cycles naturally amplify each other."
            score >= 76 -> "Strong synergy — shared curiosity and complementary energy."
            score >= 64 -> "Balanced dynamic — great potential with open communication."
            else -> "Growth pairing — contrasting perspectives that inspire fresh ideas."
        }

        return ComparisonResult(
            olderLabel = olderLabel,
            gapYears = period.years,
            gapMonths = period.months,
            gapDays = period.days,
            totalDaysApart = totalDays,
            totalHoursApart = totalDays * 24L,
            zodiacA = zA,
            zodiacB = zB,
            chineseA = cA,
            chineseB = cB,
            compatibilityScore = score,
            compatibilityNote = note,
            sameGeneration = gA.name == gB.name
        )
    }

    fun birthdayInYear(birthDate: LocalDate, year: Int): LocalDate {
        return if (birthDate.monthValue == 2 && birthDate.dayOfMonth == 29 && !Year.isLeap(year.toLong())) {
            LocalDate.of(year, 2, 28)
        } else {
            LocalDate.of(year, birthDate.monthValue, birthDate.dayOfMonth)
        }
    }

    private fun isBirthdayMatch(birthDate: LocalDate, today: LocalDate): Boolean {
        return if (birthDate.monthValue == 2 && birthDate.dayOfMonth == 29 && !Year.isLeap(today.year.toLong())) {
            today.monthValue == 2 && today.dayOfMonth == 28
        } else {
            birthDate.monthValue == today.monthValue && birthDate.dayOfMonth == today.dayOfMonth
        }
    }
}
