package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class SellerSectionTab(val label: String) {
    DASHBOARD("Dashboard"),
    ORDERS("Orders"),
    PRODUCTS("Products"),
    FINANCE("Finance"),
    MARKETING("Marketing"),
    LIVE_STUDIO("Live Studio")
}

data class DailySalesPoint(
    val dayLabel: String,
    val salesThousandsIdr: Int
)

data class AffiliateProductMetric(
    val id: String,
    val title: String,
    @DrawableRes val thumbnailResId: Int,
    val commissionPercent: Int,
    val clicks: Int,
    val orders: Int,
    val earningsIdr: Long,
    val promoCode: String
)

data class LivePinnedProduct(
    val itemId: String,
    val title: String,
    val priceIdr: Long,
    @DrawableRes val imageResId: Int,
    val clicks: Int,
    val isPinned: Boolean
)

data class LiveStudioVoucher(
    val id: String,
    val code: String,
    val discountLabel: String,
    val claimedCount: Int,
    val isActive: Boolean
)

object SellerAnalyticsSeedData {
    val realtimeSalesSeries: List<Pair<String, Float>> = listOf(
        "08:00" to 1.4f,
        "10:00" to 2.9f,
        "12:00" to 4.6f,
        "14:00" to 3.8f,
        "16:00" to 6.2f,
        "18:00" to 7.8f,
        "20:00" to 9.4f
    )

    val dailySalesBars: List<DailySalesPoint> = listOf(
        DailySalesPoint("Sen", 1850),
        DailySalesPoint("Sel", 2420),
        DailySalesPoint("Rab", 1980),
        DailySalesPoint("Kam", 3150),
        DailySalesPoint("Jum", 2890),
        DailySalesPoint("Sab", 4250),
        DailySalesPoint("Min", 3740)
    )

    val initialAffiliateProducts: List<AffiliateProductMetric> = listOf(
        AffiliateProductMetric(
            id = "aff_1",
            title = "Lampu Meja Kayu Jati Damar Minimalis",
            thumbnailResId = R.drawable.img_product_lamp_1796229264412,
            commissionPercent = 12,
            clicks = 4_820,
            orders = 164,
            earningsIdr = 9_543_600L,
            promoCode = "AFF-LAMP12"
        ),
        AffiliateProductMetric(
            id = "aff_2",
            title = "Paket Desain Brand Identity & Logo UMKM",
            thumbnailResId = R.drawable.img_design_showcase_1796229265162,
            commissionPercent = 15,
            clicks = 3_190,
            orders = 88,
            earningsIdr = 9_900_000L,
            promoCode = "AFF-BRAND15"
        ),
        AffiliateProductMetric(
            id = "aff_3",
            title = "Set Hampers Kopi & Tumbler Kriya Nusantara",
            thumbnailResId = R.drawable.img_product_merch_1796229264217,
            commissionPercent = 10,
            clicks = 2_640,
            orders = 112,
            earningsIdr = 3_808_000L,
            promoCode = "AFF-KOPI10"
        )
    )

    val initialLivePinnedProducts: List<LivePinnedProduct> = listOf(
        LivePinnedProduct(
            itemId = "prod_lamp_damar",
            title = "Lampu Meja Jati & Kuningan",
            priceIdr = 485_000L,
            imageResId = R.drawable.img_product_lamp_1796229264412,
            clicks = 612,
            isPinned = true
        ),
        LivePinnedProduct(
            itemId = "serv_brand_identity",
            title = "Desain Logo & Kemasan 3D",
            priceIdr = 750_000L,
            imageResId = R.drawable.img_design_showcase_1796229265162,
            clicks = 384,
            isPinned = false
        ),
        LivePinnedProduct(
            itemId = "prod_coffee_kit",
            title = "Set Hampers Kopi Artisan",
            priceIdr = 340_000L,
            imageResId = R.drawable.img_product_merch_1796229264217,
            clicks = 219,
            isPinned = false
        )
    )

    val initialLiveVouchers: List<LiveStudioVoucher> = listOf(
        LiveStudioVoucher("lv_1", "LIVEDAMAR25", "Diskon Live 25% s.d. Rp60rb", 142, true),
        LiveStudioVoucher("lv_2", "KILATDESAIN", "Potongan Brief Desain Rp75rb", 68, false)
    )
}
