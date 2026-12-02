package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.model.AccountPreferences
import com.example.model.AuthMethod
import com.example.model.BankCardAccount
import com.example.model.CartItem
import com.example.model.ChatMessage
import com.example.model.CourierOption
import com.example.model.CustomerServiceMessage
import com.example.model.DesignBrief
import com.example.model.DesignMilestone
import com.example.model.DesignPackageTier
import com.example.model.DigitalServiceProduct
import com.example.model.DigitalTransactionRecord
import com.example.model.EscrowStatus
import com.example.model.KycDocumentType
import com.example.model.KycStatus
import com.example.model.ListingType
import com.example.model.MarketplaceItem
import com.example.model.MfaChannel
import com.example.model.OrderRecord
import com.example.model.PaymentMethod
import com.example.model.PhysicalVariant
import com.example.model.ReviewItem
import com.example.model.SavedAddress
import com.example.model.SecurityQuestionConfig
import com.example.model.ServiceGroupCategory
import com.example.model.ServicePackage
import com.example.model.TrackingStep
import com.example.model.TrustedDevice
import com.example.model.UserAccount
import com.example.model.WalletTransaction
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyDamarViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MyDamarUiState())
    val uiState: StateFlow<MyDamarUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    val next = if (state.flashCountdownSeconds > 0) state.flashCountdownSeconds - 1 else 5_400
                    state.copy(flashCountdownSeconds = next)
                }
            }
        }
    }

    fun toggleDarkMode() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                selectedItemId = null,
                showCartScreen = false,
                showChatScreen = false,
                showSellerCenterScreen = false,
                activeChatThreadId = null,
                selectedOrderForWorkspaceId = null
            )
        }
    }

    fun openCartScreen(visible: Boolean) {
        _uiState.update {
            it.copy(
                showCartScreen = visible,
                showChatScreen = false,
                showSellerCenterScreen = false,
                selectedItemId = null
            )
        }
    }

    fun openChatScreen(visible: Boolean) {
        _uiState.update {
            it.copy(
                showChatScreen = visible,
                showCartScreen = false,
                showSellerCenterScreen = false,
                selectedItemId = null
            )
        }
    }

    fun openSellerCenterScreen(visible: Boolean) {
        _uiState.update {
            it.copy(
                showSellerCenterScreen = visible,
                showCartScreen = false,
                showChatScreen = false,
                selectedItemId = null
            )
        }
    }

    fun openAuthScreen(visible: Boolean, isRegister: Boolean = false) {
        _uiState.update {
            it.copy(
                showAuthScreen = visible,
                authInitialIsRegister = isRegister
            )
        }
    }

    fun validateTier4Password(password: String): String? {
        if (password.length !in 8..16) {
            return "Kata sandi wajib 8–16 karakter."
        }
        if (!password.any { it.isUpperCase() } || !password.any { it.isLowerCase() }) {
            return "Kata sandi wajib kombinasi huruf besar dan huruf kecil."
        }
        if (!password.any { it.isDigit() }) {
            return "Kata sandi wajib mengandung minimal 1 angka."
        }
        if (!password.any { !it.isLetterOrDigit() }) {
            return "Kata sandi wajib mengandung simbol (mis. @, #, !, $)."
        }
        return null
    }

    fun validateAuthStepOne(
        method: AuthMethod,
        identifier: String,
        password: String
    ): String? {
        val cleanId = identifier.trim()
        when (method) {
            AuthMethod.PHONE -> {
                if (cleanId.length < 9 || !cleanId.all { it.isDigit() || it == '+' }) {
                    return "Masukkan nomor telepon yang valid (minimal 9 digit)."
                }
            }
            AuthMethod.EMAIL -> {
                if (!cleanId.contains("@") || !cleanId.contains(".")) {
                    return "Masukkan alamat email yang valid."
                }
            }
            AuthMethod.GOOGLE -> Unit
        }
        if (method != AuthMethod.GOOGLE) {
            return validateTier4Password(password)
        }
        return null
    }

    fun generateMfaDemoCode(channel: MfaChannel, target: String): String {
        val code = ((100_000..999_999).random()).toString()
        val msg = when (channel) {
            MfaChannel.SMS_OTP -> "OTP SMS Tier 4 dikirim ke $target (Kode demo: $code)"
            MfaChannel.SECURITY_EMAIL -> "Kode Email Keamanan dikirim ke $target (Kode demo: $code)"
            MfaChannel.QR_SCAN -> "Tantangan QR Tier 4 siap dipindai (Token: DMR-$code)"
        }
        showSnackbar(msg)
        return code
    }

    fun submitAuth(
        isRegister: Boolean,
        method: AuthMethod,
        identifier: String,
        fullName: String,
        password: String,
        mfaChannel: MfaChannel = MfaChannel.SMS_OTP
    ): String? {
        val validationError = validateAuthStepOne(method, identifier, password)
        if (validationError != null) return validationError

        val cleanId = identifier.trim()
        val resolvedName = when {
            fullName.isNotBlank() -> fullName.trim()
            method == AuthMethod.GOOGLE -> cleanId.substringBefore("@").replaceFirstChar { it.uppercase() }
            method == AuthMethod.EMAIL -> cleanId.substringBefore("@").replaceFirstChar { it.uppercase() }
            else -> "Pengguna ${cleanId.takeLast(4)}"
        }

        val newUser = UserAccount(
            userId = "usr_${System.currentTimeMillis()}",
            fullName = resolvedName,
            email = if (method == AuthMethod.PHONE) "$resolvedName@mydamar.id".lowercase().replace(" ", "") else cleanId,
            phone = if (method == AuthMethod.PHONE) cleanId else "081200009999",
            authMethod = method
        )

        val actionWord = if (isRegister) "Registrasi" else "Masuk"
        val successMsg = "Success! $actionWord via ${method.label} & MFA ${mfaChannel.label} terverifikasi di Server Tier 4."

        _uiState.update { state ->
            val updatedAccounts = (listOf(newUser) + state.savedAccounts.filterNot {
                it.email.equals(newUser.email, ignoreCase = true) && it.phone == newUser.phone
            }).take(5)
            state.copy(
                currentUser = newUser,
                savedAccounts = updatedAccounts,
                showAuthScreen = false,
                authSuccessBanner = successMsg,
                snackbarMessage = successMsg
            )
        }
        return null
    }

    fun clearAuthSuccessBanner() {
        _uiState.update { it.copy(authSuccessBanner = null) }
    }

    fun switchAccount(account: UserAccount) {
        _uiState.update {
            it.copy(
                currentUser = account,
                showAuthScreen = false,
                authSuccessBanner = "Success! Akun aktif diganti ke ${account.fullName}.",
                snackbarMessage = "Beralih ke akun ${account.fullName}"
            )
        }
    }

    fun logoutAccount() {
        _uiState.update {
            it.copy(
                currentUser = null,
                showAuthScreen = true,
                authInitialIsRegister = false,
                snackbarMessage = "Anda telah keluar dari akun. Silakan masuk kembali."
            )
        }
    }

    fun requestAccountDeletion() {
        _uiState.update {
            it.copy(pendingHighRiskAction = PendingHighRiskAction.DeleteAccount)
        }
    }

    fun topUpWallet(amountIdr: Long, methodLabel: String) {
        if (amountIdr <= 0L) return
        val tx = WalletTransaction(
            id = "wt_${System.currentTimeMillis()}",
            title = "Top Up Saldo via $methodLabel",
            category = "Top Up",
            amountIdr = amountIdr,
            isCredit = true,
            timestamp = "Baru saja"
        )
        _uiState.update { state ->
            state.copy(
                walletBalanceIdr = state.walletBalanceIdr + amountIdr,
                walletHistory = listOf(tx) + state.walletHistory,
                snackbarMessage = "Success! Saldo Dompet My Damar bertambah."
            )
        }
    }

    fun requestWalletWithdrawal(amountIdr: Long, bankLabel: String) {
        val state = _uiState.value
        if (!state.kycProfile.isMyDamarPayPlusActive) {
            _uiState.update {
                it.copy(
                    showKycSheet = true,
                    kycPurposeLabel = "Aktivasi MyDamarPay Plus (Wajib KTP/KITAS)",
                    snackbarMessage = "Verifikasi KYC KTP/KITAS diperlukan untuk MyDamarPay Plus & penarikan saldo."
                )
            }
            return
        }
        if (amountIdr <= 0L || amountIdr > state.walletBalanceIdr) {
            showSnackbar("Nominal penarikan melebihi saldo MyDamarPay Plus.")
            return
        }
        _uiState.update {
            it.copy(pendingHighRiskAction = PendingHighRiskAction.WithdrawWallet(amountIdr, bankLabel))
        }
    }

    fun openKycSheet(visible: Boolean, purpose: String = "MyDamarPay Plus & Akun Penjual") {
        _uiState.update { it.copy(showKycSheet = visible, kycPurposeLabel = purpose) }
    }

    fun submitKycVerification(
        docType: KycDocumentType,
        docNumber: String,
        fullNameOnId: String,
        birthDate: String,
        photoLabel: String
    ): String? {
        val cleanNum = docNumber.trim()
        if (docType == KycDocumentType.KTP && (cleanNum.length != 16 || !cleanNum.all { it.isDigit() })) {
            return "NIK KTP wajib tepat 16 digit angka."
        }
        if (docType == KycDocumentType.KITAS && cleanNum.length < 8) {
            return "Nomor KITAS minimal 8 karakter alfanumerik."
        }
        if (fullNameOnId.trim().length < 3) return "Masukkan nama lengkap sesuai ${docType.label}."
        if (birthDate.trim().length < 6) return "Masukkan tanggal lahir sesuai identitas."
        if (photoLabel.isBlank()) return "Lampirkan foto ${docType.label} melalui Photo Picker atau Kamera."

        val masked = "${cleanNum.take(4)} •••• •••• ${cleanNum.takeLast(4)}"
        _uiState.update { state ->
            state.copy(
                kycProfile = state.kycProfile.copy(
                    status = KycStatus.VERIFIED,
                    documentType = docType,
                    documentNumberMasked = masked,
                    fullNameOnId = fullNameOnId.trim().uppercase(),
                    birthDate = birthDate.trim(),
                    documentPhotoLabel = photoLabel,
                    isMyDamarPayPlusActive = true,
                    isSellerRegistered = true,
                    verifiedAt = "Baru saja • Terenkripsi HSM Tier 4"
                ),
                currentUser = state.currentUser?.copy(isVerified = true),
                showKycSheet = false,
                snackbarMessage = "Success! KYC ${docType.label} terverifikasi. MyDamarPay Plus & Akun Penjual aktif!"
            )
        }
        return null
    }

    fun updateSecurityQuestion(question: String, answer: String): String? {
        if (question.trim().length < 8) return "Pertanyaan keamanan minimal 8 karakter."
        if (answer.trim().length < 3) return "Jawaban keamanan minimal 3 karakter."
        _uiState.update { state ->
            state.copy(
                securityQuestion = SecurityQuestionConfig(
                    question = question.trim(),
                    answerNormalized = answer.trim().lowercase(),
                    hint = "Diperbarui oleh Anda di Pengaturan Keamanan"
                ),
                snackbarMessage = "Pertanyaan keamanan Tier 4 diperbarui!"
            )
        }
        return null
    }

    fun requestAddTrustedDevice(deviceName: String, osLabel: String): String? {
        if (_uiState.value.trustedDevices.size >= 3) {
            return "Batas maksimal 3 perangkat tepercaya tercapai. Cabut akses salah satu perangkat terlebih dahulu."
        }
        if (deviceName.trim().length < 3) return "Masukkan nama perangkat yang valid."
        _uiState.update {
            it.copy(pendingHighRiskAction = PendingHighRiskAction.AddTrustedDevice(deviceName.trim(), osLabel.ifBlank { "Android / Web TLS 1.3" }))
        }
        return null
    }

    fun requestRevokeTrustedDevice(deviceId: String) {
        val target = _uiState.value.trustedDevices.find { it.id == deviceId } ?: return
        if (target.isCurrentDevice) {
            showSnackbar("Perangkat aktif saat ini tidak dapat dicabut dari sesi ini.")
            return
        }
        _uiState.update {
            it.copy(pendingHighRiskAction = PendingHighRiskAction.RevokeTrustedDevice(deviceId))
        }
    }

    fun dismissHighRiskAction() {
        _uiState.update { it.copy(pendingHighRiskAction = null) }
    }

    fun confirmHighRiskAction(securityAnswer: String): String? {
        val state = _uiState.value
        val action = state.pendingHighRiskAction ?: return null
        if (state.trustedDevices.none { it.isCurrentDevice }) {
            return "Perangkat tidak terdaftar pada daftar perangkat tepercaya (maks. 3)."
        }
        if (securityAnswer.trim().lowercase() != state.securityQuestion.answerNormalized) {
            return "Jawaban pertanyaan keamanan tidak sesuai. Silakan periksa kembali."
        }

        when (action) {
            is PendingHighRiskAction.WithdrawWallet -> {
                val tx = WalletTransaction(
                    id = "wt_wd_${System.currentTimeMillis()}",
                    title = "Penarikan MyDamarPay Plus ke ${action.bankLabel}",
                    category = "Penarikan",
                    amountIdr = action.amountIdr,
                    isCredit = false,
                    timestamp = "Baru saja"
                )
                _uiState.update {
                    it.copy(
                        walletBalanceIdr = (it.walletBalanceIdr - action.amountIdr).coerceAtLeast(0L),
                        walletHistory = listOf(tx) + it.walletHistory,
                        pendingHighRiskAction = null,
                        snackbarMessage = "Success! Penarikan saldo MyDamarPay Plus disetujui Tier 4."
                    )
                }
            }
            is PendingHighRiskAction.WithdrawSeller -> {
                _uiState.update {
                    it.copy(
                        sellerStats = it.sellerStats.copy(
                            availableBalanceIdr = (it.sellerStats.availableBalanceIdr - action.amountIdr).coerceAtLeast(0L)
                        ),
                        pendingHighRiskAction = null,
                        snackbarMessage = "Success! Penarikan saldo mitra diproses ke rekening terdaftar."
                    )
                }
            }
            is PendingHighRiskAction.ChangePassword -> {
                _uiState.update {
                    it.copy(
                        currentUser = it.currentUser?.copy(passwordHashLabel = "•••••••• (Tier-4 SHA-256)"),
                        pendingHighRiskAction = null,
                        snackbarMessage = "Success! Kata sandi aktif (8–16 karakter) diperbarui."
                    )
                }
            }
            is PendingHighRiskAction.AddBankCard -> {
                val masked = "•••• •••• ${action.number.takeLast(4)}"
                val card = BankCardAccount(
                    id = "card_${System.currentTimeMillis()}",
                    bankOrBrand = action.bankOrBrand.trim(),
                    maskedNumber = masked,
                    holderName = action.holder.ifBlank { "MY DAMAR USER" }.uppercase(),
                    type = action.type
                )
                _uiState.update {
                    it.copy(
                        bankCards = it.bankCards + card,
                        pendingHighRiskAction = null,
                        snackbarMessage = "Success! ${card.bankOrBrand} ditautkan dengan proteksi Tier 4."
                    )
                }
            }
            is PendingHighRiskAction.AddTrustedDevice -> {
                if (state.trustedDevices.size >= 3) {
                    _uiState.update { it.copy(pendingHighRiskAction = null) }
                    return "Batas maksimal 3 perangkat tepercaya sudah penuh."
                }
                val newDev = TrustedDevice(
                    id = "dev_${System.currentTimeMillis()}",
                    deviceName = action.deviceName,
                    osLabel = action.osLabel,
                    location = state.shippingDestinationCity,
                    lastActive = "Baru ditambahkan",
                    isCurrentDevice = false
                )
                _uiState.update {
                    it.copy(
                        trustedDevices = it.trustedDevices + newDev,
                        pendingHighRiskAction = null,
                        snackbarMessage = "Success! Perangkat '${newDev.deviceName}' ditambahkan (${it.trustedDevices.size + 1}/3)."
                    )
                }
            }
            is PendingHighRiskAction.RevokeTrustedDevice -> {
                _uiState.update {
                    it.copy(
                        trustedDevices = it.trustedDevices.filterNot { d -> d.id == action.deviceId },
                        pendingHighRiskAction = null,
                        snackbarMessage = "Success! Akses perangkat tepercaya telah dicabut."
                    )
                }
            }
            PendingHighRiskAction.DeleteAccount -> {
                _uiState.update {
                    it.copy(
                        currentUser = null,
                        pendingHighRiskAction = null,
                        showAuthScreen = true,
                        authInitialIsRegister = true,
                        snackbarMessage = "Permintaan penghapusan akun terverifikasi & dicatat sesuai kebijakan."
                    )
                }
            }
        }
        return null
    }

    fun claimDealVoucher(dealId: String) {
        _uiState.update { state ->
            val updated = state.deals.map {
                if (it.id == dealId) it.copy(isClaimed = true) else it
            }
            val claimed = updated.find { it.id == dealId }
            state.copy(
                deals = updated,
                snackbarMessage = "Voucher ${claimed?.code ?: ""} berhasil diklaim!"
            )
        }
    }

    fun postLiveComment(roomId: String, comment: String) {
        val clean = comment.trim()
        if (clean.isEmpty()) return
        val sender = _uiState.value.currentUser?.fullName?.substringBefore(" ") ?: "Anda"
        _uiState.update { state ->
            state.copy(
                liveRooms = state.liveRooms.map { room ->
                    if (room.id == roomId) {
                        room.copy(liveComments = room.liveComments + "$sender: $clean")
                    } else room
                }
            )
        }
    }

    fun toggleVideoLike(videoId: String) {
        _uiState.update { state ->
            state.copy(
                videos = state.videos.map { v ->
                    if (v.id == videoId) {
                        val nextLiked = !v.isLiked
                        v.copy(
                            isLiked = nextLiked,
                            likesCount = if (nextLiked) v.likesCount + 1 else (v.likesCount - 1).coerceAtLeast(0)
                        )
                    } else v
                }
            )
        }
    }

    fun payDigitalService(
        product: DigitalServiceProduct,
        targetNumber: String,
        nominalIdr: Long
    ) {
        val total = nominalIdr + product.baseAdminFeeIdr
        val stateNow = _uiState.value
        if (total > stateNow.walletBalanceIdr) {
            _uiState.update { it.copy(snackbarMessage = "Saldo Dompet kurang. Silakan Top Up saldo terlebih dahulu.") }
            return
        }

        val record = DigitalTransactionRecord(
            id = "DIG-${System.currentTimeMillis().toString().takeLast(6)}",
            serviceName = product.name,
            groupLabel = product.group.label,
            targetNumber = targetNumber.ifBlank { product.inputHint },
            amountIdr = total,
            timestamp = "Baru saja"
        )
        val walletTx = WalletTransaction(
            id = "wt_${System.currentTimeMillis()}",
            title = "Bayar ${product.name} ($targetNumber)",
            category = product.group.label,
            amountIdr = total,
            isCredit = false,
            timestamp = "Baru saja"
        )

        _uiState.update { state ->
            val extraGold = if (product.id == "fin_emas") (nominalIdr / 1_450_000.0) else 0.0
            val extraInvest = if (product.id == "fin_invest") nominalIdr else 0L
            state.copy(
                walletBalanceIdr = state.walletBalanceIdr - total,
                damarCoins = state.damarCoins + 250,
                goldSavingsGrams = state.goldSavingsGrams + extraGold,
                smartInvestmentIdr = state.smartInvestmentIdr + extraInvest,
                walletHistory = listOf(walletTx) + state.walletHistory,
                digitalTransactions = listOf(record) + state.digitalTransactions,
                snackbarMessage = "Success! Pembayaran ${product.name} berhasil (+250 Koin Damar)."
            )
        }
    }

    fun updateAccountPreferences(transform: (AccountPreferences) -> AccountPreferences) {
        _uiState.update { it.copy(accountPreferences = transform(it.accountPreferences)) }
    }

    fun updateActivePassword(newPassword: String): String? {
        val error = validateTier4Password(newPassword)
        if (error != null) return error
        _uiState.update {
            it.copy(pendingHighRiskAction = PendingHighRiskAction.ChangePassword(newPassword))
        }
        return null
    }

    fun addSavedAddress(label: String, recipient: String, phone: String, fullAddress: String) {
        if (label.isBlank() || fullAddress.isBlank()) return
        val addr = SavedAddress(
            id = "addr_${System.currentTimeMillis()}",
            label = label.trim(),
            recipientName = recipient.ifBlank { _uiState.value.currentUser?.fullName ?: "Pembeli" },
            phone = phone.ifBlank { "081234567890" },
            fullAddress = fullAddress.trim(),
            isPrimary = false
        )
        _uiState.update { state ->
            state.copy(
                savedAddresses = state.savedAddresses + addr,
                snackbarMessage = "Alamat '${addr.label}' ditambahkan."
            )
        }
    }

    fun setPrimaryAddress(addressId: String) {
        _uiState.update { state ->
            val selected = state.savedAddresses.find { it.id == addressId }
            state.copy(
                savedAddresses = state.savedAddresses.map { it.copy(isPrimary = it.id == addressId) },
                shippingDestinationCity = selected?.label ?: state.shippingDestinationCity,
                snackbarMessage = "Alamat utama diubah ke ${selected?.label ?: "Alamat dipilih"}"
            )
        }
    }

    fun addBankCard(bankOrBrand: String, number: String, holder: String, type: String) {
        if (bankOrBrand.isBlank() || number.length < 4) return
        _uiState.update {
            it.copy(
                pendingHighRiskAction = PendingHighRiskAction.AddBankCard(
                    bankOrBrand = bankOrBrand.trim(),
                    number = number,
                    holder = holder,
                    type = type
                )
            )
        }
    }

    fun unblockUser(blockedId: String) {
        _uiState.update { state ->
            state.copy(
                blockedUsers = state.blockedUsers.filterNot { it.id == blockedId },
                snackbarMessage = "Pengguna dibuka blokirnya."
            )
        }
    }

    fun sendCustomerServiceMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val userMsg = CustomerServiceMessage("cs_u_${System.currentTimeMillis()}", true, clean, "Baru saja")
        _uiState.update { state ->
            state.copy(csMessages = state.csMessages + userMsg)
        }
        viewModelScope.launch {
            delay(700L)
            val botReply = CustomerServiceMessage(
                id = "cs_b_${System.currentTimeMillis()}",
                fromUser = false,
                text = "Tiket #CS-${System.currentTimeMillis().toString().takeLast(4)} dibuat. Tim Customer Service My Damar siap membantu kebutuhan Anda.",
                timestamp = "Baru saja"
            )
            _uiState.update { state ->
                state.copy(csMessages = state.csMessages + botReply)
            }
        }
    }

    // Existing Marketplace Actions
    fun updateSearchQuery(query: String) { _uiState.update { it.copy(searchQuery = query) } }
    fun selectFilter(filter: CatalogFilter) { _uiState.update { it.copy(activeFilter = filter) } }
    fun openItemDetail(itemId: String) { _uiState.update { it.copy(selectedItemId = itemId) } }
    fun closeItemDetail() { _uiState.update { it.copy(selectedItemId = null) } }
    fun openDesignBriefSheet(itemId: String?) { _uiState.update { it.copy(showDesignBriefSheetForItemId = itemId) } }
    fun setArchitectureSheetVisible(visible: Boolean) { _uiState.update { it.copy(showArchitectureSheet = visible) } }
    fun setPermissionsSheetVisible(visible: Boolean) { _uiState.update { it.copy(showPermissionsSheet = visible) } }
    fun clearSnackbar() { _uiState.update { it.copy(snackbarMessage = null) } }
    fun showSnackbar(message: String) { _uiState.update { it.copy(snackbarMessage = message) } }

    fun updateShippingDestinationCity(city: String) {
        _uiState.update {
            it.copy(
                shippingDestinationCity = city,
                snackbarMessage = "Kota tujuan pengiriman diperbarui: $city"
            )
        }
    }

    fun addPhysicalToCart(item: MarketplaceItem, variant: PhysicalVariant, qty: Int = 1) {
        if (variant.stock < qty) {
            showSnackbar("Stok varian tidak mencukupi.")
            return
        }
        _uiState.update { state ->
            val existing = state.cartItems.find {
                it.item.id == item.id && it.selectedVariant?.id == variant.id
            }
            val updatedCart = if (existing != null) {
                state.cartItems.map {
                    if (it.id == existing.id) it.copy(quantity = (it.quantity + qty).coerceAtMost(variant.stock))
                    else it
                }
            } else {
                state.cartItems + CartItem(
                    id = "cart_${System.currentTimeMillis()}",
                    item = item,
                    quantity = qty,
                    selectedVariant = variant,
                    isSelected = true
                )
            }
            state.copy(
                cartItems = updatedCart,
                snackbarMessage = "Ditambahkan ke keranjang: ${item.title} (${variant.label})"
            )
        }
    }

    fun addDesignServiceToCart(item: MarketplaceItem, pkg: ServicePackage, brief: DesignBrief) {
        _uiState.update { state ->
            val newCartItem = CartItem(
                id = "cart_design_${System.currentTimeMillis()}",
                item = item,
                quantity = 1,
                selectedPackage = pkg,
                designBrief = brief,
                isSelected = true
            )
            state.copy(
                cartItems = state.cartItems + newCartItem,
                showDesignBriefSheetForItemId = null,
                snackbarMessage = "Brief '${brief.brandName}' (${pkg.tier.label}) masuk ke Keranjang Terpadu!"
            )
        }
    }

    fun toggleCartItemSelected(cartId: String) {
        _uiState.update { state ->
            state.copy(cartItems = state.cartItems.map {
                if (it.id == cartId) it.copy(isSelected = !it.isSelected) else it
            })
        }
    }

    fun updateCartQuantity(cartId: String, delta: Int) {
        _uiState.update { state ->
            val updated = state.cartItems.mapNotNull { cart ->
                if (cart.id != cartId) cart
                else {
                    val nextQty = cart.quantity + delta
                    if (nextQty <= 0) null else cart.copy(quantity = nextQty)
                }
            }
            state.copy(cartItems = updated)
        }
    }

    fun selectCourier(courier: CourierOption) { _uiState.update { it.copy(selectedCourier = courier) } }
    fun selectPaymentMethod(method: PaymentMethod) { _uiState.update { it.copy(selectedPaymentMethod = method) } }

    fun selectCheckoutDeal(dealId: String?) {
        _uiState.update { state ->
            val nextId = if (state.selectedCheckoutDealId == dealId) null else dealId
            val deal = state.deals.find { it.id == nextId }
            val msg = when {
                nextId == null -> "Voucher checkout dilepas."
                deal != null && state.itemsSubtotalIdr < deal.minSpendIdr ->
                    "Minimal belanja ${deal.minSpendIdr / 1000}rb untuk memakai ${deal.code}."
                deal != null -> "Voucher ${deal.code} diterapkan di Checkout!"
                else -> null
            }
            state.copy(selectedCheckoutDealId = nextId, snackbarMessage = msg)
        }
    }

    fun submitUnifiedCheckout() {
        val state = _uiState.value
        val selected = state.cartItems.filter { it.isSelected }
        if (selected.isEmpty()) {
            showSnackbar("Pilih minimal 1 item di keranjang.")
            return
        }
        val totalToPay = state.grandTotalIdr
        val isPayingWithWallet = state.selectedPaymentMethod.id == "pay_wallet"
        if (isPayingWithWallet && state.walletBalanceIdr < totalToPay) {
            showSnackbar("Saldo MyDamarPay tidak mencukupi. Top Up atau pilih metode bayar lain.")
            return
        }

        val nowStamp = "Baru saja"
        val newOrders = selected.mapIndexed { idx, cart ->
            val baseNum = 8900 + state.orders.size + idx
            if (cart.item.type == ListingType.PHYSICAL_PRODUCT) {
                OrderRecord(
                    orderId = "DMR-2026-$baseNum",
                    createdAt = nowStamp,
                    itemType = ListingType.PHYSICAL_PRODUCT,
                    title = cart.item.title,
                    sellerName = cart.item.sellerName,
                    subtitle = "${cart.selectedVariant?.label ?: "Reguler"} (${cart.quantity}x)",
                    totalPaidIdr = cart.totalPriceIdr + (if (idx == 0) state.shippingCostIdr else 0L),
                    escrowStatus = EscrowStatus.HELD_IN_ESCROW,
                    paymentMethodName = state.selectedPaymentMethod.name,
                    courierName = "${state.selectedCourier.name} ${state.selectedCourier.serviceName}",
                    trackingNumber = "AWB-DMR-${baseNum}ID",
                    trackingSteps = listOf(
                        TrackingStep(nowStamp, "Dana ditahan aman di Escrow My Damar", "Payment Gateway", true),
                        TrackingStep(nowStamp, "Nomor resi AWB otomatis dibuat untuk ${state.selectedCourier.name}", "API Logistik", true),
                        TrackingStep("Menunggu", "Penjual menjadwalkan pickup kurir", cart.item.sellerCity, false)
                    )
                )
            } else {
                OrderRecord(
                    orderId = "DMR-2026-$baseNum",
                    createdAt = nowStamp,
                    itemType = ListingType.DESIGN_SERVICE,
                    title = cart.item.title,
                    sellerName = cart.item.sellerName,
                    subtitle = "Paket ${cart.selectedPackage?.tier?.label ?: "Custom"} • ${cart.designBrief?.brandName ?: "Proyek"}",
                    totalPaidIdr = cart.totalPriceIdr,
                    escrowStatus = EscrowStatus.PREVIEW_READY,
                    paymentMethodName = state.selectedPaymentMethod.name,
                    designBrief = cart.designBrief,
                    milestone = DesignMilestone(
                        currentStage = "Milestone 1/2 • Draf Awal Watermark Siap",
                        revisionUsed = 0,
                        revisionMax = cart.selectedPackage?.revisionLimit ?: 3,
                        previewResId = cart.item.imageResId,
                        isWatermarkUnlocked = false
                    )
                )
            }
        }
        val remainingCart = state.cartItems.filterNot { it.isSelected }
        val totalEscrowAdded = selected.sumOf { it.totalPriceIdr }
        val updatedListings = state.listings.map { listing ->
            val purchasedVariants = selected.filter { it.item.id == listing.id && it.selectedVariant != null }
            if (purchasedVariants.isEmpty()) listing
            else listing.copy(
                soldCount = listing.soldCount + purchasedVariants.sumOf { it.quantity },
                physicalVariants = listing.physicalVariants.map { v ->
                    val qtyBought = purchasedVariants.filter { it.selectedVariant?.id == v.id }.sumOf { it.quantity }
                    if (qtyBought > 0) v.copy(stock = (v.stock - qtyBought).coerceAtLeast(0)) else v
                }
            )
        }
        val nextWalletHistory = if (isPayingWithWallet) {
            val walletTx = WalletTransaction(
                id = "wt_chk_${System.currentTimeMillis()}",
                title = "Pembayaran Terpadu (${selected.size} item)",
                category = "Belanja",
                amountIdr = totalToPay,
                isCredit = false,
                timestamp = nowStamp
            )
            listOf(walletTx) + state.walletHistory
        } else {
            state.walletHistory
        }
        _uiState.update {
            it.copy(
                listings = updatedListings,
                cartItems = remainingCart,
                selectedCheckoutDealId = null,
                walletBalanceIdr = if (isPayingWithWallet) (it.walletBalanceIdr - totalToPay).coerceAtLeast(0L) else it.walletBalanceIdr,
                damarCoins = it.damarCoins + if (isPayingWithWallet) 500 else 150,
                walletHistory = nextWalletHistory,
                orders = newOrders + it.orders,
                showCartScreen = false,
                activeTab = MainTab.ORDERS,
                sellerStats = it.sellerStats.copy(
                    pendingEscrowIdr = it.sellerStats.pendingEscrowIdr + totalEscrowAdded
                ),
                snackbarMessage = "Checkout terpadu sukses! ${newOrders.size} pesanan dilindungi Escrow."
            )
        }
    }

    fun openOrderWorkspace(orderId: String?) { _uiState.update { it.copy(selectedOrderForWorkspaceId = orderId) } }

    fun advancePhysicalTracking(orderId: String) {
        _uiState.update { state ->
            var releasedAmount = 0L
            val updated = state.orders.map { order ->
                if (order.orderId != orderId || order.itemType != ListingType.PHYSICAL_PRODUCT || order.escrowStatus == EscrowStatus.RELEASED_TO_SELLER) order
                else {
                    releasedAmount = order.totalPaidIdr
                    val newStep = TrackingStep("Baru saja", "Paket telah diterima pembeli & terverifikasi", "Alamat Tujuan", true)
                    order.copy(
                        escrowStatus = EscrowStatus.RELEASED_TO_SELLER,
                        trackingSteps = listOf(newStep) + order.trackingSteps.map { it.copy(isCompleted = true) }
                    )
                }
            }
            state.copy(
                orders = updated,
                sellerStats = state.sellerStats.copy(
                    availableBalanceIdr = state.sellerStats.availableBalanceIdr + releasedAmount,
                    pendingEscrowIdr = (state.sellerStats.pendingEscrowIdr - releasedAmount).coerceAtLeast(0L),
                    completedOrders = state.sellerStats.completedOrders + if (releasedAmount > 0L) 1 else 0
                ),
                snackbarMessage = "Pesanan barang dikonfirmasi tiba. Dana Escrow cair ke penjual!"
            )
        }
    }

    fun requestDesignRevision(orderId: String, note: String) {
        val cleanNote = note.trim()
        if (cleanNote.isEmpty()) return
        _uiState.update { state ->
            val updated = state.orders.map { order ->
                val ms = order.milestone ?: return@map order
                if (order.orderId != orderId) order
                else if (ms.revisionUsed >= ms.revisionMax) {
                    return@update state.copy(snackbarMessage = "Kuota revisi paket ini sudah habis.")
                } else {
                    order.copy(
                        escrowStatus = EscrowStatus.REVISION_REQUESTED,
                        milestone = ms.copy(
                            currentStage = "Revisi #${ms.revisionUsed + 1} dikirim ke Desainer",
                            revisionUsed = ms.revisionUsed + 1,
                            lastRevisionNote = cleanNote
                        )
                    )
                }
            }
            state.copy(orders = updated, snackbarMessage = "Catatan revisi terkirim via Real-time Notification.")
        }
    }

    fun approveDesignAndReleaseEscrow(orderId: String) {
        _uiState.update { state ->
            var releasedAmount = 0L
            val updated = state.orders.map { order ->
                val ms = order.milestone ?: return@map order
                if (order.orderId != orderId) order
                else {
                    releasedAmount = order.totalPaidIdr
                    order.copy(
                        escrowStatus = EscrowStatus.RELEASED_TO_SELLER,
                        milestone = ms.copy(currentStage = "Selesai • File Master Terbuka", isWatermarkUnlocked = true)
                    )
                }
            }
            state.copy(
                orders = updated,
                sellerStats = state.sellerStats.copy(
                    availableBalanceIdr = state.sellerStats.availableBalanceIdr + releasedAmount,
                    pendingEscrowIdr = (state.sellerStats.pendingEscrowIdr - releasedAmount).coerceAtLeast(0L),
                    completedOrders = state.sellerStats.completedOrders + 1
                ),
                snackbarMessage = "Escrow cair! Watermark dilepas & file master siap diunduh."
            )
        }
    }

    fun addProductReview(itemId: String, rating: Double, comment: String, photoUri: String?) {
        val clean = comment.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val updatedListings = state.listings.map { item ->
                if (item.id != itemId) item
                else {
                    val newRev = ReviewItem(
                        id = "rev_${System.currentTimeMillis()}",
                        authorName = state.currentUser?.fullName ?: "Pembeli Terverifikasi",
                        rating = rating,
                        comment = if (photoUri != null) "$clean [Foto terlampir]" else clean,
                        dateLabel = "Baru saja",
                        variantOrTier = if (item.type == ListingType.PHYSICAL_PRODUCT) "Pembelian Produk" else "Hasil Desain Final",
                        photoResId = if (photoUri != null) item.imageResId else null
                    )
                    item.copy(reviewCount = item.reviewCount + 1, reviews = listOf(newRev) + item.reviews)
                }
            }
            state.copy(listings = updatedListings, snackbarMessage = "Ulasan Anda dipublikasikan!")
        }
    }

    fun openChatForSeller(sellerId: String, itemId: String? = null) {
        _uiState.update { state ->
            val existing = state.chatThreads.find { it.sellerId == sellerId } ?: state.chatThreads.firstOrNull()
            state.copy(
                showChatScreen = true,
                showCartScreen = false,
                showSellerCenterScreen = false,
                selectedItemId = null,
                activeChatThreadId = existing?.threadId
            )
        }
    }

    fun openChatThread(threadId: String?) { _uiState.update { it.copy(activeChatThreadId = threadId) } }

    fun sendChatMessage(threadId: String, text: String, attachmentName: String? = null) {
        val clean = text.trim()
        if (clean.isEmpty() && attachmentName == null) return
        val userMsg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderIsBuyer = true,
            text = clean.ifEmpty { "Mengirim lampiran file referensi" },
            timestamp = "Baru saja",
            attachmentName = attachmentName
        )
        _uiState.update { state ->
            state.copy(chatThreads = state.chatThreads.map { t ->
                if (t.threadId == threadId) t.copy(messages = t.messages + userMsg) else t
            })
        }
        viewModelScope.launch {
            delay(850L)
            val reply = ChatMessage(
                id = "reply_${System.currentTimeMillis()}",
                senderIsBuyer = false,
                text = "Pesan diterima via WebSocket My Damar! Tim kami segera menindaklanjuti.",
                timestamp = "Baru saja"
            )
            _uiState.update { state ->
                state.copy(chatThreads = state.chatThreads.map { t ->
                    if (t.threadId == threadId) t.copy(messages = t.messages + reply) else t
                })
            }
        }
    }

    fun acceptCustomOfferIntoCart(threadId: String, messageId: String) {
        val state = _uiState.value
        val thread = state.chatThreads.find { it.threadId == threadId } ?: return
        val msg = thread.messages.find { it.id == messageId } ?: return
        val offer = msg.customOffer ?: return
        if (offer.isAccepted) return
        val linkedService = state.listings.find { it.id == thread.linkedItemId }
            ?: state.listings.first { it.type == ListingType.DESIGN_SERVICE }
        val customPkg = ServicePackage(
            tier = DesignPackageTier.PRO,
            title = offer.serviceTitle,
            priceIdr = offer.offeredPriceIdr,
            deliveryDays = offer.deliveryDays,
            revisionLimit = offer.revisionQuota,
            deliverables = listOf(offer.deliverablesSummary),
            includesSourceFiles = true
        )
        val cartItem = CartItem(
            id = "cart_offer_${offer.offerId}",
            item = linkedService,
            quantity = 1,
            selectedPackage = customPkg,
            customOfferPriceIdr = offer.offeredPriceIdr,
            designBrief = DesignBrief(
                brandName = "Penawaran Kustom (${offer.offerId})",
                dimensions = "Sesuai kesepakatan chat",
                colorPalette = listOf("#0F1E36", "#F59E0B"),
                notes = offer.deliverablesSummary
            ),
            isSelected = true
        )
        _uiState.update { current ->
            current.copy(
                cartItems = current.cartItems + cartItem,
                chatThreads = current.chatThreads.map { t ->
                    if (t.threadId != threadId) t
                    else t.copy(messages = t.messages.map { m ->
                        if (m.id == messageId) m.copy(customOffer = offer.copy(isAccepted = true)) else m
                    })
                },
                snackbarMessage = "Penawaran kustom masuk Keranjang Terpadu!"
            )
        }
    }

    fun adjustSellerVariantStock(itemId: String, variantId: String, delta: Int) {
        _uiState.update { state ->
            state.copy(listings = state.listings.map { item ->
                if (item.id != itemId) item
                else item.copy(physicalVariants = item.physicalVariants.map { v ->
                    if (v.id == variantId) v.copy(stock = (v.stock + delta).coerceAtLeast(0)) else v
                })
            })
        }
    }

    fun publishNewListing(type: ListingType, title: String, priceIdr: Long, category: String, stockOrRevision: Int) {
        if (title.isBlank() || priceIdr <= 0L) return
        val newItem = if (type == ListingType.PHYSICAL_PRODUCT) {
            MarketplaceItem(
                id = "prod_custom_${System.currentTimeMillis()}",
                type = ListingType.PHYSICAL_PRODUCT,
                title = title.trim(),
                sellerId = "seller_kayu_damar",
                sellerName = _uiState.value.sellerStats.shopName,
                sellerCity = _uiState.value.sellerStats.city,
                sellerBadge = "Mitra Terverifikasi",
                category = category.ifBlank { "Produk Baru" },
                priceIdr = priceIdr,
                rating = 5.0,
                reviewCount = 0,
                soldCount = 0,
                imageResId = R.drawable.img_product_merch_1796229264217,
                description = "Produk fisik baru dipublikasikan dari Seller Center My Damar.",
                physicalVariants = listOf(
                    PhysicalVariant("var_new_${System.currentTimeMillis()}", "Edisi Standar", 0xFF0F1E36, "Premium", stockOrRevision, 800, 0L)
                )
            )
        } else {
            MarketplaceItem(
                id = "serv_custom_${System.currentTimeMillis()}",
                type = ListingType.DESIGN_SERVICE,
                title = title.trim(),
                sellerId = "seller_karsa_visual",
                sellerName = _uiState.value.sellerStats.shopName,
                sellerCity = _uiState.value.sellerStats.city,
                sellerBadge = "Pro Designer",
                category = category.ifBlank { "Jasa Desain" },
                priceIdr = priceIdr,
                rating = 5.0,
                reviewCount = 0,
                soldCount = 0,
                imageResId = R.drawable.img_design_showcase_1796229265162,
                description = "Layanan jasa desain profesional dengan sistem milestone dan watermark preview.",
                servicePackages = listOf(
                    ServicePackage(
                        tier = DesignPackageTier.BASIC,
                        title = "Paket Utama",
                        priceIdr = priceIdr,
                        deliveryDays = 3,
                        revisionLimit = stockOrRevision.coerceAtLeast(1),
                        deliverables = listOf("Desain High-Res", "$stockOrRevision x Kuota Revisi", "File Master Vector"),
                        includesSourceFiles = true
                    )
                )
            )
        }
        _uiState.update { state ->
            state.copy(
                listings = listOf(newItem) + state.listings,
                snackbarMessage = "Berhasil mempublikasikan '${newItem.title}' ke katalog!"
            )
        }
    }

    fun deliverDesignPreviewFromSeller(orderId: String) {
        _uiState.update { state ->
            state.copy(
                orders = state.orders.map { order ->
                    val ms = order.milestone ?: return@map order
                    if (order.orderId != orderId) order
                    else order.copy(
                        escrowStatus = EscrowStatus.PREVIEW_READY,
                        milestone = ms.copy(currentStage = "Pratinjau Revisi #${ms.revisionUsed} Diunggah ke CDN")
                    )
                },
                snackbarMessage = "Pratinjau ber-watermark diunggah! Notifikasi dikirim ke pembeli."
            )
        }
    }

    fun shipPhysicalOrderFromSeller(orderId: String) {
        _uiState.update { state ->
            state.copy(
                orders = state.orders.map { order ->
                    if (order.orderId != orderId || order.itemType != ListingType.PHYSICAL_PRODUCT) order
                    else {
                        val nextStep = TrackingStep("Baru saja", "Paket diserahkan penjual ke kurir & dalam perjalanan", "Hub Sortir Kurir", true)
                        order.copy(
                            escrowStatus = EscrowStatus.IN_TRANSIT,
                            trackingSteps = listOf(nextStep) + order.trackingSteps.map { it.copy(isCompleted = true) }
                        )
                    }
                },
                snackbarMessage = "Paket berhasil diserahkan ke kurir. Status resi diperbarui!"
            )
        }
    }

    fun withdrawSellerBalance(amountIdr: Long) {
        val state = _uiState.value
        if (!state.kycProfile.isSellerRegistered) {
            _uiState.update {
                it.copy(
                    showKycSheet = true,
                    kycPurposeLabel = "Verifikasi KYC Penjual (Wajib KTP/KITAS)",
                    snackbarMessage = "Wajib verifikasi KYC KTP/KITAS sebelum menarik saldo akun penjual."
                )
            }
            return
        }
        val currentAvailable = state.sellerStats.availableBalanceIdr
        if (amountIdr <= 0L || amountIdr > currentAvailable) {
            showSnackbar("Nominal penarikan tidak valid.")
            return
        }
        _uiState.update {
            it.copy(pendingHighRiskAction = PendingHighRiskAction.WithdrawSeller(amountIdr))
        }
    }

    fun toggleLivePinnedProduct(itemId: String) {
        _uiState.update { state ->
            val updated = state.livePinnedProducts.map { prod ->
                if (prod.itemId == itemId) prod.copy(isPinned = !prod.isPinned) else prod.copy(isPinned = false)
            }
            val pinned = updated.find { it.isPinned }
            state.copy(
                livePinnedProducts = updated,
                snackbarMessage = if (pinned != null) "Produk '${pinned.title}' disematkan di Live!" else "Sematkan produk dilepas."
            )
        }
    }

    fun toggleLiveVoucherActive(voucherId: String) {
        _uiState.update { state ->
            val updated = state.liveStudioVouchers.map { v ->
                if (v.id == voucherId) v.copy(isActive = !v.isActive) else v
            }
            state.copy(liveStudioVouchers = updated)
        }
    }

    fun broadcastLiveVoucher(voucherId: String) {
        _uiState.update { state ->
            val v = state.liveStudioVouchers.find { it.id == voucherId } ?: return@update state
            val updated = state.liveStudioVouchers.map { item ->
                if (item.id == voucherId) item.copy(isActive = true, claimedCount = item.claimedCount + 1) else item
            }
            state.copy(
                liveStudioVouchers = updated,
                liveStudioComments = (state.liveStudioComments + "Host: Voucher ${v.code} (${v.discountLabel}) aktif sekarang!").takeLast(5),
                snackbarMessage = "Voucher ${v.code} dibagikan ke penonton Live!"
            )
        }
    }
}
