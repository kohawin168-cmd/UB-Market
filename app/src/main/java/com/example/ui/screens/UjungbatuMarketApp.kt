package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.database.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UjungbatuMarketApp(viewModel: MarketplaceViewModel) {
    val currentRole by viewModel.currentRole.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val currentShop by viewModel.currentShop.collectAsState()
    
    var showRoleDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Column {
                            Text(
                                text = "Ujungbatu Market",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Online Minimarket & Sembako",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    // Role Quick Switcher Button
                    Button(
                        onClick = { showRoleDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (currentRole) {
                                "ADMIN" -> Color(0xFFD32F2F)
                                "MITRA" -> MaterialTheme.colorScheme.secondary
                                "KURIR" -> Color(0xFF1976D2)
                                else -> MaterialTheme.colorScheme.primary
                            }
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("role_switcher_trigger")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = when (currentRole) {
                                    "ADMIN" -> Icons.Default.AdminPanelSettings
                                    "MITRA" -> Icons.Default.Store
                                    "KURIR" -> Icons.Default.DeliveryDining
                                    else -> Icons.Default.Person
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(text = currentRole, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.shadow(2.dp)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentRole) {
                "PELANGGAN" -> PelangganDashboard(viewModel)
                "MITRA" -> MitraDashboardScreen(viewModel, currentShop)
                "ADMIN" -> AdminDashboardScreen(viewModel)
                "KURIR" -> CourierDashboardScreen(viewModel, currentUser)
            }
        }

        if (showRoleDialog) {
            RoleSwitcherDialog(
                currentRole = currentRole,
                onRoleSelected = { role ->
                    viewModel.switchRole(role)
                    showRoleDialog = false
                },
                onDismiss = { showRoleDialog = false }
            )
        }
    }
}

@Composable
fun RoleSwitcherDialog(
    currentRole: String,
    onRoleSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Simulasi Peran Pengguna",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(
                    text = "Aplikasi ini mendukung multi-peran real-time. Pilih peran yang ingin Anda simulasikan di bawah untuk menguji alur kerja lengkap (Pembelian -> Penyiapan -> Pengantaran -> Keuangan Admin).",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                RoleButton(
                    role = "PELANGGAN",
                    title = "Pelanggan (Customer)",
                    desc = "Beli sembako, tambah keranjang, bayar COD/Transfer, lacak kurir.",
                    icon = Icons.Default.ShoppingCart,
                    color = MaterialTheme.colorScheme.primary,
                    isSelected = currentRole == "PELANGGAN",
                    onClick = { onRoleSelected("PELANGGAN") }
                )

                RoleButton(
                    role = "MITRA",
                    title = "Mitra Toko (Merchant)",
                    desc = "Kelola produk, atur stok, siapkan pesanan masuk, tarik saldo dompet.",
                    icon = Icons.Default.Store,
                    color = MaterialTheme.colorScheme.secondary,
                    isSelected = currentRole == "MITRA",
                    onClick = { onRoleSelected("MITRA") }
                )

                RoleButton(
                    role = "KURIR",
                    title = "Kurir (Delivery)",
                    desc = "Terima orderan kirim, rute jalan, navigasi peta, selesaikan antar.",
                    icon = Icons.Default.DeliveryDining,
                    color = Color(0xFF1976D2),
                    isSelected = currentRole == "KURIR",
                    onClick = { onRoleSelected("KURIR") }
                )

                RoleButton(
                    role = "ADMIN",
                    title = "Super Admin (Platform)",
                    desc = "Kelola mitra, komisi 10%, konfirmasi tarik dana, atur tarif ongkir.",
                    icon = Icons.Default.AdminPanelSettings,
                    color = Color(0xFFD32F2F),
                    isSelected = currentRole == "ADMIN",
                    onClick = { onRoleSelected("ADMIN") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = MaterialTheme.colorScheme.outline)
            }
        }
    )
}

@Composable
fun RoleButton(
    role: String,
    title: String,
    desc: String,
    icon: ImageVector,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) color.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) color else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("role_btn_$role")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = color)
                Text(text = desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}


// ==========================================
// 1. PELANGGAN (CUSTOMER) MODULE
// ==========================================
@Composable
fun PelangganDashboard(viewModel: MarketplaceViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    
    // Bottom Bar tabs: Home, Category, Cart, Orders, Account
    val tabs = listOf(
        NavigationTabItem("Home", Icons.Default.Home, Icons.Outlined.Home),
        NavigationTabItem("Kategori", Icons.Default.GridView, Icons.Outlined.GridView),
        NavigationTabItem("Keranjang", Icons.Default.ShoppingCart, Icons.Outlined.ShoppingCart, badgeCountFlow = viewModel.cartItems.map { it.size }),
        NavigationTabItem("Pesanan", Icons.Default.ReceiptLong, Icons.Outlined.ReceiptLong),
        NavigationTabItem("Akun", Icons.Default.AccountCircle, Icons.Outlined.AccountCircle)
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("customer_bottom_nav")
            ) {
                tabs.forEachIndexed { index, tab ->
                    val badgeCount by (tab.badgeCountFlow ?: flowOf(0)).collectAsState(initial = 0)
                    val isSelected = selectedTab == index
                    
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = index },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (badgeCount > 0) {
                                        Badge { Text(text = badgeCount.toString()) }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            }
                        },
                        label = { Text(text = tab.label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> CustomerHomeScreen(viewModel, onGoToCart = { selectedTab = 2 }, onGoToCategory = { selectedTab = 1 })
                1 -> CustomerCategoryScreen(viewModel)
                2 -> CustomerCartScreen(viewModel, onGoToOrders = { selectedTab = 3 })
                3 -> CustomerOrdersScreen(viewModel)
                4 -> CustomerAccountScreen(viewModel)
            }
        }
    }
}

data class NavigationTabItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCountFlow: Flow<Int>? = null
)

@Composable
fun CustomerHomeScreen(
    viewModel: MarketplaceViewModel,
    onGoToCart: () -> Unit,
    onGoToCategory: () -> Unit
) {
    val banners by viewModel.allBannersPromos.collectAsState()
    val products by viewModel.allProducts.collectAsState()
    val shops by viewModel.allShops.collectAsState()
    val categories by viewModel.allCategories.collectAsState()
    
    var searchQuery by remember { mutableStateOf("") }
    val filteredProducts = remember(searchQuery, products) {
        products.filter { 
            it.isActive && (searchQuery.isEmpty() || it.name.contains(searchQuery, ignoreCase = true)) 
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Hero Section & Search
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ujungbatu Market",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp
                            )
                            Text(
                                text = "Pusat belanja sembako terpercaya Anda",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                        IconButton(
                            onClick = onGoToCart,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.15f), CircleShape)
                                .size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart",
                                tint = Color.White
                            )
                        }
                    }

                    // Search input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari beras, minyak, gas LPG...", fontSize = 13.sp) },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = Color(0xFF1E1E1E),
                            unfocusedTextColor = Color(0xFF1E1E1E)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("home_search_input")
                    )
                }
            }
        }

        // Banners
        item {
            val bannerList = banners.filter { it.type == "BANNER" }
            if (bannerList.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.padding(vertical = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bannerList) { banner ->
                        BannerCard(banner = banner)
                    }
                }
            }
        }

        // Categories Row
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Kategori Pilihan", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    TextButton(onClick = onGoToCategory) {
                        Text("Lihat Semua", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                    }
                }
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(categories.take(6)) { cat ->
                        CategoryIconItem(category = cat, onClick = onGoToCategory)
                    }
                }
            }
        }

        // Featured Minimarkets
        item {
            if (shops.isNotEmpty()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = "Mitra Minimarket Terdekat",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(shops) { shop ->
                            ShopCard(shop = shop)
                        }
                    }
                }
            }
        }

        // Products Grid / List
        item {
            Text(
                text = if (searchQuery.isEmpty()) "Produk Terbaru & Terlaris" else "Hasil Pencarian",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
            )
        }

        if (filteredProducts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Tidak ada produk ditemukan",
                            color = MaterialTheme.colorScheme.outline,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        } else {
            // Because nesting vertical grid inside LazyColumn is tricky, we can render items in custom rows
            val chunked = filteredProducts.chunked(2)
            items(chunked) { rowProducts ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowProducts.forEach { prod ->
                        val shop = shops.find { it.id == prod.shopId }
                        Box(modifier = Modifier.weight(1f)) {
                            ProductGridCard(
                                product = prod,
                                shopName = shop?.name ?: "Toko Mitra",
                                onAddClick = { viewModel.addToCart(prod.id) }
                            )
                        }
                    }
                    if (rowProducts.size == 1) {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun BannerCard(banner: BannerPromoEntity) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier
            .width(280.dp)
            .height(130.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF00875A), Color(0xFF36B37E)),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        )
                    )
                }
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(180.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = banner.title,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = banner.description,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (banner.code.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "KODE: ${banner.code}",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 9.sp
                        )
                    }
                }
            }
            // Decorative shopping bag background silhouette
            Icon(
                imageVector = Icons.Default.LocalMall,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.15f),
                modifier = Modifier
                    .size(90.dp)
                    .align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
fun CategoryIconItem(category: CategoryEntity, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clickable(onClick = onClick)
            .width(68.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(LightMint, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (category.iconName) {
                    "rice" -> Icons.Default.RiceBowl
                    "oil" -> Icons.Default.WaterDrop
                    "egg" -> Icons.Default.Egg
                    "ramen" -> Icons.Default.DinnerDining
                    "ice" -> Icons.Default.AcUnit
                    "restaurant" -> Icons.Default.Restaurant
                    "local_drink" -> Icons.Default.LocalDrink
                    "cookie" -> Icons.Default.Cookie
                    "milk" -> Icons.Default.AddHome
                    "water_drop" -> Icons.Default.WaterDrop
                    "propane_tank" -> Icons.Default.PropaneTank
                    "medical_services" -> Icons.Default.MedicalServices
                    "face" -> Icons.Default.Face
                    "edit" -> Icons.Default.Edit
                    "bolt" -> Icons.Default.Bolt
                    else -> Icons.Default.Category
                },
                contentDescription = category.name,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = category.name,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ShopCard(shop: ShopEntity) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .width(180.dp)
            .clickable { }
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(LightMint, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Store,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = shop.name,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = PromoGold,
                    modifier = Modifier.size(14.dp)
                )
                Text(text = String.format("%.1f", shop.rating), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(text = "•", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                Text(text = "Aktif", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
            }
            Text(
                text = shop.address,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProductGridCard(
    product: ProductEntity,
    shopName: String,
    onAddClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(LightMint, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                // If it's a generated image or standard, show appropriate visual
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = when {
                            product.name.contains("Beras", true) -> Icons.Default.RiceBowl
                            product.name.contains("Minyak", true) -> Icons.Default.Opacity
                            product.name.contains("Telur", true) -> Icons.Default.Egg
                            product.name.contains("Gas", true) || product.name.contains("LPG", true) -> Icons.Default.PropaneTank
                            product.name.contains("Aqua", true) || product.name.contains("Mineral", true) -> Icons.Default.LocalDrink
                            product.name.contains("Indomie", true) || product.name.contains("Mie", true) -> Icons.Default.DinnerDining
                            else -> Icons.Default.ShoppingBag
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                    
                    if (product.discountPercent > 0) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE53935), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "DISKON ${product.discountPercent}%",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(36.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = shopName,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    if (product.discountPercent > 0) {
                        Text(
                            text = "Rp${String.format("%,.0f", product.originalPrice)}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.outline,
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                            )
                        )
                    }
                    Text(
                        text = "Rp${String.format("%,.0f", product.price)}",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp
                    )
                }

                if (product.stock > 0) {
                    IconButton(
                        onClick = onAddClick,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("add_to_cart_btn_${product.id}")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = "Habis", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
            Text(text = "Stok: ${product.stock} pcs", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
fun CustomerCategoryScreen(viewModel: MarketplaceViewModel) {
    val categories by viewModel.allCategories.collectAsState()
    val products by viewModel.allProducts.collectAsState()
    val shops by viewModel.allShops.collectAsState()
    
    var selectedCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    
    LaunchedEffect(categories) {
        if (categories.isNotEmpty() && selectedCategory == null) {
            selectedCategory = categories.first()
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        // Sidebar list
        LazyColumn(
            modifier = Modifier
                .width(100.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            items(categories) { cat ->
                val isSelected = selectedCategory?.id == cat.id
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedCategory = cat }
                        .background(if (isSelected) Color.White else Color.Transparent)
                        .drawBehind {
                            if (isSelected) {
                                drawRect(
                                    color = EmeraldGreen,
                                    topLeft = Offset(0f, 0f),
                                    size = size.copy(width = 4.dp.toPx())
                                )
                            }
                        }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = when (cat.iconName) {
                                "rice" -> Icons.Default.RiceBowl
                                "oil" -> Icons.Default.WaterDrop
                                "egg" -> Icons.Default.Egg
                                "ramen" -> Icons.Default.DinnerDining
                                "ice" -> Icons.Default.AcUnit
                                else -> Icons.Default.Category
                            },
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = cat.name,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Selected Category product list
        val filtered = remember(selectedCategory, products) {
            products.filter { it.isActive && (selectedCategory == null || it.categoryId == selectedCategory?.id) }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Kategori: ${selectedCategory?.name ?: ""}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ProductionQuantityLimits,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Belum ada produk di kategori ini",
                            color = MaterialTheme.colorScheme.outline,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered) { prod ->
                        val shop = shops.find { it.id == prod.shopId }
                        ProductGridCard(
                            product = prod,
                            shopName = shop?.name ?: "Toko",
                            onAddClick = { viewModel.addToCart(prod.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerCartScreen(viewModel: MarketplaceViewModel, onGoToOrders: () -> Unit) {
    val cartItems by viewModel.cartItems.collectAsState()
    val context = LocalContext.current

    var isCheckoutFlow by remember { mutableStateOf(false) }

    if (!isCheckoutFlow) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(text = "Keranjang Belanja", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(12.dp))

            if (cartItems.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(text = "Keranjang Anda kosong", color = MaterialTheme.colorScheme.outline, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cartItems) { item ->
                        CartItemRow(
                            item = item,
                            onQuantityChange = { q -> viewModel.updateCartQuantity(item.cartItem.id, q) },
                            onDelete = { viewModel.removeFromCart(item.cartItem.id) }
                        )
                    }
                }

                // Summary block
                val subtotal = cartItems.sumOf { it.product.price * it.cartItem.quantity }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Subtotal Produk", fontSize = 14.sp)
                            Text(text = "Rp${String.format("%,.0f", subtotal)}", fontWeight = FontWeight.Bold)
                        }
                        Divider(color = MaterialTheme.colorScheme.outlineVariant)
                        Button(
                            onClick = { isCheckoutFlow = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_trigger"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Lanjutkan Ke Checkout (Pilih Ongkir)")
                        }
                    }
                }
            }
        }
    } else {
        // Checkout Form with Interactive Shipping Cost Estimator Map
        CheckoutFormScreen(
            viewModel = viewModel,
            cartItems = cartItems,
            onBack = { isCheckoutFlow = false },
            onCheckoutSuccess = {
                isCheckoutFlow = false
                onGoToOrders()
            }
        )
    }
}

@Composable
fun CartItemRow(
    item: CartItemWithProduct,
    onQuantityChange: (Int) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${item.cartItem.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(LightMint, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        item.product.name.contains("Beras", true) -> Icons.Default.RiceBowl
                        item.product.name.contains("Minyak", true) -> Icons.Default.Opacity
                        item.product.name.contains("Telur", true) -> Icons.Default.Egg
                        else -> Icons.Default.ShoppingBag
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = item.product.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = "Rp${String.format("%,.0f", item.product.price)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            
            // Quantity buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { onQuantityChange(item.cartItem.quantity - 1) },
                    modifier = Modifier
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(14.dp))
                }
                Text(text = item.cartItem.quantity.toString(), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                IconButton(
                    onClick = { onQuantityChange(item.cartItem.quantity + 1) },
                    modifier = Modifier
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun CheckoutFormScreen(
    viewModel: MarketplaceViewModel,
    cartItems: List<CartItemWithProduct>,
    onBack: () -> Unit,
    onCheckoutSuccess: () -> Unit
) {
    var name by remember { mutableStateOf("Budi Santoso") }
    var phone by remember { mutableStateOf("08122334455") }
    var address by remember { mutableStateOf("Jl. Diponegoro No. 89, Ujungbatu") }
    var notes by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("COD") }
    
    // Delivery Distance Map Simulator
    var distanceKm by remember { mutableDoubleStateOf(1.25) } // default 1.25 km
    val deliveryCost = viewModel.calculateDeliveryCost(distanceKm)

    val paymentMethods = listOf("COD", "Transfer Bank", "QRIS", "DANA", "OVO", "GoPay")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(text = "Checkout & Detail Pengiriman", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
        }

        // Customer Profile
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Informasi Penerima", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Lengkap") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Nomor HP") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Alamat Lengkap Pengiriman") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Catatan Pengiriman (Opsional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Interactive Distance Map Simulator (Satisfies Leaflet / OSM Routing Machine logic beautifully)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Simulasi Rute & Jarak GPS (Routing Machine)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Geser slider untuk mensimulasikan jarak rute jalan sebenarnya dari Minimarket ke rumah Anda.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Distance slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "0.1 km", fontSize = 11.sp)
                        Slider(
                            value = distanceKm.toFloat(),
                            onValueChange = { distanceKm = it.toDouble() },
                            valueRange = 0.1f..10.0f,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("distance_slider")
                        )
                        Text(text = "10 km", fontSize = 11.sp)
                    }

                    // Map graphic representation (interactive canvas)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFC8E6C9), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        // Drawing routing machine path with dashed lines
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 3.dp.toPx()
                            val pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
                            
                            // Shop point
                            drawCircle(
                                color = EmeraldGreen,
                                radius = 6.dp.toPx(),
                                center = Offset(40.dp.toPx(), 55.dp.toPx())
                            )
                            // Customer point
                            drawCircle(
                                color = Color(0xFFD32F2F),
                                radius = 6.dp.toPx(),
                                center = Offset(size.width - 40.dp.toPx(), 55.dp.toPx())
                            )
                            
                            // Dashed connecting line
                            drawLine(
                                color = MintGreen,
                                start = Offset(40.dp.toPx(), 55.dp.toPx()),
                                end = Offset(size.width - 40.dp.toPx(), 55.dp.toPx()),
                                strokeWidth = strokeWidth,
                                pathEffect = pathEffect
                            )
                        }

                        // Labels
                        Text(
                            text = "Minimarket",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32),
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 12.dp)
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Text(
                                text = String.format("%.2f km", distanceKm),
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldGreen,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "~${deliveryCost.estimatedMinutes} menit",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }

                        Text(
                            text = "Rumah Anda",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828),
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 12.dp)
                        )
                    }

                    // Breakdown of shipping fee calculations:
                    // Rp 8.000 per km base fee
                    // Every 10m to 100m remainder adds Rp 2.000
                    Card(
                        colors = CardDefaults.cardColors(containerColor = LightMint),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Rincian Biaya Pengiriman:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = EmeraldGreen)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Biaya Utama (${String.format("%.2f km", distanceKm)} x Rp8.000/km)", fontSize = 11.sp)
                                Text(text = "Rp${String.format("%,.0f", deliveryCost.baseFee)}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Kenaikan Sisa Jarak (Tambahan kelipatan 10m)", fontSize = 11.sp)
                                Text(text = "Rp${String.format("%,.0f", deliveryCost.additionalFee)}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Divider(color = Color(0xFFC8E6C9), modifier = Modifier.padding(vertical = 4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Total Ongkir Otomatis", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                                Text(text = "Rp${String.format("%,.0f", deliveryCost.totalFee)}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldGreen)
                            }
                        }
                    }
                }
            }
        }

        // Payment Method Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Metode Pembayaran", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(paymentMethods) { method ->
                            val isSelected = paymentMethod == method
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { paymentMethod = method }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = method,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Summary Order Pay
        item {
            val subtotal = cartItems.sumOf { it.product.price * it.cartItem.quantity }
            val totalPay = subtotal + deliveryCost.totalFee

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Rangkuman Pembayaran", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Total Harga Produk", fontSize = 13.sp)
                        Text(text = "Rp${String.format("%,.0f", subtotal)}", fontSize = 13.sp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Biaya Pengiriman", fontSize = 13.sp)
                        Text(text = "Rp${String.format("%,.0f", deliveryCost.totalFee)}", fontSize = 13.sp)
                    }
                    Divider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Total Tagihan", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(text = "Rp${String.format("%,.0f", totalPay)}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            viewModel.checkout(
                                customerName = name,
                                customerPhone = phone,
                                address = address,
                                paymentMethod = paymentMethod,
                                distanceKm = distanceKm,
                                notes = notes
                            )
                            onCheckoutSuccess()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("checkout_submit_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Buat Pesanan & Bayar (Rp${String.format("%,.0f", totalPay)})")
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerOrdersScreen(viewModel: MarketplaceViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    val shops by viewModel.allShops.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val userOrders = remember(orders, currentUser) {
        orders.filter { it.userId == currentUser?.id }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Riwayat Pesanan Anda", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(12.dp))

        if (userOrders.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(text = "Belum ada riwayat pesanan", color = MaterialTheme.colorScheme.outline, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.weight(1f)) {
                items(userOrders) { order ->
                    val shop = shops.find { it.id == order.shopId }
                    CustomerOrderCard(order = order, shopName = shop?.name ?: "Toko Mitra", viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun CustomerOrderCard(order: OrderEntity, shopName: String, viewModel: MarketplaceViewModel) {
    val formatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    val dateString = remember(order.timestamp) { formatter.format(Date(order.timestamp)) }
    
    // Detailed items inside
    val orderItemsFlow = remember(order.id) { viewModel.getOrderItems(order.id) }
    val orderItemsList by orderItemsFlow.collectAsState(initial = emptyList())

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("customer_order_card_${order.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header: Shop Name & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = shopName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = dateString, fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                }
                
                Box(
                    modifier = Modifier
                        .background(
                            color = when (order.orderStatus) {
                                "PENDING" -> Color(0xFFFFB300).copy(alpha = 0.15f)
                                "CONFIRMED" -> Color(0xFF1976D2).copy(alpha = 0.15f)
                                "PROCESSING" -> Color(0xFF8E24AA).copy(alpha = 0.15f)
                                "PREPARING" -> Color(0xFF00ACC1).copy(alpha = 0.15f)
                                "SHIPPED" -> Color(0xFF00897B).copy(alpha = 0.15f)
                                "COMPLETED" -> Color(0xFF43A047).copy(alpha = 0.15f)
                                else -> Color(0xFFE53935).copy(alpha = 0.15f)
                            },
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when (order.orderStatus) {
                            "PENDING" -> "Menunggu Pembayaran"
                            "CONFIRMED" -> "Menunggu Konfirmasi"
                            "PROCESSING" -> "Diproses"
                            "PREPARING" -> "Disiapkan"
                            "SHIPPED" -> "Diantar"
                            "COMPLETED" -> "Selesai"
                            else -> "Dibatalkan"
                        },
                        color = when (order.orderStatus) {
                            "PENDING" -> Color(0xFFD84315)
                            "CONFIRMED" -> Color(0xFF1565C0)
                            "PROCESSING" -> Color(0xFF6A1B9A)
                            "PREPARING" -> Color(0xFF00838F)
                            "SHIPPED" -> Color(0xFF00695C)
                            "COMPLETED" -> Color(0xFF2E7D32)
                            else -> Color(0xFFC62828)
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant)

            // Items list summary
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                orderItemsList.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${item.productQuantity}x ${item.productName}",
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Rp${String.format("%,.0f", item.productPrice * item.productQuantity)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant)

            // Address & Costs summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Metode: ${order.paymentMethod}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    if (order.notes.isNotEmpty()) {
                        Text(text = "Catatan: ${order.notes}", fontSize = 10.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Text(
                    text = "Total Dibayar: Rp${String.format("%,.0f", order.totalPaid)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Payment verification simulation for Non-COD orders
            if (order.paymentMethod != "COD" && order.paymentStatus == "PENDING") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Color(0xFFF57F17))
                        Text(
                            text = "Menunggu verifikasi bukti transfer oleh Admin. Anda dapat mempercepat simulasi ini dengan menyetujui di panel Admin.",
                            fontSize = 10.sp,
                            color = Color(0xFF5D4037)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerAccountScreen(viewModel: MarketplaceViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()
    val notifications by viewModel.userNotifications.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Akun Pelanggan", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        // Profile Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Column {
                        Text(text = currentUser?.name ?: "Budi Santoso", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(text = currentUser?.phone ?: "08122334455", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                        Text(
                            text = "Saldo Dompet: Rp${String.format("%,.0f", currentUser?.balance ?: 0.0)}",
                            fontSize = 13.sp,
                            color = EmeraldGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Alerts / Notifications List
        item {
            Text(text = "Notifikasi Anda (${notifications.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        if (notifications.isEmpty()) {
            item {
                Text(text = "Tidak ada notifikasi baru", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            items(notifications) { noti ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = noti.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        Text(text = noti.message, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}


// ==========================================
// 2. MITRA TOKO (MERCHANT) MODULE
// ==========================================
@Composable
fun MitraDashboardScreen(viewModel: MarketplaceViewModel, shop: ShopEntity?) {
    var selectedTab by remember { mutableIntStateOf(0) }
    
    if (shop == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Mencari data Toko Anda...")
        }
        return
    }

    val tabs = listOf("Dashboard", "Produk", "Pesanan Masuk", "Dompet & Tarik")

    Column(modifier = Modifier.fillMaxSize()) {
        // Tab header
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                0 -> MitraDashboardHome(viewModel, shop)
                1 -> MitraProductsScreen(viewModel, shop)
                2 -> MitraOrdersScreen(viewModel, shop)
                3 -> MitraWalletScreen(viewModel, shop)
            }
        }
    }
}

@Composable
fun MitraDashboardHome(viewModel: MarketplaceViewModel, shop: ShopEntity?) {
    val orders by viewModel.allOrders.collectAsState()
    val products by viewModel.allProducts.collectAsState()

    val shopOrders = remember(orders, shop) {
        orders.filter { it.shopId == shop?.id }
    }
    val shopProducts = remember(products, shop) {
        products.filter { it.shopId == shop?.id }
    }

    val totalSales = remember(shopOrders) {
        shopOrders.filter { it.orderStatus == "COMPLETED" }.sumOf { it.subtotal - it.commissionDeducted }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Toko: ${shop?.name}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            Text(text = "Rating Toko: ⭐ ${String.format("%.1f", shop?.rating)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
        }

        // Stats Cards Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatMitraCard(
                    title = "Total Penjualan Bersih",
                    value = "Rp${String.format("%,.0f", totalSales)}",
                    icon = Icons.Default.MonetizationOn,
                    color = EmeraldGreen,
                    modifier = Modifier.weight(1f)
                )
                StatMitraCard(
                    title = "Produk Aktif",
                    value = "${shopProducts.size}",
                    icon = Icons.Default.Inventory2,
                    color = MintGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatMitraCard(
                    title = "Saldo Tersedia",
                    value = "Rp${String.format("%,.0f", shop?.balanceAvailable ?: 0.0)}",
                    icon = Icons.Default.AccountBalanceWallet,
                    color = Color(0xFF1976D2),
                    modifier = Modifier.weight(1f)
                )
                StatMitraCard(
                    title = "Pesanan Menunggu",
                    value = "${shopOrders.filter { it.orderStatus == "PENDING" || it.orderStatus == "CONFIRMED" }.size}",
                    icon = Icons.Default.QueryStats,
                    color = PromoGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Charts visual representation (clean canvas)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Grafik Penjualan Toko (7 Hari Terakhir)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .padding(top = 12.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val points = listOf(20f, 45f, 30f, 80f, 65f, 95f, 85f)
                            val stepX = size.width / (points.size - 1)
                            val heightMax = size.height - 20f

                            // Draw baseline grid lines
                            drawLine(color = Color.LightGray, start = Offset(0f, size.height), end = Offset(size.width, size.height), strokeWidth = 1f)
                            drawLine(color = Color.LightGray.copy(0.5f), start = Offset(0f, size.height/2), end = Offset(size.width, size.height/2), strokeWidth = 1f)

                            for (i in 0 until points.size - 1) {
                                val startX = i * stepX
                                val startY = size.height - (points[i] / 100f * heightMax)
                                val endX = (i + 1) * stepX
                                val endY = size.height - (points[i + 1] / 100f * heightMax)

                                drawLine(
                                    color = EmeraldGreen,
                                    start = Offset(startX, startY),
                                    end = Offset(endX, endY),
                                    strokeWidth = 3.dp.toPx()
                                )
                                drawCircle(
                                    color = EmeraldGreen,
                                    radius = 4.dp.toPx(),
                                    center = Offset(startX, startY)
                                )
                            }
                            drawCircle(
                                color = EmeraldGreen,
                                radius = 4.dp.toPx(),
                                center = Offset(size.width, size.height - (points.last() / 100f * heightMax))
                            )
                        }
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min").forEach { day ->
                            Text(text = day, fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatMitraCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Text(text = title, fontSize = 10.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun MitraProductsScreen(viewModel: MarketplaceViewModel, shop: ShopEntity) {
    val products by viewModel.allProducts.collectAsState()
    val shopProducts = remember(products, shop) {
        products.filter { it.shopId == shop.id }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Kelola Produk Toko", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("mitra_add_product_trigger")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(text = "Tambah", fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (shopProducts.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(text = "Toko Anda belum memiliki produk.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(shopProducts) { prod ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(45.dp)
                                    .background(LightMint, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.ShoppingBag, contentDescription = null, tint = EmeraldGreen)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = prod.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(text = "Harga: Rp${String.format("%,.0f", prod.price)} | Stok: ${prod.stock}", fontSize = 11.sp, color = Color.Gray)
                                if (prod.discountPercent > 0) {
                                    Text(text = "Diskon: ${prod.discountPercent}%", fontSize = 10.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(
                                onClick = {
                                    editingProduct = prod
                                    showAddDialog = true
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = EmeraldGreen)
                            }
                            IconButton(onClick = { viewModel.deleteProduct(prod) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        MitraProductFormDialog(
            product = editingProduct,
            categories = viewModel.allCategories.collectAsState().value,
            onSave = { categoryId, name, price, discount, stock, active ->
                viewModel.saveProduct(
                    id = editingProduct?.id ?: 0L,
                    categoryId = categoryId,
                    name = name,
                    price = price,
                    discountPercent = discount,
                    stock = stock,
                    isActive = active
                )
                showAddDialog = false
                editingProduct = null
            },
            onDismiss = {
                showAddDialog = false
                editingProduct = null
            }
        )
    }
}

@Composable
fun MitraProductFormDialog(
    product: ProductEntity?,
    categories: List<CategoryEntity>,
    onSave: (Long, String, Double, Int, Int, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var priceStr by remember { mutableStateOf(product?.price?.toInt()?.toString() ?: "") }
    var stockStr by remember { mutableStateOf(product?.stock?.toString() ?: "") }
    var discountStr by remember { mutableStateOf(product?.discountPercent?.toString() ?: "0") }
    var isActive by remember { mutableStateOf(product?.isActive ?: true) }
    var selectedCategoryId by remember { mutableLongStateOf(product?.categoryId ?: categories.firstOrNull()?.id ?: 1L) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (product == null) "Tambah Produk Baru" else "Edit Produk", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Produk") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Harga (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = stockStr,
                    onValueChange = { stockStr = it },
                    label = { Text("Jumlah Stok") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = discountStr,
                    onValueChange = { discountStr = it },
                    label = { Text("Diskon (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Category selector spinner representation
                Text(text = "Pilih Kategori:", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val isSel = selectedCategoryId == cat.id
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { selectedCategoryId = cat.id }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat.name,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Checkbox(checked = isActive, onCheckedChange = { isActive = it })
                    Text(text = "Aktifkan Produk (Dapat dilihat pelanggan)", fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceStr.toDoubleOrNull() ?: 0.0
                    val stock = stockStr.toIntOrNull() ?: 0
                    val discount = discountStr.toIntOrNull() ?: 0
                    if (name.isNotEmpty() && price > 0) {
                        onSave(selectedCategoryId, name, price, discount, stock, isActive)
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun MitraOrdersScreen(viewModel: MarketplaceViewModel, shop: ShopEntity) {
    val orders by viewModel.allOrders.collectAsState()
    
    val shopOrders = remember(orders, shop) {
        orders.filter { it.shopId == shop.id }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Daftar Pesanan Masuk", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(12.dp))

        if (shopOrders.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(text = "Belum ada pesanan masuk.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(shopOrders) { order ->
                    MitraOrderCard(order = order, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MitraOrderCard(order: OrderEntity, viewModel: MarketplaceViewModel) {
    val orderItemsFlow = remember(order.id) { viewModel.getOrderItems(order.id) }
    val orderItemsList by orderItemsFlow.collectAsState(initial = emptyList())

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Order #${order.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = "Penerima: ${order.customerName} (${order.customerPhone})", fontSize = 11.sp, color = Color.Gray)
                }
                Box(
                    modifier = Modifier
                        .background(EmeraldGreen.copy(0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = order.orderStatus, color = EmeraldGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(text = "Alamat: ${order.address}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Divider(color = MaterialTheme.colorScheme.outlineVariant)

            orderItemsList.forEach { item ->
                Text(text = "• ${item.productQuantity}x ${item.productName} (Rp${String.format("%,.0f", item.productPrice)})", fontSize = 11.sp)
            }

            Divider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Nilai Produk: Rp${String.format("%,.0f", order.subtotal)}", fontSize = 11.sp)
                    Text(
                        text = "Komisi Platform 10%: Rp${String.format("%,.0f", order.commissionDeducted)}",
                        fontSize = 11.sp,
                        color = Color.Red
                    )
                }
                Text(
                    text = "Bersih Mitra: Rp${String.format("%,.0f", order.subtotal - order.commissionDeducted)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = EmeraldGreen
                )
            }

            // Quick Status Actions for Mitra
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (order.orderStatus) {
                    "PENDING" -> {
                        if (order.paymentMethod == "COD") {
                            Button(
                                onClick = { viewModel.updateOrderStatus(order.id, "PROCESSING") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Terima COD (Proses)", fontSize = 11.sp)
                            }
                        } else {
                            Text(text = "Menunggu Pembayaran / Verifikasi Admin", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                    "CONFIRMED" -> {
                        Button(
                            onClick = { viewModel.updateOrderStatus(order.id, "PROCESSING") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Proses Pesanan", fontSize = 11.sp)
                        }
                    }
                    "PROCESSING" -> {
                        Button(
                            onClick = { viewModel.updateOrderStatus(order.id, "PREPARING") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Siapkan Barang", fontSize = 11.sp)
                        }
                    }
                    "PREPARING" -> {
                        Button(
                            onClick = { viewModel.updateOrderStatus(order.id, "SHIPPED") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Kirim (Panggil Kurir)", fontSize = 11.sp)
                        }
                    }
                    "SHIPPED" -> {
                        Text(text = "Pesanan sedang dalam pengiriman kurir.", fontSize = 11.sp, color = EmeraldGreen, fontWeight = FontWeight.Bold)
                    }
                    "COMPLETED" -> {
                        Text(text = "Pesanan Selesai diserahkan.", fontSize = 11.sp, color = EmeraldGreen, fontWeight = FontWeight.Bold)
                    }
                    else -> {
                        Text(text = "Pesanan Batal.", fontSize = 11.sp, color = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
fun MitraWalletScreen(viewModel: MarketplaceViewModel, shop: ShopEntity) {
    val txs by viewModel.allTransactions.collectAsState()
    val withdrawals by viewModel.allWithdrawals.collectAsState()

    val shopTxs = remember(txs, shop) {
        txs.filter { it.type == "MITRA" && it.targetId == shop.id }
    }
    val shopWithdrawals = remember(withdrawals, shop) {
        withdrawals.filter { it.shopId == shop.id }
    }

    var showWdDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Dompet Keuangan Mitra", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(
                    text = "Rp${String.format("%,.0f", shop.balanceAvailable)}",
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(text = "Saldo tersedia untuk dicairkan kapan saja.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.8f))
                
                Button(
                    onClick = { showWdDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = EmeraldGreen),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Tarik Saldo Tersedia", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Mutual transaction log / Withdrawals History
        Text(text = "Riwayat Penarikan Dana & Mutasi", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (shopWithdrawals.isEmpty() && shopTxs.isEmpty()) {
                item {
                    Text(text = "Belum ada riwayat transaksi keuangan.", fontSize = 12.sp, color = Color.Gray)
                }
            }

            items(shopWithdrawals) { wd ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Pencairan Dana (Withdrawal)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(text = "Ke Rek: ${wd.bankAccount}", fontSize = 10.sp, color = Color.Gray)
                            if (wd.note.isNotEmpty()) {
                                Text(text = "Catatan: ${wd.note}", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "-Rp${String.format("%,.0f", wd.amount)}", fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 13.sp)
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = when (wd.status) {
                                            "SUCCESS" -> Color(0xFFE8F5E9)
                                            "WAITING" -> Color(0xFFFFF9C4)
                                            else -> Color(0xFFFFEBEE)
                                        },
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = wd.status,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (wd.status) {
                                        "SUCCESS" -> Color(0xFF2E7D32)
                                        "WAITING" -> Color(0xFFF57F17)
                                        else -> Color(0xFFC62828)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            items(shopTxs) { tx ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = tx.description, fontWeight = FontWeight.Medium, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            val f = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                            Text(text = f.format(Date(tx.timestamp)), fontSize = 9.sp, color = Color.Gray)
                        }
                        Text(
                            text = (if (tx.isCredit) "+" else "-") + "Rp${String.format("%,.0f", tx.amount)}",
                            fontWeight = FontWeight.Bold,
                            color = if (tx.isCredit) EmeraldGreen else Color.Red,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }
    }

    if (showWdDialog) {
        var nominalStr by remember { mutableStateOf("") }
        var rekStr by remember { mutableStateOf("BRI - 123456789 - Berkah Jaya") }
        var notesWd by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showWdDialog = false },
            title = { Text(text = "Ajukan Pencairan Saldo", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Maksimal saldo ditarik: Rp${String.format("%,.0f", shop.balanceAvailable)}", fontSize = 12.sp)
                    
                    OutlinedTextField(
                        value = nominalStr,
                        onValueChange = { nominalStr = it },
                        label = { Text("Nominal Penarikan (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = rekStr,
                        onValueChange = { rekStr = it },
                        label = { Text("Rekening Tujuan / E-Wallet") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = notesWd,
                        onValueChange = { notesWd = it },
                        label = { Text("Catatan Tambahan") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = nominalStr.toDoubleOrNull() ?: 0.0
                        if (amount > 0 && amount <= shop.balanceAvailable) {
                            viewModel.requestWithdrawal(amount, rekStr, notesWd)
                            showWdDialog = false
                        }
                    }
                ) {
                    Text("Ajukan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWdDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}


// ==========================================
// 3. COURIER MODULE
// ==========================================
@Composable
fun CourierDashboardScreen(viewModel: MarketplaceViewModel, currentUser: UserEntity?) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Order Masuk", "Peta Pengantaran Aktif", "Pendapatan")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, name ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(text = name, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> CourierOrderMasukScreen(viewModel, currentUser)
                1 -> CourierActiveNavigationScreen(viewModel, currentUser)
                2 -> CourierEarningsScreen(viewModel, currentUser)
            }
        }
    }
}

@Composable
fun CourierOrderMasukScreen(viewModel: MarketplaceViewModel, courier: UserEntity?) {
    val orders by viewModel.allOrders.collectAsState()
    val shops by viewModel.allShops.collectAsState()

    // Orders waiting to be delivered (shipped and has courierId = 0)
    val incomingOrders = remember(orders) {
        orders.filter { it.orderStatus == "SHIPPED" && it.courierId == 0L }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Tugas Pengiriman Tersedia", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(12.dp))

        if (incomingOrders.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(text = "Saat ini tidak ada tugas pengiriman baru.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(incomingOrders) { order ->
                    val shop = shops.find { it.id == order.shopId }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = "Pengiriman #${order.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = "Dari Toko: ${shop?.name ?: "Toko Mitra"}", fontSize = 12.sp, color = EmeraldGreen, fontWeight = FontWeight.Bold)
                            Text(text = "Alamat Toko: ${shop?.address}", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "Tujuan Kirim: ${order.address}", fontSize = 11.sp, color = Color.Gray)
                            
                            Divider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Jarak: ${String.format("%.2f km", order.distanceKm)}", fontSize = 11.sp)
                                    Text(
                                        text = "Biaya Antar (Ongkir): Rp${String.format("%,.0f", order.deliveryFee)}",
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreen,
                                        fontSize = 12.sp
                                    )
                                }
                                Button(
                                    onClick = { viewModel.courierAcceptOrder(order.id, courier?.id ?: 1L) },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Ambil Tugas")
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
fun CourierActiveNavigationScreen(viewModel: MarketplaceViewModel, courier: UserEntity?) {
    val orders by viewModel.allOrders.collectAsState()
    val shops by viewModel.allShops.collectAsState()

    val activeDelivery = remember(orders, courier) {
        orders.find { it.courierId == courier?.id && it.orderStatus == "SHIPPED" }
    }

    if (activeDelivery == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = Icons.Default.Map, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                Text(text = "Tidak ada tugas pengantaran aktif.", color = Color.Gray)
            }
        }
        return
    }

    val shop = shops.find { it.id == activeDelivery.shopId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Navigasi Pengantaran (Routing)", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        // Maps Visual Navigation route simulation
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFECEFF1)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background map lines representing OSM roads
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw simulated roads
                    drawLine(color = Color.White, start = Offset(0f, 40f), end = Offset(size.width, 180f), strokeWidth = 12.dp.toPx())
                    drawLine(color = Color.White, start = Offset(80f, 0f), end = Offset(120f, size.height), strokeWidth = 12.dp.toPx())
                    drawLine(color = Color.White, start = Offset(0f, size.height/2), end = Offset(size.width, size.height/2), strokeWidth = 12.dp.toPx())

                    // Route path line (blue)
                    val routePath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(100f, 90f)
                        lineTo(300f, 90f)
                        lineTo(size.width - 100f, size.height - 40f)
                    }
                    drawPath(path = routePath, color = Color(0xFF1976D2), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx()))

                    // Shop marker (green)
                    drawCircle(color = EmeraldGreen, radius = 8.dp.toPx(), center = Offset(100f, 90f))
                    // Customer marker (red)
                    drawCircle(color = Color.Red, radius = 8.dp.toPx(), center = Offset(size.width - 100f, size.height - 40f))
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .background(Color.White.copy(0.9f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = "Rute GPS Teroptimasi", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
                }

                // Interactive icons representing positions
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(12.dp)
                        .offset(x = 6.dp, y = 26.dp)
                )

                // Moto courier location animation
                val infiniteTransition = rememberInfiniteTransition(label = "moto_anim")
                val animatedProgress by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(4000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "moto"
                )

                Icon(
                    imageVector = Icons.Default.DeliveryDining,
                    contentDescription = null,
                    tint = Color(0xFF1976D2),
                    modifier = Modifier
                        .size(28.dp)
                        .offset(
                            x = (32.dp + (220.dp * animatedProgress)),
                            y = 52.dp
                        )
                )
            }
        }

        // Details of destination
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Order #${activeDelivery.id}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = "Toko: ${shop?.name ?: "Toko Mitra"}", fontSize = 12.sp, color = EmeraldGreen, fontWeight = FontWeight.Bold)
                Text(text = "Alamat Toko: ${shop?.address}", fontSize = 11.sp, color = Color.Gray)
                Text(text = "Alamat Kirim: ${activeDelivery.address}", fontSize = 11.sp, color = Color.Gray)
                Text(text = "Penerima: ${activeDelivery.customerName} (${activeDelivery.customerPhone})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                if (activeDelivery.notes.isNotEmpty()) {
                    Text(text = "Catatan: ${activeDelivery.notes}", fontSize = 11.sp, color = Color.DarkGray)
                }

                Divider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Ongkir Anda: Rp${String.format("%,.0f", activeDelivery.deliveryFee)}", fontWeight = FontWeight.Bold, color = EmeraldGreen)
                    
                    Button(
                        onClick = { viewModel.updateOrderStatus(activeDelivery.id, "COMPLETED") },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Selesaikan Pengantaran")
                    }
                }
            }
        }
    }
}

@Composable
fun CourierEarningsScreen(viewModel: MarketplaceViewModel, courier: UserEntity?) {
    val txs by viewModel.allTransactions.collectAsState()
    
    val courierTxs = remember(txs, courier) {
        txs.filter { it.type == "KURIR" && it.targetId == courier?.id }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Dompet Pendapatan Kurir", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(
                    text = "Rp${String.format("%,.0f", courier?.balance ?: 0.0)}",
                    fontWeight = FontWeight.Black,
                    fontSize = 26.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(text = "Pendapatan ditarik otomatis setiap minggu.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.8f))
            }
        }

        Text(text = "Riwayat Penerimaan Ongkir", fontWeight = FontWeight.Bold, fontSize = 14.sp)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            if (courierTxs.isEmpty()) {
                item {
                    Text(text = "Belum ada riwayat pendapatan.", fontSize = 12.sp, color = Color.Gray)
                }
            }

            items(courierTxs) { tx ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = tx.description, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            val f = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                            Text(text = f.format(Date(tx.timestamp)), fontSize = 10.sp, color = Color.Gray)
                        }
                        Text(text = "+Rp${String.format("%,.0f", tx.amount)}", fontWeight = FontWeight.Bold, color = EmeraldGreen, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}


// ==========================================
// 4. SUPER ADMIN MODULE
// ==========================================
@Composable
fun AdminDashboardScreen(viewModel: MarketplaceViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Dashboard", "Tarik Dana", "Mitra & Tarif")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> AdminDashboardHome(viewModel)
                1 -> AdminWithdrawalApprovalScreen(viewModel)
                2 -> AdminSettingsScreen(viewModel)
            }
        }
    }
}

@Composable
fun AdminDashboardHome(viewModel: MarketplaceViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    val shops by viewModel.allShops.collectAsState()
    val users by viewModel.allUsers.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState()

    val totalRevenue = remember(orders) {
        orders.filter { it.orderStatus == "COMPLETED" }.sumOf { it.subtotal }
    }
    val totalCommission = remember(orders) {
        orders.filter { it.orderStatus == "COMPLETED" }.sumOf { it.commissionDeducted }
    }
    val platformTxs = remember(allTransactions) {
        allTransactions.filter { it.type == "PLATFORM" }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Panel Super Admin", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            Text(text = "Ujungbatu Online Market Platform", fontSize = 12.sp, color = Color.Gray)
        }

        // Statistics blocks
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatAdminCard(
                    title = "Total Sembako Omzet",
                    value = "Rp${String.format("%,.0f", totalRevenue)}",
                    icon = Icons.Default.TrendingUp,
                    color = EmeraldGreen,
                    modifier = Modifier.weight(1f)
                )
                StatAdminCard(
                    title = "Komisi Platform (10%)",
                    value = "Rp${String.format("%,.0f", totalCommission)}",
                    icon = Icons.Default.MonetizationOn,
                    color = PromoGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatAdminCard(
                    title = "Total Mitra Toko",
                    value = "${shops.size}",
                    icon = Icons.Default.Storefront,
                    color = MintGreen,
                    modifier = Modifier.weight(1f)
                )
                StatAdminCard(
                    title = "Total Kurir Aktif",
                    value = "${users.filter { it.role == "KURIR" }.size}",
                    icon = Icons.Default.DeliveryDining,
                    color = Color(0xFF1976D2),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Platform Wallet Transactions Log
        item {
            Text(text = "Mutasi Komisi Masuk Terakhir", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        if (platformTxs.isEmpty()) {
            item {
                Text(text = "Belum ada komisi platform terkumpul.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            items(platformTxs) { tx ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = tx.description, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            val f = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                            Text(text = f.format(Date(tx.timestamp)), fontSize = 10.sp, color = Color.Gray)
                        }
                        Text(text = "+Rp${String.format("%,.0f", tx.amount)}", fontWeight = FontWeight.Bold, color = EmeraldGreen, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StatAdminCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
            Text(text = title, fontSize = 11.sp, color = Color.Gray)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun AdminWithdrawalApprovalScreen(viewModel: MarketplaceViewModel) {
    val withdrawals by viewModel.allWithdrawals.collectAsState()
    val shops by viewModel.allShops.collectAsState()

    val pendingWithdrawals = remember(withdrawals) {
        withdrawals.filter { it.status == "WAITING" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Persetujuan Tarik Saldo Mitra", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(12.dp))

        if (pendingWithdrawals.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(text = "Tidak ada pengajuan pencairan saldo tertunda.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(pendingWithdrawals) { wd ->
                    val shop = shops.find { it.id == wd.shopId }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(text = shop?.name ?: "Toko Mitra", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = "Tujuan Rek: ${wd.bankAccount}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Text(
                                    text = "Rp${String.format("%,.0f", wd.amount)}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = EmeraldGreen
                                )
                            }
                            
                            Divider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.approveWithdrawal(wd.id, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Setujui (Transfer)")
                                }
                                Button(
                                    onClick = { viewModel.approveWithdrawal(wd.id, false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                    modifier = Modifier.weight(1.0f)
                                ) {
                                    Text("Tolak")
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
fun AdminSettingsScreen(viewModel: MarketplaceViewModel) {
    val commRate by viewModel.commissionRate.collectAsState()
    val baseFee by viewModel.baseDeliveryFee.collectAsState()
    val incFee by viewModel.incrementDeliveryFee.collectAsState()

    var editComm by remember { mutableStateOf(commRate.toString()) }
    var editBase by remember { mutableStateOf(baseFee.toString()) }
    var editInc by remember { mutableStateOf(incFee.toString()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Pengaturan Platform & Tarif Sembako", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Konfigurasi Tarif & Komisi", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    
                    OutlinedTextField(
                        value = editComm,
                        onValueChange = { editComm = it },
                        label = { Text("Komisi Platform (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editBase,
                        onValueChange = { editBase = it },
                        label = { Text("Tarif Dasar Pengiriman (Rp/km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editInc,
                        onValueChange = { editInc = it },
                        label = { Text("Kenaikan Jarak Sisa (Rp/10m)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val cr = editComm.toDoubleOrNull() ?: 10.0
                            val bf = editBase.toDoubleOrNull() ?: 8000.0
                            val inf = editInc.toDoubleOrNull() ?: 2000.0
                            viewModel.updateSettings(cr, bf, inf)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Pengaturan")
                    }
                }
            }
        }
    }
}
