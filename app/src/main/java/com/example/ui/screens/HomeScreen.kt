package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Product
import com.example.data.model.ProductCatalog
import com.example.data.model.PromoBanner
import com.example.ui.components.Card3D
import com.example.ui.components.CurrencyFormatter
import com.example.ui.components.LumaImage
import com.example.ui.components.MoMoMiniBadge
import com.example.ui.components.ProductCard3D
import com.example.ui.components.SectionHeader
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AmberFlash
import com.example.ui.theme.MomoBlush
import com.example.ui.theme.MomoDeepPlum
import com.example.ui.theme.MomoMagenta
import com.example.ui.theme.MomoPinkBright
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    favoriteIds: Set<String>,
    unreadNotifications: Int,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onFavoriteToggle: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onVoucherClaim: (String) -> Unit
) {
    val banners = ProductCatalog.banners
    val categories = ProductCatalog.categories
    val flashProducts = remember { ProductCatalog.products.filter { it.isFlashSale } }
    val featuredProducts = remember { ProductCatalog.products.filter { it.isFeatured } }
    val pagerState = rememberPagerState(pageCount = { banners.size })

    var countdownSeconds by remember { mutableIntStateOf(2 * 3600 + 47 * 60 + 38) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            countdownSeconds = if (countdownSeconds > 0) countdownSeconds - 1 else 3600 * 3
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(4500L)
            if (!pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    val hh = (countdownSeconds / 3600).toString().padStart(2, '0')
    val mm = ((countdownSeconds % 3600) / 60).toString().padStart(2, '0')
    val ss = (countdownSeconds % 60).toString().padStart(2, '0')

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header + Search Bar Shortcut
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(MomoDeepPlum, MomoMagenta, MomoPinkBright)
                        ),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Luma3D",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "MoMo 3D",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onFavoritesClick,
                            modifier = Modifier.testTag("home_favorites_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_favorites),
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotifications > 0) {
                                        Badge(containerColor = AmberFlash) {
                                            Text(
                                                text = if (unreadNotifications > 9) "9+" else "$unreadNotifications",
                                                color = Color.White,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsNone,
                                    contentDescription = stringResource(R.string.cd_notifications),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 6.dp)
                        .height(50.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = Color.Black.copy(alpha = 0.2f))
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onSearchClick)
                        .testTag("home_search_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = MomoMagenta
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "ຄົ້ນຫາໂທລະສັບ, ເກີບ, ເຄື່ອງສຳອາງ, ຍີ່ຫໍ້...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF8A6F80),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 3D Promotional Banner Carousel
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val banner = banners[page]
                    PromoBannerCard(
                        banner = banner,
                        onClick = { onVoucherClaim(banner.voucherCode) }
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(banners.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 22.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) MomoMagenta else MaterialTheme.colorScheme.outline
                                )
                        )
                    }
                }
            }
        }

        // Quick 3D Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "ໝວດໝູ່ຍອດນິຍົມ",
                    actionText = "ເບິ່ງທັງໝົດ",
                    onAction = { onCategoryClick("all") }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(categories, key = { it.id }) { cat ->
                        val accent = Color(cat.accentHex)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(72.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onCategoryClick(cat.id) }
                                .padding(vertical = 4.dp)
                                .testTag("home_cat_${cat.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = accent.copy(alpha = 0.25f))
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(accent.copy(alpha = 0.18f), MaterialTheme.colorScheme.surface)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIcon(cat.iconKey),
                                    contentDescription = cat.name,
                                    tint = accent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Flash Sale Row with Countdown
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = AmberFlash,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Flash Sale 3D",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            CountdownBox(hh)
                            Text(":", fontWeight = FontWeight.Bold, color = MomoMagenta)
                            CountdownBox(mm)
                            Text(":", fontWeight = FontWeight.Bold, color = MomoMagenta)
                            CountdownBox(ss)
                        }
                    }
                    MoMoMiniBadge()
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(flashProducts, key = { it.id }) { product ->
                        FlashSaleCard(
                            product = product,
                            onClick = { onProductClick(product) }
                        )
                    }
                }
            }
        }

        // Featured Products Grid (2 columns inside LazyColumn)
        item {
            SectionHeader(
                title = "ສິນຄ້າແນະນຳ",
                actionText = "ຄົ້ນຫາ",
                onAction = { onCategoryClick("all") }
            )
        }

        val rows = featuredProducts.chunked(2)
        items(rows) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { product ->
                    ProductCard3D(
                        product = product,
                        isFavorite = favoriteIds.contains(product.id),
                        onProductClick = { onProductClick(product) },
                        onFavoriteClick = { onFavoriteToggle(product) },
                        onAddToCart = { onAddToCart(product) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PromoBannerCard(
    banner: PromoBanner,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 8.8f)
            .shadow(14.dp, RoundedCornerShape(24.dp), spotColor = MomoMagenta.copy(alpha = 0.28f))
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        LumaImage(
            imageKey = banner.imageKey,
            contentDescription = banner.title,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xD9590035),
                            Color(0x88A50064),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.68f)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White.copy(alpha = 0.22f)
            ) {
                Text(
                    text = banner.tag,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = banner.title,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2
            )
            Text(
                text = banner.subtitle,
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2
            )
            Spacer(Modifier.height(2.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White
            ) {
                Text(
                    text = "${banner.ctaLabel} · ${banner.voucherCode}",
                    color = MomoMagenta,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun CountdownBox(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MomoDeepPlum
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun FlashSaleCard(
    product: Product,
    onClick: () -> Unit
) {
    Card3D(
        cornerRadius = 18.dp,
        elevation = 6.dp,
        onClick = onClick,
        modifier = Modifier.width(148.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .background(MomoBlush.copy(alpha = 0.4f))
        ) {
            LumaImage(
                imageKey = product.imageKey,
                contentDescription = product.name,
                modifier = Modifier.fillMaxSize()
            )
            if (product.discountPercent > 0) {
                Surface(
                    shape = RoundedCornerShape(bottomEnd = 10.dp),
                    color = AmberFlash,
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = "-${product.discountPercent}%",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = product.name,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = CurrencyFormatter.formatVnd(product.price),
                style = MaterialTheme.typography.labelLarge,
                color = MomoMagenta,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            val soldRatio = (product.soldCount % 100) / 100f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MomoBlush)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(soldRatio.coerceIn(0.35f, 0.92f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(MomoMagenta, AmberFlash)))
                )
            }
        }
    }
}
