package com.numbergame.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.numbergame.AUTOCLICK_INTERVAL_MS
import com.numbergame.CAR_PARTS
import com.numbergame.GameViewModel
import com.numbergame.rub
import com.numbergame.usd
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun App(vm: GameViewModel = viewModel()) {
    val s by vm.state.collectAsState()
    val session by vm.session.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var safeOpen by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.toasts.collect { t ->
            snackbar.currentSnackbarData?.dismiss()
            launch { snackbar.showSnackbar(if (t.description != null) "${t.title}\n${t.description}" else t.title) }
        }
    }

    LaunchedEffect(s.autoClickOn, s.currentCountry) {
        if (s.autoClickOn) {
            while (true) {
                delay(AUTOCLICK_INTERVAL_MS)
                vm.generate(silent = true)
            }
        }
    }

    BackHandler(enabled = safeOpen) { safeOpen = false }

    val tabs = listOf(
        "Игра",
        if (s.inventory.isEmpty()) "Инвентарь" else "Инвентарь ${s.inventory.size}",
        "Коллекция",
        "Задания",
        "Гараж ${s.garageParts.size}/${CAR_PARTS.size}",
        "Магазин",
        "Статистика",
    )

    Surface(Modifier.fillMaxSize(), color = Zinc950, contentColor = Zinc100) {
        Scaffold(
            containerColor = Zinc950,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                Column(Modifier.statusBarsPadding()) {
                    Header(s.balanceRub, s.balanceUsd) { safeOpen = true }
                    ScrollableTabRow(
                        selectedTabIndex = tab,
                        containerColor = Zinc950,
                        contentColor = Emerald300,
                        edgePadding = 8.dp,
                    ) {
                        tabs.forEachIndexed { i, title ->
                            Tab(
                                selected = tab == i,
                                onClick = { tab = i },
                                text = { Text(title, fontSize = 13.sp, maxLines = 1) },
                                selectedContentColor = Emerald300,
                                unselectedContentColor = Zinc400,
                            )
                        }
                    }
                }
            },
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (tab) {
                    0 -> PlayTab(s, session, vm)
                    1 -> InventoryTab(s, vm)
                    2 -> CollectionTab(s)
                    3 -> MissionsTab(s, vm)
                    4 -> GarageTab(s.garageParts)
                    5 -> ShopTab(s, vm)
                    else -> StatsTab(s.stats)
                }
                if (safeOpen) SafeOverlay(s, vm) { safeOpen = false }
            }
        }
    }
}

@Composable
private fun Header(balanceRub: Long, balanceUsd: Int, onSafe: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("NumberGame", fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
        Balance(rub(balanceRub), Emerald400)
        Balance(usd(balanceUsd), Amber400)
        val shape = RoundedCornerShape(8.dp)
        Text(
            "🔒",
            fontSize = 16.sp,
            modifier = Modifier
                .clip(shape)
                .border(1.dp, Zinc700, shape)
                .clickable(onClick = onSafe)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun Balance(text: String, color: Color) {
    val shape = RoundedCornerShape(8.dp)
    Text(
        text,
        color = color,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .clip(shape)
            .background(Zinc900)
            .border(1.dp, Zinc800, shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}
