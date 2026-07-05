package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.Bitmap
import android.graphics.Canvas
import android.provider.MediaStore
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.geometry.Rect
import androidx.core.view.drawToBitmap
import com.example.data.YemeniCard
import com.example.ui.YemeniCardViewModel
import com.example.ui.components.YemeniIdCardLayout
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import com.example.BuildConfig

@Composable
fun CloudCardScreen(
    viewModel: YemeniCardViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEnglish by viewModel.isEnglish.collectAsState()
    val cardTheme by viewModel.cardTheme.collectAsState()
    val firebaseEmail by viewModel.firebaseEmail.collectAsState()
    val firestoreCard by viewModel.firestoreCard.collectAsState()
    val firestoreLoading by viewModel.firestoreLoading.collectAsState()
    val firestoreError by viewModel.firestoreError.collectAsState()

    var isCardFlipped by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val view = LocalView.current
    var cardBounds by remember { mutableStateOf<Rect?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val baos = java.io.ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos)
            val bytes = baos.toByteArray()
            val base64String = android.util.Base64.encodeToString(bytes, android.util.Base64.DEFAULT)

            val currentCard = firestoreCard
            if (currentCard != null) {
                val updatedCard = currentCard.copy(customPhotoPath = base64String)
                viewModel.saveCardToFirestore(firebaseEmail, updatedCard) { success ->
                    if (success) {
                        viewModel.fetchCardFromFirestore(firebaseEmail)
                        Toast.makeText(
                            context,
                            TranslationUtils.translate("firestore_selfie_success", isEnglish),
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(
                            context,
                            TranslationUtils.translate("firestore_selfie_error", isEnglish),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    LaunchedEffect(firebaseEmail) {
        if (firebaseEmail.isNotEmpty()) {
            viewModel.fetchCardFromFirestore(firebaseEmail)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Description
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = YemeniTealSecure.copy(alpha = 0.05f)
                ),
                border = BorderStroke(1.dp, YemeniTealSecure.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudQueue,
                        contentDescription = null,
                        tint = YemeniTealSecure,
                        modifier = Modifier.size(32.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = TranslationUtils.translate("firestore_card_title", isEnglish),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = YemeniTealSecure
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = TranslationUtils.translate("firestore_card_desc", isEnglish),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            val isOfflineMode by viewModel.isOfflineMode.collectAsState()

            // Advanced Simulated Offline / IndexedDB Caching Controller
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isOfflineMode) Color(0xFFFFECE5) else Color(0xFFF0FDF4)
                ),
                border = BorderStroke(1.dp, if (isOfflineMode) Color(0xFFFFC5B5) else Color(0xFFBBF7D0)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("indexeddb_offline_controller")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isOfflineMode) Icons.Default.CloudOff else Icons.Default.CloudQueue,
                            contentDescription = null,
                            tint = if (isOfflineMode) Color(0xFFD84315) else Color(0xFF16A34A),
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = TranslationUtils.translate("indexeddb_offline_sim", isEnglish),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isOfflineMode) Color(0xFFBF360C) else Color(0xFF15803D)
                            )
                            Text(
                                text = if (isOfflineMode) {
                                    TranslationUtils.translate("indexeddb_offline_status", isEnglish)
                                } else {
                                    TranslationUtils.translate("indexeddb_online_status", isEnglish)
                                },
                                fontSize = 10.sp,
                                color = if (isOfflineMode) Color(0xFFD84315).copy(alpha = 0.8f) else Color(0xFF16A34A).copy(alpha = 0.8f),
                                lineHeight = 13.sp
                            )
                        }
                        Switch(
                            checked = isOfflineMode,
                            onCheckedChange = { viewModel.toggleOfflineMode() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFFD84315),
                                uncheckedThumbColor = YemeniTealSecure,
                                uncheckedTrackColor = Color.LightGray
                            ),
                            modifier = Modifier.testTag("indexeddb_offline_switch")
                        )
                    }

                    // Security alert banner for local storage encrypted mode
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isOfflineMode) Color(0xFFBF360C).copy(alpha = 0.05f) else Color(0xFF15803D).copy(alpha = 0.05f))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isOfflineMode) Color(0xFFD84315) else Color(0xFF16A34A),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isEnglish) {
                                "Secure simple XOR encryption cipher applied to stored local ID values."
                            } else {
                                "تم تشفير بيانات الهوية محلياً بتشفير XOR المتقدم لمنع التجسس وقراءة تفاصيل البطاقة دون اتصال."
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isOfflineMode) Color(0xFFBF360C) else Color(0xFF15803D),
                            lineHeight = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Error Message Banner
            if (firestoreError != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = YemeniRedPrimary.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(1.dp, YemeniRedPrimary.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = YemeniRedPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = firestoreError ?: "",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.fetchCardFromFirestore(firebaseEmail) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Retry",
                                tint = YemeniTealSecure,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Content Display States
            when {
                firestoreLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            color = YemeniTealSecure,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = TranslationUtils.translate("firestore_fetch_loading", isEnglish),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = YemeniTealSecure,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                firestoreCard != null -> {
                    val card = firestoreCard!!

                    // 1. The Interactive 3D Card
                    YemeniIdCardLayout(
                        card = card,
                        isFlipped = isCardFlipped,
                        onCardClick = { isCardFlipped = !isCardFlipped },
                        isEnglish = isEnglish,
                        cardTheme = cardTheme,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coordinates ->
                                cardBounds = coordinates.boundsInWindow()
                            }
                            .testTag("firestore_id_card_view")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // 1.5. Responsive Sync & Offline Caching Indicator Badges
                    if (isOfflineMode) {
                        Surface(
                            color = Color(0xFFFFECE5),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFFFC5B5)),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OfflineBolt,
                                    contentDescription = null,
                                    tint = Color(0xFFD84315),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = TranslationUtils.translate("indexeddb_cached_badge", isEnglish),
                                    color = Color(0xFFBF360C),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = Color(0xFFF0FDF4),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = null,
                                    tint = Color(0xFF16A34A),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isEnglish) "Live Sync Protected" else "مزامنة سحابية نشطة مع الكاش",
                                    color = Color(0xFF15803D),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // 2. Action Toolbar (Sync / Refresh representation)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${TranslationUtils.translate("firebase_logged_in_as", isEnglish)}: $firebaseEmail",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )

                        TextButton(
                            onClick = {
                                viewModel.fetchCardFromFirestore(firebaseEmail)
                                Toast.makeText(
                                    context,
                                    if (isEnglish) "Refreshed from Firestore!" else "تم التحديث السحابي بنجاح!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = YemeniTealSecure)
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isEnglish) "Sync Cloud" else "تحديث البيانات", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        
                        // New Download Button
                        TextButton(
                            onClick = {
                                cardBounds?.let { bounds ->
                                    val bitmap = view.drawToBitmap()
                                    val croppedBitmap = Bitmap.createBitmap(
                                        bitmap,
                                        bounds.left.toInt().coerceAtLeast(0),
                                        bounds.top.toInt().coerceAtLeast(0),
                                        bounds.width.toInt().coerceAtMost(bitmap.width - bounds.left.toInt()),
                                        bounds.height.toInt().coerceAtMost(bitmap.height - bounds.top.toInt())
                                    )
                                    
                                    val resolver = context.contentResolver
                                    val contentValues = android.content.ContentValues().apply {
                                        put(MediaStore.Images.Media.DISPLAY_NAME, "YemeniID_${System.currentTimeMillis()}.png")
                                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                                    }
                                    
                                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                                    uri?.let {
                                        resolver.openOutputStream(it)?.use { outputStream ->
                                            croppedBitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                                        }
                                        Toast.makeText(context, if (isEnglish) "Card saved to gallery!" else "تم حفظ البطاقة في المعرض!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = YemeniTealSecure)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isEnglish) "Download" else "تنزيل", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // New Upload to pCloud Button
                        TextButton(
                            onClick = {
                                cardBounds?.let { bounds ->
                                    val bitmap = view.drawToBitmap()
                                    val croppedBitmap = Bitmap.createBitmap(
                                        bitmap,
                                        bounds.left.toInt().coerceAtLeast(0),
                                        bounds.top.toInt().coerceAtLeast(0),
                                        bounds.width.toInt().coerceAtMost(bitmap.width - bounds.left.toInt()),
                                        bounds.height.toInt().coerceAtMost(bitmap.height - bounds.top.toInt())
                                    )

                                    val file = java.io.File(context.cacheDir, "YemeniID_${System.currentTimeMillis()}.png")
                                    file.outputStream().use { outputStream ->
                                        croppedBitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                                    }

                                    coroutineScope.launch {
                                        try {
                                            val token = BuildConfig.PCLOUD_ACCESS_TOKEN
                                            if (token.isEmpty()) {
                                                Toast.makeText(context, "يرجى إضافة PCLOUD_ACCESS_TOKEN في إعدادات الأمان.", Toast.LENGTH_LONG).show()
                                                return@launch
                                            }
                                            
                                            val apiService = retrofit2.Retrofit.Builder()
                                                .baseUrl("https://api.pcloud.com/")
                                                .addConverterFactory(retrofit2.converter.moshi.MoshiConverterFactory.create())
                                                .build()
                                                .create(com.example.data.pcloud.PCloudApiService::class.java)
                                            
                                            val repository = com.example.data.pcloud.PCloudRepository(apiService)
                                            val response = repository.uploadFile(token, file, "/YemeniIDCards")
                                            
                                            Toast.makeText(context, "تم الرفع بنجاح! File ID: ${response.fileid}", Toast.LENGTH_LONG).show()
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "فشل الرفع: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = YemeniTealSecure)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isEnglish) "pCloud Upload" else "الرفع إلى pCloud", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Selfie Capture Action Button with nice padding and high-contrast Material 3 style
                    Button(
                        onClick = {
                            try {
                                cameraLauncher.launch(null)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Camera launch failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = YemeniSandGold,
                            contentColor = YemeniTealSecure
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("firestore_take_selfie_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = TranslationUtils.translate("firestore_take_selfie", isEnglish),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = TranslationUtils.translate("firestore_take_selfie", isEnglish),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    // 3. Structured Data Breakdown (Name, National ID, Birthdate)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isEnglish) "Verified Cloud Register" else "بيانات السجل الشخصي السحابية",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = YemeniTealSecure,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )

                            // Name Row
                            CloudDataRow(
                                label = if (isEnglish) "Full Name" else "الاسم الكامل",
                                value = card.fullName,
                                icon = Icons.Default.Person,
                                isEnglish = isEnglish
                            )

                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                            // National Number Row
                            CloudDataRow(
                                label = if (isEnglish) "National ID Number" else "الرقم الوطني الفدرالي",
                                value = card.nationalNumber,
                                icon = Icons.Default.Badge,
                                highlightColor = YemeniRedPrimary,
                                isEnglish = isEnglish
                            )

                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                            // Birth Date Row
                            CloudDataRow(
                                label = if (isEnglish) "Date of Birth" else "تاريخ الميلاد",
                                value = card.dateOfBirth,
                                icon = Icons.Default.Cake,
                                isEnglish = isEnglish
                            )

                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                            // Place of birth Row
                            CloudDataRow(
                                label = if (isEnglish) "Place of Birth" else "مكان الميلاد",
                                value = if (isEnglish) {
                                    if (card.uzlahOfBirth.isNotBlank()) "${TranslationUtils.getEnglishGovernorate(card.placeOfBirth)} / ${TranslationUtils.getEnglishUzlah(card.uzlahOfBirth)}" else TranslationUtils.getEnglishGovernorate(card.placeOfBirth)
                                } else {
                                    if (card.uzlahOfBirth.isNotBlank()) "${card.placeOfBirth} - ${card.uzlahOfBirth}" else card.placeOfBirth
                                },
                                icon = Icons.Default.LocationOn,
                                isEnglish = isEnglish
                            )

                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                            // Mother Name Row
                            CloudDataRow(
                                label = if (isEnglish) "Mother's Name" else "اسم الأم",
                                value = card.motherName,
                                icon = Icons.Default.Female,
                                isEnglish = isEnglish
                            )

                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                            // Profession Row
                            CloudDataRow(
                                label = if (isEnglish) "Profession" else "المهنة الرسمية",
                                value = card.profession,
                                icon = Icons.Default.Work,
                                isEnglish = isEnglish
                            )
                        }
                    }
                }

                else -> {
                    // Empty state - Offer to generate dynamic cloud card
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .background(YemeniTealSecure.copy(alpha = 0.1f), RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContactPage,
                                    contentDescription = null,
                                    tint = YemeniTealSecure,
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Text(
                                text = TranslationUtils.translate("firestore_no_card", isEnglish),
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                            )

                            Button(
                                onClick = {
                                    val newCard = generateCloudCardForUser(firebaseEmail)
                                    viewModel.saveCardToFirestore(firebaseEmail, newCard) { success ->
                                        if (success) {
                                            viewModel.fetchCardFromFirestore(firebaseEmail)
                                            Toast.makeText(context, if (isEnglish) "Cloud Card Issued successfully!" else "تم بحمد الله إصدار بطاقتك الشخصية فدرالياً!", Toast.LENGTH_LONG).show()
                                        } else {
                                            Toast.makeText(context, if (isEnglish) "Database connection error." else "عذراً، فشل الاتصال بالمخدم السحابي.", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = YemeniTealSecure,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("firestore_issue_card_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Text(
                                        text = TranslationUtils.translate("firestore_create_btn", isEnglish),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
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

@Composable
fun CloudDataRow(
    label: String,
    value: String,
    icon: ImageVector,
    highlightColor: Color? = null,
    isEnglish: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(
                    (highlightColor ?: YemeniTealSecure).copy(alpha = 0.1f),
                    RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = highlightColor ?: YemeniTealSecure,
                modifier = Modifier.size(16.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = highlightColor ?: MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

fun generateCloudCardForUser(email: String): YemeniCard {
    val cleanEmail = email.trim()
    val namePart = cleanEmail.substringBefore("@")
        .replace(".", " ")
        .replace("_", " ")
        .split(" ")
        .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
    
    val arabicFullName = if (cleanEmail.contains("almazeengalab")) {
         "سياف هائل علي المازني"
    } else {
         "صالح عمر البشيري اليماني"
    }
    
    // Generate deterministic values based on email hash so they are persistent
    val absHash = Math.abs(cleanEmail.hashCode())
    val nationalIdDigits = (absHash % 90000000) + 10000000 // 8 stable digits
    val nationalId = "201$nationalIdDigits" // 11-digit stable national ID
    
    val serialDigits = (absHash % 900000) + 100000
    val serial = "A$serialDigits"

    return YemeniCard(
        id = 9991,
        nationalNumber = nationalId,
        fullName = arabicFullName,
        motherName = "رحمة أحمد عبد القادر",
        gender = "ذكر",
        bloodType = "O+",
        dateOfBirth = "1994-08-16",
        placeOfBirth = "صنعاء",
        disabilityType = "",
        maritalStatus = "أعزب",
        profession = "أخصائي حوسبة ونظم وطنية",
        issueDate = "2024-11-20",
        expiryDate = "2034-11-20",
        issuePlace = "مصلحة الأحوال المدنية والسجل المدني - تعز",
        cardSerial = serial,
        address = "صنعاء، حي حدة، شارع العشرين",
        avatarPresetIndex = 2,
        isFavorite = true,
        signatureData = "10,50;20,45;30,40;40,38;50,39;60,45;70,55;85,63N25,65;35,60;45,55;55,50;65,48"
    )
}
