package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.model.AccountPreferences
import com.example.model.KycStatus
import com.example.ui.components.AuthMethodLogo
import com.example.ui.components.Tier4ServerBadge
import com.example.util.formatIdr
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarError
import com.example.ui.theme.DamarGoldBright
import com.example.ui.theme.DamarNavy
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.DamarTeal
import com.example.viewmodel.MyDamarUiState

@Composable
fun AccountProfileScreen(
    uiState: MyDamarUiState,
    onOpenAuth: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onOpenSellerCenter: () -> Unit,
    onOpenActivityOrders: () -> Unit,
    onOpenFinanceServices: () -> Unit,
    onTopUpWallet: (Long, String) -> Unit,
    onWithdrawWallet: (Long, String) -> Unit,
    onOpenKyc: (String) -> Unit,
    onUpdateSecurityQuestion: (String, String) -> String?,
    onRequestAddTrustedDevice: (String, String) -> String?,
    onRequestRevokeTrustedDevice: (String) -> Unit,
    onSendCsMessage: (String) -> Unit,
    onUpdatePrefs: ((AccountPreferences) -> AccountPreferences) -> Unit,
    onUpdatePassword: (String) -> String?,
    onAddAddress: (String, String, String, String) -> Unit,
    onSetPrimaryAddress: (String) -> Unit,
    onAddBankCard: (String, String, String, String) -> Unit,
    onUnblockUser: (String) -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenArchitecture: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSheet by remember { mutableStateOf<AccountSheetType?>(null) }
    val user = uiState.currentUser
    val kycVerified = uiState.kycProfile.status == KycStatus.VERIFIED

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
            // 1. Profile Akun Header
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(listOf(DamarNavy, Color(0xFF1D3557))),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (user != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(DamarGoldBright),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = user.fullName.take(2).uppercase(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = DamarNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(user.fullName, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = DamarGoldBright, modifier = Modifier.size(16.dp))
                                    }
                                    Text("${user.email} • ${user.phone}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AuthMethodLogo(methodName = user.authMethod.name, size = 14.dp)
                                        Text("Masuk via ${user.authMethod.label} • ${uiState.accountPreferences.languageCode}", style = MaterialTheme.typography.labelSmall, color = DamarGoldBright)
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenKyc("Verifikasi KTP / KITAS untuk MyDamarPay Plus & Penjual") }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (kycVerified) "KYC ${uiState.kycProfile.documentType.label} Aktif • Tier 4 (${uiState.trustedDevices.size}/3 Perangkat)"
                                        else "KYC KTP/KITAS Belum Aktif • Tap untuk Verifikasi →",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (kycVerified) DamarGoldBright else Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onOpenAuth(false) },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.weight(1f).testTag("account_switch_button")
                                ) {
                                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Ganti Akun")
                                }
                                Button(
                                    onClick = onOpenSellerCenter,
                                    colors = ButtonDefaults.buttonColors(containerColor = DamarAmber, contentColor = Color.White),
                                    modifier = Modifier.weight(1f).testTag("account_seller_button")
                                ) {
                                    Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Mitra Toko")
                                }
                            }
                        } else {
                            Text("Belum Masuk Akun", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Masuk atau registrasi dengan Nomor Telepon, Email, atau Google + MFA Tier 4.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onOpenAuth(false) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DamarAmber, contentColor = Color.White),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Masuk")
                                }
                                OutlinedButton(
                                    onClick = { onOpenAuth(true) },
                                    border = BorderStroke(1.dp, Color.White),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Registrasi")
                                }
                            }
                        }
                    }
                }
            }

            // 2. Dompet Saya (MyDamarPay Plus) & Keuangan
            item {
                Tier4ServerBadge()
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f).clickable { activeSheet = AccountSheetType.WALLET_TOPUP }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = DamarAmber, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (uiState.kycProfile.isMyDamarPayPlusActive) "MyDamarPay Plus" else "Dompet Saya",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(formatIdr(uiState.walletBalanceIdr), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (uiState.kycProfile.isMyDamarPayPlusActive) "${uiState.damarCoins} Koin • Tarik/Top Up →"
                                else "Aktivasi Plus (KYC) / Top Up →",
                                style = MaterialTheme.typography.labelSmall,
                                color = DamarTeal
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f).clickable(onClick = onOpenFinanceServices)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Savings, contentDescription = null, tint = DamarSuccess, modifier = Modifier.size(18.dp))
                                Text("Keuangan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Text("${String.format("%.2f", uiState.goldSavingsGrams)} gr Emas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Investasi: ${formatIdr(uiState.smartInvestmentIdr)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // 3. Aktivitas Saya & Customer Service
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        AccountMenuRow(
                            icon = Icons.Rounded.History,
                            title = "Aktivitas Saya",
                            subtitle = "${uiState.orders.size} Pesanan Marketplace • ${uiState.digitalTransactions.size} Tagihan Digital",
                            onClick = onOpenActivityOrders
                        )
                        HorizontalDivider()
                        AccountMenuRow(
                            icon = Icons.Rounded.SupportAgent,
                            title = "Customer Service",
                            subtitle = "Bantuan langsung 24/7 & tiket kendala pesanan",
                            onClick = { activeSheet = AccountSheetType.CUSTOMER_SERVICE }
                        )
                    }
                }
            }

            // 4. Pengaturan Akun (1 - 9)
            item {
                Text("Pengaturan Akun", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        AccountMenuRow(Icons.Rounded.Security, "1. Keamanan & Akun (Tier 4)", "MFA, perangkat (${uiState.trustedDevices.size}/3) & pertanyaan keamanan") { activeSheet = AccountSheetType.SETTING_SECURITY }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.LocationOn, "2. Alamat Saya", "${uiState.savedAddresses.size} alamat pengiriman tersimpan") { activeSheet = AccountSheetType.SETTING_ADDRESS }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.CreditCard, "3. Kartu / Rekening Bank", "${uiState.bankCards.size} metode tersambung") { activeSheet = AccountSheetType.SETTING_BANK }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.ChatBubbleOutline, "4. Pengaturan Chat", "Penawaran kustom & status baca") { activeSheet = AccountSheetType.SETTING_CHAT }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.ReceiptLong, "5. Pengaturan Pesanan", "Konfirmasi otomatis ${uiState.accountPreferences.autoConfirmDeliveryDays} hari") { activeSheet = AccountSheetType.SETTING_ORDER }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.Notifications, "6. Pengaturan Notifikasi", "Promo, resi & revisi desain") { activeSheet = AccountSheetType.SETTING_NOTIFICATION }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.Lock, "7. Pengaturan Privasi", "Visibilitas aktivitas & izin sistem") { activeSheet = AccountSheetType.SETTING_PRIVACY }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.Block, "8. Pengguna Diblokir", "${uiState.blockedUsers.size} akun diblokir") { activeSheet = AccountSheetType.SETTING_BLOCKED }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.Language, "9. Bahasa / Language", uiState.accountPreferences.languageCode) { activeSheet = AccountSheetType.SETTING_LANGUAGE }
                    }
                }
            }

            // 5. Bantuan (1 - 6)
            item {
                Text("Bantuan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        AccountMenuRow(Icons.AutoMirrored.Rounded.HelpOutline, "1. Pusat Bantuan", "Panduan Escrow, kurir & brief desain") { activeSheet = AccountSheetType.HELP_CENTER }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.Gavel, "2. Peraturan Komunitas", "Pedoman transaksi aman") { activeSheet = AccountSheetType.HELP_COMMUNITY }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.Policy, "3. Kebijakan", "Privasi data & perlindungan pembeli") { activeSheet = AccountSheetType.HELP_POLICY }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.Star, "4. Suka My Damar? Nilai Kami!", "Beri ulasan aplikasi") { activeSheet = AccountSheetType.HELP_RATE }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.Info, "5. Informasi", "Versi v2.4.0 • Arsitektur API & Izin") { activeSheet = AccountSheetType.HELP_INFO }
                        HorizontalDivider()
                        AccountMenuRow(Icons.Rounded.DeleteForever, "6. Ajukan Penghapusan Akun", "Proses penutupan akun permanen", tint = DamarError) { activeSheet = AccountSheetType.HELP_DELETE_ACCOUNT }
                    }
                }
            }

            // 6. Tombol Ganti Akun / Keluar (atau Masuk / Registrasi jika belum login)
            item {
                if (user != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenAuth(false) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("bottom_switch_account_button")
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ganti Akun")
                        }
                        Button(
                            onClick = onLogout,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DamarError, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("bottom_logout_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Keluar")
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onOpenAuth(false) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DamarNavy, contentColor = Color.White),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("bottom_login_button")
                        ) {
                            Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Masuk Akun")
                        }
                        OutlinedButton(
                            onClick = { onOpenAuth(true) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("bottom_register_button")
                        ) {
                            Text("Registrasi")
                        }
                    }
                }
            }
        }
    }

    activeSheet?.let { sheet ->
        AccountSubModalHost(
            sheetType = sheet,
            uiState = uiState,
            onDismiss = { activeSheet = null },
            onTopUpWallet = onTopUpWallet,
            onWithdrawWallet = onWithdrawWallet,
            onOpenKyc = { purpose -> activeSheet = null; onOpenKyc(purpose) },
            onUpdateSecurityQuestion = onUpdateSecurityQuestion,
            onRequestAddTrustedDevice = onRequestAddTrustedDevice,
            onRequestRevokeTrustedDevice = onRequestRevokeTrustedDevice,
            onSendCsMessage = onSendCsMessage,
            onUpdatePrefs = onUpdatePrefs,
            onUpdatePassword = onUpdatePassword,
            onAddAddress = onAddAddress,
            onSetPrimaryAddress = onSetPrimaryAddress,
            onAddBankCard = onAddBankCard,
            onUnblockUser = onUnblockUser,
            onOpenPermissions = { activeSheet = null; onOpenPermissions() },
            onOpenArchitecture = { activeSheet = null; onOpenArchitecture() },
            onRequestDeleteAccount = onRequestDeleteAccount,
            onFeedback = onFeedback
        )
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
