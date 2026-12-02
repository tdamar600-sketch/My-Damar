package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DamarLiveSlate
import com.example.ui.theme.DamarLiveSlateSurface
import com.example.ui.theme.DamarSellerOrange
import com.example.ui.theme.MonoTextStyle
import com.example.util.formatIdr
import com.example.viewmodel.MyDamarUiState

@Composable
fun SellerLiveStudioScreen(
    uiState: MyDamarUiState,
    onTogglePinProduct: (String) -> Unit,
    onToggleVoucher: (String) -> Unit,
    onBroadcastVoucher: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DamarLiveSlate
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            val isWide = maxWidth >= 660.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LiveVideoPreviewPanel(uiState = uiState, modifier = Modifier.weight(0.9f))
                    LiveAnalyticsControlsPanel(
                        uiState = uiState,
                        onTogglePinProduct = onTogglePinProduct,
                        onToggleVoucher = onToggleVoucher,
                        onBroadcastVoucher = onBroadcastVoucher,
                        modifier = Modifier.weight(1.25f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    LiveVideoPreviewPanel(uiState = uiState, modifier = Modifier.fillMaxWidth())
                    LiveAnalyticsControlsPanel(
                        uiState = uiState,
                        onTogglePinProduct = onTogglePinProduct,
                        onToggleVoucher = onToggleVoucher,
                        onBroadcastVoucher = onBroadcastVoucher,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveVideoPreviewPanel(
    uiState: MyDamarUiState,
    modifier: Modifier = Modifier
) {
    val pinned = uiState.livePinnedProducts.find { it.isPinned }
    val previewImage = pinned?.imageResId ?: R.drawable.img_product_lamp_1796229264412

    Box(
        modifier = modifier
            .height(340.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        Image(
            painter = painterResource(id = previewImage),
            contentDescription = "Pratinjau Live Streaming",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent, DamarLiveSlate.copy(alpha = 0.92f))
                    )
                )
        )

        Row(
            modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(shape = RoundedCornerShape(8.dp), color = DamarSellerOrange) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("LIVE STUDIO", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Surface(shape = RoundedCornerShape(8.dp), color = Color.Black.copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("${uiState.liveStudioViewerCount}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }

        // Floating live comments + Pinned spotlight card at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            uiState.liveStudioComments.takeLast(3).forEach { comment ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = comment,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (pinned != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DamarSellerOrange.copy(alpha = 0.92f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Disematkan: ${pinned.title}", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text(formatIdr(pinned.priceIdr), style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveAnalyticsControlsPanel(
    uiState: MyDamarUiState,
    onTogglePinProduct: (String) -> Unit,
    onToggleVoucher: (String) -> Unit,
    onBroadcastVoucher: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Real-time Viewer Count & Product CTR
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LiveStatPill(
                icon = Icons.Rounded.Visibility,
                label = "Real-Time Viewers",
                value = "${uiState.liveStudioViewerCount}",
                modifier = Modifier.weight(1f)
            )
            LiveStatPill(
                icon = Icons.Rounded.TouchApp,
                label = "Product CTR",
                value = "18.6%",
                modifier = Modifier.weight(1f)
            )
        }

        // Pinned Product Management Cards
        Text("Pinned Product Management", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
        uiState.livePinnedProducts.forEach { prod ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DamarLiveSlateSurface,
                border = BorderStroke(1.dp, if (prod.isPinned) DamarSellerOrange else Color(0xFF334155))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = prod.imageResId),
                        contentDescription = prod.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prod.title, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${formatIdr(prod.priceIdr)} • ${prod.clicks} klik", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                    }
                    Button(
                        onClick = { onTogglePinProduct(prod.itemId) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (prod.isPinned) DamarSellerOrange else Color(0xFF334155),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("live_pin_${prod.itemId}")
                    ) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (prod.isPinned) "Pinned" else "Pin", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Live Voucher Controls
        Text("Live Voucher Controls", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
        uiState.liveStudioVouchers.forEach { voucher ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DamarLiveSlateSurface,
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = DamarSellerOrange, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(voucher.code, style = MonoTextStyle, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("${voucher.discountLabel} • ${voucher.claimedCount} klaim", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                    }
                    Switch(checked = voucher.isActive, onCheckedChange = { onToggleVoucher(voucher.id) })
                    OutlinedButton(
                        onClick = { onBroadcastVoucher(voucher.id) },
                        border = BorderStroke(1.dp, DamarSellerOrange),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DamarSellerOrange),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("live_broadcast_${voucher.id}")
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Bagikan", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DamarLiveSlateSurface,
        border = BorderStroke(1.dp, Color(0xFF334155)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = label, tint = DamarSellerOrange, modifier = Modifier.size(20.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
