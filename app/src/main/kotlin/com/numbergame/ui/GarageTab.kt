package com.numbergame.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.numbergame.CAR_PARTS

@Composable
fun GarageTab(parts: List<Int>) {
    val total = CAR_PARTS.size
    val complete = parts.size == total

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Panel(
            border = if (complete) Emerald500.copy(alpha = 0.5f) else Zinc800,
            background = if (complete) Emerald500.copy(alpha = 0.05f) else Zinc900.copy(alpha = 0.4f),
        ) {
            Text("Гараж • BMW M5 F90", fontWeight = FontWeight.SemiBold)
            Text(
                if (complete) "Машина собрана! Исторический автомобиль твой."
                else "Собери 21 деталь, выполняя три ежедневных задания.",
                color = Zinc500,
                fontSize = 12.sp,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Bar(parts.size.toFloat() / total, Modifier.weight(1f))
                Text("${parts.size} / $total", color = Emerald400, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        CAR_PARTS.indices.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { i ->
                    val owned = i in parts
                    Panel(
                        modifier = Modifier.weight(1f),
                        border = if (owned) Emerald500.copy(alpha = 0.4f) else Zinc800.copy(alpha = 0.7f),
                        background = if (owned) Emerald500.copy(alpha = 0.05f) else Zinc950.copy(alpha = 0.6f),
                        padding = 12.dp,
                    ) {
                        Text(
                            CAR_PARTS[i],
                            color = if (owned) Zinc100 else Zinc500,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            (if (owned) "✓ " else "") + "Деталь ${i + 1} из $total",
                            color = if (owned) Emerald400 else Zinc600,
                            fontSize = 10.sp,
                        )
                    }
                }
                if (row.size < 2) Spacer(Modifier.weight(1f))
            }
        }

        Panel {
            Text(
                "Детали выдаются за бонус всех трёх ежедневных заданий. Промокоды тоже могут дать деталь.",
                color = Zinc500,
                fontSize = 12.sp,
            )
        }
    }
}
