package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.Cyan3D
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MomoBlush
import com.example.ui.theme.MomoDeepPlum
import com.example.ui.theme.MomoMagenta
import com.example.ui.theme.MomoPinkBright
import com.example.ui.theme.MomoRoseGlow
import kotlinx.coroutines.delay

@Composable
private fun SimulatedQrMatrix(
    seedText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val gridSize = 15
    val pattern = remember(seedText) {
        val hash = seedText.hashCode()
        Array(gridSize) { r ->
            BooleanArray(gridSize) { c ->
                val inTopLeft = r < 5 && c < 5
                val inTopRight = r < 5 && c >= gridSize - 5
                val inBottomLeft = r >= gridSize - 5 && c < 5
                when {
                    inTopLeft -> isFinderCell(r, c)
                    inTopRight -> isFinderCell(r, c - (gridSize - 5))
                    inBottomLeft -> isFinderCell(r - (gridSize - 5), c)
                    else -> ((hash xor (r * 31 + c * 17)) and 3) != 0 && ((r + c + hash) % 2 == 0)
                }
            }
        }
    }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(10.dp)
    ) {
        val cellW = size.width / gridSize
        val cellH = size.height / gridSize
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (pattern[r][c]) {
                    val isFinder = (r < 5 && c < 5) || (r < 5 && c >= gridSize - 5) || (r >= gridSize - 5 && c < 5)
                    drawRect(
                        color = if (isFinder) accentColor else Color(0xFF1F111A),
                        topLeft = Offset(c * cellW, r * cellH),
                        size = Size(cellW * 0.9f, cellH * 0.9f)
                    )
                }
            }
        }
    }
}

private fun isFinderCell(r: Int, c: Int): Boolean {
    return r == 0 || r == 4 || c == 0 || c == 4 || (r == 2 && c == 2)
}

@Composable
fun MoMo3DPaymentDialog(
    amount: Long,
    customerName: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmDemoPayment: () -> Unit
) {
    var secondsLeft by remember { mutableIntStateOf(300) }
    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }
    val mm = (secondsLeft / 60).toString().padStart(2, '0')
    val ss = (secondsLeft % 60).toString().padStart(2, '0')

    val infiniteTransition = rememberInfiniteTransition(label = "momo3d_card")
    val tiltY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tiltY"
    )
    val floatY by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    Dialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .shadow(24.dp, RoundedCornerShape(28.dp), spotColor = MomoMagenta.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MoMoMiniBadge()
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "ປະຕູຊຳລະເງິນ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = { if (!isBusy) onDismiss() }) {
                        Icon(Icons.Rounded.Close, contentDescription = "ປິດ")
                    }
                }

                // Clear demo notice for policy transparency
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MomoBlush,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MomoMagenta,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "ໂໝດຈຳລອງທີ່ປອດໄພ (Demo): ບໍ່ເກັບລະຫັດຜ່ານ ຫຼື ຕັດເງິນຈິງ.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MomoDeepPlum,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Floating 3D glossy MoMo card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            rotationY = tiltY
                            translationY = floatY
                            cameraDistance = 12f * density
                        }
                        .shadow(16.dp, RoundedCornerShape(22.dp), spotColor = MomoMagenta.copy(alpha = 0.45f))
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(MomoDeepPlum, MomoMagenta, MomoPinkBright, MomoRoseGlow)
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ກະເປົາ MOMO 3D",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                letterSpacing = 1.0.sp
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "ໝົດອາຍຸ $mm:$ss",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "ຍອດຊຳລະເງິນ (ກີບ)",
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = CurrencyFormatter.formatVnd(amount),
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "ຜູ້ຊຳລະ: ${customerName.ifBlank { "ລູກຄ້າ Luma3D" }}",
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                SimulatedQrMatrix(
                    seedText = "MOMO3D|$amount|$customerName",
                    accentColor = MomoMagenta,
                    modifier = Modifier
                        .size(168.dp)
                        .border(2.dp, MomoMagenta.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "ລະຫັດ QR ຊຳລະເງິນຈຳລອງ Luma3D",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(18.dp))

                GradientButton3D(
                    text = if (isBusy) "ກຳລັງຢືນຢັນ..." else "ຢືນຢັນການຊຳລະ MoMo 3D",
                    onClick = onConfirmDemoPayment,
                    enabled = !isBusy,
                    leadingIcon = if (isBusy) null else Icons.Rounded.VerifiedUser,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_momo_payment_button")
                )
                Spacer(Modifier.height(8.dp))
                if (isBusy) {
                    CircularProgressIndicator(
                        color = MomoMagenta,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("ຍົກເລີກ / ປ່ຽນວິທີຊຳລະ")
                    }
                }
            }
        }
    }
}

@Composable
fun BankTransferDialog(
    amount: Long,
    memo: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmTransferred: () -> Unit
) {
    val context = LocalContext.current
    val accountNumber = "9900 1234 5678 99"

    Dialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = Cyan3D)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "ໂອນເງິນທະນາຄານ QR",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = { if (!isBusy) onDismiss() }) {
                        Icon(Icons.Rounded.Close, contentDescription = "ປິດ")
                    }
                }

                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ຂໍ້ມູນບັນຊີຕົວຢ່າງ (Demo) — ບໍ່ແມ່ນການໂອນເງິນຈິງ.",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))
                SimulatedQrMatrix(
                    seedText = "BANK|$amount|$memo",
                    accentColor = Cyan3D,
                    modifier = Modifier
                        .size(156.dp)
                        .border(2.dp, Cyan3D.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.height(14.dp))

                BankInfoRow(label = "ທະນາຄານ", value = "BCEL One (Demo)")
                BankInfoRow(
                    label = "ເລກບັນຊີ",
                    value = accountNumber,
                    onCopy = { copyText(context, "ເລກບັນຊີ", accountNumber) }
                )
                BankInfoRow(label = "ຊື່ບັນຊີ", value = "LUMA3D COMMERCE")
                BankInfoRow(
                    label = "ຈຳນວນເງິນ",
                    value = CurrencyFormatter.formatVnd(amount),
                    highlight = true
                )
                BankInfoRow(
                    label = "ເນື້ອໃນໂອນ",
                    value = memo,
                    onCopy = { copyText(context, "ເນື້ອໃນໂອນ", memo) }
                )

                Spacer(Modifier.height(16.dp))
                GradientButton3D(
                    text = if (isBusy) "ກຳລັງສ້າງຄຳສັ່ງຊື້..." else "ຂ້ອຍໂອນແລ້ວ (ຢືນຢັນ)",
                    onClick = onConfirmTransferred,
                    enabled = !isBusy,
                    leadingIcon = Icons.Rounded.CheckCircle,
                    colors = listOf(Cyan3D, Color(0xFF0077B6)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_bank_transfer_button")
                )
            }
        }
    }
}

@Composable
private fun BankInfoRow(
    label: String,
    value: String,
    highlight: Boolean = false,
    onCopy: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (highlight) MomoMagenta else MaterialTheme.colorScheme.onSurface
            )
            if (onCopy != null) {
                IconButton(onClick = onCopy) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "ສຳເນົາ $label",
                        tint = Cyan3D,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun copyText(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "ສຳເນົາ $label ແລ້ວ", Toast.LENGTH_SHORT).show()
}
