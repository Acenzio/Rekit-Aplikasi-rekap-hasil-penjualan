package com.example.catatjualan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catatjualan.data.SaleEntity
import com.example.catatjualan.ui.theme.*

@Composable
fun BerandaScreen(
    storeName: String,
    sales: List<SaleEntity>,
    onOpenRecordSale: () -> Unit,
    onSeeAllSales: () -> Unit
) {
    val today = remember { getTodayDateKey() }
    val stats = remember(sales, today) { computeHomeStats(sales, today) }
    val latestSales = remember(sales) { sales.take(3) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text("Halo, $storeName!", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Ini ringkasan penjualan tokomu.", color = TextSecondary, fontSize = 14.sp)
        }

        // Ringkasan omzet
        AppCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    size = 32.dp,
                    containerColor = GreenSoft,
                    tint = GreenPrimary
                )
                Spacer(Modifier.width(8.dp))
                Text("Total omzet", color = TextSecondary, fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = formatRupiah(stats.totalOmzet),
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val growth = stats.growthPercent
                if (growth != null) {
                    StatusChip(
                        text = if (growth >= 0) "+$growth%" else "$growth%",
                        color = if (growth >= 0) GreenPrimary else Danger
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("vs 7 hari sebelumnya", color = TextSecondary, fontSize = 12.sp)
                } else {
                    Text(
                        text = "${stats.totalTransaksi} transaksi tercatat",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            PillButton(
                text = "Catat Penjualan",
                onClick = onOpenRecordSale,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Default.Add
            )
        }

        // Metrik
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.CalendarMonth,
                value = formatRupiah(stats.omzetHariIni),
                label = "Omzet hari ini"
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.DateRange,
                value = formatRupiah(stats.omzet7Hari),
                label = "Omzet 7 hari"
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.ReceiptLong,
                value = stats.totalTransaksi.toString(),
                label = "Transaksi"
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.ShoppingBag,
                value = stats.totalUnit.toString(),
                label = "Produk terjual"
            )
        }

        // Grafik 7 hari terakhir
        AppCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Grafik Penjualan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = "${formatDateKey(stats.last7Days.first().key)} – ${formatDateKey(stats.last7Days.last().key)}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Surface(color = GreenSoft, shape = CircleShape) {
                    Text(
                        text = "7 hari",
                        color = GreenPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            if (stats.omzet7Hari == 0L) {
                Text(
                    text = "Belum ada penjualan dalam 7 hari terakhir. Catat penjualan pertamamu hari ini!",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                val maxOmzet = stats.last7Days.maxOf { it.omzet }.coerceAtLeast(1L)
                val barMaxHeight = 96.dp
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    stats.last7Days.forEachIndexed { index, day ->
                        val isToday = index == stats.last7Days.lastIndex
                        val fraction = (day.omzet.toFloat() / maxOmzet.toFloat()).coerceIn(0.05f, 1f)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            if (day.omzet > 0L) {
                                Text(
                                    text = formatCompactRupiah(day.omzet),
                                    fontSize = 9.sp,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(2.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(barMaxHeight * fraction)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(
                                        when {
                                            day.omzet == 0L -> CardBorder
                                            isToday -> GreenPrimary
                                            else -> GreenMuted
                                        }
                                    )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = day.label,
                                fontSize = 11.sp,
                                color = if (isToday) GreenPrimary else TextSecondary,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Produk terlaris
        AppCard {
            Text("Produk Terlaris", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Berdasarkan jumlah unit terjual", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            if (stats.topProducts.isEmpty()) {
                Text("Belum ada data penjualan.", color = TextSecondary, fontSize = 13.sp)
            } else {
                stats.topProducts.forEachIndexed { index, product ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (index == 0) GreenPrimary else GreenSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                color = if (index == 0) androidx.compose.ui.graphics.Color.White else GreenPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.name,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${product.category} · ${product.qty} unit",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = formatRupiah(product.omzet),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    if (index < stats.topProducts.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = CardBorder
                        )
                    }
                }
            }
        }

        // Penjualan terbaru
        AppCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Penjualan Terbaru", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    text = "Lihat semua",
                    color = GreenPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onSeeAllSales() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            if (latestSales.isEmpty()) {
                Text("Belum ada transaksi.", color = TextSecondary, fontSize = 13.sp)
            } else {
                latestSales.forEachIndexed { index, sale ->
                    SaleRow(sale)
                    if (index < latestSales.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = CardBorder
                        )
                    }
                }
            }
        }
    }
}
