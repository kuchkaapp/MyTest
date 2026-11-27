package com.numbergame.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.numbergame.COUNTRIES
import com.numbergame.GameState
import com.numbergame.RARITY_NAMES
import com.numbergame.TYPE_NAMES
import com.numbergame.countryLevel
import com.numbergame.group
import com.numbergame.isCountryUnlocked
import com.numbergame.nextGoal
import com.numbergame.plain
import com.numbergame.rub

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollectionTab(s: GameState) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        COUNTRIES.forEach { c ->
            val entry = s.world[c.id]
            val rolls = entry?.rolls ?: 0
            val unlocked = isCountryUnlocked(c.id, s.world)
            val goal = nextGoal(rolls)
            val progress = minOf(1f, rolls.toFloat() / maxOf(1, goal.goal))

            Panel(
                modifier = Modifier.alpha(if (unlocked) 1f else 0.6f),
                border = if (unlocked) Zinc800 else Zinc900,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(c.flag, fontSize = 24.sp)
                    Column(Modifier.weight(1f)) {
                        Text(c.name, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(
                            "Уровень страны ${countryLevel(rolls)} · ×${c.priceMult.plain()} к ценам",
                            color = Zinc500,
                            fontSize = 12.sp,
                        )
                    }
                    if (!unlocked) Chip("🔒 ${c.unlockAt} генераций РФ", Zinc400, Zinc800)
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            "Генераций: ${rolls.toLong().group()}",
                            color = Zinc400,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f),
                        )
                        if (goal.award > 0) Text("🎁 ${rub(goal.award)}", color = Amber400, fontSize = 12.sp)
                    }
                    Bar(if (unlocked) progress else 0f)
                    if (goal.award > 0) {
                        Text(
                            "До награды: ${(goal.goal - rolls).toLong().group()} генераций",
                            color = Zinc600,
                            fontSize = 10.sp,
                        )
                    } else {
                        Text("Все уровни открыты", color = Emerald500, fontSize = 10.sp)
                    }
                }

                Label("РЕДКОСТИ")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    RARITY_NAMES.forEachIndexed { i, name ->
                        val found = ((entry?.rarityMask ?: 0) and (1 shl i)) != 0
                        if (found) Chip("✓ $name", RarityText[i], RarityBg[i]) else Chip(name, Zinc700, Zinc900)
                    }
                }

                if (c.id == 0) {
                    Label("ТИПЫ")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TYPE_NAMES.forEachIndexed { i, name ->
                            val found = ((entry?.typeMask ?: 0) and (1 shl i)) != 0
                            if (found) Chip(name, Zinc200, Zinc700.copy(alpha = 0.6f)) else Chip(name, Zinc700, Zinc900)
                        }
                    }
                }

                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🏆", fontSize = 12.sp)
                    val record = entry?.takeIf { it.recordText != null }
                    Text(
                        if (record != null) "Самый дорогой номер: ${record.recordText} — ${rub(record.recordPrice)}"
                        else "Самый дорогой номер: —",
                        color = Zinc500,
                        fontSize = 12.sp,
                        fontFamily = if (record != null) FontFamily.Monospace else FontFamily.Default,
                    )
                }
            }
        }
    }
}
