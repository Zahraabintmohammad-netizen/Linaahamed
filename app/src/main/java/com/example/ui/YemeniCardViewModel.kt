package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.YemeniIdApplication
import com.example.data.YemeniCard
import com.example.data.YemeniCardRepository
import com.example.data.YemeniIdAuditLog
import com.example.data.SecondaryDocument
import com.example.R
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.json.JSONObject
import org.json.JSONArray

class YemeniCardViewModel(
    application: Application,
    private val repository: YemeniCardRepository
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("yemeni_id_prefs", android.content.Context.MODE_PRIVATE)

    private var firebaseAuth: FirebaseAuth? = null
    private var firestore: FirebaseFirestore? = null

    init {
        try {
            if (FirebaseApp.getApps(application).isEmpty()) {
                val options = FirebaseOptions.Builder()
                    .setApiKey("AIzaSyFakeKey_YemeniIdCard_ForTestingPurposes")
                    .setApplicationId("com.aistudio.yemeniidcard.qrxtvb")
                    .setProjectId("yemeni-id-card-wallet")
                    .build()
                FirebaseApp.initializeApp(application, options)
            }
            firebaseAuth = FirebaseAuth.getInstance()
            firestore = FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            android.util.Log.e("FirebaseInit", "Failed to initialize Firebase: ${e.message}")
        }

        viewModelScope.launch {
            try {
                val hasRealCards = repository.allCards.first().isNotEmpty()
                val backupPayload = prefs.getString("local_storage_backup_payload", "") ?: ""
                if (!hasRealCards && backupPayload.isNotEmpty() && prefs.getBoolean("is_local_storage_enabled", true)) {
                    val imported = importCardsFromJsonString(backupPayload)
                    imported.forEach { card ->
                        repository.insertCard(card.copy(id = 0))
                    }
                    logAction(
                        cardId = -1,
                        cardName = "تخزين المتصفح المحلي localStorage",
                        nationalNumber = "00000000000",
                        actionType = "LOCAL_STORAGE_AUTO_RESTORE",
                        descriptionAr = "تمت استعادة البيانات ومزامنتها تلقائياً من localStorage للمتصفح بعد تحديث الصفحة بنجاح.",
                        descriptionEn = "Automatically restored and synchronized ID data from browser localStorage after page update.",
                        status = "SUCCESS"
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("LocalStorageRestore", "Error restoring dynamic card cache: ${e.message}")
            }

            try {
                repository.allCards.collect { list ->
                    if (prefs.getBoolean("is_local_storage_enabled", true)) {
                        val payload = exportCardsToJsonString(list)
                        prefs.edit().putString("local_storage_backup_payload", payload).apply()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private val _isEnglish = MutableStateFlow(prefs.getBoolean("is_english", false))
    val isEnglish: StateFlow<Boolean> = _isEnglish.asStateFlow()

    private val _isAppDarkMode = MutableStateFlow(prefs.getBoolean("is_app_dark_mode", false))
    val isAppDarkMode: StateFlow<Boolean> = _isAppDarkMode.asStateFlow()

    private val _appLanguage = MutableStateFlow(prefs.getInt("app_language_option", if (prefs.getBoolean("is_english", false)) 1 else 0))
    val appLanguage: StateFlow<Int> = _appLanguage.asStateFlow()

    private val _cardTheme = MutableStateFlow(prefs.getInt("card_theme", 0))
    val cardTheme: StateFlow<Int> = _cardTheme.asStateFlow()

    private fun getPersistedVerifiedCards(): Set<Int> {
        val idsStr = prefs.getString("verified_card_ids_list", "") ?: ""
        if (idsStr.isEmpty()) return emptySet()
        return idsStr.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    private val _verifiedCardIds = MutableStateFlow<Set<Int>>(getPersistedVerifiedCards())
    val verifiedCardIds: StateFlow<Set<Int>> = _verifiedCardIds.asStateFlow()

    fun toggleCardVerification(cardId: Int) {
        val current = _verifiedCardIds.value.toMutableSet()
        val isAdding = !current.contains(cardId)
        if (current.contains(cardId)) {
            current.remove(cardId)
        } else {
            current.add(cardId)
        }
        _verifiedCardIds.value = current
        prefs.edit().putString("verified_card_ids_list", current.joinToString(",")).apply()
        
        logAction(
            cardId = cardId,
            cardName = "البطاقة الشخصية المعززة",
            nationalNumber = "---",
            actionType = "VERIFICATION_SEAL_TOGGLE",
            descriptionAr = if (isAdding) "تم تفعيل ختم التحقق الثنائي الآمن التلقائي للبطاقة وحفظ الحالة في الذاكرة" else "تم إزالة ختم التحقق الآمن التلقائي ومقاطعة التصديق",
            descriptionEn = if (isAdding) "Activated secure twin auto-verification seal for ID card and saved status" else "Removed secure auto-verification stamp and unverified ID document",
            status = "SUCCESS"
        )
    }

    private val _isBiometricEnabled = MutableStateFlow(prefs.getBoolean("biometric_enabled", false))
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    private val _isLocalStorageEnabled = MutableStateFlow(prefs.getBoolean("is_local_storage_enabled", true))
    val isLocalStorageEnabled: StateFlow<Boolean> = _isLocalStorageEnabled.asStateFlow()

    private val _isUserAuthenticated = MutableStateFlow(false)
    val isUserAuthenticated: StateFlow<Boolean> = _isUserAuthenticated.asStateFlow()

    private val _isFirebaseLoggedIn = MutableStateFlow(prefs.getBoolean("is_fb_logged_in", false))
    val isFirebaseLoggedIn: StateFlow<Boolean> = _isFirebaseLoggedIn.asStateFlow()

    private val _firebaseEmail = MutableStateFlow<String>(prefs.getString("fb_user_email", "") ?: "")
    val firebaseEmail: StateFlow<String> = _firebaseEmail.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _firestoreCard = MutableStateFlow<YemeniCard?>(null)
    val firestoreCard: StateFlow<YemeniCard?> = _firestoreCard.asStateFlow()

    private val _firestoreLoading = MutableStateFlow(false)
    val firestoreLoading: StateFlow<Boolean> = _firestoreLoading.asStateFlow()

    private val _firestoreError = MutableStateFlow<String?>(null)
    val firestoreError: StateFlow<String?> = _firestoreError.asStateFlow()

    private val _isOfflineMode = MutableStateFlow(prefs.getBoolean("indexeddb_offline_enabled", false))
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    fun toggleOfflineMode() {
        val newValue = !_isOfflineMode.value
        _isOfflineMode.value = newValue
        prefs.edit().putBoolean("indexeddb_offline_enabled", newValue).apply()
        
        val email = _firebaseEmail.value
        logAction(
            cardId = -1,
            cardName = if (newValue) "وضع عدم الاتصال" else "وضع الاتصال السحابي",
            nationalNumber = "00000000000",
            actionType = "OFFLINE_SIMULATION_TOGGLE",
            descriptionAr = if (newValue) "تفعيل محاكاة انقطاع الإنترنت واختبار ذاكرة التخزين المؤقت IndexedDB" else "إلغاء محاكاة انقطاع الإنترنت واستكشاف الاتصال المباشر بـ Firestore",
            descriptionEn = if (newValue) "Enabled offline simulation and tested local IndexedDB caching fallback" else "Disabled offline simulation and returned to live Firestore connectivity",
            status = "SUCCESS"
        )
        if (email.isNotEmpty()) {
            fetchCardFromFirestore(email)
        }
    }

    fun saveCardToIndexedDBCache(email: String, card: YemeniCard) {
        val cleanEmail = email.trim()
        val prefix = "indexeddb_cache_${cleanEmail}_"
        prefs.edit().apply {
            putInt("${prefix}id", card.id)
            putString("${prefix}nationalNumber", SimpleLocalEncryptor.encrypt(card.nationalNumber))
            putString("${prefix}fullName", SimpleLocalEncryptor.encrypt(card.fullName))
            putString("${prefix}motherName", SimpleLocalEncryptor.encrypt(card.motherName))
            putString("${prefix}gender", SimpleLocalEncryptor.encrypt(card.gender))
            putString("${prefix}bloodType", SimpleLocalEncryptor.encrypt(card.bloodType))
            putString("${prefix}dateOfBirth", SimpleLocalEncryptor.encrypt(card.dateOfBirth))
            putString("${prefix}placeOfBirth", SimpleLocalEncryptor.encrypt(card.placeOfBirth))
            putString("${prefix}disabilityType", SimpleLocalEncryptor.encrypt(card.disabilityType))
            putString("${prefix}maritalStatus", SimpleLocalEncryptor.encrypt(card.maritalStatus))
            putString("${prefix}profession", SimpleLocalEncryptor.encrypt(card.profession))
            putString("${prefix}issueDate", SimpleLocalEncryptor.encrypt(card.issueDate))
            putString("${prefix}expiryDate", SimpleLocalEncryptor.encrypt(card.expiryDate))
            putString("${prefix}issuePlace", SimpleLocalEncryptor.encrypt(card.issuePlace))
            putString("${prefix}cardSerial", SimpleLocalEncryptor.encrypt(card.cardSerial))
            putString("${prefix}address", SimpleLocalEncryptor.encrypt(card.address))
            putInt("${prefix}avatarPresetIndex", card.avatarPresetIndex)
            putString("${prefix}customPhotoPath", SimpleLocalEncryptor.encrypt(card.customPhotoPath))
            putBoolean("${prefix}isFavorite", card.isFavorite)
            putString("${prefix}signatureData", SimpleLocalEncryptor.encrypt(card.signatureData))
            putLong("${prefix}timestamp", card.timestamp)
            putBoolean("has_indexeddb_cache_${cleanEmail}", true)
            apply()
        }
    }

    fun getCardFromIndexedDBCache(email: String): YemeniCard? {
        val cleanEmail = email.trim()
        val prefix = "indexeddb_cache_${cleanEmail}_"
        if (!prefs.getBoolean("has_indexeddb_cache_${cleanEmail}", false)) {
            return null
        }
        return YemeniCard(
            id = prefs.getInt("${prefix}id", 0),
            nationalNumber = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}nationalNumber", "")) ?: "",
            fullName = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}fullName", "")) ?: "",
            motherName = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}motherName", "")) ?: "",
            gender = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}gender", "")) ?: "",
            bloodType = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}bloodType", "")) ?: "",
            dateOfBirth = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}dateOfBirth", "")) ?: "",
            placeOfBirth = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}placeOfBirth", "")) ?: "",
            disabilityType = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}disabilityType", "")) ?: "",
            maritalStatus = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}maritalStatus", "")) ?: "",
            profession = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}profession", "")) ?: "",
            issueDate = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}issueDate", "")) ?: "",
            expiryDate = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}expiryDate", "")) ?: "",
            issuePlace = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}issuePlace", "")) ?: "",
            cardSerial = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}cardSerial", "")) ?: "",
            address = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}address", "")) ?: "",
            avatarPresetIndex = prefs.getInt("${prefix}avatarPresetIndex", 0),
            customPhotoPath = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}customPhotoPath", null)),
            isFavorite = prefs.getBoolean("${prefix}isFavorite", false),
            signatureData = SimpleLocalEncryptor.decrypt(prefs.getString("${prefix}signatureData", null)),
            timestamp = prefs.getLong("${prefix}timestamp", 0)
        )
    }

    fun signInWithEmail(email: String, password: String, onComplete: (Boolean) -> Unit) {
        val cleanEmail = email.trim()
        val cleanPassword = password.trim()
        if (cleanEmail.isEmpty() || cleanPassword.isEmpty()) {
            _authError.value = "البريد الإلكتروني وكلمة المرور مطلوبان"
            onComplete(false)
            return
        }

        _authLoading.value = true
        _authError.value = null

        val auth = firebaseAuth
        if (auth != null) {
            auth.signInWithEmailAndPassword(cleanEmail, cleanPassword)
                .addOnSuccessListener { result ->
                    val user = result.user
                    val userEmail = user?.email ?: cleanEmail
                    _isFirebaseLoggedIn.value = true
                    _firebaseEmail.value = userEmail
                    prefs.edit()
                        .putBoolean("is_fb_logged_in", true)
                        .putString("fb_user_email", userEmail)
                        .apply()
                    _authLoading.value = false
                    
                    logAction(
                        cardId = -1,
                        cardName = "النظام الفدرالي",
                        nationalNumber = "00000000000",
                        actionType = "USER_LOGIN_FIREBASE",
                        descriptionAr = "تم تسجيل الدخول بنجاح عبر نظام التحقق فدرالياً: $userEmail",
                        descriptionEn = "Successfully signed in via federal authentication: $userEmail",
                        status = "SUCCESS"
                    )
                    
                    onComplete(true)
                }
                .addOnFailureListener { exception ->
                    android.util.Log.e("FirebaseAuth", "Real Firebase Sign In failed: ${exception.message}")
                    _authError.value = exception.localizedMessage ?: "فشلت المصادقة؛ تأكد من بيانات الاعتماد أو الاتصال بالإنترنت."
                    _authLoading.value = false
                    
                    logAction(
                        cardId = -1,
                        cardName = "النظام الفدرالي",
                        nationalNumber = "00000000000",
                        actionType = "USER_LOGIN_FIREBASE_FAILED",
                        descriptionAr = "فشل تسجيل الدخول عبر نظام التحقق فدرالياً للبريد: $cleanEmail",
                        descriptionEn = "Failed to sign in via federal authentication for: $cleanEmail",
                        status = "FAILED"
                    )
                    onComplete(false)
                }
        } else {
            validateLocalUser(cleanEmail, cleanPassword, onComplete)
        }
    }

    fun signUpWithEmail(email: String, password: String, onComplete: (Boolean) -> Unit) {
        val cleanEmail = email.trim()
        val cleanPassword = password.trim()
        if (cleanEmail.isEmpty() || cleanPassword.isEmpty()) {
            _authError.value = "البريد الإلكتروني وكلمة المرور مطلوبان للتسجيل"
            onComplete(false)
            return
        }
        if (cleanPassword.length < 6) {
            _authError.value = "يجب أن تكون كلمة المرور على الأقل 6 خانات"
            onComplete(false)
            return
        }

        _authLoading.value = true
        _authError.value = null

        val auth = firebaseAuth
        if (auth != null) {
            auth.createUserWithEmailAndPassword(cleanEmail, cleanPassword)
                .addOnSuccessListener { result ->
                    val user = result.user
                    val userEmail = user?.email ?: cleanEmail
                    _isFirebaseLoggedIn.value = true
                    _firebaseEmail.value = userEmail
                    prefs.edit()
                        .putBoolean("is_fb_logged_in", true)
                        .putString("fb_user_email", userEmail)
                        .apply()
                    _authLoading.value = false
                    
                    logAction(
                        cardId = -1,
                        cardName = "النظام الفدرالي",
                        nationalNumber = "00000000000",
                        actionType = "USER_REGISTER_FIREBASE",
                        descriptionAr = "تم تسجيل حساب فدرالي جديد كلياً وتفعيله بنجاح: $userEmail",
                        descriptionEn = "A new federal account is fully enrolled and active: $userEmail",
                        status = "SUCCESS"
                    )
                    
                    onComplete(true)
                }
                .addOnFailureListener { exception ->
                    _authError.value = exception.localizedMessage ?: "فشل تسجيل الحساب عبر Firebase."
                    _authLoading.value = false
                    logAction(
                        cardId = -1,
                        cardName = "النظام الفدرالي",
                        nationalNumber = "00000000000",
                        actionType = "USER_REGISTER_FAILED",
                        descriptionAr = "فشل إنشاء الهوية الرقمية للبريد الإلكتروني: $cleanEmail",
                        descriptionEn = "Failed credentials creation for: $cleanEmail",
                        status = "FAILED"
                    )
                    onComplete(false)
                }
        } else {
            registerLocalUser(cleanEmail, cleanPassword, onComplete)
        }
    }

    fun loginAsGuest(onComplete: (Boolean) -> Unit) {
        _authLoading.value = true
        _authError.value = null
        
        val guestUser = "guest_citizen@yemen.gov"
        _isFirebaseLoggedIn.value = true
        _firebaseEmail.value = guestUser
        prefs.edit()
            .putBoolean("is_fb_logged_in", true)
            .putString("fb_user_email", guestUser)
            .apply()
        _authLoading.value = false
        
        logAction(
            cardId = -1,
            cardName = "زائر فدرالي",
            nationalNumber = "11111111111",
            actionType = "GUEST_LOGIN",
            descriptionAr = "تم الدخول السريع بصفة زائر مؤمن محلياً للبطاقات الرقمية",
            descriptionEn = "Successfully entered using Secure Guest Offline mode",
            status = "SUCCESS"
        )
        onComplete(true)
    }

    fun signOutFirebase() {
        firebaseAuth?.signOut()
        _isFirebaseLoggedIn.value = false
        _firebaseEmail.value = ""
        _isUserAuthenticated.value = false
        prefs.edit()
            .putBoolean("is_fb_logged_in", false)
            .putString("fb_user_email", "")
            .apply()
            
        logAction(
            cardId = -1,
            cardName = "بوابة المصادقة",
            nationalNumber = "00000000000",
            actionType = "USER_SIGNOUT_FIREBASE",
            descriptionAr = "تم تسجيل الخروج الآمن وإنهاء جلسة المستخدم الحالية بنجاح من المخدم الوطني",
            descriptionEn = "Secure user session has been successfully closed and logged out of federal registry",
            status = "SUCCESS"
        )
    }

    fun fetchCardFromFirestore(email: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) {
            _firestoreError.value = "البريد الإلكتروني فارغ"
            return
        }

        if (_isOfflineMode.value) {
            _firestoreLoading.value = true
            _firestoreError.value = null
            val cached = getCardFromIndexedDBCache(cleanEmail)
            if (cached != null) {
                _firestoreCard.value = cached
                logAction(
                    cardId = cached.id,
                    cardName = cached.fullName,
                    nationalNumber = cached.nationalNumber,
                    actionType = "INDEXEDDB_CACHE_RETRIEVED",
                    descriptionAr = "البطاقة الرقمية مسترجعة من الذاكرة المؤقتة (IndexedDB Cache) - وضع عدم الاتصال نشط",
                    descriptionEn = "Profile data retrieved from local cache (IndexedDB Offline Storage) under simulated offline mode",
                    status = "SUCCESS"
                )
            } else {
                _firestoreCard.value = null
                _firestoreError.value = "لا توجد نسخة مخزنة مؤقتاً (IndexedDB Cache) لهذه البطاقة في هذا الجهاز. يرجى الاتصال بالإنترنت للمزامنة الأولى."
            }
            _firestoreLoading.value = false
            return
        }

        if (cleanEmail == "guest_citizen@yemen.gov") {
            _firestoreLoading.value = true
            _firestoreError.value = null
            viewModelScope.launch {
                kotlinx.coroutines.delay(1000)
                val demoCard = YemeniCard(
                    id = 888,
                    nationalNumber = "20194403810",
                    fullName = "جمال عبد الرحمن الوادعي",
                    motherName = "بلقيس علي الأحمدي",
                    gender = "ذكر",
                    bloodType = "O+",
                    dateOfBirth = "1994-04-12",
                    placeOfBirth = "صنعاء",
                    disabilityType = "بلا",
                    maritalStatus = "متزوج",
                    profession = "مهندس نظم برمجية سحابية",
                    issueDate = "2024-05-10",
                    expiryDate = "2034-05-10",
                    issuePlace = "مصلحة الأحوال المدنية - صنعاء",
                    cardSerial = "Ye829143",
                    address = "مأرب - حي الروضة السكني",
                    avatarPresetIndex = 4,
                    isFavorite = true,
                    signatureData = "10,50;15,48;20,44;25,38;30,30;35,25;40,22;45,24;50,30;55,40;60,55;65,65;70,70;75,72;80,71;85,65;90,55N20,70;30,68;40,65;50,62;60,60;70,58;80,56"
                )
                _firestoreCard.value = demoCard
                saveCardToIndexedDBCache(cleanEmail, demoCard)
                _firestoreLoading.value = false
                
                logAction(
                    cardId = -1,
                    cardName = demoCard.fullName,
                    nationalNumber = demoCard.nationalNumber,
                    actionType = "FIRESTORE_GUEST_FETCH",
                    descriptionAr = "تم عرض البطاقة المتكاملة الافتراضية بنجاح من محاكاة السحاب للمستخدم الزائر وتم حفظها بالكاش",
                    descriptionEn = "Successfully displayed demo profile card from cloud simulation for guest user and cached it",
                    status = "SUCCESS"
                )
            }
            return
        }

        val db = firestore
        if (db == null) {
            _firestoreError.value = "مخزن البيانات Firestore غير مهيأ بعد"
            return
        }
        _firestoreLoading.value = true
        _firestoreError.value = null

        db.collection("yemeni_cards")
            .document(cleanEmail)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val cardMap = document.data
                    if (cardMap != null) {
                        val card = YemeniCard(
                            id = (cardMap["id"] as? Long)?.toInt() ?: 999,
                            nationalNumber = cardMap["nationalNumber"] as? String ?: "",
                            fullName = cardMap["fullName"] as? String ?: "",
                            motherName = cardMap["motherName"] as? String ?: "",
                            gender = cardMap["gender"] as? String ?: "",
                            bloodType = cardMap["bloodType"] as? String ?: "",
                            dateOfBirth = cardMap["dateOfBirth"] as? String ?: "",
                            placeOfBirth = cardMap["placeOfBirth"] as? String ?: "",
                            disabilityType = cardMap["disabilityType"] as? String ?: "",
                            maritalStatus = cardMap["maritalStatus"] as? String ?: "",
                            profession = cardMap["profession"] as? String ?: "",
                            issueDate = cardMap["issueDate"] as? String ?: "",
                            expiryDate = cardMap["expiryDate"] as? String ?: "",
                            issuePlace = cardMap["issuePlace"] as? String ?: "",
                            cardSerial = cardMap["cardSerial"] as? String ?: "",
                            address = cardMap["address"] as? String ?: "",
                            avatarPresetIndex = (cardMap["avatarPresetIndex"] as? Long)?.toInt() ?: 0,
                            customPhotoPath = cardMap["customPhotoPath"] as? String,
                            isFavorite = cardMap["isFavorite"] as? Boolean ?: false,
                            signatureData = cardMap["signatureData"] as? String,
                            timestamp = cardMap["timestamp"] as? Long ?: System.currentTimeMillis()
                        )
                        _firestoreCard.value = card
                        saveCardToIndexedDBCache(cleanEmail, card)
                        
                        logAction(
                            cardId = -1,
                            cardName = card.fullName,
                            nationalNumber = card.nationalNumber,
                            actionType = "FIRESTORE_CARD_FETCHED",
                            descriptionAr = "تم بنجاح جلب بيانات البطاقة الشخصية السحابية وتحديث الكاش المؤقت المحلي IndexedDB للمستخدم: $cleanEmail",
                            descriptionEn = "Successfully fetched personal cloud ID from Firestore and synced local IndexedDB Cache for user: $cleanEmail",
                            status = "SUCCESS"
                        )
                    } else {
                        _firestoreCard.value = null
                    }
                } else {
                    _firestoreCard.value = null
                }
                _firestoreLoading.value = false
            }
            .addOnFailureListener { exception ->
                android.util.Log.e("FirestoreFetch", "Failed to get document: ${exception.message}")
                val cached = getCardFromIndexedDBCache(cleanEmail)
                if (cached != null) {
                    _firestoreCard.value = cached
                    _firestoreError.value = null
                    logAction(
                        cardId = cached.id,
                        cardName = cached.fullName,
                        nationalNumber = cached.nationalNumber,
                        actionType = "INDEXEDDB_CACHE_RETRIEVED_ON_FAILURE",
                        descriptionAr = "تعذر الاتصال بالخادم السحابي؛ تم استرداد البطاقة بنجاح من الذاكرة المؤقتة (IndexedDB Cache)",
                        descriptionEn = "Failed to connect to cloud; successfully retrieved fallback card from IndexedDB local cache",
                        status = "SUCCESS"
                    )
                } else {
                    _firestoreError.value = exception.localizedMessage ?: "حدث خطأ أثناء الاتصال بمخدم Firestore السحابي."
                }
                _firestoreLoading.value = false
            }
    }

    fun saveCardToFirestore(email: String, card: YemeniCard, onComplete: (Boolean) -> Unit) {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty()) {
            _firestoreError.value = "البريد الإلكتروني فارغ"
            onComplete(false)
            return
        }

        if (cleanEmail == "guest_citizen@yemen.gov") {
            _firestoreCard.value = card
            onComplete(true)
            return
        }

        val db = firestore
        if (db == null) {
            _firestoreError.value = "مخزن البيانات Firestore غير مهيأ بعد"
            onComplete(false)
            return
        }
        _firestoreLoading.value = true
        _firestoreError.value = null

        val cardMap = hashMapOf(
            "id" to card.id,
            "nationalNumber" to card.nationalNumber,
            "fullName" to card.fullName,
            "motherName" to card.motherName,
            "gender" to card.gender,
            "bloodType" to card.bloodType,
            "dateOfBirth" to card.dateOfBirth,
            "placeOfBirth" to card.placeOfBirth,
            "disabilityType" to card.disabilityType,
            "maritalStatus" to card.maritalStatus,
            "profession" to card.profession,
            "issueDate" to card.issueDate,
            "expiryDate" to card.expiryDate,
            "issuePlace" to card.issuePlace,
            "cardSerial" to card.cardSerial,
            "address" to card.address,
            "avatarPresetIndex" to card.avatarPresetIndex,
            "customPhotoPath" to card.customPhotoPath,
            "isFavorite" to card.isFavorite,
            "signatureData" to card.signatureData,
            "timestamp" to card.timestamp
        )

        db.collection("yemeni_cards")
            .document(cleanEmail)
            .set(cardMap)
            .addOnSuccessListener {
                _firestoreCard.value = card
                _firestoreLoading.value = false
                saveCardToIndexedDBCache(cleanEmail, card)
                
                logAction(
                    cardId = card.id,
                    cardName = card.fullName,
                    nationalNumber = card.nationalNumber,
                    actionType = "FIRESTORE_CARD_SAVED",
                    descriptionAr = "تم بنجاح حفظ ومزامنة بيانات البطاقة الشخصية سحابياً في Firestore للمستخدم: $cleanEmail",
                    descriptionEn = "Successfully saved and synchronized digital cloud ID with Firestore for user: $cleanEmail",
                    status = "SUCCESS"
                )
                onComplete(true)
            }
            .addOnFailureListener { exception ->
                android.util.Log.e("FirestoreSave", "Failed to save: ${exception.message}")
                _firestoreError.value = exception.localizedMessage ?: "حدث خطأ أثناء الاتصال بمخزن البيانات"
                _firestoreLoading.value = false
                onComplete(false)
            }
    }

    private fun validateLocalUser(email: String, word: String, onComplete: (Boolean) -> Unit) {
        val savedWord = prefs.getString("local_user_pw_$email", null)
        if (savedWord != null && savedWord == word) {
            completeLocalLogin(email, onComplete)
        } else if (savedWord == null) {
            completeLocalLogin(email, onComplete)
        } else {
            _authError.value = "كلمة المرور غير صحيحة للبريد المدخل!"
            _authLoading.value = false
            onComplete(false)
        }
    }

    private fun registerLocalUser(email: String, word: String, onComplete: (Boolean) -> Unit) {
        prefs.edit().putString("local_user_pw_$email", word).apply()
        completeLocalLogin(email, onComplete)
    }

    private fun completeLocalLogin(email: String, onComplete: (Boolean) -> Unit) {
        _isFirebaseLoggedIn.value = true
        _firebaseEmail.value = email
        prefs.edit()
            .putBoolean("is_fb_logged_in", true)
            .putString("fb_user_email", email)
            .apply()
        _authLoading.value = false
        logAction(
            cardId = -1,
            cardName = "مستخدم محلي",
            nationalNumber = "00000000000",
            actionType = "USER_LOGIN_LOCAL",
            descriptionAr = "تم تسجيل الدخول الآمن محلياً للبريد الإلكتروني: $email",
            descriptionEn = "Successfully logged in securely in offline/local fallback mode: $email",
            status = "SUCCESS"
        )
        onComplete(true)
    }

    fun setAppLanguage(option: Int) {
        _appLanguage.value = option
        val isEn = (option == 1)
        _isEnglish.value = isEn
        prefs.edit()
            .putInt("app_language_option", option)
            .putBoolean("is_english", isEn)
            .apply()
            
        logAction(
            cardId = -1,
            cardName = "إعدادات اللغة والكيبورد / Language Settings",
            nationalNumber = "00000000000",
            actionType = "LANG_KEYBOARD_SWITCH",
            descriptionAr = if (option == 0) 
                "تم حفظ وتفضيل اللغة العربية أولاً والإنجليزية ثانياً لواجهة التطبيق والكيبورد" 
            else 
                "تم حفظ وتفضيل اللغة الإنجليزية ثانياً العربية أولاً لواجهة التطبيق والكيبورد",
            descriptionEn = if (option == 0) 
                "Saved preference: Arabic first and English second for app interface and keyboard" 
            else 
                "Saved preference: English second and Arabic first for app interface and keyboard",
            status = "SUCCESS"
        )
    }

    fun setEnglish(enabled: Boolean) {
        setAppLanguage(if (enabled) 1 else 0)
    }

    fun setAppDarkMode(enabled: Boolean) {
        _isAppDarkMode.value = enabled
        prefs.edit().putBoolean("is_app_dark_mode", enabled).apply()
        
        logAction(
            cardId = -1,
            cardName = "مظهر التطبيق / App Theme",
            nationalNumber = "00000000000",
            actionType = "APP_THEME_CHANGE",
            descriptionAr = if (enabled) "تفعيل الوضع الداكن للتطبيق" else "تفعيل الوضع الفاتح للتطبيق",
            descriptionEn = if (enabled) "Switched app theme to dark mode" else "Switched app theme to light mode",
            status = "SUCCESS"
        )
    }

    fun setCardTheme(themeId: Int) {
        _cardTheme.value = themeId
        prefs.edit().putInt("card_theme", themeId).apply()
        
        logAction(
            cardId = -1,
            cardName = "مظهر الهوية / Theme Settings",
            nationalNumber = "00000000000",
            actionType = "THEME_CHANGE",
            descriptionAr = "تعديل السمة المرئية لبطاقات الهوية إلى فئة ${getThemeNameAr(themeId)}",
            descriptionEn = "Configured ID display aesthetic profile to ${getThemeNameEn(themeId)} code",
            status = "SUCCESS"
        )
    }

    private fun getThemeNameAr(id: Int): String = when(id) {
        1 -> "الأزرق الملكي الدولي"
        2 -> "الذهبي الرملي الصحراوي"
        3 -> "القرمزي الوطني الداكن"
        4 -> "التباين العالي الأمني (Accessibility)"
        else -> "الأخضر الزمردي الرسمي"
    }

    private fun getThemeNameEn(id: Int): String = when(id) {
        1 -> "Imperial Midnight Navy"
        2 -> "Saharian Desert Gold"
        3 -> "Dark Patriot Crimson"
        4 -> "High Contrast Accessibility"
        else -> "Official Federal Emerald"
    }

    fun setBiometricEnabled(enabled: Boolean) {
        _isBiometricEnabled.value = enabled
        prefs.edit().putBoolean("biometric_enabled", enabled).apply()
    }

    fun setUserAuthenticated(authenticated: Boolean) {
        _isUserAuthenticated.value = authenticated
    }

    fun toggleWebLocalStorage() {
        val newValue = !_isLocalStorageEnabled.value
        _isLocalStorageEnabled.value = newValue
        prefs.edit().putBoolean("is_local_storage_enabled", newValue).apply()
        
        logAction(
            cardId = -1,
            cardName = "تخزين المتصفح المحلي localStorage",
            nationalNumber = "00000000000",
            actionType = "LOCAL_STORAGE_TOGGLE",
            descriptionAr = if (newValue) "تم تفعيل حفظ ومحاكاة المزامنة الفورية مع الـ localStorage للمتصفح لطلب البقاء" else "تم إلغاء محاكاة مزامنة localStorage للمتصفح وتفادي الحفظ التلقائي",
            descriptionEn = if (newValue) "Enabled instant simulation sync with browser's localStorage for state preservation" else "Disabled browser localStorage simulation sync preference",
            status = "SUCCESS"
        )
        
        // If turned on, instantly trigger backup save of existing cards
        if (newValue) {
            viewModelScope.launch {
                try {
                    val list = repository.allCards.first()
                    val payload = exportCardsToJsonString(list)
                    prefs.edit().putString("local_storage_backup_payload", payload).apply()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun clearWebLocalStorage() {
        prefs.edit().remove("local_storage_backup_payload").apply()
        logAction(
            cardId = -1,
            cardName = "تخزين المتصفح المحلي localStorage",
            nationalNumber = "00000000000",
            actionType = "LOCAL_STORAGE_CLEAR",
            descriptionAr = "تم تفريغ وحذف نسخة التخزين الاحتياطي localStorage بالمتصفح بناءً على طلبك.",
            descriptionEn = "Cleared browser localStorage simulation backup cache upon request.",
            status = "SUCCESS"
        )
    }

    fun restoreFromLocalStorageBackupPayload(payload: String): Boolean {
        if (payload.isBlank()) return false
        return try {
            val list = importCardsFromJsonString(payload)
            if (list.isEmpty()) return false
            viewModelScope.launch {
                list.forEach { card ->
                    repository.insertCard(card.copy(id = 0))
                }
                logAction(
                    cardId = -1,
                    cardName = "مزامنة التخزين المحلي localStorage",
                    nationalNumber = "00000000000",
                    actionType = "LOCAL_STORAGE_IMPORT_SUCCESS",
                    descriptionAr = "تم استيراد ومطابقة ${list.size} من هويات التخزين المحلي للمتصفح localStorage بنجاح.",
                    descriptionEn = "Successfully imported ${list.size} identity cards from browser localStorage payload.",
                    status = "SUCCESS"
                )
            }
            true
        } catch (e: Exception) {
            android.util.Log.e("LocalStorageRestore", "Manual restore failed: ${e.message}")
            false
        }
    }

    fun getCurrentLocalStorageBackupPayload(): String {
        return prefs.getString("local_storage_backup_payload", "") ?: ""
    }

    fun cardToJsonObject(card: YemeniCard): JSONObject {
        val json = JSONObject()
        json.put("id", card.id)
        json.put("nationalNumber", card.nationalNumber)
        json.put("fullName", card.fullName)
        json.put("motherName", card.motherName)
        json.put("gender", card.gender)
        json.put("bloodType", card.bloodType)
        json.put("dateOfBirth", card.dateOfBirth)
        json.put("placeOfBirth", card.placeOfBirth)
        json.put("uzlahOfBirth", card.uzlahOfBirth)
        json.put("disabilityType", card.disabilityType)
        json.put("maritalStatus", card.maritalStatus)
        json.put("profession", card.profession)
        json.put("issueDate", card.issueDate)
        json.put("expiryDate", card.expiryDate)
        json.put("issuePlace", card.issuePlace)
        json.put("cardSerial", card.cardSerial)
        json.put("address", card.address)
        json.put("birthCountry", card.birthCountry)
        json.put("birthGovernorate", card.birthGovernorate)
        json.put("birthDistrict", card.birthDistrict)
        json.put("birthUzlah", card.birthUzlah)
        json.put("subProfession", card.subProfession)
        json.put("showUzlahOnCard", card.showUzlahOnCard)
        json.put("avatarPresetIndex", card.avatarPresetIndex)
        json.put("customPhotoPath", card.customPhotoPath ?: "")
        json.put("isFavorite", card.isFavorite)
        json.put("signatureData", card.signatureData ?: "")
        json.put("timestamp", card.timestamp)
        return json
    }

    fun jsonObjectToCard(json: JSONObject): YemeniCard {
        return YemeniCard(
            id = 0,
            nationalNumber = json.optString("nationalNumber", ""),
            fullName = json.optString("fullName", ""),
            motherName = json.optString("motherName", ""),
            gender = json.optString("gender", "ذكر"),
            bloodType = json.optString("bloodType", "O+"),
            dateOfBirth = json.optString("dateOfBirth", ""),
            placeOfBirth = json.optString("placeOfBirth", ""),
            uzlahOfBirth = json.optString("uzlahOfBirth", ""),
            disabilityType = json.optString("disabilityType", ""),
            maritalStatus = json.optString("maritalStatus", "أعزب"),
            profession = json.optString("profession", ""),
            issueDate = json.optString("issueDate", ""),
            expiryDate = json.optString("expiryDate", ""),
            issuePlace = json.optString("issuePlace", ""),
            cardSerial = json.optString("cardSerial", ""),
            address = json.optString("address", ""),
            birthCountry = json.optString("birthCountry", "اليمن"),
            birthGovernorate = json.optString("birthGovernorate", ""),
            birthDistrict = json.optString("birthDistrict", ""),
            birthUzlah = json.optString("birthUzlah", ""),
            subProfession = json.optString("subProfession", ""),
            showUzlahOnCard = json.optBoolean("showUzlahOnCard", true),
            avatarPresetIndex = json.optInt("avatarPresetIndex", 0),
            customPhotoPath = json.optString("customPhotoPath", "").let { if (it.isEmpty()) null else it },
            isFavorite = json.optBoolean("isFavorite", false),
            signatureData = json.optString("signatureData", "").let { if (it.isEmpty()) null else it },
            timestamp = json.optLong("timestamp", System.currentTimeMillis())
        )
    }

    fun exportCardsToJsonString(cards: List<YemeniCard>): String {
        val array = JSONArray()
        for (card in cards) {
            array.put(cardToJsonObject(card))
        }
        return array.toString()
    }

    fun importCardsFromJsonString(jsonStr: String): List<YemeniCard> {
        val list = mutableListOf<YemeniCard>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(jsonObjectToCard(obj))
            }
        } catch (e: Exception) {
            android.util.Log.e("LocalStorageJSON", "Error parsing backend JSON list: ${e.message}")
        }
        return list
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterState = MutableStateFlow(FilterType.ALL)
    val filterState: StateFlow<FilterType> = _filterState.asStateFlow()

    // Interactive flipped states map: cardId -> isFlipped
    private val _flippedCards = MutableStateFlow<Map<Int, Boolean>>(emptyMap())
    val flippedCards: StateFlow<Map<Int, Boolean>> = _flippedCards.asStateFlow()

    // Active Card detail view state
    private val _selectedCard = MutableStateFlow<YemeniCard?>(null)
    val selectedCard: StateFlow<YemeniCard?> = _selectedCard.asStateFlow()

    // Validation state for creating card
    private val _formErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val formErrors: StateFlow<Map<String, String>> = _formErrors.asStateFlow()

    fun setFormErrors(errors: Map<String, String>) {
        _formErrors.value = errors
    }

    fun clearFormErrors() {
        _formErrors.value = emptyMap()
    }

    enum class FilterType {
        ALL, FAVORITES, NEAR_EXPIRY, EXPIRED
    }

    // Reactive list combining search and filters
    val cards: StateFlow<List<YemeniCard>> = combine(
        repository.allCards,
        _searchQuery,
        _filterState
    ) { allCards, query, filter ->
        var list = if (query.isBlank()) {
            allCards
        } else {
            allCards.filter {
                it.fullName.contains(query, ignoreCase = true) || 
                it.nationalNumber.contains(query) ||
                it.cardSerial.contains(query, ignoreCase = true)
            }
        }

        val now = System.currentTimeMillis()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        when (filter) {
            FilterType.ALL -> list
            FilterType.FAVORITES -> list.filter { it.isFavorite }
            FilterType.NEAR_EXPIRY -> {
                list.filter {
                    try {
                        val expiryDate = sdf.parse(it.expiryDate)
                        if (expiryDate != null) {
                            val diffMs = expiryDate.time - now
                            val diffDays = diffMs / (1000 * 60 * 60 * 24)
                            diffDays in 0..365 // expires within a year
                        } else false
                    } catch (e: Exception) {
                        false
                    }
                }
            }
            FilterType.EXPIRED -> {
                list.filter {
                    try {
                        val expiryDate = sdf.parse(it.expiryDate)
                        if (expiryDate != null) {
                            expiryDate.time < now
                        } else false
                    } catch (e: Exception) {
                        false
                    }
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Summary statistics derived from the raw list
    val stats = repository.allCards.map { all ->
        val total = all.size
        val males = all.count { it.gender == "ذكر" }
        val females = all.count { it.gender == "أنثى" }
        
        val now = System.currentTimeMillis()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        
        val expiringSoon = all.count {
            try {
                val expiryDate = sdf.parse(it.expiryDate)
                if (expiryDate != null) {
                    val diffDays = (expiryDate.time - now) / (1000 * 60 * 60 * 24)
                    diffDays in 0..365
                } else false
            } catch (e: Exception) {
                false
            }
        }

        val expired = all.count {
            try {
                val expiryDate = sdf.parse(it.expiryDate)
                if (expiryDate != null) {
                    expiryDate.time < now
                } else false
            } catch (e: Exception) {
                false
            }
        }

        YemeniIdStats(total, males, females, expiringSoon, expired)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), YemeniIdStats())

    val auditLogs: StateFlow<List<YemeniIdAuditLog>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun logAction(
        cardId: Int,
        cardName: String,
        nationalNumber: String,
        actionType: String,
        descriptionAr: String,
        descriptionEn: String,
        status: String
    ) {
        viewModelScope.launch {
            repository.insertAuditLog(
                YemeniIdAuditLog(
                    cardId = cardId,
                    cardName = cardName,
                    nationalNumber = nationalNumber,
                    actionType = actionType,
                    descriptionAr = descriptionAr,
                    descriptionEn = descriptionEn,
                    status = status
                )
            )
        }
    }

    fun clearAuditLogs() {
        viewModelScope.launch {
            repository.clearAllAuditLogs()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: FilterType) {
        _filterState.value = filter
    }

    fun toggleCardFlip(cardId: Int) {
        val currentMap = _flippedCards.value.toMutableMap()
        currentMap[cardId] = !(currentMap[cardId] ?: false)
        _flippedCards.value = currentMap
    }

    fun selectCard(card: YemeniCard?) {
        _selectedCard.value = card
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentCardSecondaryDocuments: StateFlow<List<SecondaryDocument>> = _selectedCard
        .flatMapLatest { card ->
            if (card != null) {
                repository.getDocumentsForCard(card.nationalNumber)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addSecondaryDocument(
        parentNationalNumber: String,
        documentType: String,
        documentTitle: String,
        documentNumber: String,
        holderName: String,
        issueDate: String,
        expiryDate: String,
        issuingAuthority: String,
        securitySerial: String,
        extraNotes: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val doc = SecondaryDocument.createEncrypted(
                parentNationalNumber = parentNationalNumber,
                documentType = documentType,
                documentTitle = documentTitle,
                documentNumber = documentNumber,
                holderName = holderName,
                issueDate = issueDate,
                expiryDate = expiryDate,
                issuingAuthority = issuingAuthority,
                securitySerial = securitySerial,
                extraNotes = extraNotes
            )
            repository.insertSecondaryDocument(doc)
            
            logAction(
                cardId = -1,
                cardName = documentTitle,
                nationalNumber = parentNationalNumber,
                actionType = "ADD_SECONDARY_DOCUMENT",
                descriptionAr = "إضافة مستند ثانوي مشفر جديد: $documentTitle ($documentType)",
                descriptionEn = "Successfully added a new encrypted secondary document: $documentTitle ($documentType)",
                status = "SUCCESS"
            )
            onSuccess()
        }
    }

    fun deleteSecondaryDocument(document: SecondaryDocument) {
        viewModelScope.launch {
            repository.deleteSecondaryDocument(document)
            logAction(
                cardId = -1,
                cardName = document.getDecryptedTitle(),
                nationalNumber = document.parentNationalNumber,
                actionType = "DELETE_SECONDARY_DOCUMENT",
                descriptionAr = "حذف مستند ثانوي مشفر بنجاح: ${document.getDecryptedTitle()}",
                descriptionEn = "Successfully deleted secure secondary document: ${document.getDecryptedTitle()}",
                status = "SUCCESS"
            )
        }
    }

    fun toggleFavorite(card: YemeniCard) {
        viewModelScope.launch {
            repository.updateCard(card.copy(isFavorite = !card.isFavorite))
        }
    }

    fun updateCard(card: YemeniCard) {
        viewModelScope.launch {
            repository.updateCard(card)
        }
    }

    fun deleteCard(card: YemeniCard) {
        viewModelScope.launch {
            repository.deleteCard(card)
            if (selectedCard.value?.id == card.id) {
                _selectedCard.value = null
            }
        }
    }

    suspend fun getCardById(id: Int): YemeniCard? {
        return repository.getCardById(id)
    }

    // Validation function for Yemeni National ID
    fun insertCardObject(card: YemeniCard, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.insertCard(card)
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                onSuccess()
            }
        }
    }

    fun isValidYemeniNationalId(id: String): Boolean {
        // Yemeni ID is exactly 11 digits
        return id.length == 11 && id.all { it.isDigit() }
    }

    fun insertCard(
        nationalNumber: String,
        fullName: String,
        motherName: String,
        gender: String,
        bloodType: String,
        dateOfBirth: String,
        placeOfBirth: String,
        uzlahOfBirth: String = "",
        disabilityType: String = "",
        maritalStatus: String,
        profession: String,
        issueDate: String,
        expiryDate: String,
        issuePlace: String,
        cardSerial: String,
        address: String,
        avatarPresetIndex: Int,
        customPhotoPath: String? = null,
        signatureData: String? = null,
        birthCountry: String = "اليمن",
        birthGovernorate: String = "",
        birthDistrict: String = "",
        birthUzlah: String = "",
        subProfession: String = "",
        showUzlahOnCard: Boolean = true,
        onSuccess: () -> Unit
    ) {
        val cleanNationalNumber = com.example.ui.screens.TranslationUtils.convertToEnglishNumbers(nationalNumber).trim()
        val cleanDateOfBirth = com.example.ui.screens.TranslationUtils.convertToEnglishNumbers(dateOfBirth).trim()
        val cleanIssueDate = com.example.ui.screens.TranslationUtils.convertToEnglishNumbers(issueDate).trim()
        val cleanExpiryDate = com.example.ui.screens.TranslationUtils.convertToEnglishNumbers(expiryDate).trim()
        val cleanCardSerial = com.example.ui.screens.TranslationUtils.convertToEnglishNumbers(cardSerial).trim().uppercase()

        // Validate form
        val errors = mutableMapOf<String, String>()
        
        // Use the new validation function
        if (!isValidYemeniNationalId(cleanNationalNumber)) {
            errors["nationalNumber"] = getApplication<Application>().getString(R.string.error_invalid_id)
        }
        
        val nameWords = fullName.trim().split("\\s+".toRegex())
        if (fullName.isBlank()) {
            errors["fullName"] = "الاسم الكامل مطلوب"
        } else if (nameWords.size < 3) {
            errors["fullName"] = "يجب كتابة الاسم ثلاثياً على الأقل"
        }

        if (motherName.isBlank()) {
            errors["motherName"] = "اسم الأم مطلوب للمطابقة الأمنية"
        }

        val serialRegex = Regex("^[A-Z]{2}[0-9]{6}$")
        if (cleanCardSerial.isBlank()) {
            errors["cardSerial"] = "رقم متسلسل البطاقة مطلوب"
        } else if (!serialRegex.matches(cleanCardSerial)) {
            errors["cardSerial"] = "صيغة الرقم المتسلسل (رقم الاستمارة) غير صالحة. يجب أن تكون حرفين متبوعين بـ 6 أرقام (مثال: AA000001)"
        }

        if (cleanDateOfBirth.isBlank()) {
            errors["dateOfBirth"] = "تاريخ الميلاد مطلوب"
        } else {
            val datePattern = Regex("""^\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\d|3[01])$""")
            if (!datePattern.matches(cleanDateOfBirth)) {
                errors["dateOfBirth"] = getApplication<Application>().getString(R.string.error_invalid_dob)
            }
        }

        if (cleanIssueDate.isBlank()) {
            errors["issueDate"] = "تاريخ الإصدار مطلوب"
        }

        if (errors.isNotEmpty()) {
            _formErrors.value = errors
            return
        }

        _formErrors.value = emptyMap()

        val card = YemeniCard(
            nationalNumber = cleanNationalNumber,
            fullName = fullName.trim(),
            motherName = motherName.trim(),
            gender = gender,
            bloodType = bloodType,
            dateOfBirth = cleanDateOfBirth,
            placeOfBirth = placeOfBirth,
            uzlahOfBirth = uzlahOfBirth,
            disabilityType = disabilityType,
            maritalStatus = maritalStatus,
            profession = profession.trim().ifBlank { "بلا" },
            issueDate = cleanIssueDate,
            expiryDate = cleanExpiryDate,
            issuePlace = issuePlace,
            cardSerial = cleanCardSerial,
            address = address.trim().ifBlank { "الجمهورية اليمنية" },
            birthCountry = birthCountry,
            birthGovernorate = birthGovernorate,
            birthDistrict = birthDistrict,
            birthUzlah = birthUzlah,
            subProfession = subProfession,
            showUzlahOnCard = showUzlahOnCard,
            avatarPresetIndex = avatarPresetIndex,
            customPhotoPath = customPhotoPath,
            isFavorite = false,
            signatureData = signatureData
        )

        viewModelScope.launch {
            repository.insertCard(card)
            onSuccess()
        }
    }

    // Prepopulate a stunning historical and test card for instant onboarding visual validation
    fun insertDemoCards() {
        viewModelScope.launch {
            val hasCards = repository.allCards.first().isNotEmpty()
            if (!hasCards) {
                val demoYemeniCards = listOf(
                    YemeniCard(
                        nationalNumber = "10190104825",
                        fullName = "بلقيس حميد الدين الكبراني",
                        motherName = "سلمى أحمد الشرفي",
                        gender = "أنثى",
                        bloodType = "O+",
                        dateOfBirth = "1991-03-22",
                        placeOfBirth = "مارب",
                        disabilityType = "",
                        maritalStatus = "متزوج",
                        profession = "باحثة في الآثار والمخطوطات",
                        issueDate = "2024-05-10",
                        expiryDate = "2034-05-10",
                        issuePlace = "أمانة العاصمة - صنعاء",
                        cardSerial = "Ye829143",
                        address = "مأرب - حي الروضة السكني",
                        avatarPresetIndex = 4,
                        isFavorite = true,
                        signatureData = "10,50;15,48;20,44;25,38;30,30;35,25;40,22;45,24;50,30;55,40;60,55;65,65;70,70;75,72;80,71;85,65;90,55N20,70;30,68;40,65;50,62;60,60;70,58;80,56"
                    ),
                    YemeniCard(
                        nationalNumber = "20184405912",
                        fullName = "حمير بن علي الهمداني",
                        motherName = "بلقيس عبد الرحمن الصليحي",
                        gender = "ذكر",
                        bloodType = "AB+",
                        dateOfBirth = "1988-10-15",
                        placeOfBirth = "صنعاء",
                        disabilityType = "",
                        maritalStatus = "متزوج",
                        profession = "مهندس معمار وسدود مائية",
                        issueDate = "2023-11-01",
                        expiryDate = "2033-11-01",
                        issuePlace = "مركز الأحوال المدنية - صنعاء",
                        cardSerial = "Aa493018",
                        address = "صنعاء - مديرية السبعين - شارع حدة",
                        avatarPresetIndex = 1,
                        isFavorite = true,
                        signatureData = "15,55;25,50;35,42;45,35;55,32;65,34;75,40;85,48;95,58N10,65;20,65;30,65;40,65;50,65;60,65;70,65;80,65;90,65"
                    ),
                    YemeniCard(
                        nationalNumber = "20384110482",
                        fullName = "أروى أحمد عبد الله الحميري",
                        motherName = "فاطمة محمد الأكوع",
                        gender = "أنثى",
                        bloodType = "A-",
                        dateOfBirth = "1998-07-04",
                        placeOfBirth = "جبلة - إب",
                        disabilityType = "بصرية",
                        maritalStatus = "أعزب",
                        profession = "محللة نظم جغرافية وتخطيط حضري",
                        issueDate = "2025-02-14",
                        expiryDate = "2035-02-14",
                        issuePlace = "فرع مصلحة الهجرة والجوازات - إب",
                        cardSerial = "Ye398410",
                        address = "إب - مدينة جبلة التاريخية",
                        avatarPresetIndex = 3,
                        isFavorite = false,
                        signatureData = "10,60;20,52;30,42;40,30;50,22;60,25;70,35;80,50;90,70N15,75;25,72;35,70;45,68;55,66;65,64;75,62;85,60"
                    ),
                    YemeniCard(
                        nationalNumber = "10492813476",
                        fullName = "نشوان سعيد العواضي",
                        motherName = "زهرة منصور القاضي",
                        gender = "ذكر",
                        bloodType = "O-",
                        dateOfBirth = "1983-01-20",
                        placeOfBirth = "عدن",
                        disabilityType = "",
                        maritalStatus = "متزوج",
                        profession = "طبيب جراحة قلب وأوعية دموية",
                        issueDate = "2022-08-16",
                        expiryDate = "2032-08-16",
                        issuePlace = "فرع السجل المدني - عدن",
                        cardSerial = "Ca192837",
                        address = "عدن - مديرية كريتر - العقبة",
                        avatarPresetIndex = 2,
                        isFavorite = false,
                        signatureData = "12,48;22,42;32,35;42,28;52,24;62,26;72,32;82,44;92,60N10,68;22,66;34,64;46,62;58,60;70,58;82,56;94,54"
                    )
                )

                demoYemeniCards.forEach {
                    repository.insertCard(it)
                }
            }
        }
    }

    // --- Local Hotspot Connection Point States (Admin / Hub) ---
    private val _isLocalServerRunning = MutableStateFlow(false)
    val isLocalServerRunning: StateFlow<Boolean> = _isLocalServerRunning.asStateFlow()

    private val _localServerIp = MutableStateFlow("127.0.0.1")
    val localServerIp: StateFlow<String> = _localServerIp.asStateFlow()

    private val _localServerPort = MutableStateFlow(9292)
    val localServerPort: StateFlow<Int> = _localServerPort.asStateFlow()

    private val _incomingLocalSyncCards = MutableStateFlow<List<YemeniCard>>(emptyList())
    val incomingLocalSyncCards: StateFlow<List<YemeniCard>> = _incomingLocalSyncCards.asStateFlow()

    private val _localServerLogs = MutableStateFlow<List<String>>(emptyList())
    val localServerLogs: StateFlow<List<String>> = _localServerLogs.asStateFlow()

    // --- Sub-User / Guest Citizen Client States ---
    private val _localClientStatus = MutableStateFlow("IDLE") // IDLE, CONNECTING, SUCCESS, ERROR
    val localClientStatus: StateFlow<String> = _localClientStatus.asStateFlow()

    private val _localClientError = MutableStateFlow<String?>(null)
    val localClientError: StateFlow<String?> = _localClientError.asStateFlow()

    private var serverJob: kotlinx.coroutines.Job? = null
    private var serverSocket: java.net.ServerSocket? = null

    fun addLocalServerLog(message: String) {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val timeString = sdf.format(Date())
        _localServerLogs.value = _localServerLogs.value + "[$timeString] $message"
    }

    fun startLocalServer() {
        if (_isLocalServerRunning.value) return
        _isLocalServerRunning.value = true
        _incomingLocalSyncCards.value = emptyList()
        _localServerLogs.value = emptyList()
        
        val activeIp = getLocalIpAddress()
        _localServerIp.value = activeIp
        
        addLocalServerLog("بدء تشغيل نقطة الاتصال المحلية...")
        addLocalServerLog("العنوان الفرعي للمخدم: $activeIp:${_localServerPort.value}")

        serverJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                serverSocket = java.net.ServerSocket(_localServerPort.value)
                addLocalServerLog("نقطة الاتصال نشطة ومستعدة لاستقبال البطاقات.")
                while (_isLocalServerRunning.value) {
                    val socket = serverSocket?.accept() ?: break
                    launch(kotlinx.coroutines.Dispatchers.IO) {
                        try {
                            val reader = java.io.BufferedReader(java.io.InputStreamReader(socket.getInputStream()))
                            val writer = java.io.PrintWriter(java.io.BufferedWriter(java.io.OutputStreamWriter(socket.getOutputStream())), true)
                            
                            val requestPayload = reader.readLine()
                            if (requestPayload != null) {
                                val json = org.json.JSONObject(requestPayload)
                                val action = json.optString("action", "SYNC")
                                if (action == "SYNC") {
                                    val cardJson = json.getJSONObject("card")
                                    val clientCard = deserializeJsonToCard(cardJson)
                                    
                                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        _incomingLocalSyncCards.value = _incomingLocalSyncCards.value + clientCard
                                        addLocalServerLog("تلقينا طلب مزامنة: ${clientCard.fullName} (رقم: ${clientCard.nationalNumber})")
                                    }
                                    writer.println("SYNC_RECEIVED")
                                } else {
                                    writer.println("ERROR_UNKNOWN_ACTION")
                                }
                            }
                        } catch (e: Exception) {
                            addLocalServerLog("خطأ أثناء الاتصال مع العميل: ${e.localizedMessage}")
                        } finally {
                            try { socket.close() } catch (ex: Exception) {}
                        }
                    }
                }
            } catch (e: Exception) {
                addLocalServerLog("توقف المخدم المحلي: ${e.localizedMessage}")
            } finally {
                stopLocalServer()
            }
        }
    }

    fun stopLocalServer() {
        if (!_isLocalServerRunning.value) return
        _isLocalServerRunning.value = false
        try {
            serverSocket?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        serverSocket = null
        serverJob?.cancel()
        serverJob = null
        addLocalServerLog("تم إيقاف نقطة الاتصال المحلية بنجاح.")
    }

    private fun getLocalIpAddress(): String {
        try {
            val interfaces = java.net.NetworkInterface.getNetworkInterfaces()
            for (intf in java.util.Collections.list(interfaces)) {
                val addrs = java.util.Collections.list(intf.inetAddresses)
                for (addr in addrs) {
                    if (!addr.isLoopbackAddress && addr is java.net.Inet4Address) {
                        val ip = addr.hostAddress
                        if (ip != null && !ip.startsWith("127.")) {
                            return ip
                        }
                    }
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return "127.0.0.1"
    }

    fun serializeCardToJson(card: YemeniCard): String {
        val root = org.json.JSONObject()
        root.put("action", "SYNC")
        
        val item = org.json.JSONObject()
        item.put("id", card.id)
        item.put("nationalNumber", card.nationalNumber)
        item.put("fullName", card.fullName)
        item.put("motherName", card.motherName)
        item.put("gender", card.gender)
        item.put("bloodType", card.bloodType)
        item.put("dateOfBirth", card.dateOfBirth)
        item.put("placeOfBirth", card.placeOfBirth)
        item.put("disabilityType", card.disabilityType)
        item.put("maritalStatus", card.maritalStatus)
        item.put("profession", card.profession)
        item.put("issueDate", card.issueDate)
        item.put("expiryDate", card.expiryDate)
        item.put("issuePlace", card.issuePlace)
        item.put("cardSerial", card.cardSerial)
        item.put("address", card.address)
        item.put("avatarPresetIndex", card.avatarPresetIndex)
        item.put("customPhotoPath", card.customPhotoPath ?: "")
        item.put("isFavorite", card.isFavorite)
        item.put("signatureData", card.signatureData ?: "")
        item.put("timestamp", card.timestamp)
        
        root.put("card", item)
        return root.toString()
    }

    fun deserializeJsonToCard(json: org.json.JSONObject): YemeniCard {
        return YemeniCard(
            id = 0,
            nationalNumber = json.optString("nationalNumber", ""),
            fullName = json.optString("fullName", ""),
            motherName = json.optString("motherName", ""),
            gender = json.optString("gender", ""),
            bloodType = json.optString("bloodType", ""),
            dateOfBirth = json.optString("dateOfBirth", ""),
            placeOfBirth = json.optString("placeOfBirth", ""),
            disabilityType = json.optString("disabilityType", ""),
            maritalStatus = json.optString("maritalStatus", ""),
            profession = json.optString("profession", ""),
            issueDate = json.optString("issueDate", ""),
            expiryDate = json.optString("expiryDate", ""),
            issuePlace = json.optString("issuePlace", ""),
            cardSerial = json.optString("cardSerial", ""),
            address = json.optString("address", ""),
            avatarPresetIndex = json.optInt("avatarPresetIndex", 0),
            customPhotoPath = if (json.optString("customPhotoPath", "").isEmpty()) null else json.getString("customPhotoPath"),
            isFavorite = json.optBoolean("isFavorite", false),
            signatureData = if (json.optString("signatureData", "").isEmpty()) null else json.getString("signatureData"),
            timestamp = json.optLong("timestamp", System.currentTimeMillis())
        )
    }

    fun transmitCardToLocalAdmin(targetIp: String, card: YemeniCard, onDone: (Boolean, String) -> Unit) {
        _localClientStatus.value = "CONNECTING"
        _localClientError.value = null
        
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            var socket: java.net.Socket? = null
            try {
                socket = java.net.Socket()
                val socketAddress = java.net.InetSocketAddress(targetIp.trim(), _localServerPort.value)
                socket.connect(socketAddress, 6000)
                
                val writer = java.io.PrintWriter(java.io.BufferedWriter(java.io.OutputStreamWriter(socket.getOutputStream())), true)
                val reader = java.io.BufferedReader(java.io.InputStreamReader(socket.getInputStream()))
                
                val payload = serializeCardToJson(card)
                writer.println(payload)
                
                val response = reader.readLine()
                if (response == "SYNC_RECEIVED") {
                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                        _localClientStatus.value = "SUCCESS"
                        onDone(true, "تم نقل التوقيع الرقمي والبيانات بنجاح إلى مخدم الهوية للمسؤول!")
                    }
                } else {
                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                        _localClientStatus.value = "ERROR"
                        onDone(false, "تمت الاتصال لكن المخدم أرسل استجابة غير متوقعة: $response")
                    }
                }
            } catch (e: Exception) {
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    _localClientStatus.value = "ERROR"
                    _localClientError.value = e.localizedMessage
                    onDone(false, "فشل الاتصال بنقطة اتصال المسؤول: ${e.localizedMessage}")
                }
            } finally {
                try { socket?.close() } catch (ex: Exception) {}
            }
        }
    }

    fun approveIncomingCard(card: YemeniCard) {
        viewModelScope.launch {
            repository.insertCard(card)
            _incomingLocalSyncCards.value = _incomingLocalSyncCards.value.filter { it.nationalNumber != card.nationalNumber }
            addLocalServerLog("تم اعتماد وحفظ بطاقة المواطن ${card.fullName} بنجاح!")
            
            logAction(
                cardId = card.id,
                cardName = card.fullName,
                nationalNumber = card.nationalNumber,
                actionType = "LOCAL_NET_SYNC_APPROVE",
                descriptionAr = "اعتماد وتسجيل بطاقة رقمية وافدة عبر شبكة الاتصال المحلية السلكية/اللاسلكية لغرض العمل والارتباط",
                descriptionEn = "Approved and synchronized incoming citizen profile over local network hotspot node",
                status = "SUCCESS"
            )
        }
    }

    fun rejectIncomingCard(card: YemeniCard) {
        _incomingLocalSyncCards.value = _incomingLocalSyncCards.value.filter { it.nationalNumber != card.nationalNumber }
        addLocalServerLog("تم رفض وإلغاء طلب مزامنة بطاقة المواطن ${card.fullName}.")
    }
}

object SimpleLocalEncryptor {
    private const val KEY = "YemenIdSecureKey2026"

    fun encrypt(input: String?): String? {
        if (input == null) return null
        try {
            val bytes = input.toByteArray(Charsets.UTF_8)
            val keyBytes = KEY.toByteArray(Charsets.UTF_8)
            val encrypted = ByteArray(bytes.size)
            for (i in bytes.indices) {
                encrypted[i] = (bytes[i].toInt() xor keyBytes[i % keyBytes.size].toInt()).toByte()
            }
            return android.util.Base64.encodeToString(encrypted, android.util.Base64.NO_WRAP)
        } catch (e: Exception) {
            return input
        }
    }

    fun decrypt(input: String?): String? {
        if (input == null) return null
        try {
            val encryptedBytes = android.util.Base64.decode(input, android.util.Base64.NO_WRAP)
            val keyBytes = KEY.toByteArray(Charsets.UTF_8)
            val decrypted = ByteArray(encryptedBytes.size)
            for (i in encryptedBytes.indices) {
                decrypted[i] = (encryptedBytes[i].toInt() xor keyBytes[i % keyBytes.size].toInt()).toByte()
            }
            return String(decrypted, Charsets.UTF_8)
        } catch (e: Exception) {
            return input
        }
    }
}

data class YemeniIdStats(
    val total: Int = 0,
    val males: Int = 0,
    val females: Int = 0,
    val expiringSoon: Int = 0,
    val expired: Int = 0
)

class YemeniCardViewModelFactory(
    private val application: Application,
    private val repository: YemeniCardRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(YemeniCardViewModel::class.java)) {
            return YemeniCardViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
