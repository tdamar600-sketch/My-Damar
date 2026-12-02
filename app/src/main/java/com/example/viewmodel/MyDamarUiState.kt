package com.example.viewmodel

import com.example.data.MyDamarSeedData
import com.example.data.SuperAppSeedData
import com.example.model.AccountPreferences
import com.example.model.AffiliateProductMetric
import com.example.model.BankCardAccount
import com.example.model.BlockedUserItem
import com.example.model.CartItem
import com.example.model.ChatThread
import com.example.model.CourierOption
import com.example.model.CustomerServiceMessage
import com.example.model.DealVoucher
import com.example.model.DigitalTransactionRecord
import com.example.model.KycProfile
import com.example.model.ListingType
import com.example.model.LivePinnedProduct
import com.example.model.LiveStreamRoom
import com.example.model.LiveStudioVoucher
import com.example.model.MarketplaceItem
import com.example.model.OrderRecord
import com.example.model.PaymentMethod
import com.example.model.SavedAddress
import com.example.model.SecurityQuestionConfig
import com.example.model.SellerAnalyticsSeedData
import com.example.model.SellerProfileStats
import com.example.model.TrustedDevice
import com.example.model.UserAccount
import com.example.model.VideoFeedItem
import com.example.model.WalletTransaction
import kotlin.math.ceil

enum class MainTab {
    HOME,
    LIVE_DEALS,
    SERVICES,
    ORDERS,
    ACCOUNT
}

enum class CatalogFilter(val label: String) {
    ALL("Semua"),
    PHYSICAL("Produk Fisik"),
    DESIGN("Jasa Desain"),
    FLASH("Flash Sale")
}

sealed class PendingHighRiskAction {
    data class WithdrawWallet(val amountIdr: Long, val bankLabel: String) : PendingHighRiskAction()
    data class WithdrawSeller(val amountIdr: Long) : PendingHighRiskAction()
    data class ChangePassword(val newPassword: String) : PendingHighRiskAction()
    data class AddBankCard(
        val bankOrBrand: String,
        val number: String,
        val holder: String,
        val type: String
    ) : PendingHighRiskAction()
    data class AddTrustedDevice(val deviceName: String, val osLabel: String) : PendingHighRiskAction()
    data class RevokeTrustedDevice(val deviceId: String) : PendingHighRiskAction()
    data object DeleteAccount : PendingHighRiskAction()
}

data class MyDamarUiState(
    val isDarkMode: Boolean = false,
    val activeTab: MainTab = MainTab.HOME,
    // Overlay / Sub-screens
    val showCartScreen: Boolean = false,
    val showChatScreen: Boolean = false,
    val showSellerCenterScreen: Boolean = false,
    val showAuthScreen: Boolean = false,
    val authInitialIsRegister: Boolean = false,
    // Auth & Accounts
    val currentUser: UserAccount? = SuperAppSeedData.initialAccounts.first(),
    val savedAccounts: List<UserAccount> = SuperAppSeedData.initialAccounts,
    val authSuccessBanner: String? = null,
    // Wallet & Finance
    val walletBalanceIdr: Long = 2_450_000L,
    val damarCoins: Int = 12_500,
    val goldSavingsGrams: Double = 1.85,
    val smartInvestmentIdr: Long = 3_200_000L,
    val walletHistory: List<WalletTransaction> = SuperAppSeedData.initialWalletHistory,
    // Marketplace Catalog
    val searchQuery: String = "",
    val activeFilter: CatalogFilter = CatalogFilter.ALL,
    val flashCountdownSeconds: Int = 5_420,
    val listings: List<MarketplaceItem> = MyDamarSeedData.initialListings,
    val selectedItemId: String? = null,
    val showDesignBriefSheetForItemId: String? = null,
    // Technical & Permission Modals
    val showArchitectureSheet: Boolean = false,
    val showPermissionsSheet: Boolean = false,
    val shippingDestinationCity: String = "Jakarta Selatan (Manual)",
    // Unified Cart & Orders
    val cartItems: List<CartItem> = MyDamarSeedData.initialCartItems(),
    val selectedCourier: CourierOption = MyDamarSeedData.couriers.first(),
    val selectedPaymentMethod: PaymentMethod = MyDamarSeedData.paymentMethods.first(),
    val selectedCheckoutDealId: String? = null,
    val orders: List<OrderRecord> = MyDamarSeedData.initialOrders(),
    val selectedOrderForWorkspaceId: String? = null,
    // Chat & Seller
    val chatThreads: List<ChatThread> = MyDamarSeedData.initialChatThreads(),
    val activeChatThreadId: String? = null,
    val sellerStats: SellerProfileStats = MyDamarSeedData.initialSellerStats,
    // Deals, Live & Video
    val deals: List<DealVoucher> = SuperAppSeedData.initialDeals,
    val liveRooms: List<LiveStreamRoom> = SuperAppSeedData.initialLiveRooms,
    val videos: List<VideoFeedItem> = SuperAppSeedData.initialVideos,
    // Digital Services History
    val digitalTransactions: List<DigitalTransactionRecord> = SuperAppSeedData.initialDigitalHistory,
    // Account Settings, Addresses, Banks, Blocked & CS
    val accountPreferences: AccountPreferences = AccountPreferences(),
    val savedAddresses: List<SavedAddress> = SuperAppSeedData.initialAddresses,
    val bankCards: List<BankCardAccount> = SuperAppSeedData.initialBankCards,
    val blockedUsers: List<BlockedUserItem> = SuperAppSeedData.initialBlockedUsers,
    val csMessages: List<CustomerServiceMessage> = SuperAppSeedData.initialCsMessages,
    // Tier 4 Security, Trusted Devices (max 3), High-Risk Gate & KYC (KTP/KITAS)
    val trustedDevices: List<TrustedDevice> = SuperAppSeedData.initialTrustedDevices,
    val securityQuestion: SecurityQuestionConfig = SecurityQuestionConfig(),
    val pendingHighRiskAction: PendingHighRiskAction? = null,
    val kycProfile: KycProfile = KycProfile(),
    val showKycSheet: Boolean = false,
    val kycPurposeLabel: String = "MyDamarPay Plus & Registrasi Penjual",
    // Seller Centre Affiliate & Live Studio Analytics
    val affiliateProducts: List<AffiliateProductMetric> = SellerAnalyticsSeedData.initialAffiliateProducts,
    val livePinnedProducts: List<LivePinnedProduct> = SellerAnalyticsSeedData.initialLivePinnedProducts,
    val liveStudioVouchers: List<LiveStudioVoucher> = SellerAnalyticsSeedData.initialLiveVouchers,
    val liveStudioComments: List<String> = listOf(
        "Raka: Lampu jatinya ready varian 24cm kak?",
        "Nadia: Baru checkout pakai voucher LIVEDAMAR25!",
        "Dimas: Desain kemasannya keren banget!"
    ),
    val liveStudioViewerCount: Int = 1_428,
    val snackbarMessage: String? = null
) {
    val selectedItem: MarketplaceItem?
        get() = listings.find { it.id == selectedItemId }

    val selectedOrderForWorkspace: OrderRecord?
        get() = orders.find { it.orderId == selectedOrderForWorkspaceId }

    val activeChatThread: ChatThread?
        get() = chatThreads.find { it.threadId == activeChatThreadId }

    val filteredListings: List<MarketplaceItem>
        get() = listings.filter { item ->
            val matchesFilter = when (activeFilter) {
                CatalogFilter.ALL -> true
                CatalogFilter.PHYSICAL -> item.type == ListingType.PHYSICAL_PRODUCT
                CatalogFilter.DESIGN -> item.type == ListingType.DESIGN_SERVICE
                CatalogFilter.FLASH -> item.isFlashSale
            }
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.category.lowercase().contains(q) ||
                item.sellerName.lowercase().contains(q)
            matchesFilter && matchesQuery
        }

    val physicalCartItems: List<CartItem>
        get() = cartItems.filter { it.item.type == ListingType.PHYSICAL_PRODUCT }

    val designCartItems: List<CartItem>
        get() = cartItems.filter { it.item.type == ListingType.DESIGN_SERVICE }

    val totalPhysicalWeightGrams: Int
        get() = physicalCartItems.filter { it.isSelected }.sumOf { it.totalWeightGrams }

    val shippingCostIdr: Long
        get() {
            val weight = totalPhysicalWeightGrams
            if (weight <= 0) return 0L
            val kgRoundedUp = ceil(weight / 1000.0).toLong().coerceAtLeast(1L)
            return kgRoundedUp * selectedCourier.ratePerKgIdr
        }

    val itemsSubtotalIdr: Long
        get() = cartItems.filter { it.isSelected }.sumOf { it.totalPriceIdr }

    val paymentFeeIdr: Long
        get() = if (cartItems.any { it.isSelected }) selectedPaymentMethod.feeIdr else 0L

    val voucherDiscountIdr: Long
        get() {
            val subtotal = itemsSubtotalIdr
            if (subtotal <= 0L) return 0L
            val deal = deals.find { it.id == selectedCheckoutDealId && it.isClaimed } ?: return 0L
            if (subtotal < deal.minSpendIdr) return 0L
            return when (deal.id) {
                "deal_1" -> 50_000L.coerceAtMost(subtotal)
                "deal_2" -> (subtotal * 15L / 100L).coerceAtMost(150_000L)
                "deal_3" -> shippingCostIdr.coerceAtMost(30_000L)
                "deal_4" -> 10_000L.coerceAtMost(subtotal)
                else -> 25_000L.coerceAtMost(subtotal)
            }
        }

    val grandTotalIdr: Long
        get() = (itemsSubtotalIdr + shippingCostIdr + paymentFeeIdr - voucherDiscountIdr).coerceAtLeast(0L)

    val cartBadgeCount: Int
        get() = cartItems.sumOf { it.quantity }

    val pendingCustomOffersCount: Int
        get() = chatThreads.sumOf { thread ->
            thread.messages.count { msg -> msg.customOffer != null && !msg.customOffer.isAccepted }
        }
}
