package com.example.catatjualan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatjualan.data.ProductEntity
import com.example.catatjualan.data.SaleEntity
import com.example.catatjualan.ui.*

private val PurplePrimary = Color(0xFF5E35B1)
private val PurpleSoftBg = Color(0xFFEDE7F6)
private val ScreenBg = Color(0xFFF9F8FC)

enum class AppTab(val label: String, val icon: ImageVector) {
    BERANDA("Beranda", Icons.Outlined.Home),
    PENJUALAN("Penjualan", Icons.Outlined.ReceiptLong),
    PRODUK("Produk", Icons.Outlined.Inventory2),
    PENGATURAN("Pengaturan", Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = PurplePrimary,
                    onPrimary = Color.White,
                    primaryContainer = PurpleSoftBg,
                    onPrimaryContainer = PurplePrimary,
                    background = ScreenBg,
                    surface = Color.White
                )
            ) {
                CatatJualanApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatJualanApp(vm: CatatJualanViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(AppTab.BERANDA) }
    var showRecordSaleSheet by remember { mutableStateOf(false) }
    var showAddProductDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ScreenBg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ScreenBg),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PurplePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = when (currentTab) {
                                AppTab.BERANDA -> "CatatJualan"
                                AppTab.PENJUALAN -> "Penjualan"
                                AppTab.PRODUK -> "Produk & Harga"
                                AppTab.PENGATURAN -> "Pengaturan"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                    }
                },
                actions = {
                    val initial = state.storeName.firstOrNull()?.uppercase() ?: "R"
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PurpleSoftBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            color = PurplePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 11.sp) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentTab) {
                AppTab.BERANDA -> BerandaScreen(
                    storeName = state.storeName,
                    sales = state.sales,
                    onOpenRecordSale = { showRecordSaleSheet = true },
                    onSeeAllSales = { currentTab = AppTab.PENJUALAN }
                )
                AppTab.PENJUALAN -> PenjualanScreen(
                    sales = state.sales,
                    onOpenRecordSale = { showRecordSaleSheet = true }
                )
                AppTab.PRODUK -> ProdukScreen(
                    products = state.products,
                    onOpenAddProduct = { showAddProductDialog = true }
                )
                AppTab.PENGATURAN -> PengaturanScreen(
                    currentStoreName = state.storeName,
                    onSaveStoreName = { vm.updateStoreName(it) }
                )
            }
        }
    }

    if (showRecordSaleSheet && state.products.isNotEmpty()) {
        ModalBottomSheet(
            onDismissRequest = { showRecordSaleSheet = false },
            containerColor = Color.White
        ) {
            CatatPenjualanSheet(
                products = state.products,
                onCancel = { showRecordSaleSheet = false },
                onSave = { product, qty, date ->
                    vm.recordSale(product, qty, date)
                    showRecordSaleSheet = false
                }
            )
        }
    }

    if (showAddProductDialog) {
        TambahProdukDialog(
            onDismiss = { showAddProductDialog = false },
            onSave = { name, category, price ->
                vm.addProduct(name, category, price)
                showAddProductDialog = false
            }
        )
    }
}

@Composable
private fun BerandaScreen(
    storeName: String,
    sales: List<SaleEntity>,
    onOpenRecordSale: () -> Unit,
    onSeeAllSales: () -> Unit
) {
    val totalOmzet = sales.sumOf { it.totalAmount }
    val totalTransaksi = sales.size
    val totalProdukTerjual = sales.sumOf { it.quantity }
    val latestSale = sales.firstOrNull()

    val days = listOf("Sel", "Rab", "Kam", "Jum", "Sab", "Min", "Sen")
    val totalsByDay = days.associateWith { day ->
        sales.filter { it.dayLabel.equals(day, ignoreCase = true) }.sumOf { it.totalAmount }
    }
    val maxBar = (totalsByDay.values.maxOrNull() ?: 1_000_000L).coerceAtLeast(250_000L)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Halo, $storeName!", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Ini ringkasan penjualan tokomu.", color = Color.Gray, fontSize = 14.sp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF7E57C2), Color(0xFF512DA8))
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalanceWallet,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Total omzet · 7 hari",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
                Text(
                    text = formatRupiah(totalOmzet),
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "+52%",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "vs. periode lalu",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
                Button(
                    onClick = onOpenRecordSale,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = PurplePrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Catat Penjualan", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.ReceiptLong,
                value = totalTransaksi.toString(),
                label = "Transaksi"
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.ShoppingBag,
                value = totalProdukTerjual.toString(),
                label = "Produk terjual"
            )
        }

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Grafik Penjualan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Omzet penjualan per hari", color = Color.Gray, fontSize = 12.sp)
                    }
                    Surface(
                        color = PurpleSoftBg,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "7 hari",
                            color = PurplePrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    days.forEach { day ->
                        val valDay = totalsByDay[day] ?: 0L
                        val fraction = (valDay.toFloat() / maxBar.toFloat()).coerceIn(0.12f, 1f)
                        val isHighlight = day == "Min"
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .fillMaxHeight(fraction * 0.82f)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(if (isHighlight) PurplePrimary else Color(0xFFD1C4E9))
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(day, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Penjualan Terbaru", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = "Lihat semua",
                        color = PurplePrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { onSeeAllSales() }
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (latestSale != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(latestSale.productName, fontWeight = FontWeight.Medium)
                        Text(formatRupiah(latestSale.totalAmount), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    label: String
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PurpleSoftBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = PurplePrimary)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(label, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun PenjualanScreen(
    sales: List<SaleEntity>,
    onOpenRecordSale: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(sales, query) {
        if (query.isBlank()) sales
        else sales.filter { it.productName.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Riwayat Transaksi", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Catat dan lihat transaksi tokomu.", color = Color.Gray, fontSize = 13.sp)

        Button(
            onClick = onOpenRecordSale,
            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Catat Penjualan")
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari transaksi berdasarkan produk", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { sale ->
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PurpleSoftBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (sale.category == "Makanan") Icons.Outlined.BakeryDining else Icons.Outlined.LocalCafe,
                                    contentDescription = null,
                                    tint = PurplePrimary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(sale.productName, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${sale.dateLabel} · ${sale.quantity} unit",
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Text(
                            text = formatRupiah(sale.totalAmount),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProdukScreen(
    products: List<ProductEntity>,
    onOpenAddProduct: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(products, query) {
        if (query.isBlank()) products
        else products.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Katalog Produk", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Atur harga dan ketersediaan produk.", color = Color.Gray, fontSize = 13.sp)

        Button(
            onClick = onOpenAddProduct,
            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Tambah Produk")
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari nama atau kategori produk", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { item ->
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PurpleSoftBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (item.category == "Makanan") Icons.Outlined.BakeryDining else Icons.Outlined.LocalCafe,
                                    contentDescription = null,
                                    tint = PurplePrimary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(item.name, fontWeight = FontWeight.SemiBold)
                                val statusText = if (item.isActive) "Aktif" else "Nonaktif"
                                Text("${item.category} · $statusText", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                        Text(formatRupiah(item.price), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PengaturanScreen(
    currentStoreName: String,
    onSaveStoreName: (String) -> Unit
) {
    var nameInput by remember(currentStoreName) { mutableStateOf(currentStoreName) }
    var savedBanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Toko Saya", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Kelola profil toko dan informasi penyimpanan.", color = Color.Gray, fontSize = 13.sp)

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Profil Toko", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Nama toko", fontSize = 13.sp, color = Color.DarkGray)
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        savedBanner = false
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSaveStoreName(nameInput)
                        savedBanner = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Simpan Pengaturan")
                }
                if (savedBanner) {
                    Text("Nama toko diperbarui.", color = PurplePrimary, fontSize = 12.sp)
                }
            }
        }

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Penyimpanan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Surface(
                    color = PurpleSoftBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = PurplePrimary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Produk dan transaksi tersimpan di cloud menggunakan Firebase Firestore, jadi tetap ada walau aplikasi dihapus.",
                            color = PurplePrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatatPenjualanSheet(
    products: List<ProductEntity>,
    onCancel: () -> Unit,
    onSave: (ProductEntity, Int, String) -> Unit
) {
    var selectedProduct by remember { mutableStateOf(products.first()) }
    var expanded by remember { mutableStateOf(false) }
    var qtyText by remember { mutableStateOf("1") }
    var dateText by remember { mutableStateOf("14 Des 2026") }

    val qty = qtyText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val total = selectedProduct.price * qty

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Catat Penjualan", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onCancel) {
                Icon(Icons.Default.Close, contentDescription = "Tutup")
            }
        }

        Text("Produk", fontWeight = FontWeight.Medium, fontSize = 13.sp)
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = "${selectedProduct.name} · ${formatRupiah(selectedProduct.price)}",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                products.forEach { prod ->
                    DropdownMenuItem(
                        text = { Text("${prod.name} · ${formatRupiah(prod.price)}") },
                        onClick = {
                            selectedProduct = prod
                            expanded = false
                        }
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Jumlah", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Tanggal", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Surface(
            color = PurpleSoftBg,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total penjualan", fontWeight = FontWeight.SemiBold)
                Text(
                    text = formatRupiah(total),
                    color = PurplePrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancel) {
                Text("Batal", color = Color.DarkGray)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { onSave(selectedProduct, qty, dateText) },
                enabled = qty > 0,
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Simpan Penjualan")
            }
        }
    }
}

@Composable
private fun TambahProdukDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Minuman") }
    var priceText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Produk", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama produk") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Kategori (Minuman / Makanan)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    onSave(name, category, price)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
