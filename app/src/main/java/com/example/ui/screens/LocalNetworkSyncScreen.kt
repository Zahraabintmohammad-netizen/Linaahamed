package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.YemeniCard
import com.example.ui.YemeniCardViewModel
import com.example.ui.theme.YemeniRedPrimary
import com.example.ui.theme.YemeniSandGold
import com.example.ui.theme.YemeniTealSecure

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LocalNetworkSyncScreen(
    viewModel: YemeniCardViewModel,
    modifier: Modifier = Modifier
) {
    val isEnglish by viewModel.isEnglish.collectAsState()
    val isServerRunning by viewModel.isLocalServerRunning.collectAsState()
    val serverIp by viewModel.localServerIp.collectAsState()
    val serverPort by viewModel.localServerPort.collectAsState()
    val incomingCards by viewModel.incomingLocalSyncCards.collectAsState()
    val serverLogs by viewModel.localServerLogs.collectAsState()
    val clientStatus by viewModel.localClientStatus.collectAsState()
    val clientError by viewModel.localClientError.collectAsState()
    val localWalletCards by viewModel.cards.collectAsState()

    var isAdminMode by remember { mutableStateOf(true) }
    var inputIpAddress by remember { mutableStateOf("192.168.1.100") }
    var selectedWalletCardForTransfer by remember { mutableStateOf<YemeniCard?>(null) }
    val context = LocalContext.current

    // Initialize selected card if available
    LaunchedEffect(localWalletCards) {
        if (selectedWalletCardForTransfer == null && localWalletCards.isNotEmpty()) {
            selectedWalletCardForTransfer = localWalletCards.first()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides (if (isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl)) {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // Feature Header Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = YemeniTealSecure.copy(alpha = 0.05f)),
                border = BorderStroke(1.dp, YemeniTealSecure.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(YemeniTealSecure.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SettingsEthernet,
                            contentDescription = null,
                            tint = YemeniTealSecure,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = TranslationUtils.translate("local_network_sync_title", isEnglish),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = YemeniTealSecure
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = TranslationUtils.translate("local_network_sync_desc", isEnglish),
                            fontSize = 11.sp,
                            color = Color.Gray,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Toggle admin / citizen button
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .background(Color(0xFFF1F3F3)),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isAdminMode) YemeniTealSecure else Color.Transparent)
                        .clickable { isAdminMode = true }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = TranslationUtils.translate("local_network_admin_mode", isEnglish),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isAdminMode) Color.White else Color.Gray
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (!isAdminMode) YemeniTealSecure else Color.Transparent)
                        .clickable { isAdminMode = false }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = TranslationUtils.translate("local_network_citizen_mode", isEnglish),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (!isAdminMode) Color.White else Color.Gray
                    )
                }
            }
        }

        if (isAdminMode) {
            // ADMIN HOSTER PORTAL
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (isServerRunning) Color(0xFFF0FDF4) else Color(0xFFFAFAFA)),
                    border = BorderStroke(1.dp, if (isServerRunning) Color(0xFFBBF7D0) else Color.LightGray.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (isServerRunning) Color(0xFF16A34A) else Color.Gray)
                                )
                                Text(
                                    text = if (isServerRunning) "المخدم المحلي نشط وجاهز" else "المخدم المحلي متوقف",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isServerRunning) Color(0xFF15803D) else Color.Gray
                                )
                            }

                            // Dynamic Switch to toggle
                            Switch(
                                checked = isServerRunning,
                                onCheckedChange = { active ->
                                    if (active) viewModel.startLocalServer() else viewModel.stopLocalServer()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF16A34A),
                                    uncheckedThumbColor = YemeniTealSecure,
                                    uncheckedTrackColor = Color.LightGray
                                )
                            )
                        }

                        if (isServerRunning) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFEDEFEF), RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("عنوان IP الخادم:", fontSize = 11.sp, color = Color.Gray)
                                    Text(serverIp, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("منفذ الاتصال (Port):", fontSize = 11.sp, color = Color.Gray)
                                    Text(serverPort.toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("طبيعة الشبكة:", fontSize = 11.sp, color = Color.Gray)
                                    Text("نقطة اتصال محلية Wi-Fi / Hotspot", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = YemeniTealSecure)
                                }
                            }
                        }
                    }
                }
            }

            // Real-time Requests Queue
            item {
                Text(
                    text = TranslationUtils.translate("local_network_incoming_queue", isEnglish),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = YemeniTealSecure,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (incomingCards.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PortableWifiOff,
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = TranslationUtils.translate("local_network_no_requests", isEnglish),
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(incomingCards) { incoming ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, YemeniRedPrimary.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Mini avatar or placeholder
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(YemeniSandGold.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = YemeniTealSecure
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = incoming.fullName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "الرقم الوطني: ${incoming.nationalNumber}",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = "اسم الأم: ${incoming.motherName} | المهنة: ${incoming.profession}",
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }

                                Surface(
                                    color = YemeniSandGold.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = incoming.bloodType,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = YemeniTealSecure,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.approveIncomingCard(incoming) },
                                    colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = TranslationUtils.translate("local_network_approve_btn", isEnglish),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { viewModel.rejectIncomingCard(incoming) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniRedPrimary),
                                    border = BorderStroke(1.dp, YemeniRedPrimary),
                                    modifier = Modifier.weight(0.6f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = TranslationUtils.translate("local_network_reject_btn", isEnglish),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Real-time Event Log window
            item {
                Text(
                    text = "سجل أحداث نقطة الاتصال ومراقبة الشبكة",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = YemeniTealSecure,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    if (serverLogs.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "السجل فارغ. يرجى تفعيل المخدم للبدء في تتبع الاتصالات والمزامنة.",
                                color = Color.Gray,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            items(serverLogs) { log ->
                                Text(
                                    text = log,
                                    color = Color(0xFF38BDF8),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // CITIZEN SENDER CLIENT PORTAL
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = TranslationUtils.translate("local_network_transmit_header", isEnglish),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = YemeniTealSecure
                        )

                        // IP Address text input field
                        OutlinedTextField(
                            value = inputIpAddress,
                            onValueChange = { inputIpAddress = it },
                            label = { Text(TranslationUtils.translate("local_network_set_ip_hint", isEnglish), fontSize = 11.sp) },
                            leadingIcon = { Icon(Icons.Default.Keyboard, contentDescription = null, tint = YemeniTealSecure) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = YemeniSandGold,
                                unfocusedBorderColor = Color.LightGray
                            ),
                            placeholder = { Text("192.168.1.100", color = Color.LightGray) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = TextAlign.Left,
                                textDirection = TextDirection.Ltr
                            )
                        )

                        if (localWalletCards.isEmpty()) {
                            Text(
                                text = "لا توجد بطاقة في محفظتك المحلية حالياً لنقلها. يرجى إصدار بطاقة مواطن أولاً.",
                                fontSize = 11.sp,
                                color = YemeniRedPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                text = TranslationUtils.translate("local_network_select_card_to_send", isEnglish),
                                fontSize = 11.sp,
                                color = Color.Gray
                            )

                            // Horizontally scrollable card choices
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                localWalletCards.forEach { card ->
                                    val isSelected = selectedWalletCardForTransfer?.id == card.id
                                    Box(
                                        modifier = Modifier
                                            .border(
                                                2.dp,
                                                if (isSelected) YemeniSandGold else Color.LightGray.copy(alpha = 0.3f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .background(if (isSelected) YemeniSandGold.copy(alpha = 0.05f) else Color.Transparent)
                                            .clickable { selectedWalletCardForTransfer = card }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = card.fullName.split(" ").firstOrNull() ?: card.fullName,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) YemeniTealSecure else Color.Black
                                            )
                                            Text(
                                                text = card.nationalNumber,
                                                fontSize = 9.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            }

                            // Connection status area
                            AnimatedVisibility(
                                visible = clientStatus != "IDLE",
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = when (clientStatus) {
                                            "CONNECTING" -> Color(0xFFFEF3C7)
                                            "SUCCESS" -> Color(0xFFF0FDF4)
                                            else -> Color(0xFFFEF2F2)
                                        }
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        when (clientStatus) {
                                            "CONNECTING" -> Color(0xFFFDE68A)
                                            "SUCCESS" -> Color(0xFFBBF7D0)
                                            else -> Color(0xFFFCA5A5)
                                        }
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = when (clientStatus) {
                                                "CONNECTING" -> Icons.Default.CloudSync
                                                "SUCCESS" -> Icons.Default.CloudDone
                                                else -> Icons.Default.ErrorOutline
                                            },
                                            contentDescription = null,
                                            tint = when (clientStatus) {
                                                "CONNECTING" -> Color(0xFFD97706)
                                                "SUCCESS" -> Color(0xFF16A34A)
                                                else -> YemeniRedPrimary
                                            }
                                        )

                                        Column {
                                            Text(
                                                text = when (clientStatus) {
                                                    "CONNECTING" -> TranslationUtils.translate("local_network_status_connecting", isEnglish)
                                                    "SUCCESS" -> TranslationUtils.translate("local_network_status_success", isEnglish)
                                                    else -> TranslationUtils.translate("local_network_status_error", isEnglish)
                                                },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = when (clientStatus) {
                                                    "CONNECTING" -> Color(0xFF92400E)
                                                    "SUCCESS" -> Color(0xFF166534)
                                                    else -> Color(0xFF991B1B)
                                                }
                                            )
                                            if (clientStatus == "ERROR" && clientError != null) {
                                                Text(
                                                    text = clientError ?: "",
                                                    fontSize = 9.sp,
                                                    color = Color.Red.copy(alpha = 0.8f),
                                                    lineHeight = 13.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Action button
                            val isConnecting = clientStatus == "CONNECTING"
                            Button(
                                onClick = {
                                    selectedWalletCardForTransfer?.let { card ->
                                        viewModel.transmitCardToLocalAdmin(inputIpAddress, card) { success, msg ->
                                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                enabled = !isConnecting && selectedWalletCardForTransfer != null,
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniSandGold, contentColor = YemeniTealSecure),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                if (isConnecting) {
                                    CircularProgressIndicator(color = YemeniTealSecure, modifier = Modifier.size(20.dp))
                                } else {
                                    Icon(Icons.Default.SendToMobile, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = TranslationUtils.translate("local_network_transmit_btn", isEnglish),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}
