package com.numbergame

import java.security.MessageDigest
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import kotlin.random.Random

class GameError(message: String) : Exception(message)

class Generated(val state: GameState, val plate: Plate, val autoSold: Boolean, val payout: Long)
class Sold(val state: GameState, val payout: Long, val sold: Int)
class Promoted(val state: GameState, val message: String)
class Bonus(val state: GameState, val partName: String?)
class Reward(val usd: Int = 0, val rub: Long = 0)
class Goal(val goal: Int, val award: Long)

/* ---------- Utilities ---------- */

private val MOSCOW = ZoneId.of("Europe/Moscow")

fun moscowToday(): String = LocalDate.now(MOSCOW).toString()

fun hashPin(pin: String): String =
    MessageDigest.getInstance("SHA-256").digest("ng:$pin".toByteArray())
        .joinToString("") { "%02x".format(it) }

private fun <T> List<T>.pick(): T = this[Random.nextInt(size)]

private fun List<Int>.bump(index: Int) = mapIndexed { i, v -> if (i == index) v + 1 else v }

private fun MissionSlot.inc(by: Long = 1) = copy(progress = progress + by)

private fun rollChance(weights: List<Double>): Int {
    var r = Random.nextDouble() * weights.sum()
    for (i in weights.indices) {
        r -= weights[i]
        if (r <= 0) return i
    }
    return weights.size - 1
}

fun newGame(): GameState {
    val today = moscowToday()
    return GameState(missions = Missions(today, makeDailyTasks(today)))
}

/** Replaces the daily missions when the (Moscow) day has changed, keeping the streak. */
fun GameState.withFreshMissions(): GameState {
    val today = moscowToday()
    if (missions.date == today && missions.slots.isNotEmpty()) return this
    return copy(missions = missions.copy(date = today, slots = makeDailyTasks(today), bonusClaimed = false))
}

/* ---------- Daily missions ---------- */

/** Deterministic PRNG seeded by the date, so missions are the same all day. */
private fun seededRandom(seed: String): () -> Double {
    var h = 2166136261L.toInt()
    for (c in seed) {
        h = h xor c.code
        h *= 16777619
    }
    return {
        h = (h xor (h ushr 15)) * 2246822507L.toInt()
        h = (h xor (h ushr 13)) * 3266489909L.toInt()
        h = h xor (h ushr 16)
        (h.toLong() and 0xFFFFFFFFL) / 4294967296.0
    }
}

fun makeDailyTasks(date: String): List<MissionSlot> {
    val rnd = seededRandom(date)
    return List(3) {
        val kind = (rnd() * 7).toInt()
        val target = when (kind) {
            0 -> 5 + (rnd() * 8).toInt()
            2 -> 3 + (rnd() * 4).toInt()
            3 -> 3
            4 -> 2 + (rnd() * 2).toInt()
            6 -> 25000 + (rnd() * 4).toInt() * 25000
            else -> 1
        }
        MissionSlot(kind, target.toLong())
    }
}

fun missionDescription(kind: Int, target: Long) = when (kind) {
    0 -> "Получи номеров: $target"
    1 -> "Найди номер такси"
    2 -> "Продай вручную номеров: $target"
    3 -> "Получи $target номера Москвы"
    4 -> "Получи $target номера редкости «Редкий» или выше"
    5 -> "Найди номер полиции или военный"
    else -> "Заработай с продаж: ${rub(target)}"
}

/** Slot 0 pays dollars, the other two pay rubles. */
fun missionReward(slot: Int) = when (slot) {
    0 -> Reward(usd = 1)
    1 -> Reward(rub = 5000)
    else -> Reward(rub = 10000)
}

/* ---------- Progress helpers ---------- */

fun countryLevel(rolls: Int): Int {
    var level = 1
    for (i in 1 until MILESTONES.size) if (rolls >= MILESTONES[i]) level = i + 1
    return level
}

fun nextGoal(rolls: Int): Goal {
    for (i in 1 until MILESTONES.size) {
        if (rolls < MILESTONES[i]) return Goal(MILESTONES[i], AWARDS[i])
    }
    return Goal(MILESTONES.last(), 0)
}

fun isCountryUnlocked(country: Int, world: Map<Int, WorldEntry>) =
    country == 0 || (world[0]?.rolls ?: 0) >= COUNTRIES[country].unlockAt

fun nextSafeUpgrade(capacity: Int): SafeUpgrade? = SAFE_UPGRADES.firstOrNull { it.capacity > capacity }

fun generationCost(totalRolls: Int): Long = Math.round(50 + Math.pow(totalRolls.toDouble(), 1.22) / 6)

/* ---------- Plate generation ---------- */

private class Raw(val text: String, val letters: List<String>, val digits: String)

private fun digits(count: Int): String =
    Random.nextInt(Math.pow(10.0, count.toDouble()).toInt()).toString().padStart(count, '0')

/** Russian format: letter, three digits, two letters ("Т492НА"). */
private fun genRussian(): Raw {
    val l = List(3) { RU_LETTERS.pick() }
    val d = digits(3)
    return Raw("${l[0]}$d${l[1]}${l[2]}", l, d)
}

private fun genForeign(country: Int, region: Region): Raw {
    fun lat(n: Int) = List(n) { LAT_LETTERS.pick() }
    return when (country) {
        1 -> { // 123 ABC
            val d = digits(3)
            val l = lat(3)
            Raw("$d ${l.joinToString("")}", l, d)
        }
        2 -> { // A1234BC
            val l = lat(3)
            val d = digits(4)
            Raw("${l[0]}$d${l[1]}${l[2]}", l, d)
        }
        3 -> { // AA1234BC
            val l = lat(4)
            val d = digits(4)
            Raw("${l[0]}${l[1]}$d${l[2]}${l[3]}", l, d)
        }
        4 -> { // ABC-1234
            val l = lat(3)
            val d = digits(4)
            Raw("${l.joinToString("")}-$d", l, d)
        }
        5 -> { // WA 12345
            val d = digits(5)
            Raw("${region.code} $d", region.code.map { it.toString() }, d)
        }
        else -> { // B-AB 1234
            val tail = lat(2)
            val d = digits(1 + Random.nextInt(4))
            Raw("${region.code}-${tail.joinToString("")} $d", region.code.map { it.toString() } + tail, d)
        }
    }
}

/** The region picked by the player, otherwise a random one. */
private fun resolveRegion(country: Int, filter: String): Region {
    val regions = COUNTRIES[country].regions
    return regions.firstOrNull { it.code == filter } ?: regions.pick()
}

private class Bonuses(val tags: List<String>, val bonus: Long, val mult: Int)

private fun <T> List<T>.isMirror(): Boolean {
    val half = size / 2
    return take(half) == takeLast(half).reversed()
}

private fun computeBonuses(raw: Raw, country: Int, region: Region): Bonuses {
    val tags = mutableListOf<String>()
    var bonus = 0L
    var mult = 1

    val ds = raw.digits.toList()
    if (ds.size >= 3) {
        val uniq = ds.toSet().size
        if (uniq == 1) {
            tags += "threeSameDigits"
            bonus += BONUS_THREE_SAME_DIGITS
        } else if (uniq == ds.size - 1) {
            tags += "twoSameDigits"
            bonus += BONUS_TWO_SAME_DIGITS
        }
        if (ds.size % 2 == 1 && ds.isMirror() && uniq > 1) {
            tags += "mirrorDigits"
            bonus += BONUS_MIRROR_DIGITS
        }
    }

    val ls = raw.letters
    if (ls.size >= 2) {
        val uniq = ls.toSet().size
        if (uniq == 1) {
            tags += "threeSameLetters"
            bonus += BONUS_THREE_SAME_LETTERS
        } else if (uniq == ls.size - 1) {
            tags += "twoSameLetters"
            bonus += BONUS_TWO_SAME_LETTERS
        }
        if (ls.size >= 3 && ls.size % 2 == 1 && ls.isMirror() && uniq > 1) {
            tags += "palindromeLetters"
            bonus += BONUS_PALINDROME_LETTERS
        }
    }

    if (country == 0 && ls.size == 3) {
        val series = ls.joinToString("")
        if (series in SPECIAL_SERIES) {
            tags += "specialSeries"
            mult *= SPECIAL_SERIES_MULT
        } else if (series in OTHER_SERIES) {
            tags += "otherSeries"
            bonus += BONUS_OTHER_SERIES
        }
    }

    if (country == 0 && raw.digits.length == 3 && raw.digits.toInt() == region.code.toInt()) {
        tags += "digitsMatchRegion"
        bonus += BONUS_DIGITS_MATCH_REGION
    }

    if (country > 0 && raw.text.count { it != ' ' && it != '-' } <= 6) {
        tags += "smallPlate"
        bonus += BONUS_SMALL_PLATE
    }

    return Bonuses(tags, bonus, mult)
}

private fun computePrice(rarity: Int, type: Int, country: Int, b: Bonuses): Long {
    val c = COUNTRIES[country]
    val jitter = 0.9 + Random.nextDouble() * 0.25
    val base = RARITY_BASE_PRICE[rarity] * c.priceMult * TYPE_PRICE_MULT[type] * jitter
    return Math.round(base * b.mult + b.bonus * c.priceMult)
}

/** One full generation: payment, plate, progress, missions and auto-sell. */
fun generatePlate(s0: GameState, country: Int): Generated {
    if (country !in COUNTRIES.indices) throw GameError("Неизвестная страна")
    if (!isCountryUnlocked(country, s0.world)) throw GameError("Страна ещё закрыта")
    val cost = generationCost(s0.stats.totalRolls)
    if (s0.balanceRub < cost) throw GameError("Недостаточно средств: генерация стоит ${rub(cost)}")

    val s = s0.withFreshMissions()
    val rarity = rollChance(RARITY_CHANCE)
    val type = if (country == 0) rollChance(TYPE_CHANCE) else 0
    val region = resolveRegion(country, s.regionFilter)
    val raw = if (country == 0) genRussian() else genForeign(country, region)
    val bonuses = computeBonuses(raw, country, region)
    val price = computePrice(rarity, type, country, bonuses)
    val plate = Plate(
        id = UUID.randomUUID().toString(),
        text = raw.text,
        region = region.code,
        regionName = region.name,
        country = country,
        type = type,
        rarity = rarity,
        price = price,
        bonusTags = bonuses.tags,
        ts = System.currentTimeMillis(),
    )
    val label = "${raw.text} ${region.code}"

    val old = s.world[country] ?: WorldEntry()
    val isRecord = price > old.recordPrice
    val entry = old.copy(
        rolls = old.rolls + 1,
        rarityMask = old.rarityMask or (1 shl rarity),
        typeMask = old.typeMask or (1 shl type),
        recordPrice = if (isRecord) price else old.recordPrice,
        recordText = if (isRecord) label else old.recordText,
    )

    val isMoscow = country == 0 && region.name == "Москва"
    var slots = s.missions.slots.map { m ->
        val hit = when (m.kind) {
            0 -> true
            1 -> type == 1
            3 -> isMoscow
            4 -> rarity >= 2
            5 -> type == 2 || type == 3
            else -> false
        }
        if (!m.claimed && hit) m.inc() else m
    }

    val autoSold = s.autoSellOwned && s.autoSellOn && (s.autoMask and (1 shl rarity)) != 0
    val payout = if (autoSold) Math.round(price / 2.0) else 0L
    if (autoSold) slots = slots.map { if (it.kind == 6 && !it.claimed) it.inc(payout) else it }

    val st = s.stats
    val stats = st.copy(
        totalRolls = st.totalRolls + 1,
        totalSold = st.totalSold + (if (autoSold) 1 else 0),
        rublesEarned = st.rublesEarned + payout,
        byRarity = st.byRarity.bump(rarity),
        byType = st.byType.bump(type),
        foreignRolls = st.foreignRolls + (if (country > 0) 1 else 0),
        bestText = if (price > st.bestPrice) label else st.bestText,
        bestPrice = maxOf(price, st.bestPrice),
        daysPlayed = if (s.missions.date in st.daysPlayed) st.daysPlayed else st.daysPlayed + s.missions.date,
    )

    val next = s.copy(
        balanceRub = s.balanceRub - cost + payout,
        inventory = if (autoSold) s.inventory else s.inventory + plate,
        missions = s.missions.copy(slots = slots),
        world = s.world + (country to entry),
        stats = stats,
    )
    return Generated(next, plate, autoSold, payout)
}

/* ---------- Inventory ---------- */

/** Sells non-favorite plates at 50% of their price; [ids] = null sells everything. */
fun sellPlates(s: GameState, ids: Set<String>? = null): Sold {
    val (sold, kept) = s.inventory.partition { !it.fav && (ids == null || it.id in ids) }
    val payout = sold.sumOf { Math.round(it.price / 2.0) }
    val slots = s.missions.slots.map {
        when {
            it.claimed -> it
            it.kind == 2 -> it.inc(sold.size.toLong())
            it.kind == 6 -> it.inc(payout)
            else -> it
        }
    }
    val next = s.copy(
        balanceRub = s.balanceRub + payout,
        inventory = kept,
        missions = s.missions.copy(slots = slots),
        stats = s.stats.copy(
            totalSold = s.stats.totalSold + sold.size,
            rublesEarned = s.stats.rublesEarned + payout,
        ),
    )
    return Sold(next, payout, sold.size)
}

fun deletePlate(s: GameState, id: String) = s.copy(inventory = s.inventory.filter { it.id != id })

fun toggleFav(s: GameState, id: String) =
    s.copy(inventory = s.inventory.map { if (it.id == id) it.copy(fav = !it.fav) else it })

/* ---------- Safe ---------- */

fun safeSetup(s: GameState, pin: String) = s.copy(safePinHash = hashPin(pin), safeUnlocked = true)

fun safeUnlock(s: GameState, pin: String): GameState {
    if (s.safePinHash == null || s.safePinHash != hashPin(pin)) throw GameError("Неверный код сейфа")
    return s.copy(safeUnlocked = true)
}

fun safeLock(s: GameState) = s.copy(safeUnlocked = false)

fun safeMove(s: GameState, id: String): GameState {
    if (!s.safeUnlocked) throw GameError("Сейф закрыт")
    if (s.safe.size >= s.safeCapacity) throw GameError("Сейф заполнен")
    val plate = s.inventory.firstOrNull { it.id == id } ?: throw GameError("Номер не найден")
    return s.copy(inventory = s.inventory.filter { it.id != id }, safe = s.safe + plate)
}

fun safeReturn(s: GameState, id: String): GameState {
    if (!s.safeUnlocked) throw GameError("Сейф закрыт")
    val plate = s.safe.firstOrNull { it.id == id } ?: throw GameError("Номер не найден в сейфе")
    return s.copy(safe = s.safe.filter { it.id != id }, inventory = s.inventory + plate)
}

fun safeUpgrade(s: GameState): GameState {
    val up = nextSafeUpgrade(s.safeCapacity) ?: throw GameError("Сейф уже максимального размера")
    if (s.balanceRub < up.cost) throw GameError("Не хватает ${rub(up.cost - s.balanceRub)}")
    return s.copy(balanceRub = s.balanceRub - up.cost, safeCapacity = up.capacity)
}

/* ---------- Shop, promo codes ---------- */

fun buyUpgrade(s: GameState, u: Upgrade): GameState {
    if (s.balanceUsd < u.price) throw GameError("Не хватает ${u.price - s.balanceUsd} $")
    val paid = s.copy(balanceUsd = s.balanceUsd - u.price)
    return when (u) {
        Upgrade.AutoClick -> paid.copy(autoClickOwned = true)
        Upgrade.AutoSell -> paid.copy(autoSellOwned = true)
        Upgrade.Favorites -> paid.copy(favoritesOwned = true)
    }
}

fun redeemPromo(s: GameState, input: String): Promoted {
    val code = input.trim().uppercase()
    if (code in s.promosUsed) throw GameError("Этот код уже использован")
    val promo = PROMO_CODES[code] ?: throw GameError("Промокод не найден")

    val message = mutableListOf<String>()
    if (promo.rub > 0) message += "+${rub(promo.rub)}"
    if (promo.usd > 0) message += "+${promo.usd} $"
    var parts = s.garageParts
    if (promo.part && parts.size < CAR_PARTS.size) {
        val part = CAR_PARTS.indices.filter { it !in parts }.random()
        parts = parts + part
        message += "+ деталь «${CAR_PARTS[part]}»"
    }
    val next = s.copy(
        balanceRub = s.balanceRub + promo.rub,
        balanceUsd = s.balanceUsd + promo.usd,
        promosUsed = s.promosUsed + code,
        garageParts = parts,
    )
    return Promoted(next, message.joinToString(" ").ifEmpty { "Код активирован" })
}

/* ---------- Missions ---------- */

fun claimMission(s: GameState, slot: Int): GameState {
    val reward = missionReward(slot)
    return s.copy(
        balanceRub = s.balanceRub + reward.rub,
        balanceUsd = s.balanceUsd + reward.usd,
        missions = s.missions.copy(
            slots = s.missions.slots.mapIndexed { i, m -> if (i == slot) m.copy(claimed = true) else m },
        ),
        stats = s.stats.copy(
            rublesEarned = s.stats.rublesEarned + reward.rub,
            usdEarned = s.stats.usdEarned + reward.usd,
        ),
    )
}

fun claimBonus(s: GameState): Bonus {
    val today = moscowToday()
    val yesterday = LocalDate.now(MOSCOW).minusDays(1).toString()
    val last = s.missions.lastCompletedDate
    val streak = if (last == today || last == yesterday) s.missions.streak + 1 else 1
    val part = CAR_PARTS.indices.filter { it !in s.garageParts }.randomOrNull()
    val next = s.copy(
        balanceRub = s.balanceRub + DAILY_BONUS_RUB,
        missions = s.missions.copy(bonusClaimed = true, streak = streak, lastCompletedDate = today),
        stats = s.stats.copy(rublesEarned = s.stats.rublesEarned + DAILY_BONUS_RUB),
        garageParts = if (part != null) s.garageParts + part else s.garageParts,
    )
    return Bonus(next, part?.let { CAR_PARTS[it] })
}
