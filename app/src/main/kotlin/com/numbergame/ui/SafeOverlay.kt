package com.numbergame.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.numbergame.GameState
import com.numbergame.GameViewModel
import com.numbergame.RARITY_NAMES
import com.numbergame.rub

private enum class Step { Setup, Confirm }

/**
 * The safe is drawn as an overlay inside the main window (not a Dialog)
 * so that toasts stay visible above it.
 */
@Composable
fun SafeOverlay(s: GameState, vm: GameViewModel, onClose: () -> Unit) {
    val hasPin = s.safePinHash != null
    var pin by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(Step.Setup) }
    val shape = RoundedCornerShape(16.dp)

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClose() }
            .imePadding()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .clip(shape)
                .background(Zinc950)
                .border(1.dp, Zinc800, shape)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                if (s.safeUnlocked || !hasPin) "🔓 Сейф" else "🔒 Сейф",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "Номера в сейфе нельзя продать. Сейф открывается отдельно; история открытий сохраняется после продажи.",
                color = Zinc500,
                fontSize = 13.sp,
            )

            when {
                !hasPin && step == Step.Setup -> {
                    Text("Придумайте код из 4 цифр:", color = Zinc400, fontSize = 14.sp)
                    PinField(pin) { pin = it }
                    Btn(
                        "Продолжить",
                        { step = Step.Confirm },
                        Modifier.fillMaxWidth(),
                        enabled = pin.length == 4,
                    )
                }
                !hasPin -> {
                    Text("Повторите код:", color = Zinc400, fontSize = 14.sp)
                    PinField(pin2) { pin2 = it }
                    if (pin2.length == 4 && pin != pin2) {
                        Text("Коды не совпали. Придумайте код заново.", color = Rose400, fontSize = 12.sp)
                    }
                    Btn(
                        "Установить код",
                        {
                            vm.safeSetup(pin)
                            pin = ""
                            pin2 = ""
                        },
                        Modifier.fillMaxWidth(),
                        enabled = pin2.length == 4 && pin == pin2,
                    )
                    Btn(
                        "Назад",
                        {
                            step = Step.Setup
                            pin = ""
                            pin2 = ""
                        },
                        Modifier.fillMaxWidth(),
                        outlined = true,
                        content = Zinc500,
                    )
                }
                !s.safeUnlocked -> {
                    Text("Введите код сейфа:", color = Zinc400, fontSize = 14.sp)
                    PinField(pin) { pin = it }
                    Btn(
                        "Открыть сейф",
                        {
                            vm.safeUnlock(pin)
                            pin = ""
                        },
                        Modifier.fillMaxWidth(),
                        enabled = pin.length == 4,
                    )
                }
                else -> {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("${s.safe.size} / ${s.safeCapacity} мест", color = Zinc500, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Btn("🔒 Закрыть сейф", { vm.safeLock() }, outlined = true, content = Zinc400)
                    }
                    if (s.safe.isEmpty()) {
                        Text(
                            "В сейфе пока пусто",
                            color = Zinc500,
                            fontSize = 14.sp,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        )
                    }
                    s.safe.forEach { p ->
                        val rowShape = RoundedCornerShape(8.dp)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .background(Zinc900.copy(alpha = 0.5f))
                                .border(1.dp, Zinc800, rowShape)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            PlateView(p)
                            Column(Modifier.weight(1f)) {
                                Text(RARITY_NAMES[p.rarity], color = RarityText[p.rarity], fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text(p.regionName, color = Zinc500, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(rub(p.price), color = Emerald400, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Btn("Вернуть", { vm.safeReturn(p.id) }, outlined = true, content = Zinc400)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinField(value: String, onChange: (String) -> Unit) {
    Field(
        value = value,
        onChange = { onChange(it.filter(Char::isDigit).take(4)) },
        placeholder = "••••",
        modifier = Modifier.fillMaxWidth(),
        keyboard = KeyboardType.Number,
        center = true,
    )
}
