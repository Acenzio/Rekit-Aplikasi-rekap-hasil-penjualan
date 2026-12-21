package com.example.catatjualan.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Lapisan database (Firebase Firestore). Struktur koleksi:
 *   products/{id}   -> name, category, price, isActive, createdAt
 *   sales/{id}      -> productId, productName, category, unitPrice, quantity,
 *                      totalAmount, dateLabel, dayLabel, timestamp
 *   settings/store  -> storeName
 * Firestore menyimpan cache offline otomatis dan sinkron saat online lagi.
 */
object Cloud {
    private val db get() = FirebaseFirestore.getInstance()
    private val products get() = db.collection("products")
    private val sales get() = db.collection("sales")
    private val storeDoc get() = db.collection("settings").document("store")

    fun storeNameFlow(): Flow<String> = callbackFlow {
        val reg = storeDoc.addSnapshotListener { snap, err ->
            if (err != null) return@addSnapshotListener
            trySend(snap?.getString("storeName")?.ifBlank { "Rekit" } ?: "Rekit")
        }
        awaitClose { reg.remove() }
    }

    fun productsFlow(): Flow<List<ProductEntity>> = callbackFlow {
        val reg = products.addSnapshotListener { snap, err ->
            if (err != null || snap == null) return@addSnapshotListener
            trySend(snap.documents.map { it.toProduct() }.sortedByDescending { it.createdAt })
        }
        awaitClose { reg.remove() }
    }

    fun salesFlow(): Flow<List<SaleEntity>> = callbackFlow {
        val reg = sales.addSnapshotListener { snap, err ->
            if (err != null || snap == null) return@addSnapshotListener
            trySend(snap.documents.map { it.toSale() }.sortedByDescending { it.timestamp })
        }
        awaitClose { reg.remove() }
    }

    private fun ProductEntity.toMap() = mapOf(
        "name" to name,
        "category" to category,
        "price" to price,
        "isActive" to isActive,
        "createdAt" to createdAt
    )

    private fun SaleEntity.toMap() = mapOf(
        "productId" to productId,
        "productName" to productName,
        "category" to category,
        "unitPrice" to unitPrice,
        "quantity" to quantity,
        "totalAmount" to totalAmount,
        "dateLabel" to dateLabel,
        "dayLabel" to dayLabel,
        "timestamp" to timestamp
    )

    fun addProduct(p: ProductEntity) {
        products.document().set(p.toMap())
    }

    fun updateProduct(p: ProductEntity) {
        if (p.id.isBlank()) return
        products.document(p.id).set(p.toMap())
    }

    fun deleteProduct(p: ProductEntity) {
        if (p.id.isBlank()) return
        products.document(p.id).delete()
    }

    /** Untuk tombol "Urungkan": menulis ulang dengan id lama. */
    fun restoreProduct(p: ProductEntity) {
        if (p.id.isBlank()) addProduct(p) else products.document(p.id).set(p.toMap())
    }

    fun addSale(s: SaleEntity) {
        sales.document().set(s.toMap())
    }

    fun updateSale(s: SaleEntity) {
        if (s.id.isBlank()) return
        sales.document(s.id).set(s.toMap())
    }

    fun deleteSale(s: SaleEntity) {
        if (s.id.isBlank()) return
        sales.document(s.id).delete()
    }

    /** Untuk tombol "Urungkan": menulis ulang dengan id dan timestamp lama. */
    fun restoreSale(s: SaleEntity) {
        if (s.id.isBlank()) addSale(s) else sales.document(s.id).set(s.toMap())
    }

    fun saveStoreName(name: String) {
        storeDoc.set(mapOf("storeName" to name), SetOptions.merge())
    }

    /**
     * Isi data contoh sekali saja, kalau database masih kosong.
     * Memakai ID tetap (p1..p5, s1..s6) sehingga aman kalau terpanggil dua kali.
     * Dibaca langsung dari server; kalau offline, dilewati dan dicoba lagi lain kali.
     */
    fun seedIfEmpty() {
        storeDoc.get(Source.SERVER).addOnSuccessListener { snap ->
            if (snap.exists()) return@addOnSuccessListener
            val now = System.currentTimeMillis()
            val batch = db.batch()
            batch.set(storeDoc, mapOf("storeName" to "Rekit"))

            val seedProducts = listOf(
                Triple("p1", "susu" to "Minuman", 12_000L),
                Triple("p2", "Matcha Latte" to "Minuman", 28_000L),
                Triple("p3", "Roti Bakar Cokelat" to "Makanan", 18_000L),
                Triple("p4", "Es Teh Lemon" to "Minuman", 15_000L),
                Triple("p5", "Kopi Susu Aren" to "Minuman", 25_000L)
            )
            seedProducts.forEachIndexed { i, (id, nameCat, price) ->
                batch.set(
                    products.document(id),
                    mapOf(
                        "name" to nameCat.first,
                        "category" to nameCat.second,
                        "price" to price,
                        "isActive" to true,
                        "createdAt" to now + i
                    )
                )
            }

            // (id, productId, nama, kategori, harga, jumlah, tanggal, hari, timestamp)
            data class SeedSale(
                val id: String, val pid: String, val name: String, val cat: String,
                val price: Long, val qty: Int, val date: String, val day: String, val ts: Long
            )
            listOf(
                SeedSale("s1", "p3", "Roti Bakar Cokelat", "Makanan", 18_000, 5, "14 Des 2026", "Sen", 6_000),
                SeedSale("s2", "p2", "Matcha Latte", "Minuman", 28_000, 4, "14 Des 2026", "Sen", 5_000),
                SeedSale("s3", "p5", "Kopi Susu Aren", "Minuman", 25_000, 11, "14 Des 2026", "Sen", 4_000),
                SeedSale("s4", "p3", "Roti Bakar Cokelat", "Makanan", 18_000, 3, "13 Des 2026", "Min", 3_000),
                SeedSale("s5", "p2", "Matcha Latte", "Minuman", 28_000, 5, "13 Des 2026", "Min", 2_000),
                SeedSale("s6", "p5", "Kopi Susu Aren", "Minuman", 25_000, 15, "13 Des 2026", "Min", 1_000)
            ).forEach { s ->
                batch.set(
                    sales.document(s.id),
                    mapOf(
                        "productId" to s.pid,
                        "productName" to s.name,
                        "category" to s.cat,
                        "unitPrice" to s.price,
                        "quantity" to s.qty,
                        "totalAmount" to s.price * s.qty,
                        "dateLabel" to s.date,
                        "dayLabel" to s.day,
                        "timestamp" to s.ts
                    )
                )
            }
            batch.commit()
        }
    }

    private fun DocumentSnapshot.toProduct() = ProductEntity(
        id = id,
        name = getString("name") ?: "",
        category = getString("category") ?: "Minuman",
        price = getLong("price") ?: 0L,
        isActive = getBoolean("isActive") ?: true,
        createdAt = getLong("createdAt") ?: 0L
    )

    private fun DocumentSnapshot.toSale() = SaleEntity(
        id = id,
        productId = getString("productId") ?: "",
        productName = getString("productName") ?: "",
        category = getString("category") ?: "Minuman",
        unitPrice = getLong("unitPrice") ?: 0L,
        quantity = (getLong("quantity") ?: 0L).toInt(),
        totalAmount = getLong("totalAmount") ?: 0L,
        dateLabel = getString("dateLabel") ?: "",
        dayLabel = getString("dayLabel") ?: "",
        timestamp = getLong("timestamp") ?: 0L
    )
}
