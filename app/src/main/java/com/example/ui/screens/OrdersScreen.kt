package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.OrderRecord
import com.example.data.model.OrderStatus
import com.example.data.model.UiState
import com.example.ui.components.Card3D
import com.example.ui.components.CurrencyFormatter
import com.example.ui.components.EmptyState3D
import com.example.ui.components.LumaImage
import com.example.ui.components.OrderStatusBadge
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MomoBlush
import com.example.ui.theme.MomoMagenta
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun OrdersScreen(
    ordersState: UiState<List<OrderRecord>>,
    onAdvanceStatus: (OrderRecord) -> Unit,
    onCancelOrder: (OrderRecord) -> Unit,
    onShopNow: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf<OrderStatus?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ຄຳສັ່ງຊື້ຂອງຂ້ອຍ",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
                            label = { Text("ທັງໝົດ") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MomoMagenta,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(OrderStatus.entries) { status ->
                        FilterChip(
                            selected = selectedFilter == status,
                            onClick = { selectedFilter = status },
                            label = { Text(status.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MomoMagenta,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        when (ordersState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MomoMagenta)
                }
            }
            is UiState.Error -> {
                EmptyState3D(
                    icon = Icons.Rounded.ReceiptLong,
                    title = "ໂຫຼດຄຳສັ່ງຊື້ບໍ່ສຳເລັດ",
                    subtitle = ordersState.message
                )
            }
            is UiState.Success -> {
                val filtered = ordersState.data.filter {
                    selectedFilter == null || it.resolvedOrderStatus() == selectedFilter
                }
                if (filtered.isEmpty()) {
                    EmptyState3D(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "ຍັງບໍ່ມີຄຳສັ່ງຊື້",
                        subtitle = "ສັ່ງຊື້ສິນຄ້າເພື່ອຕິດຕາມສະຖານະການຈັດສົ່ງໄດ້ທີ່ນີ້.",
                        actionLabel = "ຄົ້ນຫາສິນຄ້າ",
                        onAction = onShopNow
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.id }) { order ->
                            OrderTrackingCard(
                                order = order,
                                onAdvanceStatus = { onAdvanceStatus(order) },
                                onCancelOrder = { onCancelOrder(order) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTrackingCard(
    order: OrderRecord,
    onAdvanceStatus: () -> Unit,
    onCancelOrder: () -> Unit
) {
    val status = order.resolvedOrderStatus()
    val paymentMethod = order.resolvedPaymentMethod()
    val paymentStatus = order.resolvedPaymentStatus()
    val lines = remember(order.itemsSummary) { order.decodedLines() }
    val dateText = remember(order.createdAt) {
        order.createdAt?.toDate()?.let {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it)
        } ?: "ຫາກໍສັ່ງ"
    }

    Card3D(
        cornerRadius = 20.dp,
        elevation = 6.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = order.orderCode,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OrderStatusBadge(status)
        }

        Spacer(Modifier.height(10.dp))

        // 4-step visual tracking timeline
        if (status != OrderStatus.CANCELLED) {
            OrderTimeline(currentStep = status.stepIndex)
            Spacer(Modifier.height(10.dp))
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(10.dp))

        lines.take(3).forEach { line ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LumaImage(
                    imageKey = line.imageKey,
                    contentDescription = line.productName,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MomoBlush.copy(alpha = 0.4f))
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = line.productName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${line.variant} · x${line.quantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = CurrencyFormatter.formatVnd(line.unitPrice * line.quantity),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (lines.size > 3) {
            Text(
                text = "+ ${lines.size - 3} ລາຍການອື່ນໆ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "ຜູ້ຮັບ: ${order.customerName} · ${order.customerPhone}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "ທີ່ຢູ່: ${order.shippingAddress}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "ການຊຳລະ: ${paymentMethod.label} (${paymentStatus.label})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MomoMagenta,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ຍອດລວມ (${order.itemCount} ລາຍການ)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = CurrencyFormatter.formatVnd(order.totalAmount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MomoMagenta
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (status == OrderStatus.PENDING || status == OrderStatus.CONFIRMED) {
                    TextButton(
                        onClick = onCancelOrder,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("ຍົກເລີກ")
                    }
                }
                if (status != OrderStatus.DELIVERED && status != OrderStatus.CANCELLED) {
                    val nextLabel = when (status) {
                        OrderStatus.PENDING -> "ຢືນຢັນ"
                        OrderStatus.CONFIRMED -> "ຈັດສົ່ງ"
                        OrderStatus.SHIPPING -> "ຮັບແລ້ວ"
                        else -> ""
                    }
                    OutlinedButton(
                        onClick = onAdvanceStatus,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (status == OrderStatus.SHIPPING) Icons.Rounded.CheckCircle else Icons.Rounded.LocalShipping,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(nextLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTimeline(currentStep: Int) {
    val steps = listOf("ລໍຖ້າຢືນຢັນ", "ຢືນຢັນ", "ກຳລັງສົ່ງ", "ສົ່ງແລ້ວ")
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { idx, label ->
            val reached = idx <= currentStep
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (reached) EmeraldSuccess else MaterialTheme.colorScheme.outlineVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${idx + 1}",
                        color = if (reached) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (reached) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }
}
