package com.example.network

import com.squareup.moshi.JsonClass
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit REST API & GraphQL Gateway Contract for My Damar Microservices.
 * Routed through centralized API Gateway (https://api.mydamar.id/v1/).
 */
interface MyDamarApiService {

    // 1. Tier 4 Auth, MFA & Identity Service
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiEnvelope<AuthSessionDto>

    @POST("auth/mfa/challenge")
    suspend fun requestMfaChallenge(@Body request: MfaChallengeRequest): ApiEnvelope<MfaChallengeResponse>

    @POST("auth/mfa/verify")
    suspend fun verifyMfaChallenge(@Body request: MfaVerifyRequest): ApiEnvelope<AuthSessionDto>

    @POST("security/high-risk/verify")
    suspend fun verifyHighRiskAction(@Body request: HighRiskVerifyRequest): ApiEnvelope<HighRiskTokenDto>

    @POST("kyc/submit")
    suspend fun submitKycVerification(@Body request: KycSubmitRequest): ApiEnvelope<KycStatusDto>

    // 2. Product & Design Service Catalog (Product Service)
    @GET("catalog/items")
    suspend fun getCatalog(
        @Query("type") type: String? = null,
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1
    ): ApiEnvelope<List<CatalogItemDto>>

    // 3. Logistics & Courier Server (Shipping Service -> JNE / SiCepat / AnterAja)
    @POST("logistics/rates")
    suspend fun calculateShippingRates(@Body request: ShippingRateRequest): ApiEnvelope<List<CourierRateDto>>

    @GET("logistics/tracking/{awb}")
    suspend fun trackShipment(@Path("awb") airwayBill: String): ApiEnvelope<TrackingResponseDto>

    // 4. Unified Order & Escrow Payment Gateway (Order Service + Midtrans/Xendit Escrow)
    @POST("checkout/unified")
    suspend fun createUnifiedCheckout(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: UnifiedCheckoutRequest
    ): ApiEnvelope<UnifiedCheckoutResponse>

    @POST("orders/{orderId}/escrow/release")
    suspend fun releaseEscrow(@Path("orderId") orderId: String): ApiEnvelope<EscrowReleaseResponse>

    // 5. Design Workspace & Cloud Storage Signed URLs (S3 / GCS CDN)
    @POST("design-orders/{orderId}/revisions")
    suspend fun requestDesignRevision(
        @Path("orderId") orderId: String,
        @Body request: RevisionRequestDto
    ): ApiEnvelope<DesignMilestoneDto>

    @GET("storage/presigned-url")
    suspend fun getPresignedUploadUrl(
        @Query("bucket") bucket: String,
        @Query("filename") filename: String,
        @Query("mimeType") mimeType: String
    ): ApiEnvelope<PresignedUrlDto>

    // 6. Real-Time Chat & Custom Offer Service (REST fallback + WebSocket wss://ws.mydamar.id)
    @POST("chat/threads/{threadId}/offers")
    suspend fun sendCustomOffer(
        @Path("threadId") threadId: String,
        @Body offer: CustomOfferRequestDto
    ): ApiEnvelope<CustomOfferResponseDto>

    // 7. Seller & Designer Center Payouts
    @PATCH("seller/inventory/{variantId}")
    suspend fun updateStock(
        @Path("variantId") variantId: String,
        @Body body: UpdateStockRequest
    ): ApiEnvelope<Unit>

    @POST("seller/payouts/withdraw")
    suspend fun withdrawBalance(@Body body: WithdrawRequest): ApiEnvelope<WithdrawResponse>

    // 8. GraphQL Federation Endpoint for Rich Product + Portfolio + Review Queries
    @POST("graphql")
    suspend fun executeGraphQl(@Body query: GraphQlRequest): ApiEnvelope<Map<String, Any>>
}

@JsonClass(generateAdapter = true)
data class ApiEnvelope<T>(
    val success: Boolean,
    val requestId: String,
    val data: T
)

@JsonClass(generateAdapter = true)
data class LoginRequest(val email: String, val deviceTokenFcm: String)

@JsonClass(generateAdapter = true)
data class AuthSessionDto(val accessToken: String, val refreshToken: String, val userId: String)

@JsonClass(generateAdapter = true)
data class CatalogItemDto(
    val id: String,
    val type: String,
    val title: String,
    val priceIdr: Long,
    val rating: Double
)

@JsonClass(generateAdapter = true)
data class ShippingRateRequest(
    val originCityCode: String,
    val destinationCityCode: String,
    val totalWeightGrams: Int
)

@JsonClass(generateAdapter = true)
data class CourierRateDto(
    val courierCode: String,
    val service: String,
    val costIdr: Long,
    val etd: String
)

@JsonClass(generateAdapter = true)
data class TrackingResponseDto(val awb: String, val status: String, val lastLocation: String)

@JsonClass(generateAdapter = true)
data class UnifiedCheckoutRequest(
    val physicalItems: List<CheckoutPhysicalLine>,
    val designItems: List<CheckoutDesignLine>,
    val courierCode: String?,
    val paymentMethodCode: String
)

@JsonClass(generateAdapter = true)
data class CheckoutPhysicalLine(val productId: String, val variantId: String, val qty: Int)

@JsonClass(generateAdapter = true)
data class CheckoutDesignLine(
    val serviceId: String,
    val packageTier: String,
    val briefPayload: Map<String, String>
)

@JsonClass(generateAdapter = true)
data class UnifiedCheckoutResponse(
    val transactionGroupId: String,
    val paymentInstructionCode: String,
    val escrowStatus: String,
    val totalAmountIdr: Long
)

@JsonClass(generateAdapter = true)
data class EscrowReleaseResponse(val orderId: String, val releasedAmountIdr: Long, val status: String)

@JsonClass(generateAdapter = true)
data class RevisionRequestDto(val milestoneId: String, val notes: String)

@JsonClass(generateAdapter = true)
data class DesignMilestoneDto(val milestoneId: String, val revisionRemaining: Int, val previewUrl: String)

@JsonClass(generateAdapter = true)
data class PresignedUrlDto(val uploadUrl: String, val cdnPublicUrl: String, val expiresInSec: Int)

@JsonClass(generateAdapter = true)
data class CustomOfferRequestDto(
    val serviceId: String,
    val title: String,
    val priceIdr: Long,
    val deliveryDays: Int
)

@JsonClass(generateAdapter = true)
data class CustomOfferResponseDto(val offerId: String, val status: String)

@JsonClass(generateAdapter = true)
data class UpdateStockRequest(val stock: Int)

@JsonClass(generateAdapter = true)
data class WithdrawRequest(val amountIdr: Long, val bankCode: String, val accountNumber: String)

@JsonClass(generateAdapter = true)
data class WithdrawResponse(val payoutId: String, val status: String)

@JsonClass(generateAdapter = true)
data class GraphQlRequest(val query: String, val variables: Map<String, String> = emptyMap())

@JsonClass(generateAdapter = true)
data class MfaChallengeRequest(val channel: String, val destination: String)

@JsonClass(generateAdapter = true)
data class MfaChallengeResponse(val challengeId: String, val expiresInSec: Int, val qrToken: String?)

@JsonClass(generateAdapter = true)
data class MfaVerifyRequest(val challengeId: String, val codeOrToken: String, val deviceId: String)

@JsonClass(generateAdapter = true)
data class HighRiskVerifyRequest(val actionType: String, val securityAnswerHash: String, val deviceId: String)

@JsonClass(generateAdapter = true)
data class HighRiskTokenDto(val stepUpToken: String, val validForSeconds: Int)

@JsonClass(generateAdapter = true)
data class KycSubmitRequest(val docType: String, val docNumber: String, val fullName: String, val birthDate: String)

@JsonClass(generateAdapter = true)
data class KycStatusDto(val status: String, val payPlusActivated: Boolean, val sellerApproved: Boolean)

