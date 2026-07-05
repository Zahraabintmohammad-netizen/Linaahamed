package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.widget.Toast
import android.content.Intent
import android.net.Uri
import org.json.JSONObject
import android.util.Log
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.asImageBitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.Bitmap
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import android.content.Context
import coil.compose.AsyncImage
import androidx.compose.ui.platform.LocalContext
import com.example.data.YemeniCard
import com.example.ui.components.YemeniIdCardLayout
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.draw.scale
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.YemeniCardViewModel
import com.example.ui.components.PresetAvatarRenderer
import com.example.ui.theme.YemeniGoldLight
import com.example.ui.theme.YemeniRedPrimary
import com.example.ui.theme.YemeniSandGold
import com.example.ui.theme.YemeniTealSecure
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onSizeChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardScreen(
    viewModel: YemeniCardViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formErrors by viewModel.formErrors.collectAsStateWithLifecycle()
    val isEnglish by viewModel.isEnglish.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    // Form Field States
    val context = LocalContext.current
    // Browser localStorage API adapter for persistent state across steps
    val localStorage = remember {
        object {
            private val prefs = context.getSharedPreferences("add_card_form_draft", android.content.Context.MODE_PRIVATE)
            fun setItem(key: String, value: String?) { prefs.edit().putString(key, value).apply() }
            fun setItem(key: String, value: Int) { prefs.edit().putInt(key, value).apply() }
            fun setItem(key: String, value: Boolean) { prefs.edit().putBoolean(key, value).apply() }
            fun getItem(key: String, default: String): String = prefs.getString(key, default) ?: default
            fun getItemNullable(key: String, default: String?): String? = prefs.getString(key, default)
            fun getInt(key: String, default: Int): Int = prefs.getInt(key, default)
            fun getBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)
            fun clear() { prefs.edit().clear().apply() }
        }
    }
    
    var capturedImagePath by remember { mutableStateOf<String?>(localStorage.getItemNullable("capturedImagePath", null)) }
    var showImagePickerMenu by remember { mutableStateOf(false) }

    var tempPhotoUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var tempPhotoPath by remember { mutableStateOf<String?>(null) }

    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            tempPhotoPath?.let { path ->
                capturedImagePath = path
            }
        }
    }

    val launchCamera = {
        try {
            val file = File(context.filesDir, "avatar_capture_${System.currentTimeMillis()}.jpg")
            val authority = "${context.packageName}.fileprovider"
            val uri = androidx.core.content.FileProvider.getUriForFile(context, authority, file)
            tempPhotoUri = uri
            tempPhotoPath = file.absolutePath
            takePhotoLauncher.launch(uri)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { u ->
            coroutineScope.launch {
                val inputStream = context.contentResolver.openInputStream(u)
                val file = File(context.filesDir, "avatar_${System.currentTimeMillis()}.png")
                inputStream?.use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                capturedImagePath = file.absolutePath
            }
        }
    }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCamera()
        }
    }

    val onCameraTrigger = {
        val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            launchCamera()
        } else {
            permissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }
    
    
    var genderExpanded by remember { mutableStateOf(false) }
    var bloodTypeExpanded by remember { mutableStateOf(false) }
    var maritalStatusExpanded by remember { mutableStateOf(false) }
    var nationalityExpanded by remember { mutableStateOf(false) }
    var motherNationalityExpanded by remember { mutableStateOf(false) }
    var educationalStatusExpanded by remember { mutableStateOf(false) }

    var currentStep by remember { mutableIntStateOf(1) }
    var nationality by remember { mutableStateOf(localStorage.getItem("nationality", "يمني")) }
    var motherNationality by remember { mutableStateOf(localStorage.getItem("motherNationality", "يمنية")) }
    var qualification by remember { mutableStateOf(localStorage.getItemNullable("qualification", "") ?: "") }
    var educationalStatus by remember { mutableStateOf(localStorage.getItemNullable("educationalStatus", "") ?: "") }
    var phoneNumber by remember { mutableStateOf(localStorage.getItemNullable("phoneNumber", "") ?: "") }
    var addressCountry by remember { mutableStateOf(localStorage.getItem("addressCountry", "اليمن")) }
    var addressGovernorate by remember { mutableStateOf(localStorage.getItemNullable("addressGovernorate", "") ?: "") }
    var addressDistrict by remember { mutableStateOf(localStorage.getItemNullable("addressDistrict", "") ?: "") }
    var addressUzlah by remember { mutableStateOf(localStorage.getItemNullable("addressUzlah", "") ?: "") }

    var nationalNumber by remember { mutableStateOf(localStorage.getItemNullable("nationalNumber", "") ?: "") }

    var fullName by remember { mutableStateOf(localStorage.getItemNullable("fullName", "") ?: "") }
    var motherName by remember { mutableStateOf(localStorage.getItemNullable("motherName", "") ?: "") }

    var cardSerialError by remember { mutableStateOf<String?>(null) }
    var nationalNumberError by remember { mutableStateOf<String?>(null) }
    var fullNameError by remember { mutableStateOf<String?>(null) }
    var motherNameError by remember { mutableStateOf<String?>(null) }
    var dateOfBirthError by remember { mutableStateOf<String?>(null) }

    var gender by remember { mutableStateOf(localStorage.getItem("gender", "ذكر")) }
    var bloodType by remember { mutableStateOf(localStorage.getItem("bloodType", "O+")) }
    var dateOfBirth by remember { mutableStateOf(localStorage.getItem("dateOfBirth", "1995-01-01")) }
    var placeOfBirth by remember { mutableStateOf(localStorage.getItem("placeOfBirth", "صنعاء")) }
    var uzlahOfBirth by remember { mutableStateOf(localStorage.getItem("uzlahOfBirth", "همدان")) }
    var birthCountry by remember { mutableStateOf(localStorage.getItem("birthCountry", "اليمن")) }
    var birthGovernorate by remember { mutableStateOf(localStorage.getItem("birthGovernorate", "صنعاء")) }
    var birthDistrict by remember { mutableStateOf(localStorage.getItem("birthDistrict", "همدان")) }
    var birthUzlah by remember { mutableStateOf(localStorage.getItem("birthUzlah", "بني مكرم")) }
    var subProfession by remember { mutableStateOf(localStorage.getItem("subProfession", "برمجيات")) }
    var showUzlahOnCard by remember { mutableStateOf(localStorage.getBoolean("showUzlahOnCard", true)) }
    var disabilityType by remember { mutableStateOf(localStorage.getItem("disabilityType", "لا يوجد")) }
    var disabilityExpanded by remember { mutableStateOf(false) }
    var maritalStatus by remember { mutableStateOf(localStorage.getItem("maritalStatus", "أعزب")) }
    var profession by remember { mutableStateOf(localStorage.getItem("profession", "مهندس / مهندسة")) }
    var religion by remember { mutableStateOf(localStorage.getItem("religion", "مسلم")) }
    var religionExpanded by remember { mutableStateOf(false) }
    var issueDate by remember { mutableStateOf(localStorage.getItem("issueDate", "2026-06-12")) }
    var expiryDate by remember { mutableStateOf(localStorage.getItem("expiryDate", "2036-06-12")) } // auto calculated
    var issuePlace by remember { mutableStateOf(localStorage.getItem("issuePlace", "مركز مصلحة الأحوال المدنية بمحافظة صنعاء")) }
    var cardSerial by remember { mutableStateOf(localStorage.getItemNullable("cardSerial", "") ?: "") }
    val todayDateStr = remember { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()) }
    var applicationDate by remember { mutableStateOf(localStorage.getItemNullable("applicationDate", todayDateStr) ?: todayDateStr) }
    var address by remember { mutableStateOf(localStorage.getItem("address", "الجمهورية اليمنية، صنعاء")) }
    var avatarPresetIndex by remember { mutableStateOf(localStorage.getInt("avatarPresetIndex", 0)) }

    var witness1Name by remember { mutableStateOf(localStorage.getItemNullable("witness1Name", "") ?: "") }
    var witness1Id by remember { mutableStateOf(localStorage.getItemNullable("witness1Id", "") ?: "") }
    var witness1Phone by remember { mutableStateOf(localStorage.getItemNullable("witness1Phone", "") ?: "") }
    var witness2Name by remember { mutableStateOf(localStorage.getItemNullable("witness2Name", "") ?: "") }
    var witness2Id by remember { mutableStateOf(localStorage.getItemNullable("witness2Id", "") ?: "") }
    var witness2Phone by remember { mutableStateOf(localStorage.getItemNullable("witness2Phone", "") ?: "") }

    var fpRightThumb by remember { mutableStateOf(localStorage.getItemNullable("fpRightThumb", "") ?: "") }
    var fpRightIndex by remember { mutableStateOf(localStorage.getItemNullable("fpRightIndex", "") ?: "") }
    var fpLeftThumb by remember { mutableStateOf(localStorage.getItemNullable("fpLeftThumb", "") ?: "") }
    var fpLeftIndex by remember { mutableStateOf(localStorage.getItemNullable("fpLeftIndex", "") ?: "") }

    var activeFpScannerKey by remember { mutableStateOf<String?>(null) }
    var activeFpScannerLabel by remember { mutableStateOf("") }
    var activeFpScannerProgress by remember { mutableStateOf(0f) }

    var birthCountryExpanded by remember { mutableStateOf(false) }
    var birthGovernorateExpanded by remember { mutableStateOf(false) }
    var birthDistrictExpanded by remember { mutableStateOf(false) }
    var birthUzlahExpanded by remember { mutableStateOf(false) }
    var addressCountryExpanded by remember { mutableStateOf(false) }
    var addressGovernorateExpanded by remember { mutableStateOf(false) }
    var addressDistrictExpanded by remember { mutableStateOf(false) }
    var addressUzlahExpanded by remember { mutableStateOf(false) }
    
    val birthGovOptions = com.example.data.LocationData.governorates
    val birthDistOptions = com.example.data.LocationData.districtsMap[birthGovernorate] ?: listOf()
    val birthUzlahOptions = com.example.data.LocationData.getUzlahsForDistrict(birthDistrict)
    
    val addressGovOptions = com.example.data.LocationData.governorates
    val addressDistOptions = com.example.data.LocationData.districtsMap[addressGovernorate] ?: listOf()
    val addressUzlahOptions = com.example.data.LocationData.getUzlahsForDistrict(addressDistrict)

    var activeFpScannerSuccess by remember { mutableStateOf(false) }

    var showTooltipForPhoto by remember { mutableStateOf(false) }
    var showClearConfirmationDialog by remember { mutableStateOf(false) }

    var lastAutoSaveTime by remember { mutableStateOf<String?>(null) }
    
    // Ticker that forces an auto-save every 10 seconds and updates lastAutoSaveTime
    LaunchedEffect(Unit) {
        val sdf = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
        lastAutoSaveTime = sdf.format(java.util.Date())
        while (true) {
            kotlinx.coroutines.delay(10000)
            localStorage.setItem("nationalNumber", nationalNumber)
            localStorage.setItem("fullName", fullName)
            localStorage.setItem("motherName", motherName)
            localStorage.setItem("nationality", nationality)
            localStorage.setItem("motherNationality", motherNationality)
            localStorage.setItem("qualification", qualification)
            localStorage.setItem("educationalStatus", educationalStatus)
            localStorage.setItem("phoneNumber", phoneNumber)
            localStorage.setItem("addressCountry", addressCountry)
            localStorage.setItem("addressGovernorate", addressGovernorate)
            localStorage.setItem("addressDistrict", addressDistrict)
            localStorage.setItem("addressUzlah", addressUzlah)
            localStorage.setItem("gender", gender)
            localStorage.setItem("bloodType", bloodType)
            localStorage.setItem("dateOfBirth", dateOfBirth)
            localStorage.setItem("placeOfBirth", placeOfBirth)
            localStorage.setItem("uzlahOfBirth", uzlahOfBirth)
            localStorage.setItem("birthCountry", birthCountry)
            localStorage.setItem("birthGovernorate", birthGovernorate)
            localStorage.setItem("birthDistrict", birthDistrict)
            localStorage.setItem("birthUzlah", birthUzlah)
            localStorage.setItem("subProfession", subProfession)
            localStorage.setItem("showUzlahOnCard", showUzlahOnCard)
            localStorage.setItem("disabilityType", disabilityType)
            localStorage.setItem("maritalStatus", maritalStatus)
            localStorage.setItem("profession", profession)
            localStorage.setItem("religion", religion)
            localStorage.setItem("issueDate", issueDate)
            localStorage.setItem("expiryDate", expiryDate)
            localStorage.setItem("issuePlace", issuePlace)
            localStorage.setItem("cardSerial", cardSerial)
            localStorage.setItem("applicationDate", applicationDate)
            localStorage.setItem("address", address)
            localStorage.setItem("avatarPresetIndex", avatarPresetIndex)
            localStorage.setItem("capturedImagePath", capturedImagePath ?: "")
            localStorage.setItem("witness1Name", witness1Name)
            localStorage.setItem("witness1Id", witness1Id)
            localStorage.setItem("witness1Phone", witness1Phone)
            localStorage.setItem("witness2Name", witness2Name)
            localStorage.setItem("witness2Id", witness2Id)
            localStorage.setItem("witness2Phone", witness2Phone)
            localStorage.setItem("fpRightThumb", fpRightThumb ?: "")
            localStorage.setItem("fpRightIndex", fpRightIndex ?: "")
            localStorage.setItem("fpLeftThumb", fpLeftThumb ?: "")
            localStorage.setItem("fpLeftIndex", fpLeftIndex ?: "")
            
            lastAutoSaveTime = sdf.format(java.util.Date())
        }
    }

    // Auto-save form inputs as the user types (equivalent to local storage auto-save)
    LaunchedEffect(
        nationalNumber, fullName, motherName, gender, bloodType, dateOfBirth,
        placeOfBirth, uzlahOfBirth, disabilityType, maritalStatus, profession, issueDate, expiryDate,
        issuePlace, cardSerial, applicationDate, address, avatarPresetIndex, capturedImagePath,
        birthCountry, birthGovernorate, birthDistrict, birthUzlah, subProfession, showUzlahOnCard,
        witness1Name, witness1Id, witness1Phone, witness2Name, witness2Id, witness2Phone,
        fpRightThumb, fpRightIndex, fpLeftThumb, fpLeftIndex,
        nationality, motherNationality, qualification, educationalStatus, phoneNumber,
        addressCountry, addressGovernorate, addressDistrict, addressUzlah
    ) {
        // Save current input to localStorage mapping
        localStorage.setItem("nationalNumber", nationalNumber)
        localStorage.setItem("fullName", fullName)
        localStorage.setItem("motherName", motherName)
        localStorage.setItem("nationality", nationality)
        localStorage.setItem("motherNationality", motherNationality)
        localStorage.setItem("qualification", qualification)
        localStorage.setItem("educationalStatus", educationalStatus)
        localStorage.setItem("phoneNumber", phoneNumber)
        localStorage.setItem("addressCountry", addressCountry)
        localStorage.setItem("addressGovernorate", addressGovernorate)
        localStorage.setItem("addressDistrict", addressDistrict)
        localStorage.setItem("addressUzlah", addressUzlah)
        localStorage.setItem("gender", gender)
        localStorage.setItem("bloodType", bloodType)
        localStorage.setItem("dateOfBirth", dateOfBirth)
        localStorage.setItem("placeOfBirth", placeOfBirth)
        localStorage.setItem("uzlahOfBirth", uzlahOfBirth)
        localStorage.setItem("birthCountry", birthCountry)
        localStorage.setItem("birthGovernorate", birthGovernorate)
        localStorage.setItem("birthDistrict", birthDistrict)
        localStorage.setItem("birthUzlah", birthUzlah)
        localStorage.setItem("subProfession", subProfession)
        localStorage.setItem("showUzlahOnCard", showUzlahOnCard)
        localStorage.setItem("disabilityType", disabilityType)
        localStorage.setItem("maritalStatus", maritalStatus)
        localStorage.setItem("profession", profession)
        localStorage.setItem("religion", religion)
        localStorage.setItem("disabilityType", disabilityType)
        localStorage.setItem("issueDate", issueDate)
        localStorage.setItem("expiryDate", expiryDate)
        localStorage.setItem("issuePlace", issuePlace)
        localStorage.setItem("cardSerial", cardSerial)
        localStorage.setItem("applicationDate", applicationDate)
        localStorage.setItem("address", address)
        localStorage.setItem("avatarPresetIndex", avatarPresetIndex)
        localStorage.setItem("capturedImagePath", capturedImagePath)
        localStorage.setItem("witness1Name", witness1Name)
        localStorage.setItem("witness1Id", witness1Id)
        localStorage.setItem("witness1Phone", witness1Phone)
        localStorage.setItem("witness2Name", witness2Name)
        localStorage.setItem("witness2Id", witness2Id)
        localStorage.setItem("witness2Phone", witness2Phone)
        localStorage.setItem("fpRightThumb", fpRightThumb)
        localStorage.setItem("fpRightIndex", fpRightIndex)
        localStorage.setItem("fpLeftThumb", fpLeftThumb)
        localStorage.setItem("fpLeftIndex", fpLeftIndex)
    }

    // Signature state
    val signatureStrokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke = remember { mutableStateListOf<Offset>() }
    var signatureCanvasWidth by remember { mutableStateOf(0f) }
    var signatureCanvasHeight by remember { mutableStateOf(0f) }
    var signatureError by remember { mutableStateOf<String?>(null) }

    // Animated Biometric Fingerprints Scanning Simulation
    LaunchedEffect(activeFpScannerKey) {
        val key = activeFpScannerKey
        if (key != null) {
            activeFpScannerProgress = 0f
            activeFpScannerSuccess = false
            // Scan animation loop (15 steps of 100ms)
            for (i in 1..15) {
                kotlinx.coroutines.delay(100)
                activeFpScannerProgress = i / 15f
            }
            activeFpScannerSuccess = true
            // Save biometric mock hash
            val mockHash = "SECURE_BIOMETRIC_FP_${key.uppercase()}_${(10000..99999).random()}"
            when (key) {
                "RightThumb" -> fpRightThumb = mockHash
                "RightIndex" -> fpRightIndex = mockHash
                "LeftThumb" -> fpLeftThumb = mockHash
                "LeftIndex" -> fpLeftIndex = mockHash
            }
            // Hold success screen for 1 second of triumph
            kotlinx.coroutines.delay(1000)
            activeFpScannerKey = null
        }
    }

    // Auto-generate values on screen enter to minimize user effort
    LaunchedEffect(Unit) {
        if (cardSerial.isEmpty()) {
            val prefix = listOf("Aa", "Ye", "Ca").random()
            val randomNumber = String.format(Locale.US, "%06d", (1..999999).random())
            cardSerial = "$prefix$randomNumber"
        }
        if (nationalNumber.isEmpty()) {
            val randomNum = (100000000..999999999).random()
            nationalNumber = "10${randomNum}"
        }
    }

    // Automatically recalculate expiry date to be exactly +10 years from issue date
    LaunchedEffect(issueDate) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsedIssueDate = sdf.parse(issueDate)
            if (parsedIssueDate != null) {
                val calendar = Calendar.getInstance()
                calendar.time = parsedIssueDate
                calendar.add(Calendar.YEAR, 10)
                expiryDate = sdf.format(calendar.time)
            }
        } catch (e: Exception) {
            // keep old fallback
        }
    }

    // Dropdowns flags
    var showGenderDropdown by remember { mutableStateOf(false) }
    var showPlaceOfBirthDropdown by remember { mutableStateOf(false) }
    var showUzlahOfBirthDropdown by remember { mutableStateOf(false) }
    var showMaritalStatusDropdown by remember { mutableStateOf(false) }
    var showBloodTypeDropdown by remember { mutableStateOf(false) }
    var showDisabilityDropdown by remember { mutableStateOf(false) }
    var showCountryDropdown by remember { mutableStateOf(false) }
    var showGovernorateDropdown by remember { mutableStateOf(false) }
    var showDistrictDropdown by remember { mutableStateOf(false) }
    var showUzlahDropdown by remember { mutableStateOf(false) }
    var showMainProfessionDropdown by remember { mutableStateOf(false) }
    var showSubProfessionDropdown by remember { mutableStateOf(false) }

    val genderList = listOf("ذكر", "أنثى")
    val disabilityList = listOf("بلا", "حركية", "بصرية", "سمعية", "نطق", "ذهنية")

    val bloodTypesList = listOf("A+", "B+", "AB+", "O+", "A-", "B-", "AB-", "O-")
    val maritalStatusList = listOf("أعزب", "متزوج", "مطلق", "أرمل")
    val yemeniGovernorates = listOf(
        "أمانة العاصمة", "صنعاء", "عدن", "تعز", "حضرموت", "إب", "الحديدة",
        "مأرب", "ذمار", "شبوة", "صعدة", "أبين", "حجة", "البيضاء", "المهرة",
        "لحج", "الضالع", "الجوف", "ريمة", "المحويت", "عمران", "سقطرى"
    )

    val yemeniUzlahsMap = remember {
        mapOf(
            "أمانة العاصمة" to listOf("السبعين", "التحرير", "الوحدة", "صنعاء القديمة", "شعوب", "الثورة", "معين", "الصافية", "بني الحارث", "آزال"),
            "صنعاء" to listOf("همدان", "سنحان وبني بهلول", "بني مطر", "بني حشيش", "بلاد الروس", "الحيمتين", "أرحب", "جحانة", "نهم", "صعفان"),
            "عدن" to listOf("كريتر (صيرة)", "المعلا", "التواهي", "خور مكسر", "المنصورة", "الشيخ عثمان", "البريقة", "دار سعد"),
            "تعز" to listOf("المظفر", "القاهرة", "صالة", "دمنة خدير", "المخا", "شرعب الرونة", "شرعب السلام", "التربة", "المواسط", "صبر الموادم", "باب المندب", "المعافر"),
            "حضرموت" to listOf("المكلا", "سيئون", "الشحر", "تريم", "شبام", "القطن", "دوعن", "غيل باوزير", "حجر الصيعر", "ساه"),
            "إب" to listOf("الظهار", "المشنة", "جبلة", "يريم", "القفر", "العدين", "حزم العدين", "ذي السفال", "السياني", "السدة", "الشعر", "بعدان"),
            "الحديدة" to listOf("الحالي", "الحوك", "الميناء", "بيت الفقيه", "باجل", "زبيد", "الخوخة", "الدريهمي", "الزيدية", "الضحى", "المنصورة"),
            "مأرب" to listOf("المدينة", "الوادي", "صرواح", "حريب", "الجوبة", "العبدية", "رغوان", "مجزر"),
            "ذمار" to listOf("ذمار المدينة", "عنس", "جهران", "ضوران آنس", "وصاب العالي", "وصاب السافل", "عتمة", "المنار"),
            "شبوة" to listOf("عتق", "بيحان", "عسيلان", "ميفعة", "نصاب", "حبان", "الروضة", "الصعيد"),
            "صعدة" to listOf("صعدة المدينة", "سحار", "مجز", "حيدان", "الصفراء", "رازح", "شدا", "باقم", "الظاهر"),
            "أبين" to listOf("زنجبار", "خنفار", "لودر", "مودية", "المحفد", "رصد", "سرار", "جيشان"),
            "حجة" to listOf("حجة المدينة", "عبس", "المحابشة", "كحلان عفار", "حرض", "ميدي", "مستبأ", "كشر"),
            "البيضاء" to listOf("البيضاء المدينة", "رداع", "الزاهر", "الطفة", "مكيراس", "السوادية", "الصومعة"),
            "المهرة" to listOf("الغيضة", "شحن", "الغبر", "سيحوت", "المسيلة", "حوف"),
            "لحج" to listOf("الحوطة", "تبن", "يافع", "المقاطرة", "القبيطة", "الملاح", "ردفان", "طور الباحة"),
            "الضالع" to listOf("الضالع المدينة", "قعطبة", "دمت", "الحشاء", "الأزارق", "جحاف"),
            "الجوف" to listOf("الحزم", "الخلق", "المصلوب", "الغيل", "برط العنان", "خب والشعف"),
            "ريمة" to listOf("الجبين", "كسمة", "مزهر", "السلفية", "بلاد الطعام", "الجعفرية"),
            "المحويت" to listOf("المحويت المدينة", "شبام كوكبان", "الرجم", "الطويلة", "ملحان", "حفاش"),
            "عمران" to listOf("عمران المدينة", "ريدة", "خمر", "العشة", "حوث", "شهارة", "ثلاء", "جبل يزيد"),
            "سقطرى" to listOf("حديبو", "قلنسية عبد الكوري")
        )
    }

    val districtsList = remember(birthGovernorate) {
        com.example.data.LocationData.districtsMap[birthGovernorate] ?: emptyList()
    }
    
    val uzlahsList = remember(birthDistrict) {
        com.example.data.LocationData.getUzlahsForDistrict(birthDistrict)
    }

    val subProfessionsList = remember(profession) {
        YemeniGeography.getSubProfessions(profession)
    }

    LaunchedEffect(birthGovernorate) {
        placeOfBirth = birthGovernorate
        val list = com.example.data.LocationData.districtsMap[birthGovernorate] ?: emptyList()
        if (birthDistrict.isEmpty() || !list.contains(birthDistrict)) {
            birthDistrict = list.firstOrNull() ?: ""
        }
    }

    LaunchedEffect(birthDistrict) {
        uzlahOfBirth = birthDistrict
        val list = com.example.data.LocationData.getUzlahsForDistrict(birthDistrict)
        if (birthUzlah.isEmpty() || !list.contains(birthUzlah)) {
            birthUzlah = list.firstOrNull() ?: ""
        }
    }

    LaunchedEffect(addressGovernorate) {
        val list = com.example.data.LocationData.districtsMap[addressGovernorate] ?: emptyList()
        if (addressDistrict.isEmpty() || !list.contains(addressDistrict)) {
            addressDistrict = list.firstOrNull() ?: ""
        }
    }

    LaunchedEffect(addressDistrict) {
        val list = com.example.data.LocationData.getUzlahsForDistrict(addressDistrict)
        if (addressUzlah.isEmpty() || !list.contains(addressUzlah)) {
            addressUzlah = list.firstOrNull() ?: ""
        }
    }

    LaunchedEffect(profession) {
        val list = YemeniGeography.getSubProfessions(profession)
        if (subProfession.isEmpty() || !list.contains(subProfession)) {
            subProfession = list.firstOrNull() ?: ""
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides (if (isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl)
    ) {
        Scaffold(
            topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = if (isEnglish) "Enroll & Issue New ID" else "قيد وإصدار هوية جديدة", 
                        fontWeight = FontWeight.ExtraBold, 
                        fontSize = 20.sp,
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
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isEnglish) "Back" else "عودة",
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
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(androidx.compose.ui.graphics.Color.LightGray)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                // Stepper Progress Bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val stepTitlesAr = listOf("البيانات", "الصورة", "البصمات", "الشهود", "المعاينة")
                    val stepTitlesEn = listOf("Data", "Photo", "Fingerprints", "Witnesses", "Preview")
                    val stepTitles = if (isEnglish) stepTitlesEn else stepTitlesAr
                    
                    for (i in 1..5) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f).clickable { currentStep = i }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable { currentStep = i }
                                    .background(
                                        color = if (currentStep >= i) YemeniTealSecure else Color.LightGray,
                                        shape = androidx.compose.foundation.shape.CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (currentStep > i) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(text = i.toString(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stepTitles[i - 1],
                                fontSize = 10.sp,
                                color = if (currentStep >= i) MaterialTheme.colorScheme.onSurface else Color.Gray,
                                fontWeight = if (currentStep >= i) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        if (i < 5) {
                            Box(
                                modifier = Modifier
                                    .weight(0.5f)
                                    .height(2.dp)
                                    .background(if (currentStep > i) YemeniTealSecure else Color.LightGray)
                            )
                        }
                    }
                }

                // Row for Application Date and Application Form Number at the top, above the validation/verification banner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CustomAddInputField(
                        value = applicationDate,
                        onValueChange = { applicationDate = it },
                        label = if (isEnglish) "Application Date" else "تاريخ الطلب",
                        placeholder = "YYYY-MM-DD",
                        icon = Icons.Default.Event,
                        isError = false,
                        errorMessage = null,
                        testTag = "input_application_date",
                        modifier = Modifier.weight(0.5f),
                        isEnglish = isEnglish,
                        forceLtr = true,
                        onGenerateClick = {
                            val currentDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                            applicationDate = currentDate
                        },
                        tooltip = if (isEnglish) "The date of filing this application form. Generated automatically." else "تاريخ تقديم طلب الحصول على هذه البطاقة الشخصية، ويتم توليده تلقائياً بالتاريخ الحالي للتسهيل."
                    )

                    CustomAddInputField(
                        value = cardSerial,
                        onValueChange = { newValue ->
                            if (newValue.length <= 8) {
                                cardSerial = newValue.uppercase()
                                cardSerialError = null
                            }
                        },
                        label = if (isEnglish) "Application Form Number" else "رقم استمارة الطلب",
                        placeholder = "AA000001",
                        icon = Icons.Default.ConfirmationNumber,
                        isError = cardSerialError != null,
                        errorMessage = cardSerialError,
                        testTag = "input_serial_top",
                        modifier = Modifier.weight(0.5f),
                        isEnglish = isEnglish,
                        forceLtr = true,
                        onGenerateClick = {
                            val prefix = listOf("AA", "YE", "CA", "YR", "YI", "ID").random()
                            val randomNumber = String.format(Locale.US, "%06d", (1..999999).random())
                            cardSerial = "$prefix$randomNumber"
                            cardSerialError = null
                        },
                        tooltip = if (isEnglish) "8-character application form serial number, printed in the upper corners (e.g., AA000001)." else "رقم مسلسل استمارة الهوية المكون من حرفين كابتل إنجليزي و6 أرقام والمطبوع في زوايا البطاقة للتدقيق الرقمي."
                    )
                }

                // Header Banner
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = YemeniTealSecure.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = YemeniTealSecure,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = if (isEnglish) {
                                "Please enter individual data with extreme accuracy to verify it with the Civil Registry systems of the Yemeni Ministry of Interior."
                            } else {
                                "الرجاء إدخال البيانات الفردية بدقة متناهية لمطابقتها مع خوادم السجل المدني الفيدرالي لوزارة الداخلية اليمنية."
                            },
                            fontSize = 11.sp,
                            color = YemeniTealSecure,
                            lineHeight = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // LocalStorage Draft Saved Indicator
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isEnglish) {
                                "Draft auto-saved every 10s to browser (localStorage). Last saved: ${lastAutoSaveTime ?: "Just now"}"
                            } else {
                                "ميزة الحفظ التلقائي نشطة كل 10 ثوانٍ في الـ localStorage. آخر حفظ: ${lastAutoSaveTime ?: "الآن"}"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                when (currentStep) {
                    1 -> {
                        // Step 1: Basic and Personal Data window
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Row 1: National Number and Issue Center
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddInputField(
                                    value = nationalNumber,
                                    onValueChange = { nationalNumber = it; nationalNumberError = null },
                                    label = if (isEnglish) "National Number" else "الرقم الوطني",
                                    placeholder = "",
                                    icon = Icons.Default.CreditCard,
                                    isError = nationalNumberError != null,
                                    errorMessage = nationalNumberError,
                                    testTag = "input_national_number",
                                    modifier = Modifier.weight(0.5f),
                                    isEnglish = isEnglish,
                                    forceLtr = true,
                                    onGenerateClick = {
                                        val randomNum = (100000000..999999999).random()
                                        nationalNumber = "10$randomNum"
                                        nationalNumberError = null
                                    },
                                    tooltip = if (isEnglish) "11-digit unique national number assigned at registration, with no spaces." else "الرقم الوطني الموحد المكون من 11 رقماً بدون فراغات، والفريد لكل مواطن يمني."
                                )
                                CustomAddInputField(
                                    value = issuePlace,
                                    onValueChange = { issuePlace = it },
                                    label = if (isEnglish) "Issue Office" else "مركز الإصدار",
                                    placeholder = if (isEnglish) "Issue Office Name" else "اسم مركز الإصدار",
                                    icon = Icons.Default.Home,
                                    isError = false,
                                    errorMessage = null,
                                    testTag = "input_issue_place",
                                    modifier = Modifier.weight(0.5f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Civil registry office or center where this identity card is officially issued and recorded." else "مكتب السجل المدني أو المركز الرسمي المعتمد الذي صدرت منه هذه البطاقة الشخصية."
                                )
                            }
                            
                            // Row 2: Full Name (70%) and Nationality (30%)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddInputField(
                                    value = fullName,
                                    onValueChange = { fullName = it; fullNameError = null },
                                    label = if (isEnglish) "Full Name" else "الاسم رباعي واللقب",
                                    placeholder = "",
                                    icon = Icons.Default.Person,
                                    isError = fullNameError != null,
                                    errorMessage = fullNameError,
                                    testTag = "input_fullname",
                                    modifier = Modifier.weight(0.7f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Your full quadruplet name in Arabic as recorded in official birth registry." else "الاسم الكامل الرباعي باللغة العربية مطابقاً تماماً لشهادة الميلاد الرسمية (الاسم الأول، الأب، الجد، اللقب)."
                                )
                                CustomAddDropdownField(
                                    value = nationality,
                                    onValueChange = { nationality = it },
                                    label = if (isEnglish) "Nationality" else "الجنسية",
                                    options = listOf("يمني", "أجنبي"),
                                    expanded = nationalityExpanded,
                                    onExpandedChange = { nationalityExpanded = it },
                                    modifier = Modifier.weight(0.3f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "The official citizenship of the individual." else "الجنسية الرسمية المعتمدة لحامل الهوية."
                                )
                            }
                            
                            // Row 3: Mother's Full Name (70%) and Mother's Nationality (30%)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddInputField(
                                    value = motherName,
                                    onValueChange = { motherName = it; motherNameError = null },
                                    label = if (isEnglish) "Mother Name" else "اسم الأم الرباعي",
                                    placeholder = "",
                                    icon = Icons.Default.Face,
                                    isError = motherNameError != null,
                                    errorMessage = motherNameError,
                                    testTag = "input_mothername",
                                    modifier = Modifier.weight(0.7f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Mother's full quadruplet name in Arabic for biological verification." else "اسم الأم الكامل رباعياً باللغة العربية لغايات التدقيق البيولوجي ومطابقة القيود العائلية."
                                )
                                CustomAddDropdownField(
                                    value = motherNationality,
                                    onValueChange = { motherNationality = it },
                                    label = if (isEnglish) "Mother Nationality" else "جنسية الأم",
                                    options = listOf("يمنية", "أجنبية"),
                                    expanded = motherNationalityExpanded,
                                    onExpandedChange = { motherNationalityExpanded = it },
                                    modifier = Modifier.weight(0.3f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "The official citizenship status of the mother." else "الجنسية الرسمية المعتمدة لوالدة حامل الهوية."
                                )
                            }
                            
                            // Row 4: Date of Birth
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddInputField(
                                    value = dateOfBirth,
                                    onValueChange = { dateOfBirth = it; dateOfBirthError = null },
                                    label = if (isEnglish) "Date of Birth" else "تاريخ الميلاد",
                                    placeholder = "YYYY-MM-DD",
                                    icon = Icons.Default.Cake,
                                    isError = dateOfBirthError != null,
                                    errorMessage = dateOfBirthError,
                                    testTag = "input_dob",
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    forceLtr = true,
                                    tooltip = if (isEnglish) "Date of birth in YYYY-MM-DD format (e.g., 1995-01-01) for age verification." else "تاريخ ميلادك بالتنسيق الصحيح: سنة-شهر-يوم (مثال: 1995-01-01) للتأكد من القيود المدنية للأهلية."
                                )
                            }
                            
                            // Row 5 & 6: Birth Place (Country, Gov, Dist, Uzlah)
                            Text(text = if (isEnglish) "Birth Place:" else "محل الميلاد:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = YemeniTealSecure, modifier = Modifier.fillMaxWidth(), textAlign = if(isEnglish) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Right)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(
                                    value = birthCountry,
                                    onValueChange = { birthCountry = it },
                                    label = if (isEnglish) "Country" else "الدولة",
                                    options = com.example.data.LocationData.countries,
                                    expanded = birthCountryExpanded,
                                    onExpandedChange = { birthCountryExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Country of birth." else "دولة الميلاد الموثقة لحامل الهوية."
                                )
                                CustomAddDropdownField(
                                    value = birthGovernorate,
                                    onValueChange = { birthGovernorate = it },
                                    label = if (isEnglish) "Governorate" else "المحافظة",
                                    options = birthGovOptions,
                                    expanded = birthGovernorateExpanded,
                                    onExpandedChange = { birthGovernorateExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Yemeni governorate of birth." else "المحافظة اليمنية الرسمية التي تمت فيها الولادة."
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(
                                    value = birthDistrict,
                                    onValueChange = { birthDistrict = it },
                                    label = if (isEnglish) "District" else "المديرية",
                                    options = birthDistOptions,
                                    expanded = birthDistrictExpanded,
                                    onExpandedChange = { birthDistrictExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "District of birth." else "المديرية اليمنية التابعة للمحافظة حيث تمت الولادة."
                                )
                                CustomAddDropdownField(
                                    value = birthUzlah,
                                    onValueChange = { birthUzlah = it },
                                    label = if (isEnglish) "Uzlah/Village" else "العزلة/القرية",
                                    options = birthUzlahOptions,
                                    expanded = birthUzlahExpanded,
                                    onExpandedChange = { birthUzlahExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Uzlah or specific local village of birth." else "العزلة أو القرية الموثقة جغرافياً لغايات السجل المدني لمكان الولادة."
                                )
                            }
                            
                            // Row 7: Gender, Blood Type, Marital Status
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(
                                    value = gender,
                                    onValueChange = { gender = it },
                                    label = if (isEnglish) "Gender" else "الجنس",
                                    options = listOf("ذكر", "أنثى"),
                                    expanded = genderExpanded,
                                    onExpandedChange = { genderExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Biological gender as certified in official government registry." else "الجنس البيولوجي المعتمد رسمياً (ذكر / أنثى)."
                                )
                                CustomAddDropdownField(
                                    value = bloodType,
                                    onValueChange = { bloodType = it },
                                    label = if (isEnglish) "Blood Type" else "فصيلة الدم",
                                    options = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"),
                                    expanded = bloodTypeExpanded,
                                    onExpandedChange = { bloodTypeExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Approved blood type for medical emergency safety on card." else "فصيلة الدم المعتمدة للفرد لضمان سلامته وسرعة إسعافه في الحالات الطبية الطارئة."
                                )
                                CustomAddDropdownField(
                                    value = maritalStatus,
                                    onValueChange = { maritalStatus = it },
                                    label = if (isEnglish) "Marital Status" else "الحالة الاجتماعية",
                                    options = listOf("أعزب", "متزوج", "مطلق", "أرمل"),
                                    expanded = maritalStatusExpanded,
                                    onExpandedChange = { maritalStatusExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Current certified marital status: Single, Married, Divorced, or Widowed." else "الحالة الاجتماعية الموثقة رسمياً في الوقت الحالي (أعزب، متزوج، مطلق، أرمل)."
                                )
                            }
                            
                            // Row 8: Main Profession & Sub Profession
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(
                                    value = profession,
                                    onValueChange = { profession = it },
                                    label = if (isEnglish) "Main Profession" else "المهنة الرئيسية",
                                    options = if (isEnglish) com.example.ui.screens.YemeniGeography.mainProfessionsEn else com.example.ui.screens.YemeniGeography.mainProfessions,
                                    expanded = showMainProfessionDropdown,
                                    onExpandedChange = { showMainProfessionDropdown = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "The primary occupational field or class of your employment." else "التصنيف المهني أو القطاع الرئيسي لنشاطك الوظيفي الحالي."
                                )
                                CustomAddDropdownField(
                                    value = subProfession,
                                    onValueChange = { subProfession = it },
                                    label = if (isEnglish) "Sub Profession" else "المهنة الفرعية",
                                    options = subProfessionsList,
                                    expanded = showSubProfessionDropdown,
                                    onExpandedChange = { showSubProfessionDropdown = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Specific job title certified in employment logs." else "المسمى الوظيفي الدقيق المعتمد في السجل الوظيفي للمواطن."
                                )
                            }
                            
                            // Row 9: Religion & Disability Status
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(
                                    value = religion,
                                    onValueChange = { religion = it },
                                    label = if (isEnglish) "Religion" else "الديانة",
                                    options = if (isEnglish) listOf("Muslim", "Christian", "Jewish") else listOf("مسلم", "مسيحي", "يهودي"),
                                    expanded = religionExpanded,
                                    onExpandedChange = { religionExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "The religious affiliation declared for civil status purposes." else "الديانة المعلنة للمواطن لإدراجها ضمن قيود وأوراق الأحوال المدنية."
                                )
                                CustomAddDropdownField(
                                    value = disabilityType,
                                    onValueChange = { disabilityType = it },
                                    label = if (isEnglish) "Disability Status" else "نوع الإعاقة",
                                    options = if (isEnglish) listOf("None", "Disabled") else listOf("لا يوجد", "معاق"),
                                    expanded = disabilityExpanded,
                                    onExpandedChange = { disabilityExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Declare any special disability status to enable dedicated welfare services." else "تحديد ما إذا كان هناك أي إعاقة حركية أو حسية لتمكين الرعاية والتسهيلات المخصصة."
                                )
                            }
                            
                            // Row 10: Qualification & Phone Number
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddInputField(
                                    value = qualification,
                                    onValueChange = { qualification = it },
                                    label = if (isEnglish) "Qualification" else "المؤهل الدراسي",
                                    placeholder = "",
                                    icon = Icons.Default.School,
                                    isError = false,
                                    errorMessage = null,
                                    testTag = "input_qualification",
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Highest academic degree or qualification successfully obtained." else "أعلى درجة أو مؤهل أكاديمي/دراسي حصلت عليه بشكل رسمي."
                                )
                                CustomAddInputField(
                                    value = phoneNumber,
                                    onValueChange = { phoneNumber = it },
                                    label = if (isEnglish) "Phone Number" else "رقم الهاتف",
                                    placeholder = "",
                                    icon = Icons.Default.Phone,
                                    isError = false,
                                    errorMessage = null,
                                    testTag = "input_phone",
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    forceLtr = true,
                                    tooltip = if (isEnglish) "Active personal phone number for authentication and contact." else "رقم الهاتف الشخصي الفعال لتلقي رسائل التحقق والتواصل المباشر."
                                )
                            }
                            
                            // Biometric Personal Photo Field in Step 1
                            Text(
                                text = if (isEnglish) "Biometric Personal Photo:" else "الصورة البيومترية الشخصية:",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = YemeniTealSecure,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right
                            )
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                                border = BorderStroke(1.dp, Color(0xFFC5E1A5)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.5.dp, YemeniSandGold, RoundedCornerShape(8.dp))
                                            .clickable { showImagePickerMenu = true },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (capturedImagePath != null) {
                                            AsyncImage(
                                                model = capturedImagePath,
                                                contentDescription = "Face Preview",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            PresetAvatarRenderer(
                                                presetIndex = avatarPresetIndex,
                                                gender = gender,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = if (isEnglish) "Biometric Photo (Click to setup)" else "الصورة البيومترية (انقر للإعداد)",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = YemeniTealSecure
                                            )
                                            IconButton(
                                                onClick = { showTooltipForPhoto = !showTooltipForPhoto },
                                                modifier = Modifier.size(20.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Help,
                                                    contentDescription = "Help",
                                                    tint = YemeniSandGold,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        AnimatedVisibility(visible = showTooltipForPhoto) {
                                            Text(
                                                text = if (isEnglish) {
                                                    "Biometric personal photo: Captured directly from device camera or uploaded from gallery. Must be a clear frontal shot."
                                                } else {
                                                    "الصورة الشخصية البيومترية: يتم التقاطها مباشرة بكاميرا الجهاز أو تحميلها من الاستوديو. يجب أن تكون ملامح الوجه واضحة وبخلفية بيضاء ومضاءة جيداً."
                                                },
                                                fontSize = 11.sp,
                                                color = Color(0xFF78350F),
                                                lineHeight = 14.sp,
                                                modifier = Modifier.padding(vertical = 4.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { onCameraTrigger() },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniTealSecure)
                                            ) {
                                                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isEnglish) "Camera" else "الكاميرا", fontSize = 11.sp)
                                            }
                                            OutlinedButton(
                                                onClick = { galleryLauncher.launch("image/*") },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniSandGold)
                                            ) {
                                                Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isEnglish) "Gallery" else "الاستوديو", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                            
                            // Row 11 & 12: Address (Country, Gov, Dist, Uzlah)
                            Text(text = if (isEnglish) "Address:" else "العنوان:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = YemeniTealSecure, modifier = Modifier.fillMaxWidth(), textAlign = if(isEnglish) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Right)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(
                                    value = addressCountry,
                                    onValueChange = { addressCountry = it },
                                    label = if (isEnglish) "Country" else "الدولة",
                                    options = com.example.data.LocationData.countries,
                                    expanded = addressCountryExpanded,
                                    onExpandedChange = { addressCountryExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Current country of residence." else "دولة الإقامة السكنية الحالية للمواطن."
                                )
                                CustomAddDropdownField(
                                    value = addressGovernorate,
                                    onValueChange = { addressGovernorate = it },
                                    label = if (isEnglish) "Governorate" else "المحافظة",
                                    options = addressGovOptions,
                                    expanded = addressGovernorateExpanded,
                                    onExpandedChange = { addressGovernorateExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Current governorate of residence." else "المحافظة السكنية الرسمية الحالية للمواطن داخل الجمهورية اليمنية."
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(
                                    value = addressDistrict,
                                    onValueChange = { addressDistrict = it },
                                    label = if (isEnglish) "District" else "المديرية",
                                    options = addressDistOptions,
                                    expanded = addressDistrictExpanded,
                                    onExpandedChange = { addressDistrictExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Current district of residence." else "المديرية السكنية التابعة للمحافظة الموثقة بالإقامة الحالية."
                                )
                                CustomAddDropdownField(
                                    value = addressUzlah,
                                    onValueChange = { addressUzlah = it },
                                    label = if (isEnglish) "Uzlah/Village" else "العزلة/الحي",
                                    options = addressUzlahOptions,
                                    expanded = addressUzlahExpanded,
                                    onExpandedChange = { addressUzlahExpanded = it },
                                    modifier = Modifier.weight(1f),
                                    isEnglish = isEnglish,
                                    tooltip = if (isEnglish) "Uzlah, village or neighborhood of current residence." else "العزلة أو الحي/القرية السكنية الحالية للتسجيل المدني."
                                )
                            }
                        }
                        
                        // Action Buttons: Save, Edit, Submit, Print, Next, Back
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { 
                                    var hasError = false
                                    val serialRegex = Regex("^[A-Z]{2}[0-9]{6}$")
                                    if (cardSerial.isBlank()) {
                                        cardSerialError = if(isEnglish) "Required" else "مطلوب"
                                        hasError = true
                                    } else if (!serialRegex.matches(cardSerial)) {
                                        cardSerialError = if(isEnglish) "Invalid format (e.g., AA000001)" else "صيغة غير صحيحة (مثال: AA000001)"
                                        hasError = true
                                    }
                                    
                                    if (nationalNumber.isBlank()) { 
                                        nationalNumberError = if(isEnglish) "Required" else "مطلوب"
                                        hasError = true 
                                    } else if (nationalNumber.length != 11 || !nationalNumber.all { it.isDigit() }) { 
                                        nationalNumberError = if(isEnglish) "Must be exactly 11 digits" else "الرقم الوطني يجب أن يتكون من 11 رقماً"
                                        hasError = true 
                                    }
                                    
                                    if (fullName.isBlank()) { fullNameError = if(isEnglish) "Required" else "مطلوب"; hasError = true }
                                    if (motherName.isBlank()) { motherNameError = if(isEnglish) "Required" else "مطلوب"; hasError = true }
                                    if (dateOfBirth.isBlank()) { dateOfBirthError = if(isEnglish) "Required" else "مطلوب"; hasError = true }
                                    
                                    if (!hasError) {
                                        currentStep = 2
                                    } else {
                                        android.widget.Toast.makeText(context, if (isEnglish) "Please check the errors in the fields" else "يرجى التحقق من الأخطاء في الحقول", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure)
                            ) {
                                Text(if (isEnglish) "Next" else "التالي")
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            OutlinedButton(
                                onClick = {
                                    showClearConfirmationDialog = true
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniRedPrimary)
                            ) {
                                Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isEnglish) "Clear Data" else "مسح البيانات")
                            }
                        }
                    }

                    2 -> {
                        // Step 2: Capture Photo or Upload from Gallery window
                        SectionTitle(text = if (isEnglish) "Standard Biometric Avatar:" else "الصورة البيومترية المعيارية:")

                        Box(
                            modifier = Modifier
                                .size(250.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(2.dp, YemeniSandGold, RoundedCornerShape(12.dp))
                                .clickable { showImagePickerMenu = true }
                                .testTag("avatar_photo_box")
                                .align(Alignment.CenterHorizontally),
                            contentAlignment = Alignment.Center
                        ) {
                            if (capturedImagePath != null) {
                                AsyncImage(
                                    model = capturedImagePath,
                                    contentDescription = "Captured Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                PresetAvatarRenderer(
                                    presetIndex = avatarPresetIndex,
                                    gender = gender,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            
                            IconButton(
                                onClick = { showImagePickerMenu = true },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(40.dp)
                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                    .padding(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = "Take Photo",
                                    tint = Color.White
                                )
                            }
                        }

                        if (showImagePickerMenu) {
                            val titleText = if (isEnglish) "Biometric Photo Setup" else "تهيئة الصورة الشخصية"
                            val descText = if (isEnglish) {
                                "Add a high-quality biometric personal photo to your digital identity card:"
                            } else {
                                "قم بإضافة صورة شخصية ذات جودة عالية لدمجها مباشرة بالهوية الرقمية للجمهورية اليمنية:"
                            }
                            AlertDialog(
                                onDismissRequest = { showImagePickerMenu = false },
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = YemeniTealSecure
                                        )
                                        Text(
                                            text = titleText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = YemeniTealSecure
                                        )
                                    }
                                },
                                text = {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = descText,
                                            fontSize = 13.sp,
                                            color = Color.DarkGray,
                                            textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        // Option 1: CAMERA BUTTON
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(YemeniTealSecure.copy(alpha = 0.08f))
                                                .border(1.dp, YemeniTealSecure.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                                .clickable {
                                                    showImagePickerMenu = false
                                                    onCameraTrigger()
                                                }
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = if (isEnglish) Arrangement.Start else Arrangement.End
                                        ) {
                                            if (isEnglish) {
                                                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = YemeniTealSecure)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(text = "Capture Selfie", fontWeight = FontWeight.SemiBold, color = YemeniTealSecure, fontSize = 14.sp)
                                            } else {
                                                Text(text = "التقاط صورة شخصية بالكاميرا", fontWeight = FontWeight.SemiBold, color = YemeniTealSecure, fontSize = 14.sp)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = YemeniTealSecure)
                                            }
                                        }

                                        // Option 2: GALLERY BUTTON
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(YemeniSandGold.copy(alpha = 0.08f))
                                                .border(1.dp, YemeniSandGold.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                                .clickable {
                                                    showImagePickerMenu = false
                                                    galleryLauncher.launch("image/*")
                                                }
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = if (isEnglish) Arrangement.Start else Arrangement.End
                                        ) {
                                            if (isEnglish) {
                                                Icon(imageVector = Icons.Default.Image, contentDescription = null, tint = YemeniSandGold)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(text = "Upload from Gallery", fontWeight = FontWeight.SemiBold, color = YemeniSandGold, fontSize = 14.sp)
                                            } else {
                                                Text(text = "تحميل صورة من استوديو الهاتف", fontWeight = FontWeight.SemiBold, color = YemeniSandGold, fontSize = 14.sp)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Icon(imageVector = Icons.Default.Image, contentDescription = null, tint = YemeniSandGold)
                                            }
                                        }

                                        // Option 3: REMOVE CURRENT PHOTO BUTTON (Conditional)
                                        if (capturedImagePath != null) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(YemeniRedPrimary.copy(alpha = 0.08f))
                                                    .border(1.dp, YemeniRedPrimary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        showImagePickerMenu = false
                                                        capturedImagePath = null
                                                    }
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = if (isEnglish) Arrangement.Start else Arrangement.End
                                            ) {
                                                if (isEnglish) {
                                                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = YemeniRedPrimary)
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Text(text = "Remove Current Photo", fontWeight = FontWeight.SemiBold, color = YemeniRedPrimary, fontSize = 14.sp)
                                                } else {
                                                    Text(text = "إزالة الصورة والعودة للرمز الافتراضي", fontWeight = FontWeight.SemiBold, color = YemeniRedPrimary, fontSize = 14.sp)
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = YemeniRedPrimary)
                                                }
                                            }
                                        }
                                    }
                                },
                                confirmButton = {},
                                dismissButton = {
                                    TextButton(onClick = { showImagePickerMenu = false }) {
                                        Text(
                                            text = if (isEnglish) "Cancel" else "إلغاء",
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                },
                                containerColor = Color.White,
                                shape = RoundedCornerShape(20.dp)
                            )
                        }

                        if (showClearConfirmationDialog) {
                            AlertDialog(
                                onDismissRequest = { showClearConfirmationDialog = false },
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteForever,
                                            contentDescription = null,
                                            tint = YemeniRedPrimary
                                        )
                                        Text(
                                            text = if (isEnglish) "Clear Draft Data?" else "تأكيد مسح البيانات؟",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = YemeniRedPrimary
                                        )
                                    }
                                },
                                text = {
                                    Text(
                                        text = if (isEnglish) {
                                            "Are you sure you want to completely delete all current form inputs and clear saved draft data from local storage? This action is irreversible."
                                        } else {
                                            "هل أنت متأكد من رغبتك في مسح كافة المدخلات الحالية ومسودة البيانات المحفوظة نهائياً من ذاكرة التخزين المحلية؟ لا يمكن التراجع عن هذا الإجراء."
                                        },
                                        fontSize = 14.sp,
                                        color = Color.DarkGray,
                                        lineHeight = 18.sp,
                                        textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            localStorage.clear()
                                            
                                            // Reset all form state variables
                                            nationalNumber = ""
                                            fullName = ""
                                            motherName = ""
                                            gender = "ذكر"
                                            bloodType = "O+"
                                            dateOfBirth = "1995-01-01"
                                            placeOfBirth = "صنعاء"
                                            uzlahOfBirth = "همدان"
                                            disabilityType = "لا يوجد"
                                            maritalStatus = "أعزب"
                                            profession = "مهندس / مهندسة"
                                            religion = "مسلم"
                                            cardSerial = ""
                                            applicationDate = todayDateStr
                                            capturedImagePath = null
                                            witness1Name = ""
                                            witness1Id = ""
                                            witness1Phone = ""
                                            witness2Name = ""
                                            witness2Id = ""
                                            witness2Phone = ""
                                            fpRightThumb = ""
                                            fpRightIndex = ""
                                            fpLeftThumb = ""
                                            fpLeftIndex = ""
                                            currentStep = 1
                                            
                                            showClearConfirmationDialog = false
                                            Toast.makeText(context, if (isEnglish) "Data cleared successfully" else "تم مسح البيانات بنجاح", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = YemeniRedPrimary)
                                    ) {
                                        Text(if (isEnglish) "Clear" else "مسح")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showClearConfirmationDialog = false }) {
                                        Text(
                                            text = if (isEnglish) "Cancel" else "إلغاء",
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                },
                                containerColor = Color.White,
                                shape = RoundedCornerShape(20.dp)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth().padding(top = 32.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedButton(onClick = { currentStep = 1 }) { Text(if (isEnglish) "Back" else "رجوع") }
                            Button(
                                onClick = { currentStep = 3 },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure)
                            ) {
                                Text(if (isEnglish) "Save & Next" else "حفظ والتالي")
                            }
                        }
                    }

                    3 -> {
                        // Step 3: Biometric Fingerprints capture window
                        SectionTitle(text = if (isEnglish) "Biometric Fingerprints:" else "التقاط البصمات البيومترية:")
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(text = if (isEnglish) "Right Hand" else "اليد اليمنى", fontWeight = FontWeight.Bold)
                                BiometricFingerprintButton(
                                    label = if (isEnglish) "Thumb" else "الإبهام",
                                    isScanned = fpRightThumb.isNotEmpty(),
                                    onClick = { 
                                        activeFpScannerKey = "RightThumb"
                                        activeFpScannerLabel = if (isEnglish) "Right Thumb" else "إبهام اليد اليمنى"
                                    },
                                    isEnglish = isEnglish
                                )
                                BiometricFingerprintButton(
                                    label = if (isEnglish) "Index" else "السبابة",
                                    isScanned = fpRightIndex.isNotEmpty(),
                                    onClick = { 
                                        activeFpScannerKey = "RightIndex"
                                        activeFpScannerLabel = if (isEnglish) "Right Index" else "سبابة اليد اليمنى"
                                    },
                                    isEnglish = isEnglish
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(text = if (isEnglish) "Left Hand" else "اليد اليسرى", fontWeight = FontWeight.Bold)
                                BiometricFingerprintButton(
                                    label = if (isEnglish) "Thumb" else "الإبهام",
                                    isScanned = fpLeftThumb.isNotEmpty(),
                                    onClick = { 
                                        activeFpScannerKey = "LeftThumb"
                                        activeFpScannerLabel = if (isEnglish) "Left Thumb" else "إبهام اليد اليسرى"
                                    },
                                    isEnglish = isEnglish
                                )
                                BiometricFingerprintButton(
                                    label = if (isEnglish) "Index" else "السبابة",
                                    isScanned = fpLeftIndex.isNotEmpty(),
                                    onClick = { 
                                        activeFpScannerKey = "LeftIndex"
                                        activeFpScannerLabel = if (isEnglish) "Left Index" else "سبابة اليد اليسرى"
                                    },
                                    isEnglish = isEnglish
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedButton(onClick = { currentStep = 2 }) { Text(if (isEnglish) "Back" else "رجوع") }
                            Button(
                                onClick = { 
                                    if (fpRightThumb.isNotBlank() && fpRightIndex.isNotBlank() && fpLeftThumb.isNotBlank() && fpLeftIndex.isNotBlank()) {
                                        currentStep = 4 
                                    } else {
                                        Toast.makeText(context, if (isEnglish) "Please capture all fingerprints" else "الرجاء التقاط جميع البصمات", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure)
                            ) {
                                Text(if (isEnglish) "Save & Next" else "حفظ والتالي")
                            }
                        }
                    }

                    4 -> {
                        // Step 4: Witnesses Data window
                        SectionTitle(text = if (isEnglish) "First Witness Data:" else "بيانات الشاهد الأول:")
                        OutlinedTextField(
colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9), unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF1F8E9), focusedBorderColor = YemeniTealSecure),
textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Content, textAlign = if (isEnglish) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Right),

value = witness1Name,
                            onValueChange = { witness1Name = it },
                            label = { Text(if (isEnglish) "Full Name" else "الاسم الكامل") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9), unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF1F8E9), focusedBorderColor = YemeniTealSecure),
textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Content, textAlign = if (isEnglish) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Right),

value = witness1Id,
                                onValueChange = { witness1Id = it },
                                label = { Text(if (isEnglish) "ID Number" else "رقم الهوية") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            OutlinedTextField(
colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9), unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF1F8E9), focusedBorderColor = YemeniTealSecure),
textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Content, textAlign = if (isEnglish) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Right),

value = witness1Phone,
                                onValueChange = { witness1Phone = it },
                                label = { Text(if (isEnglish) "Phone" else "رقم الجوال") },
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        SectionTitle(text = if (isEnglish) "Second Witness Data:" else "بيانات الشاهد الثاني:")
                        OutlinedTextField(
colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9), unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF1F8E9), focusedBorderColor = YemeniTealSecure),
textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Content, textAlign = if (isEnglish) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Right),

value = witness2Name,
                            onValueChange = { witness2Name = it },
                            label = { Text(if (isEnglish) "Full Name" else "الاسم الكامل") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9), unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF1F8E9), focusedBorderColor = YemeniTealSecure),
textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Content, textAlign = if (isEnglish) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Right),

value = witness2Id,
                                onValueChange = { witness2Id = it },
                                label = { Text(if (isEnglish) "ID Number" else "رقم الهوية") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            OutlinedTextField(
colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9), unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF1F8E9), focusedBorderColor = YemeniTealSecure),
textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Content, textAlign = if (isEnglish) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Right),

value = witness2Phone,
                                onValueChange = { witness2Phone = it },
                                label = { Text(if (isEnglish) "Phone" else "رقم الجوال") },
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedButton(onClick = { currentStep = 3 }) { Text(if (isEnglish) "Back" else "رجوع") }
                            Button(
                                onClick = { 
                                    if (witness1Name.isNotBlank() && witness1Id.isNotBlank() && witness2Name.isNotBlank() && witness2Id.isNotBlank()) {
                                        currentStep = 5 
                                    } else {
                                        Toast.makeText(context, if (isEnglish) "Please fill witness details" else "الرجاء تعبئة بيانات الشهود", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure)
                            ) {
                                Text(if (isEnglish) "Save & Next" else "حفظ والتالي")
                            }
                        }
                    }

                    5 -> {
                        // Step 5: ID Card Preview & Print window
                        SectionTitle(text = if (isEnglish) "ID Card Preview & Action:" else "معاينة البطاقة الشخصية والطباعة:")

                        val tempYemeniCard = remember(
                            nationalNumber, fullName, motherName, gender, bloodType, dateOfBirth,
                            placeOfBirth, disabilityType, maritalStatus, profession, issueDate, expiryDate,
                            issuePlace, cardSerial, applicationDate, address, avatarPresetIndex, capturedImagePath,
                            birthCountry, birthGovernorate, birthDistrict, birthUzlah, subProfession, showUzlahOnCard,
                            witness1Name, witness1Id, witness1Phone, witness2Name, witness2Id, witness2Phone,
                            fpRightThumb, fpRightIndex, fpLeftThumb, fpLeftIndex
                        ) {
                            YemeniCard(
                                nationalNumber = nationalNumber,
                                fullName = fullName,
                                nationality = nationality,
                                motherName = motherName,
                                motherNationality = motherNationality,
                                gender = gender,
                                bloodType = bloodType,
                                dateOfBirth = dateOfBirth,
                                placeOfBirth = placeOfBirth,
                                disabilityType = disabilityType,
                                maritalStatus = maritalStatus,
                                profession = profession,
                                qualification = qualification,
                                educationalStatus = educationalStatus,
                                phoneNumber = phoneNumber,
                                issueDate = issueDate,
                                expiryDate = expiryDate,
                                issuePlace = issuePlace,
                                cardSerial = cardSerial,
                                applicationDate = applicationDate,
                                address = address,
                                addressCountry = addressCountry,
                                addressGovernorate = addressGovernorate,
                                addressDistrict = addressDistrict,
                                addressUzlah = addressUzlah,
                                birthCountry = birthCountry,
                                birthGovernorate = birthGovernorate,
                                birthDistrict = birthDistrict,
                                birthUzlah = birthUzlah,
                                subProfession = subProfession,
                                showUzlahOnCard = showUzlahOnCard,
                                witness1Name = witness1Name,
                                witness1Id = witness1Id,
                                witness1Phone = witness1Phone,
                                witness2Name = witness2Name,
                                witness2Id = witness2Id,
                                witness2Phone = witness2Phone,
                                fingerprintRt = fpRightThumb,
                                fingerprintRi = fpRightIndex,
                                fingerprintLt = fpLeftThumb,
                                fingerprintLi = fpLeftIndex,
                                avatarPresetIndex = avatarPresetIndex,
                                customPhotoPath = capturedImagePath,
                                signatureData = null,
                                timestamp = System.currentTimeMillis()
                            )
                        }

                        var isPreviewCardFlipped by remember { mutableStateOf(false) }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            YemeniIdCardLayout(
                                card = tempYemeniCard,
                                isFlipped = isPreviewCardFlipped,
                                onCardClick = { isPreviewCardFlipped = !isPreviewCardFlipped },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp),
                                isEnglish = isEnglish,
                                cardTheme = 0
                            )
                            Box(
                                modifier = Modifier
                                    .background(YemeniSandGold.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                    .border(0.5.dp, YemeniSandGold, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .clickable { isPreviewCardFlipped = !isPreviewCardFlipped }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Flip,
                                        contentDescription = null,
                                        tint = YemeniTealSecure,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isPreviewCardFlipped) {
                                            (if (isEnglish) "Show Front Side" else "عرض الوجه الأمامي")
                                        } else {
                                            (if (isEnglish) "Show Back Side" else "عرض الوجه الخلفي")
                                        },
                                        fontSize = 11.sp,
                                        color = YemeniTealSecure,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedButton(onClick = { currentStep = 4 }) { Text(if (isEnglish) "Back" else "رجوع") }
                            
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val cardJson = JSONObject().apply {
                                            put("nationalNumber", tempYemeniCard.nationalNumber)
                                            put("fullName", tempYemeniCard.fullName)
                                            put("motherName", tempYemeniCard.motherName)
                                            put("gender", tempYemeniCard.gender)
                                            put("bloodType", tempYemeniCard.bloodType)
                                            put("dateOfBirth", tempYemeniCard.dateOfBirth)
                                            put("placeOfBirth", tempYemeniCard.placeOfBirth)
                                        }.toString(4)
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TITLE, "yemeni_card_data.json")
                                            putExtra(Intent.EXTRA_TEXT, cardJson)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Export JSON"))
                                    } catch (e: Exception) {
                                        Log.e("JSON_EXPORT", "Error", e)
                                    }
                                }
                            ) { Text(if (isEnglish) "Export JSON" else "تصدير JSON") }

                            OutlinedButton(
                                onClick = {
                                    showClearConfirmationDialog = true
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniRedPrimary)
                            ) {
                                Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isEnglish) "Clear Data" else "مسح البيانات")
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    try {
                                        com.example.ui.components.CardPrintUtils.printCard(context, tempYemeniCard, isEnglish)
                                    } catch (e: Exception) {
                                        Log.e("PRINT_CARD", "Error launching print", e)
                                        Toast.makeText(context, if (isEnglish) "Print failed" else "فشلت عملية الطباعة", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniSandGold),
                                modifier = Modifier.weight(0.4f)
                            ) {
                                Icon(imageVector = Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEnglish) "Print Card / PDF" else "طباعة الهوية / PDF")
                            }

                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        viewModel.insertCardObject(tempYemeniCard) {
                                            localStorage.clear()
                                            onNavigateBack()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                                modifier = Modifier.weight(0.6f)
                            ) {
                                Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEnglish) "Process & Save" else "معالجة وحفظ البيانات")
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
fun CustomAddInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    isError: Boolean,
    errorMessage: String?,
    testTag: String,
    modifier: Modifier = Modifier,
    isEnglish: Boolean = false,
    forceLtr: Boolean = false,
    onGenerateClick: (() -> Unit)? = null,
    tooltip: String? = null
) {
    var showHelp by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isEnglish) Alignment.Start else Alignment.End
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isError) YemeniRedPrimary else YemeniTealSecure,
                    textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (tooltip != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = { showHelp = !showHelp },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Help",
                            tint = YemeniSandGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            if (onGenerateClick != null) {
                TextButton(
                    onClick = onGenerateClick,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Autorenew,
                        contentDescription = if (isEnglish) "Generate" else "توليد تلقائي",
                        tint = YemeniRedPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isEnglish) "Generate" else "توليد تلقائي",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = YemeniRedPrimary
                    )
                }
            }
        }
        if (showHelp && tooltip != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(Color(0xFFFFF9C4), RoundedCornerShape(8.dp))
                    .border(0.5.dp, YemeniSandGold, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = tooltip,
                    fontSize = 11.sp,
                    color = Color(0xFF5D4037),
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        val focusManager = LocalFocusManager.current
        if (testTag == "input_national_number") {
            var isFocused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (i in 0 until 11) {
                            val digit = if (i < value.length) value[i].toString() else ""
                            val isFocusedBox = isFocused && (i == value.length || (i == 10 && value.length == 11))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .border(
                                        width = if (isFocusedBox) 2.dp else 1.dp,
                                        color = when {
                                            isError -> YemeniRedPrimary
                                            isFocusedBox -> YemeniTealSecure
                                            else -> Color(0xFF475569)
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .background(
                                        color = when {
                                            isError -> YemeniRedPrimary.copy(alpha = 0.05f)
                                            isFocusedBox -> Color(0xFFE8F5E9)
                                            else -> Color(0xFFF1F8E9)
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = digit,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A),
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                )
                                if (digit.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(Color(0xFF64748B), CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
                BasicTextField(
                    value = value,
                    onValueChange = { newValue ->
                        val cleanVal = newValue.filter { it.isDigit() }.take(11)
                        onValueChange(cleanVal)
                        if (cleanVal.length == 11) {
                            focusManager.moveFocus(FocusDirection.Next)
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(FocusDirection.Next)
                        }
                    ),
                    singleLine = true,
                    textStyle = TextStyle(color = Color.Transparent),
                    cursorBrush = SolidColor(Color.Transparent),
                    modifier = Modifier
                        .fillMaxSize()
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag(testTag)
                )
            }
        } else {
            OutlinedTextField( value = value,
                onValueChange = { newValue ->
                    onValueChange(newValue)
                    if (testTag == "input_serial" && newValue.length == 8) {
                        focusManager.moveFocus(FocusDirection.Next)
                    }
                },
                placeholder = { 
                    Text(
                        text = placeholder, 
                        fontSize = 13.sp, 
                        color = Color(0xFF64748B), 
                        textAlign = if (forceLtr) TextAlign.Left else (if (isEnglish) TextAlign.Left else TextAlign.Right), 
                        modifier = Modifier.fillMaxWidth(),
                        style = LocalTextStyle.current.copy(
                            textDirection = androidx.compose.ui.text.style.TextDirection.Content,
                            fontFamily = if (forceLtr) androidx.compose.ui.text.font.FontFamily.Monospace else androidx.compose.ui.text.font.FontFamily.Default
                        )
                    ) 
                },
                trailingIcon = { Icon(icon, contentDescription = null, tint = if (isError) YemeniRedPrimary else YemeniTealSecure) },
                isError = isError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (testTag == "input_phone") KeyboardType.Phone else KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        focusManager.moveFocus(FocusDirection.Next)
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF0F172A),
                    unfocusedTextColor = Color(0xFF0F172A),
                    focusedBorderColor = YemeniTealSecure,
                    unfocusedBorderColor = Color(0xFF475569),
                    errorBorderColor = YemeniRedPrimary,
                    focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9),
                    unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF1F8E9)
                ),
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    textAlign = if (forceLtr) TextAlign.Left else (if (isEnglish) TextAlign.Left else TextAlign.Right),
                    textDirection = androidx.compose.ui.text.style.TextDirection.Content,
                    fontSize = 14.sp,
                    fontWeight = if (forceLtr) FontWeight.Bold else FontWeight.SemiBold,
                    fontFamily = if (forceLtr) androidx.compose.ui.text.font.FontFamily.Monospace else androidx.compose.ui.text.font.FontFamily.Default,
                    color = Color(0xFF0F172A)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            )
        }
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = YemeniRedPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomAddDropdownField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    options: List<String>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    icon: ImageVector = Icons.Default.ArrowDropDown,
    isEnglish: Boolean = false,
    testTag: String = "",
    modifier: Modifier = Modifier,
    tooltip: String? = null
) {
    var showHelp by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isEnglish) Alignment.Start else Alignment.End
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = YemeniTealSecure,
                textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (tooltip != null) {
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = { showHelp = !showHelp },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Help",
                        tint = YemeniSandGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        if (showHelp && tooltip != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(Color(0xFFFFF9C4), RoundedCornerShape(8.dp))
                    .border(0.5.dp, YemeniSandGold, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = tooltip,
                    fontSize = 11.sp,
                    color = Color(0xFF5D4037),
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        val focusManager = LocalFocusManager.current
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField( value = value,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { 
                    Icon(
                        imageVector = icon, 
                        contentDescription = null, 
                        tint = YemeniTealSecure,
                        modifier = Modifier.menuAnchor()
                    ) 
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF0F172A),
                    unfocusedTextColor = Color(0xFF0F172A),
                    focusedBorderColor = YemeniTealSecure,
                    unfocusedBorderColor = Color(0xFF475569),
                    focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9),
                    unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF1F8E9)
                ),
                shape = RoundedCornerShape(8.dp),
                textStyle = LocalTextStyle.current.copy(
                    textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                    textDirection = androidx.compose.ui.text.style.TextDirection.Content,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
                    .testTag(testTag)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
                modifier = Modifier.background(Color.White)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { 
                            Text(
                                text = option, 
                                textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right, 
                                modifier = Modifier.fillMaxWidth(),
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ) 
                        },
                        onClick = {
                            onValueChange(option)
                            onExpandedChange(false)
                            focusManager.moveFocus(FocusDirection.Next)
                        },
                        modifier = Modifier.background(Color.White)
                    )
                }
            }
        }
    }
}

@Composable
fun BiometricFingerprintButton(
    label: String,
    isScanned: Boolean,
    onClick: () -> Unit,
    isEnglish: Boolean
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isScanned) Color(0xFFE8F5E9) else Color(0xFFECEFF1),
            contentColor = if (isScanned) Color(0xFF2E7D32) else Color(0xFF37474F)
        ),
        modifier = Modifier.fillMaxWidth().height(42.dp),
        contentPadding = PaddingValues(horizontal = 8.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (isScanned) Color(0xFF81C784) else Color(0xFFCFD8DC))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isScanned) Icons.Default.CheckCircle else Icons.Default.Fingerprint,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (isScanned) Color(0xFF2E7D32) else Color(0xFF37474F)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isScanned) "$label: ✓ جاهز" else "$label: مسح",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


@Composable
fun NationalIdDisplay(nationalNumber: String, isEnglish: Boolean) {
    val charList = nationalNumber.padEnd(11, '0').take(11).toList()
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionTitle(text = if (isEnglish) "National ID" else "الرقم الوطني")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("{", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = YemeniTealSecure)
            charList.forEach { c ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .border(1.dp, androidx.compose.ui.graphics.Color.Gray, RoundedCornerShape(4.dp))
                        .background(androidx.compose.ui.graphics.Color.White)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(c.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.Black)
                }
            }
            Text("}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = YemeniTealSecure)
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        fontWeight = FontWeight.Bold, 
        color = androidx.compose.ui.graphics.Color.White,
        fontSize = 15.sp,
        style = androidx.compose.ui.text.TextStyle(
            shadow = androidx.compose.ui.graphics.Shadow(
                color = androidx.compose.ui.graphics.Color.Black,
                blurRadius = 4f
            )
        ),
        modifier = Modifier.padding(vertical = 8.dp)
    )
}
