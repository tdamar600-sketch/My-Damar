package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.ShoppingCartCheckout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.DesignBrief
import com.example.model.MarketplaceItem
import com.example.model.ServicePackage
import com.example.ui.theme.DamarTeal
import com.example.util.formatIdr

private val presetSwatches = listOf(
    "#0F1E36" to 0xFF0F1E36L,
    "#D97706" to 0xFFD97706L,
    "#0D9488" to 0xFF0D9488L,
    "#1E293B" to 0xFF1E293BL,
    "#DC2626" to 0xFFDC2626L,
    "#F8F7F4" to 0xFFF8F7F4L
)

private val dimensionPresets = listOf(
    "Logo Vektor 1:1",
    "Banner 16:9 (1920x1080)",
    "Kemasan Box 3D (CMYK)",
    "Mobile UI (390x844)"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignBriefSheet(
    item: MarketplaceItem,
    selectedPackage: ServicePackage,
    onDismiss: () -> Unit,
    onSubmitBrief: (DesignBrief) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var brandName by remember { mutableStateOf("") }
    var dimensions by remember { mutableStateOf(dimensionPresets.first()) }
    var notes by remember { mutableStateOf("") }
    var referenceUri by remember { mutableStateOf<String?>(null) }
    val selectedColors = remember { mutableStateListOf("#0F1E36", "#D97706") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        referenceUri = uri?.toString()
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Formulir Brief Desain",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${selectedPackage.tier.label} • ${selectedPackage.title} (${formatIdr(selectedPackage.priceIdr)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = DamarTeal,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup Brief")
                }
            }

            OutlinedTextField(
                value = brandName,
                onValueChange = { brandName = it },
                label = { Text("Nama Brand / Proyek *") },
                placeholder = { Text("Contoh: Kopi Damar Nusantara") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("brief_brand_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Dimensi & Format Output",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dimensionPresets.forEach { preset ->
                        FilterChip(
                            selected = dimensions == preset,
                            onClick = { dimensions = preset },
                            label = { Text(preset) }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.ColorLens,
                        contentDescription = null,
                        tint = DamarTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Pilih Palet Warna Referensi (${selectedColors.size}/3)",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    presetSwatches.forEach { (hex, colorLong) ->
                        val isPicked = selectedColors.contains(hex)
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(
                                width = if (isPicked) 3.dp else 1.dp,
                                color = if (isSelectedColorDark(colorLong) && isPicked) DamarTeal
                                else if (isPicked) Color(0xFF0F1E36)
                                else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .size(38.dp)
                                .clickable {
                                    if (isPicked) {
                                        if (selectedColors.size > 1) selectedColors.remove(hex)
                                    } else if (selectedColors.size < 3) {
                                        selectedColors.add(hex)
                                    }
                                }
                        ) {
                            Box(
                                modifier = Modifier.background(Color(colorLong)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isPicked) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Dipilih",
                                        tint = if (isSelectedColorDark(colorLong)) Color.White else Color.Black,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Reference Image Upload via Android Photo Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Unggah Referensi Visual (Cloud CDN)",
                    style = MaterialTheme.typography.titleSmall
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (referenceUri == null) "Pilih Gambar Referensi dari Galeri"
                        else "Referensi Terlampir • Ganti Gambar"
                    )
                }
                if (referenceUri != null) {
                    AsyncImage(
                        model = referenceUri,
                        contentDescription = "Referensi visual desain",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Deskripsi Kebutuhan & Gaya Visual") },
                placeholder = { Text("Jelaskan target audiens, tone desain, atau teks wajib...") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("brief_notes_input")
            )

            Button(
                onClick = {
                    onSubmitBrief(
                        DesignBrief(
                            brandName = brandName.ifBlank { "Proyek ${item.category}" },
                            dimensions = dimensions,
                            colorPalette = selectedColors.toList(),
                            notes = notes.ifBlank { "Ikuti gaya portofolio utama studio." },
                            referenceImageUri = referenceUri,
                            referenceTag = if (referenceUri != null) "Referensi_Galeri.jpg" else "Moodboard_Standar"
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DamarTeal,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("brief_submit_button")
            ) {
                Icon(Icons.Rounded.ShoppingCartCheckout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Simpan Brief & Masuk Keranjang",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun isSelectedColorDark(colorLong: Long): Boolean {
    return colorLong != 0xFFF8F7F4L
}
