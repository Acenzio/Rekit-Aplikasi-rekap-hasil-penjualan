@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.catatjualan.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catatjualan.data.ProductEntity
import com.example.catatjualan.data.SaleEntity
import com.example.catatjualan.ui.theme.*

/**
 * Form catat penjualan baru ([sale] = null) atau edit transaksi yang sudah ada.
 * [products] adalah daftar produk aktif.
 */
@Composable
fun SaleFormSheet(
    sale: SaleEntity?,
    products: List<ProductEntity>,
    onDismiss: () -> Unit,
    onSave: (ProductEntity, Int, String) -> Unit
) {
    // Saat edit, produk transaksi tetap muncul dengan harga saat transaksi dibuat.
    val options = remember(sale, products) {
        if (sale == null) {
            products
        } else {
            val current = ProductEntity(
                id = sale.productId,
                name = sale.productName,
                category = sale.category,
                price = sale.unitPrice,
                isActive = true
            )
            listOf(current) + products.filter { it.id != sale.productId }
        }
    }

    var selectedProduct by remember(options) { mutableStateOf(options.first()) }
    var productMenuOpen by remember { mutableStateOf(false) }
    var qtyText by remember(sale) { mutableStateOf(sale?.quantity?.toString() ?: "1") }
    var dateLabel by remember(sale) {
        mutableStateOf(sale?.dateLabel ?: formatDateKey(getTodayDateKey()))
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val qty = qtyText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val total = selectedProduct.price * qty
    val isEditing = sale != null

    AppSheet(onDismiss = onDismiss) {
        SheetHeader(
            title = if (isEditing) "Edit Transaksi" else "Catat Penjualan",
            onClose = onDismiss
        )

        LabeledField(label = "Produk") {
            ExposedDropdownMenuBox(
                expanded = productMenuOpen,
                onExpandedChange = { productMenuOpen = !productMenuOpen }
            ) {
                OutlinedTextField(
                    value = "${selectedProduct.name} · ${formatRupiah(selectedProduct.price)}",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productMenuOpen) },
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors(),
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = productMenuOpen,
                    onDismissRequest = { productMenuOpen = false }
                ) {
                    options.forEach { product ->
                        DropdownMenuItem(
                            text = { Text("${product.name} · ${formatRupiah(product.price)}") },
                            onClick = {
                                selectedProduct = product
                                productMenuOpen = false
                            }
                        )
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                LabeledField(label = "Jumlah") {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }.take(6) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                LabeledField(label = "Tanggal") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showDatePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, ButtonBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dateLabel,
                                fontSize = 15.sp,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = "Pilih tanggal",
                                tint = GreenPrimary
                            )
                        }
                    }
                }
            }
        }

        Surface(
            color = GreenSoft,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total penjualan", fontWeight = FontWeight.SemiBold)
                Text(
                    text = formatRupiah(total),
                    color = GreenDark,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedPillButton(
                text = "Batal",
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            )
            PillButton(
                text = "Simpan",
                onClick = { onSave(selectedProduct, qty, dateLabel) },
                enabled = qty > 0,
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showDatePicker) {
        val initialMillis = dateKeyToUtcMillis(parseDateLabel(dateLabel) ?: getTodayDateKey())
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            dateLabel = formatDateKey(utcMillisToDateKey(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

/** Form tambah produk ([product] = null) atau edit produk yang sudah ada. */
@Composable
fun ProductFormSheet(
    product: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, price: Long, isActive: Boolean) -> Unit
) {
    var name by remember(product) { mutableStateOf(product?.name ?: "") }
    var category by remember(product) { mutableStateOf(product?.category ?: "Minuman") }
    var priceText by remember(product) { mutableStateOf(product?.price?.toString() ?: "") }
    var isActive by remember(product) { mutableStateOf(product?.isActive ?: true) }

    val parsedPrice = priceText.toLongOrNull() ?: 0L
    val canSave = name.isNotBlank() && category.isNotBlank() && parsedPrice > 0L

    AppSheet(onDismiss = onDismiss) {
        SheetHeader(
            title = if (product == null) "Tambah Produk" else "Edit Produk",
            onClose = onDismiss
        )

        LabeledField(label = "Nama produk") {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        LabeledField(label = "Kategori") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Minuman", "Makanan").forEach { option ->
                    FilterPill(
                        label = option,
                        selected = category.trim().equals(option, ignoreCase = true),
                        onClick = { category = option }
                    )
                }
            }
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                singleLine = true,
                placeholder = { Text("Atau ketik kategori lain", color = TextSecondary) },
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        LabeledField(label = "Harga (Rp)") {
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it.filter { ch -> ch.isDigit() }.take(12) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Produk baru selalu aktif; status hanya bisa diubah saat edit.
        if (product != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isActive) "Status: Aktif" else "Status: Nonaktif",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Produk nonaktif tidak muncul saat mencatat penjualan.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = isActive,
                    onCheckedChange = { isActive = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = GreenPrimary
                    )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedPillButton(
                text = "Batal",
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            )
            PillButton(
                text = "Simpan",
                onClick = { onSave(name.trim(), category.trim(), parsedPrice, isActive) },
                enabled = canSave,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
