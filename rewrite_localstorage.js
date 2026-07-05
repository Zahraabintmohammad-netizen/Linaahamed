const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

code = code.replace(
    /val prefs = remember \{ context.getSharedPreferences\("add_card_form_draft", android.content.Context.MODE_PRIVATE\) \}/,
    `// Browser localStorage API adapter for persistent state across steps
    val localStorage = remember {
        object {
            private val prefs = context.getSharedPreferences("add_card_form_draft", android.content.Context.MODE_PRIVATE)
            fun setItem(key: String, value: String?) { prefs.edit().putString(key, value).apply() }
            fun setItem(key: String, value: Int) { prefs.edit().putInt(key, value).apply() }
            fun setItem(key: String, value: Boolean) { prefs.edit().putBoolean(key, value).apply() }
            fun getItem(key: String, default: String): String = prefs.getString(key, default) ?: default
            fun getItem(key: String, default: String?): String? = prefs.getString(key, default)
            fun getInt(key: String, default: Int): Int = prefs.getInt(key, default)
            fun getBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)
            fun clear() { prefs.edit().clear().apply() }
        }
    }`
);

code = code.replace(/prefs\.getString\(([^,]+),\s*(null|"")\)/g, "localStorage.getItem($1, $2)");
code = code.replace(/prefs\.getString\(([^,]+),\s*([^)]+)\)\s*\?:\s*\2/g, "localStorage.getItem($1, $2)");
code = code.replace(/prefs\.getInt/g, "localStorage.getInt");
code = code.replace(/prefs\.getBoolean/g, "localStorage.getBoolean");

// Auto-save block
const oldApplyBlock = `        prefs.edit().apply {
            putString("nationalNumber", nationalNumber)
            putString("fullName", fullName)
            putString("motherName", motherName)
            putString("nationality", nationality)
            putString("motherNationality", motherNationality)
            putString("qualification", qualification)
            putString("educationalStatus", educationalStatus)
            putString("phoneNumber", phoneNumber)
            putString("addressCountry", addressCountry)
            putString("addressGovernorate", addressGovernorate)
            putString("addressDistrict", addressDistrict)
            putString("addressUzlah", addressUzlah)
            putString("gender", gender)
            putString("bloodType", bloodType)
            putString("dateOfBirth", dateOfBirth)
            putString("placeOfBirth", placeOfBirth)
            putString("uzlahOfBirth", uzlahOfBirth)
            putString("birthCountry", birthCountry)
            putString("birthGovernorate", birthGovernorate)
            putString("birthDistrict", birthDistrict)
            putString("birthUzlah", birthUzlah)
            putString("subProfession", subProfession)
            putBoolean("showUzlahOnCard", showUzlahOnCard)
            putString("disabilityType", disabilityType)
            putString("maritalStatus", maritalStatus)
            putString("profession", profession)
            putString("issueDate", issueDate)
            putString("expiryDate", expiryDate)
            putString("issuePlace", issuePlace)
            putString("cardSerial", cardSerial)
            putString("address", address)
            putInt("avatarPresetIndex", avatarPresetIndex)
            putString("capturedImagePath", capturedImagePath)
            putString("witness1Name", witness1Name)
            putString("witness1Id", witness1Id)
            putString("witness1Phone", witness1Phone)
            putString("witness2Name", witness2Name)
            putString("witness2Id", witness2Id)
            putString("witness2Phone", witness2Phone)
            putString("fpRightThumb", fpRightThumb)
            putString("fpRightIndex", fpRightIndex)
            putString("fpLeftThumb", fpLeftThumb)
            putString("fpLeftIndex", fpLeftIndex)
        }`;

const newApplyBlock = `        // Save current input to localStorage mapping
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
        localStorage.setItem("issueDate", issueDate)
        localStorage.setItem("expiryDate", expiryDate)
        localStorage.setItem("issuePlace", issuePlace)
        localStorage.setItem("cardSerial", cardSerial)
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
        localStorage.setItem("fpLeftIndex", fpLeftIndex)`;

code = code.replace(oldApplyBlock, newApplyBlock);
code = code.replace(/prefs\.edit\(\)\.clear\(\)\.apply\(\)/g, "localStorage.clear()");

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Migrated to localStorage wrapper');
