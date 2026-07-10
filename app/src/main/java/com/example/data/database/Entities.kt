package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val email: String,
    val role: String, // ADMIN, MITRA, PELANGGAN, KURIR
    val balance: Double = 0.0,
    val paymentDetails: String = "" // Bank details or e-wallet info
)

@Entity(tableName = "shops")
data class ShopEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: Long,
    val name: String,
    val status: String = "ACTIVE", // ACTIVE, PENDING, BLOCKED
    val rating: Float = 5.0f,
    val balancePending: Double = 0.0,
    val balanceAvailable: Double = 0.0,
    val address: String = "Ujungbatu, Riau",
    val latitude: Double = 0.9080,
    val longitude: Double = 100.5342
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconName: String
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shopId: Long,
    val categoryId: Long,
    val name: String,
    val price: Double,
    val originalPrice: Double,
    val discountPercent: Int = 0,
    val stock: Int,
    val imageUri: String,
    val rating: Float = 4.5f,
    val isActive: Boolean = true
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val productId: Long,
    val quantity: Int
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val shopId: Long,
    val courierId: Long = 0,
    val customerName: String,
    val customerPhone: String,
    val address: String,
    val gpsLatitude: Double,
    val gpsLongitude: Double,
    val distanceKm: Double,
    val deliveryFee: Double,
    val subtotal: Double,
    val totalPaid: Double,
    val commissionDeducted: Double,
    val paymentMethod: String, // COD, Bank Transfer, QRIS, DANA, OVO, GoPay, ShopeePay, LinkAja
    val paymentProofUri: String = "",
    val paymentStatus: String = "PENDING", // PENDING, VERIFIED, COD, REFUND, FAILED
    val orderStatus: String = "PENDING", // PENDING (Menunggu Pembayaran), CONFIRMED (Menunggu Konfirmasi), PROCESSING (Diproses), PREPARING (Disiapkan), SHIPPED (Diantar), COMPLETED (Selesai), CANCELLED (Dibatalkan)
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val productId: Long,
    val productName: String,
    val productPrice: Double,
    val productQuantity: Int,
    val productImage: String
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // PLATFORM, MITRA, KURIR
    val targetId: Long, // shopId or courierId, 0 for platform
    val amount: Double,
    val isCredit: Boolean, // true = money in, false = money out
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "withdrawals")
data class WithdrawalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shopId: Long,
    val amount: Double,
    val bankAccount: String,
    val status: String = "WAITING", // WAITING, PROCESSING, SUCCESS, REJECTED
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "banners_promos")
data class BannerPromoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val discountValue: Double = 0.0,
    val type: String, // BANNER, PROMO, VOUCHER
    val code: String = "",
    val imageUrl: String = ""
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val role: String, // ADMIN, MITRA, PELANGGAN, KURIR
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val key: String,
    val value: String
)
