package com.example.catatjualan.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.catatjualan.data.AppDatabase
import com.example.catatjualan.data.ProductEntity
import com.example.catatjualan.data.SaleEntity
import com.example.catatjualan.data.StoreSettingsEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

data class CatatJualanUiState(
    val products: List<ProductEntity> = emptyList(),
    val sales: List<SaleEntity> = emptyList(),
    val storeName: String = "Rekit"
)

class CatatJualanViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).dao()

    val uiState: StateFlow<CatatJualanUiState> = combine(
        dao.observeProducts(),
        dao.observeSales(),
        dao.observeStoreSettings()
    ) { products, sales, storeSettings ->
        CatatJualanUiState(
            products = products,
            sales = sales,
            storeName = storeSettings?.storeName ?: "Rekit"
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CatatJualanUiState()
    )

    init {
        viewModelScope.launch {
            val products = dao.observeProducts().first()
            if (products.isEmpty()) {
                seedProducts.forEach { dao.insertProduct(it) }
            }
            val sales = dao.observeSales().first()
            if (sales.isEmpty()) {
                seedSales.forEach { dao.insertSale(it) }
            } else {
                consolidateDuplicateSales(sales)
            }
        }
    }

    private suspend fun consolidateDuplicateSales(salesList: List<SaleEntity>) {
        val grouped = salesList.groupBy { sale ->
            val dateKey = parseDateLabel(sale.dateLabel)?.toIsoString() ?: sale.dateLabel.trim().lowercase(Locale.ROOT)
            val prodKey = if (sale.productId > 0) "id:${sale.productId}" else "name:${sale.productName.trim().lowercase(Locale.ROOT)}"
            "$dateKey|$prodKey"
        }
        for ((_, group) in grouped) {
            if (group.size > 1) {
                val primary = group.maxByOrNull { it.timestamp } ?: group.first()
                val totalQty = group.sumOf { it.quantity }
                val newTotalAmount = primary.unitPrice * totalQty
                val updated = primary.copy(
                    quantity = totalQty,
                    totalAmount = newTotalAmount
                )
                dao.updateSale(updated)
                group.filter { it.id != primary.id }.forEach { duplicate ->
                    dao.deleteSale(duplicate)
                }
            }
        }
    }

    fun updateStoreName(newStoreName: String) {
        viewModelScope.launch {
            dao.saveStoreSettings(StoreSettingsEntity(id = 1, storeName = newStoreName))
        }
    }

    fun recordSale(product: ProductEntity, quantity: Int, dateLabel: String) {
        viewModelScope.launch {
            val sales = dao.observeSales().first()
            val targetKey = parseDateLabel(dateLabel)
            val existingSale = sales.find { sale ->
                val sameProduct = (sale.productId == product.id && product.id > 0) ||
                        sale.productName.equals(product.name, ignoreCase = true)
                val sameDate = if (targetKey != null) {
                    parseDateLabel(sale.dateLabel) == targetKey
                } else {
                    sale.dateLabel.trim().equals(dateLabel.trim(), ignoreCase = true)
                }
                sameProduct && sameDate
            }

            if (existingSale != null) {
                val updatedQty = existingSale.quantity + quantity
                val updatedTotal = product.price * updatedQty
                val updatedSale = existingSale.copy(
                    productId = product.id,
                    productName = product.name,
                    category = product.category,
                    unitPrice = product.price,
                    quantity = updatedQty,
                    totalAmount = updatedTotal,
                    dateLabel = dateLabel,
                    dayLabel = getDayLabel(dateLabel),
                    timestamp = System.currentTimeMillis()
                )
                dao.updateSale(updatedSale)
            } else {
                val totalAmount = product.price * quantity
                val dayLabel = getDayLabel(dateLabel)
                val sale = SaleEntity(
                    productId = product.id,
                    productName = product.name,
                    category = product.category,
                    unitPrice = product.price,
                    quantity = quantity,
                    totalAmount = totalAmount,
                    dateLabel = dateLabel,
                    dayLabel = dayLabel,
                    timestamp = System.currentTimeMillis()
                )
                dao.insertSale(sale)
            }
        }
    }

    fun addProduct(name: String, category: String, price: Long) {
        viewModelScope.launch {
            val product = ProductEntity(
                name = name,
                category = category,
                price = price,
                isActive = true
            )
            dao.insertProduct(product)
        }
    }

    fun updateProduct(product: ProductEntity, name: String, category: String, price: Long, isActive: Boolean) {
        viewModelScope.launch {
            val updated = product.copy(
                name = name,
                category = category,
                price = price,
                isActive = isActive
            )
            dao.updateProduct(updated)
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            dao.deleteProduct(product)
        }
    }

    /** Dipakai tombol "Urungkan" setelah produk dihapus; id lama dipertahankan. */
    fun restoreProduct(product: ProductEntity) {
        viewModelScope.launch {
            dao.insertProduct(product)
        }
    }

    fun updateSale(sale: SaleEntity, product: ProductEntity, quantity: Int, dateLabel: String) {
        viewModelScope.launch {
            val sales = dao.observeSales().first()
            val targetKey = parseDateLabel(dateLabel)
            val existingSale = sales.find { existing ->
                existing.id != sale.id && (
                    ((existing.productId == product.id && product.id > 0) ||
                        existing.productName.equals(product.name, ignoreCase = true)) &&
                    if (targetKey != null) parseDateLabel(existing.dateLabel) == targetKey
                    else existing.dateLabel.trim().equals(dateLabel.trim(), ignoreCase = true)
                )
            }

            if (existingSale != null) {
                val updatedQty = existingSale.quantity + quantity
                val updatedTotal = product.price * updatedQty
                val updatedSale = existingSale.copy(
                    productId = product.id,
                    productName = product.name,
                    category = product.category,
                    unitPrice = product.price,
                    quantity = updatedQty,
                    totalAmount = updatedTotal,
                    dateLabel = dateLabel,
                    dayLabel = getDayLabel(dateLabel),
                    timestamp = System.currentTimeMillis()
                )
                dao.updateSale(updatedSale)
                dao.deleteSale(sale)
            } else {
                val updated = sale.copy(
                    productId = product.id,
                    productName = product.name,
                    category = product.category,
                    unitPrice = product.price,
                    quantity = quantity,
                    totalAmount = product.price * quantity,
                    dateLabel = dateLabel,
                    dayLabel = getDayLabel(dateLabel)
                )
                dao.updateSale(updated)
            }
        }
    }

    fun deleteSale(sale: SaleEntity) {
        viewModelScope.launch {
            dao.deleteSale(sale)
        }
    }

    /** Dipakai tombol "Urungkan" setelah transaksi dihapus; id dan timestamp lama dipertahankan. */
    fun restoreSale(sale: SaleEntity) {
        viewModelScope.launch {
            dao.insertSale(sale)
        }
    }

    private fun getDayLabel(dateLabel: String): String {
        val dateKey = parseDateLabel(dateLabel)
        val cal = Calendar.getInstance()
        if (dateKey != null) {
            cal.set(dateKey.year, dateKey.month, dateKey.day)
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Sen"
            Calendar.TUESDAY -> "Sel"
            Calendar.WEDNESDAY -> "Rab"
            Calendar.THURSDAY -> "Kam"
            Calendar.FRIDAY -> "Jum"
            Calendar.SATURDAY -> "Sab"
            Calendar.SUNDAY -> "Min"
            else -> "Sen"
        }
    }
}


data class DateKey(
    val year: Int,
    val month: Int, // 0..11 (Calendar.JANUARY .. Calendar.DECEMBER)
    val day: Int    // 1..31
) : Comparable<DateKey> {
    override fun compareTo(other: DateKey): Int {
        return compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
    }

    fun toIsoString(): String {
        val m = (month + 1).toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        return "$year-$m-$d"
    }
}

private val monthShortNamesId = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

private val monthFullNamesId = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

private fun parseMonthToken(token: String): Int? {
    val clean = token.trim().lowercase(Locale.ROOT).trimEnd('.')
    return when {
        clean.startsWith("jan") -> Calendar.JANUARY
        clean.startsWith("feb") -> Calendar.FEBRUARY
        clean.startsWith("mar") -> Calendar.MARCH
        clean.startsWith("apr") -> Calendar.APRIL
        clean == "mei" || clean == "may" -> Calendar.MAY
        clean.startsWith("jun") -> Calendar.JUNE
        clean.startsWith("jul") -> Calendar.JULY
        clean.startsWith("agu") || clean.startsWith("agt") || clean.startsWith("aug") -> Calendar.AUGUST
        clean.startsWith("sep") -> Calendar.SEPTEMBER
        clean.startsWith("okt") || clean.startsWith("oct") -> Calendar.OCTOBER
        clean.startsWith("nov") -> Calendar.NOVEMBER
        clean.startsWith("des") || clean.startsWith("dec") -> Calendar.DECEMBER
        else -> null
    }
}

private fun isValidDate(year: Int, month: Int, day: Int): Boolean {
    if (year !in 1970..2100 || month !in 0..11 || day < 1) return false
    val cal = Calendar.getInstance().apply {
        clear()
        set(year, month, 1)
    }
    return day <= cal.getActualMaximum(Calendar.DAY_OF_MONTH)
}

fun parseDateLabel(raw: String): DateKey? {
    val text = raw.trim()
    if (text.isEmpty()) return null

    // Format: "14 Des 2026" atau "14 Desember 2026"
    val spaceParts = text.split(Regex("\\s+"))
    if (spaceParts.size == 3) {
        val day = spaceParts[0].toIntOrNull()
        val month = parseMonthToken(spaceParts[1])
        val year = spaceParts[2].toIntOrNull()
        if (day != null && month != null && year != null && isValidDate(year, month, day)) {
            return DateKey(year, month, day)
        }
    }

    // Format: "2026-12-14"
    val isoMatch = Regex("^(\\d{4})-(\\d{1,2})-(\\d{1,2})$").matchEntire(text)
    if (isoMatch != null) {
        val year = isoMatch.groupValues[1].toIntOrNull()
        val month = isoMatch.groupValues[2].toIntOrNull()?.minus(1)
        val day = isoMatch.groupValues[3].toIntOrNull()
        if (year != null && month != null && day != null && isValidDate(year, month, day)) {
            return DateKey(year, month, day)
        }
    }

    // Format: "14/12/2026" atau "14-12-2026"
    val slashMatch = Regex("^(\\d{1,2})[/-](\\d{1,2})[/-](\\d{4})$").matchEntire(text)
    if (slashMatch != null) {
        val day = slashMatch.groupValues[1].toIntOrNull()
        val month = slashMatch.groupValues[2].toIntOrNull()?.minus(1)
        val year = slashMatch.groupValues[3].toIntOrNull()
        if (year != null && month != null && day != null && isValidDate(year, month, day)) {
            return DateKey(year, month, day)
        }
    }

    return null
}

fun formatDateKey(key: DateKey): String {
    return "${key.day} ${monthShortNamesId[key.month]} ${key.year}"
}

fun formatMonthYear(year: Int, month: Int): String {
    return "${monthFullNamesId[month]} $year"
}

fun getDaysInMonth(year: Int, month: Int): Int {
    val cal = Calendar.getInstance().apply {
        clear()
        set(year, month, 1)
    }
    return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
}

/** Offset hari pertama bulan dengan Senin = 0 .. Minggu = 6. */
fun getFirstDayOffsetMonday(year: Int, month: Int): Int {
    val cal = Calendar.getInstance().apply {
        clear()
        set(year, month, 1)
    }
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0
    }
}

fun shiftMonth(year: Int, month: Int, delta: Int): Pair<Int, Int> {
    val cal = Calendar.getInstance().apply {
        clear()
        set(year, month, 1)
        add(Calendar.MONTH, delta)
    }
    return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
}

fun getTodayDateKey(): DateKey {
    val cal = Calendar.getInstance()
    return DateKey(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH),
        day = cal.get(Calendar.DAY_OF_MONTH)
    )
}

private fun escapeCsv(value: String): String {
    val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
    val escaped = value.replace("\"", "\"\"")
    return if (needsQuotes) "\"$escaped\"" else escaped
}

fun buildLaporanCsv(
    storeName: String,
    periodLabel: String,
    sales: List<SaleEntity>
): String {
    val sb = StringBuilder()
    // UTF-8 BOM agar rapi saat dibuka di Microsoft Excel atau Google Sheets
    sb.append('\uFEFF')
    sb.append("Laporan Penjualan - ").append(escapeCsv(storeName)).append("\r\n")
    sb.append("Periode,").append(escapeCsv(periodLabel)).append("\r\n")
    sb.append("\r\n")

    sb.append("Tanggal,Hari,Produk,Kategori,Harga Satuan (Rp),Jumlah,Total (Rp)\r\n")
    sales.forEach { sale ->
        sb.append(escapeCsv(sale.dateLabel)).append(',')
        sb.append(escapeCsv(sale.dayLabel)).append(',')
        sb.append(escapeCsv(sale.productName)).append(',')
        sb.append(escapeCsv(sale.category)).append(',')
        sb.append(sale.unitPrice).append(',')
        sb.append(sale.quantity).append(',')
        sb.append(sale.totalAmount).append("\r\n")
    }

    sb.append("\r\n")
    sb.append("Ringkasan\r\n")
    sb.append("Total Transaksi,").append(sales.size).append("\r\n")
    sb.append("Total Produk Terjual,").append(sales.sumOf { it.quantity }).append("\r\n")
    sb.append("Total Omzet (Rp),").append(sales.sumOf { it.totalAmount }).append("\r\n")

    val recapByProduct = sales
        .groupBy { it.productName to it.category }
        .map { (key, list) ->
            Triple(key.first, key.second, list.sumOf { it.quantity } to list.sumOf { it.totalAmount })
        }
        .sortedByDescending { it.third.second }

    if (recapByProduct.isNotEmpty()) {
        sb.append("\r\n")
        sb.append("Rekap per Produk,Kategori,Total Unit,Total Omzet (Rp)\r\n")
        recapByProduct.forEach { (name, category, totals) ->
            sb.append(escapeCsv(name)).append(',')
            sb.append(escapeCsv(category)).append(',')
            sb.append(totals.first).append(',')
            sb.append(totals.second).append("\r\n")
        }
    }

    return sb.toString()
}
