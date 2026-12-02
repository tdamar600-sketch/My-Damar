package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SuperAppSeedData
import com.example.model.DigitalServiceProduct
import com.example.model.ServiceGroupCategory
import com.example.ui.components.ServicePlatformLogo
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarNavy
import com.example.ui.theme.DamarTeal
import com.example.util.formatIdr
import com.example.viewmodel.MyDamarUiState

@Composable
fun ServicesHubScreen(
    uiState: MyDamarUiState,
    onPayDigitalService: (DigitalServiceProduct, String, Long) -> Unit,
    onBrowseDesignServices: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<ServiceGroupCategory?>(null) }
    var serviceSearchQuery by remember { mutableStateOf("") }
    var activeService by remember { mutableStateOf<DigitalServiceProduct?>(null) }

    val groupsToDisplay = if (selectedCategory == null) {
        ServiceGroupCategory.entries
    } else {
        listOf(selectedCategory!!)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 900.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DamarNavy
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ekosistem Pembayaran & Layanan",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Saldo Dompet: ${formatIdr(uiState.walletBalanceIdr)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = DamarAmber,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = serviceSearchQuery,
                    onValueChange = { serviceSearchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("services_search_input"),
                    placeholder = { Text("Cari pulsa, PLN, BPJS, tiket kereta, emas, zakat...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Cari Layanan") },
                    trailingIcon = {
                        if (serviceSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { serviceSearchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = DamarAmber
                    )
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Semua Layanan") }
                    )
                    ServiceGroupCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            val query = serviceSearchQuery.trim().lowercase()
            val matchedGroups = groupsToDisplay.mapNotNull { group ->
                val itemsInGroup = SuperAppSeedData.digitalServices.filter {
                    it.group == group && (query.isEmpty() || it.name.lowercase().contains(query) || it.group.label.lowercase().contains(query))
                }
                if (itemsInGroup.isEmpty()) null else group to itemsInGroup
            }

            if (matchedGroups.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                        Text("Layanan '$serviceSearchQuery' tidak ditemukan", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            matchedGroups.forEach { (group, itemsInGroup) ->
                val groupIcon = iconForServiceGroup(group)
                val accent = accentForServiceGroup(group)

                item(key = "header_${group.name}") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(groupIcon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                        Text(
                            text = "${group.label} (${itemsInGroup.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val rows = itemsInGroup.chunked(3)
                items(rows.size, key = { idx -> "row_${group.name}_$idx" }) { idx ->
                    val rowItems = rows[idx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { service ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("service_tile_${service.id}")
                                    .clickable {
                                        if (service.id == "srv_jasa") {
                                            onBrowseDesignServices()
                                        } else {
                                            activeService = service
                                        }
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ServicePlatformLogo(
                                        serviceId = service.id,
                                        size = 44.dp
                                    )
                                    Text(
                                        text = service.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    activeService?.let { product ->
        DigitalServiceCheckoutDialog(
            product = product,
            walletBalanceIdr = uiState.walletBalanceIdr,
            onDismiss = { activeService = null },
            onConfirmPay = { target, amount ->
                onPayDigitalService(product, target, amount)
                activeService = null
            }
        )
    }
}

@Composable
private fun DigitalServiceCheckoutDialog(
    product: DigitalServiceProduct,
    walletBalanceIdr: Long,
    onDismiss: () -> Unit,
    onConfirmPay: (String, Long) -> Unit
) {
    var targetInput by remember(product.id) { mutableStateOf("") }
    var selectedNominal by remember(product.id) {
        mutableLongStateOf(product.quickAmounts.firstOrNull() ?: 50_000L)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ServicePlatformLogo(serviceId = product.id, size = 40.dp)
                Column {
                    Text(product.name, fontWeight = FontWeight.Bold)
                    Text(
                        text = product.group.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = DamarTeal
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { targetInput = it },
                    label = { Text(product.inputLabel) },
                    placeholder = { Text(product.inputHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Pilih Nominal:", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    product.quickAmounts.forEach { amt ->
                        FilterChip(
                            selected = selectedNominal == amt,
                            onClick = { selectedNominal = amt },
                            label = { Text(formatIdr(amt)) }
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Biaya Admin: ${formatIdr(product.baseAdminFeeIdr)}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Total Bayar: ${formatIdr(selectedNominal + product.baseAdminFeeIdr)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Saldo Dompet: ${formatIdr(walletBalanceIdr)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmPay(targetInput.ifBlank { product.inputHint }, selectedNominal) },
                colors = ButtonDefaults.buttonColors(containerColor = DamarNavy, contentColor = Color.White)
            ) {
                Text("Bayar Sekarang")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

private fun iconForServiceGroup(group: ServiceGroupCategory): ImageVector = when (group) {
    ServiceGroupCategory.PEMBAYARAN -> Icons.Rounded.Payments
    ServiceGroupCategory.TAGIHAN -> Icons.Rounded.Receipt
    ServiceGroupCategory.PEMERINTAH -> Icons.Rounded.AccountBalance
    ServiceGroupCategory.TRANSPORTASI -> Icons.Rounded.DirectionsCar
    ServiceGroupCategory.KEUANGAN -> Icons.Rounded.Savings
    ServiceGroupCategory.LAYANAN -> Icons.Rounded.DesignServices
}

private fun accentForServiceGroup(group: ServiceGroupCategory): Color = when (group) {
    ServiceGroupCategory.PEMBAYARAN -> DamarAmber
    ServiceGroupCategory.TAGIHAN -> DamarNavy
    ServiceGroupCategory.PEMERINTAH -> DamarTeal
    ServiceGroupCategory.TRANSPORTASI -> Color(0xFF2563EB)
    ServiceGroupCategory.KEUANGAN -> Color(0xFF059669)
    ServiceGroupCategory.LAYANAN -> DamarAmber
}
