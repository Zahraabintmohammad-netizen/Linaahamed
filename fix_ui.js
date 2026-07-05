const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// Add religion variable
if (!code.includes('var religion by remember')) {
    code = code.replace(
        'var profession by remember { mutableStateOf(localStorage.getItem("profession", "مهندس / مهندسة")) }',
        'var profession by remember { mutableStateOf(localStorage.getItem("profession", "مهندس / مهندسة")) }\n    var religion by remember { mutableStateOf(localStorage.getItem("religion", "الإسلام")) }\n    var religionExpanded by remember { mutableStateOf(false) }'
    );
}

// Add religion to localStorage
if (!code.includes('localStorage.setItem("religion", religion)')) {
    code = code.replace(
        'localStorage.setItem("profession", profession)',
        'localStorage.setItem("profession", profession)\n        localStorage.setItem("religion", religion)'
    );
}

// Now for the UI changes
// Step 1 replacement:
const replacementUI = `                    1 -> {
                        // Step 1: Basic and Personal Data window
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = nationalNumber,
                                onValueChange = { nationalNumber = it },
                                label = { Text(if (isEnglish) "National ID" else "الرقم الوطني") },
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Left, textDirection = TextDirection.Ltr)
                            )
                            OutlinedTextField(
                                value = cardSerial,
                                onValueChange = { cardSerial = it },
                                label = { Text(if (isEnglish) "Form Number" else "رقم الاستمارة") },
                                modifier = Modifier.weight(1f).padding(start = 8.dp),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Left, textDirection = TextDirection.Ltr)
                            )
                        }

                        // Row 1: Full Name and Nationality
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text(if (isEnglish) "Full Name" else "الاسم رباعي واللقب") },
                                modifier = Modifier.weight(3f).padding(end = 4.dp),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Right, textDirection = TextDirection.Rtl)
                            )
                            Box(modifier = Modifier.weight(1.5f).padding(start = 4.dp)) {
                                CustomAddDropdownField(
                                    value = nationality,
                                    onValueChange = { nationality = it },
                                    label = if (isEnglish) "Nationality" else "الجنسية",
                                    options = listOf("يمني", "سعودي", "مصري", "سوري", "أردني", "أخرى"),
                                    expanded = nationalityExpanded,
                                    onExpandedChange = { nationalityExpanded = it },
                                    isEnglish = isEnglish
                                )
                            }
                        }

                        // Row 2: Mother Name and Nationality
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = motherName,
                                onValueChange = { motherName = it },
                                label = { Text(if (isEnglish) "Mother's Name" else "اسم الأم") },
                                modifier = Modifier.weight(3f).padding(end = 4.dp),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Right, textDirection = TextDirection.Rtl)
                            )
                            Box(modifier = Modifier.weight(1.5f).padding(start = 4.dp)) {
                                CustomAddDropdownField(
                                    value = motherNationality,
                                    onValueChange = { motherNationality = it },
                                    label = if (isEnglish) "Nationality" else "الجنسية",
                                    options = listOf("يمنية", "سعودية", "مصرية", "سورية", "أردنية", "أخرى"),
                                    expanded = motherNationalityExpanded,
                                    onExpandedChange = { motherNationalityExpanded = it },
                                    isEnglish = isEnglish
                                )
                            }
                        }

                        // Row 3: Date of Birth and Hijri
                        Text(
                            text = if (isEnglish) "Date of Birth" else "تاريخ الميلاد:",
                            fontWeight = FontWeight.Bold, color = YemeniTealSecure, fontSize = 13.sp
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = dateOfBirth,
                                onValueChange = { dateOfBirth = it },
                                label = { Text(if (isEnglish) "YYYY-MM-DD" else "م (اليوم-الشهر-العام)") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, textDirection = TextDirection.Ltr)
                            )
                            OutlinedTextField(
                                value = com.example.ui.screens.TranslationUtils.getHijriDate(dateOfBirth),
                                onValueChange = { },
                                readOnly = true,
                                label = { Text(if (isEnglish) "Hijri" else "هـ (توليد تلقائي)") },
                                modifier = Modifier.weight(1f).padding(start = 4.dp),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, textDirection = TextDirection.Ltr)
                            )
                        }

                        // Row 4 & 5: Place of Birth
                        Text(
                            text = if (isEnglish) "Place of Birth" else "محل الميلاد:",
                            fontWeight = FontWeight.Bold, color = YemeniTealSecure, fontSize = 13.sp
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = birthCountry,
                                onValueChange = { birthCountry = it },
                                label = { Text(if (isEnglish) "Country" else "الدولة") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            OutlinedTextField(
                                value = birthGovernorate,
                                onValueChange = { birthGovernorate = it },
                                label = { Text(if (isEnglish) "Governorate" else "المحافظة") },
                                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = birthDistrict,
                                onValueChange = { birthDistrict = it },
                                label = { Text(if (isEnglish) "District" else "المديرية") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            OutlinedTextField(
                                value = birthUzlah,
                                onValueChange = { birthUzlah = it },
                                label = { Text(if (isEnglish) "Neighborhood/Uzlah" else "العزلة/الحي") },
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            )
                        }

                        // Row 6: Demographics
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = disabilityType,
                                onValueChange = { disabilityType = it },
                                label = { Text(if (isEnglish) "Disability" else "الإعاقة") },
                                modifier = Modifier.weight(1f).padding(end = 2.dp)
                            )
                            Box(modifier = Modifier.weight(1f).padding(horizontal = 2.dp)) {
                                CustomAddDropdownField(
                                    value = maritalStatus,
                                    onValueChange = { maritalStatus = it },
                                    label = if (isEnglish) "Status" else "الحالة",
                                    options = listOf("أعزب", "متزوج", "مطلق", "أرمل"),
                                    expanded = maritalStatusExpanded,
                                    onExpandedChange = { maritalStatusExpanded = it },
                                    isEnglish = isEnglish
                                )
                            }
                            Box(modifier = Modifier.weight(1f).padding(horizontal = 2.dp)) {
                                CustomAddDropdownField(
                                    value = bloodType,
                                    onValueChange = { bloodType = it },
                                    label = if (isEnglish) "Blood Type" else "الدم",
                                    options = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"),
                                    expanded = bloodTypeExpanded,
                                    onExpandedChange = { bloodTypeExpanded = it },
                                    isEnglish = isEnglish
                                )
                            }
                            Box(modifier = Modifier.weight(1f).padding(start = 2.dp)) {
                                CustomAddDropdownField(
                                    value = gender,
                                    onValueChange = { gender = it },
                                    label = if (isEnglish) "Gender" else "الجنس",
                                    options = listOf("ذكر", "أنثى"),
                                    expanded = genderExpanded,
                                    onExpandedChange = { genderExpanded = it },
                                    isEnglish = isEnglish
                                )
                            }
                        }

                        // Row 7: Education and Profession
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Box(modifier = Modifier.weight(1f).padding(end = 2.dp)) {
                                CustomAddDropdownField(
                                    value = religion,
                                    onValueChange = { religion = it },
                                    label = if (isEnglish) "Religion" else "الديانة",
                                    options = listOf("الإسلام", "أخرى"),
                                    expanded = religionExpanded,
                                    onExpandedChange = { religionExpanded = it },
                                    isEnglish = isEnglish
                                )
                            }
                            OutlinedTextField(
                                value = profession,
                                onValueChange = { profession = it },
                                label = { Text(if (isEnglish) "Profession" else "المهنة") },
                                modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                            )
                            OutlinedTextField(
                                value = qualification,
                                onValueChange = { qualification = it },
                                label = { Text(if (isEnglish) "Qualification" else "المؤهل") },
                                modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                            )
                            Box(modifier = Modifier.weight(1f).padding(start = 2.dp)) {
                                CustomAddDropdownField(
                                    value = educationalStatus,
                                    onValueChange = { educationalStatus = it },
                                    label = if (isEnglish) "Edu. Status" else "التعليم",
                                    options = listOf("أمي", "يقرأ ويكتب", "ابتدائي", "إعدادي", "ثانوي", "جامعي", "دبلوم", "ماجستير", "دكتوراه", "متعلم"),
                                    expanded = educationalStatusExpanded,
                                    onExpandedChange = { educationalStatusExpanded = it },
                                    isEnglish = isEnglish
                                )
                            }
                        }

                        // Row 8 & 9 & 10: Address
                        Text(
                            text = if (isEnglish) "Address & Residence" else "العنوان والإقامة:",
                            fontWeight = FontWeight.Bold, color = YemeniTealSecure, fontSize = 13.sp
                        )
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text(if (isEnglish) "Mobile Number" else "رقم الجوال") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Left, textDirection = TextDirection.Ltr)
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = addressCountry,
                                onValueChange = { addressCountry = it },
                                label = { Text(if (isEnglish) "Country" else "الدولة") },
                                modifier = Modifier.weight(1f).padding(end = 2.dp)
                            )
                            OutlinedTextField(
                                value = addressGovernorate,
                                onValueChange = { addressGovernorate = it },
                                label = { Text(if (isEnglish) "Governorate" else "المحافظة") },
                                modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                            )
                            OutlinedTextField(
                                value = addressDistrict,
                                onValueChange = { addressDistrict = it },
                                label = { Text(if (isEnglish) "District" else "المديرية") },
                                modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                            )
                            OutlinedTextField(
                                value = addressUzlah,
                                onValueChange = { addressUzlah = it },
                                label = { Text(if (isEnglish) "Uzlah" else "العزلة/الحي") },
                                modifier = Modifier.weight(1f).padding(start = 2.dp)
                            )
                        }
                        
                        // Action Buttons: Save, Edit, Submit, Print, Next, Back
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { 
                                    localStorage.clear()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniSandGold)
                            ) {
                                Text(if (isEnglish) "Save" else "حفظ")
                            }
                            Button(
                                onClick = { 
                                    // Edit placeholder
                                    Toast.makeText(context, if (isEnglish) "Edit mode" else "تعديل", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.Gray)
                            ) {
                                Text(if (isEnglish) "Edit" else "تعديل")
                            }
                            Button(
                                onClick = { 
                                    // Submit placeholder
                                    Toast.makeText(context, if (isEnglish) "Submitted" else "تم الترحيل", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniRed)
                            ) {
                                Text(if (isEnglish) "Submit" else "ترحيل")
                            }
                            Button(
                                onClick = { 
                                    // Print placeholder
                                    Toast.makeText(context, if (isEnglish) "Printing..." else "جاري الطباعة...", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.DarkGray)
                            ) {
                                Text(if (isEnglish) "Print" else "طباعة")
                            }
                            Button(
                                onClick = { 
                                    if (nationalNumber.isNotBlank() && fullName.isNotBlank() && motherName.isNotBlank() && phoneNumber.isNotBlank()) {
                                        currentStep = 2 
                                    } else {
                                        Toast.makeText(context, if (isEnglish) "Please fill all required fields" else "الرجاء تعبئة جميع الحقول الإلزامية", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure)
                            ) {
                                Text(if (isEnglish) "Next" else "التالي")
                            }
                            Button(
                                onClick = { 
                                    if (currentStep > 1) currentStep--
                                    else onNavigateBack()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.LightGray)
                            ) {
                                Text(if (isEnglish) "Back" else "رجوع", color = androidx.compose.ui.graphics.Color.Black)
                            }
                        }`;

const step1Regex = /                    1 -> \{\s*\/\/ Step 1: Basic and Personal Data window[\s\S]*?Button\([\s\S]*?Text\(if \(isEnglish\) "Next" else "التالي"\)[\s\S]*?\}\s*\}/;

if (step1Regex.test(code)) {
    code = code.replace(step1Regex, replacementUI);
} else {
    console.error("Step 1 regex did not match!");
}

fs.writeFileSync(filePath, code, 'utf-8');
console.log('UI updated for Step 1');
