package com.finalcountdown.app.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finalcountdown.app.model.ActuarialForecast
import com.finalcountdown.app.model.ForecastScenario
import com.finalcountdown.app.ui.theme.FinalColors
import java.util.Locale
import kotlin.math.ceil

@Composable
fun RemainingUncertaintyBar(
    forecast: ActuarialForecast,
    selectedScenario: ForecastScenario,
    modifier: Modifier = Modifier
) {
    val maxScale = (forecast.p90RemainingYears * 1.15).coerceAtLeast(10.0)
    val p10Frac = (forecast.p10RemainingYears / maxScale).toFloat().coerceIn(0f, 1f)
    val p25Frac = (forecast.p25RemainingYears / maxScale).toFloat().coerceIn(0f, 1f)
    val p50Frac = (forecast.p50RemainingYears / maxScale).toFloat().coerceIn(0f, 1f)
    val p75Frac = (forecast.p75RemainingYears / maxScale).toFloat().coerceIn(0f, 1f)
    val p90Frac = (forecast.p90RemainingYears / maxScale).toFloat().coerceIn(0f, 1f)

    val activeTargetFrac by animateFloatAsState(
        targetValue = (forecast.remainingYearsFor(selectedScenario) / maxScale).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "activeScenarioMarker"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FinalColors.SurfaceCard)
            .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ШКАЛА НЕОПРЕДЕЛЁННОСТИ",
                color = FinalColors.TextSecondary,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.4.sp
            )
            Text(
                text = String.format(Locale.US, "e(x) = %.1f лет", forecast.conditionalRemainingMeanYears),
                color = FinalColors.TextPrimary,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        ) {
            val cy = size.height / 2f
            val barH = 8.dp.toPx()

            // Base track
            drawRoundRect(
                color = Color(0xFF1A1D26),
                topLeft = Offset(0f, cy - barH / 2f),
                size = Size(size.width, barH)
            )

            // P10..P90 80% outer range
            val x10 = size.width * p10Frac
            val x90 = size.width * p90Frac
            drawRect(
                color = Color(0xFF2B2E3A),
                topLeft = Offset(x10, cy - barH / 2f),
                size = Size((x90 - x10).coerceAtLeast(2f), barH)
            )

            // P25..P75 50% Interquartile range (IQR)
            val x25 = size.width * p25Frac
            val x75 = size.width * p75Frac
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        FinalColors.CrimsonDim,
                        FinalColors.CrimsonAccent,
                        FinalColors.CrimsonDim
                    ),
                    startX = x25,
                    endX = x75
                ),
                topLeft = Offset(x25, cy - barH / 2f),
                size = Size((x75 - x25).coerceAtLeast(2f), barH)
            )

            // Median tick
            val x50 = size.width * p50Frac
            drawLine(
                color = FinalColors.TextPrimary.copy(alpha = 0.6f),
                start = Offset(x50, cy - 11.dp.toPx()),
                end = Offset(x50, cy + 11.dp.toPx()),
                strokeWidth = 1.5.dp.toPx()
            )

            // Active scenario glowing indicator
            val activeX = size.width * activeTargetFrac
            drawCircle(
                color = FinalColors.CrimsonAccent.copy(alpha = 0.28f),
                radius = 12.dp.toPx(),
                center = Offset(activeX, cy)
            )
            drawCircle(
                color = FinalColors.TextPrimary,
                radius = 5.dp.toPx(),
                center = Offset(activeX, cy)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            QuantileMiniStat(
                label = "P25 (Пессим.)",
                value = String.format(Locale.US, "+%.1f л.", forecast.p25RemainingYears),
                highlighted = selectedScenario == ForecastScenario.PESSIMISTIC
            )
            QuantileMiniStat(
                label = "P50 (Медиана)",
                value = String.format(Locale.US, "+%.1f л.", forecast.p50RemainingYears),
                highlighted = selectedScenario == ForecastScenario.CENTRAL
            )
            QuantileMiniStat(
                label = "P75 (Оптим.)",
                value = String.format(Locale.US, "+%.1f л.", forecast.p75RemainingYears),
                highlighted = selectedScenario == ForecastScenario.OPTIMISTIC
            )
        }
    }
}

@Composable
private fun QuantileMiniStat(label: String, value: String, highlighted: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = if (highlighted) FinalColors.CrimsonAccent else FinalColors.TextMuted,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = if (highlighted) FinalColors.TextPrimary else FinalColors.TextSecondary,
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun SurvivalProbabilityChartCard(
    forecast: ActuarialForecast,
    selectedScenario: ForecastScenario,
    inspectedAge: Double,
    inspectedProbability: Double,
    onInspectAgeChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val curve = forecast.survivalCurve
    val minAge = curve.firstOrNull()?.ageYears ?: forecast.currentAge.decimalYears
    val maxAge = 105.0
    val sliderMin = ceil(minAge).coerceAtMost(100.0).toFloat()
    val sliderMax = 100f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FinalColors.SurfaceCard)
            .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "КРИВАЯ ДОЖИТИЯ S(x)",
                color = FinalColors.TextSecondary,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.4.sp
            )
            Text(
                text = String.format(Locale.US, "Риск/год: %.2f%%", forecast.annualMortalityHazardPercent),
                color = FinalColors.TextMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Readout for inspected target age
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(FinalColors.SurfaceElevated)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Вероятность дожить до ${inspectedAge.toInt()} лет",
                    color = FinalColors.TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "Через +%.1f лет от текущего возраста",
                        (inspectedAge - forecast.currentAge.decimalYears).coerceAtLeast(0.0)
                    ),
                    color = FinalColors.TextMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = String.format(Locale.US, "%.1f%%", inspectedProbability * 100.0),
                color = FinalColors.CrimsonAccent,
                fontSize = 22.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Canvas survival plot
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                if (curve.size < 2) return@Canvas

                val padLeft = 8.dp.toPx()
                val padRight = 8.dp.toPx()
                val padTop = 10.dp.toPx()
                val padBottom = 16.dp.toPx()
                val plotW = size.width - padLeft - padRight
                val plotH = size.height - padTop - padBottom

                fun xForAge(a: Double): Float {
                    val norm = ((a - minAge) / (maxAge - minAge).coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                    return padLeft + norm * plotW
                }

                fun yForProb(p: Double): Float {
                    return padTop + (1f - p.toFloat().coerceIn(0f, 1f)) * plotH
                }

                // Horizontal grid lines (25%, 50%, 75%)
                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f)
                listOf(0.25, 0.50, 0.75, 1.0).forEach { level ->
                    val y = yForProb(level)
                    drawLine(
                        color = FinalColors.BorderHairline.copy(alpha = 0.7f),
                        start = Offset(padLeft, y),
                        end = Offset(padLeft + plotW, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = if (level == 1.0) null else dash
                    )
                }

                // Shaded IQR band (P25..P75)
                val xP25 = xForAge(forecast.currentAge.decimalYears + forecast.p25RemainingYears)
                val xP75 = xForAge(forecast.currentAge.decimalYears + forecast.p75RemainingYears)
                drawRect(
                    color = FinalColors.CrimsonAccent.copy(alpha = 0.08f),
                    topLeft = Offset(xP25, padTop),
                    size = Size((xP75 - xP25).coerceAtLeast(1f), plotH)
                )

                // Area gradient under curve
                val areaPath = Path().apply {
                    moveTo(xForAge(curve.first().ageYears), yForProb(0.0))
                    curve.forEach { pt ->
                        if (pt.ageYears <= maxAge) {
                            lineTo(xForAge(pt.ageYears), yForProb(pt.probability))
                        }
                    }
                    lineTo(xForAge(curve.last().ageYears.coerceAtMost(maxAge)), yForProb(0.0))
                    close()
                }
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            FinalColors.CrimsonAccent.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        startY = padTop,
                        endY = padTop + plotH
                    )
                )

                // Main curve path
                val linePath = Path().apply {
                    curve.forEachIndexed { index, pt ->
                        if (pt.ageYears <= maxAge) {
                            val x = xForAge(pt.ageYears)
                            val y = yForProb(pt.probability)
                            if (index == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                }
                drawPath(
                    path = linePath,
                    color = FinalColors.CrimsonAccent,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )

                // Active scenario point
                val scenAge = forecast.targetAgeFor(selectedScenario)
                val scenX = xForAge(scenAge)
                val scenY = yForProb(selectedScenario.survivalThreshold)
                drawLine(
                    color = FinalColors.TextPrimary.copy(alpha = 0.35f),
                    start = Offset(scenX, padTop),
                    end = Offset(scenX, padTop + plotH),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dash
                )
                drawCircle(
                    color = FinalColors.TextPrimary,
                    radius = 4.dp.toPx(),
                    center = Offset(scenX, scenY)
                )

                // Inspected age interactive crosshair
                val insX = xForAge(inspectedAge)
                val insY = yForProb(inspectedProbability)
                drawLine(
                    color = FinalColors.CrimsonAccent.copy(alpha = 0.7f),
                    start = Offset(insX, padTop),
                    end = Offset(insX, padTop + plotH),
                    strokeWidth = 1.2.dp.toPx()
                )
                drawCircle(
                    color = FinalColors.CrimsonAccent.copy(alpha = 0.3f),
                    radius = 9.dp.toPx(),
                    center = Offset(insX, insY)
                )
                drawCircle(
                    color = FinalColors.CrimsonAccent,
                    radius = 4.5.dp.toPx(),
                    center = Offset(insX, insY)
                )
            }
        }

        // Axis labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${minAge.toInt()} л.",
                color = FinalColors.TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "IQR [P25–P75]",
                color = FinalColors.CrimsonAccent.copy(alpha = 0.8f),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "${maxAge.toInt()} л.",
                color = FinalColors.TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Slider to inspect any target age
        if (sliderMin < sliderMax) {
            Slider(
                value = inspectedAge.toFloat().coerceIn(sliderMin, sliderMax),
                onValueChange = { onInspectAgeChange(it.toDouble()) },
                valueRange = sliderMin..sliderMax,
                colors = SliderDefaults.colors(
                    thumbColor = FinalColors.CrimsonAccent,
                    activeTrackColor = FinalColors.CrimsonAccent,
                    inactiveTrackColor = FinalColors.BorderHairline
                )
            )
        }

        // Quick milestone chips
        val milestones = listOf(
            ceil(minAge).toInt() + 5,
            80,
            85,
            90,
            95
        ).filter { it > minAge.toInt() && it <= 100 }.distinct().take(4)

        if (milestones.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                milestones.forEach { ageMark ->
                    val selected = inspectedAge.toInt() == ageMark
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) FinalColors.CrimsonGlow else FinalColors.SurfaceElevated)
                            .border(
                                1.dp,
                                if (selected) FinalColors.CrimsonAccent else FinalColors.BorderHairline,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { onInspectAgeChange(ageMark.toDouble()) }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$ageMark лет",
                            color = if (selected) FinalColors.TextPrimary else FinalColors.TextSecondary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
