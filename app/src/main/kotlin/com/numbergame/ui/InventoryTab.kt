package com.numbergame.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.numbergame.BONUS_LABELS
import com.numbergame.GameState
import com.numbergame.GameViewModel
import com.numbergame.Plate
import com.numbergame.RARITY_NAMES
import com.numbergame.TYPE_NAMES
import com.numbergame.rub

private const val MAX_SHOWN = 120

@Composable
fun InventoryTab(s: GameState, vm: GameViewModel) {
    var selected by remember { mutableStateOf(setOf<String>()) }
    var rarityFilter by remember { mutableIntStateOf(-1) }
    var query by remember { mutableStateOf("") }

    val filtered = remember(s.inventory, rarityFilter, query) {
        val q = query.trim().lowercase()
        s.inventory
            .filter { rarityFilter == -1 || it.rarity == rarityFilter }
            .filter {
                q.isEmpty() || it.text.lowercase().contains(q) ||
                    it.regionName.lowercase().contains(q) || it.region.lowercase().contains(q)
            }
            .sortedByDescending { it.ts }
    }
    val totalValue = s.inventory.sumOf { it.price }
    val selectedPayout = Math.round(
        filtered.filter { it.id in selected }.sumOf { if (it.fav) 0.0 else it.price / 2.0 },
    )

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Panel {
                Text(
                    "Номеров: ${s.inventory.size} · Стоимость коллекции: ${rub(totalValue)}",
                    color = Zinc400,
                    fontSize = 14.sp,
                )
                Btn(
                    text = "Продать всё (50%)",
                    onClick = {
                        vm.sellAll()
                        selected = emptySet()
                    },
                    enabled = s.inventory.isNotEmpty(),
                    outlined = true,
                    content = Zinc300,
                )
                Field(query, { query = it }, "Поиск: номер, регион…", Modifier.fillMaxWidth())
                Picker(
                    label = if (rarityFilter == -1) "Все редкости" else RARITY_NAMES[rarityFilter],
                    options = listOf(-1 to "Все редкости") + RARITY_NAMES.mapIndexed { i, n -> i to n },
                    onPick = { rarityFilter = it },
                )
                if (selected.isNotEmpty()) {
                    Btn(
                        text = "Продать выбранные (${selected.size}) — ${rub(selectedPayout)}",
                        onClick = {
                            vm.sell(selected)
                            selected = emptySet()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    "Обычная продажа выплачивает 50% стоимости номера. Избранное и сейф исключены.",
                    color = Zinc600,
                    fontSize = 11.sp,
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Panel {
                    Text(
                        if (s.inventory.isEmpty()) "Инвентарь пуст — сгенерируй номер во вкладке «Игра»"
                        else "Ничего не найдено по фильтрам",
                        color = Zinc500,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    )
                }
            }
        } else {
            items(filtered.take(MAX_SHOWN), key = { it.id }) { plate ->
                PlateCard(
                    plate = plate,
                    selected = plate.id in selected,
                    favoritesOwned = s.favoritesOwned,
                    safeUnlocked = s.safeUnlocked,
                    onToggle = {
                        selected = if (plate.id in selected) selected - plate.id else selected + plate.id
                    },
                    vm = vm,
                )
            }
        }

        if (filtered.size > MAX_SHOWN) {
            item {
                Text(
                    "Показаны первые $MAX_SHOWN из ${filtered.size} — продай часть номеров",
                    color = Zinc600,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlateCard(
    plate: Plate,
    selected: Boolean,
    favoritesOwned: Boolean,
    safeUnlocked: Boolean,
    onToggle: () -> Unit,
    vm: GameViewModel,
) {
    Panel(
        border = when {
            selected -> Emerald500.copy(alpha = 0.6f)
            plate.fav -> Amber500.copy(alpha = 0.4f)
            else -> Zinc800
        },
        background = if (selected) Emerald500.copy(alpha = 0.05f) else Zinc900.copy(alpha = 0.4f),
        padding = 12.dp,
    ) {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PlateView(plate)
            val shape = RoundedCornerShape(4.dp)
            Box(
                Modifier
                    .size(20.dp)
                    .clip(shape)
                    .background(if (selected) Emerald500 else Color.Transparent)
                    .border(1.dp, if (selected) Emerald500 else Zinc700, shape),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) Text("✓", color = Color.White, fontSize = 13.sp)
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Chip(RARITY_NAMES[plate.rarity], RarityText[plate.rarity], RarityBg[plate.rarity])
            val (typeFg, typeBg) = TypeBadgeColors[plate.type]
            Chip(TYPE_NAMES[plate.type], typeFg, typeBg)
            if (plate.fav) Chip("★ FAV", Amber400, Amber500.copy(alpha = 0.15f))
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                plate.regionName,
                color = Zinc500,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(rub(plate.price), color = Emerald400, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        if (plate.bonusTags.isNotEmpty()) {
            Text(
                plate.bonusTags.joinToString(" · ") { BONUS_LABELS[it] ?: it },
                color = Zinc600,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (favoritesOwned) {
                IconAction(
                    text = if (plate.fav) "♥" else "♡",
                    color = if (plate.fav) Amber400 else Zinc500,
                    onClick = { vm.toggleFav(plate.id) },
                    modifier = Modifier.weight(1f),
                )
            }
            IconAction("🔒", Zinc500, { vm.safeMove(plate.id) }, Modifier.weight(1f), enabled = safeUnlocked)
            IconAction("🗑", Zinc500, { vm.delete(plate.id) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun IconAction(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(contentColor = color, disabledContentColor = Zinc700),
        contentPadding = PaddingValues(0.dp),
    ) { Text(text, fontSize = 16.sp) }
}
