package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.repository.MarketplaceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MarketplaceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MarketplaceRepository
    
    // --- Current Active User & Role Simulation ---
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _currentRole = MutableStateFlow("PELANGGAN") // PELANGGAN, MITRA, ADMIN, KURIR
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    private val _currentShop = MutableStateFlow<ShopEntity?>(null)
    val currentShop: StateFlow<ShopEntity?> = _currentShop.asStateFlow()

    // --- State Flows from DB ---
    val allShops: StateFlow<List<ShopEntity>>
    val allProducts: StateFlow<List<ProductEntity>>
    val allCategories: StateFlow<List<CategoryEntity>>
    val allBannersPromos: StateFlow<List<BannerPromoEntity>>
    val allOrders: StateFlow<List<OrderEntity>>
    val allWithdrawals: StateFlow<List<WithdrawalEntity>>
    val allTransactions: StateFlow<List<WalletTransactionEntity>>
    val allUsers: StateFlow<List<UserEntity>>

    // Combined or filtered lists
    private val _cartItems = MutableStateFlow<List<CartItemWithProduct>>(emptyList())
    val cartItems: StateFlow<List<CartItemWithProduct>> = _cartItems.asStateFlow()

    private val _userNotifications = MutableStateFlow<List<NotificationEntity>>(emptyList())
    val userNotifications: StateFlow<List<NotificationEntity>> = _userNotifications.asStateFlow()

    // Configuration Settings
    private val _commissionRate = MutableStateFlow(10.0) // %
    val commissionRate: StateFlow<Double> = _commissionRate.asStateFlow()

    private val _baseDeliveryFee = MutableStateFlow(8000.0) // Rp per km
    val baseDeliveryFee: StateFlow<Double> = _baseDeliveryFee.asStateFlow()

    private val _incrementDeliveryFee = MutableStateFlow(2000.0) // Rp per 10m
    val incrementDeliveryFee: StateFlow<Double> = _incrementDeliveryFee.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MarketplaceRepository(database.marketplaceDao())

        // Create hot flows
        allShops = repository.allShops.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allProducts = repository.allProducts.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allCategories = repository.allCategories.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allBannersPromos = repository.allBannersPromos.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allOrders = repository.allOrders.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allWithdrawals = repository.allWithdrawals.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allTransactions = repository.allTransactions.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        allUsers = repository.allUsers.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        viewModelScope.launch {
            // Seed database if empty
            repository.checkAndSeedDatabase()
            
            // Load Initial Active Settings
            _commissionRate.value = repository.getSettingValue("commission_rate", "10").toDoubleOrNull() ?: 10.0
            _baseDeliveryFee.value = repository.getSettingValue("base_delivery_fee", "8000").toDoubleOrNull() ?: 8000.0
            _incrementDeliveryFee.value = repository.getSettingValue("increment_delivery_fee", "2000").toDoubleOrNull() ?: 2000.0

            // Set default simulated user (Budi Santoso - Customer)
            val defaultUser = repository.getUserByEmail("pelanggan@gmail.com")
            _currentUser.value = defaultUser
            
            // Observe Cart Items for active user
            currentUser.filterNotNull().collectLatest { user ->
                repository.getCartItems(user.id).collect { items ->
                    val resolved = items.mapNotNull { cartItem ->
                        val product = repository.getProductById(cartItem.productId)
                        if (product != null) {
                            CartItemWithProduct(cartItem, product)
                        } else null
                    }
                    _cartItems.value = resolved
                }
            }
        }

        // Observe Notifications for active user & role
        viewModelScope.launch {
            combine(currentUser, currentRole) { user, role ->
                user to role
            }.collectLatest { (user, role) ->
                if (user != null) {
                    repository.getNotifications(user.id, role).collect { notifs ->
                        _userNotifications.value = notifs
                    }
                }
            }
        }
    }

    // --- Role Switching Utility ---
    fun switchRole(role: String) {
        _currentRole.value = role
        viewModelScope.launch {
            when (role) {
                "PELANGGAN" -> {
                    val user = repository.getUserByEmail("pelanggan@gmail.com")
                    _currentUser.value = user
                    _currentShop.value = null
                }
                "MITRA" -> {
                    val user = repository.getUserByEmail("mitra1@ujungbatu.com")
                    _currentUser.value = user
                    if (user != null) {
                        _currentShop.value = repository.getShopByOwnerId(user.id)
                    }
                }
                "ADMIN" -> {
                    val user = repository.getUserByEmail("admin@ujungbatu.com")
                    _currentUser.value = user
                    _currentShop.value = null
                }
                "KURIR" -> {
                    val user = repository.getUserByEmail("kurir1@ujungbatu.com")
                    _currentUser.value = user
                    _currentShop.value = null
                }
            }
        }
    }

    // --- Settings Management (Admin) ---
    fun updateSettings(commRate: Double, baseFee: Double, incFee: Double) {
        _commissionRate.value = commRate
        _baseDeliveryFee.value = baseFee
        _incrementDeliveryFee.value = incFee
        viewModelScope.launch {
            repository.saveSetting("commission_rate", commRate.toString())
            repository.saveSetting("base_delivery_fee", baseFee.toString())
            repository.saveSetting("increment_delivery_fee", incFee.toString())
        }
    }

    // --- Product Management (Mitra) ---
    fun saveProduct(
        id: Long = 0,
        categoryId: Long,
        name: String,
        price: Double,
        discountPercent: Int,
        stock: Int,
        isActive: Boolean
    ) {
        val shop = _currentShop.value ?: return
        viewModelScope.launch {
            val originalPrice = if (discountPercent > 0) price / (1.0 - (discountPercent / 100.0)) else price
            val product = ProductEntity(
                id = id,
                shopId = shop.id,
                categoryId = categoryId,
                name = name,
                price = price,
                originalPrice = originalPrice,
                discountPercent = discountPercent,
                stock = stock,
                imageUri = if (id > 0) repository.getProductById(id)?.imageUri ?: "default_product" else "default_product",
                isActive = isActive
            )
            if (id > 0) {
                repository.updateProduct(product)
            } else {
                repository.insertProduct(product)
            }
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    // --- Cart Management ---
    fun addToCart(productId: Long) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val existing = _cartItems.value.find { it.cartItem.productId == productId }
            if (existing != null) {
                repository.updateCartItem(existing.cartItem.copy(quantity = existing.cartItem.quantity + 1))
            } else {
                repository.insertCartItem(CartItemEntity(userId = user.id, productId = productId, quantity = 1))
            }
        }
    }

    fun updateCartQuantity(cartItemId: Long, quantity: Int) {
        if (quantity <= 0) {
            viewModelScope.launch {
                val item = _cartItems.value.find { it.cartItem.id == cartItemId }
                if (item != null) repository.deleteCartItem(item.cartItem)
            }
        } else {
            viewModelScope.launch {
                val item = _cartItems.value.find { it.cartItem.id == cartItemId }
                if (item != null) {
                    repository.updateCartItem(item.cartItem.copy(quantity = quantity))
                }
            }
        }
    }

    fun removeFromCart(cartItemId: Long) {
        viewModelScope.launch {
            val item = _cartItems.value.find { it.cartItem.id == cartItemId }
            if (item != null) repository.deleteCartItem(item.cartItem)
        }
    }

    // --- Delivery Cost Engine ---
    fun calculateDeliveryCost(distanceKm: Double): DeliveryCostResult {
        val baseRate = _baseDeliveryFee.value
        val incrementRate = _incrementDeliveryFee.value
        val baseFee = distanceKm * baseRate

        val remainingMeters = ((distanceKm % 1.0) * 1000).toInt()
        val excessMeters = if (remainingMeters > 100) 100 else remainingMeters
        val increments = excessMeters / 10
        val additionalFee = increments * incrementRate
        val totalFee = baseFee + additionalFee

        // Estimate time: roughly 3 minutes per km
        val minutes = (distanceKm * 3).toInt().coerceAtLeast(5)

        return DeliveryCostResult(
            distanceKm = distanceKm,
            baseFee = baseFee,
            additionalFee = additionalFee,
            totalFee = totalFee,
            estimatedMinutes = minutes
        )
    }

    // --- Checkout System ---
    fun checkout(
        customerName: String,
        customerPhone: String,
        address: String,
        paymentMethod: String,
        distanceKm: Double,
        notes: String = ""
    ) {
        val user = _currentUser.value ?: return
        val currentCart = _cartItems.value
        if (currentCart.isEmpty()) return

        viewModelScope.launch {
            // Group by shopId to support multi-shop or process per shop
            val shopGroups = currentCart.groupBy { it.product.shopId }

            for ((shopId, items) in shopGroups) {
                val subtotal = items.sumOf { it.product.price * it.cartItem.quantity }
                val deliveryCost = calculateDeliveryCost(distanceKm)
                val totalPayable = subtotal + deliveryCost.totalFee
                
                // Automatic 10% Platform Commission
                val commRate = _commissionRate.value / 100.0
                val platformCommission = subtotal * commRate

                // Insert main Order
                val orderId = repository.insertOrder(
                    OrderEntity(
                        userId = user.id,
                        shopId = shopId,
                        customerName = customerName,
                        customerPhone = customerPhone,
                        address = address,
                        gpsLatitude = 0.9080 + (Math.random() - 0.5) * 0.02, // simulated near center
                        gpsLongitude = 100.5342 + (Math.random() - 0.5) * 0.02,
                        distanceKm = distanceKm,
                        deliveryFee = deliveryCost.totalFee,
                        subtotal = subtotal,
                        totalPaid = totalPayable,
                        commissionDeducted = platformCommission,
                        paymentMethod = paymentMethod,
                        paymentProofUri = if (paymentMethod == "COD") "" else "receipt_placeholder",
                        paymentStatus = if (paymentMethod == "COD") "COD" else "PENDING",
                        orderStatus = if (paymentMethod == "COD") "CONFIRMED" else "PENDING",
                        notes = notes
                    )
                )

                // Insert items
                for (item in items) {
                    repository.insertOrderItem(
                        OrderItemEntity(
                            orderId = orderId,
                            productId = item.product.id,
                            productName = item.product.name,
                            productPrice = item.product.price,
                            productQuantity = item.cartItem.quantity,
                            productImage = item.product.imageUri
                        )
                    )

                    // Update local stock
                    val remainingStock = (item.product.stock - item.cartItem.quantity).coerceAtLeast(0)
                    repository.updateProduct(item.product.copy(stock = remainingStock))
                }

                // Send notifications
                // Notification to Customer
                repository.insertNotification(
                    NotificationEntity(
                        userId = user.id,
                        role = "PELANGGAN",
                        title = "Pesanan Berhasil Dibuat",
                        message = "Pesanan Anda senilai Rp${String.format("%,.0f", totalPayable)} sedang menunggu pembayaran/proses."
                    )
                )

                // Notification to Merchant
                val shop = repository.getShopById(shopId)
                if (shop != null) {
                    repository.insertNotification(
                        NotificationEntity(
                            userId = shop.ownerId,
                            role = "MITRA",
                            title = "Order Masuk Baru",
                            message = "Ada pesanan baru masuk senilai Rp${String.format("%,.0f", subtotal)} dari $customerName."
                        )
                    )
                }

                // Notification to Admin
                val adminUser = repository.allUsers.first().find { it.role == "ADMIN" }
                if (adminUser != null) {
                    repository.insertNotification(
                        NotificationEntity(
                            userId = adminUser.id,
                            role = "ADMIN",
                            title = "Pesanan Baru Masuk",
                            message = "Order baru #$orderId untuk toko ${shop?.name ?: "Mitra"} dengan komisi estimasi Rp${String.format("%,.0f", platformCommission)}."
                        )
                    )
                }
            }

            // Clear Cart
            repository.clearCart(user.id)
        }
    }

    // --- Order & Wallet Lifecycle Management ---
    fun updateOrderStatus(orderId: Long, newStatus: String) {
        viewModelScope.launch {
            val order = repository.getOrderById(orderId) ?: return@launch
            val oldStatus = order.orderStatus
            if (oldStatus == newStatus) return@launch

            // Update order status in DB
            val updatedOrder = order.copy(orderStatus = newStatus)
            repository.updateOrder(updatedOrder)

            // Notifications based on role triggers
            repository.insertNotification(
                NotificationEntity(
                    userId = order.userId,
                    role = "PELANGGAN",
                    title = "Status Pesanan Diperbarui",
                    message = "Pesanan Anda saat ini berstatus: $newStatus."
                )
            )

            // If order status is set to COMPLETED (Selesai), perform financial settlement:
            if (newStatus == "COMPLETED") {
                // 1. Credit 90% product price to Merchant (Mitra) wallet balance
                val shop = repository.getShopById(order.shopId)
                if (shop != null) {
                    val netMerchantIncome = order.subtotal - order.commissionDeducted
                    
                    // Split into AVAILABLE directly or PENDING depending on hold logic.
                    // For simulation, let's credit directly to available balance, making it instant!
                    val updatedShop = shop.copy(
                        balanceAvailable = shop.balanceAvailable + netMerchantIncome
                    )
                    repository.updateShop(updatedShop)

                    // Update User table balance as well to sync
                    val shopOwner = repository.getUserById(shop.ownerId)
                    if (shopOwner != null) {
                        repository.updateUser(shopOwner.copy(balance = shopOwner.balance + netMerchantIncome))
                    }

                    // Record transaction for Merchant
                    repository.insertTransaction(
                        WalletTransactionEntity(
                            type = "MITRA",
                            targetId = shop.id,
                            amount = netMerchantIncome,
                            isCredit = true,
                            description = "Penjualan selesai Order #$orderId (Potong Komisi 10% Rp${String.format("%,.0f", order.commissionDeducted)})"
                        )
                    )

                    // Send notification to Merchant
                    repository.insertNotification(
                        NotificationEntity(
                            userId = shop.ownerId,
                            role = "MITRA",
                            title = "Saldo Bertambah",
                            message = "Pendapatan bersih Rp${String.format("%,.0f", netMerchantIncome)} masuk ke Saldo Tersedia Anda dari Order #$orderId."
                        )
                    )
                }

                // 2. Credit 10% commission to Platform Wallet
                val adminUser = repository.allUsers.first().find { it.role == "ADMIN" }
                if (adminUser != null) {
                    repository.updateUser(adminUser.copy(balance = adminUser.balance + order.commissionDeducted))
                    
                    repository.insertTransaction(
                        WalletTransactionEntity(
                            type = "PLATFORM",
                            targetId = 0,
                            amount = order.commissionDeducted,
                            isCredit = true,
                            description = "Komisi Platform 10% dari Order #$orderId"
                        )
                    )

                    repository.insertNotification(
                        NotificationEntity(
                            userId = adminUser.id,
                            role = "ADMIN",
                            title = "Komisi Platform Masuk",
                            message = "Komisi sebesar Rp${String.format("%,.0f", order.commissionDeducted)} masuk ke rekening platform dari Order #$orderId."
                        )
                    )
                }

                // 3. Credit 100% Delivery fee to Courier Wallet
                if (order.courierId > 0) {
                    val courierUser = repository.getUserById(order.courierId)
                    if (courierUser != null) {
                        repository.updateUser(courierUser.copy(balance = courierUser.balance + order.deliveryFee))

                        repository.insertTransaction(
                            WalletTransactionEntity(
                                type = "KURIR",
                                targetId = order.courierId,
                                amount = order.deliveryFee,
                                isCredit = true,
                                description = "Ongkir Order Pengiriman #$orderId"
                            )
                        )

                        repository.insertNotification(
                            NotificationEntity(
                                userId = order.courierId,
                                role = "KURIR",
                                title = "Ongkos Kirim Masuk",
                                message = "Biaya pengiriman Rp${String.format("%,.0f", order.deliveryFee)} ditambahkan ke saldo Anda."
                            )
                        )
                    }
                }
            }

            // If order status is set to SHIPPED (Diantar) or PREPARING (Disiapkan)
            if (newStatus == "SHIPPED") {
                // If Courier not assigned yet, assign random courier for simulation
                if (order.courierId == 0L) {
                    val couriers = repository.allUsers.first().filter { it.role == "KURIR" }
                    if (couriers.isNotEmpty()) {
                        val chosenCourier = couriers.random()
                        repository.updateOrder(updatedOrder.copy(courierId = chosenCourier.id))

                        repository.insertNotification(
                            NotificationEntity(
                                userId = chosenCourier.id,
                                role = "KURIR",
                                title = "Tugas Pengiriman Baru",
                                message = "Anda ditugaskan mengantar pesanan #$orderId senilai Rp${String.format("%,.0f", order.deliveryFee)}."
                            )
                        )
                    }
                }
            }
        }
    }

    // --- Payments Verification (Admin) ---
    fun verifyPayment(orderId: Long, isApproved: Boolean) {
        viewModelScope.launch {
            val order = repository.getOrderById(orderId) ?: return@launch
            if (isApproved) {
                repository.updateOrder(order.copy(paymentStatus = "VERIFIED", orderStatus = "CONFIRMED"))
                repository.insertNotification(
                    NotificationEntity(
                        userId = order.userId,
                        role = "PELANGGAN",
                        title = "Pembayaran Terverifikasi",
                        message = "Bukti transfer Order #$orderId telah disetujui Admin. Pesanan Anda diproses."
                    )
                )
            } else {
                repository.updateOrder(order.copy(paymentStatus = "FAILED", orderStatus = "CANCELLED"))
                repository.insertNotification(
                    NotificationEntity(
                        userId = order.userId,
                        role = "PELANGGAN",
                        title = "Pembayaran Ditolak",
                        message = "Bukti transfer Order #$orderId ditolak Admin. Pesanan dibatalkan."
                    )
                )
            }
        }
    }

    // --- Withdrawals (Pencairan Saldo) ---
    fun requestWithdrawal(amount: Double, bankAccount: String, note: String = "") {
        val shop = _currentShop.value ?: return
        if (amount <= 0 || shop.balanceAvailable < amount) return

        viewModelScope.launch {
            // Deduct from available balance first (hold it)
            val updatedShop = shop.copy(balanceAvailable = shop.balanceAvailable - amount)
            repository.updateShop(updatedShop)

            // Sync with User balance
            val owner = repository.getUserById(shop.ownerId)
            if (owner != null) {
                repository.updateUser(owner.copy(balance = owner.balance - amount))
            }

            // Create withdrawal request
            val withdrawalId = repository.insertWithdrawal(
                WithdrawalEntity(
                    shopId = shop.id,
                    amount = amount,
                    bankAccount = bankAccount,
                    status = "WAITING",
                    note = note
                )
            )

            // Notify Admin
            val adminUser = repository.allUsers.first().find { it.role == "ADMIN" }
            if (adminUser != null) {
                repository.insertNotification(
                    NotificationEntity(
                        userId = adminUser.id,
                        role = "ADMIN",
                        title = "Pengajuan Tarik Saldo",
                        message = "Toko '${shop.name}' mengajukan pencairan saldo sebesar Rp${String.format("%,.0f", amount)}."
                    )
                )
            }

            // Notify Merchant
            repository.insertNotification(
                NotificationEntity(
                    userId = shop.ownerId,
                    role = "MITRA",
                    title = "Tarik Saldo Diproses",
                    message = "Pengajuan penarikan dana Rp${String.format("%,.0f", amount)} sedang menunggu verifikasi Admin."
                )
            )

            // Record transaction of type Withdrawal Request Out
            repository.insertTransaction(
                WalletTransactionEntity(
                    type = "MITRA",
                    targetId = shop.id,
                    amount = amount,
                    isCredit = false,
                    description = "Penarikan Dana diajukan (Menunggu) Ke Rek: $bankAccount"
                )
            )
        }
    }

    fun approveWithdrawal(withdrawalId: Long, isApproved: Boolean) {
        viewModelScope.launch {
            val wd = repository.allWithdrawals.first().find { it.id == withdrawalId } ?: return@launch
            val shop = repository.getShopById(wd.shopId) ?: return@launch
            
            if (isApproved) {
                val updatedWd = wd.copy(status = "SUCCESS", note = "Disetujui Admin")
                repository.updateWithdrawal(updatedWd)

                // Confirm debit from wallet (nothing to return since already deducted)
                repository.insertNotification(
                    NotificationEntity(
                        userId = shop.ownerId,
                        role = "MITRA",
                        title = "Pencairan Saldo Berhasil",
                        message = "Pengajuan penarikan dana Rp${String.format("%,.0f", wd.amount)} telah BERHASIL ditransfer ke rekening Anda."
                    )
                )
            } else {
                val updatedWd = wd.copy(status = "REJECTED", note = "Ditolak Admin")
                repository.updateWithdrawal(updatedWd)

                // Return funds to Mitra
                val updatedShop = shop.copy(balanceAvailable = shop.balanceAvailable + wd.amount)
                repository.updateShop(updatedShop)

                val owner = repository.getUserById(shop.ownerId)
                if (owner != null) {
                    repository.updateUser(owner.copy(balance = owner.balance + wd.amount))
                }

                repository.insertTransaction(
                    WalletTransactionEntity(
                        type = "MITRA",
                        targetId = shop.id,
                        amount = wd.amount,
                        isCredit = true,
                        description = "Dana Penarikan Dikembalikan (Penarikan Ditolak)"
                    )
                )

                repository.insertNotification(
                    NotificationEntity(
                        userId = shop.ownerId,
                        role = "MITRA",
                        title = "Pencairan Saldo Ditolak",
                        message = "Pengajuan penarikan dana Rp${String.format("%,.0f", wd.amount)} DITOLAK Admin. Dana dikembalikan ke Saldo Tersedia."
                    )
                )
            }
        }
    }

    // --- Courier Assignment ---
    fun courierAcceptOrder(orderId: Long, courierId: Long) {
        viewModelScope.launch {
            val order = repository.getOrderById(orderId) ?: return@launch
            repository.updateOrder(order.copy(courierId = courierId, orderStatus = "SHIPPED"))
            
            repository.insertNotification(
                NotificationEntity(
                    userId = order.userId,
                    role = "PELANGGAN",
                    title = "Kurir Sedang Mengirim",
                    message = "Pesanan Anda sedang diantar oleh Randi Kurir Kilat."
                )
            )
        }
    }

    fun getOrderItems(orderId: Long): Flow<List<OrderItemEntity>> {
        return repository.getOrderItems(orderId)
    }
}

// --- Combined Data Models for easier UI usage ---
data class CartItemWithProduct(
    val cartItem: CartItemEntity,
    val product: ProductEntity
)

data class DeliveryCostResult(
    val distanceKm: Double,
    val baseFee: Double,
    val additionalFee: Double,
    val totalFee: Double,
    val estimatedMinutes: Int
)
