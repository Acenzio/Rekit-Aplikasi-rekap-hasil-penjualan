package com.example.catatjualan.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.catatjualan.ui.theme.*

@Composable
fun PengaturanScreen(
    currentStoreName: String,
    productCount: Int,
    saleCount: Int,
    onSaveStoreName: (String) -> Unit
) {
    var nameInput by remember(currentStoreName) { mutableStateOf(currentStoreName) }
    var savedBanner by remember { mutableStateOf(false) }

    val canSave = nameInput.isNotBlank() && nameInput.trim() != currentStoreName

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeading(
            title = "Toko Saya",
            subtitle = "Kelola profil toko dan informasi penyimpanan."
        )

        AppCard {
            Text("Profil Toko", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))
            LabeledField(label = "Nama toko") {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it
                        savedBanner = false
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(14.dp))
            PillButton(
                text = "Simpan Pengaturan",
                onClick = {
                    onSaveStoreName(nameInput.trim())
                    savedBanner = true
                },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Default.Check
            )
            if (savedBanner) {
                Spacer(Modifier.height(8.dp))
                Text("Nama toko diperbarui.", color = GreenPrimary, fontSize = 12.sp)
            }
        }

        AppCard {
            Text("Ringkasan Data", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))
            SettingsRow(
                label = "Produk",
                value = "$productCount produk",
                icon = Icons.Outlined.Inventory2
            )
            Spacer(Modifier.height(12.dp))
            SettingsRow(
                label = "Transaksi",
                value = "$saleCount transaksi",
                icon = Icons.Outlined.ReceiptLong
            )
        }

        AppCard {
            Text("Penyimpanan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))
            Surface(
                color = GreenSoft,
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
                        tint = GreenPrimary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Produk dan transaksi tersimpan di cloud menggunakan Firebase Firestore, jadi tetap ada walau aplikasi dihapus.",
                        color = GreenDark,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 14.sp,
            modifier = Modifier.width(88.dp)
        )
        IconBadge(icon = icon, size = 32.dp, containerColor = GreenSoft, tint = GreenPrimary)
        Spacer(Modifier.width(10.dp))
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}
