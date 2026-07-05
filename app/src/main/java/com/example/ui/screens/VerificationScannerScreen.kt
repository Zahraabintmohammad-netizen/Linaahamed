package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.YemeniCard
import com.example.ui.YemeniCardViewModel
import com.example.ui.components.YemeniIdCardLayout
import com.example.ui.theme.YemeniGoldLight
import com.example.ui.theme.YemeniRedPrimary
import com.example.ui.theme.YemeniSandGold
import com.example.ui.theme.YemeniTealSecure
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationScannerScreen(
    cardId: Int,
    viewModel: YemeniCardViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish by viewModel.isEnglish.collectAsStateWithLifecycle()
    val cardTheme by viewModel.cardTheme.collectAsStateWithLifecycle()
    val allCards by viewModel.cards.collectAsStateWithLifecycle()
    
    var activeCard by remember { mutableStateOf<YemeniCard?>(null) }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Microchip sweep, 1 = Encrypted QR Token verification
    
    // QR Cipher verification states
    var tokenInput by remember { mutableStateOf("") }
    var verifiedQrCard by remember { mutableStateOf<YemeniCard?>(null) }
    var decryptionError by remember { mutableStateOf<String?>(null) }
    var showScanAnimation by remember { mutableStateOf(false) }

    // Fetch active card on launch
    LaunchedEffect(cardId) {
        val fetched = viewModel.getCardById(cardId)
        activeCard = fetched
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = if (isEnglish) "ID Audit & Security Sweep" else "فحص ومطابقة الهوية الرقمية", 
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Color.White,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black.copy(alpha = 0.4f),
                                offset = androidx.compose.ui.geometry.Offset(1.5f, 1.5f),
                                blurRadius = 3f
                            )
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("scanner_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "عودة",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = YemeniTealSecure,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        CompositionLocalProvider(LocalLayoutDirection provides (if (isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl)) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
        ) {
            // M3 TabRow to switch between hardware chip reader and secure QR token decoder
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = YemeniTealSecure,
                contentColor = Color.White,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = YemeniSandGold
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { 
                        Text(
                            text = if (isEnglish) "Hardware Chip Reader" else "فحص الرقاقة الذكيّة", 
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ) 
                    },
                    icon = { Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { 
                        Text(
                            text = if (isEnglish) "QR Cipher Scan" else "فك الرمز المشفّر QR", 
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ) 
                    },
                    icon = { Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            when (selectedTab) {
                0 -> {
                    // Pre-loaded chip scan mode
                    when (val card = activeCard) {
                        null -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = YemeniTealSecure)
                            }
                        }
                        else -> {
                            ScannerSimulationLayout(
                                card = card,
                                isQrMode = false,
                                isEnglish = isEnglish,
                                cardTheme = cardTheme,
                                onClose = onNavigateBack,
                                onVerified = {
                                    viewModel.logAction(
                                        cardId = card.id,
                                        cardName = card.fullName,
                                        nationalNumber = card.nationalNumber,
                                        actionType = "CHIP_SCAN",
                                        descriptionAr = "قراءة ومطابقة شريحة وثيقة الهوية بنجاح فدرالياً",
                                        descriptionEn = "Successfully parsed and matched ID document smart microchip",
                                        status = "SUCCESS"
                                    )
                                }
                            )
                        }
                    }
                }
                1 -> {
                    // QR Cipher code scanning/pasting decoder mode
                    val focusManager = LocalFocusManager.current
                    val scrollState = rememberScrollState()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!showScanAnimation) {
                            Text(
                                text = if (isEnglish) "Audit Decentralized QR Tokens" else "مطابقة التوقيع الرقمي والرموز المشفرة",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = YemeniTealSecure,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Right
                            )

                            Text(
                                text = if (isEnglish) {
                                    "Paste an encrypted card token generated from another instance of the application to verify its authentic signature against the Civil Registry standard keys."
                                } else {
                                    "الصق رمز الهوية المشفر (الرمز يبدأ بـ YEMID://) الذي تم توليده من جهاز أو تطبيق آخر، وسيقوم المحرك بفك تشفير البيانات ومطابقتها مباشرة للتأكد من الموثوقية."
                                },
                                fontSize = 12.sp,
                                color = Color.Gray,
                                lineHeight = 18.sp,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Quick Selector simulated QR scan shortcuts from the local DB!
                            if (allCards.isNotEmpty()) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F3F3)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (isEnglish) "Simulate QR Scan (Instant Quick Fill)" else "محاكاة قراءة ولقطة كاميرا سريعة (توليد داخلي):",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.DarkGray
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            allCards.take(3).forEach { shortcutCard ->
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                                    border = BorderStroke(1.dp, YemeniSandGold.copy(alpha = 0.5f)),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable {
                                                            tokenInput = CardCryptoUtils.encryptCard(shortcutCard)
                                                            decryptionError = null
                                                            
                                                            // Auto decrypt immediately
                                                            val decrypted = CardCryptoUtils.decryptCard(tokenInput)
                                                            if (decrypted != null) {
                                                                verifiedQrCard = decrypted
                                                                showScanAnimation = true
                                                                viewModel.logAction(
                                                                    cardId = shortcutCard.id,
                                                                    cardName = shortcutCard.fullName,
                                                                    nationalNumber = shortcutCard.nationalNumber,
                                                                    actionType = "QR_DECRYPT",
                                                                    descriptionAr = "محاكاة لقطة الكاميرا السريعة: رمز QR مفكك بنجاح للهوية",
                                                                    descriptionEn = "Simulated camera quick QR capture: decrypted identity successfully",
                                                                    status = "SUCCESS"
                                                                )
                                                            } else {
                                                                decryptionError = "خطأ في فك تشفير البيانات"
                                                                viewModel.logAction(
                                                                    cardId = shortcutCard.id,
                                                                    cardName = shortcutCard.fullName,
                                                                    nationalNumber = shortcutCard.nationalNumber,
                                                                    actionType = "QR_DECRYPT",
                                                                    descriptionAr = "فشل فك تشفير البيانات للرمز السريع المنقح",
                                                                    descriptionEn = "Failed local decryption of fast selection QR code",
                                                                    status = "FAILED"
                                                                )
                                                            }
                                                        }
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(8.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Icon(Icons.Default.QrCode2, contentDescription = null, tint = YemeniTealSecure, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = shortcutCard.fullName.substringBefore(" "),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Raw Cipher input field
                            OutlinedTextField(
                                value = tokenInput,
                                onValueChange = { 
                                    tokenInput = it
                                    decryptionError = null
                                },
                                label = { Text(if (isEnglish) "ID Cipher String (YEMID://)" else "صندوق الرمز المشفر للتوقيع") },
                                placeholder = { Text("YEMID://...") },
                                leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = null, tint = YemeniTealSecure) },
                                modifier = Modifier.fillMaxWidth().testTag("token_input_field"),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                textStyle = LocalTextStyle.current.copy(
                                    textAlign = TextAlign.Left,
                                    textDirection = TextDirection.Ltr
                                )
                            )

                            // Error prompt
                            if (decryptionError != null) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                    border = BorderStroke(1.dp, YemeniRedPrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Error, contentDescription = null, tint = YemeniRedPrimary)
                                        Text(
                                            text = decryptionError!!,
                                            color = Color(0xFFC62828),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Trigger analysis action
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    val decoded = CardCryptoUtils.decryptCard(tokenInput)
                                    if (decoded != null) {
                                        verifiedQrCard = decoded
                                        decryptionError = null
                                        showScanAnimation = true
                                        viewModel.logAction(
                                            cardId = decoded.id,
                                            cardName = decoded.fullName,
                                            nationalNumber = decoded.nationalNumber,
                                            actionType = "QR_DECRYPT",
                                            descriptionAr = "مطابقة رمز هوية مشفر وفك بياناته بنجاح بالتوقيع الصالح",
                                            descriptionEn = "Successfully decrypted and validated secure QR ID token",
                                            status = "SUCCESS"
                                        )
                                    } else {
                                        verifiedQrCard = null
                                        decryptionError = if (isEnglish) {
                                            "Invalid cryptographic token signature. Cannot decrypt target identity record!"
                                        } else {
                                            "التوقيع الرقمي المشفّر غير صالح أو تم التلاعب به لمخالفة معايير وزارة الداخلية!"
                                        }
                                        viewModel.logAction(
                                            cardId = -1,
                                            cardName = "غير معروف / Unknown",
                                            nationalNumber = "غير صالح / Invalid",
                                            actionType = "QR_DECRYPT",
                                            descriptionAr = "محاولة تحقق فاشلة برمز هوية مشفر غير مطابق أو متلاعب به",
                                            descriptionEn = "Failed validation attempt using invalid or tampered security QR cipher",
                                            status = "FAILED"
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("verify_cipher_btn"),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isEnglish) "Decrypt & Verify Cipher" else "فك السجل والتحقق من الموثوقية",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            // If successful decode, run scanner simulation on this external card model!
                            ScannerSimulationLayout(
                                card = verifiedQrCard!!,
                                isQrMode = true,
                                isEnglish = isEnglish,
                                cardTheme = cardTheme,
                                onClose = { 
                                    showScanAnimation = false
                                    verifiedQrCard = null
                                    tokenInput = ""
                                },
                                onVerified = {
                                    viewModel.logAction(
                                        cardId = verifiedQrCard!!.id,
                                        cardName = verifiedQrCard!!.fullName,
                                        nationalNumber = verifiedQrCard!!.nationalNumber,
                                        actionType = "QR_VERIFY_SUCCESS",
                                        descriptionAr = "اكتمال ومطابقة محاكاة فحص رمز QR بنجاح وموثوقية",
                                        descriptionEn = "Successfully computed complete secure QR scanning sweep",
                                        status = "SUCCESS"
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
fun ScannerSimulationLayout(
    card: YemeniCard,
    isQrMode: Boolean,
    isEnglish: Boolean = false,
    cardTheme: Int = 0,
    onClose: () -> Unit,
    onVerified: () -> Unit = {}
) {
    var scanPhase by remember { mutableStateOf(ScanPhase.READING_CHIP) }
    var progressVal by remember { mutableStateOf(0f) }
    val scrollState = rememberScrollState()

    // Scanning animation loop
    val transition = rememberInfiniteTransition(label = "laser_sweep")
    val sweepOffsetFraction by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sweep"
    )

    // Progression of the simulation
    LaunchedEffect(card) {
        progressVal = 0f
        scanPhase = ScanPhase.READING_CHIP
        
        // Phase 1: Reading chip for 1.5s
        val duration1 = 1200L
        val steps1 = 20
        for (i in 1..steps1) {
            delay(duration1 / steps1)
            progressVal = (i.toFloat() / steps1) * 0.4f
        }
        scanPhase = ScanPhase.FEDERAL_MATCH

        // Phase 2: Federal Database query for 1.5s
        val duration2 = 1200L
        val steps2 = 20
        for (i in 1..steps2) {
            delay(duration2 / steps2)
            progressVal = 0.4f + (i.toFloat() / steps2) * 0.4f
        }
        scanPhase = ScanPhase.VERIFYING_CRYPTO

        // Phase 3: Cryptography Certificate signature matching
        delay(800L)
        progressVal = 1.0f
        scanPhase = ScanPhase.SUCCESS
        onVerified()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Interactive Scan Frame
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, if (scanPhase == ScanPhase.SUCCESS) Color(0xFF4CAF50) else YemeniSandGold, RoundedCornerShape(16.dp))
                .background(Color.Black)
        ) {
            // Draw card back/front depending on scanning context
            YemeniIdCardLayout(
                card = card,
                isFlipped = !isQrMode, // forced flipped back for physical barcode; front showing for digital qr code verify
                onCardClick = {},
                cardTheme = cardTheme,
                modifier = Modifier
                    .padding(12.dp)
                    .align(Alignment.Center),
                isVerified = (scanPhase == ScanPhase.SUCCESS)
            )

            // Draw glowing scan scanline if not succeeded
            if (scanPhase != ScanPhase.SUCCESS) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val height = size.height
                    val currentY = height * sweepOffsetFraction
                    
                    // Laser color: glowing green for safe tech decoders
                    drawLine(
                        color = Color(0xFF00FF66),
                        start = Offset(10f, currentY),
                        end = Offset(size.width - 10f, currentY),
                        strokeWidth = 6f
                    )

                    // Draw matching gradient glow
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x3300FF66),
                                Color.Transparent
                            ),
                            startY = currentY - 30f,
                            endY = currentY + 30f
                        ),
                        topLeft = Offset(10f, currentY - 20f),
                        size = androidx.compose.ui.geometry.Size(size.width - 20f, 40f)
                    )
                }
            } else {
                // Success Badge overlay inside the scanner frame
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xD900221C)), // deep trans green
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(Color(0xFF4CAF50), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isEnglish) "Verification Successful" else "تمت المطابقة بنجاح",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isQrMode) {
                                if (isEnglish) "Encrypted signature is fully valid" else "التوقيع والرمز المشفّر سليم ومطابق"
                            } else {
                                if (isEnglish) "Decentralized microchip matches registry logs" else "السجل سليم ومحدث فدرالياً"
                            },
                            color = YemeniGoldLight,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Progression Information Bar
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${(progressVal * 100).toInt()}%",
                        fontWeight = FontWeight.ExtraBold,
                        color = YemeniTealSecure,
                        fontSize = 14.sp
                    )
                    Text(
                        text = when (scanPhase) {
                            ScanPhase.READING_CHIP -> {
                                if (isQrMode) {
                                    if (isEnglish) "Parsing cryptographically wrapped bits..." else "قراءة وفحص حقول التوقيع الرقمي..."
                                } else {
                                    if (isEnglish) "Reading ID microchip parameters..." else "قراءة شريحة الهوية والمتحكم البيومتري..."
                                }
                            }
                            ScanPhase.FEDERAL_MATCH -> {
                                if (isEnglish) "Auditing registry decentralized logs..." else "الاتصال بخادم مصلحة الأحول المدنية..."
                            }
                            ScanPhase.VERIFYING_CRYPTO -> {
                                if (isEnglish) "Re-generating certificate signatures..." else "التحقق من التوقيع الرقمي والشهادة الرقمية..."
                            }
                            ScanPhase.SUCCESS -> {
                                if (isEnglish) "Verification sweep completed!" else "اكتمل الفحص ومطابقة السلامة!"
                            }
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                LinearProgressIndicator(
                    progress = { progressVal },
                    color = if (scanPhase == ScanPhase.SUCCESS) Color(0xFF4CAF50) else YemeniSandGold,
                    trackColor = Color.LightGray.copy(alpha = 0.3f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        // SUCCESS DETAILED REPORT SHEET
        AnimatedVisibility(
            visible = scanPhase == ScanPhase.SUCCESS,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, Color(0x334CAF50)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isQrMode) {
                                    if (isEnglish) "Authentic ID Verified" else "سجل آمن مشفر"
                                } else {
                                    if (isEnglish) "Federally Matched" else "مُطابقة ونشطة"
                                },
                                color = Color(0xFF2E7D32),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Text(
                            text = if (isEnglish) "Registry Safety Audit Report" else "تقرير سلامة الهوية الرقمية",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = YemeniTealSecure
                        )
                    }

                    // Dynamic Cryptographic Digital Signature Authenticity Banner
                    val sigValid = card.isDigitalSignatureValid
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (sigValid) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                if (sigValid) Color(0xFF4CAF50) else Color(0xFFE57373),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (sigValid) Icons.Default.Verified else Icons.Default.Warning,
                            contentDescription = "Signature Status",
                            tint = if (sigValid) Color(0xFF2E7D32) else Color(0xFFC62828),
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (sigValid) {
                                    if (isEnglish) "Cryptographic Digital Signature Authentic" else "التوقيع الرقمي المشفّر موثّق وصحيح"
                                } else {
                                    if (isEnglish) "Invalid/Untrusted Cryptographic Signature!" else "توقيع رقمي غير صالح أو معدّل!"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (sigValid) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                            Text(
                                text = if (sigValid) {
                                    if (isEnglish) "Verified offline via Ministry of Interior Master HMAC-SHA256 seal" else "تم التحقق من سلامة البيانات ولقطة الرمز عبر التشفير الفدرالي"
                                } else {
                                    if (isEnglish) "Warning: Payload signature mismatch or spoofed origin detected" else "تنبيه: فشلت مطابقة بصمة التعمية الأمنية؛ قد تكون الهوية معدلة يدوياً"
                                },
                                fontSize = 10.sp,
                                color = if (sigValid) Color(0x992E7D32) else Color(0x99C62828)
                            )
                        }
                    }

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Detail Items mapping bilingual outputs
                    ReportDetailRowWithLang(
                        label = if (isEnglish) "Full Name" else "الاسم الكامل",
                        value = card.fullName,
                        isEnglish = isEnglish
                    )
                    ReportDetailRowWithLang(
                        label = if (isEnglish) "Federal National ID" else "الرقم الوطني الفيدرالي",
                        value = card.nationalNumber,
                        isEnglish = isEnglish
                    )
                    ReportDetailRowWithLang(
                        label = if (isEnglish) "Biometric Mother's Name" else "اسم الأم البيومتري",
                        value = card.motherName,
                        isEnglish = isEnglish
                    )
                    ReportDetailRowWithLang(
                        label = if (isEnglish) "Clearance decision" else "الحالة الأمنية",
                        value = if (isEnglish) "Authorized & valid until ${card.expiryDate}" else "مصرّح وصالح حتى ${card.expiryDate}",
                        isEnglish = isEnglish
                    )
                    ReportDetailRowWithLang(
                        label = if (isEnglish) "Registry Authority Place" else "المركز المصدّر",
                        value = card.issuePlace,
                        isEnglish = isEnglish
                    )
                    ReportDetailRowWithLang(
                        label = if (isEnglish) "Holder Profession" else "المهنة الفنية المسجلة",
                        value = card.profession,
                        isEnglish = isEnglish
                    )
                    val displayHash = remember(card) {
                        val plainFields = listOf(
                            "nn:${card.nationalNumber}",
                            "fn:${card.fullName}",
                            "mn:${card.motherName}",
                            "gd:${card.gender}",
                            "bt:${card.bloodType}",
                            "db:${card.dateOfBirth}",
                            "pb:${card.placeOfBirth}",
                            "ms:${card.maritalStatus}",
                            "pf:${card.profession}",
                            "id:${card.issueDate}",
                            "ed:${card.expiryDate}",
                            "ip:${card.issuePlace}",
                            "cs:${card.cardSerial}",
                            "ad:${card.address}",
                            "sg:${card.signatureData ?: ""}"
                        ).joinToString("|")
                        val computedHash = CardCryptoUtils.computeHmac(plainFields)
                        if (computedHash.isNotEmpty()) {
                            "HMAC:${computedHash.take(12)}...${computedHash.takeLast(6)}".uppercase()
                        } else {
                            "SHA256:d8a2bc4${card.cardSerial.lowercase()}9e00fab"
                        }
                    }

                    ReportDetailRowWithLang(
                        label = if (isEnglish) "Cryptographic Signature Hash" else "بصمة التوقيع الرقمي",
                        value = displayHash,
                        isEnglish = isEnglish
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Close CTA
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("scanner_finish_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Verified, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "Authorize & Close Audit" else "إنهاء الفحص والمطابقة والتأكيد", 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReportDetailRowWithLang(label: String, value: String, isEnglish: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isEnglish) {
            Text(
                text = "$label:",
                color = Color.Gray,
                fontSize = 11.sp,
                textAlign = TextAlign.Left,
                modifier = Modifier.width(130.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = value,
                color = Color.Black,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Right
            )
        } else {
            Text(
                text = value,
                color = Color.Black,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Left
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "$label:",
                color = Color.Gray,
                fontSize = 11.sp,
                textAlign = TextAlign.Right,
                modifier = Modifier.width(130.dp)
            )
        }
    }
}

enum class ScanPhase {
    READING_CHIP,
    FEDERAL_MATCH,
    VERIFYING_CRYPTO,
    SUCCESS
}
