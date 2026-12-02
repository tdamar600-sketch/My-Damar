package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.AccountPreferences
import com.example.ui.components.PaymentBrandLogo
import com.example.ui.components.Tier4ServerBadge
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarError
import com.example.ui.theme.DamarNavy
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.DamarTeal
import com.example.util.formatIdr
import com.example.viewmodel.MyDamarUiState

@Composable
fun WalletPlusSheetContent(
    uiState: MyDamarUiState,
    onTopUpWallet: (Long, String) -> Unit,
    onWithdrawWallet: (Long, String) -> Unit,
    onOpenKyc: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedAmount by remember { mutableLongStateOf(250_000L) }
    var method by remember { mutableStateOf("BCA Virtual Account") }
    var withdrawStr by remember { mutableStateOf("200000") }

    Tier4ServerBadge(label = "MyDamarPay • Terenkripsi Server Tier 4")

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (uiState.kycProfile.isMyDamarPayPlusActive) DamarSuccess.copy(alpha = 0.1f) else DamarAmber.copy(alpha = 0.12f),
        border = BorderStroke(
            1.dp,
            if (uiState.kycProfile.isMyDamarPayPlusActive) DamarSuccess.copy(alpha = 0.45f) else DamarAmber.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Badge, contentDescription = null, tint = if (uiState.kycProfile.isMyDamarPayPlusActive) DamarSuccess else DamarAmber)
                Column {
                    Text(
                        text = if (uiState.kycProfile.isMyDamarPayPlusActive) "MyDamarPay Plus Aktif" else "Upgrade ke MyDamarPay Plus",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (uiState.kycProfile.isMyDamarPayPlusActive)
                            "Limit Rp20 Juta • KYC ${uiState.kycProfile.documentType.label} Terverifikasi"
                        else
                            "Wajib verifikasi KTP/KITAS untuk fitur penarikan & transfer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (!uiState.kycProfile.isMyDamarPayPlusActive) {
                Button(
                    onClick = { onOpenKyc("Aktivasi MyDamarPay Plus (Wajib KTP/KITAS)") },
                    colors = ButtonDefaults.buttonColors(containerColor = DamarNavy, contentColor = Color.White),
                    modifier = Modifier.testTag("wallet_kyc_activate_button")
                ) {
                    Text("KYC")
                }
            }
        }
    }

    Text("Top Up Saldo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(100_000L, 250_000L, 500_000L, 1_000_000L).forEach { amt ->
            FilterChip(
                selected = selectedAmount == amt,
                onClick = { selectedAmount = amt },
                label = { Text(formatIdr(amt)) }
            )
        }
    }
    listOf("BCA Virtual Account", "QRIS Instant", "Kartu Debit/Kredit").forEach { m ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().clickable { method = m }
        ) {
            RadioButton(selected = method == m, onClick = { method = m })
            PaymentBrandLogo(methodIdOrName = m)
            Spacer(Modifier.width(10.dp))
            Text(m, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
    Button(
        onClick = { onTopUpWallet(selectedAmount, method); onDismiss() },
        colors = ButtonDefaults.buttonColors(containerColor = DamarNavy, contentColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Top Up ${formatIdr(selectedAmount)}")
    }

    HorizontalDivider()
    Text("Tarik Saldo (Proteksi KYC & Tindakan Berisiko Tinggi)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = withdrawStr,
            onValueChange = { withdrawStr = it.filter { c -> c.isDigit() } },
            label = { Text("Nominal Tarik (Rp)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        OutlinedButton(
            onClick = {
                val amt = withdrawStr.toLongOrNull() ?: 0L
                onWithdrawWallet(amt, uiState.bankCards.firstOrNull()?.bankOrBrand ?: "Bank BCA")
            },
            modifier = Modifier.testTag("wallet_withdraw_button")
        ) {
            Text("Tarik")
        }
    }

    HorizontalDivider()
    Text("Riwayat Mutasi Terbaru", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    uiState.walletHistory.take(5).forEach { tx ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text("${tx.category} • ${tx.timestamp}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = (if (tx.isCredit) "+" else "-") + formatIdr(tx.amountIdr),
                style = MaterialTheme.typography.labelLarge,
                color = if (tx.isCredit) DamarSuccess else DamarError,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SecuritySettingsSheetContent(
    uiState: MyDamarUiState,
    onUpdatePrefs: ((AccountPreferences) -> AccountPreferences) -> Unit,
    onUpdatePassword: (String) -> String?,
    onUpdateSecurityQuestion: (String, String) -> String?,
    onRequestAddTrustedDevice: (String, String) -> String?,
    onRequestRevokeTrustedDevice: (String) -> Unit
) {
    var newPass by remember { mutableStateOf("") }
    var passError by remember { mutableStateOf<String?>(null) }
    var questionInput by remember(uiState.securityQuestion.question) { mutableStateOf(uiState.securityQuestion.question) }
    var answerInput by remember { mutableStateOf("") }
    var sqError by remember { mutableStateOf<String?>(null) }
    var newDeviceName by remember { mutableStateOf("") }
    var deviceError by remember { mutableStateOf<String?>(null) }

    Tier4ServerBadge()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Autentikasi Multi-Faktor (MFA) Wajib", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = uiState.accountPreferences.twoFactorAuth, onCheckedChange = { v -> onUpdatePrefs { it.copy(twoFactorAuth = v) } })
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Login Biometrik / Sidik Jari", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = uiState.accountPreferences.biometricLogin, onCheckedChange = { v -> onUpdatePrefs { it.copy(biometricLogin = v) } })
    }

    HorizontalDivider()
    Text("Kata Sandi Kuat (8–16 Karakter)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    Text(
        text = "Wajib huruf besar, huruf kecil, angka, & simbol. Perubahan dilindungi Pertanyaan Keamanan.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    OutlinedTextField(
        value = newPass,
        onValueChange = { newPass = it; passError = null },
        label = { Text("Kata Sandi Baru (8–16 Karakter)") },
        placeholder = { Text("Mis. Damar@2026!") },
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    if (passError != null) {
        Text(passError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
    Button(
        onClick = {
            passError = onUpdatePassword(newPass)
            if (passError == null) newPass = ""
        },
        colors = ButtonDefaults.buttonColors(containerColor = DamarNavy, contentColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) { Text("Perbarui Kata Sandi") }

    HorizontalDivider()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Devices, contentDescription = null, tint = DamarTeal, modifier = Modifier.size(18.dp))
            Text("Perangkat Tepercaya", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        Surface(shape = RoundedCornerShape(8.dp), color = DamarTeal.copy(alpha = 0.14f)) {
            Text(
                text = "${uiState.trustedDevices.size}/3 Maks.",
                style = MaterialTheme.typography.labelSmall,
                color = DamarTeal,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }

    uiState.trustedDevices.forEach { dev ->
        Surface(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(dev.deviceName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        if (dev.isCurrentDevice) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Aktif", tint = DamarSuccess, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text("${dev.osLabel} • ${dev.location}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (!dev.isCurrentDevice) {
                    IconButton(onClick = { onRequestRevokeTrustedDevice(dev.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Cabut Perangkat", tint = DamarError)
                    }
                }
            }
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = newDeviceName,
            onValueChange = { newDeviceName = it; deviceError = null },
            label = { Text("Daftarkan Perangkat Baru") },
            placeholder = { Text("Mis. Tablet Studio") },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        OutlinedButton(
            onClick = {
                deviceError = onRequestAddTrustedDevice(newDeviceName, "Android / Web TLS 1.3")
                if (deviceError == null) newDeviceName = ""
            },
            modifier = Modifier.testTag("add_trusted_device_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Tambah")
        }
    }
    if (deviceError != null) {
        Text(deviceError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }

    HorizontalDivider()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Rounded.Shield, contentDescription = null, tint = DamarAmber, modifier = Modifier.size(18.dp))
        Text("Pertanyaan Keamanan (Tindakan Berisiko Tinggi)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
    OutlinedTextField(
        value = questionInput,
        onValueChange = { questionInput = it; sqError = null },
        label = { Text("Pertanyaan Keamanan") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = answerInput,
        onValueChange = { answerInput = it; sqError = null },
        label = { Text("Jawaban Baru") },
        placeholder = { Text(uiState.securityQuestion.hint) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    if (sqError != null) {
        Text(sqError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        TextButton(
            onClick = {
                sqError = onUpdateSecurityQuestion(questionInput, answerInput)
                if (sqError == null) answerInput = ""
            }
        ) {
            Text("Simpan Pertanyaan Keamanan")
        }
    }
}
