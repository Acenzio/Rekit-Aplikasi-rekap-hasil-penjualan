package com.example.catatjualan.data

data class ProductEntity(
    val id: String = "",
    val name: String,
    val category: String,
    val price: Long,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class SaleEntity(
    val id: String = "",
    val productId: String,
    val productName: String,
    val category: String,
    val unitPrice: Long,
    val quantity: Int,
    val totalAmount: Long,
    val dateLabel: String,
    val dayLabel: String,
    val timestamp: Long = System.currentTimeMillis()
)
