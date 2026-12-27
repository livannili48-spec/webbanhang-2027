package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppNotification
import com.example.data.model.FavoriteItem
import com.example.data.model.NotificationType
import com.example.data.model.Product
import com.example.data.model.ProductCatalog
import com.example.data.model.UiState
import com.example.ui.components.Card3D
import com.example.ui.components.EmptyState3D
import com.example.ui.components.ProductCard3D
import com.example.ui.theme.AmberFlash
import com.example.ui.theme.Cyan3D
import com.example.ui.theme.MomoBlush
import com.example.ui.theme.MomoMagenta
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun FavoritesScreen(
    favoritesState: UiState<List<FavoriteItem>>,
    onBack: () -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onExploreClick: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Text(
                    text = "ສິນຄ້າທີ່ມັກ",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        when (favoritesState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MomoMagenta)
            }
            is UiState.Error -> EmptyState3D(
                icon = Icons.Rounded.FavoriteBorder,
                title = "ໂຫຼດລາຍການທີ່ມັກບໍ່ສຳເລັດ",
                subtitle = favoritesState.message
            )
            is UiState.Success -> {
                val products = remember(favoritesState.data) {
                    favoritesState.data.mapNotNull { ProductCatalog.findById(it.productId) }
                }
                if (products.isEmpty()) {
                    EmptyState3D(
                        icon = Icons.Rounded.FavoriteBorder,
                        title = "ຍັງບໍ່ມີສິນຄ້າທີ່ມັກ",
                        subtitle = "ກົດຮູບຫົວໃຈເທິງສິນຄ້າເພື່ອບັນທຶກໄວ້ເບິ່ງພາຍຫຼັງ.",
                        actionLabel = "ຄົ້ນຫາເລີຍ",
                        onAction = onExploreClick
                    )
                } else {
                    val rows = products.chunked(2)
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { product ->
                                    ProductCard3D(
                                        product = product,
                                        isFavorite = true,
                                        onProductClick = { onProductClick(product) },
                                        onFavoriteClick = { onToggleFavorite(product) },
                                        onAddToCart = { onAddToCart(product) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<AppNotification>>,
    onBack: () -> Unit,
    onMarkSeen: (String) -> Unit,
    onMarkAllSeen: () -> Unit,
    onDelete: (String) -> Unit,
    onUsePromoCode: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                    Text(
                        text = "ການແຈ້ງເຕືອນ",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = onMarkAllSeen) {
                    Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("ອ່ານທັງໝົດ")
                }
            }
        }

        when (notificationsState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MomoMagenta)
            }
            is UiState.Error -> EmptyState3D(
                icon = Icons.Rounded.NotificationsOff,
                title = "ໂຫຼດການແຈ້ງເຕືອນບໍ່ສຳເລັດ",
                subtitle = notificationsState.message
            )
            is UiState.Success -> {
                val items = notificationsState.data
                if (items.isEmpty()) {
                    EmptyState3D(
                        icon = Icons.Rounded.NotificationsOff,
                        title = "ຍັງບໍ່ມີການແຈ້ງເຕືອນໃໝ່",
                        subtitle = "ອັບເດດໂປຣໂມຊັ່ນ ແລະ ສະຖານະຄຳສັ່ງຊື້ຈະສະແດງຢູ່ບ່ອນນີ້."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(items, key = { it.id }) { noti ->
                            NotificationItemCard(
                                notification = noti,
                                onClick = {
                                    if (!noti.seen) onMarkSeen(noti.id)
                                    if (noti.promoCode.isNotBlank()) onUsePromoCode(noti.promoCode)
                                },
                                onDelete = { onDelete(noti.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationItemCard(
    notification: AppNotification,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val type = notification.resolvedType()
    val (icon, accent) = when (type) {
        NotificationType.PROMO -> Icons.Rounded.LocalOffer to AmberFlash
        NotificationType.PAYMENT -> Icons.Rounded.AccountBalanceWallet to MomoMagenta
        NotificationType.ORDER -> Icons.Rounded.LocalShipping to Cyan3D
    }
    val dateLabel = remember(notification.createdAt) {
        notification.createdAt?.toDate()?.let {
            SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(it)
        } ?: "ໃໝ່"
    }

    Card3D(
        cornerRadius = 18.dp,
        elevation = if (notification.seen) 3.dp else 7.dp,
        containerColor = if (notification.seen) MaterialTheme.colorScheme.surface else MomoBlush.copy(alpha = 0.45f),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (notification.seen) FontWeight.SemiBold else FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (!notification.seen) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MomoMagenta)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = notification.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${type.label} · $dateLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (notification.promoCode.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MomoMagenta
                        ) {
                            Text(
                                text = "ໃຊ້ ${notification.promoCode}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
