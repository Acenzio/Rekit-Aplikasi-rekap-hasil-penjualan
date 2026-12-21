package com.example.catatjualan.ui

import com.example.catatjualan.data.SaleEntity

data class DayTotal(
    val key: DateKey,
    val label: String,
    val omzet: Long
)

data class TopProduct(
    val name: String,
    val category: String,
    val qty: Int,
    val omzet: Long
)

data class HomeStats(
    val totalOmzet: Long,
    val totalTransaksi: Int,
    val totalUnit: Int,
    val omzetHariIni: Long,
    val last7Days: List<DayTotal>,
    val omzet7Hari: Long,
    /** Persentase perubahan omzet 7 hari terakhir dibanding 7 hari sebelumnya. Null jika tidak bisa dihitung. */
    val growthPercent: Int?,
    val topProducts: List<TopProduct>
)

fun computeHomeStats(sales: List<SaleEntity>, today: DateKey): HomeStats {
    val dated: List<Pair<SaleEntity, DateKey>> = sales.mapNotNull { sale ->
        parseDateLabel(sale.dateLabel)?.let { sale to it }
    }

    val last7 = (6 downTo 0).map { offset ->
        val day = addDays(today, -offset)
        DayTotal(
            key = day,
            label = dayShortLabel(day),
            omzet = dated.filter { it.second == day }.sumOf { it.first.totalAmount }
        )
    }
    val omzet7 = last7.sumOf { it.omzet }

    val previousDays = (13 downTo 7).map { addDays(today, -it) }.toSet()
    val omzetPrevious7 = dated
        .filter { it.second in previousDays }
        .sumOf { it.first.totalAmount }

    val growth = if (omzetPrevious7 > 0L) {
        (((omzet7 - omzetPrevious7) * 100L) / omzetPrevious7).toInt()
    } else {
        null
    }

    val top = sales
        .groupBy { it.productName to it.category }
        .map { (key, items) ->
            TopProduct(
                name = key.first,
                category = key.second,
                qty = items.sumOf { it.quantity },
                omzet = items.sumOf { it.totalAmount }
            )
        }
        .sortedWith(compareByDescending<TopProduct> { it.qty }.thenByDescending { it.omzet })
        .take(3)

    return HomeStats(
        totalOmzet = sales.sumOf { it.totalAmount },
        totalTransaksi = sales.size,
        totalUnit = sales.sumOf { it.quantity },
        omzetHariIni = last7.last().omzet,
        last7Days = last7,
        omzet7Hari = omzet7,
        growthPercent = growth,
        topProducts = top
    )
}
