package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AuthMethod
import com.example.model.MfaChannel
import com.example.model.UserAccount
import com.example.ui.components.AuthMethodLogo
import com.example.ui.components.GoogleBrandLogo
import com.example.ui.components.MfaChallengeCard
import com.example.ui.components.Tier4ServerBadge
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarGoldBright
import com.example.ui.theme.DamarNavy
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.DamarTeal

@Composable
fun AuthScreen(
    initialIsRegister: Boolean,
    savedAccounts: List<UserAccount>,
    trustedDeviceCount: Int,
    canDismiss: Boolean,
    onDismiss: () -> Unit,
    onValidateStepOne: (AuthMethod, String, String) -> String?,
    onGenerateMfaCode: (MfaChannel, String) -> String,
    onSubmitAuth: (isRegister: Boolean, method: AuthMethod, identifier: String, fullName: String, password: String, mfaChannel: MfaChannel) -> String?,
    onSwitchSavedAccount: (UserAccount) -> Unit
) {
    if (canDismiss) {
        BackHandler(onBack = onDismiss)
    }

    var isRegister by remember(initialIsRegister) { mutableStateOf(initialIsRegister) }
    var selectedMethod by remember { mutableStateOf(AuthMethod.PHONE) }
    var fullName by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    var showMfaStep by remember { mutableStateOf(false) }
    var selectedMfaChannel by remember { mutableStateOf(MfaChannel.SMS_OTP) }
    var activeMfaCode by remember { mutableStateOf("482910") }
    var pendingGoogleId by remember { mutableStateOf("smaalhidayah8@gmail.com") }

    val hasValidLen = passwordInput.length in 8..16
    val hasUpperLower = passwordInput.any { it.isUpperCase() } && passwordInput.any { it.isLowerCase() }
    val hasDigitSymbol = passwordInput.any { it.isDigit() } && passwordInput.any { !it.isLetterOrDigit() }
    val passwordStrong = hasValidLen && hasUpperLower && hasDigitSymbol

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (canDismiss) {
                            IconButton(onClick = onDismiss, modifier = Modifier.testTag("auth_back_button")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                            }
                        }
                        Image(
                            painter = painterResource(id = R.drawable.logo_my_damar),
                            contentDescription = "Logo My Damar",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column {
                            Text(
                                text = if (isRegister) "Registrasi Akun My Damar" else "Masuk ke My Damar",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Akses Belanja, Jasa Desain, Dompet & Layanan Digital",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Tier4ServerBadge(label = "Server Tier 4 • MFA Wajib • $trustedDeviceCount/3 Perangkat Tepercaya")

                if (showMfaStep) {
                    val target = when (selectedMethod) {
                        AuthMethod.PHONE -> phoneInput.ifBlank { "0812xxxx" }
                        AuthMethod.EMAIL -> emailInput.ifBlank { "email@mydamar.id" }
                        AuthMethod.GOOGLE -> pendingGoogleId
                    }
                    MfaChallengeCard(
                        targetLabel = target,
                        selectedChannel = selectedMfaChannel,
                        expectedCode = activeMfaCode,
                        onSelectChannel = { ch ->
                            selectedMfaChannel = ch
                            activeMfaCode = onGenerateMfaCode(ch, target)
                        },
                        onRequestCode = { ch ->
                            activeMfaCode = onGenerateMfaCode(ch, target)
                        },
                        onVerifySuccess = {
                            val id = when (selectedMethod) {
                                AuthMethod.PHONE -> phoneInput
                                AuthMethod.EMAIL -> emailInput
                                AuthMethod.GOOGLE -> pendingGoogleId
                            }
                            val name = if (selectedMethod == AuthMethod.GOOGLE) "Damar Pratama" else fullName
                            val pass = if (selectedMethod == AuthMethod.GOOGLE) "" else passwordInput
                            errorText = onSubmitAuth(isRegister, selectedMethod, id, name, pass, selectedMfaChannel)
                            if (errorText == null) showMfaStep = false
                        },
                        onBackToCredentials = { showMfaStep = false }
                    )
                } else {
                TabRow(selectedTabIndex = if (isRegister) 1 else 0) {
                    Tab(
                        selected = !isRegister,
                        onClick = { isRegister = false; errorText = null },
                        text = { Text("Masuk", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("auth_tab_login")
                    )
                    Tab(
                        selected = isRegister,
                        onClick = { isRegister = true; errorText = null },
                        text = { Text("Registrasi", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("auth_tab_register")
                    )
                }

                // Auth Method Selector
                Text(
                    text = "Pilih Metode ${if (isRegister) "Registrasi" else "Masuk"}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AuthMethod.entries.forEach { method ->
                        val selected = selectedMethod == method
                        FilterChip(
                            selected = selected,
                            onClick = { selectedMethod = method; errorText = null },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_method_${method.name}"),
                            leadingIcon = {
                                AuthMethodLogo(methodName = method.name, size = 16.dp)
                            },
                            label = {
                                Text(
                                    text = when (method) {
                                        AuthMethod.PHONE -> "Telpon"
                                        AuthMethod.EMAIL -> "Email"
                                        AuthMethod.GOOGLE -> "Google"
                                    },
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DamarNavy,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (selectedMethod == AuthMethod.GOOGLE) {
                            Text(
                                text = "Masuk / Registrasi Instan dengan Akun Google",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Dilanjutkan verifikasi MFA (OTP SMS, Email Keamanan, atau Scan QR) sebelum sesi aktif.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    pendingGoogleId = "smaalhidayah8@gmail.com"
                                    activeMfaCode = onGenerateMfaCode(selectedMfaChannel, pendingGoogleId)
                                    showMfaStep = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DamarNavy,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("auth_google_submit")
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        GoogleBrandLogo(size = 18.dp)
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Text("Lanjutkan dengan Google (smaalhidayah8@gmail.com)")
                            }
                        } else {
                            if (isRegister) {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { fullName = it },
                                    label = { Text("Nama Lengkap") },
                                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (selectedMethod == AuthMethod.PHONE) {
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { phoneInput = it; errorText = null },
                                    label = { Text("Nomor Telepon Aktif") },
                                    placeholder = { Text("081234567890") },
                                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_phone_input")
                                )
                            } else {
                                OutlinedTextField(
                                    value = emailInput,
                                    onValueChange = { emailInput = it; errorText = null },
                                    label = { Text("Alamat Email") },
                                    placeholder = { Text("nama@email.com") },
                                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_email_input")
                                )
                            }

                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = { passwordInput = it; errorText = null },
                                label = { Text("Kata Sandi Aktif (8–16 Karakter)") },
                                placeholder = { Text("Mis. Damar@2026!") },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Tampilkan Password"
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_password_input")
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                PasswordRuleRow("Panjang 8–16 karakter", hasValidLen)
                                PasswordRuleRow("Kombinasi huruf besar & huruf kecil (A–Z, a–z)", hasUpperLower)
                                PasswordRuleRow("Mengandung angka & simbol (!@#$%)", hasDigitSymbol)
                            }

                            if (errorText != null) {
                                Text(
                                    text = errorText!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Button(
                                onClick = {
                                    val id = if (selectedMethod == AuthMethod.PHONE) phoneInput else emailInput
                                    val err = onValidateStepOne(selectedMethod, id, passwordInput)
                                    errorText = err
                                    if (err == null) {
                                        selectedMfaChannel = if (selectedMethod == AuthMethod.EMAIL) MfaChannel.SECURITY_EMAIL else MfaChannel.SMS_OTP
                                        activeMfaCode = onGenerateMfaCode(selectedMfaChannel, id)
                                        showMfaStep = true
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DamarAmber,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(vertical = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_submit_button")
                            ) {
                                Text(
                                    text = if (isRegister) "Lanjut ke Verifikasi MFA" else "Verifikasi MFA & Masuk",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                }

                if (savedAccounts.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        text = "Ganti Akun Tersimpan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    savedAccounts.forEach { acc ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSwitchSavedAccount(acc) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(DamarNavy),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = acc.fullName.take(2).uppercase(),
                                            color = DamarGoldBright,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    AuthMethodLogo(methodName = acc.authMethod.name, size = 18.dp)
                                    Column {
                                        Text(acc.fullName, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${acc.email} • ${acc.authMethod.label}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                OutlinedButton(onClick = { onSwitchSavedAccount(acc) }) {
                                    Text("Pilih")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordRuleRow(label: String, passed: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = if (passed) DamarSuccess else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (passed) DamarSuccess else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
