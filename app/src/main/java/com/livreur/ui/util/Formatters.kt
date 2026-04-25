package com.livreur.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDa(amount: Double): String = "${String.format(Locale.getDefault(), "%.0f", amount)} DA"

fun formatOrderDateFromId(orderId: String): String {
    val millis = orderId.substringAfter("ORD-", "").toLongOrNull() ?: return "Recent order"
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return formatter.format(Date(millis))
}
