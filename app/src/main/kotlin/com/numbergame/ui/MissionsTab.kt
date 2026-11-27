package com.numbergame.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.numbergame.DAILY_BONUS_RUB
import com.numbergame.GameState
import com.numbergame.GameViewModel
import com.numbergame.group
import com.numbergame.missionDescription
import com.numbergame.missionReward
import com.numbergame.rub

@Composable
fun MissionsTab(s: GameState, vm: GameViewModel) {
    val missions = s.missions
    val bonusReady = missions.slots.all { it.claimed } && !missions.bonusClaimed

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Panel {
            Text("Ежедневные задания", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(
                "Три задания в день: одно за $, два за руб. Награды до 00:00 МСК",
                color = Zinc500,
                fontSize = 12.sp,
            )
            if (missions.streak > 0) {
                Chip("Серия выполненных дней: ${missions.streak}", Amber400, Amber500.copy(alpha = 0.1f))
            }
        }

        missions.slots.forEachIndexed { i, m ->
            val done = m.progress >= m.target
            val reward = missionReward(i)
            Panel(border = if (m.claimed) Emerald500.copy(alpha = 0.4f) else Zinc800) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        missionDescription(m.kind, m.target),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Chip(if (i == 0) "за $" else "за ₽", Zinc400, Zinc800)
                }
                Bar(minOf(1f, m.progress.toFloat() / m.target))
                Text(
                    "${minOf(m.progress, m.target).group()} / ${m.target.group()}",
                    color = Zinc500,
                    fontSize = 12.sp,
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (reward.usd > 0) "+${reward.usd} $" else "+${rub(reward.rub)}",
                        color = Emerald400,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    if (m.claimed) {
                        Text("✓ Получено", color = Emerald400, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    } else {
                        Btn("Забрать", { vm.claimMission(i) }, enabled = done)
                    }
                }
            }
        }

        Panel(
            border = if (bonusReady) Amber500.copy(alpha = 0.5f) else Zinc800,
            background = if (bonusReady) Amber500.copy(alpha = 0.05f) else Zinc900.copy(alpha = 0.4f),
        ) {
            Text("Бонус за все три награды", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(
                "Деталь для гаража BMW M5 F90 + ${rub(DAILY_BONUS_RUB)}. Собери 21 деталь, выполняя задания.",
                color = Zinc500,
                fontSize = 12.sp,
            )
            if (missions.bonusClaimed) {
                Text("✓ Получено", color = Emerald400, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            } else {
                Btn(
                    "Забрать бонус",
                    { vm.claimBonus() },
                    enabled = bonusReady,
                    container = Amber500,
                    content = Zinc950,
                )
            }
        }
    }
}
