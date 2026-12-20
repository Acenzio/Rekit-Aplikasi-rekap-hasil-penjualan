package com.example.catatjualan

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatjualan.data.ProductEntity
import com.example.catatjualan.data.SaleEntity
import com.example.catatjualan.ui.*
import java.util.Locale

private val PurplePrimary = Color(0xFF5E35B1)
private val PurpleSoftBg = Color(0xFFEDE7F6)
private val ScreenBg = Color(0xFFF9F8FC)
private val DangerRed = Color(0xFFC62828)

enum class AppTab(val label: String, val icon: ImageVector) {
    BERANDA("Beranda", Icons.Outlined.Home),
    PENJUALAN("Penjualan", Icons.Outlined.ReceiptLong),
    PRODUK("Produk", Icons.Outlined.Inventory2),
    PENGATURAN("Pengaturan", Icons.Outlined.Settings)
}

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
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(AppTab.BERANDA) }
    var showLaporan by remember { mutableStateOf(false) }
    var showRecordSaleSheet by remember { mutableStateOf(false) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var deletingProduct by remember { mutableStateOf<ProductEntity?>(null) }

    val activeProducts = remember(state.products) {
        state.products.filter { it.isActive }
    }

    val openRecordSale: () -> Unit = {
        if (activeProducts.isNotEmpty()) {
            showRecordSaleSheet = true
        } else {
            Toast.makeText(
                context,
                "Tambahkan atau aktifkan produk terlebih dahulu.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    BackHandler(enabled = showLaporan) {
        showLaporan = false
    }

    Scaffold(
        containerColor = ScreenBg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ScreenBg),
                navigationIcon = {
                    if (showLaporan) {
                        IconButton(onClick = { showLaporan = false }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali"
                            )
                        }
                    }
                },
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
                            text = if (showLaporan) {
                                "Laporan"
                            } else {
                                when (currentTab) {
                                    AppTab.BERANDA -> "CatatJualan"
                                    AppTab.PENJUALAN -> "Penjualan"
                                    AppTab.PRODUK -> "Produk & Harga"
                                    AppTab.PENGATURAN -> "Pengaturan"
                                }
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
            if (!showLaporan) {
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
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (showLaporan) {
                LaporanScreen(
                    storeName = state.storeName,
                    sales = state.sales
                )
            } else {
                when (currentTab) {
                    AppTab.BERANDA -> BerandaScreen(
                        storeName = state.storeName,
                        sales = state.sales,
                        onOpenRecordSale = openRecordSale,
                        onSeeAllSales = { currentTab = AppTab.PENJUALAN }
                    )
                    AppTab.PENJUALAN -> PenjualanScreen(
                        sales = state.sales,
                        onOpenRecordSale = openRecordSale,
                        onOpenLaporan = { showLaporan = true }
                    )
                    AppTab.PRODUK -> ProdukScreen(
                        products = state.products,
                        onOpenAddProduct = { showAddProductDialog = true },
                        onEditProduct = { editingProduct = it },
                        onDeleteProduct = { deletingProduct = it }
                    )
                    AppTab.PENGATURAN -> PengaturanScreen(
                        currentStoreName = state.storeName,
                        onSaveStoreName = { vm.updateStoreName(it) }
                    )
                }
            }
        }
    }

    if (showRecordSaleSheet && activeProducts.isNotEmpty()) {
        ModalBottomSheet(
            onDismissRequest = { showRecordSaleSheet = false },
            containerColor = Color.White
        ) {
            CatatPenjualanSheet(
                products = activeProducts,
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

    val productToEdit = editingProduct
    if (productToEdit != null) {
        EditProdukDialog(
            product = productToEdit,
            onDismiss = { editingProduct = null },
            onSave = { name, category, price, isActive ->
                vm.updateProduct(productToEdit, name, category, price, isActive)
                editingProduct = null
            }
        )
    }

    val productToDelete = deletingProduct
    if (productToDelete != null) {
        AlertDialog(
            onDismissRequest = { deletingProduct = null },
            title = { Text("Hapus Produk?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Produk \"${productToDelete.name}\" akan dihapus dari katalog. Riwayat transaksi lama tetap aman tersimpan di laporan."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        vm.deleteProduct(productToDelete)
                        deletingProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingProduct = null }) {
                    Text("Batal")
                }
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
    onOpenRecordSale: () -> Unit,
    onOpenLaporan: () -> Unit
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

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onOpenRecordSale,
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Catat Penjualan")
            }

            OutlinedButton(
                onClick = onOpenLaporan,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PurplePrimary),
                border = BorderStroke(1.dp, PurplePrimary),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Outlined.Assessment, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Laporan")
            }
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

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filtered, key = { it.id }) { sale ->
                SaleItemCard(sale)
            }
        }
    }
}

@Composable
private fun SaleItemCard(sale: SaleEntity) {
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PurpleSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (sale.category.equals("Makanan", ignoreCase = true)) {
                            Icons.Outlined.BakeryDining
                        } else {
                            Icons.Outlined.LocalCafe
                        },
                        contentDescription = null,
                        tint = PurplePrimary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = sale.productName,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${sale.dateLabel} · ${sale.quantity} unit",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatRupiah(sale.totalAmount),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun ProdukScreen(
    products: List<ProductEntity>,
    onOpenAddProduct: () -> Unit,
    onEditProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit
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

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filtered, key = { it.id }) { item ->
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (item.isActive) PurpleSoftBg else Color(0xFFEEEEEE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (item.category.equals("Makanan", ignoreCase = true)) {
                                    Icons.Outlined.BakeryDining
                                } else {
                                    Icons.Outlined.LocalCafe
                                },
                                contentDescription = null,
                                tint = if (item.isActive) PurplePrimary else Color.Gray
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                fontWeight = FontWeight.SemiBold,
                                color = if (item.isActive) Color.Unspecified else Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val statusText = if (item.isActive) "Aktif" else "Nonaktif"
                            Text(
                                text = "${item.category} · $statusText",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatRupiah(item.price), fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { onEditProduct(item) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Edit ${item.name}",
                                        tint = PurplePrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteProduct(item) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Hapus ${item.name}",
                                        tint = DangerRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LaporanScreen(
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Rekap & Laporan", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Pilih tanggal di kalender untuk melihat hasil penjualan dan ekspor CSV.", color = Color.Gray, fontSize = 13.sp)
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LaporanFilterMode.entries.forEach { mode ->
                    FilterChip(
                        selected = filterMode == mode,
                        onClick = { filterMode = mode },
                        label = { Text(mode.label, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PurpleSoftBg,
                            selectedLabelColor = PurplePrimary
                        )
                    )
                }
            }
        }

        if (filterMode != LaporanFilterMode.SEMUA) {
            item {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { calendarExpanded = !calendarExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarMonth,
                                    contentDescription = null,
                                    tint = PurplePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Kalender Laporan", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Icon(
                                imageVector = if (calendarExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = Color.Gray
                            )
                        }

                        if (calendarExpanded) {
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
                                            color = Color.Gray,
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
                                                isSelected -> PurplePrimary
                                                isInRange -> PurpleSoftBg
                                                else -> Color.Transparent
                                            }
                                            val textColor = when {
                                                isSelected -> Color.White
                                                isToday -> PurplePrimary
                                                else -> Color.DarkGray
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
                                                                .background(if (isSelected) Color.White else PurplePrimary)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            val hintText = when (filterMode) {
                                LaporanFilterMode.BULAN -> "Titik ungu menandakan tanggal dengan transaksi. Ketuk tanggal untuk melihat rincian harian."
                                LaporanFilterMode.TANGGAL -> "Menampilkan transaksi tanggal ${formatDateKey(selectedDate)}."
                                LaporanFilterMode.RENTANG -> when {
                                    currentStart == null -> "Ketuk tanggal mulai pada kalender."
                                    currentEnd == null -> "Mulai: ${formatDateKey(currentStart)} · Ketuk tanggal akhir."
                                    else -> "Rentang: ${formatDateKey(currentStart)} – ${formatDateKey(currentEnd)}."
                                }
                                LaporanFilterMode.SEMUA -> ""
                            }
                            if (hintText.isNotEmpty()) {
                                Text(hintText, fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF7E57C2), Color(0xFF512DA8))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Periode · $periodLabel",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                    Text(
                        text = formatRupiah(totalOmzet),
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column {
                            Text(
                                text = totalTransaksi.toString(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                            Text(
                                text = "Transaksi",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                        Column {
                            Text(
                                text = totalUnit.toString(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                            Text(
                                text = "Produk terjual",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                        if (totalTransaksi > 0) {
                            Column {
                                Text(
                                    text = formatRupiah(totalOmzet / totalTransaksi),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                                Text(
                                    text = "Rata-rata/trx",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { csvLauncher.launch(suggestedCsvName) },
                        enabled = filteredSales.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = PurplePrimary,
                            disabledContainerColor = Color.White.copy(alpha = 0.5f),
                            disabledContentColor = PurplePrimary.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Ekspor CSV", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (productRecap.isNotEmpty()) {
            item {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Rekap per Produk", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        productRecap.forEach { row ->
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
                                            color = Color.Gray,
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
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(PurpleSoftBg)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(PurplePrimary)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (dailyRecap.isNotEmpty()) {
            item {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Ringkasan Harian", fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
                                        color = Color.Gray,
                                        fontSize = 12.sp
                                    )
                                }
                                Text(formatRupiah(row.totalOmzet), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            if (idx < dailyRecap.lastIndex) {
                                HorizontalDivider(color = Color(0xFFEEEEEE))
                            }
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
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tidak ada transaksi pada periode ini.",
                        color = Color.Gray,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(filteredSales, key = { it.id }) { sale ->
                SaleItemCard(sale)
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
                            text = "Produk dan transaksi tersimpan secara lokal di perangkat ini menggunakan Room Database.",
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
    var selectedProduct by remember(products) { mutableStateOf(products.first()) }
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

@Composable
private fun EditProdukDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, Boolean) -> Unit
) {
    var name by remember(product) { mutableStateOf(product.name) }
    var category by remember(product) { mutableStateOf(product.category) }
    var priceText by remember(product) { mutableStateOf(product.price.toString()) }
    var isActive by remember(product) { mutableStateOf(product.isActive) }

    val parsedPrice = priceText.toLongOrNull() ?: 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Produk", fontWeight = FontWeight.Bold) },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isActive) "Status: Aktif" else "Status: Nonaktif",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PurplePrimary
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, category, parsedPrice, isActive) },
                enabled = name.isNotBlank() && parsedPrice > 0L,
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
