package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.AccountPreferences
import com.example.ui.components.PaymentBrandLogo
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarError
import com.example.ui.theme.DamarGoldBright
import com.example.ui.theme.DamarNavy
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.DamarTeal
import com.example.util.formatIdr
import com.example.viewmodel.MyDamarUiState

enum class AccountSheetType {
    WALLET_TOPUP,
    CUSTOMER_SERVICE,
    SETTING_SECURITY,
    SETTING_ADDRESS,
    SETTING_BANK,
    SETTING_CHAT,
    SETTING_ORDER,
    SETTING_NOTIFICATION,
    SETTING_PRIVACY,
    SETTING_BLOCKED,
    SETTING_LANGUAGE,
    HELP_CENTER,
    HELP_COMMUNITY,
    HELP_POLICY,
    HELP_RATE,
    HELP_INFO,
    HELP_DELETE_ACCOUNT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSubModalHost(
    sheetType: AccountSheetType,
    uiState: MyDamarUiState,
    onDismiss: () -> Unit,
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
    onFeedback: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (sheetType) {
                AccountSheetType.WALLET_TOPUP -> {
                    SheetTitle(
                        if (uiState.kycProfile.isMyDamarPayPlusActive) "MyDamarPay Plus • Dompet" else "Dompet Saya • Top Up & KYC",
                        onDismiss
                    )
                    WalletPlusSheetContent(
                        uiState = uiState,
                        onTopUpWallet = onTopUpWallet,
                        onWithdrawWallet = onWithdrawWallet,
                        onOpenKyc = onOpenKyc,
                        onDismiss = onDismiss
                    )
                }

                AccountSheetType.CUSTOMER_SERVICE -> {
                    var csInput by remember { mutableStateOf("") }
                    SheetTitle("Customer Service My Damar 24/7", onDismiss)
                    uiState.csMessages.forEach { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (msg.fromUser) DamarNavy else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (msg.fromUser) "Anda" else "CS My Damar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg.fromUser) DamarGoldBright else DamarTeal,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (msg.fromUser) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = csInput,
                            onValueChange = { csInput = it },
                            placeholder = { Text("Tulis kendala atau pertanyaan...") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        IconButton(onClick = { onSendCsMessage(csInput); csInput = "" }) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Kirim ke CS", tint = DamarNavy)
                        }
                    }
                }

                AccountSheetType.SETTING_SECURITY -> {
                    SheetTitle("1. Keamanan & Akun (Tier 4)", onDismiss)
                    SecuritySettingsSheetContent(
                        uiState = uiState,
                        onUpdatePrefs = onUpdatePrefs,
                        onUpdatePassword = onUpdatePassword,
                        onUpdateSecurityQuestion = onUpdateSecurityQuestion,
                        onRequestAddTrustedDevice = onRequestAddTrustedDevice,
                        onRequestRevokeTrustedDevice = onRequestRevokeTrustedDevice
                    )
                }

                AccountSheetType.SETTING_ADDRESS -> {
                    var label by remember { mutableStateOf("") }
                    var addr by remember { mutableStateOf("") }
                    SheetTitle("2. Alamat Saya", onDismiss)
                    uiState.savedAddresses.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (item.isPrimary) DamarAmber else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().clickable { onSetPrimaryAddress(item.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${item.label} • ${item.recipientName}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text(item.fullAddress, style = MaterialTheme.typography.bodySmall)
                                }
                                if (item.isPrimary) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Alamat Utama", tint = DamarSuccess)
                                }
                            }
                        }
                    }
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (Rumah / Studio)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = addr, onValueChange = { addr = it }, label = { Text("Alamat Lengkap") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = { onAddAddress(label, uiState.currentUser?.fullName ?: "Pengguna", uiState.currentUser?.phone ?: "", addr); label = ""; addr = "" },
                        enabled = label.isNotBlank() && addr.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Tambah Alamat") }
                }

                AccountSheetType.SETTING_BANK -> {
                    var bankName by remember { mutableStateOf("") }
                    var number by remember { mutableStateOf("") }
                    SheetTitle("3. Kartu / Rekening Bank", onDismiss)
                    uiState.bankCards.forEach { card ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PaymentBrandLogo(methodIdOrName = card.bankOrBrand)
                                Column {
                                    Text("${card.bankOrBrand} (${card.type})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text("${card.maskedNumber} • ${card.holderName}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    OutlinedTextField(value = bankName, onValueChange = { bankName = it }, label = { Text("Nama Bank / Kartu (Mis. Mandiri / Visa)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = number, onValueChange = { number = it.filter { c -> c.isDigit() } }, label = { Text("Nomor Rekening / Kartu") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = { onAddBankCard(bankName, number, uiState.currentUser?.fullName ?: "MY DAMAR", "Rekening Bank"); bankName = ""; number = "" },
                        enabled = bankName.isNotBlank() && number.length >= 4,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Tautkan Rekening / Kartu") }
                }

                AccountSheetType.SETTING_CHAT -> {
                    SheetTitle("4. Pengaturan Chat", onDismiss)
                    SwitchSettingRow("Izinkan Penawaran Harga Kustom di Chat", uiState.accountPreferences.allowChatCustomOffers) { v ->
                        onUpdatePrefs { it.copy(allowChatCustomOffers = v) }
                    }
                    SwitchSettingRow("Tampilkan Status Pesan Dibaca", uiState.accountPreferences.chatReadReceipts) { v ->
                        onUpdatePrefs { it.copy(chatReadReceipts = v) }
                    }
                }

                AccountSheetType.SETTING_ORDER -> {
                    SheetTitle("5. Pengaturan Pesanan", onDismiss)
                    Text("Batas waktu konfirmasi otomatis Escrow barang tiba:", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 3, 5).forEach { days ->
                            FilterChip(
                                selected = uiState.accountPreferences.autoConfirmDeliveryDays == days,
                                onClick = { onUpdatePrefs { it.copy(autoConfirmDeliveryDays = days) } },
                                label = { Text("$days Hari") }
                            )
                        }
                    }
                }

                AccountSheetType.SETTING_NOTIFICATION -> {
                    SheetTitle("6. Pengaturan Notifikasi", onDismiss)
                    SwitchSettingRow("Promo, Deals & Live Shopping", uiState.accountPreferences.notifPromoDeals) { v ->
                        onUpdatePrefs { it.copy(notifPromoDeals = v) }
                    }
                    SwitchSettingRow("Update Resi Pengiriman Barang", uiState.accountPreferences.notifOrderUpdates) { v ->
                        onUpdatePrefs { it.copy(notifOrderUpdates = v) }
                    }
                    SwitchSettingRow("Pembaruan Pratinjau & Revisi Desain", uiState.accountPreferences.notifDesignRevisions) { v ->
                        onUpdatePrefs { it.copy(notifDesignRevisions = v) }
                    }
                    OutlinedButton(onClick = onOpenPermissions, modifier = Modifier.fillMaxWidth()) {
                        Text("Kelola Izin Notifikasi Sistem Android")
                    }
                }

                AccountSheetType.SETTING_PRIVACY -> {
                    SheetTitle("7. Pengaturan Privasi", onDismiss)
                    SwitchSettingRow("Sembunyikan Riwayat Aktivitas Publik", uiState.accountPreferences.privateActivityHistory) { v ->
                        onUpdatePrefs { it.copy(privateActivityHistory = v) }
                    }
                    OutlinedButton(onClick = onOpenPermissions, modifier = Modifier.fillMaxWidth()) {
                        Text("Buka Pusat Izin & Privasi Android")
                    }
                }

                AccountSheetType.SETTING_BLOCKED -> {
                    SheetTitle("8. Pengguna Diblokir", onDismiss)
                    if (uiState.blockedUsers.isEmpty()) {
                        Text("Tidak ada pengguna yang diblokir.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        uiState.blockedUsers.forEach { blk ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(blk.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text(blk.reason, style = MaterialTheme.typography.bodySmall)
                                }
                                TextButton(onClick = { onUnblockUser(blk.id) }) { Text("Buka Blokir") }
                            }
                        }
                    }
                }

                AccountSheetType.SETTING_LANGUAGE -> {
                    SheetTitle("9. Bahasa / Language", onDismiss)
                    listOf("Bahasa Indonesia", "English (US)", "Basa Jawa").forEach { lang ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onUpdatePrefs { it.copy(languageCode = lang) }
                                onFeedback("Bahasa aplikasi diatur ke $lang")
                            },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.accountPreferences.languageCode == lang,
                                onClick = {
                                    onUpdatePrefs { it.copy(languageCode = lang) }
                                    onFeedback("Bahasa aplikasi diatur ke $lang")
                                }
                            )
                            Text(lang, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                AccountSheetType.HELP_CENTER -> {
                    SheetTitle("1. Pusat Bantuan My Damar", onDismiss)
                    Text("• Cara kerja Escrow: Dana ditahan aman hingga barang tiba atau file master desain Anda setujui.\n• Pengajuan Revisi: Buka Pesanan -> Ruang Kerja Desain -> Ajukan Revisi sesuai kuota paket.\n• Pembayaran Tagihan & Pemerintah: Gunakan Saldo Dompet My Damar atau QRIS/VA.", style = MaterialTheme.typography.bodyMedium)
                }

                AccountSheetType.HELP_COMMUNITY -> {
                    SheetTitle("2. Peraturan Komunitas", onDismiss)
                    Text("Penjual, desainer, dan pembeli wajib menjaga etika komunikasi, dilarang mengunggah karya berhak cipta pihak ketiga tanpa izin, serta wajib bertransaksi melalui sistem Escrow resmi My Damar.", style = MaterialTheme.typography.bodyMedium)
                }

                AccountSheetType.HELP_POLICY -> {
                    SheetTitle("3. Kebijakan Privasi & Layanan My Damar", onDismiss)
                    PolicySectionCard(
                        "1. Jenis Data Pribadi yang Dikumpulkan",
                        "• Data Umum: Nama lengkap, nomor telepon, alamat email, alamat pengiriman, riwayat pesanan/brief desain, serta informasi perangkat tepercaya (maks. 3 perangkat).\n" +
                            "• Data Spesifik: Data verifikasi identitas KYC (KTP/KITAS & swafoto), data transaksi keuangan/dompet MyDamarPay Plus, rekening bank tertaut, serta log keamanan autentikasi."
                    )
                    PolicySectionCard(
                        "2. Tujuan & Dasar Hukum Pemrosesan",
                        "• Tujuan: Menjalankan transaksi jual-beli barang & jasa desain dengan Escrow, pengiriman kurir, pembayaran tagihan/layanan digital, verifikasi KYC, dan pencegahan penipuan.\n" +
                            "• Dasar Hukum: Persetujuan eksplisit Anda, pemenuhan kontrak perjanjian transaksi/Escrow, serta kepatuhan kewajiban hukum (seperti regulasi keuangan & perpajakan)."
                    )
                    PolicySectionCard(
                        "3. Jangka Waktu Penyimpanan & Pemusnahan",
                        "• Data akun & profil disimpan selama akun aktif.\n" +
                            "• Data transaksi keuangan & faktur disimpan selama 5–10 tahun sesuai ketentuan regulasi keuangan Indonesia.\n" +
                            "• Saat akun dihapus atau masa retensi berakhir, data pribadi dihapus permanen atau dianonimkan dari server utama maupun cadangan (backup) terenkripsi sesuai jadwal pemusnahan aman."
                    )
                    PolicySectionCard(
                        "4. Hak Anda Sebagai Subjek Data",
                        "• Hak Akses & Salinan: Melihat riwayat aktivitas, mutasi, serta status KYC Anda kapan saja.\n" +
                            "• Hak Perbaikan: Memperbarui profil, alamat, pertanyaan keamanan, dan kata sandi.\n" +
                            "• Hak Penarikan Persetujuan & Penghapusan: Mengelola izin kamera/lokasi/notifikasi di Pusat Izin Android atau mengajukan penghapusan akun permanen."
                    )
                    PolicySectionCard(
                        "5. Pengamanan Teknis & Organisasional",
                        "• Teknis: Server Tier 4 (99.995% SLA), enkripsi TLS 1.3 & AES-256-GCM (HSM Vault), MFA (SMS/Email/QR), pembatasan 3 perangkat tepercaya, serta log bebas data sensitif.\n" +
                            "• Organisasional: Kontrol akses berbasis peran (RBAC), prinsip hak akses minimum (least privilege), audit keamanan berkala, dan pelatihan privasi tim internal."
                    )
                }

                AccountSheetType.HELP_RATE -> {
                    var stars by remember { mutableIntStateOf(5) }
                    SheetTitle("4. Suka My Damar? Nilai Kami!", onDismiss)
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { s ->
                            IconButton(onClick = { stars = s }) {
                                Icon(Icons.Rounded.Star, contentDescription = "$s", tint = if (s <= stars) DamarGoldBright else MaterialTheme.colorScheme.outline, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                    Button(
                        onClick = { onFeedback("Terima kasih atas penilaian $stars bintang untuk My Damar!"); onDismiss() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Kirim Penilaian") }
                }

                AccountSheetType.HELP_INFO -> {
                    SheetTitle("5. Informasi Aplikasi", onDismiss)
                    Text("My Damar Super-App v2.4.0\nEkosistem Dual-Marketplace Barang Fisik, Jasa Desain, Dompet & Layanan Digital.", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenArchitecture, modifier = Modifier.weight(1f)) { Text("API & ERD") }
                        OutlinedButton(onClick = onOpenPermissions, modifier = Modifier.weight(1f)) { Text("Izin Android") }
                    }
                }

                AccountSheetType.HELP_DELETE_ACCOUNT -> {
                    SheetTitle("6. Ajukan Penghapusan Akun", onDismiss)
                    Text("Penghapusan akun bersifat permanen setelah seluruh dana Escrow & saldo Dompet diselesaikan.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    Button(
                        onClick = { onRequestDeleteAccount(); onDismiss() },
                        colors = ButtonDefaults.buttonColors(containerColor = DamarError, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Konfirmasi Ajukan Penghapusan Akun") }
                }
            }
        }
    }
}

@Composable
private fun SheetTitle(title: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Tutup") }
    }
}

@Composable
private fun SwitchSettingRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PolicySectionCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(text = body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

