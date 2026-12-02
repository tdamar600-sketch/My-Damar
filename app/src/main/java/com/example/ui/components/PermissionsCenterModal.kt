package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarNavy
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.DamarTeal
import com.example.util.DamarPermissionHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsCenterModal(
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var refreshTick by remember { mutableIntStateOf(0) }

    val notifGranted = remember(refreshTick) { DamarPermissionHelper.isNotificationGranted(context) }
    val locationGranted = remember(refreshTick) { DamarPermissionHelper.isCoarseLocationGranted(context) }
    val cameraGranted = remember(refreshTick) { DamarPermissionHelper.isCameraGranted(context) }
    val isOnline = remember(refreshTick) { DamarPermissionHelper.isNetworkOnline(context) }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        refreshTick++
        onFeedback(
            if (granted) "Izin notifikasi diaktifkan untuk status pesanan & chat."
            else "Izin notifikasi ditolak. Anda bisa mengaktifkannya di Pengaturan."
        )
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        refreshTick++
        if (granted) {
            val city = DamarPermissionHelper.resolveApproximateCityLabel(context)
            onFeedback("Izin lokasi aktif: $city")
        } else {
            onFeedback("Izin lokasi ditolak. Pilih kurir secara manual di Checkout.")
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        refreshTick++
        onFeedback(
            if (granted) "Izin kamera aktif untuk foto ulasan & referensi brief."
            else "Izin kamera ditolak. Gunakan Photo Picker galeri tanpa izin penyimpanan."
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Izin & Privasi Android",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Prinsip Least-Privilege sesuai standar Google Play Policy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                }
            }

            PermissionRowCard(
                icon = Icons.Rounded.NotificationsActive,
                title = "Notifikasi Real-time (POST_NOTIFICATIONS)",
                description = "Peringatan instan status resi, pesan chat masuk, dan revisi desain.",
                isGranted = notifGranted,
                actionLabel = "Izinkan",
                testTag = "perm_notif_button",
                onRequest = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onFeedback("Izin notifikasi otomatis aktif pada Android versi ini.")
                    }
                }
            )

            PermissionRowCard(
                icon = Icons.Rounded.LocationOn,
                title = "Lokasi Perkiraan Kota (ACCESS_COARSE_LOCATION)",
                description = "Mendeteksi kota tujuan secara akurat tanpa melacak lokasi presisi/latar belakang.",
                isGranted = locationGranted,
                actionLabel = "Izinkan",
                testTag = "perm_location_button",
                onRequest = {
                    locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            )

            PermissionRowCard(
                icon = Icons.Rounded.CameraAlt,
                title = "Kamera Opsional (CAMERA)",
                description = "Memotret langsung bukti barang untuk ulasan atau sketsa referensi brief desain.",
                isGranted = cameraGranted,
                actionLabel = "Izinkan",
                testTag = "perm_camera_button",
                onRequest = {
                    cameraLauncher.launch(Manifest.permission.CAMERA)
                }
            )

            // Zero-Permission Photo Picker & SAF info
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, DamarTeal.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = DamarTeal)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Galeri & Dokumen (Tanpa Izin Penyimpanan)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Menggunakan Android Photo Picker & Storage Access Framework sehingga tidak meminta READ_EXTERNAL_STORAGE / READ_MEDIA_IMAGES.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Network state (Install-time permission)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = if (isOnline) DamarSuccess else DamarAmber
                        )
                        Column {
                            Text(
                                text = "Jaringan & API (INTERNET / ACCESS_NETWORK_STATE)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = if (isOnline) "Terhubung ke API Gateway My Damar" else "Mode Offline Lokal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { DamarPermissionHelper.openAppSettings(context) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Kelola Izin di Pengaturan Sistem")
            }
        }
    }
}

@Composable
private fun PermissionRowCard(
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    actionLabel: String,
    testTag: String,
    onRequest: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isGranted) DamarSuccess else DamarAmber,
                modifier = Modifier.size(24.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isGranted) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DamarSuccess.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Diizinkan",
                            tint = DamarSuccess,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Aktif",
                            style = MaterialTheme.typography.labelSmall,
                            color = DamarSuccess,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Button(
                    onClick = onRequest,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DamarNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag(testTag)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
