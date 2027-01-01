package com.sandeepmaxpayne.sandeep.findmyage.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs

object BirthIdentityEngine {

    val curatedPlaces: List<PlaceOption> = listOf(
        PlaceOption("in_kol", "Kolkata", "India", Hemisphere.NORTHERN, "Eastern India cultural hub", "UTC+5:30", "22.6° N"),
        PlaceOption("in_del", "New Delhi", "India", Hemisphere.NORTHERN, "Northern plains & heritage", "UTC+5:30", "28.6° N"),
        PlaceOption("in_mum", "Mumbai", "India", Hemisphere.NORTHERN, "Arabian Sea coastal energy", "UTC+5:30", "19.1° N"),
        PlaceOption("in_blr", "Bengaluru", "India", Hemisphere.NORTHERN, "Deccan plateau innovation hub", "UTC+5:30", "13.0° N"),
        PlaceOption("us_nyc", "New York", "USA", Hemisphere.NORTHERN, "Atlantic skyline momentum", "UTC-5:00", "40.7° N"),
        PlaceOption("us_lax", "Los Angeles", "USA", Hemisphere.NORTHERN, "Pacific creative coast", "UTC-8:00", "34.1° N"),
        PlaceOption("gb_lon", "London", "UK", Hemisphere.NORTHERN, "Prime Meridian crossroads", "UTC+0:00", "51.5° N"),
        PlaceOption("jp_tyo", "Tokyo", "Japan", Hemisphere.NORTHERN, "Land of the rising sun", "UTC+9:00", "35.7° N"),
        PlaceOption("sg_sin", "Singapore", "Singapore", Hemisphere.EQUATORIAL, "Equatorial maritime nexus", "UTC+8:00", "1.3° N"),
        PlaceOption("ae_dxb", "Dubai", "UAE", Hemisphere.NORTHERN, "Desert-sea desert oasis", "UTC+4:00", "25.2° N"),
        PlaceOption("au_syd", "Sydney", "Australia", Hemisphere.SOUTHERN, "Southern Cross harbor", "UTC+10:00", "33.9° S"),
        PlaceOption("br_sao", "São Paulo", "Brazil", Hemisphere.SOUTHERN, "Vibrant southern metropolis", "UTC-3:00", "23.6° S"),
        PlaceOption("za_cpt", "Cape Town", "South Africa", Hemisphere.SOUTHERN, "Two-ocean southern tip", "UTC+2:00", "33.9° S"),
        PlaceOption("de_ber", "Berlin", "Germany", Hemisphere.NORTHERN, "Central European design hub", "UTC+1:00", "52.5° N"),
        PlaceOption("ca_tor", "Toronto", "Canada", Hemisphere.NORTHERN, "Great Lakes mosaic", "UTC-5:00", "43.7° N")
    )

    // Exact Gregorian start date of Lunar New Year for years 1924..2030.
    private val lunarNewYearDates: Map<Int, Pair<Int, Int>> = mapOf(
        1924 to (2 to 5), 1925 to (1 to 24), 1926 to (2 to 13), 1927 to (2 to 2), 1928 to (1 to 23),
        1929 to (2 to 10), 1930 to (1 to 30), 1931 to (2 to 17), 1932 to (2 to 6), 1933 to (1 to 26),
        1934 to (2 to 14), 1935 to (2 to 4), 1936 to (1 to 24), 1937 to (2 to 11), 1938 to (1 to 31),
        1939 to (2 to 19), 1940 to (2 to 8), 1941 to (1 to 27), 1942 to (2 to 15), 1943 to (2 to 5),
        1944 to (1 to 25), 1945 to (2 to 13), 1946 to (2 to 2), 1947 to (1 to 22), 1948 to (2 to 10),
        1949 to (1 to 29), 1950 to (2 to 17), 1951 to (2 to 6), 1952 to (1 to 27), 1953 to (2 to 14),
        1954 to (2 to 3), 1955 to (1 to 24), 1956 to (2 to 12), 1957 to (1 to 31), 1958 to (2 to 18),
        1959 to (2 to 8), 1960 to (1 to 28), 1961 to (2 to 15), 1962 to (2 to 5), 1963 to (1 to 25),
        1964 to (2 to 13), 1965 to (2 to 2), 1966 to (1 to 21), 1967 to (2 to 9), 1968 to (1 to 30),
        1969 to (2 to 17), 1970 to (2 to 6), 1971 to (1 to 27), 1972 to (2 to 15), 1973 to (2 to 3),
        1974 to (1 to 23), 1975 to (2 to 11), 1976 to (1 to 31), 1977 to (2 to 18), 1978 to (2 to 7),
        1979 to (1 to 28), 1980 to (2 to 16), 1981 to (2 to 5), 1982 to (1 to 25), 1983 to (2 to 13),
        1984 to (2 to 2), 1985 to (2 to 20), 1986 to (2 to 9), 1987 to (1 to 29), 1988 to (2 to 17),
        1989 to (2 to 6), 1990 to (1 to 27), 1991 to (2 to 15), 1992 to (2 to 4), 1993 to (1 to 23),
        1994 to (2 to 10), 1995 to (1 to 31), 1996 to (2 to 19), 1997 to (2 to 7), 1998 to (1 to 28),
        1999 to (2 to 16), 2000 to (2 to 5), 2001 to (1 to 24), 2002 to (2 to 12), 2003 to (2 to 1),
        2004 to (1 to 22), 2005 to (2 to 9), 2006 to (1 to 29), 2007 to (2 to 18), 2008 to (2 to 7),
        2009 to (1 to 26), 2010 to (2 to 14), 2011 to (2 to 3), 2012 to (1 to 23), 2013 to (2 to 10),
        2014 to (1 to 31), 2015 to (2 to 19), 2016 to (2 to 8), 2017 to (1 to 28), 2018 to (2 to 16),
        2019 to (2 to 5), 2020 to (1 to 25), 2021 to (2 to 12), 2022 to (2 to 1), 2023 to (1 to 22),
        2024 to (2 to 10), 2025 to (1 to 29), 2026 to (2 to 17), 2027 to (2 to 6), 2028 to (1 to 26),
        2029 to (2 to 13), 2030 to (2 to 3)
    )

    fun buildReport(
        birthDate: LocalDate,
        birthTime: LocalTime? = null,
        birthPlace: String = "",
        selectedPlaceId: String? = null,
        referenceDate: LocalDate = LocalDate.now()
    ): BirthIdentityReport {
        val placeOption = curatedPlaces.firstOrNull { it.id == selectedPlaceId }
            ?: birthPlace.trim().takeIf { it.isNotEmpty() }?.let { query ->
                curatedPlaces.firstOrNull {
                    it.city.equals(query, ignoreCase = true) ||
                        "${it.city}, ${it.country}".equals(query, ignoreCase = true) ||
                        it.city.contains(query, ignoreCase = true)
                }
            }

        val resolvedPlaceLabel = when {
            placeOption != null -> "${placeOption.city}, ${placeOption.country}"
            birthPlace.isNotBlank() -> birthPlace.trim()
            else -> null
        }

        val hemisphere = placeOption?.hemisphere ?: inferHemisphereFromText(birthPlace)

        val zodiac = getWesternZodiac(birthDate)
        val birthstone = getBirthstone(birthDate.month)
        val birthFlower = getBirthFlower(birthDate.month)
        val generation = getGeneration(birthDate.year)
        val chineseZodiac = getChineseZodiac(birthDate)
        val weekday = getBirthWeekday(birthDate, referenceDate)
        val birthColor = getBirthColor(birthDate)
        val horoscope = buildHoroscope(
            birthDate = birthDate,
            birthTime = birthTime,
            zodiac = zodiac,
            placeOption = placeOption,
            customPlace = resolvedPlaceLabel,
            hemisphere = hemisphere,
            referenceDate = referenceDate
        )
        val events = BirthHistoryData.getEventsForBirthday(birthDate)

        return BirthIdentityReport(
            zodiac = zodiac,
            birthstone = birthstone,
            birthFlower = birthFlower,
            generation = generation,
            chineseZodiac = chineseZodiac,
            weekday = weekday,
            birthColor = birthColor,
            horoscope = horoscope,
            historicalEvents = events,
            resolvedPlaceLabel = resolvedPlaceLabel,
            resolvedHemisphere = hemisphere
        )
    }

    fun getWesternZodiac(date: LocalDate): WesternZodiac {
        val m = date.monthValue
        val d = date.dayOfMonth
        return when {
            (m == 3 && d >= 21) || (m == 4 && d <= 19) -> WesternZodiac(
                "Aries", "♈", "Mar 21 – Apr 19", "Fire", "Cardinal", "Mars",
                "Bold trailblazer driven by instinct, momentum, and fearless curiosity.",
                listOf("Courageous", "Energetic", "Decisive", "Optimistic"),
                listOf("Leo", "Sagittarius", "Gemini"), listOf(1, 9, 19), 0xFFF97316
            )
            (m == 4 && d >= 20) || (m == 5 && d <= 20) -> WesternZodiac(
                "Taurus", "♉", "Apr 20 – May 20", "Earth", "Fixed", "Venus",
                "Grounded builder who prizes beauty, loyalty, patience, and lasting quality.",
                listOf("Reliable", "Patient", "Artistic", "Devoted"),
                listOf("Virgo", "Capricorn", "Cancer"), listOf(2, 6, 15), 0xFF10B981
            )
            (m == 5 && d >= 21) || (m == 6 && d <= 20) -> WesternZodiac(
                "Gemini", "♊", "May 21 – Jun 20", "Air", "Mutable", "Mercury",
                "Agile communicator weaving ideas, humor, and wonder into every conversation.",
                listOf("Adaptable", "Curious", "Witty", "Expressive"),
                listOf("Libra", "Aquarius", "Aries"), listOf(3, 5, 14), 0xFFFBBF24
            )
            (m == 6 && d >= 21) || (m == 7 && d <= 22) -> WesternZodiac(
                "Cancer", "♋", "Jun 21 – Jul 22", "Water", "Cardinal", "Moon",
                "Deeply intuitive protector anchored by empathy, memory, and quiet strength.",
                listOf("Intuitive", "Loyal", "Imaginative", "Caring"),
                listOf("Scorpio", "Pisces", "Taurus"), listOf(2, 7, 16), 0xFF38BDF8
            )
            (m == 7 && d >= 23) || (m == 8 && d <= 22) -> WesternZodiac(
                "Leo", "♌", "Jul 23 – Aug 22", "Fire", "Fixed", "Sun",
                "Radiant creator who brings warmth, generosity, and unmistakable presence.",
                listOf("Confident", "Warmhearted", "Creative", "Charismatic"),
                listOf("Aries", "Sagittarius", "Libra"), listOf(1, 4, 10), 0xFFF59E0B
            )
            (m == 8 && d >= 23) || (m == 9 && d <= 22) -> WesternZodiac(
                "Virgo", "♍", "Aug 23 – Sep 22", "Earth", "Mutable", "Mercury",
                "Thoughtful craftsperson combining keen analysis with genuine helpfulness.",
                listOf("Analytical", "Kind", "Practical", "Meticulous"),
                listOf("Taurus", "Capricorn", "Scorpio"), listOf(5, 14, 23), 0xFF84CC16
            )
            (m == 9 && d >= 23) || (m == 10 && d <= 22) -> WesternZodiac(
                "Libra", "♎", "Sep 23 – Oct 22", "Air", "Cardinal", "Venus",
                "Natural harmonizer drawn to fairness, elegance, and meaningful connection.",
                listOf("Diplomatic", "Fair-minded", "Charming", "Idealistic"),
                listOf("Gemini", "Aquarius", "Leo"), listOf(4, 6, 13), 0xFFEC4899
            )
            (m == 10 && d >= 23) || (m == 11 && d <= 21) -> WesternZodiac(
                "Scorpio", "♏", "Oct 23 – Nov 21", "Water", "Fixed", "Pluto & Mars",
                "Magnetic strategist with fierce focus, emotional depth, and resilience.",
                listOf("Passionate", "Resourceful", "Brave", "Perceptive"),
                listOf("Cancer", "Pisces", "Virgo"), listOf(8, 11, 18), 0xFFA855F7
            )
            (m == 11 && d >= 22) || (m == 12 && d <= 21) -> WesternZodiac(
                "Sagittarius", "♐", "Nov 22 – Dec 21", "Fire", "Mutable", "Jupiter",
                "Horizon seeker inspired by travel, philosophy, laughter, and freedom.",
                listOf("Adventurous", "Honest", "Philosophical", "Cheerful"),
                listOf("Aries", "Leo", "Aquarius"), listOf(3, 9, 21), 0xFF6366F1
            )
            (m == 12 && d >= 22) || (m == 1 && d <= 19) -> WesternZodiac(
                "Capricorn", "♑", "Dec 22 – Jan 19", "Earth", "Cardinal", "Saturn",
                "Disciplined visionary who climbs steadily toward mastery and legacy.",
                listOf("Ambitious", "Disciplined", "Strategic", "Steady"),
                listOf("Taurus", "Virgo", "Pisces"), listOf(4, 8, 22), 0xFF64748B
            )
            (m == 1 && d >= 20) || (m == 2 && d <= 18) -> WesternZodiac(
                "Aquarius", "♒", "Jan 20 – Feb 18", "Air", "Fixed", "Uranus & Saturn",
                "Original thinker championing progress, independence, and community vision.",
                listOf("Innovative", "Independent", "Humanitarian", "Clever"),
                listOf("Gemini", "Libra", "Sagittarius"), listOf(4, 7, 22), 0xFF06B6D4
            )
            else -> WesternZodiac(
                "Pisces", "♓", "Feb 19 – Mar 20", "Water", "Mutable", "Neptune & Jupiter",
                "Soulful dreamer blending empathy, artistry, and quiet intuition.",
                listOf("Compassionate", "Artistic", "Intuitive", "Gentle"),
                listOf("Cancer", "Scorpio", "Capricorn"), listOf(3, 9, 12), 0xFF2DD4BF
            )
        }
    }

    fun getBirthstone(month: Month): BirthstoneInfo {
        val mName = month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        return when (month) {
            Month.JANUARY -> BirthstoneInfo(mName, "Garnet", listOf("Rose Quartz"), "Deep Crimson", 0xFF9F1239, "Protection, constancy, and steadfast friendship", "Historically carried by travelers for safe journeys and warm guidance.")
            Month.FEBRUARY -> BirthstoneInfo(mName, "Amethyst", listOf("Onyx"), "Royal Violet", 0xFF7C3AED, "Calm clarity, wisdom, and balanced intuition", "Ancient legends celebrated amethyst as a stone of serene focus.")
            Month.MARCH -> BirthstoneInfo(mName, "Aquamarine", listOf("Bloodstone"), "Seafoam Cyan", 0xFF06B6D4, "Courage, serenity, and clear communication", "Named after seawater, symbolizing calm seas and honest expression.")
            Month.APRIL -> BirthstoneInfo(mName, "Diamond", listOf("White Topaz", "Clear Quartz"), "Crystal White", 0xFFE2E8F0, "Strength, endurance, and radiant clarity", "Formed under immense pressure deep in Earth, representing unbreakable resilience.")
            Month.MAY -> BirthstoneInfo(mName, "Emerald", listOf("Chrysoprase"), "Lush Green", 0xFF059669, "Renewal, growth, and compassionate vision", "Treasured for millennia as a symbol of spring vitality and wisdom.")
            Month.JUNE -> BirthstoneInfo(mName, "Pearl", listOf("Alexandrite", "Moonstone"), "Iridescent Ivory", 0xFFF1F5F9, "Wisdom, purity, and graceful adaptability", "The only birthstone formed by a living organism, prized for soft luster.")
            Month.JULY -> BirthstoneInfo(mName, "Ruby", listOf("Carnelian"), "Pigeon-Blood Red", 0xFFE11D48, "Vitality, passion, and fearless leadership", "Known as the 'King of Gems' in classical South Asian traditions.")
            Month.AUGUST -> BirthstoneInfo(mName, "Peridot", listOf("Spinel", "Sardonyx"), "Lime Gold", 0xFF84CC16, "Joy, harmony, and inner light", "One of the few gemstones formed in only a single signature green hue.")
            Month.SEPTEMBER -> BirthstoneInfo(mName, "Sapphire", listOf("Lapis Lazuli"), "Celestial Blue", 0xFF2563EB, "Truth, sincerity, and steady insight", "Long associated with night skies, nobility, and calm contemplation.")
            Month.OCTOBER -> BirthstoneInfo(mName, "Opal", listOf("Pink Tourmaline"), "Prismatic Opal", 0xFF14B8A6, "Creativity, hope, and shifting wonder", "Tiny silica spheres diffract light to create a living rainbow inside.")
            Month.NOVEMBER -> BirthstoneInfo(mName, "Citrine", listOf("Imperial Topaz"), "Warm Amber", 0xFFF59E0B, "Abundance, optimism, and warm energy", "Often called the sunshine stone for bringing cheer during autumn.")
            Month.DECEMBER -> BirthstoneInfo(mName, "Turquoise", listOf("Tanzanite", "Blue Topaz"), "Sky Turquoise", 0xFF0EA5E9, "Good fortune, calm travel, and friendship", "One of humanity's oldest talismans symbolizing sky meeting earth.")
        }
    }

    fun getBirthFlower(month: Month): BirthFlowerInfo {
        val mName = month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        return when (month) {
            Month.JANUARY -> BirthFlowerInfo(mName, "Carnation", "Snowdrop", 0xFFF43F5E, "Winter bloomer", "Devotion, admiration, and quiet hope", "Thrives in crisp air, symbolizing resilience and lasting affection.")
            Month.FEBRUARY -> BirthFlowerInfo(mName, "Violet", "Primrose", 0xFF8B5CF6, "Early spring herald", "Faithfulness, modesty, and young love", "Compact petals carry an unforgettable scent of renewal.")
            Month.MARCH -> BirthFlowerInfo(mName, "Daffodil", "Jonquil", 0xFFFACC15, "Spring awakening", "New beginnings, joy, and optimism", "Golden trumpets mark the return of longer sunlit days.")
            Month.APRIL -> BirthFlowerInfo(mName, "Daisy", "Sweet Pea", 0xFF38BDF8, "Peak spring", "Innocence, purity, and cheerful loyalty", "Opens with the morning sun and radiates simple brightness.")
            Month.MAY -> BirthFlowerInfo(mName, "Lily of the Valley", "Hawthorn", 0xFF4ADE80, "Late spring", "Sweetness, humility, and returning happiness", "Delicate bell blooms symbolize gentle strength and celebration.")
            Month.JUNE -> BirthFlowerInfo(mName, "Rose", "Honeysuckle", 0xFFFB7185, "Early summer", "Love, gratitude, and enduring passion", "Every color speaks a distinct shade of friendship and warmth.")
            Month.JULY -> BirthFlowerInfo(mName, "Larkspur", "Water Lily", 0xFF60A5FA, "Midsummer", "Positivity, open heart, and serenity", "Tall spires celebrate bright summer skies and joyful connection.")
            Month.AUGUST -> BirthFlowerInfo(mName, "Gladiolus", "Poppy", 0xFFFB923C, "Late summer", "Strength of character, honor, and remembrance", "Named from the Latin for sword, honoring integrity and poise.")
            Month.SEPTEMBER -> BirthFlowerInfo(mName, "Aster", "Morning Glory", 0xFFA78BFA, "Early autumn", "Wisdom, patience, and gentle faith", "Star-shaped petals glow brilliantly when autumn arrives.")
            Month.OCTOBER -> BirthFlowerInfo(mName, "Marigold", "Cosmos", 0xFFF59E0B, "Mid-autumn", "Warmth, creativity, and celebration", "Beloved worldwide for golden vibrancy and festive heritage.")
            Month.NOVEMBER -> BirthFlowerInfo(mName, "Chrysanthemum", "Peony", 0xFFE879F9, "Late autumn", "Longevity, loyalty, and deep joy", "Layered petals flourish gracefully even in cooler winds.")
            Month.DECEMBER -> BirthFlowerInfo(mName, "Narcissus", "Holly", 0xFF2DD4BF, "Winter solstice", "Good wishes, rebirth, and protection", "Brings light and festive warmth to the closing month of the year.")
        }
    }

    fun getGeneration(year: Int): GenerationInfo = when {
        year <= 1945 -> GenerationInfo(
            "Silent Generation", "1928 – 1945", null,
            "Steady resilience and enduring civic craftsmanship.",
            listOf("Resourceful", "Loyal", "Pragmatic", "Disciplined"),
            listOf("Vinyl records", "Classic cinema", "Golden Age of radio")
        )
        year in 1946..1964 -> GenerationInfo(
            "Baby Boomer", "1946 – 1964", null,
            "Post-war expansion, cultural reinvention, and big ambitions.",
            listOf("Goal-oriented", "Optimistic", "Independent", "Dedicated"),
            listOf("Apollo Moon landing", "Rock & roll", "Analog photography")
        )
        year in 1965..1980 -> GenerationInfo(
            "Generation X", "1965 – 1980",
            if (year >= 1977) "Xennial cusp (1977–1983)" else null,
            "Self-reliant bridge between analog roots and digital pioneers.",
            listOf("Adaptable", "Skeptical", "Resourceful", "Balanced"),
            listOf("Cassette mixtapes", "Early arcade games", "First home PCs")
        )
        year in 1981..1996 -> GenerationInfo(
            "Millennial (Gen Y)", "1981 – 1996",
            when {
                year <= 1983 -> "Xennial cusp (1977–1983)"
                year >= 1993 -> "Zillennial cusp (1993–1998)"
                else -> null
            },
            "Witnessed the dawn of the web, mobile life, and experience culture.",
            listOf("Collaborative", "Purpose-driven", "Tech-fluent", "Global"),
            listOf("Dial-up Internet", "CD players", "Early social networks")
        )
        year in 1997..2012 -> GenerationInfo(
            "Generation Z", "1997 – 2012",
            if (year <= 1998) "Zillennial cusp (1993–1998)" else null,
            "True digital natives blending creativity, pragmatism, and authenticity.",
            listOf("Expressive", "Entrepreneurial", "Socially aware", "Visual"),
            listOf("Smartphones", "Short-form video", "Streaming music & indie culture")
        )
        year in 2013..2024 -> GenerationInfo(
            "Generation Alpha", "2013 – 2024", null,
            "Growing up alongside AI tutors, spatial computing, and instant learning.",
            listOf("Curious", "Interactive", "Fast-adapting", "Playful"),
            listOf("Voice assistants", "Tablets in classrooms", "Connected smart homes")
        )
        else -> GenerationInfo(
            "Generation Beta", "2025 – 2039", null,
            "First cohort born into a fully AI-native, climate-adaptive world.",
            listOf("Future-ready", "Imaginative", "Interconnected", "Sustainable"),
            listOf("Autonomous mobility", "AI companions", "Next-gen space exploration")
        )
    }

    fun getChineseZodiac(date: LocalDate): ChineseZodiacInfo {
        val lunarYear = computeLunarYear(date)
        val animalIndex = Math.floorMod(lunarYear - 1900, 12)
        val stemIndex = Math.floorMod(lunarYear - 1900, 10)

        val element = when (stemIndex / 2) {
            0 -> "Metal"
            1 -> "Water"
            2 -> "Wood"
            3 -> "Fire"
            else -> "Earth"
        }
        val polarity = if (stemIndex % 2 == 0) "Yang" else "Yin"

        data class AnimalSpec(
            val name: String,
            val symbol: String,
            val summary: String,
            val traits: List<String>,
            val compatibles: List<String>,
            val luckyColors: List<String>,
            val luckyNumbers: List<Int>
        )

        val specs = listOf(
            AnimalSpec("Rat", "🐀", "Quick-witted strategist with sharp instincts and lively charm.", listOf("Resourceful", "Clever", "Adaptable"), listOf("Dragon", "Monkey", "Ox"), listOf("Blue", "Gold"), listOf(2, 3)),
            AnimalSpec("Ox", "🐂", "Dependable powerhouse known for quiet perseverance and honesty.", listOf("Patient", "Steady", "Trustworthy"), listOf("Rat", "Snake", "Rooster"), listOf("White", "Green"), listOf(1, 4)),
            AnimalSpec("Tiger", "🐅", "Bold, magnetic protector drawn to adventure and leadership.", listOf("Brave", "Confident", "Competitive"), listOf("Horse", "Dog", "Pig"), listOf("Blue", "Orange"), listOf(1, 3, 4)),
            AnimalSpec("Rabbit", "🐇", "Graceful peacemaker blending elegance, empathy, and cleverness.", listOf("Gentle", "Elegant", "Alert"), listOf("Goat", "Pig", "Dog"), listOf("Pink", "Blue"), listOf(3, 4, 6)),
            AnimalSpec("Dragon", "🐉", "Iconic visionary radiating energy, ambition, and creative fire.", listOf("Charismatic", "Ambitious", "Fearless"), listOf("Rat", "Monkey", "Rooster"), listOf("Gold", "Silver"), listOf(1, 6, 7)),
            AnimalSpec("Snake", "🐍", "Intuitive thinker with refined taste and calm analytical depth.", listOf("Wise", "Enigmatic", "Focused"), listOf("Ox", "Rooster", "Dragon"), listOf("Red", "Black"), listOf(2, 8, 9)),
            AnimalSpec("Horse", "🐎", "Spirited traveler thriving on motion, freedom, and warm humor.", listOf("Energetic", "Independent", "Warm"), listOf("Tiger", "Goat", "Dog"), listOf("Yellow", "Green"), listOf(2, 3, 7)),
            AnimalSpec("Goat", "🐐", "Creative soul who brings gentleness, artistry, and quiet loyalty.", listOf("Calm", "Sympathetic", "Artistic"), listOf("Rabbit", "Horse", "Pig"), listOf("Brown", "Purple"), listOf(2, 7)),
            AnimalSpec("Monkey", "🐒", "Inventive problem-solver energized by curiosity and wit.", listOf("Sharp", "Playful", "Curious"), listOf("Rat", "Dragon", "Snake"), listOf("White", "Blue"), listOf(4, 9)),
            AnimalSpec("Rooster", "🐓", "Observant organizer prized for honesty, timing, and confidence.", listOf("Punctual", "Courageous", "Focused"), listOf("Ox", "Snake", "Dragon"), listOf("Gold", "Brown"), listOf(5, 7, 8)),
            AnimalSpec("Dog", "🐕", "Loyal guardian guided by fairness, warmth, and steady courage.", listOf("Honest", "Loyal", "Prudent"), listOf("Tiger", "Rabbit", "Horse"), listOf("Red", "Green"), listOf(3, 4, 9)),
            AnimalSpec("Pig", "🐖", "Generous optimist who savors harmony, comfort, and sincere effort.", listOf("Compassionate", "Diligent", "Easygoing"), listOf("Rabbit", "Goat", "Tiger"), listOf("Yellow", "Gray"), listOf(2, 5, 8))
        )

        val spec = specs[animalIndex]
        return ChineseZodiacInfo(
            animal = spec.name,
            symbol = spec.symbol,
            element = element,
            polarity = polarity,
            lunarYear = lunarYear,
            summary = spec.summary,
            traits = spec.traits,
            compatibleAnimals = spec.compatibles,
            luckyColors = spec.luckyColors,
            luckyNumbers = spec.luckyNumbers
        )
    }

    private fun computeLunarYear(date: LocalDate): Int {
        val cny = lunarNewYearDates[date.year] ?: (2 to 4)
        val cnyDate = LocalDate.of(date.year, cny.first, cny.second)
        return if (date.isBefore(cnyDate)) date.year - 1 else date.year
    }

    fun getBirthWeekday(birthDate: LocalDate, referenceDate: LocalDate = LocalDate.now()): BirthWeekdayInfo {
        val day = birthDate.dayOfWeek
        val totalDays = ChronoUnit.DAYS.between(birthDate, referenceDate).coerceAtLeast(0)
        val occurrencesLived = (totalDays / 7L) + 1L
        val name = day.getDisplayName(TextStyle.FULL, Locale.ENGLISH)

        return when (day) {
            DayOfWeek.MONDAY -> BirthWeekdayInfo(day, name, "Moon", "Monday's child is fair of face.", "Named after the Moon across many classical calendars.", occurrencesLived)
            DayOfWeek.TUESDAY -> BirthWeekdayInfo(day, name, "Mars", "Tuesday's child is full of grace.", "Associated with courage, initiative, and dynamic energy.", occurrencesLived)
            DayOfWeek.WEDNESDAY -> BirthWeekdayInfo(day, name, "Mercury", "Wednesday's child is full of woe — yet rich in wit & wisdom!", "Tradition links mid-week births with curiosity and eloquence.", occurrencesLived)
            DayOfWeek.THURSDAY -> BirthWeekdayInfo(day, name, "Jupiter", "Thursday's child has far to go.", "Tied to expansion, learning, and adventurous horizons.", occurrencesLived)
            DayOfWeek.FRIDAY -> BirthWeekdayInfo(day, name, "Venus", "Friday's child is loving and giving.", "Connected with art, harmony, kindness, and beauty.", occurrencesLived)
            DayOfWeek.SATURDAY -> BirthWeekdayInfo(day, name, "Saturn", "Saturday's child works hard for a living.", "Symbolizes craftsmanship, patience, and lasting achievement.", occurrencesLived)
            DayOfWeek.SUNDAY -> BirthWeekdayInfo(day, name, "Sun", "And the child born on the Sabbath day is bonny, blithe, good, and gay.", "Radiant day tied to warmth, optimism, and leadership.", occurrencesLived)
        }
    }

    fun getBirthColor(date: LocalDate): BirthColorInfo {
        data class MonthPalette(
            val family: String,
            val baseName: String,
            val hex: Long,
            val tone: String,
            val meaning: String
        )

        val monthlyPalettes = listOf(
            MonthPalette("Caramel & Slate", "Caramel Amber", 0xFFD97706, "Grounded & Logical", "Warm structure paired with clear, pragmatic ambition."),
            MonthPalette("Lilac & Mist", "Periwinkle Lilac", 0xFFA78BFA, "Inspiring & Imaginative", "Gentle empathy with a knack for original ideas."),
            MonthPalette("Aqua & Jade", "Fair Aqua", 0xFF2DD4BF, "Empathic & Serene", "Fluid intuition that calms rooms effortlessly."),
            MonthPalette("Cayenne & Coral", "Cayenne Coral", 0xFFFB7185, "Energetic & Passionate", "Magnetic spark that thrives on bold momentum."),
            MonthPalette("Bud Green & Mint", "Bud Green", 0xFF4ADE80, "Refreshing & Prosperous", "Growth-minded harmony rooted in steady renewal."),
            MonthPalette("Aspen Gold & Sand", "Aspen Gold", 0xFFFACC15, "Radiant & Expressive", "Curious sunlight that turns thoughts into stories."),
            MonthPalette("Coral Blush & Pearl", "Coral Blush", 0xFFF472B6, "Nurturing & Receptive", "Deep emotional warmth and protective grace."),
            MonthPalette("Sun Orange & Amber", "Sun Orange", 0xFFF97316, "Bold & Regal", "Confident generosity with natural spotlight energy."),
            MonthPalette("Baja Blue & Sage", "Baja Blue", 0xFF38BDF8, "Discerning & Calm", "Balanced perspective and thoughtful refinement."),
            MonthPalette("Cerulean & Rose", "Cerulean Sky", 0xFF60A5FA, "Harmonious & Diplomatic", "Artful sense of fairness and social grace."),
            MonthPalette("Claret & Plum", "Deep Claret", 0xFFC084FC, "Intense & Transformative", "Unflinching depth paired with magnetic focus."),
            MonthPalette("Pagoda Teal & Pine", "Pagoda Blue", 0xFF06B6D4, "Philosophical & Wise", "Expansive optimism looking toward distant horizons.")
        )

        val base = monthlyPalettes[date.monthValue - 1]
        // Modulate slightly by birth day so different birthdays in the same month have distinct shades.
        val dayTweak = ((date.dayOfMonth * 7) % 36) - 18
        val r = (((base.hex shr 16) and 0xFF) + dayTweak).coerceIn(30, 245)
        val g = (((base.hex shr 8) and 0xFF) + (dayTweak / 2)).coerceIn(30, 245)
        val b = ((base.hex and 0xFF) - (dayTweak / 2)).coerceIn(30, 245)
        val colorVal = (0xFFL shl 24) or (r shl 16) or (g shl 8) or b
        val hexCode = String.format("#%02X%02X%02X", r, g, b)

        val complement1 = (0xFFL shl 24) or ((255 - r) shl 16) or (((g + 80) % 256) shl 8) or ((255 - b))
        val complement2 = (0xFFL shl 24) or (((r + 40) % 256) shl 16) or (((g + 25) % 256) shl 8) or (((b + 70) % 256))

        return BirthColorInfo(
            colorName = "${base.baseName} · Shade ${date.dayOfMonth}",
            hexCode = hexCode,
            colorValue = colorVal,
            monthlyFamily = base.family,
            emotionalTone = base.tone,
            meaning = base.meaning,
            paletteComplements = listOf(base.hex, complement1, complement2)
        )
    }

    private fun buildHoroscope(
        birthDate: LocalDate,
        birthTime: LocalTime?,
        zodiac: WesternZodiac,
        placeOption: PlaceOption?,
        customPlace: String?,
        hemisphere: Hemisphere,
        referenceDate: LocalDate
    ): HoroscopeOutlook {
        val season = computeSeason(birthDate.monthValue, hemisphere)
        val seed = abs(
            zodiac.name.hashCode() * 31 +
                referenceDate.dayOfYear * 17 +
                (customPlace?.lowercase()?.hashCode() ?: 0)
        )

        val headlines = listOf(
            "Momentum meets quiet clarity today.",
            "Fresh conversations spark an unexpected opportunity.",
            "Trust steady craftsmanship over quick shortcuts.",
            "Your ${zodiac.element.lowercase()} energy invites bold creative focus.",
            "Align daily routines with the bigger horizon ahead."
        )
        val insights = listOf(
            "With ${zodiac.rulingPlanet} guiding your ${zodiac.element.lowercase()} nature, today favors finishing one meaningful thread rather than juggling five.",
            "An idea you shelved recently is ready for a second look — share it with someone who appreciates your ${zodiac.strengths.first().lowercase()} perspective.",
            "Balance ambition with unhurried rest. Small, deliberate progress today builds lasting confidence for the week ahead.",
            "Curiosity pays dividends right now. Follow the question that genuinely excites you rather than the loudest distraction."
        )
        val focuses = listOf("Creativity & Craft", "Relationships & Dialogue", "Learning & Strategy", "Well-being & Balance")
        val moods = listOf("Clear & Inspired", "Warm & Focused", "Reflective & Steady", "Curious & Energized")
        val windows = listOf("08:30 – 10:30 AM", "11:00 AM – 01:00 PM", "03:30 – 05:30 PM", "06:30 – 08:30 PM")

        val placeContextNote = when {
            placeOption != null && birthTime != null -> {
                "Tailored for ${placeOption.city}, ${placeOption.country} (${placeOption.utcOffsetLabel}, ${placeOption.latitudeBand}) · Born at ${String.format(Locale.ENGLISH, "%02d:%02d", birthTime.hour, birthTime.minute)} under ${placeOption.hemisphere.label} skies — ${placeOption.regionFlavor}."
            }
            placeOption != null -> {
                "Tailored for ${placeOption.city}, ${placeOption.country} (${placeOption.utcOffsetLabel}, ${placeOption.latitudeBand}) · ${placeOption.hemisphere.label} — ${placeOption.regionFlavor}."
            }
            customPlace != null -> {
                "Customized with your optional birthplace ($customPlace). Season inferred using ${hemisphere.label} defaults."
            }
            else -> null
        }

        return HoroscopeOutlook(
            headline = headlines[seed % headlines.size],
            dailyInsight = insights[(seed / 3) % insights.size],
            focusArea = focuses[(seed / 5) % focuses.size],
            luckyTimeWindow = windows[(seed / 7) % windows.size],
            moodLabel = moods[(seed / 11) % moods.size],
            placeContextNote = placeContextNote,
            birthSeason = season,
            isPlaceEnhanced = customPlace != null
        )
    }

    private fun computeSeason(month: Int, hemisphere: Hemisphere): String {
        if (hemisphere == Hemisphere.EQUATORIAL) {
            return if (month in 5..10) "Equatorial Rainy / Monsoon Season" else "Equatorial Dry & Sunny Season"
        }
        val northSeason = when (month) {
            12, 1, 2 -> "Winter"
            3, 4, 5 -> "Spring"
            6, 7, 8 -> "Summer"
            else -> "Autumn"
        }
        return if (hemisphere == Hemisphere.SOUTHERN) {
            when (northSeason) {
                "Winter" -> "Summer"
                "Spring" -> "Autumn"
                "Summer" -> "Winter"
                else -> "Spring"
            }
        } else northSeason
    }

    private fun inferHemisphereFromText(place: String): Hemisphere {
        val lower = place.lowercase()
        val southernHints = listOf("australia", "sydney", "melbourne", "brazil", "sao paulo", "rio", "argentina", "chile", "new zealand", "south africa", "cape town", "peru", "nz")
        val equatorialHints = listOf("singapore", "kenya", "indonesia", "jakarta", "ecuador", "quito", "malaysia")
        return when {
            equatorialHints.any { lower.contains(it) } -> Hemisphere.EQUATORIAL
            southernHints.any { lower.contains(it) } -> Hemisphere.SOUTHERN
            else -> Hemisphere.NORTHERN
        }
    }

    fun calculateCompatibilityScore(
        zA: WesternZodiac,
        zB: WesternZodiac,
        cA: ChineseZodiacInfo,
        cB: ChineseZodiacInfo
    ): Int {
        var score = 62
        if (zA.element == zB.element) score += 16
        else if (
            (zA.element == "Fire" && zB.element == "Air") ||
            (zA.element == "Air" && zB.element == "Fire") ||
            (zA.element == "Earth" && zB.element == "Water") ||
            (zA.element == "Water" && zB.element == "Earth")
        ) score += 14
        if (zB.name in zA.compatibleSigns || zA.name in zB.compatibleSigns) score += 8
        if (cB.animal in cA.compatibleAnimals || cA.animal in cB.compatibleAnimals) score += 10
        if (cA.element == cB.element) score += 3
        return score.coerceIn(52, 98)
    }
}
