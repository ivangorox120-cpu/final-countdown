package com.finalcountdown.app.data

import com.finalcountdown.app.R
import com.finalcountdown.app.model.ActuarialForecast
import com.finalcountdown.app.model.BiologicalSex
import com.finalcountdown.app.model.CountdownBreakdown
import com.finalcountdown.app.model.CountryDemographics
import com.finalcountdown.app.model.ExactAge
import com.finalcountdown.app.model.ForecastScenario
import com.finalcountdown.app.model.GompertzKannistoParams
import com.finalcountdown.app.model.PublicFigure
import com.finalcountdown.app.model.SurvivalPoint
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure actuarial survival calculator.
 * Uses calibrated Gompertz-Makeham-Kannisto mortality hazard functions anchored to
 * official period life tables (WHO GHO, UN WPP 2024, Rosstat 2023, US SSA 2023)
 * and optionally refined with live WHO GHO OData life table expectations e(x).
 */
object ActuarialEngine {

    private const val STEP_YEARS = 0.1
    private const val MAX_AGE_YEARS = 115.0
    private const val SECONDS_PER_TROPICAL_YEAR = 31_556_952.0

    /**
     * Built-in open demographic profiles calibrated against official 2023-2024 tables.
     */
    val builtInCountries: Map<String, CountryDemographics> = listOf(
        CountryDemographics(
            iso3 = "RUS",
            nameRu = "Россия",
            sourceCitation = "Росстат 2023 / ООН WPP 2024 / ВОЗ GHO",
            dataYear = 2024,
            lifeExpectancyBirthMale = 68.26,
            lifeExpectancyBirthFemale = 78.88,
            maleParams = GompertzKannistoParams(a = 0.00120, b = 0.00002198, beta = 0.1060, kannistoK = 0.5),
            femaleParams = GompertzKannistoParams(a = 0.00040, b = 0.00000585, beta = 0.1150, kannistoK = 0.5)
        ),
        CountryDemographics(
            iso3 = "USA",
            nameRu = "США",
            sourceCitation = "US SSA Period Life Table 2023 / ВОЗ GHO",
            dataYear = 2023,
            lifeExpectancyBirthMale = 75.79,
            lifeExpectancyBirthFemale = 81.06,
            maleParams = GompertzKannistoParams(a = 0.00060, b = 0.00001897, beta = 0.1010, kannistoK = 0.5),
            femaleParams = GompertzKannistoParams(a = 0.00030, b = 0.00000906, beta = 0.1060, kannistoK = 0.5)
        ),
        CountryDemographics(
            iso3 = "CHN",
            nameRu = "Китай",
            sourceCitation = "ВОЗ GHO Life Tables 2023 / ООН WPP 2024",
            dataYear = 2023,
            lifeExpectancyBirthMale = 75.40,
            lifeExpectancyBirthFemale = 81.10,
            maleParams = GompertzKannistoParams(a = 0.00060, b = 0.00010365, beta = 0.0820, kannistoK = 0.5),
            femaleParams = GompertzKannistoParams(a = 0.00030, b = 0.00002907, beta = 0.0940, kannistoK = 0.5)
        ),
        CountryDemographics(
            iso3 = "PRK",
            nameRu = "КНДР",
            sourceCitation = "World Bank / ООН WPP 2024 / ВОЗ GHO",
            dataYear = 2023,
            lifeExpectancyBirthMale = 71.46,
            lifeExpectancyBirthFemale = 76.80,
            maleParams = GompertzKannistoParams(a = 0.00090, b = 0.00004600, beta = 0.0950, kannistoK = 0.5),
            femaleParams = GompertzKannistoParams(a = 0.00050, b = 0.00002200, beta = 0.1010, kannistoK = 0.5)
        ),
        CountryDemographics(
            iso3 = "FRA",
            nameRu = "Франция",
            sourceCitation = "ООН WPP 2024 / ОЭСР Health at a Glance 2025",
            dataYear = 2023,
            lifeExpectancyBirthMale = 80.43,
            lifeExpectancyBirthFemale = 86.09,
            maleParams = GompertzKannistoParams(a = 0.00040, b = 0.00001197, beta = 0.1040, kannistoK = 0.5),
            femaleParams = GompertzKannistoParams(a = 0.00020, b = 0.00000351, beta = 0.1130, kannistoK = 0.5)
        ),
        CountryDemographics(
            iso3 = "IND",
            nameRu = "Индия",
            sourceCitation = "World Bank 2023–2024 / ООН WPP 2024",
            dataYear = 2023,
            lifeExpectancyBirthMale = 70.52,
            lifeExpectancyBirthFemale = 73.60,
            maleParams = GompertzKannistoParams(a = 0.00100, b = 0.00005500, beta = 0.0930, kannistoK = 0.5),
            femaleParams = GompertzKannistoParams(a = 0.00070, b = 0.00003500, beta = 0.0970, kannistoK = 0.5)
        ),
        CountryDemographics(
            iso3 = "TUR",
            nameRu = "Турция",
            sourceCitation = "World Bank / ООН WPP 2024 / ВОЗ GHO",
            dataYear = 2023,
            lifeExpectancyBirthMale = 74.80,
            lifeExpectancyBirthFemale = 80.60,
            maleParams = GompertzKannistoParams(a = 0.00060, b = 0.00002400, beta = 0.1000, kannistoK = 0.5),
            femaleParams = GompertzKannistoParams(a = 0.00030, b = 0.00001100, beta = 0.1050, kannistoK = 0.5)
        ),
        CountryDemographics(
            iso3 = "BLR",
            nameRu = "Беларусь",
            sourceCitation = "ООН WPP 2024 / ВОЗ GHO",
            dataYear = 2023,
            lifeExpectancyBirthMale = 69.50,
            lifeExpectancyBirthFemale = 79.10,
            maleParams = GompertzKannistoParams(a = 0.00110, b = 0.00002600, beta = 0.1030, kannistoK = 0.5),
            femaleParams = GompertzKannistoParams(a = 0.00040, b = 0.00000650, beta = 0.1140, kannistoK = 0.5)
        ),
        CountryDemographics(
            iso3 = "UKR",
            nameRu = "Украина",
            sourceCitation = "World Bank 2023 / ООН WPP 2024 / ВОЗ GHO",
            dataYear = 2023,
            lifeExpectancyBirthMale = 66.90,
            lifeExpectancyBirthFemale = 77.60,
            maleParams = GompertzKannistoParams(a = 0.00130, b = 0.00002500, beta = 0.1050, kannistoK = 0.5),
            femaleParams = GompertzKannistoParams(a = 0.00045, b = 0.00000750, beta = 0.1130, kannistoK = 0.5)
        )
    ).associateBy { it.iso3 }

    val defaultPublicFigures: List<PublicFigure> = listOf(
        PublicFigure(
            id = "putin_vv",
            fullName = "Владимир Владимирович Путин",
            subtitle = "Президент России",
            birthDate = LocalDate.of(1952, 10, 7),
            sex = BiologicalSex.MALE,
            countryIso3 = "RUS",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/a/a3/Vladimir_Putin_portrait_%282024-02-23%29.png",
            photoCredit = "Пользовательский аватар",
            localAvatarResId = R.drawable.avatar_putin
        ),
        PublicFigure(
            id = "trump_dj",
            fullName = "Дональд Джон Трамп",
            subtitle = "Президент США",
            birthDate = LocalDate.of(1946, 6, 14),
            sex = BiologicalSex.MALE,
            countryIso3 = "USA",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/1/19/January_2025_Official_Presidential_Portrait_of_Donald_J._Trump.jpg",
            photoCredit = "Wikimedia Commons (Public Domain)"
        ),
        PublicFigure(
            id = "xi_jinping",
            fullName = "Си Цзиньпин",
            subtitle = "Председатель КНР · Китай",
            birthDate = LocalDate.of(1953, 6, 15),
            sex = BiologicalSex.MALE,
            countryIso3 = "CHN",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/5/59/Xi_Jinping_portrait_2019.jpg",
            photoCredit = "Wikimedia Commons (CC BY 4.0)"
        ),
        PublicFigure(
            id = "kim_jong_un",
            fullName = "Ким Чен Ын",
            subtitle = "Верховный руководитель КНДР · Северная Корея",
            birthDate = LocalDate.of(1984, 1, 8),
            sex = BiologicalSex.MALE,
            countryIso3 = "PRK",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/a/a2/Kim_Jong-Un.jpg",
            photoCredit = "Wikimedia Commons (CC BY 4.0)"
        ),
        PublicFigure(
            id = "macron_e",
            fullName = "Эмманюэль Макрон",
            subtitle = "Президент Франции",
            birthDate = LocalDate.of(1977, 12, 21),
            sex = BiologicalSex.MALE,
            countryIso3 = "FRA",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/0/08/PortraitMacron.jpg",
            photoCredit = "Wikimedia Commons (CC BY-SA 4.0)"
        ),
        PublicFigure(
            id = "modi_n",
            fullName = "Нарендра Моди",
            subtitle = "Премьер-министр Индии",
            birthDate = LocalDate.of(1950, 9, 17),
            sex = BiologicalSex.MALE,
            countryIso3 = "IND",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/4/42/Narendra_Modi_Official_Portrait_2024_cropped.jpg",
            photoCredit = "Wikimedia Commons (CC BY 4.0)"
        ),
        PublicFigure(
            id = "erdogan_rt",
            fullName = "Реджеп Тайип Эрдоган",
            subtitle = "Президент Турции",
            birthDate = LocalDate.of(1954, 2, 26),
            sex = BiologicalSex.MALE,
            countryIso3 = "TUR",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/a/a1/Recep_Tayyip_Erdogan_portrait.JPG",
            photoCredit = "Wikimedia Commons (CC BY-SA 3.0)"
        ),
        PublicFigure(
            id = "lukashenko_a",
            fullName = "Александр Лукашенко",
            subtitle = "Президент Беларуси",
            birthDate = LocalDate.of(1954, 8, 30),
            sex = BiologicalSex.MALE,
            countryIso3 = "BLR",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/d/d1/Alexander_Lukashenko_2020.jpg",
            photoCredit = "Wikimedia Commons (Public Domain)"
        ),
        PublicFigure(
            id = "zelenskyy_v",
            fullName = "Владимир Зеленский",
            subtitle = "Президент Украины",
            birthDate = LocalDate.of(1978, 1, 25),
            sex = BiologicalSex.MALE,
            countryIso3 = "UKR",
            photoUrl = null,
            photoCredit = ""
        )
    )

    fun computeExactAge(birthDate: LocalDate, now: ZonedDateTime): ExactAge {
        val today = now.toLocalDate()
        val period = Period.between(birthDate, today)
        val birthInstant = birthDate.atStartOfDay(now.zone).toInstant()
        val livedSeconds = max(0L, Duration.between(birthInstant, now.toInstant()).seconds)
        val decimalYears = livedSeconds / SECONDS_PER_TROPICAL_YEAR
        return ExactAge(
            years = max(0, period.years),
            months = max(0, period.months),
            days = max(0, period.days),
            decimalYears = decimalYears
        )
    }

    fun hazardRate(age: Double, params: GompertzKannistoParams, scaleB: Double = 1.0): Double {
        val g = (params.b * scaleB) * exp(params.beta * age)
        return params.a + g / (1.0 + params.kannistoK * g)
    }

    /**
     * Computes conditional survival S(x | currentAge) and all statistical quantiles.
     * If [liveWhoAnchorAge] and [liveWhoAnchorEx] are supplied from the WHO GHO API,
     * the senescence scale factor is calibrated dynamically to match the live WHO table.
     */
    fun calculateForecast(
        person: PublicFigure,
        now: ZonedDateTime = ZonedDateTime.now(),
        liveWhoAnchorAge: Double? = null,
        liveWhoAnchorEx: Double? = null,
        liveWhoDataYear: Int? = null,
        lastUpdatedEpochMillis: Long = System.currentTimeMillis()
    ): ActuarialForecast {
        val country = builtInCountries[person.countryIso3] ?: builtInCountries.getValue("RUS")
        val baseParams = if (person.sex == BiologicalSex.MALE) country.maleParams else country.femaleParams
        val leBirth = if (person.sex == BiologicalSex.MALE) {
            country.lifeExpectancyBirthMale
        } else {
            country.lifeExpectancyBirthFemale
        }

        val exactAge = computeExactAge(person.birthDate, now)
        val currentAge = exactAge.decimalYears.coerceIn(0.0, MAX_AGE_YEARS - 1.0)

        // Optional live calibration against WHO GHO e(x) anchor
        var scaleB = 1.0
        var usedLiveWho = false
        if (liveWhoAnchorAge != null && liveWhoAnchorEx != null && liveWhoAnchorEx in 1.0..50.0) {
            scaleB = calibrateScaleForTargetEx(baseParams, liveWhoAnchorAge, liveWhoAnchorEx)
            usedLiveWho = true
        }

        // Integrate conditional survival curve from currentAge to MAX_AGE_YEARS
        val steps = max(10, ((MAX_AGE_YEARS - currentAge) / STEP_YEARS).roundToInt())
        val ages = DoubleArray(steps + 1)
        val surv = DoubleArray(steps + 1)
        ages[0] = currentAge
        surv[0] = 1.0

        for (i in 1..steps) {
            val xPrev = ages[i - 1]
            val xCurr = min(MAX_AGE_YEARS, currentAge + i * STEP_YEARS)
            val dt = xCurr - xPrev
            val xMid = 0.5 * (xPrev + xCurr)
            val mu = hazardRate(xMid, baseParams, scaleB)
            ages[i] = xCurr
            surv[i] = surv[i - 1] * exp(-mu * dt)
        }

        // Conditional remaining life expectancy e(currentAge) = integral S(x | currentAge) dx
        var conditionalMean = 0.0
        for (i in 0 until steps) {
            val dt = ages[i + 1] - ages[i]
            conditionalMean += 0.5 * (surv[i] + surv[i + 1]) * dt
        }

        // Annual probability of death q_x = 1 - exp(-integral_{a}^{a+1} mu(u) du)
        val oneYearHazard = hazardRate(currentAge + 0.5, baseParams, scaleB)
        val annualMortalityPct = (1.0 - exp(-oneYearHazard)) * 100.0

        fun remainingAtQuantile(survProb: Double): Double {
            for (i in 0 until steps) {
                val s1 = surv[i]
                val s2 = surv[i + 1]
                if (s1 >= survProb && survProb >= s2) {
                    val frac = if (s1 > s2) (s1 - survProb) / (s1 - s2) else 0.0
                    val targetAge = ages[i] + frac * (ages[i + 1] - ages[i])
                    return max(0.05, targetAge - currentAge)
                }
            }
            return max(0.05, ages.last() - currentAge)
        }

        // Sample clean curve points every 0.5 year for crisp UI plotting
        val curvePoints = mutableListOf<SurvivalPoint>()
        var lastPlottedAge = -1.0
        for (i in 0..steps) {
            if (i == 0 || i == steps || ages[i] - lastPlottedAge >= 0.5) {
                curvePoints.add(SurvivalPoint(ages[i], surv[i]))
                lastPlottedAge = ages[i]
            }
        }

        val sourceText = if (usedLiveWho) {
            "ВОЗ GHO API (${liveWhoDataYear ?: country.dataYear}) + калибровка ${country.nameRu}"
        } else {
            country.sourceCitation
        }

        return ActuarialForecast(
            currentAge = exactAge,
            countryNameRu = country.nameRu,
            sourceLabel = sourceText,
            isLiveWhoData = usedLiveWho,
            lifeExpectancyAtBirth = leBirth,
            conditionalRemainingMeanYears = conditionalMean,
            annualMortalityHazardPercent = annualMortalityPct,
            p10RemainingYears = remainingAtQuantile(0.90),
            p25RemainingYears = remainingAtQuantile(0.75),
            p50RemainingYears = remainingAtQuantile(0.50),
            p75RemainingYears = remainingAtQuantile(0.25),
            p90RemainingYears = remainingAtQuantile(0.10),
            survivalCurve = curvePoints,
            lastUpdatedEpochMillis = lastUpdatedEpochMillis
        )
    }

    /**
     * Interpolates exact conditional survival probability P(T >= targetAge | T >= currentAge)
     * from a computed survival curve.
     */
    fun survivalProbabilityAtAge(curve: List<SurvivalPoint>, targetAge: Double): Double {
        if (curve.isEmpty()) return 0.0
        if (targetAge <= curve.first().ageYears) return 1.0
        if (targetAge >= curve.last().ageYears) return curve.last().probability
        for (i in 0 until curve.lastIndex) {
            val p1 = curve[i]
            val p2 = curve[i + 1]
            if (targetAge in p1.ageYears..p2.ageYears) {
                val span = p2.ageYears - p1.ageYears
                val frac = if (span > 0.0) (targetAge - p1.ageYears) / span else 0.0
                return p1.probability + frac * (p2.probability - p1.probability)
            }
        }
        return curve.last().probability
    }

    /**
     * Computes live Y/M/D/H/m/s countdown from [now] to the statistical milestone
     * anchored at [birthDate] + [targetAgeYears] so ticking every second is smooth and exact.
     */
    fun computeCountdown(
        birthDate: LocalDate,
        targetAgeYears: Double,
        now: ZonedDateTime = ZonedDateTime.now()
    ): CountdownBreakdown {
        val zone: ZoneId = now.zone
        val birthInstant = birthDate.atStartOfDay(zone).toInstant()
        val targetOffsetSec = (targetAgeYears * SECONDS_PER_TROPICAL_YEAR).toLong()
        val targetInstant = birthInstant.plusSeconds(targetOffsetSec)
        val nowInstant = now.toInstant()

        if (!targetInstant.isAfter(nowInstant)) {
            return CountdownBreakdown(0, 0, 0, 0, 0, 0, 0)
        }

        val totalSec = Duration.between(nowInstant, targetInstant).seconds
        val targetZdt = ZonedDateTime.ofInstant(targetInstant, zone)

        var cursor = now
        val years = java.time.temporal.ChronoUnit.YEARS.between(cursor, targetZdt)
        cursor = cursor.plusYears(years)
        val months = java.time.temporal.ChronoUnit.MONTHS.between(cursor, targetZdt)
        cursor = cursor.plusMonths(months)
        val days = java.time.temporal.ChronoUnit.DAYS.between(cursor, targetZdt)
        cursor = cursor.plusDays(days)
        val hours = java.time.temporal.ChronoUnit.HOURS.between(cursor, targetZdt)
        cursor = cursor.plusHours(hours)
        val minutes = java.time.temporal.ChronoUnit.MINUTES.between(cursor, targetZdt)
        cursor = cursor.plusMinutes(minutes)
        val seconds = java.time.temporal.ChronoUnit.SECONDS.between(cursor, targetZdt)

        return CountdownBreakdown(
            years = max(0, years),
            months = max(0, months),
            days = max(0, days),
            hours = max(0, hours),
            minutes = max(0, minutes),
            seconds = max(0, seconds),
            totalRemainingSeconds = totalSec
        )
    }

    private fun calibrateScaleForTargetEx(
        params: GompertzKannistoParams,
        anchorAge: Double,
        targetEx: Double
    ): Double {
        var lo = 0.25
        var hi = 3.0
        repeat(22) {
            val mid = 0.5 * (lo + hi)
            val ex = computeMeanRemaining(params, anchorAge, mid)
            if (ex > targetEx) {
                lo = mid
            } else {
                hi = mid
            }
        }
        return 0.5 * (lo + hi)
    }

    private fun computeMeanRemaining(
        params: GompertzKannistoParams,
        startAge: Double,
        scaleB: Double
    ): Double {
        val dt = 0.25
        val steps = max(4, ((MAX_AGE_YEARS - startAge) / dt).roundToInt())
        var s = 1.0
        var integral = 0.0
        for (i in 0 until steps) {
            val xMid = startAge + (i + 0.5) * dt
            val sNext = s * exp(-hazardRate(xMid, params, scaleB) * dt)
            integral += 0.5 * (s + sNext) * dt
            s = sNext
        }
        return integral
    }
}
