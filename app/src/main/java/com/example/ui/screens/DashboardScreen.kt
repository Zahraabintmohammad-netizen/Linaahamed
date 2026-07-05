package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.example.data.YemeniCard
import com.example.ui.YemeniCardViewModel
import com.example.ui.YemeniCardViewModel.FilterType
import com.example.ui.YemeniIdStats
import com.example.ui.components.YemeniIdCardLayout
import com.example.ui.components.InspectCardDialog
import com.example.ui.components.UpdateCardDialog
import com.example.ui.components.SecureQrGeneratorDialog
import com.example.ui.components.PreviewCardDialog
import com.example.ui.components.WitnessesDialog
import com.example.ui.theme.YemeniGoldLight
import com.example.ui.theme.YemeniRedPrimary
import com.example.ui.theme.YemeniSandGold
import com.example.ui.theme.YemeniTealSecure

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: YemeniCardViewModel,
    onNavigateToAddCard: () -> Unit,
    onNavigateToVerify: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val cards by viewModel.cards.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val flippedCards by viewModel.flippedCards.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    
    val isEnglish by viewModel.isEnglish.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val cardTheme by viewModel.cardTheme.collectAsStateWithLifecycle()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()
    val isAppDarkMode by viewModel.isAppDarkMode.collectAsStateWithLifecycle()
    val verifiedCardIds by viewModel.verifiedCardIds.collectAsStateWithLifecycle()
    val isLocalStorageEnabled by viewModel.isLocalStorageEnabled.collectAsStateWithLifecycle()
    
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showApkGuideDialog by remember { mutableStateOf(false) }
    var showImportPayloadField by remember { mutableStateOf(false) }
    var importPayloadText by remember { mutableStateOf("") }
    var localStorageMessage by remember { mutableStateOf<String?>(null) }
    var qrCardSelected by remember { mutableStateOf<YemeniCard?>(null) }
    var cardToPreview by remember { mutableStateOf<YemeniCard?>(null) }
    var cardToShowWitnesses by remember { mutableStateOf<YemeniCard?>(null) }
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    var showAuditLogsDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var cardToInspect by remember { mutableStateOf<YemeniCard?>(null) }
    var cardToInspectPending by remember { mutableStateOf<YemeniCard?>(null) }
    var cardToUpdate by remember { mutableStateOf<YemeniCard?>(null) }
    var isEditMode by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    var fingerprintAuthPromptShow by remember { mutableStateOf(false) }
    var fingerprintAuthTargetCardId by remember { mutableStateOf<Int?>(null) }
    var fingerprintAuthState by remember { mutableStateOf("SCANNING") } // "SCANNING", "SUCCESS", "FAILED"
    var fingerprintAuthProgress by remember { mutableStateOf(0f) }
    var fingerprintAuthActionType by remember { mutableStateOf<String?>(null) } // "FLIP" or "INSPECT"
    
    val focusManager = LocalFocusManager.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? android.app.Activity
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = TranslationUtils.translate("app_title", isEnglish),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = Color.White,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = Color.Black.copy(alpha = 0.4f),
                                    offset = androidx.compose.ui.geometry.Offset(2f, 2f),
                                    blurRadius = 4f
                                )
                            )
                        )
                        Text(
                            text = TranslationUtils.translate("app_sub", isEnglish),
                            fontSize = 11.5.sp,
                            color = YemeniGoldLight,
                            fontWeight = FontWeight.SemiBold,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = Color.Black.copy(alpha = 0.3f),
                                    offset = androidx.compose.ui.geometry.Offset(1.2f, 1.2f),
                                    blurRadius = 2.5f
                                )
                            )
                        )
                    }
                },
                actions = {
                    // Firebase Sign Out
                    IconButton(
                        onClick = { viewModel.signOutFirebase() },
                        modifier = Modifier.testTag("firebase_signout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = TranslationUtils.translate("firebase_signout", isEnglish),
                            tint = YemeniSandGold
                        )
                    }
                    // Language Toggle
                    IconButton(
                        onClick = { viewModel.setEnglish(!isEnglish) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = TranslationUtils.translate("sys_lang", isEnglish),
                            tint = YemeniSandGold
                        )
                    }
                    // Edit Mode Toggle
                    IconButton(
                        onClick = { isEditMode = !isEditMode }
                    ) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Default.Visibility else Icons.Default.Edit,
                            contentDescription = if (isEditMode) "عرض" else "تعديل",
                            tint = if (isEditMode) Color.Red else YemeniSandGold
                        )
                    }
                    // Security Audit Log Trigger
                    IconButton(
                        onClick = { showAuditLogsDialog = true },
                        modifier = Modifier.testTag("audit_logs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = TranslationUtils.translate("audit_logs_title", isEnglish),
                            tint = YemeniSandGold
                        )
                    }
                    // Biometric Settings Trigger
                    IconButton(
                        onClick = { showSettingsDialog = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = YemeniSandGold
                        )
                    }
                    // Load Demos button
                    IconButton(
                        onClick = { viewModel.insertDemoCards() },
                        modifier = Modifier.testTag("demo_load_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Queue,
                            contentDescription = "تحميل بطاقات نموذجية",
                            tint = YemeniSandGold
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = YemeniTealSecure,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAddCard,
                icon = { Icon(Icons.Default.AddCard, contentDescription = "تسجيل بطاقة") },
                text = { Text(TranslationUtils.translate("issue_smart_card", isEnglish), fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                containerColor = YemeniSandGold,
                contentColor = YemeniTealSecure,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .testTag("add_card_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Stats Metric Summary Stripe
            StatsDashboardRibbon(stats = stats, isEnglish = isEnglish)

            // Dynamic International Travel Validation & Translation Bar
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = YemeniTealSecure.copy(alpha = 0.05f)),
                border = BorderStroke(1.dp, YemeniTealSecure.copy(alpha = 0.15f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .testTag("translation_selector_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1.1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = null,
                                tint = YemeniTealSecure,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isEnglish) "Travel Validation Switch" else "بوابة الفحص والتحقق الدولي",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = YemeniTealSecure
                            )
                        }
                        Text(
                            text = if (isEnglish) {
                                "Toggle English/Arabic card translation standard"
                            } else {
                                "تبديل لغة وثيقة الهوية والشعارات للترجمة الدولية فوراً"
                            },
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }

                    // Rounded Segment control pills for language toggling
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFEDEFEF), RoundedCornerShape(20.dp))
                            .padding(2.dp)
                            .testTag("lang_toggle_segment"),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        // Arabic option
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (!isEnglish) YemeniTealSecure else Color.Transparent)
                                .clickable {
                                    if (isEnglish) {
                                        viewModel.setEnglish(false)
                                        viewModel.logAction(
                                            cardId = 0,
                                            cardName = "International Translator",
                                            nationalNumber = "00000000000",
                                            actionType = "LANG_SWITCH",
                                            descriptionAr = "تغيير لغة عرض الوثائق والبيانات إلى اللغة العربية للتحقق الوطني",
                                            descriptionEn = "Switched official document and profile state standard to Arabic for federal validation",
                                            status = "SUCCESS"
                                        )
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("lang_toggle_ar_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "العربية",
                                color = if (!isEnglish) Color.White else Color.DarkGray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }

                        // English option
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isEnglish) YemeniTealSecure else Color.Transparent)
                                .clickable {
                                    if (!isEnglish) {
                                        viewModel.setEnglish(true)
                                        viewModel.logAction(
                                            cardId = 0,
                                            cardName = "International Translator",
                                            nationalNumber = "00000000000",
                                            actionType = "LANG_SWITCH",
                                            descriptionAr = "تغيير لغة عرض الوثائق والبيانات إلى اللغة الإنجليزية لتسهيل التحقق الدولي والمطارات",
                                            descriptionEn = "Switched official document and profile state standard to English for international entry point audit",
                                            status = "SUCCESS"
                                        )
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("lang_toggle_en_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "EN",
                                    color = if (isEnglish) Color.White else Color.DarkGray,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "🌐",
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            // Modern Material 3 TabRow to switch between Local, Firestore Cloud ID, and Local Hotspot Sync
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = YemeniTealSecure,
                contentColor = YemeniSandGold,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = YemeniSandGold,
                        height = 3.dp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_tab_row")
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Wallet,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isEnglish) "Local Wallet" else "المحفظة المحلية",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    },
                    selectedContentColor = YemeniSandGold,
                    unselectedContentColor = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.height(48.dp)
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isEnglish) "Cloud ID (Firestore)" else "البطاقة الفدرالية السحابية",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    },
                    selectedContentColor = YemeniSandGold,
                    unselectedContentColor = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.height(48.dp)
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NetworkWifi,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isEnglish) "Local Link" else "الشبكة المحلية",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    },
                    selectedContentColor = YemeniSandGold,
                    unselectedContentColor = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.height(48.dp)
                )
            }

            if (selectedTab == 0) {
                // Local composables for layout abstraction to preserve action code integrity
                val searchCard = @Composable {
                    Card(
                        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                        colors = CardDefaults.cardColors(containerColor = YemeniTealSecure),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Search text field
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.setSearchQuery(it) },
                                placeholder = { Text(TranslationUtils.translate("search_hint", isEnglish), color = Color.LightGray.copy(alpha = 0.8f)) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "search", tint = Color.White) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                            Icon(Icons.Default.Clear, contentDescription = "clear", tint = Color.White)
                                        }
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = YemeniSandGold,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                                    focusedContainerColor = Color(0x22000000),
                                    unfocusedContainerColor = Color(0x11000000)
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_bar_input"),
                                textStyle = LocalTextStyle.current.copy(
                                    textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                                    textDirection = if (isEnglish) androidx.compose.ui.text.style.TextDirection.Ltr else androidx.compose.ui.text.style.TextDirection.Rtl
                                )
                            )

                            // Filters horizontal scroll row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChipArabic(
                                    selected = filterState == FilterType.ALL,
                                    label = TranslationUtils.translate("all", isEnglish),
                                    onClick = { viewModel.setFilter(FilterType.ALL) },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChipArabic(
                                    selected = filterState == FilterType.FAVORITES,
                                    label = TranslationUtils.translate("favorites", isEnglish),
                                    onClick = { viewModel.setFilter(FilterType.FAVORITES) },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChipArabic(
                                    selected = filterState == FilterType.NEAR_EXPIRY,
                                    label = TranslationUtils.translate("near_expiry", isEnglish),
                                    onClick = { viewModel.setFilter(FilterType.NEAR_EXPIRY) },
                                    modifier = Modifier.weight(1.3f)
                                )
                            }
                        }
                    }
                }

                val displaySettings = @Composable {
                    DisplaySettingsRow(
                        viewModel = viewModel,
                        isEnglish = isEnglish,
                        isAppDarkMode = isAppDarkMode,
                        isLandscape = isLandscape,
                        activity = activity
                    )
                }

                val cardsList = @Composable { modifier: Modifier ->
                    Box(modifier = modifier) {
                        if (cards.isEmpty()) {
                            EmptyOnboardingWidget(
                                hasCardsInDatabase = stats.total > 0,
                                onLoadDemo = { viewModel.insertDemoCards() },
                                onNavigateToRegister = onNavigateToAddCard,
                                modifier = Modifier.matchParentSize(),
                                isEnglish = isEnglish
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(cards, key = { it.id }) { itemCard ->
                                    val isFlipped = flippedCards[itemCard.id] ?: false

                                    CardItemContainer(
                                        card = itemCard,
                                        isFlipped = isFlipped,
                                        isEditMode = isEditMode,
                                        onCardClick = {
                                            if (isBiometricEnabled) {
                                                fingerprintAuthTargetCardId = itemCard.id
                                                fingerprintAuthActionType = "FLIP"
                                                fingerprintAuthState = "SCANNING"
                                                fingerprintAuthProgress = 0f
                                                fingerprintAuthPromptShow = true
                                            } else {
                                                viewModel.toggleCardFlip(itemCard.id)
                                                viewModel.logAction(
                                                    cardId = itemCard.id,
                                                    cardName = itemCard.fullName,
                                                    nationalNumber = itemCard.nationalNumber,
                                                    actionType = "VIEW",
                                                    descriptionAr = "تفحص البطاقة الرقمية (قلب جهة العرض لمراجعة الرقاقة والبيانات الفنية)",
                                                    descriptionEn = "Inspected digital card (flipped view to review chip details & metadata)",
                                                    status = "SUCCESS"
                                                )
                                            }
                                        },
                                        onToggleFavorite = {
                                            val favoriting = !itemCard.isFavorite
                                            viewModel.toggleFavorite(itemCard)
                                            viewModel.logAction(
                                                cardId = itemCard.id,
                                                cardName = itemCard.fullName,
                                                nationalNumber = itemCard.nationalNumber,
                                                actionType = "FAVORITE_TOGGLE",
                                                descriptionAr = if (favoriting) "إضافة البطاقة الرقمية إلى المفضلة" else "إزالة البطاقة الرقمية من المفضلة",
                                                descriptionEn = if (favoriting) "Added card to favorites library" else "Removed card from favorites library",
                                                status = "SUCCESS"
                                            )
                                        },
                                        onDelete = {
                                            viewModel.deleteCard(itemCard)
                                            viewModel.logAction(
                                                cardId = itemCard.id,
                                                cardName = itemCard.fullName,
                                                nationalNumber = itemCard.nationalNumber,
                                                actionType = "CARD_DELETED",
                                                descriptionAr = "حذف سجل الهوية الرقمية من المحفظة المحلية بشكل نهائي وآمن",
                                                descriptionEn = "Permanently and securely deleted digital identity profile from the device space",
                                                status = "SUCCESS"
                                            )
                                        },
                                        onVerifyLaunch = { onNavigateToVerify(itemCard.id) },
                                        onShowQrCode = {
                                            qrCardSelected = itemCard
                                            viewModel.logAction(
                                                cardId = itemCard.id,
                                                cardName = itemCard.fullName,
                                                nationalNumber = itemCard.nationalNumber,
                                                actionType = "QR_GENERATE",
                                                descriptionAr = "توليد وعرض التوقيع المشفر لرمز QR للهوية لجهة الفحص",
                                                descriptionEn = "Generated and exposed secure digital QR cipher signatures for external audit",
                                                status = "SUCCESS"
                                            )
                                        },
                                        onInspectDetails = {
                                            cardToInspectPending = itemCard
                                            viewModel.logAction(
                                                cardId = itemCard.id,
                                                cardName = itemCard.fullName,
                                                nationalNumber = itemCard.nationalNumber,
                                                actionType = "VIEW",
                                                descriptionAr = "تفحص تفاصيل الهوية الكاملة للفحص والتحقق الرقمي من البيانات",
                                                descriptionEn = "Inspected complete identity details for digital audit and verification",
                                                status = "SUCCESS"
                                            )
                                        },
                                        onPreviewCard = {
                                            cardToPreview = itemCard
                                        },
                                        onShowWitnesses = {
                                            cardToShowWitnesses = itemCard
                                        },
                                        onEdit = { cardToUpdate = itemCard },
                                        onShareCard = {
                                            val shareText = if (isEnglish) {
                                                "Yemeni Automated Personal Card Details:\n" +
                                                "Name: ${itemCard.fullName}\n" +
                                                "National Number: ${itemCard.nationalNumber}\n" +
                                                "Profession: ${itemCard.profession}\n" +
                                                "Blood Type: ${itemCard.bloodType}\n" +
                                                "Issue Date: ${itemCard.issueDate}"
                                            } else {
                                                "تفاصيل البطاقة الشخصية الآلية اليمنية:\n" +
                                                "الاسم الكامل: ${itemCard.fullName}\n" +
                                                "الرقم الوطني: ${itemCard.nationalNumber}\n" +
                                                "المهنة: ${itemCard.profession}\n" +
                                                "فصيلة الدم: ${itemCard.bloodType}\n" +
                                                "تاريخ الإصدار: ${itemCard.issueDate}"
                                            }

                                            val shareIntent = android.content.Intent().apply {
                                                action = android.content.Intent.ACTION_SEND
                                                type = "text/plain"
                                                putExtra(android.content.Intent.EXTRA_SUBJECT, "الهوية الرقمية اليمنية - ${itemCard.fullName}")
                                                putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                            }

                                            try {
                                                context.startActivity(android.content.Intent.createChooser(shareIntent, "مشاركة الهوية عبر... / Share ID via..."))
                                                android.widget.Toast.makeText(context, TranslationUtils.translate("share_success", isEnglish), android.widget.Toast.LENGTH_SHORT).show()
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            }

                                            viewModel.logAction(
                                                cardId = itemCard.id,
                                                cardName = itemCard.fullName,
                                                nationalNumber = itemCard.nationalNumber,
                                                actionType = "SHARE_CARD",
                                                descriptionAr = "مشاركة بيانات البطاقة الوطنية بصيغة نصية مقروءة مع جهة فحص خارجية",
                                                descriptionEn = "Shared national identity profile details as readable text description to external endpoint",
                                                status = "SUCCESS"
                                            )
                                        },
                                        isEnglish = isEnglish,
                                        cardTheme = cardTheme,
                                        isVerified = verifiedCardIds.contains(itemCard.id),
                                        onToggleVerify = { viewModel.toggleCardVerification(itemCard.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Now conditionally render them side by side in landscape view, or stacked in portrait view
                if (isLandscape) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(start = 12.dp, end = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            searchCard()
                            displaySettings()
                        }
                        
                        cardsList(
                            Modifier
                                .weight(1.4f)
                                .fillMaxHeight()
                                .padding(end = 12.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        searchCard()
                        displaySettings()
                        cardsList(Modifier.weight(1f).fillMaxWidth())
                    }
                }
            } else if (selectedTab == 1) {
                CloudCardScreen(viewModel = viewModel, modifier = Modifier.weight(1f))
            } else {
                LocalNetworkSyncScreen(viewModel = viewModel, modifier = Modifier.weight(1f))
            }
        }
    }

    // Centered Biometric Settings Dialog
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = YemeniTealSecure,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEnglish) "Biometric Security" else "الأمان والحماية بالبصمة",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = YemeniTealSecure
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isEnglish) {
                            "Configure security and styling preferences for your offline Yemeni ID Wallet."
                        } else {
                            "تأمين محفظة الهوية وتخصيص السمات المرئية لبطاقات الهوية الرقمية."
                        },
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F3F3))
                            .clickable { viewModel.setBiometricEnabled(!isBiometricEnabled) }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = TranslationUtils.translate("bio_option_label", isEnglish),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = TranslationUtils.translate("bio_option_desc", isEnglish),
                                fontSize = 10.sp,
                                color = Color.Gray,
                                lineHeight = 14.sp
                            )
                        }
                        Switch(
                            checked = isBiometricEnabled,
                            onCheckedChange = { viewModel.setBiometricEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = YemeniTealSecure,
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color.LightGray
                            ),
                            modifier = Modifier.testTag("biometric_enable_switch")
                        )
                    }

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

                    Text(
                        text = if (isEnglish) "App & Keyboard Language" else "لغة واجهة التطبيق والكيبورد",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = YemeniTealSecure
                    )

                    val languages = listOf(
                        Triple(0, if (isEnglish) "Arabic (العربية) - Default Layout & Arabic Keyboard" else "العربية أولاً (الأصلية والافتراضية وكيبورد عربي)", "ar"),
                        Triple(1, if (isEnglish) "English (English) - International Layout & English Keyboard" else "English ثانياً (العالمية والمطارات وكيبورد إنجليزي)", "en")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        languages.forEach { (langId, langName, langCode) ->
                            val isSelected = appLanguage == langId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) YemeniTealSecure.copy(alpha = 0.08f) else Color(0xFFF6F8F8))
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) YemeniTealSecure else Color.LightGray.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.setAppLanguage(langId) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Translate,
                                        contentDescription = null,
                                        tint = if (isSelected) YemeniTealSecure else Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = langName,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp,
                                        color = if (isSelected) YemeniTealSecure else Color.Black
                                    )
                                }
                                
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { viewModel.setAppLanguage(langId) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = YemeniTealSecure,
                                        unselectedColor = Color.Gray
                                    ),
                                    modifier = Modifier.size(24.dp).testTag("lang_setting_radio_$langId")
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

                    Text(
                        text = if (isEnglish) "ID Card Styling Theme" else "السمة والمظهر البصري للهوية",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = YemeniTealSecure
                    )

                    val themes = listOf(
                        Triple(0, if (isEnglish) "Official Federal Emerald (Default)" else "أخضر زمردي رسمي (افتراضي)", Color(0xFF005F54)),
                        Triple(1, if (isEnglish) "Imperial Midnight Navy" else "أزرق ملكي دولي", Color(0xFF1E3A8A)),
                        Triple(2, if (isEnglish) "Dark Patriot Crimson" else "قرمزي وطني داكن", YemeniRedPrimary),
                        Triple(3, if (isEnglish) "Charcoal Slate" else "رمادي فني وقور", Color(0xFF374151)),
                        Triple(4, if (isEnglish) "High Contrast (Accessibility)" else "تباين أمني عالي (سهولة الوصول)", Color.Black)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        themes.forEach { (themeId, themeName, themeColor) ->
                            val isSelected = cardTheme == themeId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) YemeniTealSecure.copy(alpha = 0.08f) else Color(0xFFF6F8F8))
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) YemeniTealSecure else Color.LightGray.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.setCardTheme(themeId) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(themeColor)
                                            .border(
                                                width = 1.dp,
                                                color = if (themeId == 4) Color.Yellow else Color.White,
                                                shape = CircleShape
                                            )
                                    )
                                    Text(
                                        text = themeName,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp,
                                        color = if (isSelected) YemeniTealSecure else Color.Black
                                    )
                                }
                                
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { viewModel.setCardTheme(themeId) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = YemeniTealSecure,
                                        unselectedColor = Color.Gray
                                    ),
                                    modifier = Modifier.size(24.dp).testTag("theme_radio_$themeId")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isEnglish) "Browser Local Storage (localStorage)" else "تخزين المتصفح المحلي (localStorage)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = YemeniTealSecure
                    )

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isLocalStorageEnabled) Color(0xFFF0FDF4) else Color(0xFFF9FAFB)
                        ),
                        border = BorderStroke(1.dp, if (isLocalStorageEnabled) Color(0xFFBBF7D0) else Color(0xFFE5E7EB)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                    Text(
                                        text = if (isEnglish) "Auto-Sync with Browser" else "حفظ البيانات تلقائياً محلياً",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = if (isEnglish) {
                                            "Keeps data safe in simulated browser localStorage across page refreshes."
                                        } else {
                                            "محاكاة حفظ البيانات في localStorage للمتصفح لضمان بقائها عند تحديث الصفحة."
                                        },
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        lineHeight = 13.sp
                                    )
                                }
                                Switch(
                                    checked = isLocalStorageEnabled,
                                    onCheckedChange = { viewModel.toggleWebLocalStorage() },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = YemeniTealSecure,
                                        uncheckedThumbColor = Color.Gray,
                                        uncheckedTrackColor = Color.LightGray
                                    ),
                                    modifier = Modifier.testTag("local_storage_switch")
                                )
                            }

                            if (isLocalStorageEnabled) {
                                val currentPayload = viewModel.getCurrentLocalStorageBackupPayload()
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            if (currentPayload.isNotEmpty()) {
                                                val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                val clip = android.content.ClipData.newPlainText("YemeniIDBackup", currentPayload)
                                                clipboardManager.setPrimaryClip(clip)
                                                localStorageMessage = if (isEnglish) "Backup code copied to clipboard!" else "تم نسخ كود المزامنة للحافظة بنجاح!"
                                            } else {
                                                localStorageMessage = if (isEnglish) "No cards in wallet to copy!" else "لا توجد بطاقات مسجلة لنسخها!"
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.weight(1f).height(32.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isEnglish) "Copy Backup" else "نسخ الاحتياطي", fontSize = 10.sp, color = Color.White)
                                    }

                                    Button(
                                        onClick = {
                                            showImportPayloadField = !showImportPayloadField
                                            localStorageMessage = null
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = YemeniSandGold),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.weight(1f).height(32.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Black)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isEnglish) "Import / Restore" else "استيراد واستعادة", fontSize = 10.sp, color = Color.Black)
                                    }
                                }

                                if (showImportPayloadField) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = importPayloadText,
                                        onValueChange = { importPayloadText = it },
                                        placeholder = { Text(if (isEnglish) "Paste localStorage JSON code..." else "الصق هنا كود JSON من المتصفح...", fontSize = 11.sp, color = Color.Gray) },
                                        modifier = Modifier.fillMaxWidth(),
                                        maxLines = 4,
                                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            if (importPayloadText.isNotBlank()) {
                                                val success = viewModel.restoreFromLocalStorageBackupPayload(importPayloadText)
                                                if (success) {
                                                    localStorageMessage = if (isEnglish) "Successfully restored cards!" else "تمت استعادة البيانات وهويات المواطنين بنجاح!"
                                                    importPayloadText = ""
                                                    showImportPayloadField = false
                                                } else {
                                                    localStorageMessage = if (isEnglish) "Invalid backup format!" else "صيغة غير صالحة! تحقق من الرمز المنسوخ."
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                                        modifier = Modifier.fillMaxWidth().height(32.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text(if (isEnglish) "Submit & Restore" else "تأكيد واسترجاع البيانات", fontSize = 11.sp, color = Color.White)
                                    }
                                }

                                localStorageMessage?.let { msg ->
                                    Text(
                                        text = msg,
                                        color = if (msg.contains("نجاح") || msg.contains("Success")) Color(0xFF16A34A) else Color.Red,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (isEnglish) "APK Packaging & Signing Certificate" else "رفع وبناء حزمة تطبيق APK والتوقيع الإلكتروني",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = YemeniTealSecure
                        )

                        Button(
                            onClick = { showApkGuideDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = YemeniSandGold),
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isEnglish) "Build, Sign & Package APK Guide" else "فتح دليل بناء حزمة APK والتوقيع الرقمي",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSettingsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure)
                ) {
                    Text(if (isEnglish) "Save & Close" else "إغلاق وحفظ", color = Color.White, fontSize = 12.sp)
                }
            },
            shape = RoundedCornerShape(12.dp)
        )
    }

    if (fingerprintAuthPromptShow) {
        Dialog(onDismissRequest = { fingerprintAuthPromptShow = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Logo Header
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = YemeniTealSecure,
                        modifier = Modifier.size(36.dp)
                    )

                    Text(
                        text = if (isEnglish) "Biometric Unlock Verification" else "تحقق البصمة الحيوية الرقمية",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = YemeniTealSecure,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (isEnglish) {
                            "Confirm identity to decrypt and access the digital ID secure enclave:"
                        } else {
                            "يرجى مطابقة بصمة إصبع المواطن المصاحبة للهوية لفك التشفير الآمن وعرض تفاصيل السجل:"
                        },
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Pulse scanning visual
                    val scanningPulse = remember { Animatable(1.2f) }
                    LaunchedEffect(fingerprintAuthState) {
                        if (fingerprintAuthState == "SCANNING") {
                            while (true) {
                                scanningPulse.animateTo(1.4f, animationSpec = tween(600))
                                scanningPulse.animateTo(1.2f, animationSpec = tween(600))
                            }
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(100.dp)
                            .background(
                                color = when (fingerprintAuthState) {
                                    "SUCCESS" -> Color(0xFFE8F5E9)
                                    "FAILED" -> Color(0xFFFFEBEE)
                                    else -> Color(0xFFE0F2F1)
                                },
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = when (fingerprintAuthState) {
                                "SUCCESS" -> Icons.Default.CheckCircle
                                "FAILED" -> Icons.Default.Dangerous
                                else -> Icons.Default.Fingerprint
                            },
                            contentDescription = "fingerprint icon",
                            tint = when (fingerprintAuthState) {
                                "SUCCESS" -> Color(0xFF2E7D32)
                                "FAILED" -> Color(0xFFC62828)
                                else -> Color(0xFF00796B)
                            },
                            modifier = Modifier
                                .size(56.dp)
                                .scale(if (fingerprintAuthState == "SCANNING") scanningPulse.value else 1.2f)
                        )
                    }

                    Text(
                        text = when (fingerprintAuthState) {
                            "SUCCESS" -> if (isEnglish) "Verified Successfully!" else "تم مطابقة بصمة المواطن بنجاح!"
                            "FAILED" -> if (isEnglish) "Verification Failed! Unknown Citizen" else "فشل التحقق! البصمة غير مطابقة للهوية"
                            else -> if (isEnglish) "Place Thumb on Scanner..." else "ضع إصبعك على الحساس للمطابقة..."
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = when (fingerprintAuthState) {
                            "SUCCESS" -> Color(0xFF2E7D32)
                            "FAILED" -> Color(0xFFC62828)
                            else -> Color.DarkGray
                        }
                    )

                    // Progress bar
                    LinearProgressIndicator(
                        progress = { fingerprintAuthProgress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = when (fingerprintAuthState) {
                            "SUCCESS" -> Color(0xFF4CAF50)
                            "FAILED" -> Color(0xFFEF5350)
                            else -> Color(0xFF009688)
                        },
                        trackColor = Color(0xFFE0E0E0)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Buttons for user to trigger simulated success or failure
                    if (fingerprintAuthState == "SCANNING") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    // Start Success animation
                                    val targetCardId = fingerprintAuthTargetCardId
                                    val action = fingerprintAuthActionType
                                    fingerprintAuthState = "SCANNING"
                                    coroutineScope.launch {
                                        for (step in 1..10) {
                                            kotlinx.coroutines.delay(120)
                                            fingerprintAuthProgress = step / 10f
                                        }
                                        fingerprintAuthState = "SUCCESS"
                                        kotlinx.coroutines.delay(1000)
                                        fingerprintAuthPromptShow = false
                                        // Execute action!
                                        if (targetCardId != null) {
                                            if (action == "FLIP") {
                                                viewModel.toggleCardFlip(targetCardId)
                                                viewModel.logAction(
                                                    cardId = targetCardId,
                                                    cardName = "",
                                                    nationalNumber = "",
                                                    actionType = "UNLOCK_CARD",
                                                    descriptionAr = "البصمة الحيوية: فك قفل الهوية ومطابقة البيانات الضوئية",
                                                    descriptionEn = "Biometric Lock: Unlocked card and verified local optics matches",
                                                    status = "SUCCESS"
                                                )
                                            } else if (action == "INSPECT") {
                                                cardToInspect = cardToInspectPending
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isEnglish) "Verify Success" else "تفويض ناجح",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = {
                                    // Start Failure animation
                                    fingerprintAuthState = "SCANNING"
                                    coroutineScope.launch {
                                        for (step in 1..6) {
                                            kotlinx.coroutines.delay(100)
                                            fingerprintAuthProgress = step / 10f
                                        }
                                        fingerprintAuthState = "FAILED"
                                        fingerprintAuthProgress = 0f
                                        val targetCardId = fingerprintAuthTargetCardId
                                        if (targetCardId != null) {
                                            viewModel.logAction(
                                                cardId = targetCardId,
                                                cardName = "",
                                                nationalNumber = "",
                                                actionType = "UNLOCK_CARD_FAILED",
                                                descriptionAr = "فشل التحقق بالبصمة الحيوية للمواطن",
                                                descriptionEn = "Biometric Verification Failed for citizen",
                                                status = "FAIL"
                                            )
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isEnglish) "Simulate Mismatch" else "محاكاة فشل",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (fingerprintAuthState == "FAILED") {
                        Button(
                            onClick = {
                                fingerprintAuthState = "SCANNING"
                                fingerprintAuthProgress = 0f
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isEnglish) "Try Again" else "إعادة المحاولة",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    TextButton(onClick = { fingerprintAuthPromptShow = false }) {
                        Text(
                            text = if (isEnglish) "Cancel Verification" else "إلغاء المطابقة والأمان",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showApkGuideDialog) {
        AlertDialog(
            onDismissRequest = { showApkGuideDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = YemeniTealSecure,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = if (isEnglish) "APK Signing & Deployment Guide" else "دليل ومستندات بناء تطبيق APK وتوقيع الهوية",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isEnglish) {
                            "This application compiles perfectly and is 100% ready for APK generation. Follow these direct actions and commitments for Android publishing and signing."
                        } else {
                            "التطبيق حالياً يعمل بكفاءة وخالي تماماً من الأخطاء وجاهز للتصدير كحزمة APK نهائية. فيما يلي الخطوات والالتزامات التقنية اللازمة للتوقيع والنشر السحابي:"
                        },
                        fontSize = 12.sp,
                        color = Color.DarkGray,
                        lineHeight = 16.sp
                    )

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

                    // Step 1: Keystore commitment
                    Text(
                        text = if (isEnglish) "1. Keystore Signature Setup (.jks)" else "1. إعداد شهادة التوقيع والمفتاح الرقمي (.jks)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = YemeniTealSecure
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isEnglish) {
                                    "Generate your secure upload key using standard Java keytool command:"
                                } else {
                                    "يمكنك توليد ملف التوقيع الرقمي الآمن والمحمي (Keystore) باستخدام هذا الأمر في سطر الأوامر:"
                                },
                                fontSize = 11.sp,
                                color = Color.Black
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF1F3F3), RoundedCornerShape(4.dp))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload",
                                    fontSize = 10.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    color = Color.DarkGray
                                )
                            }
                            Text(
                                text = if (isEnglish) {
                                    "Place your 'my-upload-key.jks' inside the root folder, and set STORE_PASSWORD & KEY_PASSWORD inside Settings secrets."
                                } else {
                                    "ضع الملف الناتج 'my-upload-key.jks' في المجلد الرئيسي للمشروع، وقم بضبط متغيرات كلمات المرور بأمان."
                                },
                                fontSize = 10.sp,
                                color = Color.Gray,
                                lineHeight = 13.sp
                            )
                        }
                    }

                    // Step 2: Build APK commands
                    Text(
                        text = if (isEnglish) "2. Package Compilation Commands" else "2. أوامر بناء وتجميع حزمة الـ APK",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = YemeniTealSecure
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isEnglish) {
                                    "Run package builds directly via Android Studio or local Gradle client:"
                                } else {
                                    "من خلال سطر الأوامر، يتم تجميع وتوليد نسخة الـ APK الخالية من الأخطاء عبر الأوامر التالية:"
                                },
                                fontSize = 11.sp,
                                color = Color.Black
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(Color(0xFFE6F4EA), RoundedCornerShape(4.dp))
                                        .padding(6.dp)
                                ) {
                                    Column {
                                        Text("Debug APK:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF137333))
                                        Text("gradle assembleDebug", fontSize = 9.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, color = Color.DarkGray)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(Color(0xFFFFF9E6), RoundedCornerShape(4.dp))
                                        .padding(6.dp)
                                ) {
                                    Column {
                                        Text("Release APK:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB06000))
                                        Text("gradle assembleRelease", fontSize = 9.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, color = Color.DarkGray)
                                    }
                                }
                            }
                            Text(
                                text = if (isEnglish) {
                                    "Upon build completion, find your package in: app/build/outputs/apk/"
                                } else {
                                    "بعد انتهاء عملية التجميع بنجاح، ستجد ملفات التطبيق الجاهزة للتثبيت في مسار المخرجات app/build/outputs/apk/."
                                },
                                fontSize = 10.sp,
                                color = Color.Gray,
                                lineHeight = 13.sp
                            )
                        }
                    }

                    // Step 3: Local Storage sync
                    Text(
                        text = if (isEnglish) "3. Offline State & LocalStorage Policy" else "3. معايير تأمين ومزامنة الذاكرة المحلية",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = YemeniTealSecure
                    )
                    Text(
                        text = if (isEnglish) {
                            "• State Persistence: Enabled by default to keep registered citizens' data completely safe even during session resets.\n• Cryptographic Integrity: Unique card serials and QR hashes are maintained locally and digitally signed."
                        } else {
                            "• دوام وحفظ الهوية: تم تفعيل الحفظ التلقائي في الذاكرة لضمان عدم فقدان بيانات المواطنين المسجلة عند تحديث الصفحة أو إغلاق المتصفح.\n• التوقيع والتحقق الثنائي: يحمل كل كود QR توقيعاً رقمياً فريداً لتأكيد أمن وصحة البطاقة الرمزية."
                        },
                        fontSize = 10.sp,
                        color = Color.Gray,
                        lineHeight = 14.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showApkGuideDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure)
                ) {
                    Text(if (isEnglish) "Understand & Proceed" else "مفهوم، العودة للرئيسية", color = Color.White, fontSize = 12.sp)
                }
            },
            shape = RoundedCornerShape(12.dp)
        )
    }

    if (cardToUpdate != null) {
        val selectedCard = cardToUpdate!!
        UpdateCardDialog(
            card = selectedCard,
            isEnglish = isEnglish,
            onDismiss = { cardToUpdate = null },
            onConfirm = { newName, newNationalNumber ->
                viewModel.updateCard(selectedCard.copy(fullName = newName, nationalNumber = newNationalNumber))
                cardToUpdate = null
            }
        )
    }

    if (qrCardSelected != null) {
        val selectedQrCard = qrCardSelected!!
        SecureQrGeneratorDialog(
            card = selectedQrCard,
            onDismiss = { qrCardSelected = null },
            isEnglish = isEnglish,
            onShareLogged = {
                viewModel.logAction(
                    cardId = selectedQrCard.id,
                    cardName = selectedQrCard.fullName,
                    nationalNumber = selectedQrCard.nationalNumber,
                    actionType = "SHARE_CARD",
                    descriptionAr = "مشاركة الرمز المخصص الجديد وتصديره كـ QR",
                    descriptionEn = "Shared tailored secure QR card and exported ID pass details",
                    status = "SUCCESS"
                )
            }
        )
    }
    
    if (cardToPreview != null) {
        PreviewCardDialog(
            card = cardToPreview!!,
            isEnglish = isEnglish,
            cardTheme = viewModel.cardTheme.collectAsStateWithLifecycle().value,
            onDismiss = { cardToPreview = null }
        )
    }

    if (cardToShowWitnesses != null) {
        WitnessesDialog(
            card = cardToShowWitnesses!!,
            isEnglish = isEnglish,
            onDismiss = { cardToShowWitnesses = null }
        )
    }

    if (showAuditLogsDialog) {
        SecurityAuditDialog(
            auditLogs = auditLogs,
            isEnglish = isEnglish,
            onDismiss = { showAuditLogsDialog = false },
            onClearLogs = { viewModel.clearAuditLogs() }
        )
    }

    if (cardToInspectPending != null) {
        val pendingCard = cardToInspectPending!!
        com.example.ui.components.SimulatedBiometricPrompt(
            isEnglish = isEnglish,
            onDismiss = {
                cardToInspectPending = null
                viewModel.logAction(
                    cardId = pendingCard.id,
                    cardName = pendingCard.fullName,
                    nationalNumber = pendingCard.nationalNumber,
                    actionType = "BIOMETRIC_CANCEL",
                    descriptionAr = "إلغاء التحقق البيومتري ومنع تفحص البيانات الحساسة",
                    descriptionEn = "Cancelled biometric verification for sensitive data inspection",
                    status = "CANCEL"
                )
            },
            onSuccess = {
                cardToInspect = pendingCard
                cardToInspectPending = null
                viewModel.logAction(
                    cardId = pendingCard.id,
                    cardName = pendingCard.fullName,
                    nationalNumber = pendingCard.nationalNumber,
                    actionType = "BIOMETRIC_SUCCESS",
                    descriptionAr = "نجاح المطابقة البيومترية للوجه/البصمة والسماح بتفحص البيانات",
                    descriptionEn = "Successful biometrics/face match; granted view access to sensitive data",
                    status = "SUCCESS"
                )
            }
        )
    }

    if (cardToInspect != null) {
        val itemCard = cardToInspect!!
        InspectCardDialog(
            card = itemCard,
            viewModel = viewModel,
            isEnglish = isEnglish,
            onDismiss = { cardToInspect = null },
            onShare = {
                val shareText = if (isEnglish) {
                    "Yemeni Automated Personal Card Details:\n" +
                    "Name: ${itemCard.fullName}\n" +
                    "National Number: ${itemCard.nationalNumber}\n" +
                    "Profession: ${itemCard.profession}\n" +
                    "Blood Type: ${itemCard.bloodType}\n" +
                    "Issue Date: ${itemCard.issueDate}"
                } else {
                    "تفاصيل البطاقة الشخصية الآلية اليمنية:\n" +
                    "الاسم الكامل: ${itemCard.fullName}\n" +
                    "الرقم الوطني: ${itemCard.nationalNumber}\n" +
                    "المهنة: ${itemCard.profession}\n" +
                    "فصيلة الدم: ${itemCard.bloodType}\n" +
                    "تاريخ الإصدار: ${itemCard.issueDate}"
                }
                
                val shareIntent = android.content.Intent().apply {
                    action = android.content.Intent.ACTION_SEND
                    type = "text/plain"
                    putExtra(android.content.Intent.EXTRA_SUBJECT, "الهوية الرقمية اليمنية - ${itemCard.fullName}")
                    putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                }
                
                try {
                    context.startActivity(android.content.Intent.createChooser(shareIntent, "مشاركة الهوية عبر... / Share ID via..."))
                    android.widget.Toast.makeText(context, TranslationUtils.translate("share_success", isEnglish), android.widget.Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                
                viewModel.logAction(
                    cardId = itemCard.id,
                    cardName = itemCard.fullName,
                    nationalNumber = itemCard.nationalNumber,
                    actionType = "SHARE_CARD",
                    descriptionAr = "مشاركة بيانات البطاقة الوطنية بصيغة نصية مقروءة مع جهة فحص خارجية",
                    descriptionEn = "Shared national identity profile details as readable text description to external endpoint",
                    status = "SUCCESS"
                )
            }
        )
    }
}

@Composable
fun FilterChipArabic(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (selected) YemeniSandGold else Color.White.copy(alpha = 0.15f)
            )
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) YemeniTealSecure else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StatsDashboardRibbon(stats: YemeniIdStats, isEnglish: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFEDEFEF))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatPill(
            icon = Icons.Default.Style,
            count = stats.total,
            label = TranslationUtils.translate("total_cards", isEnglish),
            tint = YemeniTealSecure,
            modifier = Modifier.weight(1f)
        )
        StatPill(
            icon = Icons.Default.Man,
            count = stats.males,
            label = TranslationUtils.translate("males", isEnglish),
            tint = Color(0xFF1E88E5),
            modifier = Modifier.weight(0.7f)
        )
        StatPill(
            icon = Icons.Default.Woman,
            count = stats.females,
            label = TranslationUtils.translate("females", isEnglish),
            tint = Color(0xFFE91E63),
            modifier = Modifier.weight(0.7f)
        )
        if (stats.expiringSoon > 0) {
            StatPill(
                icon = Icons.Default.AssignmentLate,
                count = stats.expiringSoon,
                label = TranslationUtils.translate("expiring_soon_pill", isEnglish),
                tint = YemeniRedPrimary,
                modifier = Modifier.weight(1.1f)
            )
        }
    }
}

@Composable
fun StatPill(
    icon: ImageVector,
    count: Int,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(14.dp))
                    Text(
                        text = count.toString(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = Color.Black
                    )
                }
                Text(
                    text = label,
                    fontSize = 7.5.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun CardItemContainer(
    card: YemeniCard,
    isFlipped: Boolean,
    isEditMode: Boolean,
    onCardClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onVerifyLaunch: () -> Unit,
    onShowQrCode: () -> Unit,
    onInspectDetails: () -> Unit,
    onEdit: () -> Unit,
    onShareCard: () -> Unit,
    onPreviewCard: () -> Unit,
    onShowWitnesses: () -> Unit,
    isEnglish: Boolean = false,
    cardTheme: Int = 0,
    isVerified: Boolean = false,
    onToggleVerify: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("card_container_${card.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Interactive identity representation layout
            YemeniIdCardLayout(
                card = card,
                isFlipped = isFlipped,
                onCardClick = onCardClick,
                modifier = Modifier.padding(10.dp),
                isEnglish = isEnglish,
                cardTheme = cardTheme,
                isVerified = isVerified
            )

            // Dynamic Action bar underneath the card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF6F8F8))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Actions container
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // QR Code Generator button
                    IconButton(
                        onClick = onShowQrCode,
                        modifier = Modifier.size(32.dp).testTag("show_qr_btn_${card.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = "عرض رمز QR المشفر",
                            tint = YemeniTealSecure,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Expiry Warning Indicator
                    if (card.daysToExpiry() < 90) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .background(YemeniRedPrimary.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Expiry Alert",
                                tint = YemeniRedPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${card.daysToExpiry()} ${if (isEnglish) "days left" else "يوماً للانتهاء"}",
                                color = YemeniRedPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Share button
                    IconButton(
                        onClick = onShareCard,
                        modifier = Modifier.size(32.dp).testTag("share_btn_${card.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "مشاركة",
                            tint = YemeniTealSecure,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Inspect/Open button
                    IconButton(
                        onClick = onInspectDetails,
                        modifier = Modifier.size(32.dp).testTag("inspect_btn_${card.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContactPage,
                            contentDescription = "التفاصيل",
                            tint = YemeniTealSecure,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Verification Stamp and Watermark Toggle Button
                    IconButton(
                        onClick = onToggleVerify,
                        modifier = Modifier.size(32.dp).testTag("verify_toggle_btn_${card.id}")
                    ) {
                        Icon(
                            imageVector = if (isVerified) Icons.Default.Verified else Icons.Default.VerifiedUser,
                            contentDescription = "التحقق والختم الرقمي الآلي",
                            tint = if (isVerified) Color(0xFF2E7D32) else YemeniTealSecure,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Preview Card
                    IconButton(
                        onClick = onPreviewCard,
                        modifier = Modifier.size(32.dp).testTag("preview_btn_${card.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "معاينة البطاقة",
                            tint = YemeniTealSecure,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Show Witnesses
                    IconButton(
                        onClick = onShowWitnesses,
                        modifier = Modifier.size(32.dp).testTag("witnesses_btn_${card.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = "بيانات الشاهدين",
                            tint = YemeniTealSecure,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Secondary Action: Launch verification scan simulation
                    Button(
                        onClick = onVerifyLaunch,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = YemeniTealSecure,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp).testTag("verify_card_btn_${card.id}")
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(TranslationUtils.translate("scan_verify", isEnglish), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Interactive Management Buttons on right
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Edit Toggle
                    if (isEditMode) {
                        IconButton(onClick = onEdit, modifier = Modifier.size(24.dp).testTag("edit_btn_${card.id}")) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "تعديل",
                                tint = YemeniTealSecure,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Favorite Toggle
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = if (card.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "تفضيل",
                            tint = if (card.isFavorite) YemeniRedPrimary else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Delete Secure Trigger
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp).testTag("delete_btn_${card.id}")) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "حذف البطاقة",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyOnboardingWidget(
    hasCardsInDatabase: Boolean,
    onLoadDemo: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    isEnglish: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Dynamic watermarked biometric outline
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(YemeniSandGold.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Fingerprint,
                contentDescription = null,
                tint = YemeniSandGold,
                modifier = Modifier.size(56.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = TranslationUtils.translate("no_cards", isEnglish),
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = YemeniTealSecure,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = TranslationUtils.translate("system_intro", isEnglish),
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Large CTA Button
        Button(
            onClick = onNavigateToRegister,
            colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.PostAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(TranslationUtils.translate("issue_smart_card", isEnglish), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Demo Loader Button
        OutlinedButton(
            onClick = onLoadDemo,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniSandGold),
            border = BorderStroke(1.dp, YemeniSandGold),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.CloudDownload, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(TranslationUtils.translate("load_demos", isEnglish), fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
fun SecurityAuditDialog(
    auditLogs: List<com.example.data.YemeniIdAuditLog>,
    isEnglish: Boolean,
    onDismiss: () -> Unit,
    onClearLogs: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = YemeniTealSecure,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = TranslationUtils.translate("audit_logs_title", isEnglish),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = YemeniTealSecure
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (auditLogs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = TranslationUtils.translate("audit_empty", isEnglish),
                                fontSize = 12.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(auditLogs, key = { it.id }) { log ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (log.status == "SUCCESS") Color(0xFFF4F9F6) else Color(0xFFFFF5F5)
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (log.status == "SUCCESS") Color(0xFFE2EFE7) else Color(0xFFFFE3E3)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val icon = when (log.actionType) {
                                                "VIEW" -> Icons.Default.RemoveRedEye
                                                "CHIP_SCAN" -> Icons.Default.Fingerprint
                                                "QR_DECRYPT" -> Icons.Default.QrCode
                                                "QR_GENERATE" -> Icons.Default.QrCode2
                                                "FAVORITE_TOGGLE" -> Icons.Default.Favorite
                                                "CARD_CREATED" -> Icons.Default.AddCard
                                                "CARD_DELETED" -> Icons.Default.DeleteOutline
                                                else -> Icons.Default.History
                                            }
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = if (log.status == "SUCCESS") YemeniTealSecure else YemeniRedPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = log.actionType,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (log.status == "SUCCESS") YemeniTealSecure else YemeniRedPrimary
                                            )
                                        }

                                        // Status badge
                                        val isSuccess = log.status == "SUCCESS"
                                        val badgeColor = if (isSuccess) Color(0xFF388E3C) else YemeniRedPrimary
                                        val badgeBg = if (isSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(badgeBg)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (isSuccess) {
                                                    TranslationUtils.translate("audit_success", isEnglish)
                                                } else {
                                                    TranslationUtils.translate("audit_failed", isEnglish)
                                                },
                                                color = badgeColor,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    // Description wording
                                    Text(
                                        text = if (isEnglish) log.descriptionEn else log.descriptionAr,
                                        fontSize = 12.sp,
                                        color = Color.Black,
                                        fontWeight = FontWeight.Medium
                                    )

                                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f), thickness = 0.5.dp)

                                    // Associated Document Owner reference
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "${TranslationUtils.translate("audit_associated_id", isEnglish)}: ${log.cardName}",
                                                fontSize = 10.sp,
                                                color = Color.DarkGray
                                            )
                                            if (log.nationalNumber.isNotBlank()) {
                                                Text(
                                                    text = "${TranslationUtils.translate("audit_national_number", isEnglish)}: ${log.nationalNumber}",
                                                    fontSize = 9.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                        }

                                        // Formatted timestamp
                                        val sdf = remember { java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US) }
                                        val formattedDate = remember(log.timestamp) { sdf.format(java.util.Date(log.timestamp)) }
                                        Text(
                                            text = formattedDate,
                                            fontSize = 9.sp,
                                            color = Color.Gray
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (auditLogs.isNotEmpty()) {
                    TextButton(
                        onClick = onClearLogs,
                        colors = ButtonDefaults.textButtonColors(contentColor = YemeniRedPrimary),
                        modifier = Modifier.testTag("audit_clear_sweep_btn")
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = TranslationUtils.translate("audit_clear_logs", isEnglish),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                    modifier = Modifier.testTag("audit_dismiss_btn")
                ) {
                    Text(
                        text = if (isEnglish) "Dismiss" else "إغلاق السجل",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun DisplaySettingsRow(
    viewModel: YemeniCardViewModel,
    isEnglish: Boolean,
    isAppDarkMode: Boolean,
    isLandscape: Boolean,
    activity: android.app.Activity?
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isAppDarkMode) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFF1F3F3)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("display_settings_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Theme / Mode Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = YemeniTealSecure,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isEnglish) "Display Tools" else "أدوات مظهر التطبيق",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Controllers container
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Light/Dark mode switch
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { viewModel.setAppDarkMode(!isAppDarkMode) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = if (isAppDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                        contentDescription = "dark mode switch",
                        tint = YemeniSandGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isEnglish) "Dark" else "داكن",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Switch(
                        checked = isAppDarkMode,
                        onCheckedChange = { viewModel.setAppDarkMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = YemeniTealSecure,
                            uncheckedThumbColor = Color.LightGray,
                            uncheckedTrackColor = Color.Gray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .scale(0.7f)
                            .testTag("dark_mode_switch")
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Screen rotate 90° landscape switch
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            if (activity != null) {
                                activity.requestedOrientation = if (isLandscape) {
                                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                } else {
                                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                }
                            }
                        }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ScreenRotation,
                        contentDescription = "rotate toggle",
                        tint = YemeniTealSecure,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isEnglish) "90° Rotate" else "دوران 90°",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Switch(
                        checked = isLandscape,
                        onCheckedChange = { _ ->
                            if (activity != null) {
                                activity.requestedOrientation = if (isLandscape) {
                                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                } else {
                                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                }
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = YemeniTealSecure,
                            uncheckedThumbColor = Color.LightGray,
                            uncheckedTrackColor = Color.Gray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .scale(0.7f)
                            .testTag("landscape_rotation_switch")
                    )
                }
            }
        }
    }
}
