package com.example.data

import com.example.R
import com.example.model.CartItem
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.CourierOption
import com.example.model.CustomOffer
import com.example.model.DesignBrief
import com.example.model.DesignMilestone
import com.example.model.DesignPackageTier
import com.example.model.EscrowStatus
import com.example.model.ListingType
import com.example.model.MarketplaceItem
import com.example.model.OrderRecord
import com.example.model.PaymentMethod
import com.example.model.PhysicalVariant
import com.example.model.ReviewItem
import com.example.model.SellerProfileStats
import com.example.model.ServicePackage
import com.example.model.TrackingStep

object MyDamarSeedData {

    val initialListings: List<MarketplaceItem> = listOf(
        MarketplaceItem(
            id = "prod_lamp_damar",
            type = ListingType.PHYSICAL_PRODUCT,
            title = "Lampu Meja Damar Jati & Kuningan Minimalis",
            sellerId = "seller_kayu_damar",
            sellerName = "Studio Kayu Damar",
            sellerCity = "Jepara",
            sellerBadge = "Official Store",
            category = "Dekorasi & Lampu",
            priceIdr = 485_000L,
            originalPriceIdr = 650_000L,
            rating = 4.9,
            reviewCount = 312,
            soldCount = 840,
            isFlashSale = true,
            flashDiscountPercent = 25,
            imageResId = R.drawable.img_product_lamp_1796229264412,
            description = "Lampu meja arsitektural berbahan kayu jati tua solid dipadukan batang kuningan brushed. Cahaya LED warm amber 2700K nyaman untuk meja kerja dan studio kreatif.",
            physicalVariants = listOf(
                PhysicalVariant("var_walnut_24", "Walnut • 24 cm", 0xFF6B4226, "Kayu Jati & Brass", 14, 1250, 0L),
                PhysicalVariant("var_teak_30", "Natural Teak • 30 cm", 0xFFB07D4F, "Kayu Jati & Brass", 8, 1600, 75_000L),
                PhysicalVariant("var_ebony_24", "Charcoal Ebony • 24 cm", 0xFF27272A, "Ebony Finish", 5, 1300, 45_000L)
            ),
            reviews = listOf(
                ReviewItem(
                    id = "rev_1",
                    authorName = "Raka Pratama",
                    rating = 5.0,
                    comment = "Finishing kayunya halus sekali, cahaya warm amber-nya bikin setup meja makin estetik.",
                    dateLabel = "2 hari lalu",
                    variantOrTier = "Walnut • 24 cm",
                    photoResId = R.drawable.img_product_lamp_1796229264412
                ),
                ReviewItem(
                    id = "rev_2",
                    authorName = "Nadia Kusuma",
                    rating = 4.9,
                    comment = "Packing kayu aman, ongkir otomatis sesuai berat, sampai Jakarta hanya 2 hari.",
                    dateLabel = "1 minggu lalu",
                    variantOrTier = "Natural Teak • 30 cm"
                )
            )
        ),
        MarketplaceItem(
            id = "serv_brand_identity",
            type = ListingType.DESIGN_SERVICE,
            title = "Jasa Desain Brand Identity & Logo Sistem Modular",
            sellerId = "seller_karsa_visual",
            sellerName = "Karsa Visual Studio",
            sellerCity = "Bandung",
            sellerBadge = "Pro Designer",
            category = "Branding & Logo",
            priceIdr = 750_000L,
            originalPriceIdr = 950_000L,
            rating = 5.0,
            reviewCount = 198,
            soldCount = 415,
            isFlashSale = true,
            flashDiscountPercent = 21,
            imageResId = R.drawable.img_design_showcase_1796229265162,
            description = "Pembuatan identitas merek komprehensif mulai dari riset konsep, grid konstruksi logo, palet warna brand, hingga Brand Guidelines siap cetak & digital.",
            servicePackages = listOf(
                ServicePackage(
                    tier = DesignPackageTier.BASIC,
                    title = "Logo Esensial",
                    priceIdr = 750_000L,
                    deliveryDays = 3,
                    revisionLimit = 2,
                    deliverables = listOf("2 Konsep Logo Awal", "PNG Transparan & SVG", "2x Kuota Revisi"),
                    includesSourceFiles = false
                ),
                ServicePackage(
                    tier = DesignPackageTier.STANDARD,
                    title = "Brand Kit Bisnis",
                    priceIdr = 1_450_000L,
                    deliveryDays = 5,
                    revisionLimit = 4,
                    deliverables = listOf("3 Konsep Logo + Filosofi", "Palet Warna & Tipografi", "Kartu Nama & Kop Surat", "4x Kuota Revisi"),
                    includesSourceFiles = true
                ),
                ServicePackage(
                    tier = DesignPackageTier.PRO,
                    title = "Full Brand System",
                    priceIdr = 2_600_000L,
                    deliveryDays = 7,
                    revisionLimit = 7,
                    deliverables = listOf("Brand Guidelines PDF 20 Hal", "Social Media Kit + Kemasan", "File Master AI, EPS, FIG", "7x Kuota Revisi Prioritas"),
                    includesSourceFiles = true
                )
            ),
            portfolioHighlights = listOf("Rebranding Kopi Senja", "UI System FinPay ID", "Packaging Tenun Nusantara"),
            reviews = listOf(
                ReviewItem(
                    id = "rev_3",
                    authorName = "Dimas Arya",
                    rating = 5.0,
                    comment = "Brief interaktifnya sangat membantu! Pratinjau watermark jelas sebelum saya cairkan escrow.",
                    dateLabel = "Kemarin",
                    variantOrTier = "Paket Pro • Full Brand System",
                    photoResId = R.drawable.img_design_showcase_1796229265162
                )
            )
        ),
        MarketplaceItem(
            id = "prod_coffee_kit",
            type = ListingType.PHYSICAL_PRODUCT,
            title = "Set Hampers Kopi Artisan & Dripper Keramik Matte",
            sellerId = "seller_kayu_damar",
            sellerName = "Studio Kayu Damar",
            sellerCity = "Bandung",
            sellerBadge = "Official Store",
            category = "Kriya & Hampers",
            priceIdr = 329_000L,
            originalPriceIdr = 399_000L,
            rating = 4.8,
            reviewCount = 164,
            soldCount = 520,
            isFlashSale = false,
            flashDiscountPercent = 0,
            imageResId = R.drawable.img_product_merch_1796229264217,
            description = "Kotak hadiah eksklusif berisi V60 dripper keramik buatan tangan, sendok takar kuningan, kertas filter, dan biji kopi Arabika Gayo pilihan.",
            physicalVariants = listOf(
                PhysicalVariant("var_box_ivory", "Keramik Ivory • Box Hitam", 0xFFF5F5F4, "Keramik & Kuningan", 22, 1100, 0L),
                PhysicalVariant("var_box_slate", "Keramik Slate • Custom Kartu", 0xFF334155, "Keramik Stoneware", 9, 1200, 35_000L)
            ),
            reviews = listOf(
                ReviewItem(
                    id = "rev_4",
                    authorName = "Sinta Maharani",
                    rating = 4.9,
                    comment = "Cocok banget buat corporate gift! Kotaknya kokoh dan elegan.",
                    dateLabel = "4 hari lalu",
                    variantOrTier = "Keramik Ivory • Box Hitam"
                )
            )
        ),
        MarketplaceItem(
            id = "serv_uiux_app",
            type = ListingType.DESIGN_SERVICE,
            title = "Jasa Desain UI/UX Aplikasi Mobile & Design System",
            sellerId = "seller_karsa_visual",
            sellerName = "Karsa Visual Studio",
            sellerCity = "Jakarta Selatan",
            sellerBadge = "Top Rated",
            category = "UI/UX & Produk Digital",
            priceIdr = 1_200_000L,
            originalPriceIdr = 1_600_000L,
            rating = 4.9,
            reviewCount = 95,
            soldCount = 210,
            isFlashSale = true,
            flashDiscountPercent = 25,
            imageResId = R.drawable.img_hero_banner_1796229264896,
            description = "Desain antarmuka aplikasi Android/iOS dan Web responsif di Figma lengkap dengan Auto-Layout, Design Tokens (Light/Dark), dan prototipe klik interaktif.",
            servicePackages = listOf(
                ServicePackage(
                    tier = DesignPackageTier.BASIC,
                    title = "Landing / 5 Layar",
                    priceIdr = 1_200_000L,
                    deliveryDays = 4,
                    revisionLimit = 2,
                    deliverables = listOf("5 Layar High-Fidelity", "File Figma Terstruktur", "2x Revisi"),
                    includesSourceFiles = true
                ),
                ServicePackage(
                    tier = DesignPackageTier.STANDARD,
                    title = "MVP 12 Layar",
                    priceIdr = 2_400_000L,
                    deliveryDays = 7,
                    revisionLimit = 4,
                    deliverables = listOf("12 Layar Mobile + Tablet", "Komponen UI & Token Warna", "Prototipe Interaktif", "4x Revisi"),
                    includesSourceFiles = true
                ),
                ServicePackage(
                    tier = DesignPackageTier.PRO,
                    title = "Ekosistem Full + Design System",
                    priceIdr = 4_500_000L,
                    deliveryDays = 12,
                    revisionLimit = 8,
                    deliverables = listOf("25+ Layar Mobile & Web", "Light & Dark Mode Tokens", "Hand-off Developer Spec", "8x Revisi"),
                    includesSourceFiles = true
                )
            ),
            portfolioHighlights = listOf("Marketplace SaaS", "Klinik Sehat App", "Fintech Dashboard")
        ),
        MarketplaceItem(
            id = "prod_desk_organizer",
            type = ListingType.PHYSICAL_PRODUCT,
            title = "Docking Tablet & Organizer Meja Kayu Walnut",
            sellerId = "seller_kayu_damar",
            sellerName = "Studio Kayu Damar",
            sellerCity = "Yogyakarta",
            sellerBadge = "Verified Maker",
            category = "Aksesoris Meja",
            priceIdr = 215_000L,
            originalPriceIdr = 260_000L,
            rating = 4.8,
            reviewCount = 128,
            soldCount = 390,
            isFlashSale = false,
            flashDiscountPercent = 0,
            imageResId = R.drawable.img_hero_banner_1796229264896,
            description = "Penyangga tablet dan organizer stylus berbahan kayu walnut alami dengan lapisan oil matte tahan gores untuk ruang kerja desainer.",
            physicalVariants = listOf(
                PhysicalVariant("var_dock_s", "Single Slot • 18 cm", 0xFF78350F, "Walnut Solid", 19, 650, 0L),
                PhysicalVariant("var_dock_l", "Dual Slot + Tray • 28 cm", 0xFF451A03, "Walnut + Felt", 11, 950, 65_000L)
            )
        ),
        MarketplaceItem(
            id = "serv_packaging_3d",
            type = ListingType.DESIGN_SERVICE,
            title = "Desain Kemasan Produk & Mockup 3D Siap Cetak",
            sellerId = "seller_karsa_visual",
            sellerName = "Karsa Visual Studio",
            sellerCity = "Surabaya",
            sellerBadge = "Pro Designer",
            category = "Kemasan & Cetak",
            priceIdr = 550_000L,
            originalPriceIdr = null,
            rating = 4.9,
            reviewCount = 87,
            soldCount = 175,
            isFlashSale = false,
            flashDiscountPercent = 0,
            imageResId = R.drawable.img_product_merch_1796229264217,
            description = "Dieline kemasan presisi milimeter, desain grafis label, serta rendering mockup 3D fotorealistik untuk kebutuhan katalog toko online Anda.",
            servicePackages = listOf(
                ServicePackage(
                    tier = DesignPackageTier.BASIC,
                    title = "Label 1 Sisi",
                    priceIdr = 550_000L,
                    deliveryDays = 2,
                    revisionLimit = 2,
                    deliverables = listOf("Desain Label Stiker", "Mockup 3D PNG", "PDF Siap Cetak CMYK"),
                    includesSourceFiles = false
                ),
                ServicePackage(
                    tier = DesignPackageTier.STANDARD,
                    title = "Box Kemasan + Dieline",
                    priceIdr = 980_000L,
                    deliveryDays = 4,
                    revisionLimit = 4,
                    deliverables = listOf("Dieline Box Custom", "2 Angle Mockup 3D", "File AI / PSD Master"),
                    includesSourceFiles = true
                ),
                ServicePackage(
                    tier = DesignPackageTier.PRO,
                    title = "Seri 3 Varian Kemasan",
                    priceIdr = 1_750_000L,
                    deliveryDays = 6,
                    revisionLimit = 6,
                    deliverables = listOf("3 Varian SKU Kemasan", "Render Studio 3D 4K", "Master AI, PDF, OBJ"),
                    includesSourceFiles = true
                )
            )
        )
    )

    val couriers: List<CourierOption> = listOf(
        CourierOption("SICEPAT_REG", "SiCepat Ekspres", "REG • 2-3 Hari", "2-3 hari", 12_000L),
        CourierOption("JNE_YES", "JNE Express", "YES • Besok Sampai", "1 hari", 24_000L),
        CourierOption("ANTERAJA_CARGO", "AnterAja", "Kargo Kayu Aman", "3-4 hari", 9_500L)
    )

    val paymentMethods: List<PaymentMethod> = listOf(
        PaymentMethod("qris", "QRIS My Damar Instant", "QRIS", "Verifikasi otomatis 1 detik • Bebas biaya", 0L),
        PaymentMethod("va_bca", "BCA Virtual Account", "Virtual Account", "Dilindungi Rekening Bersama Escrow", 2_500L),
        PaymentMethod("ewallet_gopay", "GoPay / OVO / DANA", "E-Wallet", "Instant payment terenkripsi", 1_500L),
        PaymentMethod("cc_visa", "Kartu Kredit Visa / Mastercard", "Kartu Kredit", "Cicilan 0% tersedia", 5_000L)
    )

    fun initialCartItems(): List<CartItem> {
        val lamp = initialListings[0]
        val brand = initialListings[1]
        return listOf(
            CartItem(
                id = "cart_seed_1",
                item = lamp,
                quantity = 1,
                selectedVariant = lamp.physicalVariants.first(),
                isSelected = true
            ),
            CartItem(
                id = "cart_seed_2",
                item = brand,
                quantity = 1,
                selectedPackage = brand.servicePackages[1],
                designBrief = DesignBrief(
                    brandName = "Nusa Roast Coffee",
                    dimensions = "Logo Vektor Rasio 1:1 + Banner 16:9",
                    colorPalette = listOf("#0F1E36", "#D97706", "#F8F7F4"),
                    notes = "Nuansa hangat modern Nusantara, tipografi geometris bersih.",
                    referenceTag = "Moodboard_Minimalist.png"
                ),
                isSelected = true
            )
        )
    }

    fun initialOrders(): List<OrderRecord> = listOf(
        OrderRecord(
            orderId = "DMR-2026-8841",
            createdAt = "Hari ini, 09:15 WIB",
            itemType = ListingType.DESIGN_SERVICE,
            title = "Jasa Desain Brand Identity & Logo Sistem Modular",
            sellerName = "Karsa Visual Studio",
            subtitle = "Paket Standard • Brand Kit Bisnis",
            totalPaidIdr = 1_450_000L,
            escrowStatus = EscrowStatus.PREVIEW_READY,
            paymentMethodName = "QRIS My Damar Instant",
            designBrief = DesignBrief(
                brandName = "Damar Craft Studio",
                dimensions = "Logo Vektor + Brand Book A4",
                colorPalette = listOf("#0F1E36", "#F59E0B", "#FFFFFF"),
                notes = "Gabungkan siluet lentera dan garis pena minimalis."
            ),
            milestone = DesignMilestone(
                currentStage = "Milestone 2/2 • Pratinjau Final Siap Diperiksa",
                revisionUsed = 1,
                revisionMax = 4,
                lastRevisionNote = "Penebalan stroke ikon 15% sudah diterapkan.",
                previewResId = R.drawable.img_design_showcase_1796229265162,
                isWatermarkUnlocked = false
            )
        ),
        OrderRecord(
            orderId = "DMR-2026-8810",
            createdAt = "Kemarin, 16:40 WIB",
            itemType = ListingType.PHYSICAL_PRODUCT,
            title = "Lampu Meja Damar Jati & Kuningan Minimalis",
            sellerName = "Studio Kayu Damar",
            subtitle = "Walnut • 24 cm (1x • 1,3 kg)",
            totalPaidIdr = 509_000L,
            escrowStatus = EscrowStatus.IN_TRANSIT,
            paymentMethodName = "BCA Virtual Account",
            courierName = "SiCepat Ekspres REG",
            trackingNumber = "SCP-0049182736",
            trackingSteps = listOf(
                TrackingStep("02 Des 08:20", "Paket tiba di Hub Sortir Jakarta Selatan", "JKT-HUB", true),
                TrackingStep("01 Des 21:05", "Dikirim dari Hub Semarang menuju Jakarta", "SMG-GATE", true),
                TrackingStep("01 Des 17:30", "Kurir menjemput paket dari Studio Kayu Damar", "Jepara", true),
                TrackingStep("01 Des 14:10", "Resi otomatis AWB diterbitkan sistem", "API Logistik", true)
            )
        )
    )

    fun initialChatThreads(): List<ChatThread> = listOf(
        ChatThread(
            threadId = "chat_karsa",
            sellerId = "seller_karsa_visual",
            sellerName = "Karsa Visual Studio",
            sellerRole = "Pro Designer • Branding & UI/UX",
            isOnline = true,
            lastActiveLabel = "Online sekarang",
            linkedItemId = "serv_brand_identity",
            messages = listOf(
                ChatMessage(
                    id = "m1",
                    senderIsBuyer = true,
                    text = "Halo Kak, bisa buatkan paket custom logo + kemasan box kopi sekaligus?",
                    timestamp = "10:12"
                ),
                ChatMessage(
                    id = "m2",
                    senderIsBuyer = false,
                    text = "Halo! Tentu bisa Kak. Saya lampirkan referensi style grid & penawaran harga bundling khusus ya.",
                    timestamp = "10:14",
                    attachmentName = "Sample_Grid_Identity_v2.pdf",
                    customOffer = CustomOffer(
                        offerId = "OFFER-902",
                        serviceTitle = "Bundling Logo + Dieline Kemasan 3D",
                        deliverablesSummary = "3 Konsep Logo + Box Dieline + Mockup 3D + File AI/PDF",
                        offeredPriceIdr = 1_650_000L,
                        deliveryDays = 5,
                        revisionQuota = 5,
                        isAccepted = false
                    )
                )
            )
        ),
        ChatThread(
            threadId = "chat_kayu",
            sellerId = "seller_kayu_damar",
            sellerName = "Studio Kayu Damar",
            sellerRole = "Official Store • Kriya & Furnitur",
            isOnline = true,
            lastActiveLabel = "Aktif 3 mnt lalu",
            linkedItemId = "prod_lamp_damar",
            messages = listOf(
                ChatMessage(
                    id = "m3",
                    senderIsBuyer = true,
                    text = "Apakah varian Walnut 24 cm ready untuk pengiriman hari ini dengan packing kayu?",
                    timestamp = "09:40"
                ),
                ChatMessage(
                    id = "m4",
                    senderIsBuyer = false,
                    text = "Ready stok 14 unit Kak! Setiap pengiriman sudah termasuk busa pelindung & garansi escrow.",
                    timestamp = "09:42",
                    attachmentName = "Foto_QC_Lampu_Walnut.jpg"
                )
            )
        )
    )

    val initialSellerStats = SellerProfileStats(
        shopName = "Damar Studio & Kriya",
        city = "Bandung",
        availableBalanceIdr = 4_850_000L,
        pendingEscrowIdr = 1_959_000L,
        completedOrders = 142,
        rating = 4.9
    )
}
