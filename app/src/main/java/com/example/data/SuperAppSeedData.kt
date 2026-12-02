package com.example.data

import com.example.R
import com.example.model.AuthMethod
import com.example.model.BankCardAccount
import com.example.model.BlockedUserItem
import com.example.model.CustomerServiceMessage
import com.example.model.DealVoucher
import com.example.model.DigitalServiceProduct
import com.example.model.DigitalTransactionRecord
import com.example.model.LiveStreamRoom
import com.example.model.SavedAddress
import com.example.model.ServiceGroupCategory
import com.example.model.TrustedDevice
import com.example.model.UserAccount
import com.example.model.VideoFeedItem
import com.example.model.WalletTransaction

object SuperAppSeedData {

    val initialAccounts: List<UserAccount> = listOf(
        UserAccount(
            userId = "usr_damar_01",
            fullName = "Damar Pratama",
            email = "smaalhidayah8@gmail.com",
            phone = "081234567890",
            authMethod = AuthMethod.GOOGLE
        ),
        UserAccount(
            userId = "usr_damar_02",
            fullName = "Studio Karsa Mitra",
            email = "mitra@mydamar.id",
            phone = "081987654321",
            authMethod = AuthMethod.EMAIL
        )
    )

    val initialWalletHistory: List<WalletTransaction> = listOf(
        WalletTransaction("wt_1", "Top Up Saldo via BCA VA", "Top Up", 1_500_000L, true, "Hari ini, 08:10"),
        WalletTransaction("wt_2", "Cashback Flash Deals My Damar", "Rewards", 45_000L, true, "Kemarin, 19:22"),
        WalletTransaction("wt_3", "Pembayaran Listrik PLN Token", "Tagihan", 202_500L, false, "01 Des 2026")
    )

    val initialDeals: List<DealVoucher> = listOf(
        DealVoucher("deal_1", "DAMARBARU50", "Diskon Produk Fisik & Kriya", "Potongan Rp50.000", 250_000L, "Berlaku s.d. 31 Des"),
        DealVoucher("deal_2", "DESAINPRO15", "Cashback Paket Jasa Desain Pro", "Cashback 15%", 750_000L, "Berlaku s.d. 15 Des"),
        DealVoucher("deal_3", "ONGKIRDAMAR", "Gratis Ongkir Kurir Nusantara", "Gratis s.d. Rp30.000", 150_000L, "Berlaku Hari Ini"),
        DealVoucher("deal_4", "TAGIHANHEMAT", "Potongan Biaya Admin Tagihan & PPOB", "Cashback Rp10.000", 100_000L, "Berlaku Minggu Ini")
    )

    val initialLiveRooms: List<LiveStreamRoom> = listOf(
        LiveStreamRoom(
            id = "live_1",
            hostName = "Studio Kayu Damar",
            title = "Unboxing Lampu Meja Jati & Kuningan + Diskon Live 25%",
            category = "Produk Fisik Live",
            viewerCount = 1284,
            featuredItemId = "prod_lamp_damar",
            featuredPriceIdr = 485_000L,
            thumbnailResId = R.drawable.img_product_lamp_1796229264412,
            liveComments = listOf(
                "Raka: Cahaya warm amber-nya keren banget!",
                "Sinta: Kak, varian Walnut 24cm masih ready?",
                "Host: Ready 14 unit Kak, cek keranjang kuning ya!"
            )
        ),
        LiveStreamRoom(
            id = "live_2",
            hostName = "Karsa Visual Studio",
            title = "Live Bedah Logo & Konsultasi Brand Identity UMKM",
            category = "Jasa Desain Live",
            viewerCount = 842,
            featuredItemId = "serv_brand_identity",
            featuredPriceIdr = 750_000L,
            thumbnailResId = R.drawable.img_design_showcase_1796229265162,
            liveComments = listOf(
                "Dimas: Bisa request warna deep navy & gold?",
                "Host: Bisa banget! Langsung isi brief setelah checkout."
            )
        )
    )

    val initialVideos: List<VideoFeedItem> = listOf(
        VideoFeedItem(
            id = "vid_1",
            creatorName = "Karsa Visual Studio",
            caption = "Time-lapse pembuatan Logo Grid System hingga kemasan box 3D siap cetak.",
            durationLabel = "00:48",
            likesCount = 2410,
            linkedItemId = "serv_brand_identity",
            coverResId = R.drawable.img_design_showcase_1796229265162
        ),
        VideoFeedItem(
            id = "vid_2",
            creatorName = "Studio Kayu Damar",
            caption = "Proses bubut kayu jati & poles kuningan Set Hampers Kopi Artisan.",
            durationLabel = "01:12",
            likesCount = 1895,
            linkedItemId = "prod_coffee_kit",
            coverResId = R.drawable.img_product_merch_1796229264217
        ),
        VideoFeedItem(
            id = "vid_3",
            creatorName = "My Damar Official",
            caption = "Tur Setup Meja Desainer Modern: Lampu Damar + Docking Tablet Walnut.",
            durationLabel = "00:35",
            likesCount = 3120,
            linkedItemId = "prod_desk_organizer",
            coverResId = R.drawable.img_hero_banner_1796229264896
        )
    )

    val digitalServices: List<DigitalServiceProduct> = listOf(
        // 1. Pembayaran (5)
        DigitalServiceProduct("pay_pulsa", ServiceGroupCategory.PEMBAYARAN, "Pulsa", "Nomor HP", "0812xxxxxxxx", 1500L, listOf(25_000L, 50_000L, 100_000L)),
        DigitalServiceProduct("pay_data", ServiceGroupCategory.PEMBAYARAN, "Paket Data", "Nomor HP", "0812xxxxxxxx", 1500L, listOf(35_000L, 75_000L, 150_000L)),
        DigitalServiceProduct("pay_emoney", ServiceGroupCategory.PEMBAYARAN, "Uang Elektronik", "Nomor Kartu / NFC", "6032xxxxxxxx", 1500L, listOf(50_000L, 100_000L, 250_000L)),
        DigitalServiceProduct("pay_roaming", ServiceGroupCategory.PEMBAYARAN, "Roaming", "Nomor HP Tujuan", "0812xxxxxxxx", 2500L, listOf(120_000L, 250_000L, 450_000L)),
        DigitalServiceProduct("pay_ewallet", ServiceGroupCategory.PEMBAYARAN, "Top Up E-Wallet", "Nomor Akun E-Wallet", "0812xxxxxxxx", 1000L, listOf(50_000L, 100_000L, 500_000L)),

        // 2. Tagihan (10)
        DigitalServiceProduct("bill_pln", ServiceGroupCategory.TAGIHAN, "Listrik PLN", "ID Pelanggan / No. Meter", "5412xxxxxxxx", 2500L, listOf(100_000L, 200_000L, 500_000L)),
        DigitalServiceProduct("bill_telkom", ServiceGroupCategory.TAGIHAN, "Telkom", "Nomor Telepon / IndiHome", "1228xxxxxxxx", 2500L, listOf(275_000L, 385_000L, 520_000L)),
        DigitalServiceProduct("bill_pdam", ServiceGroupCategory.TAGIHAN, "PDAM", "Nomor Sambungan PDAM", "004819283", 2500L, listOf(85_000L, 150_000L, 250_000L)),
        DigitalServiceProduct("bill_kredit", ServiceGroupCategory.TAGIHAN, "Angsuran Kredit", "Nomor Kontrak", "8801928374", 3000L, listOf(750_000L, 1_250_000L, 2_100_000L)),
        DigitalServiceProduct("bill_cc", ServiceGroupCategory.TAGIHAN, "Kartu Kredit", "16 Digit Nomor Kartu", "4532xxxxxxxx1234", 5000L, listOf(500_000L, 1_500_000L, 3_000_000L)),
        DigitalServiceProduct("bill_edu", ServiceGroupCategory.TAGIHAN, "Biaya Pendidikan", "NIM / Kode Institusi", "2026110482", 2500L, listOf(1_200_000L, 2_500_000L, 4_500_000L)),
        DigitalServiceProduct("bill_pgn", ServiceGroupCategory.TAGIHAN, "PGN", "ID Pelanggan Gas PGN", "0192837465", 2500L, listOf(75_000L, 140_000L, 220_000L)),
        DigitalServiceProduct("bill_ipl", ServiceGroupCategory.TAGIHAN, "IPL", "ID Unit Hunian / Cluster", "B12-08", 2500L, listOf(250_000L, 450_000L, 700_000L)),
        DigitalServiceProduct("bill_asuransi", ServiceGroupCategory.TAGIHAN, "Premi Asuransi", "Nomor Polis", "POL-992817", 2500L, listOf(350_000L, 650_000L, 1_200_000L)),
        DigitalServiceProduct("bill_einvoice", ServiceGroupCategory.TAGIHAN, "E-Invoicing", "Kode Invoice B2B", "INV-2026-009", 3500L, listOf(500_000L, 1_500_000L, 5_000_000L)),

        // 3. Layanan Pemerintah (10)
        DigitalServiceProduct("gov_bpjs", ServiceGroupCategory.PEMERINTAH, "BPJS", "Nomor VA Keluarga BPJS", "0001827364512", 2500L, listOf(105_000L, 150_000L, 300_000L)),
        DigitalServiceProduct("gov_esamsat", ServiceGroupCategory.PEMERINTAH, "E-Samsat", "Kode Bayar / No. Polisi", "B 1234 DMR", 3000L, listOf(350_000L, 750_000L, 1_450_000L)),
        DigitalServiceProduct("gov_signal", ServiceGroupCategory.PEMERINTAH, "Signal", "Kode Bayar SIGNAL", "SIG-8829102", 3000L, listOf(320_000L, 640_000L, 1_250_000L)),
        DigitalServiceProduct("gov_pbb", ServiceGroupCategory.PEMERINTAH, "PBB", "NOP Objek Pajak", "32730100010010", 2500L, listOf(180_000L, 450_000L, 950_000L)),
        DigitalServiceProduct("gov_mpn", ServiceGroupCategory.PEMERINTAH, "Penerimaan Negara", "Kode Billing MPN G3", "820261202991827", 0L, listOf(250_000L, 500_000L, 1_000_000L)),
        DigitalServiceProduct("gov_retribusi", ServiceGroupCategory.PEMERINTAH, "Retribusi", "Kode SKRD Daerah", "SKRD-2026-441", 1500L, listOf(50_000L, 125_000L, 250_000L)),
        DigitalServiceProduct("gov_kua", ServiceGroupCategory.PEMERINTAH, "Bayar KUA", "Kode Billing SIMKAH", "520260918273", 0L, listOf(600_000L)),
        DigitalServiceProduct("gov_spt", ServiceGroupCategory.PEMERINTAH, "Bayar SPT Bulanan", "NPWP / ID Billing Pajak", "019283746512000", 0L, listOf(300_000L, 750_000L, 1_500_000L)),
        DigitalServiceProduct("gov_etilang", ServiceGroupCategory.PEMERINTAH, "E-Tilang", "Kode BRIVA / Tilang", "771002938471", 2500L, listOf(250_000L, 500_000L, 750_000L)),
        DigitalServiceProduct("gov_sbn", ServiceGroupCategory.PEMERINTAH, "SBN", "Kode Billing Pembelian SBN", "SBN-2026-ORI", 0L, listOf(1_000_000L, 5_000_000L, 10_000_000L)),

        // 4. Transportasi & Akomodasi (6)
        DigitalServiceProduct("trn_kai", ServiceGroupCategory.TRANSPORTASI, "Tiket Kereta Api", "Rute (Mis. GMR - BD)", "Gambir - Bandung", 4000L, listOf(150_000L, 250_000L, 450_000L)),
        DigitalServiceProduct("trn_flight", ServiceGroupCategory.TRANSPORTASI, "Tiket Pesawat", "Rute Penerbangan", "CGK - DPS", 7500L, listOf(850_000L, 1_350_000L, 2_200_000L)),
        DigitalServiceProduct("trn_bus", ServiceGroupCategory.TRANSPORTASI, "Tiket Bus & Travel", "Rute Travel", "Jakarta - Bandung", 3500L, listOf(115_000L, 165_000L, 240_000L)),
        DigitalServiceProduct("trn_hotel", ServiceGroupCategory.TRANSPORTASI, "Hotel", "Kota & Malam Menginap", "Bandung • 1 Malam", 5000L, listOf(450_000L, 850_000L, 1_600_000L)),
        DigitalServiceProduct("trn_taxi", ServiceGroupCategory.TRANSPORTASI, "Taksi", "Lokasi Penjemputan", "Stasiun Gambir", 2000L, listOf(45_000L, 85_000L, 150_000L)),
        DigitalServiceProduct("trn_parkir", ServiceGroupCategory.TRANSPORTASI, "Bayar Parkir", "Plat Nomor / Kode Gerbang", "B 1234 DMR", 1000L, listOf(10_000L, 25_000L, 50_000L)),

        // 5. Keuangan (6)
        DigitalServiceProduct("fin_emas", ServiceGroupCategory.KEUANGAN, "Emas", "Akun Tabungan Emas", "EMAS-DMR-01", 0L, listOf(100_000L, 500_000L, 1_500_000L)),
        DigitalServiceProduct("fin_donasi", ServiceGroupCategory.KEUANGAN, "Donasi", "Program Kemanusiaan", "Bantuan Pendidikan", 0L, listOf(25_000L, 50_000L, 100_000L)),
        DigitalServiceProduct("fin_zakat", ServiceGroupCategory.KEUANGAN, "Zakat", "Jenis Zakat (Maal/Profesi)", "Zakat Profesi", 0L, listOf(125_000L, 250_000L, 500_000L)),
        DigitalServiceProduct("fin_wakaf", ServiceGroupCategory.KEUANGAN, "Wakaf", "Program Wakaf Produktif", "Wakaf Sumur & Sekolah", 0L, listOf(100_000L, 250_000L, 1_000_000L)),
        DigitalServiceProduct("fin_fidyah", ServiceGroupCategory.KEUANGAN, "Fidyah", "Jumlah Hari Fidyah", "5 Hari Fidyah", 0L, listOf(50_000L, 150_000L, 300_000L)),
        DigitalServiceProduct("fin_invest", ServiceGroupCategory.KEUANGAN, "Investasi Pintar", "Portofolio Reksa Dana", "Pasar Uang Syariah", 0L, listOf(100_000L, 500_000L, 2_000_000L)),

        // 6. Layanan (1)
        DigitalServiceProduct("srv_jasa", ServiceGroupCategory.LAYANAN, "Jasa & Service", "Kebutuhan Layanan", "Desain / Perbaikan / Studio", 0L, listOf(250_000L, 750_000L, 1_450_000L))
    )

    val initialDigitalHistory: List<DigitalTransactionRecord> = listOf(
        DigitalTransactionRecord("DIG-2026-104", "Listrik PLN", "Tagihan", "541200891122", 202_500L, "01 Des 2026"),
        DigitalTransactionRecord("DIG-2026-098", "Emas", "Keuangan", "EMAS-DMR-01", 500_000L, "28 Nov 2026")
    )

    val initialAddresses: List<SavedAddress> = listOf(
        SavedAddress("addr_1", "Kantor / Studio", "Damar Pratama", "081234567890", "Jl. Kemang Raya No. 48, Jakarta Selatan 12730", true),
        SavedAddress("addr_2", "Rumah Bandung", "Damar Pratama", "081234567890", "Jl. Dago Pakar Barat No. 12, Bandung 40191", false)
    )

    val initialBankCards: List<BankCardAccount> = listOf(
        BankCardAccount("card_1", "Bank BCA", "•••• •••• 8842", "DAMAR PRATAMA", "Rekening Bank"),
        BankCardAccount("card_2", "Visa Platinum", "4532 •••• •••• 1094", "DAMAR PRATAMA", "Kartu Kredit")
    )

    val initialBlockedUsers: List<BlockedUserItem> = listOf(
        BlockedUserItem("blk_1", "akun_spam_promo99", "Mengirim tautan eksternal berulang")
    )

    val initialCsMessages: List<CustomerServiceMessage> = listOf(
        CustomerServiceMessage(
            id = "cs_1",
            fromUser = false,
            text = "Halo! Selamat datang di Customer Service My Damar 24/7. Ada kendala pesanan barang, revisi desain, atau tagihan?",
            timestamp = "09:00"
        )
    )

    val initialTrustedDevices: List<TrustedDevice> = listOf(
        TrustedDevice(
            id = "dev_1",
            deviceName = "Android Utama (Perangkat Ini)",
            osLabel = "Android 15 • Biometrik Aktif",
            location = "Jakarta Selatan, ID",
            lastActive = "Aktif Sekarang",
            isCurrentDevice = true
        ),
        TrustedDevice(
            id = "dev_2",
            deviceName = "Chrome Desktop Web Studio",
            osLabel = "Windows 11 • TLS 1.3 Verified",
            location = "Bandung, ID",
            lastActive = "2 jam lalu",
            isCurrentDevice = false
        )
    )
}
