package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AppNotification
import com.example.data.model.CartItem
import com.example.data.model.FavoriteItem
import com.example.data.model.NotificationType
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderRecord
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ShopRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("ກະລຸນາເຂົ້າສູ່ລະບົບ Google ກ່ອນໃຊ້ງານຂໍ້ມູນ.")
        }
        return uid
    }

    private fun logSnapshotError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    // ---- User Profile ----

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { logSnapshotError(it, OperationType.GET, path, uid) }
        )
    }

    suspend fun ensureUserProfileAndWelcomeNotifications(): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (user?.displayName?.takeIf { it.isNotBlank() } ?: "ສະມາຊິກ Luma3D").take(80)
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    user?.email?.takeIf { it.isNotBlank() }?.let { put("email", it.take(160)) }
                    user?.photoUrl?.toString()?.takeIf { it.isNotBlank() }?.let { put("photoUrl", it.take(500)) }
                    put("memberTier", "MEMBER")
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
                seedInitialPromos(uid)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedInitialPromos(uid: String) {
        val notiCol = db.collection("users").document(uid).collection("notifications")
        val existing = notiCol.limit(1).get().await()
        if (!existing.isEmpty) return

        val promos = listOf(
            Triple(
                "noti_welcome_momo3d",
                "ຍິນດີຕ້ອນຮັບສູ່ Luma3D!",
                "ມອບລະຫັດ MOMO3D50 ຫຼຸດທັນທີ 50.000 ₭ ສຳລັບຄຳສັ່ງຊື້ແຕ່ 300.000 ₭ ເມື່ອຊຳລະຜ່ານ MoMo 3D."
            ) to "MOMO3D50",
            Triple(
                "noti_freeship_day",
                "ສົ່ງຟຣີທົ່ວປະເທດ",
                "ໃສ່ລະຫັດ FREESHIP ເພື່ອຮັບສິດສົ່ງຟຣີສຳລັບຄຳສັ່ງຊື້ແຕ່ 200.000 ₭ ຂຶ້ນໄປມື້ນີ້."
            ) to "FREESHIP"
        )
        val batch = db.batch()
        promos.forEach { (info, code) ->
            val (id, title, body) = info
            batch.set(
                notiCol.document(id),
                mapOf(
                    "title" to title,
                    "body" to body,
                    "type" to NotificationType.PROMO.name,
                    "seen" to false,
                    "promoCode" to code,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    suspend fun updateProfile(displayName: String, phone: String, address: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "ກະລຸນາປ້ອນຊື່ ແລະ ນາມສະກຸນ." }
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", cleanName)
                    auth.currentUser?.email?.takeIf { it.isNotBlank() }?.let { put("email", it.take(160)) }
                    put("phone", phone.trim().take(30))
                    put("address", address.trim().take(300))
                    put("memberTier", "MEMBER")
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "phone" to phone.trim().take(30),
                        "address" to address.trim().take(300),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- Cart Items ----

    fun observeCartItems(): Flow<List<CartItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/cartItems"
        emitAll(
            db.collection("users").document(uid).collection("cartItems")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { logSnapshotError(it, OperationType.LIST, path, uid) }
        )
    }

    suspend fun addToCart(product: Product, variant: String, deltaQty: Int = 1): Result<Unit> {
        var path = "users/unknown/cartItems/${product.id}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("cartItems").document(product.id)
            path = docRef.path
            val snap = docRef.get().await()
            val safeVariant = variant.trim().ifEmpty { product.variants.firstOrNull() ?: "ຄ່າເລີ່ມຕົ້ນ" }.take(60)
            if (snap.exists()) {
                val currentQty = (snap.get("quantity") as? Number)?.toInt() ?: 1
                val nextQty = (currentQty + deltaQty).coerceIn(1, 99)
                docRef.update(
                    mapOf(
                        "selectedVariant" to safeVariant,
                        "quantity" to nextQty,
                        "price" to product.price,
                        "originalPrice" to product.originalPrice,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "productId" to product.id,
                        "productName" to product.name.take(120),
                        "brand" to product.brand.take(60),
                        "categoryId" to product.categoryId.take(40),
                        "price" to product.price,
                        "originalPrice" to product.originalPrice,
                        "imageKey" to product.imageKey.take(60),
                        "selectedVariant" to safeVariant,
                        "quantity" to deltaQty.coerceIn(1, 99),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(productId: String, newQty: Int): Result<Unit> {
        var path = "users/unknown/cartItems/$productId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("cartItems").document(productId)
            path = docRef.path
            if (newQty <= 0) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to newQty.coerceIn(1, 99),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeCartItem(productId: String): Result<Unit> {
        var path = "users/unknown/cartItems/$productId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("cartItems").document(productId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Favorites ----

    fun observeFavorites(): Flow<List<FavoriteItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/favorites"
        emitAll(
            db.collection("users").document(uid).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { logSnapshotError(it, OperationType.LIST, path, uid) }
        )
    }

    suspend fun toggleFavorite(product: Product, currentlyFavorite: Boolean): Result<Unit> {
        var path = "users/unknown/favorites/${product.id}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("favorites").document(product.id)
            path = docRef.path
            if (currentlyFavorite) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "productId" to product.id,
                        "productName" to product.name.take(120),
                        "brand" to product.brand.take(60),
                        "categoryId" to product.categoryId.take(40),
                        "price" to product.price,
                        "imageKey" to product.imageKey.take(60),
                        "rating" to product.rating,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- Orders ----

    fun observeOrders(): Flow<List<OrderRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/orders"
        emitAll(
            db.collection("users").document(uid).collection("orders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { logSnapshotError(it, OperationType.LIST, path, uid) }
        )
    }

    suspend fun placeOrder(
        items: List<CartItem>,
        subtotal: Long,
        shippingFee: Long,
        discount: Long,
        totalAmount: Long,
        customerName: String,
        customerPhone: String,
        shippingAddress: String,
        note: String,
        voucherCode: String,
        paymentMethod: PaymentMethod
    ): Result<String> {
        var path = "users/unknown/orders"
        return try {
            val uid = requireUserId()
            require(items.isNotEmpty()) { "ກະຕ່າສິນຄ້າວ່າງ." }
            val cleanName = customerName.trim().take(100)
            val cleanPhone = customerPhone.trim().take(20)
            val cleanAddr = shippingAddress.trim().take(300)
            require(cleanName.length >= 2) { "ຊື່ຜູ້ຮັບຕ້ອງມີຢ່າງໜ້ອຍ 2 ຕົວອັກສອນ." }
            require(cleanPhone.length >= 8) { "ເບີໂທລະສັບບໍ່ຖືກຕ້ອງ." }
            require(cleanAddr.length >= 6) { "ທີ່ຢູ່ຈັດສົ່ງສັ້ນເກີນໄປ." }

            val orderId = "ord_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val orderCode = "LM3D-${(100000..999999).random()}"
            val encodedLines = items.take(20).map { cartItem ->
                OrderLineItem(
                    productId = cartItem.productId,
                    productName = cartItem.productName,
                    variant = cartItem.selectedVariant,
                    quantity = cartItem.quantity,
                    unitPrice = cartItem.price,
                    imageKey = cartItem.imageKey
                ).encode()
            }
            val paymentStatus = when (paymentMethod) {
                PaymentMethod.MOMO_3D -> PaymentStatus.PAID_DEMO
                PaymentMethod.BANK_TRANSFER -> PaymentStatus.AWAITING_TRANSFER
                PaymentMethod.COD -> PaymentStatus.PENDING
            }
            val orderStatus = if (paymentMethod == PaymentMethod.MOMO_3D) {
                OrderStatus.CONFIRMED
            } else {
                OrderStatus.PENDING
            }

            val orderRef = db.collection("users").document(uid).collection("orders").document(orderId)
            path = orderRef.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("orderCode", orderCode)
                put("itemsSummary", encodedLines)
                put("itemCount", items.sumOf { it.quantity }.coerceIn(1, 200))
                put("subtotal", subtotal.coerceAtLeast(0L))
                put("shippingFee", shippingFee.coerceAtLeast(0L))
                put("discount", discount.coerceAtLeast(0L))
                put("totalAmount", totalAmount.coerceAtLeast(0L))
                put("customerName", cleanName)
                put("customerPhone", cleanPhone)
                put("shippingAddress", cleanAddr)
                note.trim().take(300).takeIf { it.isNotEmpty() }?.let { put("note", it) }
                voucherCode.trim().take(40).takeIf { it.isNotEmpty() }?.let { put("voucherCode", it) }
                put("paymentMethod", paymentMethod.name)
                put("paymentStatus", paymentStatus.name)
                put("orderStatus", orderStatus.name)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            val notiId = "noti_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val notiRef = db.collection("users").document(uid).collection("notifications").document(notiId)
            val notiTitle = when (paymentMethod) {
                PaymentMethod.MOMO_3D -> "ຊຳລະ MoMo 3D (Demo) ສຳເລັດແລ້ວ"
                PaymentMethod.BANK_TRANSFER -> "ສັ່ງຊື້ສຳເລັດ · ລໍຖ້າໂອນເງິນ"
                PaymentMethod.COD -> "ສັ່ງຊື້ COD ສຳເລັດແລ້ວ"
            }
            val notiBody = "ຄຳສັ່ງຊື້ $orderCode (${items.sumOf { it.quantity }} ລາຍການ) ສະຖານະ: ${orderStatus.label}."

            val batch = db.batch()
            batch.set(orderRef, payload)
            batch.set(
                notiRef,
                mapOf(
                    "title" to notiTitle,
                    "body" to notiBody,
                    "type" to if (paymentMethod == PaymentMethod.MOMO_3D) NotificationType.PAYMENT.name else NotificationType.ORDER.name,
                    "seen" to false,
                    "orderCode" to orderCode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            // Clear purchased cart items
            val cartCol = db.collection("users").document(uid).collection("cartItems")
            items.forEach { cartItem ->
                batch.delete(cartCol.document(cartItem.productId))
            }
            batch.commit().await()
            Result.success(orderCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(order: OrderRecord): Result<Unit> {
        var path = "users/unknown/orders/${order.id}"
        return try {
            val uid = requireUserId()
            val orderRef = db.collection("users").document(uid).collection("orders").document(order.id)
            path = orderRef.path
            val notiId = "noti_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val notiRef = db.collection("users").document(uid).collection("notifications").document(notiId)

            val batch = db.batch()
            batch.update(
                orderRef,
                mapOf(
                    "orderStatus" to OrderStatus.CANCELLED.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                notiRef,
                mapOf(
                    "title" to "ຄຳສັ່ງຊື້ ${order.orderCode} ຖືກຍົກເລີກແລ້ວ",
                    "body" to "ຄຳຂໍຍົກເລີກຄຳສັ່ງຊື້ຂອງທ່ານໄດ້ຮັບການດຳເນີນການແລ້ວ.",
                    "type" to NotificationType.ORDER.name,
                    "seen" to false,
                    "orderCode" to order.orderCode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun advanceOrderStatus(order: OrderRecord): Result<OrderStatus> {
        var path = "users/unknown/orders/${order.id}"
        return try {
            val uid = requireUserId()
            val nextStatus = when (order.resolvedOrderStatus()) {
                OrderStatus.PENDING -> OrderStatus.CONFIRMED
                OrderStatus.CONFIRMED -> OrderStatus.SHIPPING
                OrderStatus.SHIPPING -> OrderStatus.DELIVERED
                else -> return Result.failure(IllegalStateException("ຄຳສັ່ງຊື້ຢູ່ໃນສະຖານະສຸດທ້າຍແລ້ວ."))
            }
            val nextPaymentStatus = if (nextStatus == OrderStatus.CONFIRMED &&
                order.resolvedPaymentStatus() == PaymentStatus.AWAITING_TRANSFER
            ) {
                PaymentStatus.PAID_DEMO.name
            } else if (nextStatus == OrderStatus.DELIVERED) {
                PaymentStatus.PAID_DEMO.name
            } else {
                order.paymentStatus
            }

            val orderRef = db.collection("users").document(uid).collection("orders").document(order.id)
            path = orderRef.path
            val notiId = "noti_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val notiRef = db.collection("users").document(uid).collection("notifications").document(notiId)

            val batch = db.batch()
            batch.update(
                orderRef,
                mapOf(
                    "orderStatus" to nextStatus.name,
                    "paymentStatus" to nextPaymentStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                notiRef,
                mapOf(
                    "title" to "ອັບເດດຄຳສັ່ງຊື້ ${order.orderCode}",
                    "body" to "ສະຖານະໃໝ່: ${nextStatus.label}.",
                    "type" to NotificationType.ORDER.name,
                    "seen" to false,
                    "orderCode" to order.orderCode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(nextStatus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- Notifications ----

    fun observeNotifications(): Flow<List<AppNotification>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { logSnapshotError(it, OperationType.LIST, path, uid) }
        )
    }

    suspend fun markNotificationSeen(notificationId: String): Result<Unit> {
        var path = "users/unknown/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notifications").document(notificationId)
            path = ref.path
            ref.update(
                mapOf(
                    "seen" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsSeen(unreadIds: List<String>): Result<Unit> {
        var path = "users/unknown/notifications"
        return try {
            if (unreadIds.isEmpty()) return Result.success(Unit)
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("notifications")
            path = col.path
            val batch = db.batch()
            unreadIds.take(40).forEach { id ->
                batch.update(
                    col.document(id),
                    mapOf("seen" to true, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(notificationId: String): Result<Unit> {
        var path = "users/unknown/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notifications").document(notificationId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Product Reviews ----

    fun observeProductReviews(productId: String): Flow<List<ProductReview>> = flow {
        val uid = requireUserId()
        val path = "reviews"
        emitAll(
            db.collection("reviews")
                .whereEqualTo("productId", productId)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ProductReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { logSnapshotError(it, OperationType.LIST, path, uid) }
        )
    }

    suspend fun submitReview(
        productId: String,
        authorName: String,
        rating: Int,
        comment: String,
        existingReviewId: String? = null
    ): Result<Unit> {
        var path = "reviews"
        return try {
            val uid = requireUserId()
            val cleanComment = comment.trim().take(500)
            require(cleanComment.length >= 2) { "ຄຳເຫັນຕ້ອງມີຢ່າງໜ້ອຍ 2 ຕົວອັກສອນ." }
            val safeName = authorName.trim().ifEmpty { "ລູກຄ້າ" }.take(80)
            val safeRating = rating.coerceIn(1, 5)

            if (existingReviewId != null) {
                val ref = db.collection("reviews").document(existingReviewId)
                path = ref.path
                ref.update(
                    mapOf(
                        "authorName" to safeName,
                        "rating" to safeRating,
                        "comment" to cleanComment,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val id = "rev_${UUID.randomUUID().toString().replace("-", "").take(16)}"
                val ref = db.collection("reviews").document(id)
                path = ref.path
                ref.set(
                    mapOf(
                        "productId" to productId,
                        "authorId" to uid,
                        "authorName" to safeName,
                        "rating" to safeRating,
                        "comment" to cleanComment,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReview(reviewId: String): Result<Unit> {
        var path = "reviews/$reviewId"
        return try {
            requireUserId()
            val ref = db.collection("reviews").document(reviewId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
