package com.sandeepmaxpayne.sandeep.findmyage.domain

import java.time.LocalDate

object BirthHistoryData {

    private data class MonthEvent(
        val day: Int,
        val year: Int,
        val title: String,
        val category: String
    )

    // Curated offline historical highlights spanning all 12 months so every birthday gets rich context.
    private val eventsByMonth: Map<Int, List<MonthEvent>> = mapOf(
        1 to listOf(
            MonthEvent(1, 1999, "The Euro currency is officially introduced across eleven European nations.", "World History"),
            MonthEvent(1, 1983, "ARPANET switches to TCP/IP, marking the birth of the modern Internet.", "Science & Tech"),
            MonthEvent(4, 2004, "NASA's Spirit rover lands safely on the surface of Mars.", "Space"),
            MonthEvent(9, 2007, "Steve Jobs unveils the original iPhone in San Francisco.", "Science & Tech"),
            MonthEvent(15, 2001, "Wikipedia launches as a free collaborative encyclopedia.", "Culture"),
            MonthEvent(20, 1969, "The Beatles perform their final public rooftop concert in London.", "Arts & Culture"),
            MonthEvent(24, 1984, "Apple introduces the first Macintosh personal computer.", "Science & Tech"),
            MonthEvent(27, 1967, "The Outer Space Treaty is signed, banning nuclear weapons in orbit.", "Space"),
            MonthEvent(30, 1948, "Mahatma Gandhi is remembered across India and the world for peace.", "World History")
        ),
        2 to listOf(
            MonthEvent(4, 2004, "Facebook launches from a Harvard dorm room and reshapes social media.", "Science & Tech"),
            MonthEvent(9, 1964, "The Beatles make their iconic first US appearance on The Ed Sullivan Show.", "Arts & Culture"),
            MonthEvent(12, 1809, "Charles Darwin is born, later transforming evolutionary biology.", "Science & Tech"),
            MonthEvent(14, 1990, "Voyager 1 captures the famous 'Pale Blue Dot' photo of Earth.", "Space"),
            MonthEvent(18, 1930, "Clyde Tombaugh discovers the distant world Pluto.", "Space"),
            MonthEvent(20, 1962, "John Glenn becomes the first American to orbit Earth.", "Space"),
            MonthEvent(22, 1997, "Scientists announce Dolly the sheep, the first cloned mammal.", "Science & Tech"),
            MonthEvent(28, 1953, "Watson and Crick discover the double-helix structure of DNA.", "Science & Tech")
        ),
        3 to listOf(
            MonthEvent(6, 1869, "Dmitri Mendeleev presents the first periodic table of elements.", "Science & Tech"),
            MonthEvent(10, 1876, "Alexander Graham Bell completes the first successful telephone call.", "Science & Tech"),
            MonthEvent(12, 1989, "Tim Berners-Lee submits the proposal for the World Wide Web.", "Science & Tech"),
            MonthEvent(14, 1879, "Albert Einstein is born in Ulm, Germany (Pi Day!).", "Science & Tech"),
            MonthEvent(21, 2006, "Twitter publishes its very first public message.", "Culture"),
            MonthEvent(24, 1998, "First widespread global web broadcast of a major concert takes place.", "Arts & Culture"),
            MonthEvent(28, 1930, "Constantinople is officially renamed Istanbul.", "World History")
        ),
        4 to listOf(
            MonthEvent(3, 1973, "Martin Cooper makes the first handheld mobile phone call.", "Science & Tech"),
            MonthEvent(4, 1975, "Microsoft is founded by Bill Gates and Paul Allen.", "Science & Tech"),
            MonthEvent(12, 1961, "Yuri Gagarin becomes the first human to journey into outer space.", "Space"),
            MonthEvent(15, 1452, "Leonardo da Vinci is born in Vinci, Italy.", "Arts & Culture"),
            MonthEvent(22, 1970, "The very first Earth Day sparks the modern environmental movement.", "World History"),
            MonthEvent(24, 1990, "The Hubble Space Telescope launches aboard Space Shuttle Discovery.", "Space"),
            MonthEvent(28, 1996, "Digital satellite broadcasting expands global live television.", "Culture")
        ),
        5 to listOf(
            MonthEvent(1, 1931, "The Empire State Building officially opens in New York City.", "World History"),
            MonthEvent(6, 1994, "The Channel Tunnel linking Britain and France is inaugurated.", "World History"),
            MonthEvent(14, 1973, "NASA launches Skylab, the United States' first space station.", "Space"),
            MonthEvent(20, 1927, "Charles Lindbergh departs on the first solo transatlantic flight.", "World History"),
            MonthEvent(25, 1977, "Star Wars premieres in theaters, transforming cinema forever.", "Arts & Culture"),
            MonthEvent(29, 1953, "Edmund Hillary and Tenzing Norgay reach the summit of Mount Everest.", "World History")
        ),
        6 to listOf(
            MonthEvent(5, 1981, "The IBM PC era accelerates home and office computing worldwide.", "Science & Tech"),
            MonthEvent(10, 1940, "Global oceanography expeditions map deep-sea mountain ranges.", "Science & Tech"),
            MonthEvent(16, 1963, "Valentina Tereshkova becomes the first woman in space.", "Space"),
            MonthEvent(18, 1983, "Sally Ride becomes the first American woman to fly into space.", "Space"),
            MonthEvent(21, 1982, "Fête de la Musique begins in France and spreads globally.", "Arts & Culture"),
            MonthEvent(26, 2000, "Scientists announce the first working draft of the human genome.", "Science & Tech"),
            MonthEvent(29, 2007, "The first iPhone goes on sale worldwide.", "Science & Tech")
        ),
        7 to listOf(
            MonthEvent(4, 1997, "NASA's Pathfinder lands on Mars and deploys the Sojourner rover.", "Space"),
            MonthEvent(10, 1962, "Telstar 1 relays the first live transatlantic television broadcast.", "Science & Tech"),
            MonthEvent(14, 2015, "New Horizons completes the historic first flyby of Pluto.", "Space"),
            MonthEvent(17, 1955, "Disneyland opens its gates in Anaheim, California.", "Culture"),
            MonthEvent(20, 1969, "Apollo 11 lands on the Moon; Neil Armstrong walks the lunar surface.", "Space"),
            MonthEvent(25, 1978, "Medical science achieves a milestone with the first IVF birth.", "Science & Tech"),
            MonthEvent(29, 1958, "NASA is officially established by the United States Congress.", "Space")
        ),
        8 to listOf(
            MonthEvent(6, 1991, "The very first public web page goes live on the Internet.", "Science & Tech"),
            MonthEvent(6, 2012, "NASA's Curiosity rover lands inside Gale Crater on Mars.", "Space"),
            MonthEvent(12, 1981, "IBM unveils its iconic Model 5150 Personal Computer.", "Science & Tech"),
            MonthEvent(15, 1947, "India celebrates its first Independence Day.", "World History"),
            MonthEvent(20, 1977, "Voyager 2 launches on its Grand Tour of the outer planets.", "Space"),
            MonthEvent(24, 1995, "Windows 95 debuts with a global launch celebration.", "Science & Tech"),
            MonthEvent(28, 1963, "Dr. Martin Luther King Jr. delivers the 'I Have a Dream' speech.", "World History")
        ),
        9 to listOf(
            MonthEvent(4, 1998, "Google is founded in Menlo Park, California.", "Science & Tech"),
            MonthEvent(5, 1977, "Voyager 1 blasts off carrying the Golden Record into deep space.", "Space"),
            MonthEvent(12, 1958, "Jack Kilby demonstrates the first working integrated circuit.", "Science & Tech"),
            MonthEvent(15, 2017, "NASA's Cassini spacecraft concludes its 13-year Saturn mission.", "Space"),
            MonthEvent(21, 1981, "The United Nations establishes the International Day of Peace.", "World History"),
            MonthEvent(23, 1846, "Neptune is discovered through mathematical prediction.", "Space"),
            MonthEvent(27, 1998, "Google celebrates the launch year that will become its birthday.", "Science & Tech")
        ),
        10 to listOf(
            MonthEvent(1, 1908, "Henry Ford's Model T rolls out, revolutionizing global transit.", "World History"),
            MonthEvent(4, 1957, "Sputnik 1 becomes the first artificial satellite to orbit Earth.", "Space"),
            MonthEvent(12, 1999, "Global population officially crosses the 6 billion milestone.", "World History"),
            MonthEvent(15, 2003, "Shenzhou 5 carries Yang Liwei, China's first astronaut in orbit.", "Space"),
            MonthEvent(23, 2001, "Apple introduces the first iPod portable music player.", "Arts & Culture"),
            MonthEvent(24, 1945, "The United Nations Charter officially enters into force.", "World History"),
            MonthEvent(29, 1969, "The first ARPANET message is sent between UCLA and Stanford.", "Science & Tech")
        ),
        11 to listOf(
            MonthEvent(2, 2000, "The first resident crew arrives aboard the International Space Station.", "Space"),
            MonthEvent(5, 2013, "India launches its historic Mars Orbiter Mission (Mangalyaan).", "Space"),
            MonthEvent(9, 1989, "The Berlin Wall opens, reshaping modern European history.", "World History"),
            MonthEvent(12, 2014, "ESA's Philae lander touches down on a moving comet.", "Space"),
            MonthEvent(19, 1969, "Apollo 12 makes a pinpoint landing on the Moon's Ocean of Storms.", "Space"),
            MonthEvent(20, 1998, "The first module of the International Space Station is launched.", "Space"),
            MonthEvent(30, 2022, "Conversational AI enters mainstream global adoption.", "Science & Tech")
        ),
        12 to listOf(
            MonthEvent(1, 1959, "Twelve nations sign the Antarctic Treaty preserving the continent for peace.", "World History"),
            MonthEvent(3, 1992, "The world's first SMS text message ('Merry Christmas') is sent.", "Science & Tech"),
            MonthEvent(10, 1901, "The very first Nobel Prizes are awarded in Stockholm and Oslo.", "Arts & Culture"),
            MonthEvent(17, 1903, "The Wright brothers complete the first powered, controlled flight.", "Science & Tech"),
            MonthEvent(21, 1968, "Apollo 8 launches on the first crewed voyage to orbit the Moon.", "Space"),
            MonthEvent(24, 1968, "Apollo 8 astronauts capture the iconic 'Earthrise' photograph.", "Space"),
            MonthEvent(25, 2021, "The James Webb Space Telescope launches to study the early universe.", "Space")
        )
    )

    private val eraEvents: List<Triple<IntRange, Int, String>> = listOf(
        Triple(1930..1949, 1945, "The United Nations is founded, ushering in modern international cooperation."),
        Triple(1950..1959, 1957, "The Space Age begins with the launch of the first Earth-orbiting satellite."),
        Triple(1960..1969, 1969, "Humans walk on the Moon for the first time in history."),
        Triple(1970..1979, 1977, "Twin Voyager probes launch toward interstellar space."),
        Triple(1980..1989, 1989, "The World Wide Web concept is drafted at CERN."),
        Triple(1990..1999, 1998, "Assembly of the International Space Station begins in orbit."),
        Triple(2000..2009, 2007, "Smartphones enter everyday life around the globe."),
        Triple(2010..2019, 2015, "First close-up flyby of Pluto reveals icy mountains and nitrogen glaciers."),
        Triple(2020..2030, 2021, "James Webb Space Telescope opens a new infrared window on the cosmos.")
    )

    fun getEventsForBirthday(birthDate: LocalDate): List<HistoricalEvent> {
        val monthList = eventsByMonth[birthDate.monthValue].orEmpty()
        val results = mutableListOf<HistoricalEvent>()

        // Exact day matches first
        monthList.filter { it.day == birthDate.dayOfMonth }.forEach {
            results.add(HistoricalEvent(it.year, it.title, it.category, "Exact Day"))
        }

        // Nearest dates within the same month so the list is always rich and relevant
        val nearest = monthList
            .filter { it.day != birthDate.dayOfMonth }
            .sortedBy { kotlin.math.abs(it.day - birthDate.dayOfMonth) }
            .take((4 - results.size).coerceAtLeast(2))

        nearest.forEach {
            results.add(HistoricalEvent(it.year, it.title, it.category, "Same Month (${birthDate.month.name.take(3).lowercase().replaceFirstChar { c -> c.uppercase() }} ${it.day})"))
        }

        // Birth-era milestone
        eraEvents.firstOrNull { birthDate.year in it.first }?.let { era ->
            results.add(
                HistoricalEvent(
                    year = era.second,
                    title = era.third,
                    category = "Your Era",
                    matchType = "${era.first.first}s–${era.first.last}s"
                )
            )
        }

        return results.take(5)
    }
}
