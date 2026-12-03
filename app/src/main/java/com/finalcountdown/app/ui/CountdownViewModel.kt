package com.finalcountdown.app.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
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
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.ceil
import kotlin.math.max

data class CountdownUiState(
    val people: List<PublicFigure>,
    val selectedPerson: PublicFigure,
    val selectedScenario: ForecastScenario = ForecastScenario.CENTRAL,
    val forecast: ActuarialForecast,
    val countdown: CountdownBreakdown,
    val liveClockText: String,
    val inspectedAge: Double,
    val inspectedSurvivalProb: Double,
    val isRefreshingData: Boolean = false,
    val syncStatusMessage: String? = null
)

class CountdownViewModel(application: Application) : AndroidViewModel(application) {

    private companion object {
        const val PREFS_NAME = "final_countdown_realtime_prefs"
        const val SECONDS_PER_TROPICAL_YEAR = 31_556_952.0
        val CLOCK_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    }

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val whoCache = mutableMapOf<String, WhoLifeTableAnchor>()

    private val initialPerson = ActuarialEngine.defaultPublicFigures.first()
    private val initialNow = ZonedDateTime.now()
    private val initialAnchorSec: Long = getOrCreatePersistentAnchorSec(initialPerson.id, initialNow)
    private val initialAnchorZdt: ZonedDateTime = ZonedDateTime.ofInstant(
        Instant.ofEpochSecond(initialAnchorSec),
        initialNow.zone
    )
    private val initialForecast = ActuarialEngine.calculateForecast(
        person = initialPerson,
        now = initialAnchorZdt,
        lastUpdatedEpochMillis = initialAnchorSec * 1000L
    ).copy(
        currentAge = ActuarialEngine.computeExactAge(initialPerson.birthDate, initialNow)
    )
    private var activeAnchorEpochSec: Long = initialAnchorSec
    private val initialInspectAge = (ceil(initialForecast.currentAge.decimalYears) + 5.0).coerceAtMost(100.0)

    private val _uiState = MutableStateFlow(
        CountdownUiState(
            people = ActuarialEngine.defaultPublicFigures,
            selectedPerson = initialPerson,
            selectedScenario = ForecastScenario.CENTRAL,
            forecast = initialForecast,
            countdown = computeCountdownToScenario(
                forecast = initialForecast,
                scenario = ForecastScenario.CENTRAL,
                anchorEpochSec = activeAnchorEpochSec,
                now = initialNow
            ),
            liveClockText = initialNow.format(CLOCK_FMT),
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

    private fun getOrCreatePersistentAnchorSec(personId: String, fallbackNow: ZonedDateTime): Long {
        val key = "anchor_epoch_sec_$personId"
        val stored = prefs.getLong(key, -1L)
        return if (stored > 0L) {
            stored
        } else {
            val fresh = fallbackNow.toEpochSecond()
            prefs.edit().putLong(key, fresh).apply()
            fresh
        }
    }

    private fun savePersistentAnchorSec(personId: String, epochSec: Long) {
        prefs.edit().putLong("anchor_epoch_sec_$personId", epochSec).apply()
    }

    private fun startRealtimeTicker() {
        viewModelScope.launch {
            while (isActive) {
                val nowMillis = System.currentTimeMillis()
                val msToNextSecond = 1000L - (nowMillis % 1000L)
                delay(msToNextSecond.coerceIn(50L, 1000L))
                val now = ZonedDateTime.now()
                _uiState.update { state ->
                    val updatedAge = ActuarialEngine.computeExactAge(state.selectedPerson.birthDate, now)
                    state.copy(
                        forecast = state.forecast.copy(currentAge = updatedAge),
                        countdown = computeCountdownToScenario(
                            forecast = state.forecast,
                            scenario = state.selectedScenario,
                            anchorEpochSec = activeAnchorEpochSec,
                            now = now
                        ),
                        liveClockText = now.format(CLOCK_FMT)
                    )
                }
            }
        }
    }

    private fun computeCountdownToScenario(
        forecast: ActuarialForecast,
        scenario: ForecastScenario,
        anchorEpochSec: Long,
        now: ZonedDateTime
    ): CountdownBreakdown {
        val remainingSec = (forecast.remainingYearsFor(scenario) * SECONDS_PER_TROPICAL_YEAR).toLong()
        val targetInstant = Instant.ofEpochSecond(anchorEpochSec + remainingSec)
        val nowInstant = now.toInstant()

        if (!targetInstant.isAfter(nowInstant)) {
            return CountdownBreakdown(0, 0, 0, 0, 0, 0, 0)
        }

        val totalSec = Duration.between(nowInstant, targetInstant).seconds
        val targetZdt = ZonedDateTime.ofInstant(targetInstant, now.zone)

        var cursor = now
        val years = ChronoUnit.YEARS.between(cursor, targetZdt)
        cursor = cursor.plusYears(years)
        val months = ChronoUnit.MONTHS.between(cursor, targetZdt)
        cursor = cursor.plusMonths(months)
        val days = ChronoUnit.DAYS.between(cursor, targetZdt)
        cursor = cursor.plusDays(days)
        val hours = ChronoUnit.HOURS.between(cursor, targetZdt)
        cursor = cursor.plusHours(hours)
        val minutes = ChronoUnit.MINUTES.between(cursor, targetZdt)
        cursor = cursor.plusMinutes(minutes)
        val seconds = ChronoUnit.SECONDS.between(cursor, targetZdt)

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

    fun selectScenario(scenario: ForecastScenario) {
        val now = ZonedDateTime.now()
        _uiState.update { state ->
            state.copy(
                selectedScenario = scenario,
                countdown = computeCountdownToScenario(
                    forecast = state.forecast,
                    scenario = scenario,
                    anchorEpochSec = activeAnchorEpochSec,
                    now = now
                ),
                liveClockText = now.format(CLOCK_FMT)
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
                _uiState.update {
                    it.copy(isRefreshingData = true, syncStatusMessage = "Синхронизация с ВОЗ GHO...")
                }
            }
            val now = ZonedDateTime.now()
            val ageInt = ActuarialEngine.computeExactAge(person.birthDate, now).years
            val anchor = WhoDemographicsClient.fetchLatestAnchor(person.countryIso3, person.sex, ageInt)
            val cacheKey = "${person.countryIso3}_${person.sex.name}"
            if (anchor != null) {
                whoCache[cacheKey] = anchor
                applyForecast(
                    person = person,
                    anchor = anchor,
                    resetAnchorToNow = !silent,
                    syncMsg = if (silent) null else "Обновлено по данным ВОЗ GHO (${anchor.year})"
                )
            } else {
                if (!silent) {
                    _uiState.update {
                        it.copy(
                            isRefreshingData = false,
                            syncStatusMessage = "Используются встроенные таблицы (офлайн)"
                        )
                    }
                }
            }
        }
    }

    private fun recalculateForPerson(person: PublicFigure, syncRemote: Boolean) {
        val cacheKey = "${person.countryIso3}_${person.sex.name}"
        applyForecast(person, whoCache[cacheKey], resetAnchorToNow = false, syncMsg = null)
        if (syncRemote && !whoCache.containsKey(cacheKey)) {
            refreshOpenDemographicData(silent = true)
        }
    }

    private fun applyForecast(
        person: PublicFigure,
        anchor: WhoLifeTableAnchor?,
        resetAnchorToNow: Boolean,
        syncMsg: String?
    ) {
        val now = ZonedDateTime.now()
        activeAnchorEpochSec = if (resetAnchorToNow) {
            val fresh = now.toEpochSecond()
            savePersistentAnchorSec(person.id, fresh)
            fresh
        } else {
            getOrCreatePersistentAnchorSec(person.id, now)
        }

        val anchorZdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(activeAnchorEpochSec), now.zone)
        val baseForecast = ActuarialEngine.calculateForecast(
            person = person,
            now = anchorZdt,
            liveWhoAnchorAge = anchor?.anchorAge,
            liveWhoAnchorEx = anchor?.remainingExYears,
            liveWhoDataYear = anchor?.year,
            lastUpdatedEpochMillis = System.currentTimeMillis()
        )
        val liveForecast = baseForecast.copy(
            currentAge = ActuarialEngine.computeExactAge(person.birthDate, now)
        )

        _uiState.update { state ->
            val defaultInspect = (ceil(liveForecast.currentAge.decimalYears) + 5.0).coerceAtMost(100.0)
            state.copy(
                selectedPerson = person,
                forecast = liveForecast,
                countdown = computeCountdownToScenario(
                    forecast = liveForecast,
                    scenario = state.selectedScenario,
                    anchorEpochSec = activeAnchorEpochSec,
                    now = now
                ),
                liveClockText = now.format(CLOCK_FMT),
                inspectedAge = defaultInspect,
                inspectedSurvivalProb = ActuarialEngine.survivalProbabilityAtAge(
                    liveForecast.survivalCurve,
                    defaultInspect
                ),
                isRefreshingData = false,
                syncStatusMessage = syncMsg
            )
        }
    }
}
