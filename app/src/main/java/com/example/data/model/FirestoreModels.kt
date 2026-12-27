package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    MOMO_3D("ກະເປົາເງິນ MoMo 3D", "ຊຳລະໄວຜ່ານປະຕູຊຳລະ MoMo 3D (ໂໝດຈຳລອງ)"),
    BANK_TRANSFER("ໂອນເງິນທະນາຄານ", "ສະແກນ QR ຫຼື ໂອນຜ່ານທະນາຄານ"),
    COD("ຈ່າຍເງິນປາຍທາງ (COD)", "ກວດສອບສິນຄ້າກ່ອນຈ່າຍເງິນສົດ")
}

enum class PaymentStatus(val label: String) {
    PAID_DEMO("ຊຳລະແລ້ວ (Demo)"),
    AWAITING_TRANSFER("ລໍຖ້າໂອນເງິນ"),
    PENDING("ຈ່າຍເມື່ອຮັບສິນຄ້າ")
}

enum class OrderStatus(val label: String, val stepIndex: Int) {
    PENDING("ລໍຖ້າຢືນຢັນ", 0),
    CONFIRMED("ຢືນຢັນແລ້ວ", 1),
    SHIPPING("ກຳລັງຈັດສົ່ງ", 2),
    DELIVERED("ຈັດສົ່ງແລ້ວ", 3),
    CANCELLED("ຍົກເລີກແລ້ວ", -1)
}

enum class NotificationType(val label: String) {
    ORDER("ຄຳສັ່ງຊື້"),
    PROMO("ໂປຣໂມຊັ່ນ"),
    PAYMENT("ການຊຳລະເງິນ")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val photoUrl: String = "",
    val memberTier: String = "MEMBER",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val brand: String = "",
    val categoryId: String = "",
    val price: Long = 0L,
    val originalPrice: Long = 0L,
    val imageKey: String = "",
    val selectedVariant: String = "",
    val quantity: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val brand: String = "",
    val categoryId: String = "",
    val price: Long = 0L,
    val imageKey: String = "",
    val rating: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class OrderLineItem(
    val productId: String,
    val productName: String,
    val variant: String,
    val quantity: Int,
    val unitPrice: Long,
    val imageKey: String
) {
    fun encode(): String {
        val safeName = productName.replace("|", " ").take(90)
        val safeVariant = variant.replace("|", " ").take(40)
        return "$productId|$safeName|$safeVariant|$quantity|$unitPrice|$imageKey"
    }

    companion object {
        fun decode(raw: String): OrderLineItem? {
            val parts = raw.split("|")
            if (parts.size < 6) return null
            return OrderLineItem(
                productId = parts[0],
                productName = parts[1],
                variant = parts[2],
                quantity = parts[3].toIntOrNull() ?: 1,
                unitPrice = parts[4].toLongOrNull() ?: 0L,
                imageKey = parts[5]
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class OrderRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderCode: String = "",
    val itemsSummary: List<String> = emptyList(),
    val itemCount: Int = 0,
    val subtotal: Long = 0L,
    val shippingFee: Long = 0L,
    val discount: Long = 0L,
    val totalAmount: Long = 0L,
    val customerName: String = "",
    val customerPhone: String = "",
    val shippingAddress: String = "",
    val note: String = "",
    val voucherCode: String = "",
    val paymentMethod: String = PaymentMethod.COD.name,
    val paymentStatus: String = PaymentStatus.PENDING.name,
    val orderStatus: String = OrderStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedPaymentMethod(): PaymentMethod =
        PaymentMethod.entries.firstOrNull { it.name == paymentMethod } ?: PaymentMethod.COD

    fun resolvedPaymentStatus(): PaymentStatus =
        PaymentStatus.entries.firstOrNull { it.name == paymentStatus } ?: PaymentStatus.PENDING

    fun resolvedOrderStatus(): OrderStatus =
        OrderStatus.entries.firstOrNull { it.name == orderStatus } ?: OrderStatus.PENDING

    fun decodedLines(): List<OrderLineItem> =
        itemsSummary.mapNotNull { OrderLineItem.decode(it) }
}

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = NotificationType.PROMO.name,
    val seen: Boolean = false,
    val orderCode: String = "",
    val promoCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedType(): NotificationType =
        NotificationType.entries.firstOrNull { it.name == type } ?: NotificationType.PROMO
}

@Keep
@IgnoreExtraProperties
data class ProductReview(
    @DocumentId val id: String = "",
    val productId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
