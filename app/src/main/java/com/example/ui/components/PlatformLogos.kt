package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AssuredWorkload
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCarFilled
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.MapsHomeWork
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ServiceBrandVisual(
    val primaryColor: Color,
    val secondaryColor: Color,
    val icon: ImageVector,
    val monogram: String,
    val iconTint: Color = Color.White
)

private fun brandVisualForService(serviceId: String): ServiceBrandVisual = when (serviceId) {
    // 1. Pembayaran
    "pay_pulsa" -> ServiceBrandVisual(Color(0xFFDC2626), Color(0xFFEF4444), Icons.Rounded.PhoneAndroid, "PLS")
    "pay_data" -> ServiceBrandVisual(Color(0xFF1D4ED8), Color(0xFF3B82F6), Icons.Rounded.SignalCellularAlt, "4G/5G")
    "pay_emoney" -> ServiceBrandVisual(Color(0xFF0E7490), Color(0xFF06B6D4), Icons.Rounded.Contactless, "NFC")
    "pay_roaming" -> ServiceBrandVisual(Color(0xFF6D28D9), Color(0xFF8B5CF6), Icons.Rounded.Public, "INTL")
    "pay_ewallet" -> ServiceBrandVisual(Color(0xFF047857), Color(0xFF10B981), Icons.Rounded.AccountBalanceWallet, "WAL")

    // 2. Tagihan
    "bill_pln" -> ServiceBrandVisual(Color(0xFF0284C7), Color(0xFF0369A1), Icons.Rounded.Bolt, "PLN", Color(0xFFFACC15))
    "bill_telkom" -> ServiceBrandVisual(Color(0xFFB91C1C), Color(0xFFEF4444), Icons.Rounded.Router, "TLK")
    "bill_pdam" -> ServiceBrandVisual(Color(0xFF0369A1), Color(0xFF38BDF8), Icons.Rounded.WaterDrop, "AIR")
    "bill_kredit" -> ServiceBrandVisual(Color(0xFFB45309), Color(0xFFF59E0B), Icons.Rounded.RequestQuote, "KRD")
    "bill_cc" -> ServiceBrandVisual(Color(0xFF1E293B), Color(0xFF475569), Icons.Rounded.CreditCard, "CARD")
    "bill_edu" -> ServiceBrandVisual(Color(0xFF4338CA), Color(0xFF6366F1), Icons.Rounded.School, "EDU")
    "bill_pgn" -> ServiceBrandVisual(Color(0xFF0284C7), Color(0xFF0EA5E9), Icons.Rounded.LocalFireDepartment, "PGN", Color(0xFFFDE047))
    "bill_ipl" -> ServiceBrandVisual(Color(0xFF0F766E), Color(0xFF14B8A6), Icons.Rounded.Apartment, "IPL")
    "bill_asuransi" -> ServiceBrandVisual(Color(0xFF15803D), Color(0xFF22C55E), Icons.Rounded.HealthAndSafety, "ASR")
    "bill_einvoice" -> ServiceBrandVisual(Color(0xFF5B21B6), Color(0xFF7C3AED), Icons.Rounded.ReceiptLong, "INV")

    // 3. Layanan Pemerintah
    "gov_bpjs" -> ServiceBrandVisual(Color(0xFF059669), Color(0xFF0284C7), Icons.Rounded.MedicalServices, "BPJS")
    "gov_esamsat" -> ServiceBrandVisual(Color(0xFF1E3A8A), Color(0xFF2563EB), Icons.Rounded.DirectionsCarFilled, "SMT")
    "gov_signal" -> ServiceBrandVisual(Color(0xFF0F766E), Color(0xFF0D9488), Icons.Rounded.VerifiedUser, "SGN")
    "gov_pbb" -> ServiceBrandVisual(Color(0xFF92400E), Color(0xFFD97706), Icons.Rounded.MapsHomeWork, "PBB")
    "gov_mpn" -> ServiceBrandVisual(Color(0xFF0F1E36), Color(0xFF1E3A5F), Icons.Rounded.AccountBalance, "MPN", Color(0xFFFBBF24))
    "gov_retribusi" -> ServiceBrandVisual(Color(0xFF7E22CE), Color(0xFFA855F7), Icons.Rounded.Store, "RTR")
    "gov_kua" -> ServiceBrandVisual(Color(0xFF166534), Color(0xFF16A34A), Icons.Rounded.Favorite, "KUA")
    "gov_spt" -> ServiceBrandVisual(Color(0xFF1E40AF), Color(0xFF3B82F6), Icons.Rounded.Assessment, "SPT", Color(0xFFFACC15))
    "gov_etilang" -> ServiceBrandVisual(Color(0xFF991B1B), Color(0xFFDC2626), Icons.Rounded.Gavel, "ETLG")
    "gov_sbn" -> ServiceBrandVisual(Color(0xFF9F1239), Color(0xFFE11D48), Icons.Rounded.AssuredWorkload, "SBN", Color(0xFFFDE68A))

    // 4. Transportasi & Akomodasi
    "trn_kai" -> ServiceBrandVisual(Color(0xFFEA580C), Color(0xFF1D4ED8), Icons.Rounded.Train, "KAI")
    "trn_flight" -> ServiceBrandVisual(Color(0xFF0284C7), Color(0xFF38BDF8), Icons.Rounded.Flight, "AIR")
    "trn_bus" -> ServiceBrandVisual(Color(0xFF15803D), Color(0xFF4ADE80), Icons.Rounded.DirectionsBus, "BUS")
    "trn_hotel" -> ServiceBrandVisual(Color(0xFF6D28D9), Color(0xFF9333EA), Icons.Rounded.Hotel, "HTL")
    "trn_taxi" -> ServiceBrandVisual(Color(0xFFCA8A04), Color(0xFFFACC15), Icons.Rounded.LocalTaxi, "TAXI", Color(0xFF0F172A))
    "trn_parkir" -> ServiceBrandVisual(Color(0xFF1D4ED8), Color(0xFF2563EB), Icons.Rounded.LocalParking, "PRK")

    // 5. Keuangan
    "fin_emas" -> ServiceBrandVisual(Color(0xFFB45309), Color(0xFFF59E0B), Icons.Rounded.WorkspacePremium, "Au", Color(0xFFFFFBEB))
    "fin_donasi" -> ServiceBrandVisual(Color(0xFFBE123C), Color(0xFFF43F5E), Icons.Rounded.VolunteerActivism, "DNS")
    "fin_zakat" -> ServiceBrandVisual(Color(0xFF047857), Color(0xFF059669), Icons.Rounded.AccountBalanceWallet, "ZKT")
    "fin_wakaf" -> ServiceBrandVisual(Color(0xFF0F766E), Color(0xFF14B8A6), Icons.Rounded.Mosque, "WKF")
    "fin_fidyah" -> ServiceBrandVisual(Color(0xFFA16207), Color(0xFFD97706), Icons.Rounded.Restaurant, "FDY")
    "fin_invest" -> ServiceBrandVisual(Color(0xFF3730A3), Color(0xFF4F46E5), Icons.Rounded.Insights, "INV")

    // 6. Layanan
    else -> ServiceBrandVisual(Color(0xFF0F1E36), Color(0xFFD97706), Icons.Rounded.DesignServices, "JASA")
}

@Composable
fun ServicePlatformLogo(
    serviceId: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val visual = brandVisualForService(serviceId)
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    Brush.linearGradient(listOf(visual.primaryColor, visual.secondaryColor))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = visual.monogram,
                tint = visual.iconTint,
                modifier = Modifier.size(size * 0.54f)
            )
        }
        Surface(
            shape = RoundedCornerShape(5.dp),
            color = Color(0xFF0F172A).copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 3.dp, y = 3.dp)
        ) {
            Text(
                text = visual.monogram,
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
fun GoogleBrandLogo(
    size: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val strokeWidth = this.size.minDimension * 0.22f
        val inset = strokeWidth / 2f
        val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFFEA4335), // Red
            startAngle = -145f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05), // Yellow
            startAngle = 145f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853), // Green
            startAngle = 45f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF4285F4), // Blue
            startAngle = -35f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(this.size.width * 0.52f, this.size.height * 0.5f),
            end = Offset(this.size.width * 0.94f, this.size.height * 0.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
fun AuthMethodLogo(
    methodName: String,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    when (methodName) {
        "GOOGLE" -> Surface(
            shape = CircleShape,
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = modifier.size(size + 4.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                GoogleBrandLogo(size = size * 0.78f)
            }
        }
        "PHONE" -> Box(
            modifier = modifier
                .size(size + 4.dp)
                .clip(CircleShape)
                .background(Color(0xFF059669)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Phone, contentDescription = "Telepon", tint = Color.White, modifier = Modifier.size(size * 0.68f))
        }
        else -> Box(
            modifier = modifier
                .size(size + 4.dp)
                .clip(CircleShape)
                .background(Color(0xFF2563EB)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Email, contentDescription = "Email", tint = Color.White, modifier = Modifier.size(size * 0.68f))
        }
    }
}

@Composable
fun CourierBrandLogo(
    courierCode: String,
    modifier: Modifier = Modifier
) {
    val (bg, accent, label) = when {
        courierCode.contains("SICEPAT", ignoreCase = true) -> Triple(Color(0xFFDC2626), Color(0xFFFACC15), "SC")
        courierCode.contains("JNE", ignoreCase = true) -> Triple(Color(0xFF1E3A8A), Color(0xFFEF4444), "JNE")
        else -> Triple(Color(0xFF7C3AED), Color(0xFFFDE047), "AA")
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = modifier.size(38.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
    }
}

@Composable
fun PaymentBrandLogo(
    methodIdOrName: String,
    modifier: Modifier = Modifier
) {
    val upper = methodIdOrName.uppercase()
    when {
        upper.contains("QRIS") -> Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF0F1E36),
            modifier = modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.QrCode2, contentDescription = "QRIS", tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
        upper.contains("BCA") -> Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF00529C),
            modifier = modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("BCA", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        upper.contains("MANDIRI") -> Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF003D79),
            modifier = modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("MDR", color = Color(0xFFFACC15), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        upper.contains("GOPAY") || upper.contains("EWALLET") || upper.contains("OVO") || upper.contains("DANA") -> Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF00AED6),
            modifier = modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = "E-Wallet", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        upper.contains("VISA") || upper.contains("CC") || upper.contains("KREDIT") -> Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF1E293B),
            modifier = modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(24.dp)) {
                    drawCircle(color = Color(0xFFEB001B), radius = 7.dp.toPx(), center = Offset(size.width * 0.36f, size.height * 0.5f))
                    drawCircle(color = Color(0xFFF79E1B).copy(alpha = 0.9f), radius = 7.dp.toPx(), center = Offset(size.width * 0.64f, size.height * 0.5f))
                }
            }
        }
        else -> Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF0D9488),
            modifier = modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}
