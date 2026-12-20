package com.example.catatjualan.ui

import com.example.catatjualan.data.ProductEntity
import com.example.catatjualan.data.SaleEntity
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp${formatter.format(amount)}"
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
