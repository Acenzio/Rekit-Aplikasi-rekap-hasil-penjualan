package com.example.catatjualan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatjualan.data.ProductEntity
import com.example.catatjualan.data.SaleEntity
import com.example.catatjualan.ui.*
import com.example.catatjualan.ui.theme.*
import kotlinx.coroutines.launch

enum class AppTab(val label: String, val icon: ImageVector) {
    BERANDA("Beranda", Icons.Outlined.Home),
    PENJUALAN("Penjualan", Icons.Outlined.ReceiptLong),
    PRODUK("Produk", Icons.Outlined.Inventory2),
    PENGATURAN("Pengaturan", Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Header hijau berada di bawah status bar, jadi ikon status bar dibuat terang.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            CatatJualanTheme {
                CatatJualanApp()
            }
        }
    }
}

@Composable
fun CatatJualanApp(vm: CatatJualanViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(AppTab.BERANDA) }
    var showLaporan by remember { mutableStateOf(false) }

    var showRecordSaleSheet by remember { mutableStateOf(false) }
    var showAddProductSheet by remember { mutableStateOf(false) }

    var actionProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var deletingProduct by remember { mutableStateOf<ProductEntity?>(null) }

    var actionSale by remember { mutableStateOf<SaleEntity?>(null) }
    var editingSale by remember { mutableStateOf<SaleEntity?>(null) }
    var deletingSale by remember { mutableStateOf<SaleEntity?>(null) }

    val activeProducts = remember(state.products) {
        state.products.filter { it.isActive }
    }

    val showInfo: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    val showUndo: (String, () -> Unit) -> Unit = { message, onUndo ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Urungkan",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onUndo()
            }
        }
    }

    val openRecordSale: () -> Unit = {
        if (activeProducts.isNotEmpty()) {
            showRecordSaleSheet = true
        } else {
            showInfo("Tambahkan atau aktifkan produk terlebih dahulu.")
        }
    }

    BackHandler(enabled = showLaporan) {
        showLaporan = false
    }

    val headerTitle = if (showLaporan) {
        "Laporan"
    } else {
        when (currentTab) {
            AppTab.BERANDA -> "CatatJualan"
            AppTab.PENJUALAN -> "Penjualan"
            AppTab.PRODUK -> "Produk & Harga"
            AppTab.PENGATURAN -> "Pengaturan"
        }
    }

    Scaffold(
        containerColor = GreenPrimary,
        topBar = {
            AppHeader(
                title = headerTitle,
                showBack = showLaporan,
                onBack = { showLaporan = false },
                storeInitial = state.storeName.trim().firstOrNull()?.uppercase() ?: "R",
                onAvatarClick = {
                    showLaporan = false
                    currentTab = AppTab.PENGATURAN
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
                            label = { Text(tab.label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GreenDark,
                                selectedTextColor = GreenDark,
                                indicatorColor = GreenSoft,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(14.dp),
                    containerColor = Ink,
                    contentColor = Color.White,
                    actionColor = GreenMuted
                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            color = ScreenBg,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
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
                        onOpenLaporan = { showLaporan = true },
                        onOpenActions = { actionSale = it }
                    )
                    AppTab.PRODUK -> ProdukScreen(
                        products = state.products,
                        onOpenAddProduct = { showAddProductSheet = true },
                        onOpenActions = { actionProduct = it }
                    )
                    AppTab.PENGATURAN -> PengaturanScreen(
                        currentStoreName = state.storeName,
                        productCount = state.products.size,
                        saleCount = state.sales.size,
                        onSaveStoreName = { vm.updateStoreName(it) }
                    )
                }
            }
        }
    }

    // ----- Penjualan -----

    if (showRecordSaleSheet && activeProducts.isNotEmpty()) {
        SaleFormSheet(
            sale = null,
            products = activeProducts,
            onDismiss = { showRecordSaleSheet = false },
            onSave = { product, qty, date ->
                vm.recordSale(product, qty, date)
                showRecordSaleSheet = false
                showInfo("Penjualan dicatat.")
            }
        )
    }

    val saleForActions = actionSale
    if (saleForActions != null) {
        ActionsSheet(
            title = "Aksi Transaksi",
            subtitle = "${saleForActions.productName} · ${saleForActions.dateLabel}",
            actions = listOf(
                SheetAction(label = "Edit transaksi", icon = Icons.Outlined.Edit) {
                    editingSale = saleForActions
                    actionSale = null
                },
                SheetAction(label = "Hapus transaksi", icon = Icons.Outlined.DeleteOutline, destructive = true) {
                    deletingSale = saleForActions
                    actionSale = null
                }
            ),
            onDismiss = { actionSale = null }
        )
    }

    val saleToEdit = editingSale
    if (saleToEdit != null) {
        SaleFormSheet(
            sale = saleToEdit,
            products = activeProducts,
            onDismiss = { editingSale = null },
            onSave = { product, qty, date ->
                vm.updateSale(saleToEdit, product, qty, date)
                editingSale = null
                showInfo("Transaksi diperbarui.")
            }
        )
    }

    val saleToDelete = deletingSale
    if (saleToDelete != null) {
        ConfirmDeleteSheet(
            title = "Hapus transaksi?",
            message = "Transaksi ini akan dihapus dari riwayat dan laporan penjualan.",
            details = listOf(
                DetailRow("Produk", saleToDelete.productName, categoryIcon(saleToDelete.category)),
                DetailRow("Jumlah", "${saleToDelete.quantity} unit", Icons.Outlined.ShoppingBag),
                DetailRow("Tanggal", saleToDelete.dateLabel, Icons.Outlined.CalendarMonth),
                DetailRow("Total", formatRupiah(saleToDelete.totalAmount), Icons.Outlined.AccountBalanceWallet)
            ),
            onCancel = { deletingSale = null },
            onConfirm = {
                vm.deleteSale(saleToDelete)
                deletingSale = null
                showUndo("Transaksi dihapus.") { vm.restoreSale(saleToDelete) }
            }
        )
    }

    // ----- Produk -----

    if (showAddProductSheet) {
        ProductFormSheet(
            product = null,
            onDismiss = { showAddProductSheet = false },
            onSave = { name, category, price, _ ->
                vm.addProduct(name, category, price)
                showAddProductSheet = false
                showInfo("Produk ditambahkan.")
            }
        )
    }

    val productForActions = actionProduct
    if (productForActions != null) {
        ActionsSheet(
            title = "Aksi Produk",
            subtitle = productForActions.name,
            actions = listOf(
                SheetAction(label = "Edit detail", icon = Icons.Outlined.Edit) {
                    editingProduct = productForActions
                    actionProduct = null
                },
                SheetAction(
                    label = if (productForActions.isActive) "Nonaktifkan produk" else "Aktifkan produk",
                    icon = if (productForActions.isActive) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility
                ) {
                    vm.updateProduct(
                        productForActions,
                        productForActions.name,
                        productForActions.category,
                        productForActions.price,
                        !productForActions.isActive
                    )
                    actionProduct = null
                    showInfo(
                        if (productForActions.isActive) "Produk dinonaktifkan." else "Produk diaktifkan."
                    )
                },
                SheetAction(label = "Hapus produk", icon = Icons.Outlined.DeleteOutline, destructive = true) {
                    deletingProduct = productForActions
                    actionProduct = null
                }
            ),
            onDismiss = { actionProduct = null }
        )
    }

    val productToEdit = editingProduct
    if (productToEdit != null) {
        ProductFormSheet(
            product = productToEdit,
            onDismiss = { editingProduct = null },
            onSave = { name, category, price, isActive ->
                vm.updateProduct(productToEdit, name, category, price, isActive)
                editingProduct = null
                showInfo("Produk diperbarui.")
            }
        )
    }

    val productToDelete = deletingProduct
    if (productToDelete != null) {
        ConfirmDeleteSheet(
            title = "Hapus produk?",
            message = "Produk akan dihapus dari katalog. Riwayat transaksi lama tetap aman tersimpan di laporan.",
            details = listOf(
                DetailRow("Produk", productToDelete.name, categoryIcon(productToDelete.category)),
                DetailRow("Kategori", productToDelete.category, Icons.Outlined.Inventory2),
                DetailRow("Harga", formatRupiah(productToDelete.price), Icons.Outlined.AccountBalanceWallet)
            ),
            onCancel = { deletingProduct = null },
            onConfirm = {
                vm.deleteProduct(productToDelete)
                deletingProduct = null
                showUndo("Produk dihapus.") { vm.restoreProduct(productToDelete) }
            }
        )
    }
}

/** Header hijau dengan logo toko, judul halaman, dan avatar (seperti header "My Wisdom"). */
@Composable
private fun AppHeader(
    title: String,
    showBack: Boolean,
    onBack: () -> Unit,
    storeInitial: String,
    onAvatarClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(GreenPrimary)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .height(60.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(4.dp))
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Storefront,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onAvatarClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = storeInitial,
                    color = GreenPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
