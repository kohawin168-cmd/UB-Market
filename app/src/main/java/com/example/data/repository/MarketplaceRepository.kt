package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class MarketplaceRepository(private val dao: MarketplaceDao) {

    // --- Users ---
    val allUsers: Flow<List<UserEntity>> = dao.getAllUsers()
    fun getUsersByRole(role: String): Flow<List<UserEntity>> = dao.getUsersByRole(role)
    suspend fun getUserById(id: Long): UserEntity? = dao.getUserById(id)
    suspend fun getUserByEmail(email: String): UserEntity? = dao.getUserByEmail(email)
    suspend fun insertUser(user: UserEntity): Long = dao.insertUser(user)
    suspend fun updateUser(user: UserEntity) = dao.updateUser(user)

    // --- Shops ---
    val allShops: Flow<List<ShopEntity>> = dao.getAllShops()
    suspend fun getShopByOwnerId(ownerId: Long): ShopEntity? = dao.getShopByOwnerId(ownerId)
    suspend fun getShopById(id: Long): ShopEntity? = dao.getShopById(id)
    suspend fun insertShop(shop: ShopEntity): Long = dao.insertShop(shop)
    suspend fun updateShop(shop: ShopEntity) = dao.updateShop(shop)

    // --- Categories ---
    val allCategories: Flow<List<CategoryEntity>> = dao.getAllCategories()
    suspend fun insertCategory(category: CategoryEntity): Long = dao.insertCategory(category)

    // --- Products ---
    val allProducts: Flow<List<ProductEntity>> = dao.getAllProducts()
    fun getProductsByShop(shopId: Long): Flow<List<ProductEntity>> = dao.getProductsByShop(shopId)
    fun getProductsByCategory(categoryId: Long): Flow<List<ProductEntity>> = dao.getProductsByCategory(categoryId)
    suspend fun getProductById(id: Long): ProductEntity? = dao.getProductById(id)
    suspend fun insertProduct(product: ProductEntity): Long = dao.insertProduct(product)
    suspend fun updateProduct(product: ProductEntity) = dao.updateProduct(product)
    suspend fun deleteProduct(product: ProductEntity) = dao.deleteProduct(product)

    // --- Cart Items ---
    fun getCartItems(userId: Long): Flow<List<CartItemEntity>> = dao.getCartItems(userId)
    suspend fun insertCartItem(item: CartItemEntity): Long = dao.insertCartItem(item)
    suspend fun updateCartItem(item: CartItemEntity) = dao.updateCartItem(item)
    suspend fun deleteCartItem(item: CartItemEntity) = dao.deleteCartItem(item)
    suspend fun clearCart(userId: Long) = dao.clearCart(userId)

    // --- Orders ---
    val allOrders: Flow<List<OrderEntity>> = dao.getAllOrders()
    fun getOrdersByUser(userId: Long): Flow<List<OrderEntity>> = dao.getOrdersByUser(userId)
    fun getOrdersByShop(shopId: Long): Flow<List<OrderEntity>> = dao.getOrdersByShop(shopId)
    fun getOrdersByCourier(courierId: Long): Flow<List<OrderEntity>> = dao.getOrdersByCourier(courierId)
    suspend fun getOrderById(id: Long): OrderEntity? = dao.getOrderById(id)
    suspend fun insertOrder(order: OrderEntity): Long = dao.insertOrder(order)
    suspend fun updateOrder(order: OrderEntity) = dao.updateOrder(order)

    // --- Order Items ---
    fun getOrderItems(orderId: Long): Flow<List<OrderItemEntity>> = dao.getOrderItems(orderId)
    suspend fun insertOrderItem(item: OrderItemEntity): Long = dao.insertOrderItem(item)

    // --- Wallet Transactions ---
    val allTransactions: Flow<List<WalletTransactionEntity>> = dao.getAllTransactions()
    fun getTransactionsByTarget(type: String, targetId: Long): Flow<List<WalletTransactionEntity>> =
        dao.getTransactionsByTarget(type, targetId)
    suspend fun insertTransaction(tx: WalletTransactionEntity): Long = dao.insertTransaction(tx)

    // --- Withdrawals ---
    val allWithdrawals: Flow<List<WithdrawalEntity>> = dao.getAllWithdrawals()
    fun getWithdrawalsByShop(shopId: Long): Flow<List<WithdrawalEntity>> = dao.getWithdrawalsByShop(shopId)
    suspend fun insertWithdrawal(wd: WithdrawalEntity): Long = dao.insertWithdrawal(wd)
    suspend fun updateWithdrawal(wd: WithdrawalEntity) = dao.updateWithdrawal(wd)

    // --- Banners & Promos ---
    val allBannersPromos: Flow<List<BannerPromoEntity>> = dao.getAllBannersPromos()
    suspend fun insertBannerPromo(bp: BannerPromoEntity): Long = dao.insertBannerPromo(bp)

    // --- Notifications ---
    fun getNotifications(userId: Long, role: String): Flow<List<NotificationEntity>> =
        dao.getNotificationsForUser(userId, role)
    suspend fun insertNotification(noti: NotificationEntity): Long = dao.insertNotification(noti)
    suspend fun markNotificationsRead(userId: Long, role: String) = dao.markNotificationsAsRead(userId, role)

    // --- Settings ---
    suspend fun getSettingValue(key: String, defaultValue: String): String {
        return dao.getSetting(key)?.value ?: defaultValue
    }
    suspend fun saveSetting(key: String, value: String) {
        dao.insertSetting(SettingsEntity(key, value))
    }

    // --- Seeding Data ---
    suspend fun checkAndSeedDatabase() {
        val categories = dao.getAllCategories().first()
        if (categories.isNotEmpty()) return // Already seeded

        // Seed Settings
        dao.insertSetting(SettingsEntity("commission_rate", "10")) // 10% commission
        dao.insertSetting(SettingsEntity("base_delivery_fee", "8000")) // Rp 8000 base per km
        dao.insertSetting(SettingsEntity("increment_delivery_fee", "2000")) // Rp 2000 per 10m excess

        // Seed Users
        val adminId = dao.insertUser(
            UserEntity(
                name = "Super Admin Ujungbatu",
                phone = "08111222333",
                email = "admin@ujungbatu.com",
                role = "ADMIN",
                balance = 1250000.0,
                paymentDetails = "QRIS Platform - Merchant ID 998822"
            )
        )

        val m1Id = dao.insertUser(
            UserEntity(
                name = "Ahmad Sugianto (Mitra)",
                phone = "08123456789",
                email = "mitra1@ujungbatu.com",
                role = "MITRA",
                balance = 250000.0,
                paymentDetails = "BRI - 123456789 - Berkah Jaya"
            )
        )

        val m2Id = dao.insertUser(
            UserEntity(
                name = "Siti Aminah (Mitra)",
                phone = "08234567890",
                email = "mitra2@ujungbatu.com",
                role = "MITRA",
                balance = 120000.0,
                paymentDetails = "DANA - 08234567890"
            )
        )

        val c1Id = dao.insertUser(
            UserEntity(
                name = "Budi Santoso (Pelanggan)",
                phone = "08122334455",
                email = "pelanggan@gmail.com",
                role = "PELANGGAN",
                balance = 500000.0, // Preloaded balance for testing
                paymentDetails = "OVO - 08122334455"
            )
        )

        val k1Id = dao.insertUser(
            UserEntity(
                name = "Randi Kurir Kilat",
                phone = "08223344556",
                email = "kurir1@ujungbatu.com",
                role = "KURIR",
                balance = 45000.0,
                paymentDetails = "Gopay - 08223344556"
            )
        )

        // Seed Shops
        val shop1Id = dao.insertShop(
            ShopEntity(
                ownerId = m1Id,
                name = "Minimarket Berkah Jaya",
                status = "ACTIVE",
                rating = 4.8f,
                balanceAvailable = 250000.0,
                balancePending = 0.0,
                address = "Jl. Sudirman No. 45, Ujungbatu",
                latitude = 0.9085,
                longitude = 100.5348
            )
        )

        val shop2Id = dao.insertShop(
            ShopEntity(
                ownerId = m2Id,
                name = "Toko Kelontong Sejahtera",
                status = "ACTIVE",
                rating = 4.6f,
                balanceAvailable = 120000.0,
                balancePending = 0.0,
                address = "Jl. Diponegoro No. 12, Ujungbatu",
                latitude = 0.9098,
                longitude = 100.5312
            )
        )

        // Seed Categories
        val catNames = listOf(
            "Beras" to "rice",
            "Minyak" to "oil",
            "Telur" to "egg",
            "Mie Instan" to "ramen",
            "Frozen Food" to "ice",
            "Makanan" to "restaurant",
            "Minuman" to "local_drink",
            "Snack" to "cookie",
            "Suku" to "milk", // susu
            "Bumbu" to "grain",
            "Air Mineral" to "water_drop",
            "LPG" to "propane_tank",
            "Kesehatan" to "medical_services",
            "Perawatan Tubuh" to "face",
            "ATK" to "edit",
            "Elektronik" to "bolt",
            "Lainnya" to "more_horiz"
        )
        val catIdMap = mutableMapOf<String, Long>()
        for ((name, icon) in catNames) {
            val id = dao.insertCategory(CategoryEntity(name = name, iconName = icon))
            catIdMap[name] = id
        }

        // Seed Products
        val products = listOf(
            ProductEntity(
                shopId = shop1Id,
                categoryId = catIdMap["Beras"] ?: 1L,
                name = "Beras Anak Daro Premium 10kg",
                price = 145000.0,
                originalPrice = 155000.0,
                discountPercent = 6,
                stock = 35,
                imageUri = "rice_premium",
                rating = 4.9f
            ),
            ProductEntity(
                shopId = shop1Id,
                categoryId = catIdMap["Minyak"] ?: 2L,
                name = "Minyak Goreng Bimoli Spesial 2L",
                price = 37500.0,
                originalPrice = 37500.0,
                discountPercent = 0,
                stock = 24,
                imageUri = "oil_bimoli",
                rating = 4.8f
            ),
            ProductEntity(
                shopId = shop2Id,
                categoryId = catIdMap["Telur"] ?: 3L,
                name = "Telur Ayam Ras 1 Papan (30 Butir)",
                price = 51000.0,
                originalPrice = 55000.0,
                discountPercent = 7,
                stock = 15,
                imageUri = "eggs_crate",
                rating = 4.7f
            ),
            ProductEntity(
                shopId = shop1Id,
                categoryId = catIdMap["Mie Instan"] ?: 4L,
                name = "Indomie Goreng Rasa Spesial (Dus - 40 Pcs)",
                price = 114000.0,
                originalPrice = 120000.0,
                discountPercent = 5,
                stock = 8,
                imageUri = "indomie_dus",
                rating = 4.9f
            ),
            ProductEntity(
                shopId = shop2Id,
                categoryId = catIdMap["Frozen Food"] ?: 5L,
                name = "Belfoods Chicken Nugget 500g",
                price = 43000.0,
                originalPrice = 43000.0,
                discountPercent = 0,
                stock = 20,
                imageUri = "nugget_fiesta",
                rating = 4.6f
            ),
            ProductEntity(
                shopId = shop2Id,
                categoryId = catIdMap["LPG"] ?: 12L,
                name = "Tabung Gas LPG 3kg (Isi Ulang)",
                price = 22000.0,
                originalPrice = 22000.0,
                discountPercent = 0,
                stock = 12,
                imageUri = "lpg_melon",
                rating = 4.5f
            ),
            ProductEntity(
                shopId = shop1Id,
                categoryId = catIdMap["Air Mineral"] ?: 11L,
                name = "Aqua Air Mineral Dus (600ml x 24 Pcs)",
                price = 52000.0,
                originalPrice = 52000.0,
                discountPercent = 0,
                stock = 45,
                imageUri = "aqua_dus",
                rating = 4.8f
            ),
            ProductEntity(
                shopId = shop1Id,
                categoryId = catIdMap["Snack"] ?: 8L,
                name = "Roma Kelapa Biskuit 300g",
                price = 12500.0,
                originalPrice = 14000.0,
                discountPercent = 10,
                stock = 50,
                imageUri = "roma_kelapa",
                rating = 4.7f
            ),
            ProductEntity(
                shopId = shop2Id,
                categoryId = catIdMap["Minuman"] ?: 7L,
                name = "Teh Pucuk Harum 350ml (Karton - 24 Pcs)",
                price = 68000.0,
                originalPrice = 72000.0,
                discountPercent = 5,
                stock = 10,
                imageUri = "teh_pucuk",
                rating = 4.8f
            ),
            ProductEntity(
                shopId = shop2Id,
                categoryId = catIdMap["Kesehatan"] ?: 13L,
                name = "Tolakan Angin Cair SidoMuncul (Dus - 12 Sachet)",
                price = 42000.0,
                originalPrice = 42000.0,
                discountPercent = 0,
                stock = 30,
                imageUri = "tolak_angin",
                rating = 4.9f
            )
        )
        for (prod in products) {
            dao.insertProduct(prod)
        }

        // Seed Banners, Promos, Vouchers
        dao.insertBannerPromo(
            BannerPromoEntity(
                title = "Diskon Akbar Akhir Bulan!",
                description = "Belanja sembako hemat di Ujungbatu Online Market, diskon s/d 20%",
                type = "BANNER",
                imageUrl = "banner_all_discount"
            )
        )
        dao.insertBannerPromo(
            BannerPromoEntity(
                title = "Gratis Ongkir Akhir Pekan!",
                description = "Mulai belanja di Minimarket Berkah Jaya gratis ongkos kirim s/d 2km",
                type = "BANNER",
                imageUrl = "banner_free_delivery"
            )
        )
        dao.insertBannerPromo(
            BannerPromoEntity(
                title = "Voucher Sembako Hemat",
                description = "Gunakan voucher HEMAT10 untuk potongan langsung Rp 10.000",
                discountValue = 10000.0,
                type = "VOUCHER",
                code = "HEMAT10"
            )
        )
        dao.insertBannerPromo(
            BannerPromoEntity(
                title = "Voucher Berkah Baru",
                description = "Gunakan kode BERKAH25 untuk potongan Rp 25.000 khusus belanja pertama",
                discountValue = 25000.0,
                type = "VOUCHER",
                code = "BERKAH25"
            )
        )

        // Seed initial notifications
        dao.insertNotification(
            NotificationEntity(
                userId = c1Id,
                role = "PELANGGAN",
                title = "Selamat Datang!",
                message = "Selamat bergabung di Ujungbatu Online Market. Nikmati kemudahan belanja sembako dari rumah!"
            )
        )
        dao.insertNotification(
            NotificationEntity(
                userId = m1Id,
                role = "MITRA",
                title = "Toko Aktif",
                message = "Toko Anda 'Minimarket Berkah Jaya' telah disetujui oleh Super Admin. Silakan mengunggah produk pertama Anda!"
            )
        )
    }
}
