package com.finalcountdown.app.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finalcountdown.app.R
import com.finalcountdown.app.ui.theme.FinalColors

data class FolkloreDossierItem(
    val code: String,
    val name: String,
    val characterTrait: String,
    val shortSummary: String,
    val fullDossier: String,
    val statusLine: String,
    @DrawableRes val portraitResId: Int
)

private val folkloreDossiers: List<FolkloreDossierItem> = listOf(
    FolkloreDossierItem(
        code = "FILE #01",
        name = "В. В.",
        characterTrait = "Многоликий",
        shortSummary = "«Мистер П» · С него начались легенды",
        fullDossier = "Известный многим как некий «Мистер П». По сюжету роликов был хорошим и вежливым мальчиком, каждое утро делал зарядку, но однажды связался с двойниками и покатился.",
        statusLine = "Семейный статус (по ролику): Не женат",
        portraitResId = R.drawable.doppel_01
    ),
    FolkloreDossierItem(
        code = "FILE #02",
        name = "Пал Лаич",
        characterTrait = "Прескверный",
        shortSummary = "Он же «Застой» / «Движуха» · Притворяется добрым",
        fullDossier = "В интернет-фольклоре известен под прозвищами «Застой» и «Движуха». По описанию в ролике успешно притворяется добрым, что ему и удаётся.",
        statusLine = "Семейный статус (по ролику): Не женат",
        portraitResId = R.drawable.doppel_02
    ),
    FolkloreDossierItem(
        code = "FILE #03",
        name = "Ладим Ладимыч",
        characterTrait = "Присутствует",
        shortSummary = "Правая рука Пал Лаича · Речь ближе к человеческой",
        fullDossier = "Описывается в ролике как правая рука Пал Лаича и одна из наиболее убедительных копий «Мистера П», обладающая речью, наиболее схожей с человеческой.",
        statusLine = "Семейный статус (по ролику): Не женат",
        portraitResId = R.drawable.doppel_03
    ),
    FolkloreDossierItem(
        code = "FILE #04",
        name = "Говорун",
        characterTrait = "Общительный",
        shortSummary = "Почти идеальный голос · Важные мероприятия",
        fullDossier = "По легенде из ролика владеет почти идеальным голосом «Мистера П» и чаще всего появляется на важных мероприятиях. Имеет незначительные искажения внешности и не любит, когда его речь прерывают.",
        statusLine = "Семейный статус (по ролику): Не женат",
        portraitResId = R.drawable.doppel_04
    ),
    FolkloreDossierItem(
        code = "FILE #05",
        name = "Путин Prime",
        characterTrait = "Отсутствует",
        shortSummary = "Обитает вне реальности и пространства",
        fullDossier = "Самая загадочная фигура в серии роликов: об этой версии «Мистера П» известно меньше всего. По лору обитает вне реальности и пространства, любит наблюдать, человечность отсутствует.",
        statusLine = "Семейный статус (по ролику): Не женат?",
        portraitResId = R.drawable.doppel_05
    ),
    FolkloreDossierItem(
        code = "FILE #06",
        name = "Удмурт",
        characterTrait = "Специфический",
        shortSummary = "Заметные отличия · Закрытые встречи",
        fullDossier = "По описанию в ролике имеет значительные отличия от внешности «Мистера П», необычную мимику и поведение. Обычно появляется на встречах, где шанс выдать себя минимален; прозвище получил из-за типа лица.",
        statusLine = "Семейный статус (по ролику): Не женат",
        portraitResId = R.drawable.doppel_06
    ),
    FolkloreDossierItem(
        code = "FILE #07",
        name = "Мистер П",
        characterTrait = "Присутствовал",
        shortSummary = "Последнее появление ~2010 г. · Истоки легенды",
        fullDossier = "Персонаж, с которого по сюжету роликов всё и началось. Последнее упоминаемое появление относится примерно к 2010 году, а причина исчезновения в ролике остаётся неизвестной.",
        statusLine = "Семейный статус (по ролику): Больше не женат",
        portraitResId = R.drawable.doppel_07
    ),
    FolkloreDossierItem(
        code = "FILE #08",
        name = "Дядя Володя",
        characterTrait = "Дружелюбный",
        shortSummary = "Почти всегда в тёмных очках · Недолюбливает Пал Лаича",
        fullDossier = "В серии роликов представлен как наиболее добродушный персонаж. Отличия от «Мистера П»: манера речи и другой цвет глаз; почти постоянно носит тёмные очки и недолюбливает Пал Лаича.",
        statusLine = "Семейный статус (по ролику): Не женат",
        portraitResId = R.drawable.doppel_08
    ),
    FolkloreDossierItem(
        code = "FILE #09",
        name = "Банкетный",
        characterTrait = "Циничный",
        shortSummary = "Неформальные встречи и банкеты · Инцидент 6613",
        fullDossier = "По ролику появляется на неформальных мероприятиях, встречах и банкетах. Отличается формой скул, отсутствием родимых пятен и иной мимикой; по сюжету склонен к резким перепадам настроения.",
        statusLine = "Семейный статус (по ролику): Жена ушла (инцидент 6613)",
        portraitResId = R.drawable.doppel_09
    ),
    FolkloreDossierItem(
        code = "FILE #10",
        name = "Бункерный",
        characterTrait = "Скрытный",
        shortSummary = "Почти не появляется вживую · Только трансляции",
        fullDossier = "По сюжету ролика почти никогда не встречается вживую — появляется лишь на трансляциях и записях, а очевидцы якобы отказывались давать точное описание его внешности.",
        statusLine = "Семейный статус (по ролику): Не женат",
        portraitResId = R.drawable.doppel_10
    )
)

@Composable
fun DoublesArchiveSection() {
    var expandedCode by remember { mutableStateOf<String?>("FILE #01") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Header & Fact-check Attribution Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF140D0F), FinalColors.SurfaceCard)
                    )
                )
                .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "АРХИВ ДОСЬЕ · 10 ПЕРСОНАЖЕЙ",
                color = FinalColors.CrimsonAccent,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.6.sp
            )
            Text(
                text = "Легенды и досье о двойниках",
                color = FinalColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Сатирические досье по мотивам загруженных роликов. Нажмите на любую карточку, чтобы раскрыть полное описание.",
                color = FinalColors.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(FinalColors.SurfaceElevated)
                    .border(1.dp, FinalColors.BorderHairline, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = FinalColors.CrimsonAccent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Фактчек: официальные представители Кремля неоднократно отрицали существование двойников. Данный раздел носит исключительно развлекательно-фольклорный характер.",
                    color = FinalColors.TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        // 10 Expandable Dossier Cards
        folkloreDossiers.forEach { item ->
            val isExpanded = expandedCode == item.code
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(FinalColors.SurfaceCard)
                    .border(
                        width = if (isExpanded) 1.5.dp else 1.dp,
                        color = if (isExpanded) FinalColors.CrimsonAccent else FinalColors.BorderHairline,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable {
                        expandedCode = if (isExpanded) null else item.code
                    }
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = item.portraitResId),
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(74.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                1.dp,
                                if (isExpanded) FinalColors.CrimsonAccent else FinalColors.BorderHairline,
                                RoundedCornerShape(12.dp)
                            )
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = item.code,
                            color = FinalColors.CrimsonAccent,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = item.name,
                            color = FinalColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(FinalColors.CrimsonGlow)
                                .border(1.dp, FinalColors.CrimsonDim, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "ХАРАКТЕР: ${item.characterTrait.uppercase()}",
                                color = FinalColors.TextPrimary,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Text(
                            text = item.shortSummary,
                            color = FinalColors.TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(FinalColors.SurfaceElevated)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.fullDossier,
                            color = FinalColors.TextPrimary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                        Text(
                            text = item.statusLine,
                            color = FinalColors.CrimsonAccent,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
