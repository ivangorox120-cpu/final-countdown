package com.finalcountdown.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finalcountdown.app.data.ActuarialEngine
import com.finalcountdown.app.data.WhoDemographicsClient
import com.finalcountdown.app.data.WhoLifeTableAnchor
import com.finalcountdown.app.model.ActuarialForecast
import com.finalcountdown.app.model.BiologicalSex
import com.finalcountdown.app.model.CountdownBreakdown
import com.finalcountdown.app.model.ForecastScenario
import com.finalcountdown.app.model.PublicFigure
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlin.math.ceil

data class CountdownUiState(
    val people: List<PublicFigure>,
    val selectedPerson: PublicFigure,
    val selectedScenario: ForecastScenario = ForecastScenario.CENTRAL,
    val forecast: ActuarialForecast,
    val countdown: CountdownBreakdown,
    val inspectedAge: Double,
    val inspectedSurvivalProb: Double,
    val isRefreshingData: Boolean = false,
    val syncStatusMessage: String? = null
)

class CountdownViewModel : ViewModel() {

    private val whoCache = mutableMapOf<String, WhoLifeTableAnchor>()

    private val initialPerson = ActuarialEngine.defaultPublicFigures.first()
    private val initialNow = ZonedDateTime.now()
    private val initialForecast = ActuarialEngine.calculateForecast(initialPerson, initialNow)
    private val initialTargetAge = initialForecast.targetAgeFor(ForecastScenario.CENTRAL)
    private val initialInspectAge = (ceil(initialForecast.currentAge.decimalYears) + 5.0).coerceAtMost(100.0)

    private val _uiState = MutableStateFlow(
        CountdownUiState(
            people = ActuarialEngine.defaultPublicFigures,
            selectedPerson = initialPerson,
            selectedScenario = ForecastScenario.CENTRAL,
            forecast = initialForecast,
            countdown = ActuarialEngine.computeCountdown(initialPerson.birthDate, initialTargetAge, initialNow),
            inspectedAge = initialInspectAge,
            inspectedSurvivalProb = ActuarialEngine.survivalProbabilityAtAge(
                initialForecast.survivalCurve,
                initialInspectAge
            )
        )
    )
    val uiState: StateFlow<CountdownUiState> = _uiState.asStateFlow()

    init {
        startRealtimeTicker()
        refreshOpenDemographicData(silent = true)
    }

    private fun startRealtimeTicker() {
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val now = ZonedDateTime.now()
                _uiState.update { state ->
                    val targetAge = state.forecast.targetAgeFor(state.selectedScenario)
                    val updatedAge = ActuarialEngine.computeExactAge(state.selectedPerson.birthDate, now)
                    state.copy(
                        forecast = state.forecast.copy(currentAge = updatedAge),
                        countdown = ActuarialEngine.computeCountdown(
                            birthDate = state.selectedPerson.birthDate,
                            targetAgeYears = targetAge,
                            now = now
                        )
                    )
                }
            }
        }
    }

    fun selectScenario(scenario: ForecastScenario) {
        val now = ZonedDateTime.now()
        _uiState.update { state ->
            val targetAge = state.forecast.targetAgeFor(scenario)
            state.copy(
                selectedScenario = scenario,
                countdown = ActuarialEngine.computeCountdown(state.selectedPerson.birthDate, targetAge, now)
            )
        }
    }

    fun selectPerson(person: PublicFigure) {
        recalculateForPerson(person, syncRemote = true)
    }

    fun addCustomPerson(
        fullName: String,
        birthDate: LocalDate,
        sex: BiologicalSex,
        countryIso3: String
    ) {
        val countryName = ActuarialEngine.builtInCountries[countryIso3]?.nameRu ?: countryIso3
        val custom = PublicFigure(
            id = "custom_${System.currentTimeMillis()}",
            fullName = fullName.trim(),
            subtitle = "Пользовательский профиль · $countryName",
            birthDate = birthDate,
            sex = sex,
            countryIso3 = countryIso3,
            photoUrl = null,
            photoCredit = "",
            isCustom = true
        )
        _uiState.update { it.copy(people = it.people + custom) }
        recalculateForPerson(custom, syncRemote = true)
    }

    fun updateInspectedAge(age: Double) {
        _uiState.update { state ->
            val clamped = age.coerceIn(
                ceil(state.forecast.currentAge.decimalYears).coerceAtMost(104.0),
                105.0
            )
            state.copy(
                inspectedAge = clamped,
                inspectedSurvivalProb = ActuarialEngine.survivalProbabilityAtAge(
                    state.forecast.survivalCurve,
                    clamped
                )
            )
        }
    }

    fun refreshOpenDemographicData(silent: Boolean = false) {
        val person = _uiState.value.selectedPerson
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(isRefreshingData = true, syncStatusMessage = "Синхронизация с ВОЗ GHO...") }
            }
            val now = ZonedDateTime.now()
            val ageInt = ActuarialEngine.computeExactAge(person.birthDate, now).years
            val anchor = WhoDemographicsClient.fetchLatestAnchor(person.countryIso3, person.sex, ageInt)
            val cacheKey = "${person.countryIso3}_${person.sex.name}"
            if (anchor != null) {
                whoCache[cacheKey] = anchor
                applyForecast(person, anchor, syncMsg = if (silent) null else "Обновлено по данным ВОЗ GHO (${anchor.year})")
            } else {
                applyForecast(
                    person,
                    whoCache[cacheKey],
                    syncMsg = if (silent) null else "Используются встроенные таблицы (офлайн)"
                )
            }
        }
    }

    private fun recalculateForPerson(person: PublicFigure, syncRemote: Boolean) {
        val cacheKey = "${person.countryIso3}_${person.sex.name}"
        applyForecast(person, whoCache[cacheKey], syncMsg = null)
        if (syncRemote && !whoCache.containsKey(cacheKey)) {
            refreshOpenDemographicData(silent = true)
        }
    }

    private fun applyForecast(
        person: PublicFigure,
        anchor: WhoLifeTableAnchor?,
        syncMsg: String?
    ) {
        val now = ZonedDateTime.now()
        val forecast = ActuarialEngine.calculateForecast(
            person = person,
            now = now,
            liveWhoAnchorAge = anchor?.anchorAge,
            liveWhoAnchorEx = anchor?.remainingExYears,
            liveWhoDataYear = anchor?.year,
            lastUpdatedEpochMillis = System.currentTimeMillis()
        )
        _uiState.update { state ->
            val targetAge = forecast.targetAgeFor(state.selectedScenario)
            val defaultInspect = (ceil(forecast.currentAge.decimalYears) + 5.0).coerceAtMost(100.0)
            state.copy(
                selectedPerson = person,
                forecast = forecast,
                countdown = ActuarialEngine.computeCountdown(person.birthDate, targetAge, now),
                inspectedAge = defaultInspect,
                inspectedSurvivalProb = ActuarialEngine.survivalProbabilityAtAge(
                    forecast.survivalCurve,
                    defaultInspect
                ),
                isRefreshingData = false,
                syncStatusMessage = syncMsg
            )
        }
    }
}
