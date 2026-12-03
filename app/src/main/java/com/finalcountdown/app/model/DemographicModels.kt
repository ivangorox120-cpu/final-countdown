package com.finalcountdown.app.model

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
        titleRu = "Пессимистичный",
        shortLabel = "Пессим.",
        quantileLabel = "P25 · 75% дожития",
        survivalThreshold = 0.75,
        descriptionRu = "Нижний квартиль (P25): 75% людей данной демографической группы достигают этого рубежа."
    ),
    CENTRAL(
        titleRu = "Центральный",
        shortLabel = "Центр.",
        quantileLabel = "P50 · Медиана",
        survivalThreshold = 0.50,
        descriptionRu = "Медианная статистическая оценка (P50): равная 50% вероятность прожить больше или меньше этого срока."
    ),
    OPTIMISTIC(
        titleRu = "Оптимистичный",
        shortLabel = "Оптим.",
        quantileLabel = "P75 · 25% дожития",
        survivalThreshold = 0.25,
        descriptionRu = "Верхний квартиль (P75): 25% людей данной возрастной и страновой когорты преодолевают этот рубеж."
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
    val isCustom: Boolean = false
)

data class SurvivalPoint(
    val ageYears: Double,
    val probability: Double // Conditional survival S(age | currentAge) in [0.0, 1.0]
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
    val conditionalRemainingMeanYears: Double, // e(x)
    val annualMortalityHazardPercent: Double,  // q_x * 100
    val p10RemainingYears: Double,             // 90% survival
    val p25RemainingYears: Double,             // 75% survival (Pessimistic)
    val p50RemainingYears: Double,             // 50% survival (Central / Median)
    val p75RemainingYears: Double,             // 25% survival (Optimistic)
    val p90RemainingYears: Double,             // 10% survival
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
