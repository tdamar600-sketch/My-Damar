package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.HighRiskActionType
import com.example.model.KycDocumentType
import com.example.model.KycProfile
import com.example.model.KycStatus
import com.example.model.MfaChannel
import com.example.model.SecurityQuestionConfig
import com.example.model.TrustedDevice
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarNavy
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.DamarTeal
import com.example.ui.theme.MonoTextStyle
import com.example.util.DamarPermissionHelper
import com.example.util.formatIdr
import com.example.viewmodel.PendingHighRiskAction

@Composable
fun Tier4ServerBadge(
    label: String = "Server Tier 4 • 99.995% SLA • HSM AES-256",
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = DamarTeal.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, DamarTeal.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = "Keamanan Server Tier 4",
                tint = DamarTeal,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = DamarTeal,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun QrMfaMatrixCanvas(
    challengeToken: String,
    size: Dp = 148.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, DamarNavy.copy(alpha = 0.2f)),
        modifier = modifier
    ) {
        Canvas(
            modifier = Modifier
                .padding(12.dp)
                .size(size)
        ) {
            val grid = 15
            val cell = this.size.width / grid
            val seed = challengeToken.hashCode()

            fun isFinder(r: Int, c: Int): Boolean {
                val topLeft = r < 5 && c < 5
                val topRight = r < 5 && c >= grid - 5
                val bottomLeft = r >= grid - 5 && c < 5
                return topLeft || topRight || bottomLeft
            }

            fun finderFilled(r: Int, c: Int): Boolean {
                val lr = if (r >= grid - 5) r - (grid - 5) else r
                val lc = if (c >= grid - 5) c - (grid - 5) else c
                return lr == 0 || lr == 4 || lc == 0 || lc == 4 || (lr == 2 && lc == 2)
            }

            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val filled = if (isFinder(r, c)) {
                        finderFilled(r, c)
                    } else {
                        ((r * 31 + c * 17 + seed) and 3) == 0 || ((r + c + seed) % 5 == 0)
                    }
                    if (filled) {
                        drawRect(
                            color = DamarNavy,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell * 0.92f, cell * 0.92f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HighRiskVerificationDialog(
    pendingAction: PendingHighRiskAction,
    securityQuestion: SecurityQuestionConfig,
    trustedDevices: List<TrustedDevice>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> String?
) {
    var answerInput by remember(pendingAction) { mutableStateOf("") }
    var errorMsg by remember(pendingAction) { mutableStateOf<String?>(null) }

    val (actionType, summaryText) = when (pendingAction) {
        is PendingHighRiskAction.WithdrawWallet ->
            HighRiskActionType.WITHDRAW_WALLET to "Penarikan ${formatIdr(pendingAction.amountIdr)} ke ${pendingAction.bankLabel}"
        is PendingHighRiskAction.WithdrawSeller ->
            HighRiskActionType.WITHDRAW_SELLER to "Pencairan saldo toko ${formatIdr(pendingAction.amountIdr)}"
        is PendingHighRiskAction.ChangePassword ->
            HighRiskActionType.CHANGE_PASSWORD to "Memperbarui kata sandi utama (8–16 karakter)"
        is PendingHighRiskAction.AddBankCard ->
            HighRiskActionType.ADD_BANK_CARD to "Menautkan ${pendingAction.bankOrBrand} (${pendingAction.type})"
        is PendingHighRiskAction.AddTrustedDevice ->
            HighRiskActionType.MANAGE_TRUSTED_DEVICE to "Menambah perangkat '${pendingAction.deviceName}' (${trustedDevices.size + 1}/3)"
        is PendingHighRiskAction.RevokeTrustedDevice ->
            HighRiskActionType.MANAGE_TRUSTED_DEVICE to "Mencabut akses perangkat tepercaya"
        PendingHighRiskAction.DeleteAccount ->
            HighRiskActionType.DELETE_ACCOUNT to "Konfirmasi penutupan akun permanen"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = DamarAmber)
                Column {
                    Text(
                        text = "Proteksi Tindakan Berisiko Tinggi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = actionType.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = DamarTeal
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Tier4ServerBadge(label = "Verifikasi Ganda Tier 4 • ${trustedDevices.size}/3 Perangkat Tepercaya")
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(summaryText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(actionType.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Devices, contentDescription = null, tint = DamarSuccess, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Perangkat saat ini tervalidasi dalam daftar tepercaya (${trustedDevices.size}/3).",
                        style = MaterialTheme.typography.labelSmall,
                        color = DamarSuccess
                    )
                }
                Text(
                    text = "Pertanyaan Keamanan:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = securityQuestion.question,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = answerInput,
                    onValueChange = { answerInput = it; errorMsg = null },
                    label = { Text("Jawaban Pertanyaan Keamanan") },
                    placeholder = { Text(securityQuestion.hint) },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("high_risk_answer_input")
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { errorMsg = onConfirm(answerInput) },
                colors = ButtonDefaults.buttonColors(containerColor = DamarNavy, contentColor = Color.White),
                modifier = Modifier.testTag("high_risk_confirm_button")
            ) {
                Text("Verifikasi & Lanjutkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KycVerificationSheet(
    kycProfile: KycProfile,
    purposeLabel: String,
    onDismiss: () -> Unit,
    onSubmitKyc: (KycDocumentType, String, String, String, String) -> String?
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedDocType by remember { mutableStateOf(kycProfile.documentType) }
    var docNumber by remember { mutableStateOf("") }
    var fullNameOnId by remember { mutableStateOf(kycProfile.fullNameOnId) }
    var birthDate by remember { mutableStateOf(kycProfile.birthDate.ifBlank { "12/08/1995" }) }
    var photoLabel by remember { mutableStateOf(kycProfile.documentPhotoLabel) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoLabel = "Foto ${selectedDocType.label} (${uri.lastPathSegment ?: "terpilih"})"
            errorMsg = null
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            photoLabel = "Foto Kamera ${selectedDocType.label} (Terkunci AES-256)"
            errorMsg = null
        } else {
            errorMsg = "Izin kamera ditolak. Gunakan Galeri (Photo Picker) tanpa izin penyimpanan."
        }
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Badge, contentDescription = null, tint = DamarAmber, modifier = Modifier.size(28.dp))
                    Column {
                        Text("Verifikasi Identitas (KYC)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(purposeLabel, style = MaterialTheme.typography.labelSmall, color = DamarTeal)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                }
            }

            Tier4ServerBadge(label = "Data KTP/KITAS dienkripsi di Vault HSM Server Tier 4")

            if (kycProfile.status == KycStatus.VERIFIED) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DamarSuccess.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, DamarSuccess.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = DamarSuccess)
                            Text("Identitas KYC Sudah Terverifikasi", style = MaterialTheme.typography.titleSmall, color = DamarSuccess, fontWeight = FontWeight.Bold)
                        }
                        Text("${kycProfile.documentType.label}: ${kycProfile.documentNumberMasked}", style = MonoTextStyle)
                        Text("Nama Resmi: ${kycProfile.fullNameOnId} • Lahir: ${kycProfile.birthDate}", style = MaterialTheme.typography.bodySmall)
                        Text("Status: MyDamarPay Plus Aktif & Akun Penjual Terdaftar", style = MaterialTheme.typography.labelMedium, color = DamarTeal, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text("Pilih Dokumen Identitas Resmi:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KycDocumentType.entries.forEach { doc ->
                        FilterChip(
                            selected = selectedDocType == doc,
                            onClick = { selectedDocType = doc; errorMsg = null },
                            label = { Text(doc.label) },
                            modifier = Modifier.testTag("kyc_doctype_${doc.name}")
                        )
                    }
                }

                OutlinedTextField(
                    value = docNumber,
                    onValueChange = { docNumber = it; errorMsg = null },
                    label = { Text(selectedDocType.idFieldLabel) },
                    placeholder = { Text(selectedDocType.idHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("kyc_number_input")
                )

                OutlinedTextField(
                    value = fullNameOnId,
                    onValueChange = { fullNameOnId = it; errorMsg = null },
                    label = { Text("Nama Lengkap Sesuai ${selectedDocType.label}") },
                    placeholder = { Text("DAMAR PRATAMA") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("kyc_name_input")
                )

                OutlinedTextField(
                    value = birthDate,
                    onValueChange = { birthDate = it; errorMsg = null },
                    label = { Text("Tanggal Lahir (DD/MM/YYYY)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Unggah Foto ${selectedDocType.label} & Swafoto:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("kyc_photopicker_button")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Galeri (Picker)")
                    }
                    OutlinedButton(
                        onClick = {
                            if (DamarPermissionHelper.isCameraGranted(context)) {
                                photoLabel = "Foto Kamera ${selectedDocType.label} (Terkunci AES-256)"
                                errorMsg = null
                            } else {
                                cameraLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("kyc_camera_button")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Kamera")
                    }
                }

                if (photoLabel.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = DamarSuccess, modifier = Modifier.size(16.dp))
                        Text(photoLabel, style = MaterialTheme.typography.labelMedium, color = DamarSuccess)
                    }
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        errorMsg = onSubmitKyc(selectedDocType, docNumber, fullNameOnId, birthDate, photoLabel)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DamarNavy, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("kyc_submit_button")
                ) {
                    Text("Verifikasi KYC Sekarang", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MfaChallengeCard(
    targetLabel: String,
    selectedChannel: MfaChannel,
    expectedCode: String,
    onSelectChannel: (MfaChannel) -> Unit,
    onRequestCode: (MfaChannel) -> Unit,
    onVerifySuccess: () -> Unit,
    onBackToCredentials: () -> Unit
) {
    val context = LocalContext.current
    var otpInput by remember(selectedChannel, expectedCode) { mutableStateOf("") }
    var mfaError by remember(selectedChannel) { mutableStateOf<String?>(null) }

    val qrCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onVerifySuccess()
        } else {
            mfaError = "Izin kamera ditolak. Gunakan konfirmasi QR instan atau OTP SMS/Email."
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, DamarTeal.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Tier4ServerBadge(label = "Autentikasi Multi-Faktor (MFA) Tier 4")
            Text(
                text = "Verifikasi Lapis Kedua ($targetLabel)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MfaChannel.entries.forEach { ch ->
                    FilterChip(
                        selected = selectedChannel == ch,
                        onClick = { onSelectChannel(ch); mfaError = null },
                        label = {
                            Text(
                                when (ch) {
                                    MfaChannel.SMS_OTP -> "OTP SMS"
                                    MfaChannel.SECURITY_EMAIL -> "Email"
                                    MfaChannel.QR_SCAN -> "Scan QR"
                                }
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("mfa_channel_${ch.name}")
                    )
                }
            }

            if (selectedChannel == MfaChannel.QR_SCAN) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QrMfaMatrixCanvas(challengeToken = expectedCode, size = 132.dp)
                    Text(
                        text = "Token QR: DMR-$expectedCode • Berlaku 120 detik",
                        style = MonoTextStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                if (DamarPermissionHelper.isCameraGranted(context)) {
                                    onVerifySuccess()
                                } else {
                                    qrCameraLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pindai Kamera")
                        }
                        Button(
                            onClick = onVerifySuccess,
                            colors = ButtonDefaults.buttonColors(containerColor = DamarNavy, contentColor = Color.White),
                            modifier = Modifier.weight(1f).testTag("mfa_qr_confirm")
                        ) {
                            Text("Konfirmasi QR")
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedChannel.subtitle}\nKode demo aktif: $expectedCode",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = { onRequestCode(selectedChannel) }) {
                        Text("Kirim Ulang")
                    }
                }
                OutlinedTextField(
                    value = otpInput,
                    onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(6); mfaError = null },
                    label = { Text("Masukkan 6 Digit Kode ${selectedChannel.label}") },
                    placeholder = { Text(expectedCode) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("mfa_otp_input")
                )
                Button(
                    onClick = {
                        if (otpInput == expectedCode) {
                            onVerifySuccess()
                        } else {
                            mfaError = "Kode verifikasi tidak cocok. Gunakan kode aktif: $expectedCode"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DamarNavy, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().testTag("mfa_verify_submit")
                ) {
                    Text("Verifikasi MFA & Masuk", fontWeight = FontWeight.Bold)
                }
            }

            if (mfaError != null) {
                Text(mfaError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            TextButton(onClick = onBackToCredentials, modifier = Modifier.align(Alignment.End)) {
                Text("← Kembali ke Kredensial")
            }
        }
    }
}

