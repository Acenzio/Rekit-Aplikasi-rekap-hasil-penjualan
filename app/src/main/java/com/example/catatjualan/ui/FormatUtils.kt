package com.example.catatjualan.ui

import com.example.catatjualan.data.ProductEntity
import com.example.catatjualan.data.SaleEntity
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp${formatter.format(amount)}"
}

/** Format singkat untuk label grafik, misalnya 275rb atau 1,2jt. */
fun formatCompactRupiah(amount: Long): String {
    return when {
        amount >= 1_000_000L -> {
            val juta = amount / 1_000_000.0
            val text = String.format(Locale.forLanguageTag("id-ID"), "%.1f", juta)
            text.removeSuffix(",0").removeSuffix(".0") + "jt"
        }
        amount >= 1_000L -> "${amount / 1_000L}rb"
        else -> amount.toString()
    }
}

fun addDays(key: DateKey, delta: Int): DateKey {
    val cal = Calendar.getInstance().apply {
        clear()
        set(key.year, key.month, key.day)
        add(Calendar.DAY_OF_MONTH, delta)
    }
    return DateKey(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH),
        day = cal.get(Calendar.DAY_OF_MONTH)
    )
}

fun dayShortLabel(key: DateKey): String {
    val cal = Calendar.getInstance().apply {
        clear()
        set(key.year, key.month, key.day)
    }
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> "Sen"
        Calendar.TUESDAY -> "Sel"
        Calendar.WEDNESDAY -> "Rab"
        Calendar.THURSDAY -> "Kam"
        Calendar.FRIDAY -> "Jum"
        Calendar.SATURDAY -> "Sab"
        else -> "Min"
    }
}

/** DatePicker Material 3 bekerja dengan milidetik UTC tengah malam. */
fun dateKeyToUtcMillis(key: DateKey): Long {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(key.year, key.month, key.day)
    }
    return cal.timeInMillis
}

fun utcMillisToDateKey(millis: Long): DateKey {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = millis
    }
    return DateKey(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH),
        day = cal.get(Calendar.DAY_OF_MONTH)
    )
}

/** Teks ringkasan laporan yang siap dibagikan lewat WhatsApp, dll. */
fun buildLaporanShareText(
    storeName: String,
    periodLabel: String,
    sales: List<SaleEntity>
): String {
    val sb = StringBuilder()
    sb.append("Laporan Penjualan - ").append(storeName).append('\n')
    sb.append("Periode: ").append(periodLabel).append("\n\n")
    sb.append("Total omzet: ").append(formatRupiah(sales.sumOf { it.totalAmount })).append('\n')
    sb.append("Transaksi: ").append(sales.size).append('\n')
    sb.append("Produk terjual: ").append(sales.sumOf { it.quantity }).append(" unit")

    val top = sales
        .groupBy { it.productName }
        .map { (name, items) -> Triple(name, items.sumOf { it.quantity }, items.sumOf { it.totalAmount }) }
        .sortedByDescending { it.third }
        .take(5)

    if (top.isNotEmpty()) {
        sb.append("\n\nProduk terlaris:")
        top.forEachIndexed { index, (name, qty, omzet) ->
            sb.append('\n').append(index + 1).append(". ").append(name)
                .append(" - ").append(qty).append(" unit - ").append(formatRupiah(omzet))
        }
    }
    return sb.toString()
}

val seedProducts = listOf(
    ProductEntity(name = "susu", category = "Minuman", price = 12_000, isActive = true),
    ProductEntity(name = "Matcha Latte", category = "Minuman", price = 28_000, isActive = true),
    ProductEntity(name = "Roti Bakar Cokelat", category = "Makanan", price = 18_000, isActive = true),
    ProductEntity(name = "Es Teh Lemon", category = "Minuman", price = 15_000, isActive = true),
    ProductEntity(name = "Kopi Susu Aren", category = "Minuman", price = 25_000, isActive = true)
)

val seedSales = listOf(
    SaleEntity(productId = 3, productName = "Roti Bakar Cokelat", category = "Makanan", unitPrice = 18_000, quantity = 5, totalAmount = 90_000, dateLabel = "14 Des 2026", dayLabel = "Sen", timestamp = 6_000L),
    SaleEntity(productId = 2, productName = "Matcha Latte", category = "Minuman", unitPrice = 28_000, quantity = 4, totalAmount = 112_000, dateLabel = "14 Des 2026", dayLabel = "Sen", timestamp = 5_000L),
    SaleEntity(productId = 5, productName = "Kopi Susu Aren", category = "Minuman", unitPrice = 25_000, quantity = 11, totalAmount = 275_000, dateLabel = "14 Des 2026", dayLabel = "Sen", timestamp = 4_000L),
    SaleEntity(productId = 3, productName = "Roti Bakar Cokelat", category = "Makanan", unitPrice = 18_000, quantity = 3, totalAmount = 54_000, dateLabel = "13 Des 2026", dayLabel = "Min", timestamp = 3_000L),
    SaleEntity(productId = 2, productName = "Matcha Latte", category = "Minuman", unitPrice = 28_000, quantity = 5, totalAmount = 140_000, dateLabel = "13 Des 2026", dayLabel = "Min", timestamp = 2_000L),
    SaleEntity(productId = 5, productName = "Kopi Susu Aren", category = "Minuman", unitPrice = 25_000, quantity = 15, totalAmount = 375_000, dateLabel = "13 Des 2026", dayLabel = "Min", timestamp = 1_000L)
)
