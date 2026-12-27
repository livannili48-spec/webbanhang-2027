package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.UiState
import com.example.ui.components.Card3D
import com.example.ui.components.CurrencyFormatter
import com.example.ui.components.GradientButton3D
import com.example.ui.components.LumaImage
import com.example.ui.components.MoMoMiniBadge
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.AmberFlash
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MomoBlush
import com.example.ui.theme.MomoMagenta
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    isFavorite: Boolean,
    currentUserId: String,
    reviewsState: UiState<List<ProductReview>>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: (String) -> Unit,
    onBuyNow: (String) -> Unit,
    onLoadReviews: (String) -> Unit,
    onSubmitReview: (Int, String, String?, () -> Unit) -> Unit,
    onDeleteReview: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedVariant by remember(product.id) {
        mutableStateOf(product.variants.firstOrNull() ?: "ຄ່າເລີ່ມຕົ້ນ")
    }
    var reviewRating by remember { mutableIntStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }
    var editingReviewId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(product.id) {
        onLoadReviews(product.id)
    }

    val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()
    val avgRating = if (reviews.isNotEmpty()) {
        reviews.map { it.rating }.average()
    } else product.rating

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Product Hero Image
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.1f)
                        .background(MomoBlush.copy(alpha = 0.5f))
                ) {
                    LumaImage(
                        imageKey = product.imageKey,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.92f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = Color(0xFF1F111A)
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("detail_fav_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.92f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = stringResource(R.string.cd_favorites),
                                    tint = if (isFavorite) MomoMagenta else Color(0xFF1F111A)
                                )
                            }
                        }
                    }

                    if (product.discountPercent > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MomoMagenta,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "ຫຼຸດ ${product.discountPercent}%",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Main Product Info Card
            item {
                Card3D(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = product.brand.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        MoMoMiniBadge()
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = CurrencyFormatter.formatVnd(product.price),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MomoMagenta,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (product.originalPrice > product.price) {
                            Text(
                                text = CurrencyFormatter.formatVnd(product.originalPrice),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberFlash, modifier = Modifier.size(18.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", avgRating),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "(${product.reviewCount + reviews.size} ຣີວິວ) · ຂາຍແລ້ວ ${product.soldCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "ເລືອກຕົວເລືອກ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        product.variants.forEach { variant ->
                            FilterChip(
                                selected = selectedVariant == variant,
                                onClick = { selectedVariant = variant },
                                label = { Text(variant) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MomoBlush,
                                    selectedLabelColor = MomoMagenta
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                        Text(
                            text = "ສົ່ງຟຣີສຳລັບຄຳສັ່ງຊື້ແຕ່ 500.000 ₭ ຂຶ້ນໄປ",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "ຮັບປະກັນຂອງແທ້ 100% · ປ່ຽນຄືນໄດ້ໃນ 7 ມື້",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Description Card
            item {
                Card3D(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "ລາຍລະອຽດສິນຄ້າ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Reviews Section + Write Review Form
            item {
                Card3D(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "ການຣີວິວ & ຄຳເຫັນ (${reviews.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))

                    // Rating Breakdown Summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(end = 16.dp)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f", avgRating),
                                style = MaterialTheme.typography.displaySmall,
                                color = MomoMagenta,
                                fontWeight = FontWeight.ExtraBold
                            )
                            StarRatingRow(rating = avgRating.toInt(), starSize = 14.dp)
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (star in 5 downTo 1) {
                                val count = reviews.count { it.rating == star }
                                val progress = if (reviews.isNotEmpty()) count.toFloat() / reviews.size else when (star) {
                                    5 -> 0.72f
                                    4 -> 0.18f
                                    3 -> 0.06f
                                    else -> 0.02f
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("$star★", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(22.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = AmberFlash,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = if (editingReviewId != null) "ແກ້ໄຂການຣີວິວຂອງທ່ານ" else "ຂຽນການຣີວິວສິນຄ້າ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    StarRatingRow(
                        rating = reviewRating,
                        onRatingChange = { reviewRating = it },
                        starSize = 26.dp
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { if (it.length <= 500) reviewComment = it },
                        label = { Text("ແບ່ງປັນຄວາມຮູ້ສຶກຂອງທ່ານ...") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("review_comment_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GradientButton3D(
                            text = if (editingReviewId != null) "ບັນທຶກ" else "ສົ່ງຣີວິວ",
                            enabled = !isBusy && reviewComment.trim().length >= 2,
                            onClick = {
                                onSubmitReview(reviewRating, reviewComment, editingReviewId) {
                                    reviewComment = ""
                                    reviewRating = 5
                                    editingReviewId = null
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("submit_review_button")
                        )
                        if (editingReviewId != null) {
                            OutlinedButton(
                                onClick = {
                                    editingReviewId = null
                                    reviewComment = ""
                                    reviewRating = 5
                                },
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("ຍົກເລີກ")
                            }
                        }
                    }
                }
            }

            // Reviews List from Firestore
            when (reviewsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MomoMagenta)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(
                            text = reviewsState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    if (reviews.isEmpty()) {
                        item {
                            Text(
                                text = "ຍັງບໍ່ມີຄຳເຫັນ. ເປັນຄົນທຳອິດທີ່ຣີວິວສິນຄ້ານີ້ເລີຍ!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        items(reviews, key = { it.id }) { rev ->
                            ReviewItemCard(
                                review = rev,
                                isAuthor = rev.authorId == currentUserId,
                                onEdit = {
                                    editingReviewId = rev.id
                                    reviewRating = rev.rating
                                    reviewComment = rev.comment
                                },
                                onDelete = { onDeleteReview(rev.id) }
                            )
                        }
                    }
                }
            }
        }

        // Sticky Bottom Action Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 12.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onAddToCart(selectedVariant) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(0.46f)
                        .height(52.dp)
                        .testTag("detail_add_cart_button")
                ) {
                    Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ໃສ່ກະຕ່າ", fontWeight = FontWeight.Bold)
                }
                GradientButton3D(
                    text = "ຊື້ເລີຍ",
                    onClick = { onBuyNow(selectedVariant) },
                    modifier = Modifier
                        .weight(0.54f)
                        .testTag("detail_buy_now_button")
                )
            }
        }
    }
}

@Composable
private fun ReviewItemCard(
    review: ProductReview,
    isAuthor: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = remember(review.createdAt) {
        review.createdAt?.toDate()?.let {
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(it)
        } ?: "ຫາກໍສົ່ງ"
    }
    Card3D(
        cornerRadius = 16.dp,
        elevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MomoBlush),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = review.authorName.firstOrNull()?.uppercase() ?: "ລ",
                        color = MomoMagenta,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = review.authorName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isAuthor) {
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "ແກ້ໄຂຄຳເຫັນ",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "ລຶບຄຳເຫັນ",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        StarRatingRow(rating = review.rating, starSize = 15.dp)
        Spacer(Modifier.height(4.dp))
        Text(
            text = review.comment,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
