package com.numbergame.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.numbergame.BONUS_LABELS
import com.numbergame.COUNTRIES
import com.numbergame.GameState
import com.numbergame.GameViewModel
import com.numbergame.RARITY_CHANCE
import com.numbergame.RARITY_NAMES
import com.numbergame.Session
import com.numbergame.TYPE_CHANCE
import com.numbergame.TYPE_NAMES
import com.numbergame.generationCost
import com.numbergame.group
import com.numbergame.isCountryUnlocked
import com.numbergame.countryLevel
import com.numbergame.nextGoal
import com.numbergame.percent
import com.numbergame.plain
import com.numbergame.rub

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayTab(s: GameState, session: Session, vm: GameViewModel) {
    val cost = generationCost(s.stats.totalRolls)
    val affordable = s.balanceRub >= cost
    val current = COUNTRIES[s.currentCountry]
    val entry = s.world[current.id]
    val goal = nextGoal(entry?.rolls ?: 0)
    val last = session.lastPlate

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Panel {
            Label("СТРАНА — «7 СТРАН • 5 ТИПОВ НОМЕРОВ»")
            COUNTRIES.chunked(4).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { c ->
                        val unlocked = isCountryUnlocked(c.id, s.world)
                        val selected = c.id == s.currentCountry
                        val shape = RoundedCornerShape(8.dp)
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(shape)
                                .background(if (selected) Emerald500.copy(alpha = 0.1f) else Zinc900)
                                .border(1.dp, if (selected) Emerald500.copy(alpha = 0.6f) else Zinc800, shape)
                                .clickable(enabled = unlocked) { vm.selectCountry(c.id) }
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(c.flag, fontSize = 18.sp)
                            Text(
                                c.name,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (unlocked) Zinc300 else Zinc400,
                                maxLines = 1,
                            )
                            Text(
                                if (unlocked) "ур. ${countryLevel(s.world[c.id]?.rolls ?: 0)}" else "🚫",
                                fontSize = 9.sp,
                                color = Zinc500,
                            )
                        }
                    }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }

            Label("РЕГИОН")
            val regionLabel = current.regions.firstOrNull { it.code == s.regionFilter }
                ?.let { "${it.code} — ${it.name}" } ?: "Все"
            Picker(
                label = regionLabel,
                options = listOf("" to "Все") + current.regions.map { it.code to "${it.code} — ${it.name}" },
                onPick = { vm.selectRegion(it) },
                highlighted = s.regionFilter.isNotEmpty(),
            )
            if (s.regionFilter.isNotEmpty()) {
                Text("Номера будут выпускаться только этого региона", color = Emerald400, fontSize = 11.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val info = Zinc500
                Text("Генераций: ${(entry?.rolls ?: 0).toLong().group()}", color = info, fontSize = 12.sp)
                Text(
                    "Рекорд: " + (entry?.takeIf { it.recordText != null }?.let { "${it.recordText} — ${rub(it.recordPrice)}" } ?: "—"),
                    color = info,
                    fontSize = 12.sp,
                )
                Text("Множитель цен: ×${current.priceMult.plain()}", color = info, fontSize = 12.sp)
                if (goal.award > 0) {
                    Text("Награда за ${goal.goal} генераций: ${rub(goal.award)}", color = info, fontSize = 12.sp)
                }
            }
        }

        Panel(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().heightIn(min = 80.dp), contentAlignment = Alignment.Center) {
                if (last != null) {
                    PlateView(last, large = true)
                } else {
                    Text(
                        "Нажми «Сгенерировать» и узнай стоимость номера",
                        color = Zinc500,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (last != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Chip(RARITY_NAMES[last.rarity], RarityText[last.rarity], RarityBg[last.rarity])
                    val (typeFg, typeBg) = TypeBadgeColors[last.type]
                    Chip(TYPE_NAMES[last.type], typeFg, typeBg)
                    Chip(last.regionName, Zinc300, Zinc800)
                }
                Text(rub(last.price), color = Emerald400, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                if (last.bonusTags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        last.bonusTags.forEach { Pill(BONUS_LABELS[it] ?: it) }
                    }
                }
            }

            session.autoSold?.let {
                val shape = RoundedCornerShape(8.dp)
                Text(
                    "Автопродажа: ${it.plate.text} ${it.plate.region} — +${rub(it.payout)}",
                    color = Amber300,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(shape)
                        .background(Amber500.copy(alpha = 0.1f))
                        .border(1.dp, Amber500.copy(alpha = 0.3f), shape)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }

            Btn(
                text = if (affordable) "Сгенерировать номер — ${rub(cost)}" else "Не хватает ${rub(cost - s.balanceRub)}",
                onClick = { vm.generate() },
                enabled = affordable,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            )
            if (s.autoClickOn) {
                Text("⚡ Автокликер активен — номер каждые 5 секунд", color = Emerald400, fontSize = 12.sp)
            }
        }

        Panel {
            Label("ТИПЫ НОМЕРОВ — РОССИЯ")
            val swatch = listOf(Zinc200, Yellow400, PlateBlue, Zinc900, Rose500)
            TYPE_NAMES.forEachIndexed { i, name ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(swatch[i])
                            .then(if (i == 3) Modifier.border(1.dp, Zinc600, RoundedCornerShape(2.dp)) else Modifier),
                    )
                    Text(name, fontSize = 12.sp, modifier = Modifier.weight(1f).padding(start = 8.dp))
                    Text(if (i == 0) "остаток" else TYPE_CHANCE[i].percent(), fontSize = 12.sp, color = Zinc400)
                }
            }
            Label("РЕДКОСТИ")
            RARITY_NAMES.forEachIndexed { i, name ->
                Row(Modifier.fillMaxWidth()) {
                    Text(name, fontSize = 12.sp, color = RarityText[i], modifier = Modifier.weight(1f))
                    Text(RARITY_CHANCE[i].percent(), fontSize = 12.sp, color = Zinc400)
                }
            }
            Text("Комиссия продажи: 50% стоимости", color = Zinc600, fontSize = 10.sp)
        }

        Panel {
            Label("ПОСЛЕДНИЕ НОМЕРА")
            if (session.history.isEmpty()) {
                Text(
                    "Пока пусто",
                    color = Zinc600,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                )
            }
            session.history.forEach { p ->
                val shape = RoundedCornerShape(8.dp)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(Zinc950.copy(alpha = 0.5f))
                        .border(1.dp, Zinc800.copy(alpha = 0.8f), shape)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PlateView(p)
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            RARITY_NAMES[p.rarity],
                            color = RarityText[p.rarity],
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        Text(rub(p.price), color = Emerald400, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
