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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.numbergame.GameState
import com.numbergame.GameViewModel
import com.numbergame.RARITY_NAMES
import com.numbergame.Upgrade
import com.numbergame.nextSafeUpgrade
import com.numbergame.rub

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopTab(s: GameState, vm: GameViewModel) {
    var promo by remember { mutableStateOf("") }
    var confirmReset by remember { mutableStateOf(false) }
    val safeUpgrade = nextSafeUpgrade(s.safeCapacity)

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Panel {
            Text("Улучшения — премиум-валюта $", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)

            UpgradeRow(
                icon = "⚡",
                tint = Amber400,
                title = "Автокликер",
                description = when {
                    !s.autoClickOwned -> "Автоматическая генерация номеров каждые 5 секунд"
                    s.autoClickOn -> "Автогенерация каждые 5 секунд включена"
                    else -> "Выключен"
                },
            ) {
                if (s.autoClickOwned) {
                    GameSwitch(s.autoClickOn) { vm.toggleAutoClick(it) }
                } else {
                    BuyButton(Upgrade.AutoClick, s.balanceUsd) { vm.buy(it) }
                }
            }

            UpgradeRow(
                icon = "📈",
                tint = Emerald400,
                title = "Автопродажа",
                description = if (s.autoSellOwned) "Выбери редкости — такие номера продаются сразу"
                else "Автоматическая продажа номеров выбранных редкостей",
            ) {
                if (s.autoSellOwned) {
                    GameSwitch(s.autoSellOn) { vm.toggleAutoSell(it) }
                } else {
                    BuyButton(Upgrade.AutoSell, s.balanceUsd) { vm.buy(it) }
                }
            }

            if (s.autoSellOwned) {
                Column(
                    Modifier.fillMaxWidth().inset(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Продавать редкости:", color = Zinc400, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        RARITY_NAMES.forEachIndexed { i, name ->
                            val active = (s.autoMask and (1 shl i)) != 0
                            val shape = RoundedCornerShape(6.dp)
                            Text(
                                name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) RarityText[i] else Zinc500,
                                modifier = Modifier
                                    .clip(shape)
                                    .background(if (active) RarityBg[i] else Color.Transparent)
                                    .border(1.dp, if (active) RarityText[i] else Zinc800, shape)
                                    .clickable { vm.setAutoMask(s.autoMask xor (1 shl i)) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            UpgradeRow(
                icon = "♥",
                tint = Rose400,
                title = "Избранное",
                description = if (s.favoritesOwned) "Метки [FAV]: такие номера не продаются массово"
                else "Помечай номера — они не продадутся с «продать всё»",
            ) {
                if (!s.favoritesOwned) BuyButton(Upgrade.Favorites, s.balanceUsd) { vm.buy(it) }
            }
        }

        Panel {
            Text("🔒 Сейф", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(
                "Номера в сейфе нельзя продать. Ёмкость: ${s.safe.size} / ${s.safeCapacity}. " +
                    "Код хранится локально; забытый код сбрасывается только вместе с прогрессом.",
                color = Zinc500,
                fontSize = 12.sp,
            )
            if (safeUpgrade != null) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Расширить до ${safeUpgrade.capacity} мест", fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Btn(rub(safeUpgrade.cost), { vm.safeUpgrade() }, enabled = s.balanceRub >= safeUpgrade.cost)
                }
            } else {
                Text("Сейф максимального размера", color = Emerald500, fontSize = 12.sp)
            }
        }

        Panel {
            Text("🎫 Промокод", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Field(
                    value = promo,
                    onChange = { promo = it.uppercase() },
                    placeholder = "ВВЕСТИ ПРОМОКОД",
                    modifier = Modifier.weight(1f),
                    mono = true,
                )
                Btn(
                    "Ввести",
                    {
                        vm.promo(promo)
                        promo = ""
                    },
                    enabled = promo.isNotBlank(),
                )
            }
            Text("Код работает без интернета. Один раз до сброса данных.", color = Zinc600, fontSize = 11.sp)
        }

        Panel(border = Rose900.copy(alpha = 0.5f), background = Rose900.copy(alpha = 0.1f)) {
            Text("⚠ Опасная зона", color = Rose300, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(
                "Удалить данные игры? Прогресс, баланс, сейф, промокоды и настройки будут удалены. " +
                    "Это нельзя отменить.",
                color = Zinc500,
                fontSize = 12.sp,
            )
            if (confirmReset) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Btn(
                        "Да, удалить всё",
                        {
                            vm.reset()
                            confirmReset = false
                        },
                        container = Rose700,
                    )
                    Btn("Отмена", { confirmReset = false }, outlined = true, content = Zinc400)
                }
            } else {
                Btn("Сбросить прогресс", { confirmReset = true }, outlined = true, content = Rose300)
            }
        }
    }
}

private fun Modifier.inset(): Modifier = this
    .clip(RoundedCornerShape(8.dp))
    .background(Zinc950.copy(alpha = 0.5f))
    .border(1.dp, Zinc800, RoundedCornerShape(8.dp))
    .padding(12.dp)

@Composable
private fun UpgradeRow(
    icon: String,
    tint: Color,
    title: String,
    description: String,
    action: @Composable () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().inset(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(tint.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center,
        ) { Text(icon, color = tint, fontSize = 16.sp) }
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(description, color = Zinc500, fontSize = 12.sp)
        }
        action()
    }
}

@Composable
private fun GameSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedTrackColor = Emerald600,
            checkedThumbColor = Color.White,
            uncheckedTrackColor = Zinc700,
            uncheckedThumbColor = Zinc300,
            uncheckedBorderColor = Zinc700,
        ),
    )
}

@Composable
private fun BuyButton(upgrade: Upgrade, balanceUsd: Int, onBuy: (Upgrade) -> Unit) {
    Btn(
        "Купить • ${upgrade.price} $",
        { onBuy(upgrade) },
        enabled = balanceUsd >= upgrade.price,
        container = Amber500,
        content = Zinc950,
    )
}
