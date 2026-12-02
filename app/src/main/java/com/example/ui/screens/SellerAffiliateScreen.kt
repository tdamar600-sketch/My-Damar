package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.ContentCopy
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AffiliateProductMetric
import com.example.ui.theme.DamarSellerOrange
import com.example.ui.theme.DamarSellerOrangeSoft
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.MonoTextStyle
import com.example.util.formatIdr
import com.example.viewmodel.MyDamarUiState

@Composable
fun SellerAffiliateScreen(
    uiState: MyDamarUiState,
    onFeedback: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val totalCommission = uiState.affiliateProducts.sumOf { it.earningsIdr }
    val totalClicks = uiState.affiliateProducts.sumOf { it.clicks }
    val totalOrders = uiState.affiliateProducts.sumOf { it.orders }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DamarSellerOrangeSoft,
            border = BorderStroke(1.dp, DamarSellerOrange.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Affiliate Marketing Analytics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DamarSellerOrange)
                Text("Pantau komisi afiliasi, klik tautan, konversi pesanan, dan produk performa terbaik.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Top 4 KPI Summary Cards with upward trend indicators
        BoxWithConstraints {
            val isWide = maxWidth >= 680.dp
            if (isWide) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AffiliateKpiCard("Total Commission", formatIdr(totalCommission), "+22.4%", Modifier.weight(1f))
                    AffiliateKpiCard("Link Clicks", "$totalClicks", "+14.8%", Modifier.weight(1f))
                    AffiliateKpiCard("Orders", "$totalOrders", "+19.2%", Modifier.weight(1f))
                    AffiliateKpiCard("Conversion Rate", "3.42%", "+0.8%", Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AffiliateKpiCard("Total Commission", formatIdr(totalCommission), "+22.4%", Modifier.weight(1f))
                        AffiliateKpiCard("Link Clicks", "$totalClicks", "+14.8%", Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AffiliateKpiCard("Orders", "$totalOrders", "+19.2%", Modifier.weight(1f))
                        AffiliateKpiCard("Conversion Rate", "3.42%", "+0.8%", Modifier.weight(1f))
                    }
                }
            }
        }

        // Top-Performing Products Data Table
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Top-Performing Affiliate Products", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                uiState.affiliateProducts.forEachIndexed { idx, prod ->
                    AffiliateProductRow(
                        product = prod,
                        onCopyLink = {
                            clipboard.setText(AnnotatedString("https://mydamar.id/aff/${prod.promoCode}"))
                            onFeedback("Link afiliasi '${prod.promoCode}' disalin!")
                        }
                    )
                    if (idx < uiState.affiliateProducts.lastIndex) {
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun AffiliateKpiCard(title: String, value: String, trend: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Surface(shape = RoundedCornerShape(6.dp), color = DamarSuccess.copy(alpha = 0.14f)) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = DamarSuccess, modifier = Modifier.size(12.dp))
                    Text(trend, style = MaterialTheme.typography.labelSmall, color = DamarSuccess, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AffiliateProductRow(
    product: AffiliateProductMetric,
    onCopyLink: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = product.thumbnailResId),
            contentDescription = product.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFF1F5F9))
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(product.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(6.dp), color = DamarSellerOrangeSoft) {
                    Text(
                        text = "Komisi ${product.commissionPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = DamarSellerOrange,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text("${product.clicks} Klik • ${product.orders} Order", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("Pendapatan: ${formatIdr(product.earningsIdr)}", style = MonoTextStyle, color = DamarSuccess, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onCopyLink,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier.testTag("aff_copy_${product.id}")
        ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = "Salin", modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text("Link", style = MaterialTheme.typography.labelSmall)
        }
    }
}
