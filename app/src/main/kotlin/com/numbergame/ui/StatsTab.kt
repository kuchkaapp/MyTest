package com.numbergame.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.numbergame.RARITY_NAMES
import com.numbergame.Stats
import com.numbergame.TYPE_NAMES
import com.numbergame.group
import com.numbergame.rub
import com.numbergame.usd

@Composable
fun StatsTab(stats: Stats) {
    val tiles = listOf(
        "Всего генераций" to stats.totalRolls.toLong().group(),
        "Иностранных номеров" to stats.foreignRolls.toLong().group(),
        "Продано номеров" to stats.totalSold.toLong().group(),
        "Заработано всего" to rub(stats.rublesEarned),
        "Заработано $" to usd(stats.usdEarned),
        "Дней в игре" to stats.daysPlayed.size.toString(),
    )
    val maxRarity = maxOf(1, stats.byRarity.max())

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        tiles.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (label, value) ->
                    Panel(modifier = Modifier.weight(1f), padding = 14.dp) {
                        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(label, color = Zinc500, fontSize = 11.sp)
                    }
                }
            }
        }

        Panel {
            Text("Выпавшие редкости", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            RARITY_NAMES.forEachIndexed { i, name ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(name, color = RarityText[i], fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.width(96.dp))
                    Bar(stats.byRarity[i].toFloat() / maxRarity, Modifier.weight(1f), RarityText[i], 10.dp)
                    Text(
                        stats.byRarity[i].toLong().group(),
                        color = Zinc400,
                        fontSize = 12.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(56.dp),
                    )
                }
            }
        }

        Panel {
            Text("Типы номеров", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            TYPE_NAMES.forEachIndexed { i, name ->
                Row(Modifier.fillMaxWidth()) {
                    Text(name, color = Zinc300, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Text(stats.byType[i].toLong().group(), color = Zinc400, fontSize = 12.sp)
                }
            }
            Panel(border = Amber500.copy(alpha = 0.3f), background = Amber500.copy(alpha = 0.05f), padding = 12.dp) {
                Text("🏆 Самый дорогой номер", color = Amber300, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (stats.bestText != null) "${stats.bestText} — ${rub(stats.bestPrice)}" else "—",
                    color = Zinc400,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}
