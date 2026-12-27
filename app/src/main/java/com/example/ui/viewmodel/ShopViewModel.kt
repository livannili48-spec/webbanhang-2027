package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.ShopRepository
import com.example.data.model.AppNotification
import com.example.data.model.CartItem
import com.example.data.model.FavoriteItem
import com.example.data.model.OrderRecord
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.model.ProductCatalog
import com.example.data.model.ProductReview
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.Voucher
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOption(val label: String) {
    POPULAR("ຍອດນິຍົມ"),
    PRICE_ASC("ລາຄາຕ່ຳ-ສູງ"),
    PRICE_DESC("ລາຄາສູງ-ຕ່ຳ"),
    RATING("ຄະແນນສູງ")
}

data class CatalogFilterState(
    val query: String = "",
    val selectedCategoryId: String = "all",
    val selectedBrand: String = "ທັງໝົດ",
    val minPrice: Long = 0L,
    val maxPrice: Long = 35_000_000L,
    val sortOption: SortOption = SortOption.POPULAR
)

data class CheckoutDraft(
    val customerName: String = "",
    val customerPhone: String = "",
    val shippingAddress: String = "",
    val note: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.MOMO_3D
)

data class CartPricing(
    val subtotal: Long = 0L,
    val shippingFee: Long = 0L,
    val discount: Long = 0L,
    val total: Long = 0L,
    val totalQuantity: Int = 0
)

class ShopViewModel(
    val currentUserId: String,
    private val repository: ShopRepository
) : ViewModel() {

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _filterState = MutableStateFlow(CatalogFilterState())
    val filterState: StateFlow<CatalogFilterState> = _filterState.asStateFlow()

    private val _selectedVoucher = MutableStateFlow<Voucher?>(null)
    val selectedVoucher: StateFlow<Voucher?> = _selectedVoucher.asStateFlow()

    private val _checkoutDraft = MutableStateFlow(CheckoutDraft())
    val checkoutDraft: StateFlow<CheckoutDraft> = _checkoutDraft.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _activeReviewProductId = MutableStateFlow<String?>(null)

    private fun unwrapFirestoreError(error: Throwable, fallback: String): UiState.Error {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        val message = if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            "ບໍ່ມີສິດເຂົ້າເຖິງຂໍ້ມູນ. ກະລຸນາເຂົ້າສູ່ລະບົບໃໝ່."
        } else {
            root.localizedMessage ?: fallback
        }
        return UiState.Error(message)
    }

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile()
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { emit(unwrapFirestoreError(it, "ບໍ່ສາມາດໂຫຼດຂໍ້ມູນສ່ວນຕົວໄດ້")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val cartState: StateFlow<UiState<List<CartItem>>> = repository.observeCartItems()
        .map<List<CartItem>, UiState<List<CartItem>>> { UiState.Success(it) }
        .catch { emit(unwrapFirestoreError(it, "ບໍ່ສາມາດໂຫຼດກະຕ່າສິນຄ້າໄດ້")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val favoritesState: StateFlow<UiState<List<FavoriteItem>>> = repository.observeFavorites()
        .map<List<FavoriteItem>, UiState<List<FavoriteItem>>> { UiState.Success(it) }
        .catch { emit(unwrapFirestoreError(it, "ບໍ່ສາມາດໂຫຼດລາຍການທີ່ມັກໄດ້")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val ordersState: StateFlow<UiState<List<OrderRecord>>> = repository.observeOrders()
        .map<List<OrderRecord>, UiState<List<OrderRecord>>> { UiState.Success(it) }
        .catch { emit(unwrapFirestoreError(it, "ບໍ່ສາມາດໂຫຼດຄຳສັ່ງຊື້ໄດ້")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notificationsState: StateFlow<UiState<List<AppNotification>>> = repository.observeNotifications()
        .map<List<AppNotification>, UiState<List<AppNotification>>> { UiState.Success(it) }
        .catch { emit(unwrapFirestoreError(it, "ບໍ່ສາມາດໂຫຼດການແຈ້ງເຕືອນໄດ້")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeProductReviewsState: StateFlow<UiState<List<ProductReview>>> = _activeReviewProductId
        .filterNotNull()
        .flatMapLatest { productId ->
            repository.observeProductReviews(productId)
                .map<List<ProductReview>, UiState<List<ProductReview>>> { UiState.Success(it) }
                .catch { emit(unwrapFirestoreError(it, "ບໍ່ສາມາດໂຫຼດການຣີວິວໄດ້")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val filteredProducts: StateFlow<List<Product>> = _filterState
        .map { filter ->
            val q = filter.query.trim().lowercase()
            ProductCatalog.products
                .filter { product ->
                    val matchCat = filter.selectedCategoryId == "all" || product.categoryId == filter.selectedCategoryId
                    val matchBrand = filter.selectedBrand == "ທັງໝົດ" || product.brand.equals(filter.selectedBrand, ignoreCase = true)
                    val matchPrice = product.price in filter.minPrice..filter.maxPrice
                    val matchQuery = q.isEmpty() ||
                        product.name.lowercase().contains(q) ||
                        product.brand.lowercase().contains(q) ||
                        product.description.lowercase().contains(q)
                    matchCat && matchBrand && matchPrice && matchQuery
                }
                .let { list ->
                    when (filter.sortOption) {
                        SortOption.POPULAR -> list.sortedByDescending { it.soldCount }
                        SortOption.PRICE_ASC -> list.sortedBy { it.price }
                        SortOption.PRICE_DESC -> list.sortedByDescending { it.price }
                        SortOption.RATING -> list.sortedByDescending { it.rating }
                    }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ProductCatalog.products)

    val cartPricing: StateFlow<CartPricing> = combine(cartState, _selectedVoucher) { state, voucher ->
        val items = (state as? UiState.Success)?.data.orEmpty()
        if (items.isEmpty()) {
            CartPricing()
        } else {
            val subtotal = items.sumOf { it.price * it.quantity }
            val shippingFee = if (subtotal >= 500_000L) 0L else 25_000L
            val discount = voucher?.calculateDiscount(subtotal, shippingFee) ?: 0L
            val total = (subtotal + shippingFee - discount).coerceAtLeast(0L)
            CartPricing(
                subtotal = subtotal,
                shippingFee = shippingFee,
                discount = discount,
                total = total,
                totalQuantity = items.sumOf { it.quantity }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CartPricing())

    val unreadNotificationsCount: StateFlow<Int> = notificationsState
        .map { state ->
            (state as? UiState.Success)?.data?.count { !it.seen } ?: 0
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val favoriteProductIds: StateFlow<Set<String>> = favoritesState
        .map { state ->
            (state as? UiState.Success)?.data?.map { it.productId }?.toSet().orEmpty()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    init {
        viewModelScope.launch {
            repository.ensureUserProfileAndWelcomeNotifications()
        }
        viewModelScope.launch {
            profileState.collect { state ->
                val profile = (state as? UiState.Success)?.data ?: return@collect
                val current = _checkoutDraft.value
                if (current.customerName.isBlank() || current.customerPhone.isBlank() || current.shippingAddress.isBlank()) {
                    _checkoutDraft.value = current.copy(
                        customerName = current.customerName.ifBlank { profile.displayName },
                        customerPhone = current.customerPhone.ifBlank { profile.phone },
                        shippingAddress = current.shippingAddress.ifBlank { profile.address }
                    )
                }
            }
        }
    }

    private fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    // ---- Search / Filter ----

    fun updateSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(query = query)
    }

    fun selectCategory(categoryId: String) {
        _filterState.value = _filterState.value.copy(selectedCategoryId = categoryId)
    }

    fun selectBrand(brand: String) {
        _filterState.value = _filterState.value.copy(selectedBrand = brand)
    }

    fun updatePriceRange(minPrice: Long, maxPrice: Long) {
        _filterState.value = _filterState.value.copy(minPrice = minPrice, maxPrice = maxPrice)
    }

    fun selectSort(sortOption: SortOption) {
        _filterState.value = _filterState.value.copy(sortOption = sortOption)
    }

    fun resetFilters() {
        _filterState.value = CatalogFilterState()
    }

    // ---- Cart & Voucher ----

    fun addToCart(product: Product, variant: String = product.variants.firstOrNull() ?: "ຄ່າເລີ່ມຕົ້ນ", qty: Int = 1) {
        viewModelScope.launch {
            val result = repository.addToCart(product, variant, qty)
            if (result.isSuccess) {
                emitMessage("ເພີ່ມ ${product.name} ໃສ່ກະຕ່າແລ້ວ")
            } else {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "ບໍ່ສາມາດເພີ່ມໃສ່ກະຕ່າໄດ້")
            }
        }
    }

    fun updateCartQuantity(productId: String, newQty: Int) {
        viewModelScope.launch {
            val result = repository.updateCartQuantity(productId, newQty)
            if (result.isFailure) {
                emitMessage("ບໍ່ສາມາດອັບເດດຈຳນວນໄດ້")
            }
        }
    }

    fun removeCartItem(productId: String) {
        viewModelScope.launch {
            val result = repository.removeCartItem(productId)
            if (result.isSuccess) {
                emitMessage("ລຶບສິນຄ້າອອກຈາກກະຕ່າແລ້ວ")
            }
        }
    }

    fun applyVoucherCode(code: String) {
        if (code.isBlank()) {
            _selectedVoucher.value = null
            return
        }
        val found = ProductCatalog.findVoucher(code)
        if (found == null) {
            emitMessage("ລະຫັດສ່ວນຫຼຸດບໍ່ຖືກຕ້ອງ. ລອງ MOMO3D50, FREESHIP ຫຼື GIAM10")
            return
        }
        val subtotal = cartPricing.value.subtotal
        if (subtotal < found.minOrderAmount) {
            emitMessage("ຍອດສັ່ງຊື້ຍັງບໍ່ຄົບເງື່ອນໄຂສຳລັບລະຫັດ ${found.code}")
            return
        }
        _selectedVoucher.value = found
        emitMessage("ໃຊ້ລະຫັດສ່ວນຫຼຸດ ${found.code} ແລ້ວ")
    }

    fun clearVoucher() {
        _selectedVoucher.value = null
    }

    // ---- Favorites ----

    fun toggleFavorite(product: Product) {
        val isFav = favoriteProductIds.value.contains(product.id)
        viewModelScope.launch {
            val result = repository.toggleFavorite(product, isFav)
            if (result.isSuccess) {
                emitMessage(if (isFav) "ລຶບອອກຈາກລາຍການທີ່ມັກແລ້ວ" else "ບັນທຶກໄວ້ໃນລາຍການທີ່ມັກແລ້ວ")
            } else {
                emitMessage("ບໍ່ສາມາດອັບເດດລາຍການທີ່ມັກໄດ້")
            }
        }
    }

    // ---- Checkout & Order ----

    fun updateCheckoutDraft(
        customerName: String? = null,
        customerPhone: String? = null,
        shippingAddress: String? = null,
        note: String? = null,
        paymentMethod: PaymentMethod? = null
    ) {
        val c = _checkoutDraft.value
        _checkoutDraft.value = c.copy(
            customerName = customerName ?: c.customerName,
            customerPhone = customerPhone ?: c.customerPhone,
            shippingAddress = shippingAddress ?: c.shippingAddress,
            note = note ?: c.note,
            paymentMethod = paymentMethod ?: c.paymentMethod
        )
    }

    fun submitOrder(onSuccess: (String) -> Unit) {
        val items = (cartState.value as? UiState.Success)?.data.orEmpty()
        if (items.isEmpty()) {
            emitMessage("ກະຕ່າສິນຄ້າຂອງທ່ານວ່າງ")
            return
        }
        val draft = _checkoutDraft.value
        if (draft.customerName.trim().length < 2) {
            emitMessage("ກະລຸນາປ້ອນຊື່ຜູ້ຮັບ (ຢ່າງໜ້ອຍ 2 ຕົວອັກສອນ)")
            return
        }
        if (draft.customerPhone.trim().length < 8) {
            emitMessage("ກະລຸນາປ້ອນເບີໂທລະສັບທີ່ຖືກຕ້ອງ")
            return
        }
        if (draft.shippingAddress.trim().length < 6) {
            emitMessage("ກະລຸນາປ້ອນທີ່ຢູ່ຈັດສົ່ງໃຫ້ຄົບຖ້ວນ")
            return
        }

        val pricing = cartPricing.value
        val voucherCode = _selectedVoucher.value?.code.orEmpty()

        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.placeOrder(
                items = items,
                subtotal = pricing.subtotal,
                shippingFee = pricing.shippingFee,
                discount = pricing.discount,
                totalAmount = pricing.total,
                customerName = draft.customerName,
                customerPhone = draft.customerPhone,
                shippingAddress = draft.shippingAddress,
                note = draft.note,
                voucherCode = voucherCode,
                paymentMethod = draft.paymentMethod
            )
            _isBusy.value = false
            result.onSuccess { orderCode ->
                _selectedVoucher.value = null
                _checkoutDraft.value = draft.copy(note = "")
                emitMessage("ສັ່ງຊື້ $orderCode ສຳເລັດແລ້ວ!")
                onSuccess(orderCode)
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "ບໍ່ສາມາດສັ່ງຊື້ໄດ້. ກະລຸນາລອງໃໝ່.")
            }
        }
    }

    fun cancelOrder(order: OrderRecord) {
        viewModelScope.launch {
            val result = repository.cancelOrder(order)
            if (result.isSuccess) {
                emitMessage("ຍົກເລີກຄຳສັ່ງຊື້ ${order.orderCode} ແລ້ວ")
            } else {
                emitMessage("ບໍ່ສາມາດຍົກເລີກຄຳສັ່ງຊື້ນີ້ໄດ້")
            }
        }
    }

    fun advanceOrderStatus(order: OrderRecord) {
        viewModelScope.launch {
            val result = repository.advanceOrderStatus(order)
            result.onSuccess { next: OrderStatus ->
                emitMessage("ຄຳສັ່ງຊື້ ${order.orderCode}: ${next.label}")
            }.onFailure {
                emitMessage("ບໍ່ສາມາດອັບເດດສະຖານະຄຳສັ່ງຊື້ໄດ້")
            }
        }
    }

    // ---- Notifications ----

    fun markNotificationSeen(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationSeen(notificationId)
        }
    }

    fun markAllNotificationsSeen() {
        val unreadIds = (notificationsState.value as? UiState.Success)?.data
            ?.filter { !it.seen }?.map { it.id }.orEmpty()
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            repository.markAllNotificationsSeen(unreadIds)
            emitMessage("ໝາຍວ່າອ່ານການແຈ້ງເຕືອນທັງໝົດແລ້ວ")
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            repository.deleteNotification(notificationId)
        }
    }

    // ---- Profile ----

    fun saveProfile(displayName: String, phone: String, address: String) {
        if (displayName.trim().isEmpty()) {
            emitMessage("ກະລຸນາປ້ອນຊື່ ແລະ ນາມສະກຸນ")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateProfile(displayName, phone, address)
            _isBusy.value = false
            if (result.isSuccess) {
                emitMessage("ບັນທຶກຂໍ້ມູນສ່ວນຕົວແລ້ວ")
                _checkoutDraft.value = _checkoutDraft.value.copy(
                    customerName = displayName.trim(),
                    customerPhone = phone.trim(),
                    shippingAddress = address.trim()
                )
            } else {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "ບັນທຶກຂໍ້ມູນບໍ່ສຳເລັດ")
            }
        }
    }

    // ---- Reviews ----

    fun observeReviewsFor(productId: String) {
        _activeReviewProductId.value = productId
    }

    fun submitReview(
        productId: String,
        rating: Int,
        comment: String,
        existingReviewId: String? = null,
        onDone: () -> Unit = {}
    ) {
        if (comment.trim().length < 2) {
            emitMessage("ກະລຸນາປ້ອນຄຳເຫັນຢ່າງໜ້ອຍ 2 ຕົວອັກສອນ")
            return
        }
        val profileName = (profileState.value as? UiState.Success)?.data?.displayName
            ?.takeIf { it.isNotBlank() } ?: "ລູກຄ້າ Luma3D"
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitReview(
                productId = productId,
                authorName = profileName,
                rating = rating,
                comment = comment,
                existingReviewId = existingReviewId
            )
            _isBusy.value = false
            if (result.isSuccess) {
                emitMessage(if (existingReviewId != null) "ອັບເດດການຣີວິວແລ້ວ" else "ຂອບໃຈສຳລັບການຣີວິວ!")
                onDone()
            } else {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "ບໍ່ສາມາດສົ່ງການຣີວິວໄດ້")
            }
        }
    }

    fun deleteReview(reviewId: String) {
        viewModelScope.launch {
            val result = repository.deleteReview(reviewId)
            if (result.isSuccess) {
                emitMessage("ລຶບຄຳເຫັນແລ້ວ")
            }
        }
    }
}
