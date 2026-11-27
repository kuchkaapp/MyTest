package com.numbergame

val RU_LETTERS = "АВЕКМНОРСТУХ".map { it.toString() }
val LAT_LETTERS = "ABCDEFGHJKLMNPRSTUVWXYZ".map { it.toString() }

val RARITY_NAMES = listOf("Обычный", "Необычный", "Редкий", "Эпический", "Легендарный")
val RARITY_BASE_PRICE = listOf(100L, 3000L, 25000L, 350000L, 2500000L)
val RARITY_CHANCE = listOf(70.0, 20.0, 7.0, 2.5, 0.5)

val TYPE_NAMES = listOf("Гражданский", "Такси", "Полиция", "Военный", "Дипломатический")
val TYPE_CHANCE = listOf(94.5, 3.5, 1.0, 0.5, 0.5)
val TYPE_PRICE_MULT = listOf(1.0, 1.6, 2.2, 3.0, 4.0)

const val BONUS_TWO_SAME_DIGITS = 5000L
const val BONUS_THREE_SAME_DIGITS = 100000L
const val BONUS_TWO_SAME_LETTERS = 2000L
const val BONUS_THREE_SAME_LETTERS = 75000L
const val BONUS_MIRROR_DIGITS = 25000L
const val BONUS_PALINDROME_LETTERS = 30000L
const val BONUS_DIGITS_MATCH_REGION = 5000L
const val BONUS_SMALL_PLATE = 12000L
const val BONUS_OTHER_SERIES = 75000L
const val SPECIAL_SERIES_MULT = 3

val BONUS_LABELS = mapOf(
    "twoSameDigits" to "2 одинаковые цифры",
    "threeSameDigits" to "3 одинаковые цифры",
    "twoSameLetters" to "2 одинаковые буквы",
    "threeSameLetters" to "3 одинаковые буквы",
    "mirrorDigits" to "Зеркальные цифры",
    "palindromeLetters" to "Палиндром букв",
    "digitsMatchRegion" to "Цифры совпадают с регионом",
    "smallPlate" to "Малый номер",
    "specialSeries" to "Спецсерия РФ",
    "otherSeries" to "Другая спецсерия",
)

val SPECIAL_SERIES = setOf(
    "АМР", "ЕКХ", "СКР", "АМО", "ВОО", "МОО", "СОО",
    "АКР", "АОО", "ВКР", "ВОВ", "КОО", "ОВЕ", "ОКО", "ХКХ",
    "ВАТ", "РРР", "УУУ", "ТТТ", "ООО", "МММ", "ВНМ", "ВОН", "ХХХ", "ССС", "ККК", "КСК",
)
val OTHER_SERIES = setOf("ААА", "ВВВ", "ЕЕЕ", "ННН")

val CAR_PARTS = listOf(
    "Кузов", "Капот", "Крыша", "Передний бампер", "Задний бампер",
    "Передняя левая дверь", "Передняя правая дверь", "Задняя левая дверь", "Задняя правая дверь",
    "Левая фара", "Правая фара", "Крышка багажника", "Лобовое стекло", "Заднее стекло",
    "Заднее левое колесо", "Заднее правое колесо", "Переднее левое колесо", "Переднее правое колесо",
    "Руль", "Сиденье", "Двигатель",
)

class SafeUpgrade(val capacity: Int, val cost: Long)

val SAFE_UPGRADES = listOf(
    SafeUpgrade(10, 25_000),
    SafeUpgrade(15, 250_000),
    SafeUpgrade(25, 2_500_000),
    SafeUpgrade(50, 25_000_000),
)

enum class Upgrade(val price: Int) { AutoClick(100), AutoSell(50), Favorites(25) }

class Promo(val rub: Long = 0, val usd: Int = 0, val part: Boolean = false)

val PROMO_CODES = mapOf(
    "WELCOME" to Promo(rub = 5000),
    "NUMBERGAME" to Promo(rub = 10000),
    "MAKAROV" to Promo(usd = 2),
    "M5F90" to Promo(part = true),
    "777" to Promo(rub = 77777),
    "REVERSE" to Promo(usd = 1),
)

val MILESTONES = listOf(0, 25, 60, 120, 250, 500, 1000, 2000, 4000, 8000)
val AWARDS = listOf(0L, 2500L, 10000L, 50000L, 200000L, 1000000L, 5000000L, 25000000L, 100000000L, 500000000L)

const val START_BALANCE = 500L
const val START_SAFE_CAPACITY = 5
const val AUTOCLICK_INTERVAL_MS = 5000L
const val MIN_GENERATE_INTERVAL_MS = 200L
const val DAILY_BONUS_RUB = 15000L
