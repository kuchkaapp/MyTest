package com.numbergame

/** Groups digits by three with a non-breaking space, like ru-RU formatting. */
fun Long.group(): String {
    val digits = Math.abs(this).toString()
    val sb = StringBuilder(if (this < 0) "-" else "")
    digits.forEachIndexed { i, c ->
        if (i > 0 && (digits.length - i) % 3 == 0) sb.append('\u00A0')
        sb.append(c)
    }
    return sb.toString()
}

fun rub(n: Long) = "${n.group()} ₽"

fun usd(n: Int) = "${n.toLong().group()} $"

/** 1.0 -> "1", 1.5 -> "1.5" */
fun Double.plain(): String = if (this % 1.0 == 0.0) toInt().toString() else toString()

/** Percent with a decimal comma: 3.5 -> "3,5%" */
fun Double.percent(): String = plain().replace('.', ',') + "%"
