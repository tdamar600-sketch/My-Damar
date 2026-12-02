package com.example.util

import java.text.NumberFormat
import java.util.Locale

private val idrFormatter: NumberFormat = NumberFormat.getNumberInstance(Locale("id", "ID")).apply {
    maximumFractionDigits = 0
}

fun formatIdr(amount: Long): String = "Rp${idrFormatter.format(amount)}"

fun formatWeightKg(grams: Int): String {
    return if (grams < 1000) {
        "$grams gr"
    } else {
        val kg = grams / 1000.0
        String.format(Locale("id", "ID"), "%.1f kg", kg)
    }
}
