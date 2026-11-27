package com.numbergame.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    border: Color = Zinc800,
    background: Color = Zinc900.copy(alpha = 0.4f),
    padding: Dp = 16.dp,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, border, shape)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = horizontalAlignment,
        content = content,
    )
}

@Composable
fun Chip(text: String, color: Color, background: Color, modifier: Modifier = Modifier) {
    Text(
        text,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

/** Emerald outlined pill used for plate bonus tags. */
@Composable
fun Pill(text: String) {
    val shape = CircleShape
    Text(
        text,
        color = Emerald300,
        fontSize = 11.sp,
        modifier = Modifier
            .clip(shape)
            .background(Emerald500.copy(alpha = 0.1f))
            .border(1.dp, Emerald500.copy(alpha = 0.3f), shape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

@Composable
fun Label(text: String) {
    Text(text, color = Zinc500, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.8.sp)
}

@Composable
fun Bar(fraction: Float, modifier: Modifier = Modifier, color: Color = Emerald500, height: Dp = 8.dp) {
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(Zinc800)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().background(color))
    }
}

@Composable
fun Btn(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    container: Color = Emerald600,
    content: Color = Color.White,
    outlined: Boolean = false,
) {
    val shape = RoundedCornerShape(8.dp)
    val padding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
    val label = @Composable {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape,
            border = BorderStroke(1.dp, Zinc700),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = content, disabledContentColor = Zinc600),
            contentPadding = padding,
        ) { label() }
    } else {
        Button(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = container,
                contentColor = content,
                disabledContainerColor = Zinc800,
                disabledContentColor = Zinc500,
            ),
            contentPadding = padding,
        ) { label() }
    }
}

@Composable
fun Field(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboard: KeyboardType = KeyboardType.Text,
    center: Boolean = false,
    mono: Boolean = false,
) {
    val align = if (center) TextAlign.Center else TextAlign.Start
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        singleLine = true,
        placeholder = { Text(placeholder, color = Zinc600, textAlign = align, modifier = Modifier.fillMaxWidth()) },
        textStyle = TextStyle(
            color = Zinc200,
            fontSize = if (center) 24.sp else 14.sp,
            textAlign = align,
            fontFamily = if (mono || center) FontFamily.Monospace else FontFamily.Default,
            letterSpacing = if (center) 8.sp else 0.sp,
        ),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Zinc200,
            unfocusedTextColor = Zinc200,
            focusedContainerColor = Zinc900,
            unfocusedContainerColor = Zinc900,
            focusedBorderColor = Emerald500,
            unfocusedBorderColor = Zinc700,
            cursorColor = Emerald400,
        ),
    )
}

/** Dropdown that shows [label] and lets the player choose one of [options]. */
@Composable
fun <T> Picker(
    label: String,
    options: List<Pair<T, String>>,
    onPick: (T) -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    var open by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(8.dp)
    Box(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(shape)
                .background(Zinc900)
                .border(1.dp, if (highlighted) Emerald500.copy(alpha = 0.6f) else Zinc700, shape)
                .clickable { open = true }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label,
                modifier = Modifier.weight(1f),
                color = if (highlighted) Emerald300 else Zinc100,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text("▾", color = Zinc500)
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            modifier = Modifier.heightIn(max = 360.dp),
        ) {
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    text = { Text(text, fontSize = 14.sp) },
                    onClick = {
                        open = false
                        onPick(value)
                    },
                )
            }
        }
    }
}
