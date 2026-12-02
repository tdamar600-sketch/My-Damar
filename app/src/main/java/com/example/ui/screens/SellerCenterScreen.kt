package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.EscrowStatus
import com.example.model.ListingType
import com.example.model.SellerSectionTab
import com.example.ui.components.Tier4ServerBadge
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarNavy
import com.example.ui.theme.DamarSellerOrange
import com.example.ui.theme.DamarSellerOrangeDark
import com.example.ui.theme.DamarSellerOrangeSoft
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.DamarTeal
import com.example.util.formatIdr
import com.example.viewmodel.MyDamarUiState

@Composable
fun SellerCenterScreen(
    uiState: MyDamarUiState,
    onAdjustStock: (String, String, Int) -> Unit,
    onPublishListing: (ListingType, String, Long, String, Int) -> Unit,
    onDeliverDesignPreview: (String) -> Unit,
    onShipPhysicalOrder: (String) -> Unit,
    onWithdrawBalance: (Long) -> Unit,
    onOpenKyc: (String) -> Unit,
    onToggleLivePin: (String) -> Unit,
    onToggleLiveVoucher: (String) -> Unit,
    onBroadcastLiveVoucher: (String) -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(SellerSectionTab.DASHBOARD) }
    var productCatalogSubTab by remember { mutableIntStateOf(0) }
    var showPublishDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    val stats = uiState.sellerStats

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                SellerSidebarNav(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it }
                )
                VerticalDivider()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 980.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        sellerTabBody(
                            selectedTab = selectedTab,
                            productSubTab = productCatalogSubTab,
                            onProductSubTabChange = { productCatalogSubTab = it },
                            uiState = uiState,
                            onSelectTab = { selectedTab = it },
                            onOpenWithdraw = { showWithdrawDialog = true },
                            onOpenPublish = { showPublishDialog = true },
                            onAdjustStock = onAdjustStock,
                            onDeliverDesignPreview = onDeliverDesignPreview,
                            onShipPhysicalOrder = onShipPhysicalOrder,
                            onOpenKyc = onOpenKyc,
                            onToggleLivePin = onToggleLivePin,
                            onToggleLiveVoucher = onToggleLiveVoucher,
                            onBroadcastLiveVoucher = onBroadcastLiveVoucher,
                            onFeedback = onFeedback
                        )
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                SellerMobileTopTabs(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it }
                )
                HorizontalDivider()
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    sellerTabBody(
                        selectedTab = selectedTab,
                        productSubTab = productCatalogSubTab,
                        onProductSubTabChange = { productCatalogSubTab = it },
                        uiState = uiState,
                        onSelectTab = { selectedTab = it },
                        onOpenWithdraw = { showWithdrawDialog = true },
                        onOpenPublish = { showPublishDialog = true },
                        onAdjustStock = onAdjustStock,
                        onDeliverDesignPreview = onDeliverDesignPreview,
                        onShipPhysicalOrder = onShipPhysicalOrder,
                        onOpenKyc = onOpenKyc,
                        onToggleLivePin = onToggleLivePin,
                        onToggleLiveVoucher = onToggleLiveVoucher,
                        onBroadcastLiveVoucher = onBroadcastLiveVoucher,
                        onFeedback = onFeedback
                    )
                }
            }
        }
    }

    if (showPublishDialog) {
        PublishListingDialog(
            onDismiss = { showPublishDialog = false },
            onPublish = { type, title, price, category, stockOrRev ->
                onPublishListing(type, title, price, category, stockOrRev)
                showPublishDialog = false
            }
        )
    }

    if (showWithdrawDialog) {
        var amountStr by remember { mutableStateOf("1000000") }
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            title = { Text("Tarik Saldo Mitra") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tier4ServerBadge(label = "Dilindungi Pertanyaan Keamanan & Perangkat Tepercaya")
                    Text(
                        text = "Saldo tersedia: ${formatIdr(stats.availableBalanceIdr)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Nominal Penarikan (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onWithdrawBalance(amountStr.toLongOrNull() ?: 0L)
                        showWithdrawDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DamarSellerOrange, contentColor = Color.White)
                ) {
                    Text("Tarik ke BCA")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawDialog = false }) { Text("Batal") }
            }
        )
    }
}

private fun SellerSectionTab.iconVector(): ImageVector = when (this) {
    SellerSectionTab.DASHBOARD -> Icons.Rounded.Dashboard
    SellerSectionTab.ORDERS -> Icons.Rounded.ReceiptLong
    SellerSectionTab.PRODUCTS -> Icons.Rounded.Inventory2
    SellerSectionTab.FINANCE -> Icons.Rounded.AccountBalanceWallet
    SellerSectionTab.MARKETING -> Icons.Rounded.Campaign
    SellerSectionTab.LIVE_STUDIO -> Icons.Rounded.LiveTv
}

@Composable
private fun SellerSidebarNav(
    selectedTab: SellerSectionTab,
    onSelectTab: (SellerSectionTab) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .width(196.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DamarSellerOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Storefront, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text("Seller Centre", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = DamarSellerOrange)
                    Text("My Damar Mitra", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            HorizontalDivider(modifier = Modifier.padding(bottom = 4.dp))

            SellerSectionTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) DamarSellerOrangeSoft else Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag("seller_nav_${tab.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = tab.iconVector(),
                            contentDescription = tab.label,
                            tint = if (selected) DamarSellerOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) DamarSellerOrange else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerMobileTopTabs(
    selectedTab: SellerSectionTab,
    onSelectTab: (SellerSectionTab) -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SellerSectionTab.entries, key = { it.name }) { tab ->
                val selected = tab == selectedTab
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) DamarSellerOrange else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag("seller_nav_${tab.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = tab.iconVector(),
                            contentDescription = tab.label,
                            tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

private fun LazyListScope.sellerTabBody(
    selectedTab: SellerSectionTab,
    productSubTab: Int,
    onProductSubTabChange: (Int) -> Unit,
    uiState: MyDamarUiState,
    onSelectTab: (SellerSectionTab) -> Unit,
    onOpenWithdraw: () -> Unit,
    onOpenPublish: () -> Unit,
    onAdjustStock: (String, String, Int) -> Unit,
    onDeliverDesignPreview: (String) -> Unit,
    onShipPhysicalOrder: (String) -> Unit,
    onOpenKyc: (String) -> Unit,
    onToggleLivePin: (String) -> Unit,
    onToggleLiveVoucher: (String) -> Unit,
    onBroadcastLiveVoucher: (String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val physicalCatalog = uiState.listings.filter { it.type == ListingType.PHYSICAL_PRODUCT }
    val designCatalog = uiState.listings.filter { it.type == ListingType.DESIGN_SERVICE }

    when (selectedTab) {
        SellerSectionTab.DASHBOARD -> {
            item {
                SellerDashboardOverview(
                    uiState = uiState,
                    onNavigateTab = onSelectTab,
                    onOpenWithdraw = onOpenWithdraw,
                    onOpenPublish = onOpenPublish,
                    onOpenKyc = onOpenKyc
                )
            }
        }

        SellerSectionTab.ORDERS -> {
            item {
                KycGateCard(uiState = uiState, onOpenKyc = onOpenKyc)
            }
            items(uiState.orders, key = { "seller_${it.orderId}" }) { order ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(order.orderId, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(order.escrowStatus.label, style = MaterialTheme.typography.labelSmall, color = DamarSellerOrange, fontWeight = FontWeight.Bold)
                        }
                        Text(order.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Nilai Escrow: ${formatIdr(order.totalPaidIdr)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (order.itemType == ListingType.DESIGN_SERVICE &&
                            order.escrowStatus == EscrowStatus.REVISION_REQUESTED
                        ) {
                            Button(
                                onClick = { onDeliverDesignPreview(order.orderId) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DamarTeal, contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Unggah Pratinjau Revisi (Watermark)")
                            }
                        } else if (order.itemType == ListingType.PHYSICAL_PRODUCT &&
                            order.escrowStatus == EscrowStatus.HELD_IN_ESCROW
                        ) {
                            Button(
                                onClick = { onShipPhysicalOrder(order.orderId) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DamarSellerOrange, contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth().testTag("seller_ship_${order.orderId}")
                            ) {
                                Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Serahkan ke Kurir (${order.courierName ?: "Ekspedisi"})")
                            }
                        }
                    }
                }
            }
        }

        SellerSectionTab.PRODUCTS -> {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = productSubTab == 0,
                            onClick = { onProductSubTabChange(0) },
                            label = { Text("Fisik (${physicalCatalog.size})") }
                        )
                        FilterChip(
                            selected = productSubTab == 1,
                            onClick = { onProductSubTabChange(1) },
                            label = { Text("Jasa (${designCatalog.size})") }
                        )
                    }
                    Button(
                        onClick = onOpenPublish,
                        colors = ButtonDefaults.buttonColors(containerColor = DamarSellerOrange, contentColor = Color.White),
                        modifier = Modifier.testTag("seller_add_listing_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Tambah Item")
                    }
                }
            }
            if (productSubTab == 0) {
                items(physicalCatalog, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = DamarSellerOrange, modifier = Modifier.size(18.dp))
                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            item.physicalVariants.forEach { variant ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${variant.label} • ${formatIdr(item.priceIdr + variant.priceDeltaIdr)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onAdjustStock(item.id, variant.id, -1) }) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Kurangi Stok", modifier = Modifier.size(18.dp))
                                        }
                                        Text(
                                            text = "Stok: ${variant.stock}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (variant.stock > 0) DamarSuccess else MaterialTheme.colorScheme.error
                                        )
                                        IconButton(onClick = { onAdjustStock(item.id, variant.id, 1) }) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Tambah Stok", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                items(designCatalog, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.DesignServices, contentDescription = null, tint = DamarTeal, modifier = Modifier.size(18.dp))
                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            item.servicePackages.forEach { pkg ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${pkg.tier.label} • ${pkg.title} (${pkg.revisionLimit}x revisi)", style = MaterialTheme.typography.bodySmall)
                                    Text(formatIdr(pkg.priceIdr), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DamarTeal)
                                }
                            }
                        }
                    }
                }
            }
        }

        SellerSectionTab.FINANCE -> {
            item {
                val stats = uiState.sellerStats
                Surface(shape = RoundedCornerShape(18.dp), color = Color.Transparent) {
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
                        Text("Keuangan & Rekening Toko", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Saldo Dapat Ditarik", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                                Text(formatIdr(stats.availableBalanceIdr), style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dana Escrow", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                                Text(formatIdr(stats.pendingEscrowIdr), style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFE4D6), fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            onClick = onOpenWithdraw,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = DamarSellerOrange),
                            modifier = Modifier.fillMaxWidth().testTag("seller_withdraw_button")
                        ) {
                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tarik Saldo Mitra", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item {
                KycGateCard(uiState = uiState, onOpenKyc = onOpenKyc)
            }
        }

        SellerSectionTab.MARKETING -> {
            item {
                SellerAffiliateScreen(uiState = uiState, onFeedback = onFeedback)
            }
        }

        SellerSectionTab.LIVE_STUDIO -> {
            item {
                SellerLiveStudioScreen(
                    uiState = uiState,
                    onTogglePinProduct = onToggleLivePin,
                    onToggleVoucher = onToggleLiveVoucher,
                    onBroadcastVoucher = onBroadcastLiveVoucher
                )
            }
        }
    }
}

@Composable
private fun KycGateCard(
    uiState: MyDamarUiState,
    onOpenKyc: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (uiState.kycProfile.isSellerRegistered) DamarSuccess.copy(alpha = 0.1f) else DamarAmber.copy(alpha = 0.12f),
        border = BorderStroke(
            1.dp,
            if (uiState.kycProfile.isSellerRegistered) DamarSuccess.copy(alpha = 0.45f) else DamarAmber.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (uiState.kycProfile.isSellerRegistered)
                        "Akun Penjual Terverifikasi KYC (${uiState.kycProfile.documentType.label})"
                    else
                        "Registrasi Akun Penjual Wajib KYC (KTP/KITAS)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (uiState.kycProfile.isSellerRegistered)
                        "Terdaftar a.n. ${uiState.kycProfile.fullNameOnId} • Proteksi Server Tier 4"
                    else
                        "Lengkapi verifikasi KTP atau KITAS untuk mengaktifkan pencairan saldo & status toko resmi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!uiState.kycProfile.isSellerRegistered) {
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onOpenKyc("Registrasi Akun Penjual (Wajib KTP/KITAS)") },
                    colors = ButtonDefaults.buttonColors(containerColor = DamarNavy, contentColor = Color.White),
                    modifier = Modifier.testTag("seller_kyc_button")
                ) {
                    Text("Daftar KYC")
                }
            }
        }
    }
}

@Composable
private fun PublishListingDialog(
    onDismiss: () -> Unit,
    onPublish: (ListingType, String, Long, String, Int) -> Unit
) {
    var selectedType by remember { mutableStateOf(ListingType.PHYSICAL_PRODUCT) }
    var title by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("250000") }
    var category by remember { mutableStateOf("") }
    var qtyStr by remember { mutableStateOf("10") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Produk / Jasa Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedType == ListingType.PHYSICAL_PRODUCT,
                        onClick = { selectedType = ListingType.PHYSICAL_PRODUCT },
                        label = { Text("Produk Fisik") }
                    )
                    FilterChip(
                        selected = selectedType == ListingType.DESIGN_SERVICE,
                        onClick = { selectedType = ListingType.DESIGN_SERVICE },
                        label = { Text("Jasa Desain") }
                    )
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nama Produk atau Layanan") }, singleLine = true)
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Kategori") },
                    placeholder = { Text(if (selectedType == ListingType.PHYSICAL_PRODUCT) "Kriya" else "Branding") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it.filter { c -> c.isDigit() } },
                    label = { Text("Harga (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = qtyStr,
                    onValueChange = { qtyStr = it.filter { c -> c.isDigit() } },
                    label = { Text(if (selectedType == ListingType.PHYSICAL_PRODUCT) "Stok Awal" else "Kuota Revisi") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onPublish(
                        selectedType,
                        title,
                        priceStr.toLongOrNull() ?: 250_000L,
                        category,
                        qtyStr.toIntOrNull() ?: 5
                    )
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DamarSellerOrange, contentColor = Color.White)
            ) {
                Text("Publikasikan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
