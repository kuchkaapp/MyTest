package com.numbergame

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class Toast(val title: String, val description: String? = null)

class AutoSold(val plate: Plate, val payout: Long)

/** What the Play tab shows; lives only for the current session. */
class Session(
    val lastPlate: Plate? = null,
    val autoSold: AutoSold? = null,
    val history: List<Plate> = emptyList(),
)

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)
    private val saves = Channel<GameState>(Channel.CONFLATED)

    private val _state = MutableStateFlow((store.load() ?: newGame()).withFreshMissions())
    val state: StateFlow<GameState> = _state

    private val _session = MutableStateFlow(Session())
    val session: StateFlow<Session> = _session

    val toasts = MutableSharedFlow<Toast>(extraBufferCapacity = 8)

    private var lastGenAt = 0L

    init {
        viewModelScope.launch(Dispatchers.Default) {
            for (s in saves) store.save(s)
        }
    }

    private fun commit(s: GameState) {
        _state.value = s
        saves.trySend(s)
    }

    private fun toast(title: String, description: String? = null) {
        toasts.tryEmit(Toast(title, description))
    }

    /** Runs [block] on the current state; a [GameError] becomes an error toast. */
    private fun attempt(title: String = "Ошибка", silent: Boolean = false, block: (GameState) -> Unit) {
        try {
            block(_state.value.withFreshMissions())
        } catch (e: GameError) {
            if (!silent) toast(title, e.message)
        }
    }

    fun generate(silent: Boolean = false) {
        val now = System.currentTimeMillis()
        if (now - lastGenAt < MIN_GENERATE_INTERVAL_MS) {
            if (!silent) toast("Генерация", "Слишком быстро")
            return
        }
        lastGenAt = now
        attempt("Генерация", silent) { s ->
            val r = generatePlate(s, s.currentCountry)
            commit(r.state)
            _session.update {
                Session(
                    lastPlate = r.plate,
                    autoSold = if (r.autoSold) AutoSold(r.plate, r.payout) else null,
                    history = if (r.autoSold) it.history else (listOf(r.plate) + it.history).take(50),
                )
            }
            if (!silent && !r.autoSold && r.plate.rarity >= 3) {
                toast(
                    "Редкая находка!",
                    "${r.plate.text} ${r.plate.region} — редкость «${RARITY_NAMES[r.plate.rarity]}»",
                )
            }
        }
    }

    fun sell(ids: Set<String>): Unit = attempt { s ->
        val r = sellPlates(s, ids)
        commit(r.state)
        toast("Продано", "${r.sold} номер(а) — получено ${rub(r.payout)} (комиссия 50%)")
    }

    fun sellAll(): Unit = attempt { s ->
        val r = sellPlates(s)
        commit(r.state)
        toast("Массовая продажа", "${r.sold} номер(а) — получено ${rub(r.payout)}. Избранное и сейф исключены.")
    }

    fun delete(id: String): Unit = attempt { commit(deletePlate(it, id)) }

    fun toggleFav(id: String): Unit = attempt { commit(toggleFav(it, id)) }

    fun safeSetup(pin: String): Unit = attempt { commit(safeSetup(it, pin)); toast("Код сейфа установлен") }

    fun safeUnlock(pin: String): Unit = attempt { commit(safeUnlock(it, pin)); toast("Сейф открыт") }

    fun safeLock(): Unit = attempt { commit(safeLock(it)); toast("Сейф закрыт") }

    fun safeMove(id: String): Unit = attempt { commit(safeMove(it, id)); toast("Номер перемещён в сейф") }

    fun safeReturn(id: String): Unit = attempt { commit(safeReturn(it, id)); toast("Номер возвращён в инвентарь") }

    fun safeUpgrade(): Unit = attempt { commit(safeUpgrade(it)); toast("Сейф расширен") }

    fun selectCountry(country: Int): Unit = attempt {
        commit(if (it.currentCountry == country) it else it.copy(currentCountry = country, regionFilter = ""))
    }

    fun selectRegion(code: String): Unit = attempt("Регион") { commit(it.copy(regionFilter = code)) }

    fun buy(upgrade: Upgrade): Unit = attempt { commit(buyUpgrade(it, upgrade)); toast("Улучшение куплено") }

    fun toggleAutoClick(on: Boolean): Unit = attempt { commit(it.copy(autoClickOn = on)) }

    fun toggleAutoSell(on: Boolean): Unit = attempt { commit(it.copy(autoSellOn = on)) }

    fun setAutoMask(mask: Int): Unit = attempt { commit(it.copy(autoMask = mask)) }

    fun promo(code: String): Unit = attempt("Промокод") {
        val r = redeemPromo(it, code)
        commit(r.state)
        toast("Промокод активирован", r.message)
    }

    fun claimMission(slot: Int): Unit = attempt { commit(claimMission(it, slot)); toast("Награда получена") }

    fun claimBonus(): Unit = attempt {
        val r = claimBonus(it)
        commit(r.state)
        toast(
            "Бонус получен",
            if (r.partName != null) "+${rub(DAILY_BONUS_RUB)} и деталь «${r.partName}» для гаража"
            else "+${rub(DAILY_BONUS_RUB)} — все детали уже собраны",
        )
    }

    fun reset() {
        commit(newGame())
        _session.value = Session()
        toast("Прогресс сброшен", "Игра начинается заново")
    }
}
