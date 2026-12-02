package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.EscrowStatus
import com.example.model.ListingType
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.DamarTeal
import com.example.ui.theme.MonoTextStyle
import com.example.util.formatIdr
import com.example.viewmodel.MyDamarUiState

@Composable
fun OrdersWorkspaceScreen(
    uiState: MyDamarUiState,
    onOpenOrder: (String?) -> Unit,
    onAdvancePhysicalTracking: (String) -> Unit,
    onRequestRevision: (String, String) -> Unit,
    onApproveDesignReleaseEscrow: (String) -> Unit,
    onNotifyDownload: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeOrder = uiState.selectedOrderForWorkspace
    if (activeOrder != null) {
        OrderWorkspaceDetailView(
            order = activeOrder,
            onBack = { onOpenOrder(null) },
            onAdvancePhysicalTracking = { onAdvancePhysicalTracking(activeOrder.orderId) },
            onRequestRevision = { note -> onRequestRevision(activeOrder.orderId, note) },
            onApproveDesignReleaseEscrow = { onApproveDesignReleaseEscrow(activeOrder.orderId) },
            onNotifyDownload = onNotifyDownload,
            modifier = modifier
        )
        return
    }

    var filterTab by remember { mutableIntStateOf(0) }
    val filteredOrders = remember(uiState.orders, filterTab) {
        when (filterTab) {
            1 -> uiState.orders.filter { it.itemType == ListingType.PHYSICAL_PRODUCT }
            2 -> uiState.orders.filter { it.itemType == ListingType.DESIGN_SERVICE }
            else -> uiState.orders
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Pusat Pesanan & Ruang Kerja Desain",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pantau pengiriman resi real-time & pratinjau desain ber-watermark sebelum cairkan escrow.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                val context = LocalContext.current
                var notifAllowed by remember {
                    mutableStateOf(com.example.util.DamarPermissionHelper.isNotificationGranted(context))
                }
                val notifLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    notifAllowed = granted
                    if (granted) {
                        onNotifyDownload("Notifikasi status resi & revisi desain diaktifkan.")
                    }
                }
                if (!notifAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, DamarAmber.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = DamarAmber)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Aktifkan Notifikasi Real-time", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Dapatkan update instan saat kurir tiba atau pratinjau desain siap.", style = MaterialTheme.typography.bodySmall)
                            }
                            Button(
                                onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Aktifkan", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Semua (${uiState.orders.size})",
                        "Barang Fisik (${uiState.orders.count { it.itemType == ListingType.PHYSICAL_PRODUCT }})",
                        "Jasa Desain (${uiState.orders.count { it.itemType == ListingType.DESIGN_SERVICE }})"
                    ).forEachIndexed { idx, label ->
                        FilterChip(
                            selected = filterTab == idx,
                            onClick = { filterTab = idx },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (filteredOrders.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                        Text("Belum ada pesanan pada kategori ini", style = MaterialTheme.typography.titleMedium)
                    }
                }
            } else {
                items(filteredOrders, key = { it.orderId }) { order ->
                    val isDesign = order.itemType == ListingType.DESIGN_SERVICE
                    val statusColor = when (order.escrowStatus) {
                        EscrowStatus.RELEASED_TO_SELLER -> DamarSuccess
                        EscrowStatus.PREVIEW_READY -> DamarTeal
                        else -> DamarAmber
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("order_card_${order.orderId}")
                            .clickable { onOpenOrder(order.orderId) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDesign) Icons.Rounded.DesignServices else Icons.Rounded.Inventory2,
                                        contentDescription = null,
                                        tint = if (isDesign) DamarTeal else DamarAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(order.orderId, style = MonoTextStyle, fontWeight = FontWeight.Medium)
                                }

                                Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.14f)) {
                                    Text(
                                        text = order.escrowStatus.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(order.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${order.sellerName} • ${order.subtitle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            if (isDesign && order.milestone != null) {
                                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(order.milestone.currentStage, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Revisi ${order.milestone.revisionUsed}/${order.milestone.revisionMax}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = DamarTeal)
                                    }
                                }
                            } else if (order.trackingNumber != null) {
                                Text("${order.courierName} • Resi: ${order.trackingNumber}", style = MonoTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(formatIdr(order.totalPaidIdr), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = if (isDesign) "Buka Ruang Kerja →" else "Lacak Pengiriman →",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isDesign) DamarTeal else DamarAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.digitalTransactions.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("Aktivitas Layanan Digital & Tagihan (${uiState.digitalTransactions.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(uiState.digitalTransactions, key = { it.id }) { tx ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${tx.serviceName} (${tx.groupLabel})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${tx.targetNumber} • ${tx.timestamp}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(formatIdr(tx.amountIdr), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(tx.status, style = MaterialTheme.typography.labelSmall, color = DamarSuccess, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
