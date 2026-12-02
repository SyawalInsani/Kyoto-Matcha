package com.example.kyotomatcha.ui.screens.order

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kyotomatcha.util.CurrencyUtil
import com.example.kyotomatcha.ui.components.BottomNavItem
import com.example.kyotomatcha.ui.components.OmochaLogo
import com.example.kyotomatcha.ui.theme.BackgroundCream
import com.example.kyotomatcha.ui.theme.CardBackground
import com.example.kyotomatcha.ui.theme.MatchaGreen
import com.example.kyotomatcha.ui.theme.PrimaryDarkGreen
import com.example.kyotomatcha.ui.theme.TextMuted
import com.example.kyotomatcha.ui.theme.White

@Composable
fun OrderScreen(
    onNavigateHome: () -> Unit,
    onNavigateToAbsen: () -> Unit,
    onNavigateToSummary: () -> Unit,
    onNavigateToList: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onInventoryClick: () -> Unit,
    viewModel: OrderViewModel = viewModel()
) {
    val selectedSource by viewModel.selectedSource.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val menuItems by viewModel.menuItems.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val scrollState = rememberScrollState()

    var showFilterDialog by remember { mutableStateOf(false) }
    var stockFilter by remember { mutableStateOf("Semua") } // Semua, Tersedia, Habis
    var sortBy by remember { mutableStateOf("Default") } // Default, HargaRendah, HargaTinggi, NamaAZ

    val totalItems = cart.values.sumOf { it.quantity }
    val totalPrice = cart.values.sumOf { it.menuItem.price * it.quantity }

    var filteredItems = menuItems.filter { item ->
        val matchesCategory = selectedCategory == "Semua" || item.category.equals(selectedCategory, ignoreCase = true)
        val matchesQuery = searchQuery.isBlank() || item.name.contains(searchQuery, ignoreCase = true)
        val matchesStock = when (stockFilter) {
            "Tersedia" -> item.stock > 0
            "Habis" -> item.stock <= 0
            else -> true
        }
        matchesCategory && matchesQuery && matchesStock
    }

    filteredItems = when (sortBy) {
        "HargaRendah" -> filteredItems.sortedBy { it.price }
        "HargaTinggi" -> filteredItems.sortedByDescending { it.price }
        "NamaAZ" -> filteredItems.sortedBy { it.name }
        else -> filteredItems
    }

    Scaffold(
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                // Floating Checkout Bar
                if (totalItems > 0) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clickable { onNavigateToSummary() },
                        shape = RoundedCornerShape(24.dp),
                        color = PrimaryDarkGreen,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp, horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingBag,
                                    contentDescription = "Pesanan",
                                    modifier = Modifier.size(20.dp),
                                    tint = White
                                )
                                Text(
                                    text = "Lihat Pesanan • $totalItems item • ${CurrencyUtil.formatRupiah(totalPrice)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                            }
                            Text(text = "→", fontSize = 16.sp, color = White)
                        }
                    }
                }

                // Bottom Navigation
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = White,
                    shadowElevation = 12.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavItem(label = "Beranda", icon = Icons.Filled.Home, selected = false, onClick = onNavigateHome)
                        BottomNavItem(label = "Absen", icon = Icons.AutoMirrored.Filled.Assignment, selected = false, onClick = onNavigateToAbsen)
                        BottomNavItem(label = "Pesanan", icon = Icons.Filled.ShoppingBag, selected = true)
                        BottomNavItem(label = "Inventaris", icon = Icons.Filled.Inventory2, selected = false, onClick = onInventoryClick)
                        BottomNavItem(label = "Profil", icon = Icons.Filled.Person, selected = false, onClick = onNavigateToProfile)
                    }
                }
            }
        },
        containerColor = BackgroundCream
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Top App Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OmochaLogo(size = 32.dp)
                    Column {
                        Text(
                            text = "Catat Pesanan",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDarkGreen
                        )
                        Text(
                            text = "${viewModel.userName} • Kyoto-Matcha",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = White,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(38.dp)
                        .clickable { onNavigateToList() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Receipt,
                            contentDescription = "Daftar Pesanan",
                            modifier = Modifier.size(18.dp),
                            tint = PrimaryDarkGreen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Source Selector Section
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = White,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "Sumber Pesanan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryDarkGreen)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Offline", "Shopee", "Gojek", "Grab").forEach { source ->
                            val isSelected = selectedSource == source
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) PrimaryDarkGreen else CardBackground,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.setSelectedSource(source) }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = source,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) White else PrimaryDarkGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar & Filter Icon Button
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = White,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2DDD0))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Cari",
                        modifier = Modifier.size(18.dp),
                        tint = PrimaryDarkGreen
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text(text = "Cari menu...", color = TextMuted, fontSize = 14.sp) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            disabledBorderColor = Color.Transparent
                        ),
                        singleLine = true
                    )
                    IconButton(onClick = { showFilterDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Filter Menu",
                            modifier = Modifier.size(20.dp),
                            tint = PrimaryDarkGreen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category Chips (Semua, Minuman, Dessert)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("Semua", "Minuman", "Dessert").forEach { category ->
                    val isSelected = selectedCategory == category
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) PrimaryDarkGreen else White,
                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2DDD0)),
                        shadowElevation = if (isSelected) 3.dp else 1.dp,
                        modifier = Modifier.clickable { viewModel.setSelectedCategory(category) }
                    ) {
                        Text(
                            text = category,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) White else PrimaryDarkGreen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Menu Grid (2 columns)
            if (filteredItems.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = White,
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Tidak ada menu yang sesuai dengan filter.",
                            fontSize = 13.sp,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                viewModel.setSelectedCategory("Semua")
                                viewModel.setSearchQuery("")
                                stockFilter = "Semua"
                                sortBy = "Default"
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "Reset Filter", color = PrimaryDarkGreen, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (i in filteredItems.indices step 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val item1 = filteredItems[i]
                            MenuItemCard(
                                item = item1,
                                modifier = Modifier.weight(1f),
                                onAdd = { viewModel.addToCart(item1) }
                            )

                            if (i + 1 < filteredItems.size) {
                                val item2 = filteredItems[i + 1]
                                MenuItemCard(
                                    item = item2,
                                    modifier = Modifier.weight(1f),
                                    onAdd = { viewModel.addToCart(item2) }
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        // Online-Shop Style Filter Menu Dialog
        if (showFilterDialog) {
            FilterMenuDialog(
                selectedCategory = selectedCategory,
                selectedStockFilter = stockFilter,
                selectedSortBy = sortBy,
                onApplyFilter = { cat, stock, sort ->
                    viewModel.setSelectedCategory(cat)
                    stockFilter = stock
                    sortBy = sort
                },
                onResetFilter = {
                    viewModel.setSelectedCategory("Semua")
                    stockFilter = "Semua"
                    sortBy = "Default"
                },
                onDismiss = { showFilterDialog = false }
            )
        }
    }
}

@Composable
fun FilterMenuDialog(
    selectedCategory: String,
    selectedStockFilter: String,
    selectedSortBy: String,
    onApplyFilter: (category: String, stockFilter: String, sortBy: String) -> Unit,
    onResetFilter: () -> Unit,
    onDismiss: () -> Unit
) {
    var categoryState by remember { mutableStateOf(selectedCategory) }
    var stockState by remember { mutableStateOf(selectedStockFilter) }
    var sortState by remember { mutableStateOf(selectedSortBy) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = null, tint = PrimaryDarkGreen)
                    Text(
                        text = "Filter Menu",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDarkGreen
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Tutup", tint = PrimaryDarkGreen)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section 1: Kategori Menu
                Column {
                    Text(text = "Kategori Menu", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryDarkGreen)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Semua", "Minuman", "Dessert").forEach { cat ->
                            val isSelected = categoryState == cat
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) PrimaryDarkGreen else CardBackground,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { categoryState = cat }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) White else PrimaryDarkGreen
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFFE2DDD0))

                // Section 2: Ketersediaan Stok
                Column {
                    Text(text = "Ketersediaan Stok", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryDarkGreen)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Semua" to "Semua",
                            "Tersedia" to "Tersedia",
                            "Habis" to "Habis"
                        ).forEach { (label, value) ->
                            val isSelected = stockState == value
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) PrimaryDarkGreen else CardBackground,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { stockState = value }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) White else PrimaryDarkGreen
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFFE2DDD0))

                // Section 3: Urutkan Berdasarkan
                Column {
                    Text(text = "Urutkan Berdasarkan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryDarkGreen)
                    Spacer(modifier = Modifier.height(8.dp))

                    val sortOptions = listOf(
                        "Default" to "Paling Sesuai",
                        "HargaRendah" to "Harga: Terendah ke Tertinggi",
                        "HargaTinggi" to "Harga: Tertinggi ke Terendah",
                        "NamaAZ" to "Nama: A - Z"
                    )

                    sortOptions.forEach { (code, label) ->
                        val isSelected = sortState == code
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) PrimaryDarkGreen else CardBackground,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { sortState = code }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) White else PrimaryDarkGreen
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        categoryState = "Semua"
                        stockState = "Semua"
                        sortState = "Default"
                        onResetFilter()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(text = "Reset", color = PrimaryDarkGreen, fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        onApplyFilter(categoryState, stockState, sortState)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MatchaGreen)
                ) {
                    Text(text = "Terapkan Filter", color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        containerColor = White
    )
}

@Composable
fun MenuItemCard(item: MenuItem, modifier: Modifier = Modifier, onAdd: () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Image placeholder
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(95.dp),
                shape = RoundedCornerShape(14.dp),
                color = CardBackground
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = item.imagePlaceholder, fontSize = 28.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryDarkGreen,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = CurrencyUtil.formatRupiah(item.price),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryDarkGreen
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stok ${item.stock}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextMuted
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PrimaryDarkGreen,
                    modifier = Modifier.clickable { onAdd() }
                ) {
                    Text(
                        text = "Tambah +",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
            }
        }
    }
}
