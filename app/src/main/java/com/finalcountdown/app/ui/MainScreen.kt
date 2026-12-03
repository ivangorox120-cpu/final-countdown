package com.finalcountdown.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.finalcountdown.app.data.ActuarialEngine
import com.finalcountdown.app.model.BiologicalSex
import com.finalcountdown.app.model.CountdownBreakdown
import com.finalcountdown.app.model.ForecastScenario
import com.finalcountdown.app.model.PublicFigure
import com.finalcountdown.app.ui.components.RemainingUncertaintyBar
import com.finalcountdown.app.ui.components.SurvivalProbabilityChartCard
import com.finalcountdown.app.ui.theme.FinalColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: CountdownViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showPersonSheet by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }

    val pulseTransition = rememberInfiniteTransition(label = "telemetryPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0709),
                        FinalColors.ObsidianBg,
                        FinalColors.ObsidianBg
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Minimalist Top Telemetry Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .alpha(pulseAlpha)
                                .clip(CircleShape)
                                .background(FinalColors.CrimsonAccent)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "FINAL COUNTDOWN",
                                color = FinalColors.TextPrimary,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 2.0.sp
                            )
                            Text(
                                text = "LIVE · ${state.liveClockText}",
                                color = FinalColors.CrimsonAccent,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.2.sp,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.refreshOpenDemographicData(silent = false) },
                            enabled = !state.isRefreshingData
                        ) {
                            if (state.isRefreshingData) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = FinalColors.CrimsonAccent,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Обновить данные ВОЗ",
                                    tint = FinalColors.TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(FinalColors.SurfaceElevated)
                                .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(10.dp))
                                .clickable { showPersonSheet = true }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.PersonSearch,
                                    contentDescription = "Выбрать человека",
                                    tint = FinalColors.TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Профиль",
                                    color = FinalColors.TextPrimary,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Top Mode Switcher: Countdown vs Global War Risk Monitor
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(FinalColors.SurfaceCard)
                        .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("ТАЙМЕР", "ВОЙНА", "ДВОЙНИКИ").forEachIndexed { idx, title ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) FinalColors.CrimsonAccent else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (active) FinalColors.TextPrimary else FinalColors.TextSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                letterSpacing = 1.2.sp
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                // 2. Hero Centerpiece: Portrait, Name, Auto-Age & Giant Digital Countdown
                item {
                    HeroCountdownSection(
                        person = state.selectedPerson,
                        forecast = state.forecast,
                        scenario = state.selectedScenario,
                        countdown = state.countdown
                    )
                }

                // 3. Scenario Switcher
                item {
                    ScenarioSelectorRow(
                        selectedScenario = state.selectedScenario,
                        onSelect = viewModel::selectScenario
                    )
                }

                // 4. Uncertainty Scale Bar (IQR + Mean e(x))
                item {
                    RemainingUncertaintyBar(
                        forecast = state.forecast,
                        selectedScenario = state.selectedScenario
                    )
                }

                // 5. Survival Probability Curve Chart + Target Age Inspector
                item {
                    SurvivalProbabilityChartCard(
                        forecast = state.forecast,
                        selectedScenario = state.selectedScenario,
                        inspectedAge = state.inspectedAge,
                        inspectedProbability = state.inspectedSurvivalProb,
                        onInspectAgeChange = viewModel::updateInspectedAge
                    )
                }

                // 6. Methodology, Sources & Last Update Footer
                item {
                    MethodologyAndSourceCard(
                        forecast = state.forecast,
                        syncStatus = state.syncStatusMessage
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            } else if (selectedTab == 1) {
                item {
                    GlobalWarSection()
                    Spacer(modifier = Modifier.height(16.dp))
                }
            } else {
                item {
                    DoublesArchiveSection()
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showPersonSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPersonSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = FinalColors.SurfaceCard,
            contentColor = FinalColors.TextPrimary
        ) {
            PersonPickerSheetContent(
                people = state.people,
                selectedId = state.selectedPerson.id,
                onSelect = { person ->
                    viewModel.selectPerson(person)
                    showPersonSheet = false
                },
                onAddCustom = { name, dob, sex, iso3 ->
                    viewModel.addCustomPerson(name, dob, sex, iso3)
                    showPersonSheet = false
                }
            )
        }
    }
}

@Composable
private fun HeroCountdownSection(
    person: PublicFigure,
    forecast: com.finalcountdown.app.model.ActuarialForecast,
    scenario: ForecastScenario,
    countdown: CountdownBreakdown
) {
    val birthFormatted = remember(person.birthDate) {
        person.birthDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    }
    val grayscaleMatrix = remember {
        ColorMatrix().apply { setToSaturation(0.22f) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF121218),
                        FinalColors.SurfaceCard
                    )
                )
            )
            .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Portrait with crimson actuarial ring
        Box(
            modifier = Modifier
                .size(116.dp)
                .clip(CircleShape)
                .background(FinalColors.ObsidianBg)
                .border(
                    width = 2.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            FinalColors.CrimsonAccent,
                            FinalColors.CrimsonDim,
                            FinalColors.BorderHairline,
                            FinalColors.CrimsonAccent
                        )
                    ),
                    shape = CircleShape
                )
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (person.localAvatarResId != null) {
                Image(
                    painter = painterResource(id = person.localAvatarResId),
                    contentDescription = person.fullName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else if (!person.photoUrl.isNullOrBlank()) {
                val context = LocalContext.current
                val imageRequest = remember(person.photoUrl) {
                    ImageRequest.Builder(context)
                        .data(person.photoUrl)
                        .addHeader("User-Agent", "FinalCountdownAndroid/1.0 (https://github.com/ivangorox120-cpu/final-countdown)")
                        .crossfade(true)
                        .build()
                }
                SubcomposeAsyncImage(
                    model = imageRequest,
                    contentDescription = person.fullName,
                    contentScale = ContentScale.Crop,
                    colorFilter = ColorFilter.colorMatrix(grayscaleMatrix),
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    loading = { MonogramAvatar(person.fullName) },
                    error = { MonogramAvatar(person.fullName) }
                )
            } else {
                MonogramAvatar(person.fullName)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = person.fullName,
            color = FinalColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "${forecast.countryNameRu} · ${person.sex.labelRu} · род. $birthFormatted",
            color = FinalColors.TextSecondary,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Auto-calculated exact age badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(FinalColors.SurfaceElevated)
                .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            val age = forecast.currentAge
            Text(
                text = String.format(
                    Locale.US,
                    "ВОЗРАСТ: %d л. %d мес. %d дн. (%.7f)",
                    age.years,
                    age.months,
                    age.days,
                    age.decimalYears
                ),
                color = FinalColors.TextPrimary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.6.sp
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "ВЕРОЯТНЫЙ ОСТАТОК · ${scenario.quantileLabel.uppercase(Locale.ROOT)}",
            color = FinalColors.CrimsonAccent,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.6.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Adaptive large digital countdown (responsive to compact & wide phones)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompact = maxWidth < 330.dp
            val majorSize = if (isCompact) 32.sp else 40.sp
            val minorSize = if (isCompact) 24.sp else 30.sp

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CountdownUnitBlock(countdown.years, "ГОДЫ", majorSize, false)
                    CountdownSeparator(majorSize)
                    CountdownUnitBlock(countdown.months, "МЕСЯЦЫ", majorSize, false)
                    CountdownSeparator(majorSize)
                    CountdownUnitBlock(countdown.days, "ДНИ", majorSize, false)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(FinalColors.ObsidianBg)
                        .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(12.dp))
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CountdownUnitBlock(countdown.hours, "ЧАСЫ", minorSize, false)
                    CountdownSeparator(minorSize)
                    CountdownUnitBlock(countdown.minutes, "МИНУТЫ", minorSize, false)
                    CountdownSeparator(minorSize)
                    CountdownUnitBlock(countdown.seconds, "СЕКУНДЫ", minorSize, true)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = String.format(
                Locale.US,
                "Статистический ориентир: ~%.1f лет (диапазон P25–P75: %.1f–%.1f лет)",
                forecast.targetAgeFor(scenario),
                forecast.currentAge.decimalYears + forecast.p25RemainingYears,
                forecast.currentAge.decimalYears + forecast.p75RemainingYears
            ),
            color = FinalColors.TextSecondary,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MonogramAvatar(name: String) {
    val initials = remember(name) {
        name.trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "FC" }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(FinalColors.SurfaceElevated),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = FinalColors.TextPrimary,
            fontSize = 28.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Light
        )
    }
}

@Composable
private fun CountdownUnitBlock(
    value: Long,
    label: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    accentSeconds: Boolean
) {
    val formatted = String.format(Locale.US, "%02d", value)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedContent(
            targetState = formatted,
            transitionSpec = {
                (fadeIn(tween(180)) + slideInVertically { it / 4 }) togetherWith
                    (fadeOut(tween(140)) + slideOutVertically { -it / 4 })
            },
            label = "digit_$label"
        ) { digits ->
            Text(
                text = digits,
                color = if (accentSeconds) FinalColors.CrimsonAccent else FinalColors.TextPrimary,
                fontSize = fontSize,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Light,
                letterSpacing = (-1).sp,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
        Text(
            text = label,
            color = FinalColors.TextMuted,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.2.sp
        )
    }
}

@Composable
private fun CountdownSeparator(fontSize: androidx.compose.ui.unit.TextUnit) {
    Text(
        text = ":",
        color = FinalColors.TextMuted.copy(alpha = 0.5f),
        fontSize = fontSize,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.ExtraLight
    )
}

@Composable
private fun ScenarioSelectorRow(
    selectedScenario: ForecastScenario,
    onSelect: (ForecastScenario) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(FinalColors.SurfaceCard)
                .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ForecastScenario.entries.forEach { scenario ->
                val active = scenario == selectedScenario
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) FinalColors.CrimsonAccent else Color.Transparent)
                        .clickable { onSelect(scenario) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = scenario.titleRu,
                        color = if (active) FinalColors.TextPrimary else FinalColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Text(
            text = selectedScenario.descriptionRu,
            color = FinalColors.TextSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun MethodologyAndSourceCard(
    forecast: com.finalcountdown.app.model.ActuarialForecast,
    syncStatus: String?
) {
    val updatedFormatted = remember(forecast.lastUpdatedEpochMillis) {
        Instant.ofEpochMilli(forecast.lastUpdatedEpochMillis)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FinalColors.SurfaceCard)
            .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = FinalColors.CrimsonAccent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "МЕТОДОЛОГИЯ И ИСТОЧНИКИ ДАННЫХ",
                color = FinalColors.TextSecondary,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.4.sp
            )
        }

        Text(
            text = "Модель рассчитывает условное распределение дожития S(x | возраст) на основе актуарного закона Гомперца–Мейкема–Каннисто, откалиброванного по открытым демографическим таблицам смертности (пол, страна, текущий возраст).",
            color = FinalColors.TextSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )

        Text(
            text = "Ограничение: расчёт является статистической оценкой популяционной когорты, а не точной датой. Приложение не использует медицинские диагнозы и не делает выводов о состоянии здоровья человека.",
            color = FinalColors.TextMuted,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        InfoKeyValueRow("Источник таблиц", forecast.sourceLabel)
        InfoKeyValueRow(
            "ОПЖ при рождении (база)",
            String.format(Locale.US, "%.2f лет", forecast.lifeExpectancyAtBirth)
        )
        InfoKeyValueRow("Обновление расчётов", updatedFormatted)
        if (!syncStatus.isNullOrBlank()) {
            InfoKeyValueRow("Статус синхронизации", syncStatus)
        }
    }
}

@Composable
private fun InfoKeyValueRow(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = key,
            color = FinalColors.TextMuted,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            color = FinalColors.TextPrimary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun PersonPickerSheetContent(
    people: List<PublicFigure>,
    selectedId: String,
    onSelect: (PublicFigure) -> Unit,
    onAddCustom: (String, LocalDate, BiologicalSex, String) -> Unit
) {
    var addingCustom by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var birthInput by remember { mutableStateOf("1960-05-15") }
    var selectedSex by remember { mutableStateOf(BiologicalSex.MALE) }
    var selectedCountry by remember { mutableStateOf("RUS") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (addingCustom) "ДОБАВИТЬ ПРОФИЛЬ" else "ВЫБОР ПРОФИЛЯ",
                color = FinalColors.TextPrimary,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.6.sp
            )
            Text(
                text = if (addingCustom) "К списку" else "+ Свой профиль",
                color = FinalColors.CrimsonAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { addingCustom = !addingCustom }
            )
        }

        if (!addingCustom) {
            people.forEach { person ->
                val isSelected = person.id == selectedId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) FinalColors.SurfaceElevated else FinalColors.ObsidianBg)
                        .border(
                            1.dp,
                            if (isSelected) FinalColors.CrimsonAccent else FinalColors.BorderHairline,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelect(person) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = person.fullName,
                            color = FinalColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${person.subtitle} · ${person.birthDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))}",
                            color = FinalColors.TextSecondary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = FinalColors.CrimsonAccent
                        )
                    }
                }
            }
        } else {
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FinalColors.CrimsonAccent,
                unfocusedBorderColor = FinalColors.BorderHairline,
                focusedTextColor = FinalColors.TextPrimary,
                unfocusedTextColor = FinalColors.TextPrimary,
                focusedLabelColor = FinalColors.CrimsonAccent,
                unfocusedLabelColor = FinalColors.TextSecondary
            )

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it; errorMsg = null },
                label = { Text("Имя и фамилия") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = birthInput,
                onValueChange = { birthInput = it; errorMsg = null },
                label = { Text("Дата рождения (ГГГГ-ММ-ДД)") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BiologicalSex.entries.forEach { sex ->
                    val active = sex == selectedSex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) FinalColors.CrimsonAccent else FinalColors.ObsidianBg)
                            .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(10.dp))
                            .clickable { selectedSex = sex }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(sex.labelRu, color = FinalColors.TextPrimary, fontSize = 12.sp)
                    }
                }
            }

            // Country selector pills (rows of 3)
            val countries = ActuarialEngine.builtInCountries.values.toList()
            countries.chunked(3).forEach { rowCountries ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowCountries.forEach { c ->
                        CountryChip(c.nameRu, selectedCountry == c.iso3, Modifier.weight(1f)) {
                            selectedCountry = c.iso3
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Text(errorMsg!!, color = FinalColors.CrimsonAccent, fontSize = 12.sp)
            }

            Button(
                onClick = {
                    val parsedDate = runCatching { LocalDate.parse(birthInput.trim()) }.getOrNull()
                    when {
                        nameInput.trim().length < 2 -> errorMsg = "Введите имя и фамилию"
                        parsedDate == null || parsedDate.isAfter(LocalDate.now().minusYears(1)) ->
                            errorMsg = "Укажите корректную дату в формате ГГГГ-ММ-ДД"
                        else -> onAddCustom(nameInput, parsedDate, selectedSex, selectedCountry)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = FinalColors.CrimsonAccent),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Рассчитать статистику")
            }
        }
    }
}

@Composable
private fun CountryChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) FinalColors.CrimsonGlow else FinalColors.ObsidianBg)
            .border(
                1.dp,
                if (selected) FinalColors.CrimsonAccent else FinalColors.BorderHairline,
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) FinalColors.TextPrimary else FinalColors.TextSecondary,
            fontSize = 11.sp
        )
    }
}
