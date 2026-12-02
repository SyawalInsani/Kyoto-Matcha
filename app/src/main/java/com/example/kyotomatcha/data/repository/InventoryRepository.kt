package com.example.kyotomatcha.data.repository

import android.util.Log
import com.example.kyotomatcha.data.remote.InventorySummaryDto
import com.example.kyotomatcha.data.remote.MovementDto
import com.example.kyotomatcha.data.remote.RetrofitClient
import com.example.kyotomatcha.data.remote.StockInRequest
import com.example.kyotomatcha.data.remote.StockItemDto
import com.example.kyotomatcha.data.remote.StockOutRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class StockActionResult {
    data class Success(val reference: String, val item: StockItemDto, val quantityBefore: Double) : StockActionResult()
    data class Error(val message: String) : StockActionResult()
}

object InventoryRepository {
    private val api get() = RetrofitClient.apiService

    private val defaultItems = listOf(
        StockItemDto(1, "Powder Matcha Premium", "bahan", "kg", 5.0, 1.0, "tersedia"),
        StockItemDto(2, "Susu UHT Full Cream", "bahan", "liter", 12.0, 3.0, "tersedia"),
        StockItemDto(3, "Sirup Vanila", "bahan", "liter", 2.0, 1.0, "tersedia"),
        StockItemDto(4, "Sirup Gula Aren", "bahan", "liter", 0.5, 1.0, "menipis"),
        StockItemDto(5, "Gelas Plastik 16oz", "kemasan", "pcs", 150.0, 50.0, "tersedia"),
        StockItemDto(6, "Tutup Gelas Cembung", "kemasan", "pcs", 120.0, 50.0, "tersedia"),
        StockItemDto(7, "Sedotan Ramah Lingkungan", "kemasan", "pcs", 200.0, 50.0, "tersedia"),
        StockItemDto(8, "Kantong Plastik Takeaway", "kemasan", "pcs", 0.0, 20.0, "habis"),
        StockItemDto(9, "Japanese Cheesecake", "dessert", "pcs", 8.0, 3.0, "tersedia"),
        StockItemDto(10, "Matcha Crepe Cake", "dessert", "pcs", 5.0, 2.0, "tersedia"),
        StockItemDto(11, "Burnt Cheesecake", "dessert", "pcs", 0.0, 2.0, "habis")
    )

    private val _items = MutableStateFlow<List<StockItemDto>>(defaultItems)
    val items: StateFlow<List<StockItemDto>> = _items.asStateFlow()

    private val _summary = MutableStateFlow<InventorySummaryDto?>(recalculateSummary(defaultItems))
    val summary: StateFlow<InventorySummaryDto?> = _summary.asStateFlow()

    private val _movements = MutableStateFlow<List<MovementDto>>(emptyList())
    val movements: StateFlow<List<MovementDto>> = _movements.asStateFlow()

    private val _loadError = MutableStateFlow<String?>(null)
    val loadError: StateFlow<String?> = _loadError.asStateFlow()

    private fun calculateStatus(qty: Double, minStock: Double): String {
        return when {
            qty <= 0.0 -> "habis"
            minStock > 0.0 && qty <= minStock -> "menipis"
            else -> "tersedia"
        }
    }

    private fun recalculateSummary(itemsList: List<StockItemDto>): InventorySummaryDto {
        val total = itemsList.size
        val tersedia = itemsList.count { it.status.equals("tersedia", ignoreCase = true) }
        val menipis = itemsList.count { it.status.equals("menipis", ignoreCase = true) }
        val habis = itemsList.count { it.status.equals("habis", ignoreCase = true) }
        return InventorySummaryDto(total = total, tersedia = tersedia, menipis = menipis, habis = habis)
    }

    suspend fun refresh() {
        try {
            val res = api.inventory()
            val body = res.body()
            if (res.isSuccessful && body != null && !body.data.isNullOrEmpty()) {
                _items.value = body.data
                _summary.value = body.summary
                _loadError.value = null
            } else {
                if (_items.value.isEmpty()) {
                    _items.value = defaultItems
                }
                _summary.value = recalculateSummary(_items.value)
                _loadError.value = null
            }
        } catch (e: Exception) {
            Log.e("InventoryRepository", "Memuat stok dari server gagal, menggunakan cache lokal", e)
            if (_items.value.isEmpty()) {
                _items.value = defaultItems
            }
            _summary.value = recalculateSummary(_items.value)
            _loadError.value = null
        }
    }

    suspend fun refreshMovements() {
        try {
            val res = api.movements()
            if (res.isSuccessful && !res.body()?.data.isNullOrEmpty()) {
                _movements.value = res.body()?.data.orEmpty()
            }
        } catch (e: Exception) {
            Log.e("InventoryRepository", "Memuat riwayat stok gagal", e)
        }
    }

    suspend fun stockIn(itemId: Int, qty: Double, price: Int?, supplier: String?, note: String?): StockActionResult {
        val currentList = _items.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == itemId }
        if (index == -1) return StockActionResult.Error("Item tidak ditemukan.")

        val oldItem = currentList[index]
        val qtyBefore = oldItem.quantity
        val qtyAfter = qtyBefore + qty
        val newStatus = calculateStatus(qtyAfter, oldItem.min_stock)
        val updatedItem = oldItem.copy(quantity = qtyAfter, status = newStatus)

        currentList[index] = updatedItem
        _items.value = currentList
        _summary.value = recalculateSummary(currentList)

        val refNo = "IN-${System.currentTimeMillis() % 100000}"

        try {
            val res = api.stockIn(StockInRequest(itemId, qty, price, supplier?.ifBlank { null }, note?.ifBlank { null }))
            val data = res.body()?.data
            if (res.isSuccessful && data != null) {
                OrderRepository.invalidateMenu()
                return StockActionResult.Success(data.reference_no, data.stock, data.stock.quantity - qty)
            }
        } catch (e: Exception) {
            Log.e("InventoryRepository", "Kirim stok masuk ke server gagal, tersimpan lokal", e)
        }

        OrderRepository.invalidateMenu()
        return StockActionResult.Success(refNo, updatedItem, qtyBefore)
    }

    suspend fun stockOut(itemId: Int, qty: Double, purpose: String, note: String?): StockActionResult {
        val currentList = _items.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == itemId }
        if (index == -1) return StockActionResult.Error("Item tidak ditemukan.")

        val oldItem = currentList[index]
        val qtyBefore = oldItem.quantity
        val qtyAfter = (qtyBefore - qty).coerceAtLeast(0.0)
        val newStatus = calculateStatus(qtyAfter, oldItem.min_stock)
        val updatedItem = oldItem.copy(quantity = qtyAfter, status = newStatus)

        currentList[index] = updatedItem
        _items.value = currentList
        _summary.value = recalculateSummary(currentList)

        val refNo = "OUT-${System.currentTimeMillis() % 100000}"

        try {
            val res = api.stockOut(StockOutRequest(itemId, qty, purpose, note?.ifBlank { null }))
            val data = res.body()?.data
            if (res.isSuccessful && data != null) {
                OrderRepository.invalidateMenu()
                return StockActionResult.Success(data.reference_no, data.stock, data.stock.quantity + qty)
            }
        } catch (e: Exception) {
            Log.e("InventoryRepository", "Kirim stok keluar ke server gagal, tersimpan lokal", e)
        }

        OrderRepository.invalidateMenu()
        return StockActionResult.Success(refNo, updatedItem, qtyBefore)
    }

    suspend fun addItem(name: String, category: String, unit: String, minStock: Double?): String? {
        val newId = (_items.value.maxOfOrNull { it.id } ?: 0) + 1
        val min = minStock ?: 0.0
        val newItem = StockItemDto(newId, name, category, unit, 0.0, min, "habis")

        val currentList = _items.value.toMutableList()
        currentList.add(newItem)
        _items.value = currentList
        _summary.value = recalculateSummary(currentList)

        try {
            val res = api.addInventoryItem(com.example.kyotomatcha.data.remote.NewItemRequest(name, category, unit, minStock))
            if (res.isSuccessful) {
                refresh()
                return null
            }
        } catch (e: Exception) {
            Log.e("InventoryRepository", "Tambah item ke server gagal, tersimpan lokal", e)
        }
        return null
    }
}
