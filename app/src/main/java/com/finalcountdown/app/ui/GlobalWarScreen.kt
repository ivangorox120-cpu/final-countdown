package com.finalcountdown.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finalcountdown.app.ui.theme.FinalColors

enum class WarEscalationScenario(
    val shortTitle: String,
    val fullTitle: String,
    val conditionalShareLabel: String,
    val directCasualties: String,
    val famineAndIndirect: String,
    val climateCooling: String,
    val gdpDrop: String,
    val summaryRu: String,
    val directImpactScore: Float,
    val foodCrisisScore: Float,
    val climateImpactScore: Float,
    val infraCollapseScore: Float
) {
    CONVENTIONAL(
        shortTitle = "Без ЯО",
        fullTitle = "Глобальный конвенциональный конфликт",
        conditionalShareLabel = "Условная доля при эскалации: ~55–65%",
        directCasualties = "Миллионы военных и гражданских",
        famineAndIndirect = "Локальный дефицит, десятки млн беженцев",
        climateCooling = "0 °C (без ядерной зимы)",
        gdpDrop = "−10% … −18% мирового ВВП",
        summaryRu = "Крупный межгосударственный конфликт без применения ядерного оружия. Разрыв морских и энергетических цепочек, глобальная рецессия и кибератаки на инфраструктуру.",
        directImpactScore = 0.25f,
        foodCrisisScore = 0.30f,
        climateImpactScore = 0.05f,
        infraCollapseScore = 0.45f
    ),
    REGIONAL_NUCLEAR(
        shortTitle = "Огранич. ЯО",
        fullTitle = "Ограниченный ядерный обмен (<3% арсенала)",
        conditionalShareLabel = "Условная доля при эскалации: ~25–30%",
        directCasualties = "27–125 млн человек напрямую",
        famineAndIndirect = "До 2 млрд под угрозой голода (2 года)",
        climateCooling = "−1,8 … −2,5 °C (5–16 Тг сажи)",
        gdpDrop = "−30% … −45% мирового ВВП",
        summaryRu = "По модели Xia et al. (Nature Food, 2022), даже региональный обмен несколькими сотнями боеголовок поднимает в стратосферу 5–16 Тг сажи, вызывая многолетний неурожай по всей планете.",
        directImpactScore = 0.55f,
        foodCrisisScore = 0.68f,
        climateImpactScore = 0.52f,
        infraCollapseScore = 0.72f
    ),
    FULL_SCALE(
        shortTitle = "Полная ЯВ",
        fullTitle = "Полномасштабная ядерная война",
        conditionalShareLabel = "Условная доля при эскалации: ~10–15%",
        directCasualties = "360+ млн человек в первые недели",
        famineAndIndirect = "Более 5 млрд человек (Nature Food, 2022)",
        climateCooling = "−7 … −10 °C (~150 Тг сажи)",
        gdpDrop = "Коллапс мировой экономики (>70%)",
        summaryRu = "Стратегический обмен между крупнейшими ядерными державами. По расчётам Rutgers / NCAR (Nature Food, 2022), падение глобального производства калорий превышает 50%, а «ядерная зима» длится до десятилетия.",
        directImpactScore = 0.92f,
        foodCrisisScore = 0.96f,
        climateImpactScore = 0.95f,
        infraCollapseScore = 0.98f
    )
}

@Composable
fun GlobalWarSection() {
    var selectedScenario by remember { mutableStateOf(WarEscalationScenario.REGIONAL_NUCLEAR) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Doomsday Clock 2026 Hero Card
        DoomsdayClockCard()

        // 2. Current Probability Estimates (Metaculus / Forecasting consensus + SIPRI 2026)
        ProbabilityEstimatesCard()

        // 3. Interactive Damage & Escalation Simulator
        EscalationDamageCard(
            selected = selectedScenario,
            onSelect = { selectedScenario = it }
        )

        // 4. Sources & Scientific Neutrality Notice
        WarMethodologyCard()
    }
}

@Composable
private fun DoomsdayClockCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF150B0D), FinalColors.SurfaceCard)
                )
            )
            .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(20.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = FinalColors.CrimsonAccent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "ЧАСЫ СУДНОГО ДНЯ · 2026",
                color = FinalColors.CrimsonAccent,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.6.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(144.dp)
        ) {
            Canvas(modifier = Modifier.size(144.dp)) {
                val stroke = 7.dp.toPx()
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(stroke / 2f, stroke / 2f)

                drawArc(
                    color = Color(0xFF1D202A),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )

                // 85 seconds to midnight on a 10-minute (600s) scale -> 85.8% filled
                drawArc(
                    color = FinalColors.CrimsonAccent,
                    startAngle = -90f,
                    sweepAngle = 310f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "85",
                    color = FinalColors.TextPrimary,
                    fontSize = 42.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Light
                )
                Text(
                    text = "СЕК ДО ПОЛУНОЧИ",
                    color = FinalColors.TextSecondary,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Рекордно близко к полуночи с 1947 года (в 2025 г. — 89 сек). Факторы 2026: истечение СНВ-3 в феврале 2026 г., модернизация арсеналов 9 ядерных держав и региональные конфликты.",
            color = FinalColors.TextSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ProbabilityEstimatesCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FinalColors.SurfaceCard)
            .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "ОЦЕНКА ВЕРОЯТНОСТИ СЕЙЧАС (2026)",
            color = FinalColors.TextSecondary,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.4.sp
        )

        ProbabilityBarRow(
            title = "Боевое применение ЯО (в ближайший год)",
            percentText = "~2–3%",
            fraction = 0.03f,
            caption = "Оценка по среднегодовому риску до 2035 г. (Metaculus)"
        )

        ProbabilityBarRow(
            title = "Хотя бы 1 боевой ядерный взрыв до 2035 г.",
            percentText = "~25,8%",
            fraction = 0.258f,
            caption = "74,2% — консенсус отсутствия взрывов до 2035 г. (Metaculus)"
        )

        ProbabilityBarRow(
            title = "Глобальная война (WWIII) до 2050 г.",
            percentText = "~23%",
            fraction = 0.23f,
            caption = "Консенсус платформ прогнозирования, высокая неопределённость"
        )

        Spacer(modifier = Modifier.height(2.dp))

        // SIPRI 2026 Arsenal snapshot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(FinalColors.SurfaceElevated)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ArsenalMiniStat("12 187", "Боеголовки\n(всего)")
            ArsenalMiniStat("4 012", "Развёрнуто\nв войсках")
            ArsenalMiniStat("~2 150", "На боевом\nдежурстве")
        }
    }
}

@Composable
private fun ProbabilityBarRow(
    title: String,
    percentText: String,
    fraction: Float,
    caption: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = FinalColors.TextPrimary,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = percentText,
                color = FinalColors.CrimsonAccent,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFF1A1D26))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(FinalColors.CrimsonAccent)
            )
        }
        Text(
            text = caption,
            color = FinalColors.TextMuted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun ArsenalMiniStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = FinalColors.TextPrimary,
            fontSize = 15.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = FinalColors.TextMuted,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp
        )
    }
}

@Composable
private fun EscalationDamageCard(
    selected: WarEscalationScenario,
    onSelect: (WarEscalationScenario) -> Unit
) {
    val directAnim by animateFloatAsState(selected.directImpactScore, tween(400), label = "d")
    val foodAnim by animateFloatAsState(selected.foodCrisisScore, tween(400), label = "f")
    val climateAnim by animateFloatAsState(selected.climateImpactScore, tween(400), label = "c")
    val infraAnim by animateFloatAsState(selected.infraCollapseScore, tween(400), label = "i")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FinalColors.SurfaceCard)
            .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "МАСШТАБЫ УЩЕРБА ПО СЦЕНАРИЯМ",
            color = FinalColors.TextSecondary,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.4.sp
        )

        // Scenario Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(FinalColors.ObsidianBg)
                .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            WarEscalationScenario.entries.forEach { scen ->
                val active = scen == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) FinalColors.CrimsonAccent else Color.Transparent)
                        .clickable { onSelect(scen) }
                        .padding(vertical = 9.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = scen.shortTitle,
                        color = if (active) FinalColors.TextPrimary else FinalColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = selected.fullTitle,
                color = FinalColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = selected.conditionalShareLabel,
                color = FinalColors.CrimsonAccent,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = selected.summaryRu,
                color = FinalColors.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }

        // Visual Impact Bars
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(FinalColors.SurfaceElevated)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ImpactMeter("Прямые потери", directAnim)
            ImpactMeter("Продовольственный кризис", foodAnim)
            ImpactMeter("Климатический сдвиг", climateAnim)
            ImpactMeter("Коллапс инфраструктуры", infraAnim)
        }

        // Structured Key Indicators
        WarMetricRow("Прямые потери", selected.directCasualties)
        WarMetricRow("Голод / вторичный эффект", selected.famineAndIndirect)
        WarMetricRow("Климат (сажа)", selected.climateCooling)
        WarMetricRow("Экономический ущерб", selected.gdpDrop)
    }
}

@Composable
private fun ImpactMeter(label: String, value: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = FinalColors.TextSecondary, fontSize = 11.sp)
            Text(
                text = "${(value * 100).toInt()}%",
                color = FinalColors.TextPrimary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(FinalColors.ObsidianBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(value.coerceIn(0.03f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(FinalColors.CrimsonDim, FinalColors.CrimsonAccent)
                        )
                    )
            )
        }
    }
}

@Composable
private fun WarMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = FinalColors.TextMuted,
            fontSize = 11.sp,
            modifier = Modifier.weight(0.42f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            color = FinalColors.TextPrimary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
private fun WarMethodologyCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FinalColors.SurfaceCard)
            .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                text = "ИСТОЧНИКИ И ОГРАНИЧЕНИЯ",
                color = FinalColors.TextSecondary,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.4.sp
            )
        }
        Text(
            text = "Данные опираются на открытые научные и аналитические публикации: Bulletin of the Atomic Scientists (Doomsday Clock, январь 2026), SIPRI Yearbook 2026, рецензируемое исследование Xia, Robock et al. (Nature Food, 2022) и агрегатор прогнозов Metaculus (2026).",
            color = FinalColors.TextSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
        Text(
            text = "Все вероятности отражают экспертные и модельные оценки в условиях высокой неопределённости и не являются прогнозом неизбежных событий.",
            color = FinalColors.TextMuted,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    }
}
