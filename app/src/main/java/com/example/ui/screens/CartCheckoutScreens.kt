package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CartItem
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCatalog
import com.example.data.model.UiState
import com.example.data.model.Voucher
import com.example.ui.components.BankTransferDialog
import com.example.ui.components.Card3D
import com.example.ui.components.CurrencyFormatter
import com.example.ui.components.EmptyState3D
import com.example.ui.components.GradientButton3D
import com.example.ui.components.LumaImage
import com.example.ui.components.MoMo3DPaymentDialog
import com.example.ui.components.MoMoMiniBadge
import com.example.ui.theme.Cyan3D
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MomoBlush
import com.example.ui.theme.MomoMagenta
import com.example.ui.viewmodel.CartPricing
import com.example.ui.viewmodel.CheckoutDraft

@Composable
fun CartScreen(
    cartState: UiState<List<CartItem>>,
    pricing: CartPricing,
    selectedVoucher: Voucher?,
    onQuantityChange: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onApplyVoucher: (String) -> Unit,
    onClearVoucher: () -> Unit,
    onCheckoutClick: () -> Unit,
    onExploreClick: () -> Unit,
    onProductClick: (String) -> Unit
) {
    var voucherInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ກະຕ່າສິນຄ້າ (${pricing.totalQuantity})",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                MoMoMiniBadge()
            }
        }

        when (cartState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MomoMagenta)
                }
            }
            is UiState.Error -> {
                EmptyState3D(
                    icon = Icons.Rounded.ShoppingCart,
                    title = "ໂຫຼດກະຕ່າສິນຄ້າບໍ່ສຳເລັດ",
                    subtitle = cartState.message
                )
            }
            is UiState.Success -> {
                val items = cartState.data
                if (items.isEmpty()) {
                    EmptyState3D(
                        icon = Icons.Rounded.ShoppingCart,
                        title = "ກະຕ່າສິນຄ້າວ່າງ",
                        subtitle = "ເພີ່ມສິນຄ້າທີ່ມັກເພື່ອໃຊ້ລະຫັດ MOMO3D50 ຫຼຸດ 50.000 ₭!",
                        actionLabel = "ເລືອກຊື້ເລີຍ",
                        onAction = onExploreClick,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items, key = { it.productId }) { item ->
                            CartItemRowCard(
                                item = item,
                                onClick = { onProductClick(item.productId) },
                                onDecrease = { onQuantityChange(item.productId, item.quantity - 1) },
                                onIncrease = { onQuantityChange(item.productId, item.quantity + 1) },
                                onRemove = { onRemoveItem(item.productId) }
                            )
                        }

                        // Voucher Card
                        item {
                            Card3D(
                                cornerRadius = 18.dp,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = MomoMagenta)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "ລະຫັດສ່ວນຫຼຸດ / Voucher",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = voucherInput,
                                        onValueChange = { voucherInput = it.uppercase() },
                                        placeholder = { Text("ຕົວຢ່າງ: MOMO3D50") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("voucher_input")
                                    )
                                    GradientButton3D(
                                        text = "ນຳໃຊ້",
                                        onClick = { onApplyVoucher(voucherInput) },
                                        modifier = Modifier
                                            .width(108.dp)
                                            .testTag("apply_voucher_button")
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(ProductCatalog.vouchers, key = { it.code }) { v ->
                                        val selected = selectedVoucher?.code == v.code
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                if (selected) {
                                                    onClearVoucher()
                                                } else {
                                                    voucherInput = v.code
                                                    onApplyVoucher(v.code)
                                                }
                                            },
                                            label = { Text(v.code) },
                                            trailingIcon = if (selected) {
                                                { Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                            } else null,
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MomoBlush,
                                                selectedLabelColor = MomoMagenta
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Summary Card
                        item {
                            PriceSummaryCard(pricing = pricing, voucherCode = selectedVoucher?.code)
                        }
                    }

                    // Bottom Checkout Bar
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        shadowElevation = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "ລວມຍອດຊຳລະ",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = CurrencyFormatter.formatVnd(pricing.total),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MomoMagenta
                                )
                            }
                            GradientButton3D(
                                text = "ສັ່ງຊື້",
                                onClick = onCheckoutClick,
                                modifier = Modifier
                                    .width(150.dp)
                                    .testTag("go_to_checkout_button")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRowCard(
    item: CartItem,
    onClick: () -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card3D(
        cornerRadius = 18.dp,
        elevation = 6.dp,
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LumaImage(
                imageKey = item.imageKey,
                contentDescription = item.productName,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MomoBlush.copy(alpha = 0.4f))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.productName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onRemove, modifier = Modifier.testTag("remove_cart_${item.productId}")) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = item.selectedVariant,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = CurrencyFormatter.formatVnd(item.price),
                            style = MaterialTheme.typography.titleSmall,
                            color = MomoMagenta,
                            fontWeight = FontWeight.Bold
                        )
                        if (item.originalPrice > item.price) {
                            Text(
                                text = CurrencyFormatter.formatVnd(item.originalPrice),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    ) {
                        IconButton(onClick = onDecrease) {
                            Icon(Icons.Rounded.Remove, contentDescription = "ຫຼຸດຈຳນວນ", modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = "${item.quantity}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(onClick = onIncrease) {
                            Icon(Icons.Rounded.Add, contentDescription = "ເພີ່ມຈຳນວນ", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PriceSummaryCard(pricing: CartPricing, voucherCode: String?) {
    Card3D(
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = "ລາຍລະອຽດການຊຳລະ",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        SummaryRow("ຍອດລວມ (${pricing.totalQuantity} ລາຍການ)", CurrencyFormatter.formatVnd(pricing.subtotal))
        SummaryRow(
            "ຄ່າຈັດສົ່ງ",
            if (pricing.shippingFee == 0L) "ສົ່ງຟຣີ" else CurrencyFormatter.formatVnd(pricing.shippingFee),
            valueColor = if (pricing.shippingFee == 0L) EmeraldSuccess else MaterialTheme.colorScheme.onSurface
        )
        if (pricing.discount > 0L) {
            SummaryRow(
                "ສ່ວນຫຼຸດ${if (!voucherCode.isNullOrBlank()) " ($voucherCode)" else ""}",
                "-${CurrencyFormatter.formatVnd(pricing.discount)}",
                valueColor = EmeraldSuccess
            )
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ລວມທັງໝົດ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = CurrencyFormatter.formatVnd(pricing.total),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MomoMagenta
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

@Composable
fun CheckoutScreen(
    draft: CheckoutDraft,
    pricing: CartPricing,
    selectedVoucher: Voucher?,
    isBusy: Boolean,
    onDraftChange: (String?, String?, String?, String?, PaymentMethod?) -> Unit,
    onBack: () -> Unit,
    onPlaceOrderConfirmed: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showMoMoDialog by remember { mutableStateOf(false) }
    var showBankDialog by remember { mutableStateOf(false) }
    val memoCode = remember(pricing.total) { "LUMA3D ${(1000..9999).random()}" }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("checkout_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Text(
                    text = "ສັ່ງຊື້ & ຊຳລະເງິນ",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Shipping Info Form
            item {
                Card3D(cornerRadius = 20.dp, contentPadding = PaddingValues(16.dp)) {
                    Text(
                        text = "ຂໍ້ມູນຜູ້ຮັບສິນຄ້າ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draft.customerName,
                        onValueChange = { onDraftChange(it, null, null, null, null) },
                        label = { Text("ຊື່ ແລະ ນາມສະກຸນຜູ້ຮັບ *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_name_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draft.customerPhone,
                        onValueChange = { onDraftChange(null, it, null, null, null) },
                        label = { Text("ເບີໂທລະສັບ *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_phone_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draft.shippingAddress,
                        onValueChange = { onDraftChange(null, null, it, null, null) },
                        label = { Text("ທີ່ຢູ່ຈັດສົ່ງ *") },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_address_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = draft.note,
                        onValueChange = { onDraftChange(null, null, null, it, null) },
                        label = { Text("ໝາຍເຫດສຳລັບຜູ້ສົ່ງ (ຖ້າມີ)") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Payment Method Selection
            item {
                Card3D(cornerRadius = 20.dp, contentPadding = PaddingValues(16.dp)) {
                    Text(
                        text = "ວິທີການຊຳລະເງິນ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    PaymentMethod.entries.forEach { method ->
                        val selected = draft.paymentMethod == method
                        val accent = when (method) {
                            PaymentMethod.MOMO_3D -> MomoMagenta
                            PaymentMethod.BANK_TRANSFER -> Cyan3D
                            PaymentMethod.COD -> EmeraldSuccess
                        }
                        val icon = when (method) {
                            PaymentMethod.MOMO_3D -> Icons.Rounded.AccountBalanceWallet
                            PaymentMethod.BANK_TRANSFER -> Icons.Rounded.AccountBalance
                            PaymentMethod.COD -> Icons.Rounded.LocalShipping
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) accent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onDraftChange(null, null, null, null, method) }
                                .testTag("pay_method_${method.name}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onDraftChange(null, null, null, null, method) },
                                    colors = RadioButtonDefaults.colors(selectedColor = accent)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = method.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (method == PaymentMethod.MOMO_3D) {
                                            Spacer(Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MomoMagenta
                                            ) {
                                                Text(
                                                    text = "DEMO",
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = method.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                PriceSummaryCard(pricing = pricing, voucherCode = selectedVoucher?.code)
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                val buttonText = when (draft.paymentMethod) {
                    PaymentMethod.MOMO_3D -> "ຊຳລະ MoMo 3D · ${CurrencyFormatter.formatVnd(pricing.total)}"
                    PaymentMethod.BANK_TRANSFER -> "ເບິ່ງ QR ໂອນເງິນ · ${CurrencyFormatter.formatVnd(pricing.total)}"
                    PaymentMethod.COD -> "ຢືນຢັນສັ່ງຊື້ · ${CurrencyFormatter.formatVnd(pricing.total)}"
                }
                GradientButton3D(
                    text = buttonText,
                    enabled = !isBusy && pricing.totalQuantity > 0,
                    onClick = {
                        when (draft.paymentMethod) {
                            PaymentMethod.MOMO_3D -> showMoMoDialog = true
                            PaymentMethod.BANK_TRANSFER -> showBankDialog = true
                            PaymentMethod.COD -> onPlaceOrderConfirmed()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_submit_button")
                )
            }
        }
    }

    if (showMoMoDialog) {
        MoMo3DPaymentDialog(
            amount = pricing.total,
            customerName = draft.customerName,
            isBusy = isBusy,
            onDismiss = { showMoMoDialog = false },
            onConfirmDemoPayment = {
                showMoMoDialog = false
                onPlaceOrderConfirmed()
            }
        )
    }

    if (showBankDialog) {
        BankTransferDialog(
            amount = pricing.total,
            memo = memoCode,
            isBusy = isBusy,
            onDismiss = { showBankDialog = false },
            onConfirmTransferred = {
                showBankDialog = false
                onPlaceOrderConfirmed()
            }
        )
    }
}
