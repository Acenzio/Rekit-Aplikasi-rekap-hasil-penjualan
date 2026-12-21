package com.example.catatjualan.ui

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catatjualan.data.SaleEntity
import com.example.catatjualan.ui.theme.*
import java.util.Locale

private enum class LaporanFilterMode(val label: String) {
    BULAN("Bulan"),
    TANGGAL("Tanggal"),
    RENTANG("Rentang"),
    SEMUA("Semua")
}

private data class ProductRecapRow(
    val name: String,
    val category: String,
    val transactionCount: Int,
    val totalQty: Int,
    val totalOmzet: Long
)

private data class DailyRecapRow(
    val dateLabel: String,
    val parsedKey: DateKey?,
    val transactionCount: Int,
    val totalQty: Int,
    val totalOmzet: Long
)

@Composable
fun LaporanScreen(
    storeName: String,
    sales: List<SaleEntity>
) {
    val context = LocalContext.current
    val todayKey = remember { getTodayDateKey() }

    val parsedSales = remember(sales) {
        sales.map { it to parseDateLabel(it.dateLabel) }
    }
    val datesWithSales = remember(parsedSales) {
        parsedSales.mapNotNull { it.second }.toSet()
    }
    val initialFocusDate = remember(datesWithSales) {
        datesWithSales.maxOrNull() ?: todayKey
    }

    var filterMode by remember { mutableStateOf(LaporanFilterMode.BULAN) }
    var displayYear by remember { mutableIntStateOf(initialFocusDate.year) }
    var displayMonth by remember { mutableIntStateOf(initialFocusDate.month) }
    var selectedDate by remember { mutableStateOf(initialFocusDate) }
    var rangeStart by remember { mutableStateOf<DateKey?>(null) }
    var rangeEnd by remember { mutableStateOf<DateKey?>(null) }
    var calendarExpanded by remember { mutableStateOf(true) }

    val currentStart = rangeStart
    val currentEnd = rangeEnd

    val filteredSales = remember(parsedSales, filterMode, displayYear, displayMonth, selectedDate, currentStart, currentEnd) {
        when (filterMode) {
            LaporanFilterMode.SEMUA -> parsedSales.map { it.first }
            LaporanFilterMode.BULAN -> parsedSales
                .filter { (_, date) -> date != null && date.year == displayYear && date.month == displayMonth }
                .map { it.first }
            LaporanFilterMode.TANGGAL -> parsedSales
                .filter { (_, date) -> date == selectedDate }
                .map { it.first }
            LaporanFilterMode.RENTANG -> when {
                currentStart != null && currentEnd != null -> parsedSales
                    .filter { (_, date) -> date != null && date >= currentStart && date <= currentEnd }
                    .map { it.first }
                currentStart != null -> parsedSales
                    .filter { (_, date) -> date == currentStart }
                    .map { it.first }
                else -> parsedSales.map { it.first }
            }
        }
    }

    val periodLabel = when (filterMode) {
        LaporanFilterMode.SEMUA -> "Semua Transaksi"
        LaporanFilterMode.BULAN -> formatMonthYear(displayYear, displayMonth)
        LaporanFilterMode.TANGGAL -> formatDateKey(selectedDate)
        LaporanFilterMode.RENTANG -> when {
            currentStart != null && currentEnd != null -> "${formatDateKey(currentStart)} – ${formatDateKey(currentEnd)}"
            currentStart != null -> "${formatDateKey(currentStart)} (pilih akhir)"
            else -> "Semua (pilih rentang)"
        }
    }

    val periodFileSuffix = when (filterMode) {
        LaporanFilterMode.SEMUA -> "semua"
        LaporanFilterMode.BULAN -> "${displayYear}-${(displayMonth + 1).toString().padStart(2, '0')}"
        LaporanFilterMode.TANGGAL -> selectedDate.toIsoString()
        LaporanFilterMode.RENTANG -> when {
            currentStart != null && currentEnd != null -> "${currentStart.toIsoString()}_sd_${currentEnd.toIsoString()}"
            currentStart != null -> currentStart.toIsoString()
            else -> "semua"
        }
    }

    val totalOmzet = filteredSales.sumOf { it.totalAmount }
    val totalTransaksi = filteredSales.size
    val totalUnit = filteredSales.sumOf { it.quantity }

    val productRecap = remember(filteredSales) {
        filteredSales
            .groupBy { it.productName to it.category }
            .map { (key, items) ->
                ProductRecapRow(
                    name = key.first,
                    category = key.second,
                    transactionCount = items.size,
                    totalQty = items.sumOf { it.quantity },
                    totalOmzet = items.sumOf { it.totalAmount }
                )
            }
            .sortedByDescending { it.totalOmzet }
    }

    val dailyRecap = remember(filteredSales) {
        filteredSales
            .groupBy { it.dateLabel }
            .map { (dateLabel, items) ->
                DailyRecapRow(
                    dateLabel = dateLabel,
                    parsedKey = parseDateLabel(dateLabel),
                    transactionCount = items.size,
                    totalQty = items.sumOf { it.quantity },
                    totalOmzet = items.sumOf { it.totalAmount }
                )
            }
            .sortedWith(
                compareByDescending<DailyRecapRow> { it.parsedKey ?: DateKey(0, 0, 0) }
                    .thenByDescending { it.dateLabel }
            )
    }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            try {
                val csvContent = buildLaporanCsv(
                    storeName = storeName,
                    periodLabel = periodLabel,
                    sales = filteredSales
                )
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.bufferedWriter(Charsets.UTF_8).use { writer ->
                        writer.write(csvContent)
                    }
                } ?: throw IllegalStateException("Tidak dapat membuka file tujuan.")
                Toast.makeText(context, "Laporan CSV berhasil disimpan.", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Gagal menyimpan CSV: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val safeStoreSlug = storeName
        .lowercase(Locale.ROOT)
        .replace(Regex("[^a-z0-9]+"), "-")
        .trim('-')
        .ifBlank { "toko" }
    val suggestedCsvName = "laporan-penjualan-$safeStoreSlug-$periodFileSuffix.csv"

    val onCalendarDateClick: (DateKey) -> Unit = { clicked ->
        when (filterMode) {
            LaporanFilterMode.RENTANG -> {
                val start = rangeStart
                val end = rangeEnd
                if (start == null || end != null) {
                    rangeStart = clicked
                    rangeEnd = null
                } else if (clicked < start) {
                    rangeEnd = start
                    rangeStart = clicked
                } else {
                    rangeEnd = clicked
                }
            }
            LaporanFilterMode.BULAN -> {
                selectedDate = clicked
                filterMode = LaporanFilterMode.TANGGAL
            }
            LaporanFilterMode.TANGGAL, LaporanFilterMode.SEMUA -> {
                selectedDate = clicked
                filterMode = LaporanFilterMode.TANGGAL
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            ScreenHeading(
                title = "Rekap & Laporan"
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LaporanFilterMode.entries.forEach { mode ->
                    FilterPill(
                        label = mode.label,
                        selected = filterMode == mode,
                        onClick = { filterMode = mode }
                    )
                }
            }
        }

        if (filterMode != LaporanFilterMode.SEMUA) {
            item {
                AppCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { calendarExpanded = !calendarExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(
                                icon = Icons.Outlined.CalendarMonth,
                                size = 32.dp,
                                containerColor = GreenSoft,
                                tint = GreenPrimary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Kalender Laporan", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Icon(
                            imageVector = if (calendarExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    }

                    if (calendarExpanded) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    val (y, m) = shiftMonth(displayYear, displayMonth, -1)
                                    displayYear = y
                                    displayMonth = m
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "Bulan sebelumnya")
                            }
                            Text(
                                text = formatMonthYear(displayYear, displayMonth),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            IconButton(
                                onClick = {
                                    val (y, m) = shiftMonth(displayYear, displayMonth, 1)
                                    displayYear = y
                                    displayMonth = m
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "Bulan berikutnya")
                            }
                        }

                        val weekHeaders = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekHeaders.forEach { dayName ->
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayName,
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        val daysInMonth = getDaysInMonth(displayYear, displayMonth)
                        val firstOffset = getFirstDayOffsetMonday(displayYear, displayMonth)
                        val totalCells = firstOffset + daysInMonth
                        val rowCount = (totalCells + 6) / 7

                        for (row in 0 until rowCount) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (col in 0 until 7) {
                                    val dayNum = row * 7 + col - firstOffset + 1
                                    if (dayNum !in 1..daysInMonth) {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                        )
                                    } else {
                                        val cellKey = DateKey(displayYear, displayMonth, dayNum)
                                        val hasSales = cellKey in datesWithSales
                                        val isSelected = when (filterMode) {
                                            LaporanFilterMode.TANGGAL -> cellKey == selectedDate
                                            LaporanFilterMode.RENTANG -> cellKey == currentStart || cellKey == currentEnd
                                            else -> false
                                        }
                                        val isInRange = filterMode == LaporanFilterMode.RENTANG &&
                                                currentStart != null && currentEnd != null &&
                                                cellKey > currentStart && cellKey < currentEnd
                                        val isToday = cellKey == todayKey

                                        val bgColor = when {
                                            isSelected -> GreenPrimary
                                            isInRange -> GreenSoft
                                            else -> Color.Transparent
                                        }
                                        val textColor = when {
                                            isSelected -> Color.White
                                            isToday -> GreenPrimary
                                            else -> Ink
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                                .padding(2.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(bgColor)
                                                .clickable { onCalendarDateClick(cellKey) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isSelected || isToday || hasSales) {
                                                        FontWeight.Bold
                                                    } else {
                                                        FontWeight.Normal
                                                    },
                                                    color = textColor
                                                )
                                                if (hasSales) {
                                                    Spacer(Modifier.height(2.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) Color.White else GreenPrimary)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        val hintText = when (filterMode) {
                            LaporanFilterMode.BULAN -> "Titik hijau menandakan tanggal dengan transaksi. Ketuk tanggal untuk melihat rincian harian."
                            LaporanFilterMode.TANGGAL -> "Menampilkan transaksi tanggal ${formatDateKey(selectedDate)}."
                            LaporanFilterMode.RENTANG -> when {
                                currentStart == null -> "Ketuk tanggal mulai pada kalender."
                                currentEnd == null -> "Mulai: ${formatDateKey(currentStart)} · Ketuk tanggal akhir."
                                else -> "Rentang: ${formatDateKey(currentStart)} – ${formatDateKey(currentEnd)}."
                            }
                            LaporanFilterMode.SEMUA -> ""
                        }
                        if (hintText.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(hintText, fontSize = 11.sp, color = TextSecondary)
                        }
                    }
                }
            }
        }

        // Ringkasan periode
        item {
            AppCard {
                Text(
                    text = "Periode · $periodLabel",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = formatRupiah(totalOmzet),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column {
                        Text(
                            text = totalTransaksi.toString(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text("Transaksi", color = TextSecondary, fontSize = 12.sp)
                    }
                    Column {
                        Text(
                            text = totalUnit.toString(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text("Produk terjual", color = TextSecondary, fontSize = 12.sp)
                    }
                    if (totalTransaksi > 0) {
                        Column {
                            Text(
                                text = formatRupiah(totalOmzet / totalTransaksi),
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                            Text("Rata-rata/trx", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillButton(
                        text = "Ekspor CSV",
                        onClick = { csvLauncher.launch(suggestedCsvName) },
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Download,
                        enabled = filteredSales.isNotEmpty()
                    )
                    OutlinedPillButton(
                        text = "Bagikan",
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Laporan Penjualan $storeName")
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    buildLaporanShareText(storeName, periodLabel, filteredSales)
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan rekap"))
                        },
                        modifier = Modifier.weight(1f),
                        icon = Icons.Outlined.Share,
                        enabled = filteredSales.isNotEmpty()
                    )
                }
            }
        }

        if (productRecap.isNotEmpty()) {
            item {
                AppCard {
                    Text("Rekap per Produk", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    productRecap.forEachIndexed { index, row ->
                        val ratio = if (totalOmzet > 0L) {
                            (row.totalOmzet.toFloat() / totalOmzet.toFloat()).coerceIn(0.03f, 1f)
                        } else {
                            0f
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(row.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(
                                        text = "${row.category} · ${row.totalQty} unit · ${row.transactionCount} transaksi",
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(formatRupiah(row.totalOmzet), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(GreenSoft)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(GreenPrimary)
                                )
                            }
                        }
                        if (index < productRecap.lastIndex) {
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                }
            }
        }

        if (dailyRecap.isNotEmpty()) {
            item {
                AppCard {
                    Text("Ringkasan Harian", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(10.dp))
                    dailyRecap.forEachIndexed { idx, row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(row.dateLabel, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    text = "${row.transactionCount} transaksi · ${row.totalQty} unit",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Text(formatRupiah(row.totalOmzet), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        if (idx < dailyRecap.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 10.dp),
                                color = CardBorder
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Rincian Transaksi ($totalTransaksi)",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        if (filteredSales.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Outlined.ReceiptLong,
                    title = "Tidak ada transaksi",
                    message = "Belum ada transaksi pada periode ini."
                )
            }
        } else {
            items(filteredSales, key = { it.id }) { sale ->
                AppCard {
                    SaleRow(sale)
                }
            }
        }
    }
}
