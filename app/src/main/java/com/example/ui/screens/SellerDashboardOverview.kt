package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AssignmentReturn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.EscrowStatus
import com.example.model.SellerAnalyticsSeedData
import com.example.model.SellerSectionTab
import com.example.ui.theme.DamarSellerOrange
import com.example.ui.theme.DamarSellerOrangeDark
import com.example.ui.theme.DamarSellerOrangeSoft
import com.example.ui.theme.DamarSuccess
import com.example.util.formatIdr
import com.example.viewmodel.MyDamarUiState

@Composable
fun SellerDashboardOverview(
    uiState: MyDamarUiState,
    onNavigateTab: (SellerSectionTab) -> Unit,
    onOpenWithdraw: () -> Unit,
    onOpenPublish: () -> Unit,
    onOpenKyc: (String) -> Unit
) {
    val stats = uiState.sellerStats
    val toShipCount = uiState.orders.count { it.escrowStatus == EscrowStatus.HELD_IN_ESCROW || it.escrowStatus == EscrowStatus.PREVIEW_READY }
    val shippingCount = uiState.orders.count { it.escrowStatus == EscrowStatus.IN_TRANSIT || it.escrowStatus == EscrowStatus.REVISION_REQUESTED }
    val completedCount = uiState.orders.count { it.escrowStatus == EscrowStatus.RELEASED_TO_SELLER } + stats.completedOrders
    val outOfStockCount = uiState.listings.sumOf { item -> item.physicalVariants.count { it.stock <= 5 } }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Store Profile & Balance Header (#EE4D2D Orange + White)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(DamarSellerOrange, DamarSellerOrangeDark)),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Column {
                            Text(stats.shopName, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("${stats.city} • ★ ${stats.rating} • Seller Centre", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.clickable {
                            if (!uiState.kycProfile.isSellerRegistered) {
                                onOpenKyc("Registrasi Akun Penjual (Wajib KTP/KITAS)")
                            }
                        }
                    ) {
                        Text(
                            text = if (uiState.kycProfile.isSellerRegistered) "KYC ✓" else "Daftar KYC →",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Saldo Dapat Ditarik", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                        Text(formatIdr(stats.availableBalanceIdr), style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dana Tertahan Escrow", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                        Text(formatIdr(stats.pendingEscrowIdr), style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFE4D6), fontWeight = FontWeight.Bold)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenWithdraw,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = DamarSellerOrange),
                        modifier = Modifier.weight(1f).testTag("seller_withdraw_button")
                    ) {
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Tarik Saldo", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onOpenPublish,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.weight(1f).testTag("seller_add_listing_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Tambah Item", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2x2 Quick Order Status Counters (Mobile Behance-style + Desktop clean grid)
        Text("Status Pesanan Cepat", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickOrderCounterCard("Perlu Dikirim", "$toShipCount", Icons.Rounded.Inventory2, DamarSellerOrange, Modifier.weight(1f)) {
                    onNavigateTab(SellerSectionTab.ORDERS)
                }
                QuickOrderCounterCard("Sedang Dikirim", "$shippingCount", Icons.Rounded.LocalShipping, Color(0xFF2563EB), Modifier.weight(1f)) {
                    onNavigateTab(SellerSectionTab.ORDERS)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickOrderCounterCard("Selesai", "$completedCount", Icons.Rounded.CheckCircle, DamarSuccess, Modifier.weight(1f)) {
                    onNavigateTab(SellerSectionTab.ORDERS)
                }
                QuickOrderCounterCard("Pengembalian", "0", Icons.Rounded.AssignmentReturn, Color(0xFF64748B), Modifier.weight(1f)) {
                    onNavigateTab(SellerSectionTab.ORDERS)
                }
            }
        }

        // To-Do List + Business Insights (Side-by-side on Desktop/Tablet, Stacked on Mobile)
        BoxWithConstraints {
            val isWide = maxWidth >= 680.dp
            if (isWide) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SellerTodoListCard(
                        toShipCount = toShipCount,
                        lowStockCount = outOfStockCount,
                        kycDone = uiState.kycProfile.isSellerRegistered,
                        onNavigateTab = onNavigateTab,
                        onOpenKyc = onOpenKyc,
                        modifier = Modifier.weight(1f)
                    )
                    SellerBusinessInsightsCard(modifier = Modifier.weight(1.3f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SellerTodoListCard(
                        toShipCount = toShipCount,
                        lowStockCount = outOfStockCount,
                        kycDone = uiState.kycProfile.isSellerRegistered,
                        onNavigateTab = onNavigateTab,
                        onOpenKyc = onOpenKyc,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SellerBusinessInsightsCard(modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun QuickOrderCounterCard(
    label: String,
    count: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(count, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = accent)
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun SellerTodoListCard(
    toShipCount: Int,
    lowStockCount: Int,
    kycDone: Boolean,
    onNavigateTab: (SellerSectionTab) -> Unit,
    onOpenKyc: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("To-Do List Toko", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TodoRow("Pengiriman Tertunda", "$toShipCount pesanan perlu diproses", DamarSellerOrange) {
                onNavigateTab(SellerSectionTab.ORDERS)
            }
            HorizontalDivider()
            TodoRow("Produk Stok Menipis / Habis", "$lowStockCount varian perlu restok", Color(0xFFD97706)) {
                onNavigateTab(SellerSectionTab.PRODUCTS)
            }
            HorizontalDivider()
            TodoRow(
                title = if (kycDone) "Verifikasi KYC Toko Aktif" else "Lengkapi KYC Penjual (KTP/KITAS)",
                subtitle = if (kycDone) "Siap menerima pencairan dana" else "Wajib sebelum penarikan saldo",
                badgeColor = if (kycDone) DamarSuccess else DamarSellerOrange
            ) {
                if (!kycDone) onOpenKyc("Registrasi Akun Penjual (Wajib KTP/KITAS)")
            }
        }
    }
}

@Composable
private fun TodoRow(title: String, subtitle: String, badgeColor: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = badgeColor, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SellerBusinessInsightsCard(modifier: Modifier = Modifier) {
    val lineSeries = SellerAnalyticsSeedData.realtimeSalesSeries
    val barSeries = SellerAnalyticsSeedData.dailySalesBars

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Business Insights Real-Time", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Surface(shape = RoundedCornerShape(8.dp), color = DamarSellerOrangeSoft) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = DamarSellerOrange, modifier = Modifier.size(14.dp))
                        Text("+18.4%", style = MaterialTheme.typography.labelSmall, color = DamarSellerOrange, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricMiniBox("Pengunjung", "3,842", "+14.2%", Modifier.weight(1f))
                MetricMiniBox("Tingkat Konversi", "6.84%", "+1.2%", Modifier.weight(1f))
            }

            Text("Grafik Penjualan Real-Time (Hari Ini)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                val maxVal = lineSeries.maxOf { it.second }.coerceAtLeast(1f)
                val stepX = size.width / (lineSeries.size - 1).coerceAtLeast(1)
                val points = lineSeries.mapIndexed { idx, pair ->
                    Offset(
                        x = idx * stepX,
                        y = size.height - ((pair.second / maxVal) * (size.height * 0.85f)) - size.height * 0.05f
                    )
                }

                // Grid lines
                repeat(3) { i ->
                    val y = size.height * (0.25f * (i + 1))
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val fillPath = Path().apply {
                    moveTo(points.first().x, size.height)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(points.last().x, size.height)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(listOf(DamarSellerOrange.copy(alpha = 0.28f), Color.Transparent))
                )

                val strokePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path = strokePath,
                    color = DamarSellerOrange,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                points.forEach { pt ->
                    drawCircle(color = Color.White, radius = 4.5.dp.toPx(), center = pt)
                    drawCircle(color = DamarSellerOrange, radius = 3.dp.toPx(), center = pt)
                }
            }

            HorizontalDivider()
            Text("Penjualan Harian (7 Hari Terakhir)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
            ) {
                val maxBar = barSeries.maxOf { it.salesThousandsIdr }.toFloat().coerceAtLeast(1f)
                val slotWidth = size.width / barSeries.size
                val barWidth = (slotWidth * 0.54f).coerceAtMost(28.dp.toPx())
                barSeries.forEachIndexed { idx, pt ->
                    val barHeight = (pt.salesThousandsIdr / maxBar) * (size.height * 0.9f)
                    val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                    drawRoundRect(
                        color = if (idx == barSeries.size - 2) DamarSellerOrange else DamarSellerOrange.copy(alpha = 0.45f),
                        topLeft = Offset(left, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                barSeries.forEach { pt ->
                    Text(pt.dayLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun MetricMiniBox(title: String, value: String, trend: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(trend, style = MaterialTheme.typography.labelSmall, color = DamarSuccess, fontWeight = FontWeight.Bold)
            }
        }
    }
}
