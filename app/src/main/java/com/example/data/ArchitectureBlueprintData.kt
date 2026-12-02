package com.example.data

data class ArchitectureSection(
    val id: String,
    val title: String,
    val subtitle: String,
    val codeSnippet: String
)

object ArchitectureBlueprintData {

    val microservicesOverview = listOf(
        ArchitectureSection(
            id = "arch_gateway",
            title = "1. API Gateway & Microservices Topology",
            subtitle = "Kong / Envoy Edge Gateway • Load Balancer • JWT + Rate Limiter",
            codeSnippet = """
[Mobile Android / Web Client]
        │  HTTPS / WSS / GraphQL
        ▼
[API Gateway + Load Balancer (Kong / Envoy)]
  ├── /v1/auth/*       ──► Auth Service (JWT, OAuth2, RBAC)
  ├── /v1/catalog/*    ──► Product & Service Catalog (PostgreSQL + Elastic)
  ├── /v1/checkout/*   ──► Order & Escrow Engine (Saga Orchestrator)
  ├── /v1/logistics/*  ──► Logistics Adapter (JNE / SiCepat / AWB Webhook)
  ├── /v1/storage/*    ──► Media CDN Service (GCS / AWS S3 + Watermarker)
  └── wss://ws/chat    ──► Chat & FCM Notification Service (Redis Pub/Sub)
            """.trimIndent()
        ),
        ArchitectureSection(
            id = "arch_erd",
            title = "2. Skema Database (PostgreSQL ERD)",
            subtitle = "Users, Stores, Physical Variants, Service Packages, Orders & Escrow",
            codeSnippet = """
CREATE TABLE users (
  id UUID PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(160) UNIQUE NOT NULL,
  role VARCHAR(24) CHECK (role IN ('BUYER','SELLER','DESIGNER','BOTH')),
  created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE stores (
  id UUID PRIMARY KEY,
  owner_id UUID REFERENCES users(id),
  name VARCHAR(120) NOT NULL,
  city_code VARCHAR(16) NOT NULL,
  escrow_balance_idr BIGINT DEFAULT 0,
  withdrawable_balance_idr BIGINT DEFAULT 0
);

CREATE TABLE physical_products (
  id UUID PRIMARY KEY,
  store_id UUID REFERENCES stores(id),
  title VARCHAR(180) NOT NULL,
  base_price_idr BIGINT NOT NULL,
  category VARCHAR(60) NOT NULL
);

CREATE TABLE product_variants (
  id UUID PRIMARY KEY,
  product_id UUID REFERENCES physical_products(id),
  sku VARCHAR(48) UNIQUE NOT NULL,
  variant_label VARCHAR(80) NOT NULL,
  stock INT NOT NULL CHECK (stock >= 0),
  weight_grams INT NOT NULL,
  price_delta_idr BIGINT DEFAULT 0
);

CREATE TABLE design_services (
  id UUID PRIMARY KEY,
  store_id UUID REFERENCES stores(id),
  title VARCHAR(180) NOT NULL,
  category VARCHAR(60) NOT NULL,
  portfolio_cdn_urls JSONB NOT NULL
);

CREATE TABLE service_packages (
  id UUID PRIMARY KEY,
  service_id UUID REFERENCES design_services(id),
  tier VARCHAR(16) CHECK (tier IN ('BASIC','STANDARD','PRO')),
  price_idr BIGINT NOT NULL,
  delivery_days INT NOT NULL,
  revision_limit INT NOT NULL,
  includes_source_file BOOLEAN DEFAULT FALSE
);

CREATE TABLE unified_orders (
  id UUID PRIMARY KEY,
  buyer_id UUID REFERENCES users(id),
  transaction_group_id VARCHAR(64) NOT NULL,
  item_type VARCHAR(20) CHECK (item_type IN ('PHYSICAL','DESIGN')),
  total_amount_idr BIGINT NOT NULL,
  payment_gateway_ref VARCHAR(120),
  created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE escrow_ledger (
  id UUID PRIMARY KEY,
  order_id UUID REFERENCES unified_orders(id),
  store_id UUID REFERENCES stores(id),
  held_amount_idr BIGINT NOT NULL,
  status VARCHAR(32) CHECK (status IN ('HELD','PREVIEW_READY','RELEASED','REFUNDED')),
  released_at TIMESTAMPTZ
);

CREATE TABLE design_milestones (
  id UUID PRIMARY KEY,
  order_id UUID REFERENCES unified_orders(id),
  brief_json JSONB NOT NULL,
  revisions_used INT DEFAULT 0,
  watermarked_preview_url TEXT,
  master_files_signed_key TEXT
);

CREATE TABLE trusted_devices (
  id UUID PRIMARY KEY,
  user_id UUID REFERENCES users(id),
  device_fingerprint_hash CHAR(64) NOT NULL,
  device_name VARCHAR(80) NOT NULL,
  is_active BOOLEAN DEFAULT TRUE,
  CONSTRAINT max_3_devices_per_user CHECK (device_slot BETWEEN 1 AND 3)
);

CREATE TABLE kyc_verifications (
  id UUID PRIMARY KEY,
  user_id UUID REFERENCES users(id) UNIQUE,
  doc_type VARCHAR(12) CHECK (doc_type IN ('KTP','KITAS')),
  encrypted_doc_number BYTEA NOT NULL, -- AES-256-GCM HSM Vault
  status VARCHAR(24) CHECK (status IN ('PENDING','VERIFIED','REJECTED')),
  mydamarpay_plus_enabled BOOLEAN DEFAULT FALSE,
  seller_onboarding_approved BOOLEAN DEFAULT FALSE,
  verified_at TIMESTAMPTZ
);
            """.trimIndent()
        ),
        ArchitectureSection(
            id = "arch_api",
            title = "3. REST API & GraphQL Endpoints",
            subtitle = "Payment Gateway Escrow, Courier AWB, Cloud Storage & WebSocket Chat",
            codeSnippet = """
# Unified Checkout + Payment Escrow
POST /v1/checkout/unified
Headers: Idempotency-Key: uuid-v4
Body: {
  "physicalItems": [{"productId": "p1", "variantId": "v2", "qty": 1}],
  "designItems": [{"serviceId": "d1", "packageTier": "PRO", "briefPayload": {...}}],
  "courierCode": "SICEPAT_REG",
  "paymentMethodCode": "QRIS_INSTANT"
}

# Courier Cost & Live Airway Bill Tracking
POST /v1/logistics/rates  -> { "origin": "BDG", "dest": "JKT", "weightGrams": 1250 }
GET  /v1/logistics/tracking/{awb}

# Design Workspace: Watermark Preview -> Revision -> Escrow Release
POST /v1/design-orders/{orderId}/revisions
POST /v1/orders/{orderId}/escrow/release
GET  /v1/storage/presigned-url?bucket=mydamar-masters&filename=Logo.ai

# GraphQL Product + Portfolio + Review Federation
query GetItemDetail(${'$'}id: ID!) {
  marketplaceItem(id: ${'$'}id) {
    id title rating
    ... on PhysicalProduct { variants { id label stock weightGrams } }
    ... on DesignService { packages { tier priceIdr revisionLimit } }
    reviews(limit: 5) { author rating comment photoUrl }
  }
}
            """.trimIndent()
        ),
        ArchitectureSection(
            id = "arch_tier4",
            title = "4. Infrastruktur Server Tier 4 & Zero-Trust Security",
            subtitle = "Fault-Tolerant 99.995% Uptime • HSM FIPS 140-3 • MFA & KYC Gate",
            codeSnippet = """
[Data Center Tier 4 - Fault-Tolerant Dual-Active (99.995% SLA)]
  ├── Dual-Path Redundant Power, Cooling & Fiber Backbone (2N+1)
  ├── Edge WAF + DDoS Mitigation + mTLS 1.3 antar Microservices
  ├── HSM Vault (FIPS 140-3 Level 3): AES-256-GCM enkripsi NIK/KITAS & Token Bank
  └── Immutable Security Audit Ledger (Zero-Trust Action Verification)

[Kebijakan Autentikasi & Proteksi Berlapis]
  1. Strong Password Policy: 8–16 karakter wajib huruf besar, huruf kecil, angka & simbol.
  2. Multi-Factor Auth (MFA):
     • POST /v1/auth/mfa/otp-sms    (SMS Gateway 6-digit TOTP)
     • POST /v1/auth/mfa/email      (Signed Security Email Challenge)
     • POST /v1/auth/mfa/qr-verify  (Encrypted QR Handshake Token)
  3. High-Risk Action Protection:
     • Pertanyaan Keamanan + Pembatasan Maksimal 3 Perangkat Tepercaya
     • Wajib untuk penarikan saldo, ubah sandi, tambah bank, hapus akun
  4. Identitas KYC (KTP / KITAS):
     • POST /v1/kyc/submit          (Aktivasi MyDamarPay Plus & Akun Penjual)
            """.trimIndent()
        ),
        ArchitectureSection(
            id = "arch_data_sec",
            title = "5. Blueprint Arsitektur Keamanan Data",
            subtitle = "Enkripsi In-Transit/At-Rest • KMS & Secrets • RBAC • Masked Logging",
            codeSnippet = """
1. ENKRIPSI DATA
   • In-Transit: TLS 1.3 (cipher AEAD TLS_AES_256_GCM_SHA384), HSTS wajib,
     Certificate Pinning di klien Android, serta mTLS antar layanan mikro.
   • At-Rest: AES-256-GCM untuk kolom sensitif (NIK/KITAS, token bank)
     & Envelope Encryption (DEK per record dibungkus KEK dari HSM FIPS 140-3).

2. KEY MANAGEMENT & PENYIMPANAN KREDENSIAL
   • KMS/HSM Terpusat: Rotasi KEK otomatis setiap 90 hari; kunci terpisah
     antara environment dev, staging, dan production.
   • Secrets Storage: Server memakai Vault / Secret Manager dengan TTL pendek;
     klien Android memakai Android Keystore + Secrets panel (BuildConfig),
     tanpa kredensial hardcoded di repositori kode.

3. KONTROL AKSES BERBASIS PERAN (RBAC) & LEAST PRIVILEGE
   • BUYER    : Akses katalog, keranjang, pesanan milik sendiri (user_id).
   • SELLER   : Kelola stok, etalase toko, dan pencairan Escrow toko sendiri.
   • KYC_AUDITOR : Verifikasi dokumen KYC bertopeng tanpa akses ubah saldo.
   • SYS_ADMIN   : Akses infrastruktur JIT (Just-In-Time) + MFA perangkat keras;
                   nol akses baca data KYC mentah tanpa persetujuan ganda (4-eyes).

4. LOGGING & MONITORING TANPA KEBOCORAN PII
   • Log Terstruktur JSON di SIEM: mencatat timestamp, request_id, user_hash,
     IP termask, event_type, & status_code.
   • Redaction Pipeline: Masking otomatis kata sandi, token JWT, OTP, NIK,
     nomor kartu, dan header Authorization sebelum masuk file log.
   • Deteksi Anomali: Alert real-time brute-force, login >3 perangkat, & lonjakan API.
            """.trimIndent()
        ),
        ArchitectureSection(
            id = "arch_checklist",
            title = "6. Checklist Keamanan Produksi (4 Kategori)",
            subtitle = "API & Auth • Database & Backup • Server & Jaringan • Privasi Pengguna",
            codeSnippet = """
[A] KEAMANAN API & AUTENTIKASI
 [✓] JWT RS256/EdDSA TTL pendek (15 mnt) + Refresh Token Rotation & Revocation.
 [✓] OAuth 2.0 / OIDC + PKCE untuk login Google & MFA wajib (SMS/Email/QR).
 [✓] Rate Limiting & Throttling (IP + User ID) serta Idempotency-Key di checkout.
 [✓] Validasi input ketat di Gateway & proteksi Tindakan Berisiko Tinggi.

[B] KEAMANAN DATABASE & BACKUP
 [✓] Parameterized Queries / Prepared Statements di seluruh akses SQL.
 [✓] Enkripsi TDE + kolom sensitif AES-256-GCM (NIK, KITAS, rekening).
 [✓] Prinsip Least Privilege akun DB (service terpisah, bukan superuser).
 [✓] Backup harian terenkripsi ke lokasi lintas-zona (Tier 4) + uji restore berkala.

[C] KONFIGURASI SERVER & JARINGAN
 [✓] CORS Strict Allowlist (domain resmi mydamar.id, tanpa wildcard '*' ber-auth).
 [✓] SSL/TLS 1.3 aktif + HSTS preload + redirect HTTP ke HTTPS paksa.
 [✓] Firewall VPC berlapis: hanya API Gateway terbuka; DB & HSM di subnet privat.
 [✓] Edge WAF + mitigasi DDoS + pemindaian kerentanan kontainer berkala.

[D] PERLINDUNGAN DATA PRIBADI PENGGUNA
 [✓] Kebijakan Privasi transparan (data umum vs spesifik, tujuan, retensi, hak).
 [✓] Persetujuan eksplisit (opt-in) & minimisasi data (Photo Picker, Coarse Location).
 [✓] Prosedur hapus/anonimisasi data saat akun ditutup atau masa retensi habis.
 [✓] Audit log ter-redaksi (tanpa OTP/password/NIK mentah) & pelaporan insiden.
            """.trimIndent()
        )
    )
}
