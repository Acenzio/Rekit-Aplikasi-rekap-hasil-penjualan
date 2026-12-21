package com.example.catatjualan.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.catatjualan.data.SaleEntity
import com.example.catatjualan.ui.theme.*

private data class SaleGroup(
    val id: String,
    val label: String,
    val key: DateKey?,
    val items: List<SaleEntity>
)

@Composable
fun PenjualanScreen(
    sales: List<SaleEntity>,
    onOpenRecordSale: () -> Unit,
    onOpenLaporan: () -> Unit,
    onOpenActions: (SaleEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val expanded = remember { mutableStateMapOf<String, Boolean>() }

    val filtered = remember(sales, query) {
        if (query.isBlank()) {
            sales
        } else {
            sales.filter {
                it.productName.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true) ||
                        it.dateLabel.contains(query, ignoreCase = true)
            }
        }
    }

    // Kelompokkan per tanggal; format tanggal yang berbeda tetapi sama tetap satu grup.
    val groups = remember(filtered) {
        filtered
            .groupBy { sale -> parseDateLabel(sale.dateLabel)?.toIsoString() ?: ("raw:" + sale.dateLabel) }
            .map { (id, items) ->
                val key = parseDateLabel(items.first().dateLabel)
                SaleGroup(
                    id = id,
                    label = key?.let { formatDateKey(it) } ?: items.first().dateLabel,
                    key = key,
                    items = items
                )
            }
            .sortedWith(compareByDescending<SaleGroup> { it.key ?: DateKey(0, 0, 0) })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeading(
            title = "Riwayat Transaksi",
            subtitle = "${sales.size} transaksi tercatat"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PillButton(
                text = "Catat Penjualan",
                onClick = onOpenRecordSale,
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Add
            )
            OutlinedPillButton(
                text = "Laporan",
                onClick = onOpenLaporan,
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Assessment
            )
        }

        SearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Cari produk, kategori, atau tanggal"
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (groups.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        icon = Icons.Outlined.ReceiptLong,
                        title = if (query.isBlank()) "Belum ada transaksi" else "Tidak ditemukan",
                        message = if (query.isBlank()) {
                            "Ketuk \"Catat Penjualan\" untuk menambahkan transaksi pertama."
                        } else {
                            "Coba kata kunci lain."
                        }
                    )
                }
            }

            groups.forEachIndexed { index, group ->
                val isOpen = query.isNotBlank() || (expanded[group.id] ?: (index == 0))
                val groupTotal = group.items.sumOf { it.totalAmount }

                item(key = "group-${group.id}") {
                    GroupHeader(
                        title = group.label,
                        subtitle = "${group.items.size} transaksi · ${formatRupiah(groupTotal)}",
                        expanded = isOpen,
                        onToggle = { expanded[group.id] = !isOpen },
                        leading = {
                            IconBadge(
                                icon = Icons.Outlined.CalendarMonth,
                                size = 36.dp,
                                containerColor = GreenSoft,
                                tint = GreenPrimary
                            )
                        }
                    )
                }

                if (isOpen) {
                    items(group.items, key = { it.id }) { sale ->
                        ItemCard(
                            icon = categoryIcon(sale.category),
                            title = sale.productName,
                            subtitle = "${sale.category} · ${formatRupiah(sale.unitPrice)}/unit",
                            chipText = "${sale.quantity} unit",
                            trailing = formatRupiah(sale.totalAmount),
                            actionLabel = "Edit",
                            onAction = { onOpenActions(sale) }
                        )
                    }
                }
            }
        }
    }
}
