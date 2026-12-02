package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MyDamarSeedData
import com.example.model.CartItem
import com.example.model.CourierOption
import com.example.model.ListingType
import com.example.model.PaymentMethod
import com.example.ui.components.CourierBrandLogo
import com.example.ui.components.EscrowShieldBanner
import com.example.ui.components.PaymentBrandLogo
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarNavy
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.DamarTeal
import com.example.util.DamarPermissionHelper
import com.example.util.formatIdr
import com.example.util.formatWeightKg
import com.example.viewmodel.MyDamarUiState

@Composable
fun CartCheckoutScreen(
    uiState: MyDamarUiState,
    onToggleSelect: (String) -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onSelectCourier: (CourierOption) -> Unit,
    onSelectPayment: (PaymentMethod) -> Unit,
    onSelectDeal: (String?) -> Unit,
    onOpenDealsTab: () -> Unit,
    onDetectShippingCity: (String) -> Unit,
    onCheckout: () -> Unit,
    onBrowseHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onDetectShippingCity(DamarPermissionHelper.resolveApproximateCityLabel(context))
        } else {
            onDetectShippingCity("Jakarta Selatan (Manual)")
        }
    }
    if (uiState.cartItems.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(56.dp)
                )
                Text(
                    text = "Keranjang Terpadu Masih Kosong",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Gabungkan produk fisik dan jasa desain dalam satu checkout dengan proteksi Escrow.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onBrowseHome) {
                    Text("Jelajahi Katalog")
                }
            }
        }
        return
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Keranjang & Checkout Terpadu",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Otomatis memisahkan pengiriman kurir fisik & pengiriman digital dalam 1 pembayaran.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // GROUP 1: PHYSICAL LOGISTICS
            if (uiState.physicalCartItems.isNotEmpty()) {
                item {
                    GroupHeader(
                        icon = Icons.Rounded.LocalShipping,
                        title = "Pengiriman Kurir (Produk Fisik)",
                        badge = "Total Berat ${formatWeightKg(uiState.totalPhysicalWeightGrams)}",
                        accent = DamarAmber
                    )
                }

                items(uiState.physicalCartItems, key = { it.id }) { cartItem ->
                    CartItemRow(
                        cartItem = cartItem,
                        onToggleSelect = { onToggleSelect(cartItem.id) },
                        onUpdateQuantity = { delta -> onUpdateQuantity(cartItem.id, delta) }
                    )
                }

                // Courier Selector
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Pilih Kurir Pengiriman (Cek Ongkir Otomatis)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tujuan: ${uiState.shippingDestinationCity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        if (DamarPermissionHelper.isCoarseLocationGranted(context)) {
                                            onDetectShippingCity(
                                                DamarPermissionHelper.resolveApproximateCityLabel(context)
                                            )
                                        } else {
                                            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("detect_city_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.MyLocation,
                                        contentDescription = "Deteksi Kota",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Deteksi Kota", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            MyDamarSeedData.couriers.forEach { courier ->
                                val isPicked = uiState.selectedCourier.code == courier.code
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectCourier(courier) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        RadioButton(
                                            selected = isPicked,
                                            onClick = { onSelectCourier(courier) }
                                        )
                                        CourierBrandLogo(courierCode = courier.code)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "${courier.name} • ${courier.serviceName}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "Estimasi ${courier.etdDays} • ${formatIdr(courier.ratePerKgIdr)}/kg",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (isPicked) {
                                        Text(
                                            text = formatIdr(uiState.shippingCostIdr),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DamarAmber,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // GROUP 2: DIGITAL DESIGN SERVICES
            if (uiState.designCartItems.isNotEmpty()) {
                item {
                    GroupHeader(
                        icon = Icons.Rounded.DesignServices,
                        title = "Pengiriman Digital (Jasa Desain)",
                        badge = "Cloud CDN • Tanpa Ongkir",
                        accent = DamarTeal
                    )
                }

                items(uiState.designCartItems, key = { it.id }) { cartItem ->
                    CartItemRow(
                        cartItem = cartItem,
                        onToggleSelect = { onToggleSelect(cartItem.id) },
                        onUpdateQuantity = { delta -> onUpdateQuantity(cartItem.id, delta) }
                    )
                }
            }

            // Payment Gateway Selector
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Payment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Gateway Pembayaran & Escrow",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        MyDamarSeedData.paymentMethods.forEach { method ->
                            val isSelected = uiState.selectedPaymentMethod.id == method.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectPayment(method) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { onSelectPayment(method) }
                                    )
                                    PaymentBrandLogo(methodIdOrName = method.id)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = method.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        val extraSubtitle = if (method.id == "pay_wallet") {
                                            "${method.subtitle} • Saldo: ${formatIdr(uiState.walletBalanceIdr)}"
                                        } else {
                                            method.subtitle
                                        }
                                        Text(
                                            text = extraSubtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = if (method.feeIdr == 0L) "Gratis" else formatIdr(method.feeIdr),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (method.feeIdr == 0L) DamarSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Voucher & Deals Selector
            item {
                val claimedDeals = uiState.deals.filter { it.isClaimed }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = DamarAmber)
                                Text("Voucher My Damar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = onOpenDealsTab) {
                                Text(if (claimedDeals.isEmpty()) "Klaim Deals →" else "Lihat Deals")
                            }
                        }
                        if (claimedDeals.isEmpty()) {
                            Text(
                                text = "Belum ada voucher terklaim. Klaim di menu Live & Deals untuk hemat hingga Rp150.000.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                claimedDeals.forEach { deal ->
                                    val isSelected = uiState.selectedCheckoutDealId == deal.id
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onSelectDeal(deal.id) },
                                        label = { Text("${deal.code} (${deal.discountLabel})") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Summary + Pay Button
            item {
                EscrowShieldBanner()
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryLine("Subtotal Produk & Jasa", formatIdr(uiState.itemsSubtotalIdr))
                        SummaryLine("Ongkos Kirim (${uiState.selectedCourier.name})", formatIdr(uiState.shippingCostIdr))
                        SummaryLine("Biaya Gateway Pembayaran", formatIdr(uiState.paymentFeeIdr))
                        if (uiState.voucherDiscountIdr > 0L) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Diskon Voucher Terpasang",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DamarSuccess
                                )
                                Text(
                                    text = "-${formatIdr(uiState.voucherDiscountIdr)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DamarSuccess,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Pembayaran Escrow",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatIdr(uiState.grandTotalIdr),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = DamarAmber
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        Button(
                            onClick = onCheckout,
                            enabled = uiState.itemsSubtotalIdr > 0L,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DamarNavy,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("checkout_pay_button")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Bayar Sekarang • ${formatIdr(uiState.grandTotalIdr)}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    badge: String,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = accent.copy(alpha = 0.14f)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun CartItemRow(
    cartItem: CartItem,
    onToggleSelect: () -> Unit,
    onUpdateQuantity: (Int) -> Unit
) {
    val isDesign = cartItem.item.type == ListingType.DESIGN_SERVICE
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = cartItem.isSelected,
                onCheckedChange = { onToggleSelect() }
            )
            Image(
                painter = painterResource(id = cartItem.item.imageResId),
                contentDescription = cartItem.item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = cartItem.item.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!isDesign) {
                    Text(
                        text = "${cartItem.selectedVariant?.label ?: "Reguler"} • ${formatWeightKg(cartItem.totalWeightGrams)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Paket ${cartItem.selectedPackage?.tier?.label ?: "Pro"} • Brand: ${cartItem.designBrief?.brandName ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DamarTeal,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = DamarSuccess,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${cartItem.selectedPackage?.revisionLimit ?: 3}x Revisi • ${cartItem.designBrief?.dimensions ?: ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!cartItem.designBrief?.colorPalette.isNullOrEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            cartItem.designBrief?.colorPalette?.forEach { hex ->
                                val parsed = runCatching {
                                    Color(android.graphics.Color.parseColor(hex))
                                }.getOrDefault(DamarNavy)
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(parsed)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatIdr(cartItem.totalPriceIdr),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (!isDesign) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onUpdateQuantity(-1) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Kurang", modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "${cartItem.quantity}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { onUpdateQuantity(1) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Tambah", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
