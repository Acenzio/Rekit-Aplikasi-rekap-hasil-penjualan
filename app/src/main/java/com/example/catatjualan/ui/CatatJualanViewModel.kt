package com.example.catatjualan.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatjualan.data.Cloud
import com.example.catatjualan.data.ProductEntity
import com.example.catatjualan.data.SaleEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CatatJualanUiState(
    val storeName: String = "Rekit",
    val products: List<ProductEntity> = emptyList(),
    val sales: List<SaleEntity> = emptyList()
)

class CatatJualanViewModel : ViewModel() {

    val uiState: StateFlow<CatatJualanUiState> = combine(
        Cloud.storeNameFlow(),
        Cloud.productsFlow(),
        Cloud.salesFlow()
    ) { name, products, sales ->
        CatatJualanUiState(storeName = name, products = products, sales = sales)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CatatJualanUiState()
    )

    init {
        Cloud.seedIfEmpty()
    }

    fun recordSale(product: ProductEntity, quantity: Int, dateText: String) {
        if (quantity <= 0) return
        val dayShort = SimpleDateFormat("EEE", Locale.forLanguageTag("id-ID"))
            .format(Date())
            .replaceFirstChar { it.uppercase() }
            .take(3)

        Cloud.addSale(
            SaleEntity(
                productId = product.id,
                productName = product.name,
                category = product.category,
                unitPrice = product.price,
                quantity = quantity,
                totalAmount = product.price * quantity,
                dateLabel = dateText.ifBlank { "14 Des 2026" },
                dayLabel = dayShort
            )
        )
    }

    fun addProduct(name: String, category: String, price: Long) {
        if (name.isBlank() || price <= 0L) return
        Cloud.addProduct(
            ProductEntity(
                name = name.trim(),
                category = category.ifBlank { "Minuman" },
                price = price,
                isActive = true
            )
        )
    }

    fun updateStoreName(newName: String) {
        Cloud.saveStoreName(newName.trim().ifBlank { "Rekit" })
    }
}
