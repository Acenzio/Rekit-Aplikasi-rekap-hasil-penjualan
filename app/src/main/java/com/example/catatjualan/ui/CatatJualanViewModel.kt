package com.example.catatjualan.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatjualan.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CatatJualanUiState(
    val storeName: String = "Rekit",
    val products: List<ProductEntity> = emptyList(),
    val sales: List<SaleEntity> = emptyList()
)

class CatatJualanViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).dao()

    val uiState: StateFlow<CatatJualanUiState> = combine(
        dao.observeStoreSettings(),
        dao.observeProducts(),
        dao.observeSales()
    ) { settings, products, sales ->
        CatatJualanUiState(
            storeName = settings?.storeName?.ifBlank { "Rekit" } ?: "Rekit",
            products = products,
            sales = sales
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CatatJualanUiState()
    )

    init {
        viewModelScope.launch {
            val currentProducts = dao.observeProducts().first()
            if (currentProducts.isEmpty()) {
                seedProducts.forEach { dao.insertProduct(it) }
                seedSales.forEach { dao.insertSale(it) }
                dao.saveStoreSettings(StoreSettingsEntity(storeName = "Rekit"))
            }
        }
    }

    fun recordSale(product: ProductEntity, quantity: Int, dateText: String) {
        if (quantity <= 0) return
        val dayShort = SimpleDateFormat("EEE", Locale.forLanguageTag("id-ID"))
            .format(Date())
            .replaceFirstChar { it.uppercase() }
            .take(3)

        viewModelScope.launch {
            dao.insertSale(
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
    }

    fun addProduct(name: String, category: String, price: Long) {
        if (name.isBlank() || price <= 0L) return
        viewModelScope.launch {
            dao.insertProduct(
                ProductEntity(
                    name = name.trim(),
                    category = category.ifBlank { "Minuman" },
                    price = price,
                    isActive = true
                )
            )
        }
    }

    fun updateStoreName(newName: String) {
        val cleanName = newName.trim().ifBlank { "Rekit" }
        viewModelScope.launch {
            dao.saveStoreSettings(StoreSettingsEntity(storeName = cleanName))
        }
    }
}
