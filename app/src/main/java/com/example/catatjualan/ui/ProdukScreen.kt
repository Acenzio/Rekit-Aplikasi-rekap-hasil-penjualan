package com.example.catatjualan.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.catatjualan.data.ProductEntity
import com.example.catatjualan.ui.theme.*
import java.util.Locale

private enum class ProdukFilter(val label: String) {
    SEMUA("Semua"),
    AKTIF("Aktif"),
    NONAKTIF("Nonaktif")
}

private data class ProductGroup(
    val id: String,
    val label: String,
    val items: List<ProductEntity>
)

@Composable
fun ProdukScreen(
    products: List<ProductEntity>,
    onOpenAddProduct: () -> Unit,
    onOpenActions: (ProductEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf(ProdukFilter.SEMUA) }
    val expanded = remember { mutableStateMapOf<String, Boolean>() }

    val activeCount = products.count { it.isActive }
    val inactiveCount = products.size - activeCount

    val filtered = remember(products, query, statusFilter) {
        products.filter { product ->
            val matchStatus = when (statusFilter) {
                ProdukFilter.SEMUA -> true
                ProdukFilter.AKTIF -> product.isActive
                ProdukFilter.NONAKTIF -> !product.isActive
            }
            val matchQuery = query.isBlank() ||
                    product.name.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true)
            matchStatus && matchQuery
        }
    }

    val groups = remember(filtered) {
        filtered
            .groupBy { it.category.trim().lowercase(Locale.ROOT) }
            .map { (id, items) ->
                ProductGroup(
                    id = id,
                    label = items.first().category.trim().ifBlank { "Tanpa kategori" },
                    items = items
                )
            }
            .sortedBy { it.label.lowercase(Locale.ROOT) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeading(
            title = "Katalog Produk",
            subtitle = "${products.size} produk · $activeCount aktif",
            trailing = {
                PillButton(
                    text = "Tambah",
                    onClick = onOpenAddProduct,
                    icon = Icons.Default.Add
                )
            }
        )

        SearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Cari nama atau kategori produk"
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProdukFilter.entries.forEach { filter ->
                val count = when (filter) {
                    ProdukFilter.SEMUA -> products.size
                    ProdukFilter.AKTIF -> activeCount
                    ProdukFilter.NONAKTIF -> inactiveCount
                }
                FilterPill(
                    label = "${filter.label} ($count)",
                    selected = statusFilter == filter,
                    onClick = { statusFilter = filter }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (groups.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        icon = Icons.Outlined.Inventory2,
                        title = if (products.isEmpty()) "Belum ada produk" else "Tidak ditemukan",
                        message = if (products.isEmpty()) {
                            "Ketuk \"Tambah\" untuk menambahkan produk pertamamu."
                        } else {
                            "Coba kata kunci atau filter lain."
                        }
                    )
                }
            }

            groups.forEach { group ->
                val isOpen = query.isNotBlank() || (expanded[group.id] ?: true)

                item(key = "group-${group.id}") {
                    GroupHeader(
                        title = group.label,
                        subtitle = "${group.items.size} produk",
                        expanded = isOpen,
                        onToggle = { expanded[group.id] = !isOpen },
                        leading = {
                            IconBadge(
                                icon = categoryIcon(group.label),
                                size = 36.dp,
                                containerColor = GreenSoft,
                                tint = GreenPrimary
                            )
                        }
                    )
                }

                if (isOpen) {
                    items(group.items, key = { it.id }) { product ->
                        ItemCard(
                            icon = categoryIcon(product.category),
                            title = product.name,
                            subtitle = product.category.trim().ifBlank { "Tanpa kategori" },
                            chipText = if (product.isActive) "Aktif" else "Nonaktif",
                            chipColor = if (product.isActive) GreenPrimary else Neutral,
                            trailing = formatRupiah(product.price),
                            dimmed = !product.isActive,
                            actionLabel = "Edit",
                            onAction = { onOpenActions(product) }
                        )
                    }
                }
            }
        }
    }
}
