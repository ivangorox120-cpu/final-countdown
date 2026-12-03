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
        shortSummary = "«Мистер П» · Точка отсчёта теорий",
        fullDossier = "Известный многим как «Мистер П». В сетевых обсуждениях и хронологиях конспирологических версий именно с сопоставления его ранних и поздних фотографий (форма ушных раковин, скул, походка и мимика) началась многолетняя дискуссия о возможных двойниках.",
        statusLine = "Семейный статус: Не женат",
        portraitResId = R.drawable.doppel_01
    ),
    FolkloreDossierItem(
        code = "FILE #02",
        name = "Пал Лаич",
        characterTrait = "Прескверный",
        shortSummary = "Он же «Застой» / «Движуха» · Притворяется добрым",
        fullDossier = "В интернет-фольклоре известен под прозвищами «Застой» и «Движуха». Описывается как самый непредсказуемый из приписываемых образов, который на публике успешно поддерживает доброжелательную манеру общения.",
        statusLine = "Семейный статус: Не женат",
        portraitResId = R.drawable.doppel_02
    ),
    FolkloreDossierItem(
        code = "FILE #03",
        name = "Ладим Ладимыч",
        characterTrait = "Присутствует",
        shortSummary = "Правая рука Пал Лаича · Речь ближе к человеческой",
        fullDossier = "Фигурирует в сетевых классификациях как одна из наиболее убедительных копий «Мистера П». Отмечается максимальное сходство интонаций, дикции и манеры речи с оригиналом.",
        statusLine = "Семейный статус: Не женат",
        portraitResId = R.drawable.doppel_03
    ),
    FolkloreDossierItem(
        code = "FILE #04",
        name = "Говорун",
        characterTrait = "Общительный",
        shortSummary = "Почти идеальный голос · Публичные выступления",
        fullDossier = "Один из ключевых типажей классической таблицы двойников 2010-х годов. В сетевых описаниях именно «Говоруну» приписывают участие в длительных публичных выступлениях, пресс-конференциях и крупных мероприятиях благодаря точному воспроизведению тембра голоса.",
        statusLine = "Семейный статус: Не женат",
        portraitResId = R.drawable.doppel_04
    ),
    FolkloreDossierItem(
        code = "FILE #05",
        name = "Путин Prime",
        characterTrait = "Отсутствует",
        shortSummary = "Обитает вне реальности и пространства",
        fullDossier = "Самый мифологизированный образ в интернет-фольклоре: о нём известно меньше всего, ему приписывают существование вне привычной реальности и роль стороннего наблюдателя.",
        statusLine = "Семейный статус: Не женат?",
        portraitResId = R.drawable.doppel_05
    ),
    FolkloreDossierItem(
        code = "FILE #06",
        name = "Удмурт",
        characterTrait = "Специфический",
        shortSummary = "Заметные отличия внешности · Закрытые встречи",
        fullDossier = "Один из самых обсуждаемых типажей таблицы 2010-х годов. Прозвище получил в сети из-за приписываемых отличий в чертах лица и мимике; сторонники конспирологических версий часто ссылаются на него при анализе снимков с коротких региональных и протокольных встреч.",
        statusLine = "Семейный статус: Не женат",
        portraitResId = R.drawable.doppel_06
    ),
    FolkloreDossierItem(
        code = "FILE #07",
        name = "Мистер П",
        characterTrait = "Присутствовал",
        shortSummary = "Последнее появление ~2010 г. · Истоки легенды",
        fullDossier = "Образ «оригинального» раннего периода 2000-х годов. В конспирологических теориях утверждается, что заметные визуальные изменения внешности начались после 2010 года, что и породило массовые сравнения фотографий разных десятилетий.",
        statusLine = "Семейный статус: Больше не женат",
        portraitResId = R.drawable.doppel_07
    ),
    FolkloreDossierItem(
        code = "FILE #08",
        name = "Дядя Володя",
        characterTrait = "Дружелюбный",
        shortSummary = "Почти всегда в тёмных очках · Выезды на природу",
        fullDossier = "Образ, связанный с неформальными поездками и фотосессиями на открытом воздухе. В описаниях выделяется другой манерой речи, частым ношением тёмных очков и более открытым, дружелюбным поведением.",
        statusLine = "Семейный статус: Не женат",
        portraitResId = R.drawable.doppel_08
    ),
    FolkloreDossierItem(
        code = "FILE #09",
        name = "Банкетный",
        characterTrait = "Циничный",
        shortSummary = "Неформальные встречи, банкеты и фото с публикой",
        fullDossier = "Классический типаж из популярной таблицы двойников 2010-х годов. В сети ему приписывают появление на банкетах, неформальных встречах, репортажах с рукопожатиями и близким общением с толпой (включая широко обсуждавшийся в СМИ визит в Дербент в июне 2023 года). Отмечаются форма скул и иная мимика.",
        statusLine = "Семейный статус: Жена ушла (инцидент 6613)",
        portraitResId = R.drawable.doppel_09
    ),
    FolkloreDossierItem(
        code = "FILE #10",
        name = "Бункерный",
        characterTrait = "Скрытный",
        shortSummary = "Видеоконференции, трансляции и закрытый формат",
        fullDossier = "Прозвище закрепилось в медиапространстве с 2020 года на фоне жёстких антиковидных ограничений и длительных карантинных протоколов. В сети ассоциируется с телемостами, предзаписанными обращениями и встречами за длинным столом.",
        statusLine = "Семейный статус: Не женат",
        portraitResId = R.drawable.doppel_10
    )
)

@Composable
fun DoublesArchiveSection() {
    var expandedCode by remember { mutableStateOf<String?>("FILE #01") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Header Card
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
                text = "АРХИВ ДОСЬЕ · 10 ТИПАЖЕЙ",
                color = FinalColors.CrimsonAccent,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.6.sp
            )
            Text(
                text = "Двойники: архив версий и медиаанализ",
                color = FinalColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Систематизация популярных интернет-типажей, публикаций СМИ и официальных комментариев по теме двойников. Нажмите на карточку для подробностей.",
                color = FinalColors.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }

        // 2. 10 Expandable Dossier Cards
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

        // 3. History & Media Analysis Card (Internet Sources)
        InternetInfoBlockCard(
            tag = "ХРОНОЛОГИЯ И ПРОИСХОЖДЕНИЕ",
            title = "Откуда появилась теория о двойниках",
            bullets = listOf(
                "2010-е годы: в сети стала вирусной таблица с шестью типажами («Говорун», «Удмурт», «Банкетный», «Кучма», «Синяк», «Дипломат»), где авторы сравнивали форму ушей, скул и мимику на фото разных лет.",
                "2020–2023 годы: новая волна обсуждений возникла на фоне строгих антиковидных ограничений и контрастных публичных появлений — например, выхода к толпе в Дербенте (Дагестан) в июне 2023 года.",
                "В СМИ и расследованиях (Business Insider, Newsweek, «Холод») отмечалось, что тема регулярно используется как информационный повод и предмет интернет-фольклора."
            )
        )

        // 4. Official Statements & Independent Investigations
        InternetInfoBlockCard(
            tag = "ОФИЦИАЛЬНАЯ ПОЗИЦИЯ И ПРОВЕРКА ФАКТОВ",
            title = "Заявления Кремля и выводы журналистов",
            bullets = listOf(
                "Интервью ТАСС (2020): Владимир Путин подтвердил, что в начале 2000-х годов в целях безопасности ему предлагали использовать двойника, но он отказался от этой идеи.",
                "Дмитрий Песков (Reuters / Forbes, 2023): пресс-секретарь Кремля неоднократно называл слухи о двойниках «абсурдными информационными утками» и заявлял: «У нас только один Путин».",
                "Прямая линия (14.12.2023): отвечая на вопрос своего ИИ-дипфейка, Путин вновь заявил, что двойников у него нет.",
                "Расследование «Проекта» (декабрь 2023): журналисты пришли к выводу, что резкие изменения в соблюдении ковидных ограничений объяснялись предвыборной кампанией. Независимых подтверждённых доказательств существования государственных двойников нет."
            )
        )

        // 5. Real-world Look-alikes & Actors
        InternetInfoBlockCard(
            tag = "ПУБЛИЧНЫЕ ПАРОДИСТЫ И АКТЁРЫ",
            title = "Реальные люди, похожие на Путина",
            bullets = listOf(
                "В открытых публикациях (The Washington Post, Википедия) упоминаются профессиональные актёры-двойники, снимавшиеся в шоу и рекламе: польский двойник Славомир Собала, а также Дмитрий Грачёв, Анатолий Горбунов, Василий Хорохордин и Владимир Белоусов."
            )
        )
    }
}

@Composable
private fun InternetInfoBlockCard(
    tag: String,
    title: String,
    bullets: List<String>
) {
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
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = tag,
                color = FinalColors.CrimsonAccent,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.3.sp
            )
        }
        Text(
            text = title,
            color = FinalColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        bullets.forEach { bullet ->
            Text(
                text = "• $bullet",
                color = FinalColors.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}
