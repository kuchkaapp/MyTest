package com.numbergame

import kotlinx.serialization.Serializable

@Serializable
data class Plate(
    val id: String,
    /** Plate text without the region code, e.g. "А123ВС". */
    val text: String,
    val region: String,
    val regionName: String,
    val country: Int,
    val type: Int,
    val rarity: Int,
    val price: Long,
    val fav: Boolean = false,
    val bonusTags: List<String> = emptyList(),
    val ts: Long,
)

@Serializable
data class WorldEntry(
    val rolls: Int = 0,
    val recordText: String? = null,
    val recordPrice: Long = 0,
    val rarityMask: Int = 0,
    val typeMask: Int = 0,
)

@Serializable
data class MissionSlot(
    val kind: Int,
    val target: Long,
    val progress: Long = 0,
    val claimed: Boolean = false,
)

@Serializable
data class Missions(
    val date: String = "",
    val slots: List<MissionSlot> = emptyList(),
    val bonusClaimed: Boolean = false,
    val streak: Int = 0,
    val lastCompletedDate: String? = null,
)

@Serializable
data class Stats(
    val totalRolls: Int = 0,
    val totalSold: Int = 0,
    val rublesEarned: Long = 0,
    val usdEarned: Int = 0,
    val byRarity: List<Int> = List(5) { 0 },
    val byType: List<Int> = List(5) { 0 },
    val foreignRolls: Int = 0,
    val bestText: String? = null,
    val bestPrice: Long = 0,
    val daysPlayed: List<String> = emptyList(),
)

@Serializable
data class GameState(
    val balanceRub: Long = START_BALANCE,
    val balanceUsd: Int = 0,
    val inventory: List<Plate> = emptyList(),
    val safe: List<Plate> = emptyList(),
    val safePinHash: String? = null,
    val safeUnlocked: Boolean = false,
    val safeCapacity: Int = START_SAFE_CAPACITY,
    val autoClickOwned: Boolean = false,
    val autoClickOn: Boolean = false,
    val autoSellOwned: Boolean = false,
    val autoSellOn: Boolean = false,
    /** Bit per rarity: plates of these rarities are sold automatically. */
    val autoMask: Int = 0,
    val favoritesOwned: Boolean = false,
    val promosUsed: List<String> = emptyList(),
    val missions: Missions = Missions(),
    val world: Map<Int, WorldEntry> = emptyMap(),
    val stats: Stats = Stats(),
    val garageParts: List<Int> = emptyList(),
    val currentCountry: Int = 0,
    /** Selected region code of the current country; empty means all regions. */
    val regionFilter: String = "",
)
