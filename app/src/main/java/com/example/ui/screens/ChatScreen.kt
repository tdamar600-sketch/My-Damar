package com.example.ui.screens

import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.ui.theme.DamarAmber
import com.example.ui.theme.DamarGoldBright
import com.example.ui.theme.DamarNavy
import com.example.ui.theme.DamarSuccess
import com.example.ui.theme.DamarTeal
import com.example.util.formatIdr
import com.example.viewmodel.MyDamarUiState

@Composable
fun ChatScreen(
    uiState: MyDamarUiState,
    onOpenThread: (String?) -> Unit,
    onSendMessage: (String, String, String?) -> Unit,
    onAcceptCustomOffer: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeThread = uiState.activeChatThread
    if (activeThread != null) {
        ChatConversationView(
            thread = activeThread,
            onBack = { onOpenThread(null) },
            onSend = { text, attachment -> onSendMessage(activeThread.threadId, text, attachment) },
            onAcceptOffer = { msgId -> onAcceptCustomOffer(activeThread.threadId, msgId) },
            modifier = modifier
        )
        return
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Chat Real-time & Penawaran Kustom",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Kirim lampiran brief, pantau status online desainer, dan terima custom offer langsung ke keranjang.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(uiState.chatThreads, key = { it.threadId }) { thread ->
                val lastMsg = thread.messages.lastOrNull()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_thread_${thread.threadId}")
                        .clickable { onOpenThread(thread.threadId) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(DamarNavy),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = thread.sellerName.take(2).uppercase(),
                                    color = DamarGoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (thread.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clip(CircleShape)
                                        .background(DamarSuccess)
                                        .align(Alignment.BottomEnd)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = thread.sellerName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = thread.lastActiveLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (thread.isOnline) DamarSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = thread.sellerRole,
                                style = MaterialTheme.typography.labelSmall,
                                color = DamarTeal
                            )
                            Text(
                                text = lastMsg?.text ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatConversationView(
    thread: ChatThread,
    onBack: () -> Unit,
    onSend: (String, String?) -> Unit,
    onAcceptOffer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var messageInput by remember { mutableStateOf("") }
    var attachedFile by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 840.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = thread.sellerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${thread.lastActiveLabel} • WebSocket Connected",
                        style = MaterialTheme.typography.labelSmall,
                        color = DamarSuccess
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(thread.messages, key = { it.id }) { msg ->
                ChatBubbleItem(
                    message = msg,
                    onAcceptOffer = { onAcceptOffer(msg.id) }
                )
            }
        }

        if (attachedFile != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lampiran: $attachedFile",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = "Hapus",
                        style = MaterialTheme.typography.labelSmall,
                        color = DamarAmber,
                        modifier = Modifier.clickable { attachedFile = null }
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            val context = LocalContext.current
            val docPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    val fileName = runCatching {
                        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (cursor.moveToFirst() && idx >= 0) cursor.getString(idx) else null
                        }
                    }.getOrNull() ?: uri.lastPathSegment ?: "Lampiran_Desain"
                    attachedFile = fileName
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { docPicker.launch(arrayOf("application/pdf", "image/*")) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.AttachFile, contentDescription = "Lampirkan File Desain")
                }

                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    placeholder = { Text("Tulis pesan ke ${thread.sellerName}...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field")
                )

                IconButton(
                    onClick = {
                        onSend(messageInput, attachedFile)
                        messageInput = ""
                        attachedFile = null
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(DamarNavy)
                        .testTag("chat_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Kirim Pesan",
                        tint = DamarGoldBright
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    onAcceptOffer: () -> Unit
) {
    val isBuyer = message.senderIsBuyer
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isBuyer) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isBuyer) 16.dp else 4.dp,
                bottomEnd = if (isBuyer) 4.dp else 16.dp
            ),
            color = if (isBuyer) DamarNavy else MaterialTheme.colorScheme.surface,
            border = if (isBuyer) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isBuyer) Color.White else MaterialTheme.colorScheme.onSurface
                )

                if (message.attachmentName != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isBuyer) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Description,
                                contentDescription = null,
                                tint = DamarAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = message.attachmentName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isBuyer) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                message.customOffer?.let { offer ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, DamarAmber)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = DamarAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Penawaran Harga Kustom",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = offer.serviceTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = offer.deliverablesSummary,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${formatIdr(offer.offeredPriceIdr)} • ${offer.deliveryDays} hari • ${offer.revisionQuota}x Revisi",
                                style = MaterialTheme.typography.labelLarge,
                                color = DamarNavy,
                                fontWeight = FontWeight.Bold
                            )

                            Button(
                                onClick = onAcceptOffer,
                                enabled = !offer.isAccepted,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (offer.isAccepted) DamarSuccess else DamarTeal,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .testTag("accept_custom_offer_button")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (offer.isAccepted) "Sudah di Keranjang" else "Terima & Masuk Keranjang",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Text(
                    text = message.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isBuyer) Color.White.copy(alpha = 0.65f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
