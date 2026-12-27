package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.ShopRepository
import com.example.data.firebase.signOutWithCleanup
import com.example.data.model.ProductCatalog
import com.example.data.model.UiState
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.theme.Luma3DTheme
import com.example.ui.theme.MomoBlush
import com.example.ui.theme.MomoMagenta
import com.example.ui.viewmodel.ShopViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "ໜ້າຫຼັກ", Icons.Rounded.Home, Icons.Outlined.Home),
    EXPLORE("explore", "ຄົ້ນຫາ", Icons.Rounded.Explore, Icons.Outlined.Explore),
    CART("cart", "ກະຕ່າ", Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart),
    ORDERS("orders", "ຄຳສັ່ງຊື້", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
    ACCOUNT("account", "ບັນຊີ", Icons.Rounded.Person, Icons.Outlined.Person)
}

private sealed interface OverlayRoute {
    data class ProductDetail(val productId: String) : OverlayRoute
    data object Checkout : OverlayRoute
    data object Favorites : OverlayRoute
    data object Notifications : OverlayRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Luma3DTheme {
                LumaAppRoot()
            }
        }
    }
}

@Composable
private fun LumaAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedShopApp(
                uid = uid,
                userEmail = user.email.orEmpty(),
                userPhotoUrl = user.photoUrl?.toString().orEmpty()
            )
        }
    }
}

@Composable
private fun AuthenticatedShopApp(
    uid: String,
    userEmail: String,
    userPhotoUrl: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val shopViewModel: ShopViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                ShopViewModel(
                    currentUserId = uid,
                    repository = ShopRepository(context.applicationContext)
                )
            }
        }
    )

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(shopViewModel) {
        shopViewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val profileState by shopViewModel.profileState.collectAsStateWithLifecycle()
    val cartState by shopViewModel.cartState.collectAsStateWithLifecycle()
    val favoritesState by shopViewModel.favoritesState.collectAsStateWithLifecycle()
    val ordersState by shopViewModel.ordersState.collectAsStateWithLifecycle()
    val notificationsState by shopViewModel.notificationsState.collectAsStateWithLifecycle()
    val reviewsState by shopViewModel.activeProductReviewsState.collectAsStateWithLifecycle()
    val filterState by shopViewModel.filterState.collectAsStateWithLifecycle()
    val filteredProducts by shopViewModel.filteredProducts.collectAsStateWithLifecycle()
    val cartPricing by shopViewModel.cartPricing.collectAsStateWithLifecycle()
    val selectedVoucher by shopViewModel.selectedVoucher.collectAsStateWithLifecycle()
    val checkoutDraft by shopViewModel.checkoutDraft.collectAsStateWithLifecycle()
    val favoriteIds by shopViewModel.favoriteProductIds.collectAsStateWithLifecycle()
    val unreadCount by shopViewModel.unreadNotificationsCount.collectAsStateWithLifecycle()
    val isBusy by shopViewModel.isBusy.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var overlay by remember { mutableStateOf<OverlayRoute?>(null) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp
        val showBottomBar = overlay == null && !useRail

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    overlay = null
                                    currentTab = tab
                                },
                                icon = {
                                    if (tab == MainTab.CART && cartPricing.totalQuantity > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = MomoMagenta) {
                                                    Text(
                                                        text = if (cartPricing.totalQuantity > 99) "99+" else "${cartPricing.totalQuantity}",
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MomoMagenta,
                                    selectedTextColor = MomoMagenta,
                                    indicatorColor = MomoBlush
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && overlay == null) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    overlay = null
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (val activeOverlay = overlay) {
                        is OverlayRoute.ProductDetail -> {
                            val product = ProductCatalog.findById(activeOverlay.productId)
                            if (product != null) {
                                ProductDetailScreen(
                                    product = product,
                                    isFavorite = favoriteIds.contains(product.id),
                                    currentUserId = uid,
                                    reviewsState = reviewsState,
                                    isBusy = isBusy,
                                    onBack = { overlay = null },
                                    onToggleFavorite = { shopViewModel.toggleFavorite(product) },
                                    onAddToCart = { variant -> shopViewModel.addToCart(product, variant) },
                                    onBuyNow = { variant ->
                                        shopViewModel.addToCart(product, variant)
                                        overlay = OverlayRoute.Checkout
                                    },
                                    onLoadReviews = { shopViewModel.observeReviewsFor(it) },
                                    onSubmitReview = { rating, comment, editId, onDone ->
                                        shopViewModel.submitReview(product.id, rating, comment, editId, onDone)
                                    },
                                    onDeleteReview = { shopViewModel.deleteReview(it) }
                                )
                            } else {
                                overlay = null
                            }
                        }

                        OverlayRoute.Checkout -> {
                            CheckoutScreen(
                                draft = checkoutDraft,
                                pricing = cartPricing,
                                selectedVoucher = selectedVoucher,
                                isBusy = isBusy,
                                onDraftChange = shopViewModel::updateCheckoutDraft,
                                onBack = { overlay = null },
                                onPlaceOrderConfirmed = {
                                    shopViewModel.submitOrder {
                                        overlay = null
                                        currentTab = MainTab.ORDERS
                                    }
                                }
                            )
                        }

                        OverlayRoute.Favorites -> {
                            FavoritesScreen(
                                favoritesState = favoritesState,
                                onBack = { overlay = null },
                                onProductClick = { overlay = OverlayRoute.ProductDetail(it.id) },
                                onToggleFavorite = { shopViewModel.toggleFavorite(it) },
                                onAddToCart = { shopViewModel.addToCart(it) },
                                onExploreClick = {
                                    overlay = null
                                    currentTab = MainTab.EXPLORE
                                }
                            )
                        }

                        OverlayRoute.Notifications -> {
                            NotificationsScreen(
                                notificationsState = notificationsState,
                                onBack = { overlay = null },
                                onMarkSeen = shopViewModel::markNotificationSeen,
                                onMarkAllSeen = shopViewModel::markAllNotificationsSeen,
                                onDelete = shopViewModel::deleteNotification,
                                onUsePromoCode = { code ->
                                    shopViewModel.applyVoucherCode(code)
                                    overlay = null
                                    currentTab = MainTab.CART
                                }
                            )
                        }

                        null -> {
                            when (currentTab) {
                                MainTab.HOME -> HomeScreen(
                                    favoriteIds = favoriteIds,
                                    unreadNotifications = unreadCount,
                                    onSearchClick = { currentTab = MainTab.EXPLORE },
                                    onNotificationsClick = { overlay = OverlayRoute.Notifications },
                                    onFavoritesClick = { overlay = OverlayRoute.Favorites },
                                    onCategoryClick = { catId ->
                                        shopViewModel.selectCategory(catId)
                                        currentTab = MainTab.EXPLORE
                                    },
                                    onProductClick = { overlay = OverlayRoute.ProductDetail(it.id) },
                                    onFavoriteToggle = shopViewModel::toggleFavorite,
                                    onAddToCart = { shopViewModel.addToCart(it) },
                                    onVoucherClaim = { code ->
                                        shopViewModel.applyVoucherCode(code)
                                    }
                                )

                                MainTab.EXPLORE -> ExploreScreen(
                                    filterState = filterState,
                                    products = filteredProducts,
                                    favoriteIds = favoriteIds,
                                    onQueryChange = shopViewModel::updateSearchQuery,
                                    onCategorySelect = shopViewModel::selectCategory,
                                    onBrandSelect = shopViewModel::selectBrand,
                                    onPriceRangeChange = shopViewModel::updatePriceRange,
                                    onSortSelect = shopViewModel::selectSort,
                                    onResetFilters = shopViewModel::resetFilters,
                                    onProductClick = { overlay = OverlayRoute.ProductDetail(it.id) },
                                    onFavoriteToggle = shopViewModel::toggleFavorite,
                                    onAddToCart = { shopViewModel.addToCart(it) }
                                )

                                MainTab.CART -> CartScreen(
                                    cartState = cartState,
                                    pricing = cartPricing,
                                    selectedVoucher = selectedVoucher,
                                    onQuantityChange = shopViewModel::updateCartQuantity,
                                    onRemoveItem = shopViewModel::removeCartItem,
                                    onApplyVoucher = shopViewModel::applyVoucherCode,
                                    onClearVoucher = shopViewModel::clearVoucher,
                                    onCheckoutClick = { overlay = OverlayRoute.Checkout },
                                    onExploreClick = { currentTab = MainTab.EXPLORE },
                                    onProductClick = { overlay = OverlayRoute.ProductDetail(it) }
                                )

                                MainTab.ORDERS -> OrdersScreen(
                                    ordersState = ordersState,
                                    onAdvanceStatus = shopViewModel::advanceOrderStatus,
                                    onCancelOrder = shopViewModel::cancelOrder,
                                    onShopNow = { currentTab = MainTab.EXPLORE }
                                )

                                MainTab.ACCOUNT -> AccountScreen(
                                    profileState = profileState,
                                    userEmail = userEmail,
                                    userPhotoUrl = userPhotoUrl,
                                    orderCount = (ordersState as? UiState.Success)?.data?.size ?: 0,
                                    favoriteCount = favoriteIds.size,
                                    unreadNotifications = unreadCount,
                                    isBusy = isBusy,
                                    onSaveProfile = shopViewModel::saveProfile,
                                    onOrdersClick = { currentTab = MainTab.ORDERS },
                                    onFavoritesClick = { overlay = OverlayRoute.Favorites },
                                    onNotificationsClick = { overlay = OverlayRoute.Notifications },
                                    onSignOutClick = {
                                        signOutWithCleanup(credentialManager, scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
