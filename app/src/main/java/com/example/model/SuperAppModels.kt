package com.example.model

import androidx.annotation.DrawableRes

enum class AuthMethod(val label: String) {
    PHONE("Nomor Telepon"),
    EMAIL("Email"),
    GOOGLE("Google")
}

data class UserAccount(
    val userId: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val authMethod: AuthMethod,
    val passwordHashLabel: String = "••••••••",
    val isVerified: Boolean = true,
    val twoFactorEnabled: Boolean = true
)

data class WalletTransaction(
    val id: String,
    val title: String,
    val category: String,
    val amountIdr: Long,
    val isCredit: Boolean,
    val timestamp: String
)

data class DealVoucher(
    val id: String,
    val code: String,
    val title: String,
    val discountLabel: String,
    val minSpendIdr: Long,
    val validUntil: String,
    val isClaimed: Boolean = false
)

data class LiveStreamRoom(
    val id: String,
    val hostName: String,
    val title: String,
    val category: String,
    val viewerCount: Int,
    val featuredItemId: String,
    val featuredPriceIdr: Long,
    @DrawableRes val thumbnailResId: Int,
    val liveComments: List<String>
)

data class VideoFeedItem(
    val id: String,
    val creatorName: String,
    val caption: String,
    val durationLabel: String,
    val likesCount: Int,
    val isLiked: Boolean = false,
    val linkedItemId: String,
    @DrawableRes val coverResId: Int
)

enum class ServiceGroupCategory(val label: String) {
    PEMBAYARAN("Pembayaran"),
    TAGIHAN("Tagihan"),
    PEMERINTAH("Layanan Pemerintah"),
    TRANSPORTASI("Transportasi & Akomodasi"),
    KEUANGAN("Keuangan"),
    LAYANAN("Layanan")
}

data class DigitalServiceProduct(
    val id: String,
    val group: ServiceGroupCategory,
    val name: String,
    val inputLabel: String,
    val inputHint: String,
    val baseAdminFeeIdr: Long,
    val quickAmounts: List<Long>
)

data class DigitalTransactionRecord(
    val id: String,
    val serviceName: String,
    val groupLabel: String,
    val targetNumber: String,
    val amountIdr: Long,
    val timestamp: String,
    val status: String = "Sukses"
)

data class SavedAddress(
    val id: String,
    val label: String,
    val recipientName: String,
    val phone: String,
    val fullAddress: String,
    val isPrimary: Boolean
)

data class BankCardAccount(
    val id: String,
    val bankOrBrand: String,
    val maskedNumber: String,
    val holderName: String,
    val type: String
)

data class BlockedUserItem(
    val id: String,
    val name: String,
    val reason: String
)

data class AccountPreferences(
    val twoFactorAuth: Boolean = true,
    val biometricLogin: Boolean = true,
    val allowChatCustomOffers: Boolean = true,
    val chatReadReceipts: Boolean = true,
    val autoConfirmDeliveryDays: Int = 3,
    val notifPromoDeals: Boolean = true,
    val notifOrderUpdates: Boolean = true,
    val notifDesignRevisions: Boolean = true,
    val privateActivityHistory: Boolean = false,
    val languageCode: String = "Bahasa Indonesia"
)

data class CustomerServiceMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val timestamp: String
)

enum class MfaChannel(val label: String, val subtitle: String) {
    SMS_OTP("OTP via SMS", "Kode 6 digit ke nomor telepon terdaftar"),
    SECURITY_EMAIL("Email Keamanan", "Verifikasi kode & tautan ke email keamanan"),
    QR_SCAN("Pemindaian Kode QR", "Pindai tantangan QR terenkripsi Tier 4")
}

data class TrustedDevice(
    val id: String,
    val deviceName: String,
    val osLabel: String,
    val location: String,
    val lastActive: String,
    val isCurrentDevice: Boolean = false
)

data class SecurityQuestionConfig(
    val question: String = "Apa nama kota kelahiran ibu kandung Anda?",
    val answerNormalized: String = "bandung",
    val hint: String = "Contoh default: Bandung (dapat diubah)"
)

enum class HighRiskActionType(val label: String, val description: String) {
    WITHDRAW_WALLET("Penarikan Saldo MyDamarPay Plus", "Transfer dana keluar ke rekening bank tertaut"),
    WITHDRAW_SELLER("Penarikan Saldo Mitra Penjual", "Pencairan saldo toko ke rekening terdaftar"),
    CHANGE_PASSWORD("Perubahan Kata Sandi Aktif", "Mengubah kredensial akses utama akun"),
    ADD_BANK_CARD("Penambahan Rekening / Kartu Bank", "Menautkan instrumen keuangan baru"),
    MANAGE_TRUSTED_DEVICE("Kelola Perangkat Tepercaya", "Menambah atau mencabut akses perangkat (maks. 3)"),
    DELETE_ACCOUNT("Pengajuan Penghapusan Akun", "Menonaktifkan akun dan data pribadi secara permanen")
}

enum class KycDocumentType(val label: String, val idFieldLabel: String, val idHint: String) {
    KTP("KTP (WNI)", "NIK (16 Digit)", "3273010101950001"),
    KITAS("KITAS (WNA)", "Nomor KITAS", "2C11AB12345")
}

enum class KycStatus(val label: String) {
    UNVERIFIED("Belum Verifikasi"),
    VERIFIED("Terverifikasi Tier 4")
}

data class KycProfile(
    val status: KycStatus = KycStatus.UNVERIFIED,
    val documentType: KycDocumentType = KycDocumentType.KTP,
    val documentNumberMasked: String = "",
    val fullNameOnId: String = "",
    val birthDate: String = "",
    val documentPhotoLabel: String = "",
    val isMyDamarPayPlusActive: Boolean = false,
    val isSellerRegistered: Boolean = false,
    val verifiedAt: String = ""
)

