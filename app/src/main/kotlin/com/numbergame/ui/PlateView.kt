package com.numbergame.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.numbergame.COUNTRIES
import com.numbergame.Plate

/** Background and text color of a plate by type (civil, taxi, police, military, diplomatic). */
private val TypeColors = listOf(
    Color.White to Zinc900,
    Yellow400 to Zinc900,
    PlateBlue to Color.White,
    Zinc900 to Color.White,
    Color.White to Rose700,
)

val TypeBadgeColors = listOf(
    Zinc200 to Zinc700.copy(alpha = 0.6f),
    Yellow300 to Yellow400.copy(alpha = 0.2f),
    Blue200 to Blue900.copy(alpha = 0.6f),
    Zinc300 to Zinc900,
    Rose300 to Rose900.copy(alpha = 0.5f),
)

private val EuBlue = Color(0xFF003399)

@Composable
fun PlateView(plate: Plate, modifier: Modifier = Modifier, large: Boolean = false) {
    val (bg, fg) = if (plate.country >= 3) Color.White to Zinc900 else TypeColors[plate.type]
    val shape = RoundedCornerShape(6.dp)
    val country = COUNTRIES[plate.country]

    val main: @Composable () -> Unit = {
        Text(
            plate.text,
            color = fg,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = if (large) 30.sp else 18.sp,
            letterSpacing = 1.sp,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = if (large) 10.dp else 6.dp),
        )
    }
    val regionBlock: @Composable () -> Unit = {
        Column(
            Modifier.padding(horizontal = if (large) 10.dp else 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(plate.region, color = fg, fontWeight = FontWeight.Bold, fontSize = if (large) 20.sp else 12.sp)
            Text(country.flag, fontSize = if (large) 16.sp else 10.sp)
        }
    }
    val divider: @Composable () -> Unit = {
        Box(Modifier.fillMaxHeight().width(2.dp).background(Zinc300))
    }
    val strip: @Composable (String, String) -> Unit = { top, bottom ->
        Column(
            Modifier.fillMaxHeight().width(if (large) 30.dp else 24.dp).background(EuBlue),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(top, color = Color.White, fontSize = 7.sp)
            Text(bottom, color = Color.White, fontWeight = FontWeight.Bold, fontSize = if (large) 13.sp else 9.sp)
        }
    }

    Row(
        modifier
            .height(if (large) 72.dp else 44.dp)
            .clip(shape)
            .background(bg)
            .border(2.dp, Zinc800, shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (plate.country) {
            0, 2 -> {
                main(); divider(); regionBlock()
            }
            1 -> {
                Column(
                    Modifier.fillMaxHeight().width(20.dp).background(Color(0xFF047857)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) { Text("KZ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 8.sp) }
                main(); divider(); regionBlock()
            }
            3 -> {
                main()
                Text(
                    plate.regionName,
                    color = Zinc500,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = if (large) 110.dp else 80.dp).padding(end = 8.dp),
                )
            }
            4 -> Column(Modifier.width(IntrinsicSize.Max).fillMaxHeight()) {
                Text(
                    plate.regionName.uppercase(),
                    color = Color.White,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth().background(Rose700).padding(vertical = 1.dp),
                )
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { main() }
            }
            5 -> {
                strip("★", "PL"); main()
            }
            else -> {
                strip("★", "D"); main()
            }
        }
    }
}
