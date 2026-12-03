package com.finalcountdown.app.model

import androidx.annotation.DrawableRes
import java.time.LocalDate

enum class BiologicalSex(val labelRu: String, val whoCode: String) {
    MALE("Мужской", "SEX_MLE"),
    FEMALE("Женский", "SEX_FMLE")
}

enum class ForecastScenario(
    val titleRu: String,
    val shortLabel: String,
    val quantileLabel: String,
    val survivalThreshold: Double,
    val descriptionRu: String
) {
    PESSIMISTIC(
        titleRu = "Оптимистичный",
        shortLabel = "Оптим.",
        quantileLabel = "P25 · 75% дожития",
        survivalThreshold = 0.75,
        descriptionRu = "Нижний квартиль (P25): короткий горизонт — 75% людей данной демографической группы достигают этого рубежа."
    ),
    CENTRAL(
        titleRu = "Центральный",
        shortLabel = "Центр.",
        quantileLabel = "P50 · Медиана",
        survivalThreshold = 0.50,
        descriptionRu = "Медианная статистическая оценка (P50): равная 50% вероятность прожить больше или меньше этого срока."
    ),
    OPTIMISTIC(
        titleRu = "Пессимистичный",
        shortLabel = "Пессим.",
        quantileLabel = "P75 · 25% дожития",
        survivalThreshold = 0.25,
        descriptionRu = "Верхний квартиль (P75): длинный горизонт — 25% людей данной возрастной и страновой когорты преодолевают этот рубеж."
    )
}

data class CountryDemographics(
    val iso3: String,
    val nameRu: String,
    val sourceCitation: String,
    val dataYear: Int,
    val lifeExpectancyBirthMale: Double,
    val lifeExpectancyBirthFemale: Double,
    val maleParams: GompertzKannistoParams,
    val femaleParams: GompertzKannistoParams
)

/**
 * Calibrated Gompertz-Makeham-Kannisto hazard model:
 * mu(x) = a + (b * exp(beta * x)) / (1 + k * b * exp(beta * x))
 * Fitted to official WHO GHO / UN WPP 2024 / Rosstat 2023 / US SSA 2023 period life tables.
 */
data class GompertzKannistoParams(
    val a: Double,
    val b: Double,
    val beta: Double,
    val kannistoK: Double = 0.5
)

data class PublicFigure(
    val id: String,
    val fullName: String,
    val subtitle: String,
    val birthDate: LocalDate,
    val sex: BiologicalSex,
    val countryIso3: String,
    val photoUrl: String?,
    val photoCredit: String,
    @DrawableRes val localAvatarResId: Int? = null,
    val isCustom: Boolean = false
)

data class SurvivalPoint(
    val ageYears: Double,
    val probability: Double
)

data class CountdownBreakdown(
    val years: Long,
    val months: Long,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val totalRemainingSeconds: Long
)

data class ExactAge(
    val years: Int,
    val months: Int,
    val days: Int,
    val decimalYears: Double
)

data class ActuarialForecast(
    val currentAge: ExactAge,
    val countryNameRu: String,
    val sourceLabel: String,
    val isLiveWhoData: Boolean,
    val lifeExpectancyAtBirth: Double,
    val conditionalRemainingMeanYears: Double,
    val annualMortalityHazardPercent: Double,
    val p10RemainingYears: Double,
    val p25RemainingYears: Double,
    val p50RemainingYears: Double,
    val p75RemainingYears: Double,
    val p90RemainingYears: Double,
    val survivalCurve: List<SurvivalPoint>,
    val lastUpdatedEpochMillis: Long
) {
    fun remainingYearsFor(scenario: ForecastScenario): Double = when (scenario) {
        ForecastScenario.PESSIMISTIC -> p25RemainingYears
        ForecastScenario.CENTRAL -> p50RemainingYears
        ForecastScenario.OPTIMISTIC -> p75RemainingYears
    }

    fun targetAgeFor(scenario: ForecastScenario): Double =
        currentAge.decimalYears + remainingYearsFor(scenario)
}
