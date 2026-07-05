package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.YemeniCard
import com.example.ui.screens.CardCryptoUtils
import com.example.ui.screens.TranslationUtils
import com.example.ui.theme.YemeniRedPrimary
import com.example.ui.theme.YemeniSandGold
import com.example.ui.theme.YemeniTealSecure

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecureQrGeneratorDialog(
    card: YemeniCard,
    onDismiss: () -> Unit,
    isEnglish: Boolean = false,
    onShareLogged: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    // 1. Selector for Payload Schema format
    // Options: 0 = Secure AES (Standard YEMID://), 1 = Plain JSON, 2 = Official Web Query
    var selectedSchema by remember { mutableIntStateOf(0) }

    // 2. Selectable fields for tailoring payload density
    var includeBasic by remember { mutableStateOf(true) } // Name & National Number (Always included)
    var includeBio by remember { mutableStateOf(true) }   // Mother, Gender, Marital Status
    var includeSocio by remember { mutableStateOf(true) } // Profession, Address
    var includeDates by remember { mutableStateOf(true) } // Issue, Expiry Date & Place
    var includeSignature by remember { mutableStateOf(true) } // Cryptographic hand signature data

    // 3. Stylistic custom properties for QR code rendering
    var selectedColorIndex by remember { mutableIntStateOf(0) }
    val colorOptions = listOf(
        Pair(Color(0xFF0F172A), if (isEnglish) "Obsidian" else "كحلي داكن"),
        Pair(YemeniTealSecure, if (isEnglish) "Teal Secure" else "أخضر أمني"),
        Pair(Color(0xFF16A34A), if (isEnglish) "Palm Oasis" else "أخضر زراعي"),
        Pair(Color(0xFFD97706), if (isEnglish) "Desert Gold" else "ذهبي رملي"),
        Pair(YemeniRedPrimary, if (isEnglish) "Crimson Flag" else "أحمر وطني")
    )
    val qrColor = colorOptions[selectedColorIndex].first

    var selectedLogoType by remember { mutableStateOf<String?>("shield") } // "shield", "verified", "lock", null
    var useRoundedDots by remember { mutableStateOf(true) }

    // Recompute customized content payload dynamically based on selections
    val currentPayload = remember(
        card, selectedSchema, includeBasic, includeBio, includeSocio, includeDates, includeSignature
    ) {
        when (selectedSchema) {
            1 -> {
                // Customized JSON string matching active selections
                val elements = mutableMapOf<String, String>()
                elements["nn"] = card.nationalNumber
                elements["fn"] = card.fullName
                if (includeBio) {
                    elements["mn"] = card.motherName
                    elements["gd"] = card.gender
                    elements["ms"] = card.maritalStatus
                }
                if (includeSocio) {
                    elements["pf"] = card.profession
                    elements["ad"] = card.address
                }
                if (includeDates) {
                    elements["id"] = card.issueDate
                    elements["ed"] = card.expiryDate
                    elements["ip"] = card.issuePlace
                    elements["cs"] = card.cardSerial
                }
                if (includeSignature && !card.signatureData.isNullOrBlank()) {
                    elements["sg"] = card.signatureData
                }
                elements["bt"] = card.bloodType

                "{" + elements.map { "\"${it.key}\":\"${it.value}\"" }.joinToString(",") + "}"
            }
            2 -> {
                // Official looking centralized verification gateway query address
                val mockOrigin = "https://yemen-moi-verify.gov.ye/audit"
                val rawToken = CardCryptoUtils.encryptCard(card)
                val base64Safepackage = rawToken.substringAfter("YEMID://")
                "$mockOrigin?token=$base64Safepackage&sec=h"
            }
            else -> {
                // Standard secure decentral AES encryption (fully retrocompatible with Scanner tab)
                if (includeBio && includeSocio && includeDates && includeSignature) {
                    CardCryptoUtils.encryptCard(card)
                } else {
                    // Custom selective AES envelope
                    val rawDataSegments = mutableListOf<String>()
                    rawDataSegments.add("nn:${card.nationalNumber}")
                    rawDataSegments.add("fn:${card.fullName}")
                    if (includeBio) {
                        rawDataSegments.add("mn:${card.motherName}")
                        rawDataSegments.add("gd:${card.gender}")
                        rawDataSegments.add("ms:${card.maritalStatus}")
                    }
                    rawDataSegments.add("bt:${card.bloodType}")
                    if (includeSocio) {
                        rawDataSegments.add("pf:${card.profession}")
                        rawDataSegments.add("ad:${card.address}")
                    }
                    if (includeDates) {
                        rawDataSegments.add("id:${card.issueDate}")
                        rawDataSegments.add("ed:${card.expiryDate}")
                        rawDataSegments.add("ip:${card.issuePlace}")
                        rawDataSegments.add("cs:${card.cardSerial}")
                    }
                    if (includeSignature && !card.signatureData.isNullOrBlank()) {
                        rawDataSegments.add("sg:${card.signatureData}")
                    }
                    
                    // Compute federal HMAC signature of selected details and append under 'ds' namespace
                    val plainTextToSign = rawDataSegments.joinToString("|")
                    val hmacSig = CardCryptoUtils.computeHmac(plainTextToSign)
                    rawDataSegments.add("ds:$hmacSig")
                    
                    try {
                        val keySpec = javax.crypto.spec.SecretKeySpec("YemenMOISecurKey".toByteArray(Charsets.UTF_8), "AES")
                        val cipher = javax.crypto.Cipher.getInstance("AES")
                        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, keySpec)
                        val encBytes = cipher.doFinal(rawDataSegments.joinToString("|").toByteArray(Charsets.UTF_8))
                        val b64 = android.util.Base64.encodeToString(encBytes, android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING)
                        "YEMID://$b64"
                    } catch (e: Exception) {
                        "YEMID_ERR_ENCRYPT"
                    }
                }
            }
        }
    }

    val payloadBytes = currentPayload.toByteArray(Charsets.UTF_8).size

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(YemeniTealSecure.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = YemeniTealSecure,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = if (isEnglish) "QR Security Generator" else "توليد وتخصيص رمز ومسح QR الأمني",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = YemeniTealSecure
                    )
                    Text(
                        text = if (isEnglish) "Tailor verification payload and styling" else "تخصيص البيانات الفنية والمظهر الخارجي للتوقيع",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Interactive real-time generated QR matrix preview block
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                        .border(1.dp, Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(180.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .border(1.dp, Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            QrCodeRenderer(
                                content = currentPayload,
                                modifier = Modifier.fillMaxSize(),
                                qrColor = qrColor,
                                drawRounded = useRoundedDots,
                                logoType = selectedLogoType
                            )
                        }

                        // Real-time payload size and security level indicator
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Badge(
                                containerColor = if (selectedSchema == 0) YemeniTealSecure else YemeniSandGold,
                                contentColor = Color.White
                            ) {
                                Text(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                    text = when (selectedSchema) {
                                        1 -> if (isEnglish) "Plaintext JSON" else "بيانات JSON مكشوفة"
                                        2 -> if (isEnglish) "Web Query URI" else "رابط استعلام حكومي"
                                        else -> if (isEnglish) "AES 128 Cipher" else "تشفير AES عسكري أمن"
                                    },
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = if (isEnglish) "$payloadBytes Bytes" else "$payloadBytes بايت",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Standard / Custom Mode selection
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isEnglish) "1. Select Payload Format Schema" else "١. اختر نمط وهيكل التوقيع الرقمي المقروء",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            Triple(0, "عسكري AES", "Secure Cipher"),
                            Triple(1, "صيغة JSON", "JSON Raw"),
                            Triple(2, "رابط ويب", "Web Link")
                        ).forEach { (schemaIdx, arLabel, enLabel) ->
                            val isSel = selectedSchema == schemaIdx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) YemeniTealSecure else Color(0xFFF1F5F9))
                                    .clickable { selectedSchema = schemaIdx }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isEnglish) enLabel else arLabel,
                                    color = if (isSel) Color.White else Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                // If AES/JSON selected, allow tailoring fields directly
                if (selectedSchema != 2) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isEnglish) "2. Tailor Identity Data Density" else "٢. تخصيص حزم البيانات المضمنة داخل الرمز",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                // Full Name / National ID (Mandatory)
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isEnglish) "Core ID & Number [Mandatory]" else "الرقم الوطني والاسم الأساسي [إجباري]",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    Checkbox(checked = true, onCheckedChange = null, enabled = false)
                                }

                                Divider(color = Color.LightGray.copy(alpha = 0.3f))

                                // Biography Toggle
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { includeBio = !includeBio }
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isEnglish) "Include Bio (Mother, Gender etc.)" else "تضمين تفاصيل الأحوال المدنية (اسم الأم والجنس)",
                                        fontSize = 10.sp,
                                        color = if (includeBio) Color.Black else Color.Gray
                                    )
                                    Checkbox(
                                        checked = includeBio,
                                        onCheckedChange = { includeBio = it },
                                        colors = CheckboxDefaults.colors(checkedColor = YemeniTealSecure)
                                    )
                                }

                                Divider(color = Color.LightGray.copy(alpha = 0.3f))

                                // Socio-professional Toggle
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { includeSocio = !includeSocio }
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isEnglish) "Include Profession & Residence" else "تضمين والوظيفة الحالية وعنوان السكن",
                                        fontSize = 10.sp,
                                        color = if (includeSocio) Color.Black else Color.Gray
                                    )
                                    Checkbox(
                                        checked = includeSocio,
                                        onCheckedChange = { includeSocio = it },
                                        colors = CheckboxDefaults.colors(checkedColor = YemeniTealSecure)
                                    )
                                }

                                Divider(color = Color.LightGray.copy(alpha = 0.3f))

                                // Dates Toggle
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { includeDates = !includeDates }
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isEnglish) "Include Technical Issue/Expiry" else "تضمين تواريخ الإصدار وتفاصيل انتهاء الصلاحية",
                                        fontSize = 10.sp,
                                        color = if (includeDates) Color.Black else Color.Gray
                                    )
                                    Checkbox(
                                        checked = includeDates,
                                        onCheckedChange = { includeDates = it },
                                        colors = CheckboxDefaults.colors(checkedColor = YemeniTealSecure)
                                    )
                                }

                                Divider(color = Color.LightGray.copy(alpha = 0.3f))

                                // Signature Toggle
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { includeSignature = !includeSignature }
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isEnglish) "Include Handwritten Sign-Token" else "تضمين تشفير البصمة الحيوية لتوقيع اليد",
                                        fontSize = 10.sp,
                                        color = if (includeSignature) Color.Black else Color.Gray
                                    )
                                    Checkbox(
                                        checked = includeSignature,
                                        onCheckedChange = { includeSignature = it },
                                        colors = CheckboxDefaults.colors(checkedColor = YemeniTealSecure),
                                        enabled = !card.signatureData.isNullOrBlank()
                                    )
                                }
                            }
                        }
                    }
                }

                // Color themes configuration
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isEnglish) "3. Configure Color Palette" else "٣. اختر سمة المظهر واللون الخارجي للرمز",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            colorOptions.forEachIndexed { idx, (color, name) ->
                                val isSel = selectedColorIndex == idx
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .clickable { selectedColorIndex = idx }
                                        .border(
                                            width = if (isSel) 2.5.dp else 0.dp,
                                            color = if (isSel) YemeniSandGold else Color.Transparent,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSel) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                        
                        Text(
                            text = colorOptions[selectedColorIndex].second,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = qrColor
                        )
                    }
                }

                // Center logo overlay selectors
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isEnglish) "4. Center Secure Security Emblem" else "٤. حدد شعار علامة التحقق المركزي المدمج",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            Triple(null, "بدون شعار", "No Logo"),
                            Triple("shield", "درع حماية", "Shield"),
                            Triple("verified", "مصحح", "Verified"),
                            Triple("lock", "تشفير قفل", "Padlock")
                        ).forEach { (logo, arLabel, enLabel) ->
                            val isSel = selectedLogoType == logo
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) YemeniTealSecure.copy(alpha = 0.15f) else Color(0xFFF1F5F9))
                                    .border(
                                        width = if (isSel) 1.5.dp else 0.dp,
                                        color = if (isSel) YemeniTealSecure else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedLogoType = logo }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isEnglish) enLabel else arLabel,
                                    color = if (isSel) YemeniTealSecure else Color.DarkGray,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                // Rounded module dots switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF8FAFC))
                        .clickable { useRoundedDots = !useRoundedDots }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RoundedCorner,
                            contentDescription = null,
                            tint = YemeniTealSecure,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isEnglish) "Modern Smooth Micro-Dots" else "التصميم العصري المسطح (النقاط التقنية الدائرية)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                    Switch(
                        checked = useRoundedDots,
                        onCheckedChange = { useRoundedDots = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = YemeniTealSecure),
                        modifier = Modifier.scaleScaleAndAlign()
                    )
                }

                // Security validation advice box
                Card(
                    colors = CardDefaults.cardColors(containerColor = YemeniTealSecure.copy(alpha = 0.04f)),
                    border = BorderStroke(1.dp, YemeniTealSecure.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = YemeniTealSecure,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isEnglish) {
                                "Secure decentralized cryptography protects these codes. Authorized tablets or instances scanning this code can immediately match parameters with zero web lookup required."
                            } else {
                                "تفويض أمني كامل: الرموز معززة ببيانات مشفرة لامركزية بالكامل، تتيح فحص الوثيقة والتحقق من التوقيع بشكل فوري غير متصل بالشبكة تماماً."
                            },
                            fontSize = 9.sp,
                            color = YemeniTealSecure,
                            lineHeight = 13.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Share action
                OutlinedButton(
                    onClick = {
                        val shareText = if (isEnglish) {
                            "Yemeni Secure Digital ID Auth Token:\n\n" +
                            "Holder: ${card.fullName}\n" +
                            "ID Number: ${card.nationalNumber}\n" +
                            "Data Density: $payloadBytes Bytes\n" +
                            "Cipher Format: ${if (selectedSchema == 1) "JSON" else if (selectedSchema == 2) "Official Web Query" else "AES Secure Token"}\n\n" +
                            "Token Data:\n$currentPayload"
                        } else {
                            "مستند وبوابة التحقق من الهوية الرقمية اليمنية الآلية:\n\n" +
                            "حامل الهوية: ${card.fullName}\n" +
                            "الرقم الوطني الفدرالي: ${card.nationalNumber}\n" +
                            "حجم طقم البيانات: $payloadBytes بايت\n" +
                            "بنية النمط: ${if (selectedSchema == 1) "JSON" else if (selectedSchema == 2) "بوابة التحقق" else "AES طابع رقمي"}\n\n" +
                            "التوقيع المشفر للتسجيل المعتمد:\n$currentPayload"
                        }

                        val sendIntent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_SUBJECT, "توقيع تحقق الهوية الرقمية - ${card.fullName}")
                            putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                        }
                        
                        try {
                            context.startActivity(android.content.Intent.createChooser(sendIntent, "مشاركة الرمز الأمني الرقمي عبر..."))
                            onShareLogged()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    },
                    border = BorderStroke(1.dp, YemeniTealSecure),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniTealSecure),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).testTag("generator_share_btn")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isEnglish) "Share Pass" else "مشاركة الباقة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Copy token action
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(currentPayload))
                        android.widget.Toast.makeText(
                            context,
                            if (isEnglish) "Custom secure token copied!" else "تم نسخ التوقيع الرقمي المخصص للحافظة!",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).testTag("generator_copy_btn")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isEnglish) "Copy Token" else "نسخ التوقيع", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("generator_close_btn")
            ) {
                Text(
                    text = if (isEnglish) "Cancel" else "إلغاء",
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun Modifier.scaleScaleAndAlign(): Modifier {
    // Custom modifier utility to adjust switch size delicately if needed
    return this
}
