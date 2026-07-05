package com.example.ui.screens

import androidx.compose.runtime.Composable
import com.example.data.YemeniCard

object TranslationUtils {

    // Converts Arabic digits (٠-٩) to Western/English digits (0-9).
    fun convertToEnglishNumbers(input: String): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        val englishDigits = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
        var result = input
        for (i in 0..9) {
            result = result.replace(arabicDigits[i], englishDigits[i])
        }
        return result
    }

    // Translate static field values if English is selected
    fun translateGender(gender: String, isEnglish: Boolean): String {
        if (!isEnglish) return gender
        return when (gender) {
            "ذكر" -> "Male"
            "أنثى" -> "Female"
            else -> "Male"
        }
    }

    fun translateMaritalStatus(status: String, isEnglish: Boolean): String {
        if (!isEnglish) return status
        return when (status) {
            "أعزب" -> "Single"
            "متزوج" -> "Married"
            "مطلق" -> "Divorced"
            "أرمل" -> "Widowed"
            else -> "Single"
        }
    }

    private val translations = mapOf(
        // General & Header
        "app_title" to Pair("نظام الهوية الآلية", "Automated ID System"),
        "app_sub" to Pair("الجمهورية اليمنية - وزارة الداخلية", "Republic of Yemen - Ministry of Interior"),
        "yemen" to Pair("الجمهورية اليمنية", "REPUBLIC OF YEMEN"),
        "moi" to Pair("وزارة الداخلية", "Ministry of Interior"),
        "card_title_ar" to Pair("البطاقة الشخصية الآلية", "AUTOMATED PERSONAL CARD"),
        "card_title_en" to Pair("AUTOMATED PERSONAL CARD", "AUTOMATED PERSONAL CARD"),
        "yemeni_national_id" to Pair("محفظة الهوية الوطنية", "Yemeni National ID Wallet"),

        // Filter buttons
        "all" to Pair("الكل", "All"),
        "favorites" to Pair("المفضلة", "Favorites"),
        "near_expiry" to Pair("توشك على الانتهاء", "Near Expiry"),
        "expired" to Pair("منتهية الصلاحية", "Expired"),
        "expiring_soon_pill" to Pair("بحاجة لتجديد", "Action Needed"),

        // Search
        "search_hint" to Pair("ابحث بالاسم، الرقم الوطني أو السجل...", "Search by name, national ID or serial..."),
        "no_cards" to Pair("لا توجد بطاقات مسجلة بعد", "No Registered ID Cards Yet"),
        "system_intro" to Pair(
            "هذا النظام يمكنك من حفظ وإصدار بطاقات الهوية الشخصية الآلية اليمنية المشفرة محلياً لضمان سرية البيانات.",
            "This system allows you to save and issue locally encrypted Yemeni Automated Personal Identification cards to protect data confidentiality."
        ),
        "issue_smart_card" to Pair("إصدار بطاقة شخصية ذكية", "Issue Golden Smart Card"),
        "load_demos" to Pair("إدراج بطاقات يمنية نموذجية للتحقق والمراجعة", "Insert Demo Yemeni Cards for Evaluation"),
        "demo_loaded" to Pair("تم تحميل البطاقات النموذجية", "Demo cards loaded successfully"),

        // Stats Ribbon
        "stats_title" to Pair("إحصائيات الهويات", "Identification Statistics"),
        "total_cards" to Pair("إجمالي البطاقات", "Total Cards"),
        "males" to Pair("ذكور", "Males"),
        "females" to Pair("إناث", "Females"),

        // Card action bar
        "scan_verify" to Pair("مسح وتحقق", "Verify & Scan"),
        "flip_card" to Pair("المس لقلب البطاقة", "Tap to Flip Card"),
        "delete_confirm" to Pair("تأكيد الحذف", "Confirm Deletion"),
        "delete_message" to Pair("هل أنت متأكد من رغبتك في حذف بطاقة الهوية هذه نهائياً؟", "Are you sure you want to delete this ID card permanently?"),
        "cancel" to Pair("إلغاء", "Cancel"),
        "delete" to Pair("حذف", "Delete"),

        // Front Card Labels
        "lbl_national_number" to Pair("الرقم الوطني:", "National ID:"),
        "lbl_name" to Pair("الاسم:", "Name:"),
        "lbl_dob" to Pair("تاريخ الميلاد:", "Date of Birth:"),
        "lbl_pob" to Pair("محل الميلاد:", "Place of Birth:"),
        "lbl_blood" to Pair("فصيلة الدم:", "Blood Type:"),
        "lbl_gender" to Pair("الجنس:", "Gender:"),

        // Back Card Labels
        "lbl_technical_record" to Pair("بيانات السجل المدني الفنية", "Civil Register Technical Record"),
        "lbl_serial" to Pair("الرقم المتسلسل:", "Serial Number:"),
        "lbl_profession" to Pair("المهنة", "Profession"),
        "lbl_issue_date" to Pair("تاريخ الإصدار", "Issue Date"),
        "lbl_expiry_date" to Pair("تاريخ الانتهاء", "Expiry Date"),
        "lbl_mother_name" to Pair("اسم الأم", "Mother's Name"),
        "lbl_address" to Pair("العنوان المختصر", "Short Address"),
        "lbl_issue_place" to Pair("مكان الإصدار", "Place of Issue"),
        "lbl_tap_back" to Pair("المس لقلب البطاقة والتحقق", "Tap to Flip Card & Inspect"),

        // Register screen labels
        "reg_title" to Pair("تسجيل وثيقة هوية جديدة", "Register New ID Card"),
        "reg_national_number" to Pair("الرقم الوطني الفيدرالي (11 خانة)", "Federal National ID Number (11 digits)"),
        "reg_full_name" to Pair("الاسم الكامل (ثلاثي فأكثر)", "Full Name (At least 3 names)"),
        "reg_mother_name" to Pair("اسم الأم الكامل (للمطابقة والتدقيق)", "Mother's Full Name (for cryptographic matching)"),
        "reg_place_of_birth" to Pair("مكان الميلاد (المحافظة/المديرية)", "Place of Birth (City/District)"),
        "reg_date_of_birth" to Pair("تاريخ الميلاد", "Date of Birth"),
        "reg_gender" to Pair("جنس حامل الهوية", "Gender of Holder"),
        "reg_blood_type" to Pair("فصيلة الدم الفسيولوجية", "Physiological Blood Type"),
        "reg_marital_status" to Pair("الحالة الاجتماعية المسجلة", "Registered Marital Status"),
        "reg_profession" to Pair("المهنة الحالية أو النشاط الاقتصادي", "Current Profession or Activity"),
        "reg_issue_date" to Pair("تاريخ إصدار البطاقة", "Date of Card Issue"),
        "reg_expiry_date" to Pair("تاريخ انتهاء الصلاحية الآلية", "Mechanical Expiry Date"),
        "reg_issue_place" to Pair("مركز الأحوال المدنية المصدر", "Issuing Civil Affairs Center"),
        "reg_card_serial" to Pair("الرقم المشفر المتسلسل للبطاقة (6-8 خانات)", "Encrypted Card Serial Number (6-8 chars)"),
        "reg_address" to Pair("العنوان السكني وتفاصيل الحي", "Residential Address & Neighborhood"),
        "reg_avatar" to Pair("تعديل سمة الهوية والصورة البيومترية", "Select Biometric Avatar Theme"),
        "reg_save" to Pair("حفظ وتوليد البطاقة الآلية الموثقة", "Save & Generate Document"),
        "reg_back" to Pair("رجوع", "Back"),
        "reg_validation_failed" to Pair("يرجى مراجعة وتصحيح الحقول الحمراء", "Please review and correct red-marked fields"),

        // Verification Screen
        "ver_header" to Pair("فاص ومطابقة وثيقة الهوية", "ID Document Audit & Verification"),
        "ver_scanning_chip" to Pair("قراءة شريحة الهوية والمتحكم البيومتري...", "Reading card microchip & biometric controller..."),
        "ver_host_contact" to Pair("الاتصال بخدمات السجل المدني الفيدرالي...", "Connecting to Federal Civil Registry Server..."),
        "ver_crypto_check" to Pair("التحقق من سلامة التوقيع الرقمي والشهادة...", "Validating digital signature and certificates..."),
        "ver_audit_success" to Pair("اكتمل الفحص ومطابقة السلامة بنجاح!", "Security sweep and identity validation complete!"),
        "ver_matched_pill" to Pair("مُطابقة ونشطة فدرالياً", "Federally Active & Matched"),
        "ver_report_title" to Pair("تقرير سلامة الهوية الرقمية", "Digital Identity Verification Report"),
        "ver_fullName" to Pair("الاسم الكامل", "Full Name"),
        "ver_natNumber" to Pair("الرقم الوطني الفيدرالي", "Federal National Number"),
        "ver_motherName" to Pair("اسم الأم البيومتري", "Biometric Mother's Name"),
        "ver_security_state" to Pair("الحالة الأمنية وقرار الصلاحية", "Security State & Authorization"),
        "ver_authorized_active" to Pair("مصرّح وصالح حتى ", "Authorized and valid until "),
        "ver_issue_place" to Pair("المركز المصدّر للوثيقة", "Issuing Registry Center"),
        "ver_profession" to Pair("المهنة الفنية المسجلة", "Registered Technical Profession"),
        "ver_fingerprint" to Pair("بصمة التوقيع الرقمي والتشفير", "Digital Cryptographic Signature"),
        "ver_finish_btn" to Pair("إنهاء الفحص وتأكيد المطابقة", "Finish Verification & Authorize"),
        "ver_success_overlay_title" to Pair("تمت المطابقة بنجاح", "Verification Successful"),
        "ver_success_overlay_sub" to Pair("السجل سليم ومحدث فدرالياً", "Document integrity is secure"),

        // Biometric UI
        "bio_option_label" to Pair("تفعيل قفل البصمة البيومترية", "Enable Secure Biometric App Lock"),
        "bio_option_desc" to Pair("يطلب بصمة الإصبع أو الوجه قبل السماح باستعراض بيانات السجل وتفاصيل الهوية", "Require fingerprint or face ID before displaying secure registries"),
        "bio_lock_title" to Pair("تسجيل الدخول الآمن بالسجل", "Secure Registry Login"),
        "bio_lock_desc" to Pair("اضغط على البصمة وتأكد من هوية المستخدم لفتح محفظة الهوية اليمنية والاتصال الآمن", "Touch the fingerprint to verify identify and unlock your Yemeni ID wallet"),
        "bio_auth_failed" to Pair("لم يتم التعرف على البصمة. يرجى المحاولة ثانية.", "Biometric not recognized. Please try again."),
        "bio_auth_success" to Pair("تم التحقق بنجاح! يتم التحميل...", "Identity authenticated! Loading wallet..."),
        "bio_simulate_cta" to Pair("محاكاة البصمة السريعة", "Simulate Biometric Verification"),
        "auth_required_banner" to Pair("يتطلب التسجيل الدخول", "Authentication Required"),
        "sys_lang" to Pair("لغة النظام: English", "System Language: العربية"),
        "change_lang_btn" to Pair("English", "العربية"),
        
        // Security Audit Logs translations
        "audit_logs_title" to Pair("سجل العمليات الأمني", "Security Audit Trail"),
        "audit_clear_logs" to Pair("مسح سجل المراقبة", "Clear Audit Logs"),
        "audit_empty" to Pair("سجل العمليات فارغ حالياً. يتم هنا تسجيل كافة حركات فك التشفير ومطابقة الرقاقات وعرض الهويات تلقائياً لزيادة الأمان والموثوقية.", "The audit trail is currently empty. All cryptographic decryptions, smart microchip sweeps, and card detail views are recorded here dynamically to enhance trust and verify security integrity."),
        "audit_action_type" to Pair("نوع العملية", "Action Type"),
        "audit_status" to Pair("الحالة", "Status"),
        "audit_success" to Pair("عملية ناجحة", "Operation Successful"),
        "audit_failed" to Pair("محاولة فاشلة", "Operation Failed"),
        "audit_associated_id" to Pair("صاحب الهوية", "ID Associated"),
        "audit_national_number" to Pair("الرقم الوطني", "National Number"),
        "audit_timestamp" to Pair("وقت التسجيل", "Audit Timestamp"),

        // Signature translations
        "signature_title" to Pair("التوقيع الرقمي للمواطن", "Citizen's Digital Signature"),
        "signature_desc" to Pair("يرجى الرسم بيدك داخل المستطيل أدناه لمحاكاة التوقيع الحي على البطاقة لإثبات أصالة المستند الرقمي وتثبيته في الرمز المشفّر.", "Please draw your handwritten signature in the panel below to sign the digital ID, certifying identity authenticity & embedding it in the secure QR."),
        "signature_clear" to Pair("إعادة رسم التوقيع", "Clear Stroke"),
        "signature_required" to Pair("يجب توقيع البطاقة قبل الحفظ والإرسال فدرالياً!", "You must draw a digital signature before submitting!"),

        // Firebase Auth translation strings
        "firebase_auth_title" to Pair("بوابة المصادقة الفدرالية (Firebase)", "Federal Authentication Gateway"),
        "firebase_auth_subtitle" to Pair("يرجى تسجيل الدخول للوصول إلى قاعدة بيانات الهوية الرقمية المؤمنة فدرالياً", "Please authenticate to access the federally secured digital ID database"),
        "firebase_email" to Pair("البريد الإلكتروني الفدرالي", "Federal Email Address"),
        "firebase_password" to Pair("كلمة المرور المشفرة", "Encrypted Password"),
        "firebase_signin" to Pair("تسجيل الدخول الآمن", "Secure Sign In"),
        "firebase_signup" to Pair("تسجيل حساب جديد", "Register Account"),
        "firebase_anonymous" to Pair("الدخول السريع للزوار (بلا إنترنت)", "Secure Quick Guest Entry (Local Mode)"),
        "firebase_config_info" to Pair("تم ربط النظام بمصادقة Firebase وتشفيرها لضمان الموثوقية التامة وحماية خصوصية بيانات المواطنين.", "System integrated with secure Firebase credentials & local tokens to safeguard national data access."),
        "firebase_signout" to Pair("خروج أمني", "Secure Sign Out"),
        "firebase_logged_in_as" to Pair("المستخدم النشط", "Authenticated User"),
        "firebase_auth_error" to Pair("خطأ في عملية المصادقة الرقمية. يرجى التحقق من المدخلات.", "Authentication error. Please verify credentials or connection."),

        // Firestore translation strings
        "firestore_card_title" to Pair("البطاقة الشخصية السحابية (Firestore)", "Cloud Personal ID (Firestore)"),
        "firestore_card_desc" to Pair("بيانات وثيقتك الرسمية المسترجعة بأمان من قاعدة البيانات الوطنية السحابية Firebase Firestore.", "Your official credentials securely retrieved from the federal Firebase Firestore database."),
        "firestore_fetch_loading" to Pair("جاري جلب بيانات الهوية والتحقق من السحابة الفدرالية...", "Fetching ID details and verifying on federal Cloud..."),
        "firestore_no_card" to Pair("لم نجد بطاقة مسجلة لهذا الحساب الفدرالي في السحابة. يمكنك إصدار واحدة سحابية جديدة فورياً.", "No ID registered under this account on the cloud system yet. You can issue a new one instantly."),
        "firestore_create_btn" to Pair("إصدار بطاقة فدرالية سحابية", "Issue Federal Cloud ID"),
        "firestore_sync_success" to Pair("تم مزامنة الهوية الرقمية السحابية وحفظها بنجاح!", "Successfully synced and secured cloud ID!"),
        "firestore_sync_error" to Pair("فشل الاتصال بالمخدم السحابي الوطني Firestore.", "Failed connection to federal Firestore database server."),
        "firestore_take_selfie" to Pair("التقاط صورة شخصية بالكاميرا", "Capture Selfie via Camera"),
        "firestore_selfie_success" to Pair("تم حفظ وسحب صورتك الشخصية السحابية بنجاح!", "Successfully saved and loaded your cloud selfie!"),
        "firestore_selfie_error" to Pair("فشل حفظ الصورة في السحابة.", "Failed to save selfie to the cloud."),
        "indexeddb_offline_sim" to Pair("محاكاة انقطاع الإنترنت (IndexedDB الكاش)", "Simulate Offline Mode (IndexedDB Cache)"),
        "indexeddb_cached_badge" to Pair("نسخة مخزنة مؤقتاً (IndexedDB)", "Cached Offline Copy (IndexedDB)"),
        "indexeddb_online_status" to Pair("متصل بقاعدة البيانات السحابية النشطة - تمت المزامنة مع IndexedDB", "Connected online - Synchronized with IndexedDB Cache"),
        "indexeddb_offline_status" to Pair("وضع عدم الاتصال نشط - تصفح الكاش من الذاكرة المؤقتة", "Offline mode active - Viewing cached details via local IndexedDB"),
        "local_network_sync_title" to Pair("الاتصال المحلي بالمسؤول (Wi-Fi Hotspot)", "Local Connection & Sync (Wi-Fi Hotspot)"),
        "local_network_sync_desc" to Pair("ربط فوري ومباشر مع مخدم الهوية للمسؤول عبر الكابل أو الشبكة المحلية دون الحاجة لخط إنترنت.", "Instant peer sync with the Admin local hub over shared router or hotspot without active web links."),
        "local_network_admin_mode" to Pair("وضع مسؤول نقطة الاتصال (Host Server)", "Admin Hotspot Node Mode (Host)"),
        "local_network_citizen_mode" to Pair("وضع مواطن مرسل البيانات (Client Link)", "Citizen Client Sender Mode (Guest)"),
        "local_network_server_start" to Pair("تشغيل مخدم الاتصال المحلي", "Start Local Sync Server"),
        "local_network_server_stop" to Pair("إيقاف مخدم الاتصال المحلي", "Stop Local Sync Server"),
        "local_network_incoming_queue" to Pair("طابور فحص طلبات المواطنين الوافدة", "Citizen Incoming Verifications Queue"),
        "local_network_no_requests" to Pair("لا توجد طلبات جديدة معلّقة حالياً بالشبكة.", "No incoming verification requests on local subnet yet."),
        "local_network_approve_btn" to Pair("اعتماد وحفظ السجل للمواطن", "Approve & Register Citizen"),
        "local_network_reject_btn" to Pair("شطب ورفض الطلب", "Reject & Drop Request"),
        "local_network_transmit_header" to Pair("إرسال الهوية لنقطة اتصال المسؤول", "Transmit ID to Admin Host Gateway"),
        "local_network_transmit_btn" to Pair("إرسال وتعميد الهوية", "Transmit & Attest ID Profile"),
        "local_network_set_ip_hint" to Pair("أدخل عنوان IP نقطة اتصال المسؤول (مثال: 192.168.1.15):", "Enter Admin Connection Point IP (e.g., 192.168.1.15):"),
        "local_network_status_connecting" to Pair("جاري التفاوض والاتصال الهوائي بالمسؤول...", "Negotiating and connecting locally with Admin hub..."),
        "local_network_status_success" to Pair("تم المزامنة وتعميد البيانات بنجاح!", "Successfully attested and synced identity payload!"),
        "local_network_status_error" to Pair("فشل في ربط الاتصال بالمسؤول.", "Failed local communication link with Admin node."),
        "local_network_select_card_to_send" to Pair("اختر بطاقة من محفظتك لإرسالها وتعميدها عند المسؤول:", "Select a card from your wallet to transmit to the Admin:"),
        "share_card" to Pair("مشاركة تفاصيل البطاقة", "Share Card Details"),
        "share_success" to Pair("تم مشاركة تفاصيل الهوية وتدوينها في السجل!", "Identity details shared and logged successfully!")
    )

    fun translate(key: String, isEnglish: Boolean): String {
        val pair = translations[key] ?: return key
        return if (isEnglish) pair.second else pair.first
    }

    fun getEnglishGovernorate(gov: String): String {
        return when(gov) {
            "أمانة العاصمة" -> "Sana'a Municipality"
            "صنعاء" -> "Sana'a"
            "عدن" -> "Aden"
            "تعز" -> "Taiz"
            "حضرموت" -> "Hadramout"
            "إب" -> "Ibb"
            "الحديدة" -> "Al Hudaydah"
            "مأرب" -> "Marib"
            "ذمار" -> "Dhamar"
            "شبوة" -> "Shabwah"
            "صعدة" -> "Sa'dah"
            "أبين" -> "Abyan"
            "حجة" -> "Hajjah"
            "البيضاء" -> "Al Bayda"
            "المهرة" -> "Al Mahrah"
            "لحج" -> "Lahij"
            "الضالع" -> "Al Dhale'e"
            "الجوف" -> "Al Jawf"
            "ريمة" -> "Raymah"
            "المحويت" -> "Al Mahwit"
            "عمران" -> "Amran"
            "سقطرى" -> "Socotra"
            else -> gov
        }
    }

    fun getEnglishUzlah(uzlah: String): String {
        return when(uzlah) {
            "السبعين" -> "Al-Sabeen"
            "التحرير" -> "Al-Tahrir"
            "الوحدة" -> "Al-Wahdah"
            "صنعاء القديمة" -> "Old City"
            "شعوب" -> "Sha'ub"
            "الثورة" -> "Al-Thawrah"
            "معين" -> "Ma'ain"
            "الصافية" -> "Al-Safiyah"
            "بني الحارث" -> "Bani Al-Harith"
            "آزال" -> "Azal"
            "همدان" -> "Hamdan"
            "سنحان وبني بهلول" -> "Sanhan & Bani Bahloul"
            "بني مطر" -> "Bani Matar"
            "بني حشيش" -> "Bani Hushaysh"
            "بلاد الروس" -> "Bilad Al-Rus"
            "الحيمتين" -> "Al-Haymatayn"
            "أرحب" -> "Arhab"
            "جحانة" -> "Jihanah"
            "نهم" -> "Nihm"
            "صعفان" -> "Sa'fan"
            "كريتر (صيرة)" -> "Crater (Siah)"
            "المعلا" -> "Al-Mualla"
            "التواهي" -> "Al-Tawahi"
            "خور مكسر" -> "Khormaksar"
            "المنصورة" -> "Al-Mansoura"
            "الشيخ عثمان" -> "Sheikh Othman"
            "البريقة" -> "Al-Buraiqeh"
            "دار سعد" -> "Dar Sad"
            "المظفر" -> "Al-Mudhaffar"
            "القاهرة" -> "Al-Qahirah"
            "صالة" -> "Salah"
            "دمنة خدير" -> "Dimnat Khadir"
            "المخا" -> "Al-Mukha"
            "شرعب الرونة" -> "Shar'ab Ar-Rawnah"
            "شرعب السلام" -> "Shar'ab As-Salam"
            "التربة" -> "At-Turbah"
            "المواسط" -> "Al-Mawasit"
            "صبر الموادم" -> "Sabir Al-Mawadim"
            "باب المندب" -> "Bab Al-Mandab"
            "المعافر" -> "Al-Ma'afir"
            "المكلا" -> "Al-Mukalla"
            "سيئون" -> "Say'un"
            "الشحر" -> "Ash-Shihr"
            "تريم" -> "Tarim"
            "شبام" -> "Shibam"
            "القطن" -> "Al-Qatn"
            "دوعن" -> "Dawan"
            "غيل باوزير" -> "Ghayl Bawazir"
            "حجر الصيعر" -> "Hajar As-Say'ar"
            "ساه" -> "Sah"
            "الظهار" -> "Ad-Dhihar"
            "المشنة" -> "Al-Mashannah"
            "جبلة" -> "Jiblah"
            "يريم" -> "Yarim"
            "القفر" -> "Al-Qafr"
            "العدين" -> "Al-Udayn"
            "حزم العدين" -> "Hazm Al-Udayn"
            "ذي السفال" -> "Dhi As-Sufal"
            "السياني" -> "As-Sayyani"
            "السدة" -> "As-Saddah"
            "الشعر" -> "Ash-Sha'ir"
            "بعدان" -> "Ba'dan"
            "الحالي" -> "Al-Hali"
            "الحوك" -> "Al-Hawak"
            "الميناء" -> "Al-Mina"
            "بيت الفقيه" -> "Bayt Al-Faqih"
            "باجل" -> "Bajil"
            "زبيد" -> "Zabid"
            "الخوخة" -> "Al-Khawkhah"
            "الدريهمي" -> "Ad-Durayhimi"
            "الزيدية" -> "Az-Zaydiyah"
            "الضحى" -> "Ad-Duha"
            "المدينة" -> "Al-Madinah"
            "الوادي" -> "Al-Wadi"
            "صرواح" -> "Sirwah"
            "حريب" -> "Harib"
            "الجوبة" -> "Al-Joubah"
            "العبدية" -> "Al-Abdiyah"
            "رغوان" -> "Raghwan"
            "مجزر" -> "Majzar"
            "ذمار المدينة" -> "Dhamar City"
            "عنس" -> "Anis"
            "جهران" -> "Jahran"
            "ضوران آنس" -> "Dawran Anis"
            "وصاب العالي" -> "Wusab Al-Ali"
            "وصاب السافل" -> "Wusab As-Safil"
            "عتمة" -> "Utmah"
            "المنار" -> "Al-Manar"
            "عتق" -> "Ataq"
            "بيحان" -> "Bayhan"
            "عسيلان" -> "Usaylan"
            "ميفعة" -> "Mayfa'ah"
            "نصاب" -> "Nisab"
            "حبان" -> "Habban"
            "الروضة" -> "Ar-Rawdah"
            "الصعيد" -> "As-Sa'eed"
            "صعدة المدينة" -> "Sa'dah City"
            "سحار" -> "Sahar"
            "مجز" -> "Majz"
            "حيدان" -> "Haydan"
            "الصفراء" -> "As-Safra"
            "رازح" -> "Razih"
            "شدا" -> "Shada"
            "باقم" -> "Baqim"
            "الظاهر" -> "Ad-Dhahir"
            "زنجبار" -> "Zinjibar"
            "خنفار" -> "Khanfar"
            "لودر" -> "Lawdar"
            "مودية" -> "Mudiyah"
            "المحفد" -> "Al-Mahfad"
            "رصد" -> "Rasad"
            "سرار" -> "Sarar"
            "جيشان" -> "Jeashan"
            "حجة المدينة" -> "Hajjah City"
            "عبس" -> "Abs"
            "المحابشة" -> "Al-Mahabishah"
            "كحلان عفار" -> "Kahlan Affar"
            "حرض" -> "Haradh"
            "ميدي" -> "Midi"
            "مستبأ" -> "Mustaba"
            "كشر" -> "Kushar"
            "البيضاء المدينة" -> "Al-Bayda City"
            "رداع" -> "Rada'a"
            "الزاهر" -> "Al-Zahir"
            "الطفة" -> "Al-Taffah"
            "مكيراس" -> "Mukayras"
            "السوادية" -> "Al-Sawadyah"
            "الصومعة" -> "Al-Sawma'ah"
            "الغيضة" -> "Al-Ghaydah"
            "شحن" -> "Shahan"
            "الغبر" -> "Al-Ghabar"
            "سيحوت" -> "Sayhut"
            "المسيلة" -> "Al-Masilah"
            "حوف" -> "Hawf"
            "الحوطة" -> "Al-Hawtah"
            "تبن" -> "Tuban"
            "يافع" -> "Yafa'a"
            "المقاطرة" -> "Al-Maqatarah"
            "القبيطة" -> "Al-Qubaytah"
            "الملاح" -> "Al-Mallah"
            "ردفان" -> "Radfan"
            "طور الباحة" -> "Tawr Al-Bahah"
            "الضالع المدينة" -> "Al-Dhale'e City"
            "قعطبة" -> "Qatabah"
            "دمت" -> "Damt"
            "الحشاء" -> "Al-Hasha"
            "الأزارق" -> "Al-Azariq"
            "جحاف" -> "Jihaf"
            "الحزم" -> "Al-Hazm"
            "الخلق" -> "Al-Khalq"
            "المصلوب" -> "Al-Masloub"
            "الغيل" -> "Al-Ghayl"
            "برط العنان" -> "Bart Al-Anan"
            "خب والشعف" -> "Khabb wa ash Sha'af"
            "الجبين" -> "Al-Jabin"
            "كسمة" -> "Kusmah"
            "مزهر" -> "Mizhir"
            "السلفية" -> "As-Salfiyah"
            "بلاد الطعام" -> "Bilad Al-Ta'am"
            "الجعفرية" -> "Al-Ja'fariyah"
            "المحويت المدينة" -> "Al-Mahwit City"
            "شبام كوكبان" -> "Shibam Kawkaban"
            "الرجم" -> "Al-Rujum"
            "الطويلة" -> "Al-Tawilah"
            "ملحان" -> "Milhan"
            "حفاش" -> "Hafash"
            "عمران المدينة" -> "Amran City"
            "ريدة" -> "Raydah"
            "خمر" -> "Khamir"
            "العشة" -> "Al-Ashah"
            "حوث" -> "Huth"
            "شهارة" -> "Shaharah"
            "ثلاء" -> "Thula"
            "جبل يزيد" -> "Jabal Yazid"
            "حديبو" -> "Hadibu"
            "قلنسية عبد الكوري" -> "Qalansiyah"
            else -> uzlah
        }
    }

    fun getHijriDate(gregorianDateStr: String): String {
        return try {
            val clean = convertToEnglishNumbers(gregorianDateStr).trim().replace("/", "-")
            val parts = clean.split("-")
            val localDate = if (parts.size == 3) {
                val year = parts[0].toInt()
                val month = parts[1].toInt()
                val day = parts[2].toInt()
                java.time.LocalDate.of(year, month, day)
            } else {
                java.time.LocalDate.parse(clean)
            }
            // Use HijrahDate
            val hijrahDate = java.time.chrono.HijrahDate.from(localDate)
            val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy/MM/dd")
            hijrahDate.format(formatter)
        } catch (e: Exception) {
            try {
                val parts = gregorianDateStr.replace("/", "-").split("-")
                if (parts.size == 3) {
                    val year = parts[0].toIntOrNull() ?: 1999
                    val month = parts[1].toIntOrNull() ?: 9
                    val day = parts[2].toIntOrNull() ?: 1
                    val hYear = ((year - 621.5643) * 1.030684).toInt()
                    String.format("%04d/%02d/%02d", hYear, month, day)
                } else {
                    ""
                }
            } catch (ex: Exception) {
                ""
            }
        }
    }
}
