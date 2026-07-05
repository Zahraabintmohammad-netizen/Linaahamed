package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.YemeniCard
import com.example.data.SecondaryDocument
import com.example.ui.YemeniCardViewModel
import com.example.ui.screens.TranslationUtils
import com.example.ui.theme.YemeniRedPrimary
import com.example.ui.theme.YemeniSandGold
import com.example.ui.theme.YemeniTealSecure

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspectCardDialog(
    card: YemeniCard,
    viewModel: YemeniCardViewModel,
    isEnglish: Boolean,
    onDismiss: () -> Unit,
    onShare: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides (if (isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl)) {
        val docs by viewModel.currentCardSecondaryDocuments.collectAsState()
        var showAddDocDialog by remember { mutableStateOf(false) }
        var revealedDocs by remember { mutableStateOf<Set<Long>>(emptySet()) }

    LaunchedEffect(card) {
        viewModel.selectCard(card)
    }

    if (showAddDocDialog) {
        val defaultName = card.fullName
        AddSecondaryDocumentDialog(
            isEnglish = isEnglish,
            defaultHolderName = defaultName,
            onDismiss = { showAddDocDialog = false },
            onSave = { docType, docTitle, docNumber, hName, iDate, eDate, auth, secSerial, notes ->
                viewModel.addSecondaryDocument(
                    parentNationalNumber = card.nationalNumber,
                    documentType = docType,
                    documentTitle = docTitle,
                    documentNumber = docNumber,
                    holderName = hName,
                    issueDate = iDate,
                    expiryDate = eDate,
                    issuingAuthority = auth,
                    securitySerial = secSerial,
                    extraNotes = notes
                )
                showAddDocDialog = false
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(YemeniTealSecure.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = null,
                        tint = YemeniTealSecure,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = if (isEnglish) "Inspect ID Document" else "تفحص وثيقة الهوية الشخصية",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = YemeniTealSecure
                    )
                    Text(
                        text = "الرقم الوطني: ${card.nationalNumber}",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .testTag("inspect_details_scroller"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Official Stamp and Profile overview
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = YemeniTealSecure.copy(alpha = 0.04f)),
                        border = BorderStroke(1.dp, YemeniTealSecure.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Hologram style status badge
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .border(2.dp, YemeniSandGold, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = YemeniTealSecure,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = card.fullName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF16A34A))
                                    )
                                    Text(
                                        text = if (isEnglish) "ACTIVE SECURED CHIP" else "رقاقة هوية مغلقة نشطة",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = Color(0xFF15803D)
                                    )
                                }
                            }
                        }
                    }
                }

                // Personal section
                item {
                    SectionHeader(
                        titleAr = "معلومات الأحوال المدنية الشخصية",
                        titleEn = "Civil Registry Details",
                        icon = Icons.Default.Person,
                        isEnglish = isEnglish
                    )
                }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InspectGridCell(
                            labelAr = "الاسم الكامل للمواطن",
                            labelEn = "Full Name",
                            value = card.fullName,
                            isEnglish = isEnglish,
                            icon = Icons.Default.Person,
                            modifier = Modifier.fillMaxWidth()
                        )
                        InspectGridCell(
                            labelAr = "اسم الأم الكافي",
                            labelEn = "Mother's Name",
                            value = card.motherName,
                            isEnglish = isEnglish,
                            icon = Icons.Default.FamilyRestroom,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InspectGridCell(
                                labelAr = "الجنس",
                                labelEn = "Gender",
                                value = TranslationUtils.translateGender(card.gender, isEnglish),
                                isEnglish = isEnglish,
                                icon = Icons.Default.People,
                                modifier = Modifier.weight(1f)
                            )
                            InspectGridCell(
                                labelAr = "فصيلة الدم",
                                labelEn = "Blood Type",
                                value = card.bloodType,
                                isEnglish = isEnglish,
                                highlightValue = true,
                                icon = Icons.Default.Bloodtype,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InspectGridCell(
                                labelAr = "الحالة الاجتماعية",
                                labelEn = "Marital Status",
                                value = TranslationUtils.translateMaritalStatus(card.maritalStatus, isEnglish),
                                isEnglish = isEnglish,
                                icon = Icons.Default.Favorite,
                                modifier = Modifier.weight(1f)
                            )
                            
                            val hasDisability = card.disabilityType.isNotBlank() && card.disabilityType != "بلا" && card.disabilityType != "None"
                            if (hasDisability) {
                                val translatedDisability = if (isEnglish) {
                                    when (card.disabilityType) {
                                        "بصرية" -> "Visual"
                                        "حركية" -> "Physical"
                                        "سمعية" -> "Hearing"
                                        "نطق" -> "Speech"
                                        "ذهنية" -> "Intellectual"
                                        else -> card.disabilityType
                                    }
                                } else card.disabilityType
                                InspectGridCell(
                                    labelAr = "نوع الإعاقة",
                                    labelEn = "Disability Type",
                                    value = translatedDisability,
                                    isEnglish = isEnglish,
                                    icon = Icons.Default.Accessibility,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                InspectGridCell(
                                    labelAr = "البصمة والتحقق",
                                    labelEn = "Biometric Check",
                                    value = if (isEnglish) "Verified Smart Chip" else "بصمة معتمدة ومؤمنة",
                                    isEnglish = isEnglish,
                                    icon = Icons.Default.Fingerprint,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        InspectGridCell(
                            labelAr = "تاريخ ومكان الميلاد",
                            labelEn = "DOB & Birthplace",
                            value = "${card.dateOfBirth} (${if (isEnglish) {
                                if (card.uzlahOfBirth.isNotBlank()) "${TranslationUtils.getEnglishGovernorate(card.placeOfBirth)} / ${TranslationUtils.getEnglishUzlah(card.uzlahOfBirth)}" else TranslationUtils.getEnglishGovernorate(card.placeOfBirth)
                            } else {
                                if (card.uzlahOfBirth.isNotBlank()) "${card.placeOfBirth} - ${card.uzlahOfBirth}" else card.placeOfBirth
                            }})",
                            isEnglish = isEnglish,
                            icon = Icons.Default.CalendarToday,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Workplace residents
                item {
                    SectionHeader(
                        titleAr = "بيانات المهنة والسكن",
                        titleEn = "Professional & Resident Information",
                        icon = Icons.Default.Work,
                        isEnglish = isEnglish
                    )
                }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InspectGridCell(
                                labelAr = "المهنة والوظيفة الحالية",
                                labelEn = "Profession",
                                value = card.profession,
                                isEnglish = isEnglish,
                                icon = Icons.Default.Work,
                                modifier = Modifier.weight(1f)
                            )
                            InspectGridCell(
                                labelAr = "مكان السكن الفعلي",
                                labelEn = "Current Address",
                                value = card.address,
                                isEnglish = isEnglish,
                                icon = Icons.Default.Home,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Issuer section
                item {
                    SectionHeader(
                        titleAr = "مكان وتاريخ إصدار الوثيقة الرقمية",
                        titleEn = "Document Technical Issuance",
                        icon = Icons.Default.CalendarMonth,
                        isEnglish = isEnglish
                    )
                }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InspectGridCell(
                                labelAr = "تاريخ التحرير والتعميد",
                                labelEn = "Issue Date",
                                value = card.issueDate,
                                isEnglish = isEnglish,
                                icon = Icons.Default.Event,
                                modifier = Modifier.weight(1f)
                            )
                            InspectGridCell(
                                labelAr = "الانتهاء القانوني",
                                labelEn = "Expiry Date",
                                value = card.expiryDate,
                                isEnglish = isEnglish,
                                icon = Icons.Default.Event,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InspectGridCell(
                                labelAr = "مركز مصلحة الهجرة والأحوال",
                                labelEn = "Issue Place Authority",
                                value = card.issuePlace,
                                isEnglish = isEnglish,
                                icon = Icons.Default.AssuredWorkload,
                                modifier = Modifier.weight(1f)
                            )
                            InspectGridCell(
                                labelAr = "المسلسل الفني للبطاقة",
                                labelEn = "Technical Serial No.",
                                value = card.cardSerial,
                                isEnglish = isEnglish,
                                isMonospace = true,
                                icon = Icons.Default.ConfirmationNumber,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Digital validation bio area
                item {
                    SectionHeader(
                        titleAr = "البصمة الحيوية وعلامة التوقيع المشفر",
                        titleEn = "Handwritten Signature Token",
                        icon = Icons.Default.Fingerprint,
                        isEnglish = isEnglish
                    )
                }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            CardSignatureView(
                                signatureData = card.signatureData,
                                lineColor = YemeniTealSecure,
                                modifier = Modifier
                                    .fillMaxWidth(0.8f)
                                    .fillMaxHeight()
                            )
                        }

                        Text(
                            text = if (card.signatureData.isNullOrBlank()) {
                                if (isEnglish) "No electronic signature recorded" else "لم يتم تزويد توقيع إلكتروني حيوي"
                            } else {
                                if (isEnglish) "Digital cryptographic signature verified" else "تم التحقق من تطابق التوقيع الرقمي المؤمن للبطاقة الذكية"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (card.signatureData.isNullOrBlank()) YemeniRedPrimary else YemeniTealSecure,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // SECONDARY DOCUMENTS SYSTEM INTEGRATION
                item {
                    SectionHeader(
                        titleAr = "المستندات الرقمية الثانوية المشفرة",
                        titleEn = "Encrypted Secondary Documents",
                        icon = Icons.Default.FolderZip,
                        isEnglish = isEnglish
                    )
                }

                // Add document action button
                item {
                    OutlinedButton(
                        onClick = { showAddDocDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniTealSecure),
                        border = BorderStroke(1.dp, YemeniTealSecure.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("add_secondary_doc_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEnglish) "Add Secure Secondary Document" else "إضافة مستند ثانوي مشفر جديد",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (docs.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isEnglish) {
                                        "No encrypted secondary documents added locally."
                                    } else {
                                        "لا توجد مستندات ثانوية مرتبطة مسجلة محلياً في الرقاقة المشفرة."
                                    },
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(docs.size) { index ->
                        val doc = docs[index]
                        val isRevealed = revealedDocs.contains(doc.id)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isRevealed) YemeniTealSecure.copy(alpha = 0.03f) else Color(0xFFF8FAFC)
                            ),
                            border = BorderStroke(1.dp, if (isRevealed) YemeniTealSecure.copy(alpha = 0.2f) else Color.LightGray.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (isRevealed) Icons.Default.LockOpen else Icons.Default.Lock,
                                            tint = if (isRevealed) YemeniTealSecure else Color.Gray,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isRevealed) doc.getDecryptedTitle() else "AES: " + doc.encryptedDocumentTitle.take(14) + "...",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color.Black
                                        )
                                    }
                                    
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Delete button
                                        IconButton(
                                            onClick = { viewModel.deleteSecondaryDocument(doc) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                tint = YemeniRedPrimary,
                                                contentDescription = "Delete document",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        
                                        // Toggle Reveal Button
                                        IconButton(
                                            onClick = {
                                                revealedDocs = if (isRevealed) {
                                                    revealedDocs - doc.id
                                                } else {
                                                    revealedDocs + doc.id
                                                }
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                tint = YemeniTealSecure,
                                                contentDescription = "Reveal Decrypted",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                // Fields summary
                                if (isRevealed) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        InspectInfoRow(
                                            labelAr = "نوع المستند الفني",
                                            labelEn = "Doc Type",
                                            value = doc.getDecryptedType(),
                                            isEnglish = isEnglish
                                        )
                                        InspectInfoRow(
                                            labelAr = "الرقم السري / المكتوب",
                                            labelEn = "Doc Number",
                                            value = doc.getDecryptedNumber(),
                                            isEnglish = isEnglish,
                                            isMonospace = true
                                        )
                                        InspectInfoRow(
                                            labelAr = "الاسم المسجل للمستند",
                                            labelEn = "Holder Name",
                                            value = doc.getDecryptedHolderName(),
                                            isEnglish = isEnglish
                                        )
                                        InspectInfoRow(
                                            labelAr = "جهة الإصدار والتعميد",
                                            labelEn = "Authority",
                                            value = doc.getDecryptedIssuingAuthority(),
                                            isEnglish = isEnglish
                                        )
                                        InspectInfoRow(
                                            labelAr = "تاريخ السريان والانتهاء",
                                            labelEn = "Issue / Exp Date",
                                            value = "${doc.getDecryptedIssueDate()} / ${doc.getDecryptedExpiryDate()}",
                                            isEnglish = isEnglish
                                        )
                                        val serial = doc.getDecryptedSecuritySerial()
                                        if (serial.isNotEmpty()) {
                                            InspectInfoRow(
                                                labelAr = "مسلسل الأمان الداخلي",
                                                labelEn = "Security Serial",
                                                value = serial,
                                                isEnglish = isEnglish,
                                                isMonospace = true
                                            )
                                        }
                                        val notesVal = doc.getDecryptedExtraNotes()
                                        if (!notesVal.isNullOrBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(Color.White, RoundedCornerShape(4.dp))
                                                    .border(0.5.dp, Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                                    .padding(6.dp)
                                            ) {
                                                Text(
                                                    text = notesVal,
                                                    fontSize = 11.sp,
                                                    color = Color.DarkGray
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = if (isEnglish) "Cipher text encrypted using offline AES-128" else "نص معقد مشفر باستخدام خوارزمية AES التابعة لوزارة الداخلية",
                                            fontSize = 9.sp,
                                            color = Color.Gray
                                        )
                                        Text(
                                            text = "Cipher: " + doc.encryptedDocumentNumber.take(30) + "...",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.sp,
                                            color = Color.LightGray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val context = LocalContext.current
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Share options
                    OutlinedButton(
                        onClick = onShare,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniTealSecure),
                        border = BorderStroke(1.dp, YemeniTealSecure),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("inspect_share_button"),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = TranslationUtils.translate("share_card", isEnglish),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Download PDF Option
                    OutlinedButton(
                        onClick = { CardPrintUtils.downloadPdf(context, card, isEnglish) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniTealSecure),
                        border = BorderStroke(1.dp, YemeniTealSecure),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.2f).testTag("inspect_download_pdf_button"),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isEnglish) "Download PDF" else "تحميل PDF",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Print options
                    OutlinedButton(
                        onClick = { CardPrintUtils.printCard(context, card, isEnglish) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniTealSecure),
                        border = BorderStroke(1.dp, YemeniTealSecure),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("inspect_print_button"),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isEnglish) "Print" else "طباعة",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Close/Done button
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("inspect_dismiss_button"),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isEnglish) "Done" else "إغلاق",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
    }
}

@Composable
fun SectionHeader(
    titleAr: String,
    titleEn: String,
    icon: ImageVector,
    isEnglish: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = YemeniSandGold, modifier = Modifier.size(16.dp))
        Text(
            text = if (isEnglish) titleEn else titleAr,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = YemeniTealSecure
        )
    }
}

@Composable
fun InspectInfoRow(
    labelAr: String,
    labelEn: String,
    value: String,
    isEnglish: Boolean,
    isMonospace: Boolean = false,
    highlightValue: Boolean = false
) {
    val layoutDirection = if (isEnglish) androidx.compose.ui.unit.LayoutDirection.Ltr else androidx.compose.ui.unit.LayoutDirection.Rtl
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides layoutDirection) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isEnglish) labelEn else labelAr,
                fontSize = 11.sp,
                color = Color.Gray
            )
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = if (isMonospace) FontFamily.Monospace else FontFamily.Default,
                color = if (highlightValue) YemeniTealSecure else Color.Black,
                textAlign = if (isEnglish) TextAlign.End else TextAlign.Start
            )
        }
    }
}

@Composable
fun InspectGridCell(
    labelAr: String,
    labelEn: String,
    value: String,
    isEnglish: Boolean,
    modifier: Modifier = Modifier,
    isMonospace: Boolean = false,
    highlightValue: Boolean = false,
    icon: ImageVector? = null
) {
    val layoutDirection = if (isEnglish) androidx.compose.ui.unit.LayoutDirection.Ltr else androidx.compose.ui.unit.LayoutDirection.Rtl
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides layoutDirection) {
        Card(
            modifier = modifier,
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = YemeniSandGold,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Text(
                        text = if (isEnglish) labelEn else labelAr,
                        fontSize = 9.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = value,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (isMonospace) FontFamily.Monospace else FontFamily.Default,
                    color = if (highlightValue) YemeniRedPrimary else Color.Black,
                    maxLines = 2,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSecondaryDocumentDialog(
    isEnglish: Boolean,
    defaultHolderName: String,
    onDismiss: () -> Unit,
    onSave: (
        docType: String,
        docTitle: String,
        docNumber: String,
        holderName: String,
        issueDate: String,
        expiryDate: String,
        authority: String,
        securitySerial: String,
        notes: String?
    ) -> Unit
) {
    var docType by remember { mutableStateOf(if (isEnglish) "Driver's License" else "رخصة قيادة") }
    var docTitle by remember { mutableStateOf("") }
    var docNumber by remember { mutableStateOf("") }
    var holderName by remember { mutableStateOf(defaultHolderName) }
    var issueDate by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var authority by remember { mutableStateOf("") }
    var securitySerial by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val docTypes = listOf(
        if (isEnglish) "Driver's License" else "رخصة قيادة",
        if (isEnglish) "Health Insurance Card" else "بطاقة تأمين صحي",
        if (isEnglish) "Passport/Travel doc" else "جواز سفر / وثيقة سفر ثانوية",
        if (isEnglish) "Military/Service Card" else "بطاقة عسكرية / وثيقة خدمة",
        if (isEnglish) "Other Secure Document" else "مستند آمن آخر"
    )
    var expandedTypeDropdown by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides (if (isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl)) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = if (isEnglish) "Add Encrypted Document" else "إضافة مستند مؤمن ومشفّر محلياً",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = YemeniTealSecure,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 350.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        // Dropdown for Type Selection
                        ExposedDropdownMenuBox(
                            expanded = expandedTypeDropdown,
                            onExpandedChange = { expandedTypeDropdown = !expandedTypeDropdown }
                        ) {
                            OutlinedTextField(
                                value = docType,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(if (isEnglish) "Document Type" else "نوع المستند") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTypeDropdown) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = YemeniTealSecure,
                                    focusedLabelColor = YemeniTealSecure
                                ),
                                textStyle = LocalTextStyle.current.copy(
                                    textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                                    textDirection = if (isEnglish) TextDirection.Ltr else TextDirection.Rtl
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = expandedTypeDropdown,
                                onDismissRequest = { expandedTypeDropdown = false }
                            ) {
                                docTypes.forEach { selectionOption ->
                                    DropdownMenuItem(
                                        text = { Text(selectionOption) },
                                        onClick = {
                                            docType = selectionOption
                                            expandedTypeDropdown = false
                                            if (docTitle.isEmpty()) {
                                                docTitle = selectionOption
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = docTitle,
                            onValueChange = { docTitle = it },
                            label = { Text(if (isEnglish) "Document Title" else "عنوان المستند (مثال: رخصتي الخاصة)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = YemeniTealSecure,
                                focusedLabelColor = YemeniTealSecure
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                                textDirection = if (isEnglish) TextDirection.Ltr else TextDirection.Rtl
                            )
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = docNumber,
                            onValueChange = { docNumber = it },
                            label = { Text(if (isEnglish) "Document Number" else "رقم المستند") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = YemeniTealSecure,
                                focusedLabelColor = YemeniTealSecure
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = TextAlign.Left,
                                textDirection = TextDirection.Ltr
                            )
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = holderName,
                            onValueChange = { holderName = it },
                            label = { Text(if (isEnglish) "Holder Full Name" else "اسم حامل المستند") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = YemeniTealSecure,
                                focusedLabelColor = YemeniTealSecure
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                                textDirection = if (isEnglish) TextDirection.Ltr else TextDirection.Rtl
                            )
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = authority,
                            onValueChange = { authority = it },
                            label = { Text(if (isEnglish) "Issuing Authority" else "جهة الإصدار") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = YemeniTealSecure,
                                focusedLabelColor = YemeniTealSecure
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                                textDirection = if (isEnglish) TextDirection.Ltr else TextDirection.Rtl
                            )
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = issueDate,
                                onValueChange = { issueDate = it },
                                label = { Text(if (isEnglish) "Issue Date" else "تاريخ الإصدار") },
                                placeholder = { Text("YYYY-MM-DD") },
                                modifier = Modifier.weight(1.0f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = YemeniTealSecure,
                                    focusedLabelColor = YemeniTealSecure
                                ),
                                textStyle = LocalTextStyle.current.copy(
                                    textAlign = TextAlign.Left,
                                    textDirection = TextDirection.Ltr
                                )
                            )
                            OutlinedTextField(
                                value = expiryDate,
                                onValueChange = { expiryDate = it },
                                label = { Text(if (isEnglish) "Expiry Date" else "تاريخ الانتهاء") },
                                placeholder = { Text("YYYY-MM-DD") },
                                modifier = Modifier.weight(1.0f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = YemeniTealSecure,
                                    focusedLabelColor = YemeniTealSecure
                                ),
                                textStyle = LocalTextStyle.current.copy(
                                    textAlign = TextAlign.Left,
                                    textDirection = TextDirection.Ltr
                                )
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = securitySerial,
                            onValueChange = { securitySerial = it },
                            label = { Text(if (isEnglish) "Security Access Serial" else "الرقم السري المكمل") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = YemeniTealSecure,
                                focusedLabelColor = YemeniTealSecure
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = TextAlign.Left,
                                textDirection = TextDirection.Ltr
                            )
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text(if (isEnglish) "Additional Notes" else "ملاحظات إضافية") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = YemeniTealSecure,
                                focusedLabelColor = YemeniTealSecure
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                                textDirection = if (isEnglish) TextDirection.Ltr else TextDirection.Rtl
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (docTitle.isNotBlank() && docNumber.isNotBlank()) {
                            onSave(
                                docType,
                                docTitle,
                                docNumber,
                                holderName,
                                issueDate,
                                expiryDate,
                                authority,
                                securitySerial,
                                notes.ifBlank { null }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                    shape = RoundedCornerShape(10.dp),
                    enabled = docTitle.isNotBlank() && docNumber.isNotBlank()
                ) {
                    Text(if (isEnglish) "Encrypt & Save" else "تشفير وحفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(if (isEnglish) "Cancel" else "إلغاء", color = Color.Gray)
                }
            }
        )
    }
}
