package com.example.model

import androidx.annotation.DrawableRes

enum class ListingType {
    PHYSICAL_PRODUCT,
    DESIGN_SERVICE
}

enum class DesignPackageTier(val label: String) {
    BASIC("Basic"),
    STANDARD("Standard"),
    PRO("Pro")
}

data class PhysicalVariant(
    val id: String,
    val label: String,
    val colorHex: Long,
    val material: String,
    val stock: Int,
    val weightGrams: Int,
    val priceDeltaIdr: Long = 0L
)

data class ServicePackage(
    val tier: DesignPackageTier,
    val title: String,
    val priceIdr: Long,
    val deliveryDays: Int,
    val revisionLimit: Int,
    val deliverables: List<String>,
    val includesSourceFiles: Boolean
)

data class ReviewItem(
    val id: String,
    val authorName: String,
    val rating: Double,
    val comment: String,
    val dateLabel: String,
    val variantOrTier: String,
    @DrawableRes val photoResId: Int? = null
)

data class MarketplaceItem(
    val id: String,
    val type: ListingType,
    val title: String,
    val sellerId: String,
    val sellerName: String,
    val sellerCity: String,
    val sellerBadge: String,
    val category: String,
    val priceIdr: Long,
    val originalPriceIdr: Long? = null,
    val rating: Double,
    val reviewCount: Int,
    val soldCount: Int,
    val isFlashSale: Boolean = false,
    val flashDiscountPercent: Int = 0,
    @DrawableRes val imageResId: Int,
    val description: String,
    val physicalVariants: List<PhysicalVariant> = emptyList(),
    val servicePackages: List<ServicePackage> = emptyList(),
    val portfolioHighlights: List<String> = emptyList(),
    val reviews: List<ReviewItem> = emptyList()
)

data class DesignBrief(
    val brandName: String,
    val dimensions: String,
    val colorPalette: List<String>,
    val notes: String,
    val referenceImageUri: String? = null,
    val referenceTag: String = ""
)

data class CartItem(
    val id: String,
    val item: MarketplaceItem,
    val quantity: Int,
    val selectedVariant: PhysicalVariant? = null,
    val selectedPackage: ServicePackage? = null,
    val designBrief: DesignBrief? = null,
    val customOfferPriceIdr: Long? = null,
    val isSelected: Boolean = true
) {
    val unitPriceIdr: Long
        get() = when {
            customOfferPriceIdr != null -> customOfferPriceIdr
            item.type == ListingType.PHYSICAL_PRODUCT ->
                item.priceIdr + (selectedVariant?.priceDeltaIdr ?: 0L)
            else -> selectedPackage?.priceIdr ?: item.priceIdr
        }

    val totalPriceIdr: Long
        get() = unitPriceIdr * quantity

    val totalWeightGrams: Int
        get() = if (item.type == ListingType.PHYSICAL_PRODUCT) {
            (selectedVariant?.weightGrams ?: 500) * quantity
        } else 0
}

data class CourierOption(
    val code: String,
    val name: String,
    val serviceName: String,
    val etdDays: String,
    val ratePerKgIdr: Long
)

data class PaymentMethod(
    val id: String,
    val name: String,
    val group: String,
    val subtitle: String,
    val feeIdr: Long
)

enum class EscrowStatus(val label: String) {
    HELD_IN_ESCROW("Dana Ditahan di Escrow"),
    IN_TRANSIT("Dalam Pengiriman Kurir"),
    PREVIEW_READY("Pratinjau Watermark Siap"),
    REVISION_REQUESTED("Revisi Sedang Dikerjakan"),
    RELEASED_TO_SELLER("Selesai • Dana Cair")
}

data class TrackingStep(
    val timestamp: String,
    val title: String,
    val location: String,
    val isCompleted: Boolean
)

data class DesignMilestone(
    val currentStage: String,
    val revisionUsed: Int,
    val revisionMax: Int,
    val lastRevisionNote: String? = null,
    @DrawableRes val previewResId: Int,
    val isWatermarkUnlocked: Boolean = false,
    val masterFiles: List<String> = listOf("Brand_Master_Vector.ai", "Print_Ready_CMYK.pdf", "UI_Source_Kit.fig")
)

data class OrderRecord(
    val orderId: String,
    val createdAt: String,
    val itemType: ListingType,
    val title: String,
    val sellerName: String,
    val subtitle: String,
    val totalPaidIdr: Long,
    val escrowStatus: EscrowStatus,
    val paymentMethodName: String,
    val courierName: String? = null,
    val trackingNumber: String? = null,
    val trackingSteps: List<TrackingStep> = emptyList(),
    val designBrief: DesignBrief? = null,
    val milestone: DesignMilestone? = null
)

data class CustomOffer(
    val offerId: String,
    val serviceTitle: String,
    val deliverablesSummary: String,
    val offeredPriceIdr: Long,
    val deliveryDays: Int,
    val revisionQuota: Int,
    val isAccepted: Boolean = false
)

data class ChatMessage(
    val id: String,
    val senderIsBuyer: Boolean,
    val text: String,
    val timestamp: String,
    val attachmentName: String? = null,
    val customOffer: CustomOffer? = null
)

data class ChatThread(
    val threadId: String,
    val sellerId: String,
    val sellerName: String,
    val sellerRole: String,
    val isOnline: Boolean,
    val lastActiveLabel: String,
    val linkedItemId: String?,
    val messages: List<ChatMessage>
)

data class SellerProfileStats(
    val shopName: String,
    val city: String,
    val availableBalanceIdr: Long,
    val pendingEscrowIdr: Long,
    val completedOrders: Int,
    val rating: Double
)
