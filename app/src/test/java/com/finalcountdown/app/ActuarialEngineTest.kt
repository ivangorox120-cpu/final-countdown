package com.finalcountdown.app

import com.finalcountdown.app.data.ActuarialEngine
import com.finalcountdown.app.model.ForecastScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class ActuarialEngineTest {

    @Test
    fun defaultPersonIsVladimirPutinWithExactDob() {
        val person = ActuarialEngine.defaultPublicFigures.first()
        assertEquals("Владимир Владимирович Путин", person.fullName)
        assertEquals(LocalDate.of(1952, 10, 7), person.birthDate)
        assertEquals("RUS", person.countryIso3)
    }

    @Test
    fun forecastQuantilesAreStrictlyOrderedAndPositive() {
        val person = ActuarialEngine.defaultPublicFigures.first()
        val fixedNow = ZonedDateTime.of(2026, 12, 3, 12, 0, 0, 0, ZoneId.of("UTC"))
        val forecast = ActuarialEngine.calculateForecast(person, fixedNow)

        assertEquals(74, forecast.currentAge.years)
        assertTrue(forecast.p10RemainingYears > 0.0)
        assertTrue(forecast.p25RemainingYears > forecast.p10RemainingYears)
        assertTrue(forecast.p50RemainingYears > forecast.p25RemainingYears)
        assertTrue(forecast.p75RemainingYears > forecast.p50RemainingYears)
        assertTrue(forecast.p90RemainingYears > forecast.p75RemainingYears)
        assertTrue(forecast.conditionalRemainingMeanYears in 7.5..9.8)
    }

    @Test
    fun survivalCurveIsMonotonicallyNonIncreasing() {
        val person = ActuarialEngine.defaultPublicFigures.first()
        val fixedNow = ZonedDateTime.of(2026, 12, 3, 12, 0, 0, 0, ZoneId.of("UTC"))
        val forecast = ActuarialEngine.calculateForecast(person, fixedNow)

        val curve = forecast.survivalCurve
        assertTrue(curve.size > 20)
        assertEquals(1.0, curve.first().probability, 1e-6)
        for (i in 1 until curve.size) {
            assertTrue(curve[i].probability <= curve[i - 1].probability + 1e-9)
        }
    }

    @Test
    fun countdownMatchesTargetScenarioHorizon() {
        val person = ActuarialEngine.defaultPublicFigures.first()
        val fixedNow = ZonedDateTime.of(2026, 12, 3, 12, 0, 0, 0, ZoneId.of("UTC"))
        val forecast = ActuarialEngine.calculateForecast(person, fixedNow)
        val targetAge = forecast.targetAgeFor(ForecastScenario.CENTRAL)
        val breakdown = ActuarialEngine.computeCountdown(person.birthDate, targetAge, fixedNow)

        assertTrue(breakdown.years in 6L..9L)
        assertTrue(breakdown.totalRemainingSeconds > 0L)
    }
}
