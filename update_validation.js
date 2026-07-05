const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// Insert validation states
const stateInsertion = `
    var cardSerialError by remember { mutableStateOf<String?>(null) }
    var nationalNumberError by remember { mutableStateOf<String?>(null) }
    var fullNameError by remember { mutableStateOf<String?>(null) }
    var motherNameError by remember { mutableStateOf<String?>(null) }
    var dateOfBirthError by remember { mutableStateOf<String?>(null) }
`;

code = code.replace(
    'var motherName by remember { mutableStateOf(localStorage.getItemNullable("motherName", "") ?: "") }',
    'var motherName by remember { mutableStateOf(localStorage.getItemNullable("motherName", "") ?: "") }\n' + stateInsertion
);

// Update Step 1 Row 0
code = code.replace(
    'CustomAddInputField(value = cardSerial, onValueChange = { cardSerial = it }, label = if (isEnglish) "Form Number" else "رقم الاستمارة", placeholder = "", icon = Icons.Default.ConfirmationNumber, isError = false, errorMessage = null, testTag = "input_serial", modifier = Modifier.weight(1f), isEnglish = isEnglish, forceLtr = true)',
    'CustomAddInputField(value = cardSerial, onValueChange = { cardSerial = it; cardSerialError = null }, label = if (isEnglish) "Form Number" else "رقم الاستمارة", placeholder = "", icon = Icons.Default.ConfirmationNumber, isError = cardSerialError != null, errorMessage = cardSerialError, testTag = "input_serial", modifier = Modifier.weight(1f), isEnglish = isEnglish, forceLtr = true)'
);

code = code.replace(
    'CustomAddInputField(value = nationalNumber, onValueChange = { nationalNumber = it }, label = if (isEnglish) "National Number" else "الرقم الوطني", placeholder = "", icon = Icons.Default.CreditCard, isError = false, errorMessage = null, testTag = "input_national_number", modifier = Modifier.weight(1f), isEnglish = isEnglish, forceLtr = true)',
    'CustomAddInputField(value = nationalNumber, onValueChange = { nationalNumber = it; nationalNumberError = null }, label = if (isEnglish) "National Number" else "الرقم الوطني", placeholder = "", icon = Icons.Default.CreditCard, isError = nationalNumberError != null, errorMessage = nationalNumberError, testTag = "input_national_number", modifier = Modifier.weight(1f), isEnglish = isEnglish, forceLtr = true)'
);

// Update Step 1 Row 1
code = code.replace(
    'CustomAddInputField(value = fullName, onValueChange = { fullName = it }, label = if (isEnglish) "Full Name" else "الاسم رباعي واللقب", placeholder = "", icon = Icons.Default.Person, isError = false, errorMessage = null, testTag = "input_fullname", modifier = Modifier.weight(1f), isEnglish = isEnglish)',
    'CustomAddInputField(value = fullName, onValueChange = { fullName = it; fullNameError = null }, label = if (isEnglish) "Full Name" else "الاسم رباعي واللقب", placeholder = "", icon = Icons.Default.Person, isError = fullNameError != null, errorMessage = fullNameError, testTag = "input_fullname", modifier = Modifier.weight(1f), isEnglish = isEnglish)'
);

code = code.replace(
    'CustomAddInputField(value = motherName, onValueChange = { motherName = it }, label = if (isEnglish) "Mother Name" else "اسم الأم", placeholder = "", icon = Icons.Default.Face, isError = false, errorMessage = null, testTag = "input_mothername", modifier = Modifier.weight(1f), isEnglish = isEnglish)',
    'CustomAddInputField(value = motherName, onValueChange = { motherName = it; motherNameError = null }, label = if (isEnglish) "Mother Name" else "اسم الأم", placeholder = "", icon = Icons.Default.Face, isError = motherNameError != null, errorMessage = motherNameError, testTag = "input_mothername", modifier = Modifier.weight(1f), isEnglish = isEnglish)'
);

// Update Step 1 Row 4
code = code.replace(
    'CustomAddInputField(value = dateOfBirth, onValueChange = { dateOfBirth = it }, label = if (isEnglish) "Date of Birth" else "تاريخ الميلاد", placeholder = "YYYY-MM-DD", icon = Icons.Default.Cake, isError = false, errorMessage = null, testTag = "input_dob", modifier = Modifier.weight(1f), isEnglish = isEnglish, forceLtr = true)',
    'CustomAddInputField(value = dateOfBirth, onValueChange = { dateOfBirth = it; dateOfBirthError = null }, label = if (isEnglish) "Date of Birth" else "تاريخ الميلاد", placeholder = "YYYY-MM-DD", icon = Icons.Default.Cake, isError = dateOfBirthError != null, errorMessage = dateOfBirthError, testTag = "input_dob", modifier = Modifier.weight(1f), isEnglish = isEnglish, forceLtr = true)'
);

// Update Next Button
const oldNextLogic = `                                    if (fullName.isNotBlank() && cardSerial.isNotBlank()) {
                                        currentStep = 2 
                                    } else {
                                        android.widget.Toast.makeText(context, if (isEnglish) "Please fill basic data" else "يرجى تعبئة البيانات الأساسية", android.widget.Toast.LENGTH_SHORT).show()
                                    }`;

const newNextLogic = `                                    var hasError = false
                                    if (cardSerial.isBlank()) { cardSerialError = if(isEnglish) "Required" else "مطلوب"; hasError = true }
                                    else if (!cardSerial.all { it.isDigit() }) { cardSerialError = if(isEnglish) "Numbers only" else "أرقام فقط"; hasError = true }
                                    
                                    if (nationalNumber.isBlank()) { nationalNumberError = if(isEnglish) "Required" else "مطلوب"; hasError = true }
                                    else if (!nationalNumber.all { it.isDigit() }) { nationalNumberError = if(isEnglish) "Numbers only" else "أرقام فقط"; hasError = true }
                                    
                                    if (fullName.isBlank()) { fullNameError = if(isEnglish) "Required" else "مطلوب"; hasError = true }
                                    if (motherName.isBlank()) { motherNameError = if(isEnglish) "Required" else "مطلوب"; hasError = true }
                                    if (dateOfBirth.isBlank()) { dateOfBirthError = if(isEnglish) "Required" else "مطلوب"; hasError = true }
                                    
                                    if (!hasError) {
                                        currentStep = 2
                                    } else {
                                        android.widget.Toast.makeText(context, if (isEnglish) "Please check the errors in the fields" else "يرجى التحقق من الأخطاء في الحقول", android.widget.Toast.LENGTH_SHORT).show()
                                    }`;

code = code.replace(oldNextLogic, newNextLogic);

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Validation injected successfully');
