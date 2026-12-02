package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MarketplaceItem
import com.example.ui.components.EscrowShieldBanner
import com.example.ui.components.MarketplaceItemCard
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarGoldBright
import com.example.ui.theme.DamarNavy
import com.example.ui.theme.DamarTeal
import com.example.util.formatIdr
import com.example.viewmodel.CatalogFilter
import com.example.viewmodel.MyDamarUiState

@Composable
fun HomeScreen(
    uiState: MyDamarUiState,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (CatalogFilter) -> Unit,
    onItemClick: (String) -> Unit,
    onOpenLiveDeals: () -> Unit,
    onOpenServices: () -> Unit,
    onOpenSellerCenter: () -> Unit,
    onOpenAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val flashItems = uiState.listings.filter { it.isFlashSale }
    val hours = uiState.flashCountdownSeconds / 3600
    val mins = (uiState.flashCountdownSeconds % 3600) / 60
    val secs = uiState.flashCountdownSeconds % 60
    val countdownText = "%02d:%02d:%02d".format(hours, mins, secs)

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val columns = when {
            maxWidth >= 900.dp -> 3
            maxWidth >= 600.dp -> 2
            else -> 2
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1080.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Bar
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_search_input"),
                    placeholder = {
                        Text("Cari produk kriya, jasa logo, UI/UX, atau studio...")
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = "Cari")
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = DamarAmber,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }

            // Dynamic Hero Promo Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(190.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onSelectFilter(CatalogFilter.DESIGN) }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner_1796229264896),
                        contentDescription = "Banner Promo My Damar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        DamarNavy.copy(alpha = 0.92f),
                                        DamarNavy.copy(alpha = 0.55f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = DamarGoldBright.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, DamarGoldBright.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "DUAL-MARKETPLACE TERPADU",
                                style = MaterialTheme.typography.labelSmall,
                                color = DamarGoldBright,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Belanja Barang Kurasi &\nPesan Jasa Desain Pro",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "1 Checkout • Proteksi Escrow & Revisi Terjamin",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onSelectFilter(CatalogFilter.PHYSICAL) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DamarAmber,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Produk Fisik", style = MaterialTheme.typography.labelMedium)
                            }
                            Surface(
                                onClick = { onSelectFilter(CatalogFilter.DESIGN) },
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = "Jasa Desain",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Category Filter Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CatalogFilter.entries.forEach { filter ->
                        val icon = when (filter) {
                            CatalogFilter.ALL -> Icons.Rounded.GridView
                            CatalogFilter.PHYSICAL -> Icons.Rounded.Inventory2
                            CatalogFilter.DESIGN -> Icons.Rounded.DesignServices
                            CatalogFilter.FLASH -> Icons.Rounded.Bolt
                        }
                        FilterChip(
                            selected = uiState.activeFilter == filter,
                            onClick = { onSelectFilter(filter) },
                            modifier = Modifier.testTag("filter_${filter.name}"),
                            leadingIcon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DamarNavy,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = DamarGoldBright
                            )
                        )
                    }
                }
            }

            // Super-App Quick Ecosystem Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HomeShortcutChip(
                        icon = Icons.Rounded.LiveTv,
                        label = "Deals & Live",
                        accent = Color(0xFFDC2626),
                        onClick = onOpenLiveDeals,
                        modifier = Modifier.weight(1f)
                    )
                    HomeShortcutChip(
                        icon = Icons.Rounded.Payments,
                        label = "Tagihan & Gov",
                        accent = DamarTeal,
                        onClick = onOpenServices,
                        modifier = Modifier.weight(1f)
                    )
                    HomeShortcutChip(
                        icon = Icons.Rounded.Storefront,
                        label = "Mitra Toko",
                        accent = DamarAmber,
                        onClick = onOpenSellerCenter,
                        modifier = Modifier.weight(1f)
                    )
                    HomeShortcutChip(
                        icon = if (uiState.currentUser == null) Icons.Rounded.Login else Icons.Rounded.AccountBalanceWallet,
                        label = if (uiState.currentUser == null) "Masuk/Daftar" else "Dompet",
                        accent = DamarNavy,
                        onClick = onOpenAuth,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Escrow Trust Banner
            item {
                EscrowShieldBanner(
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Flash Sale Horizontal Section
            if (flashItems.isNotEmpty() && uiState.searchQuery.isEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = DamarAmber
                                )
                                Text(
                                    text = "Flash Sale My Damar",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DamarNavy
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = DamarGoldBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = countdownText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(flashItems, key = { "flash_${it.id}" }) { item ->
                                FlashSaleMiniCard(
                                    item = item,
                                    onClick = { onItemClick(item.id) }
                                )
                            }
                        }
                    }
                }
            }

            // Recommended Dual-Marketplace Grid Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.activeFilter == CatalogFilter.ALL)
                            "Rekomendasi Pilihan (${uiState.filteredListings.size})"
                        else
                            "${uiState.activeFilter.label} (${uiState.filteredListings.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Barang & Jasa",
                        style = MaterialTheme.typography.labelMedium,
                        color = DamarTeal,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Adaptive Multi-Column Rows inside LazyColumn
            val rows = uiState.filteredListings.chunked(columns)
            if (rows.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Tidak ada item yang cocok",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Coba kata kunci lain atau pilih kategori Semua.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(rows) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            MarketplaceItemCard(
                                item = item,
                                onClick = { onItemClick(item.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashSaleMiniCard(
    item: MarketplaceItem,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(178.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, DamarAmber.copy(alpha = 0.4f)),
        tonalElevation = 2.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                Image(
                    painter = painterResource(id = item.imageResId),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(bottomEnd = 8.dp),
                    color = DamarAmber,
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = "HEMAT ${item.flashDiscountPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatIdr(item.priceIdr),
                    style = MaterialTheme.typography.titleSmall,
                    color = DamarAmber,
                    fontWeight = FontWeight.Bold
                )
                if (item.originalPriceIdr != null) {
                    Text(
                        text = formatIdr(item.originalPriceIdr),
                        style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeShortcutChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

