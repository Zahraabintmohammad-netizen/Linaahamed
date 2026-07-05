const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

const startIdx = code.indexOf('1 -> {');
const endIdx = code.indexOf('2 -> {');

if (startIdx === -1 || endIdx === -1) {
    console.error("Could not find start or end bounds.");
    process.exit(1);
}

const replacementCode = `1 -> {
                        // Step 1: Basic and Personal Data window
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Row 0: Card Serial and National Number
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddInputField(value = cardSerial, onValueChange = { cardSerial = it }, label = if (isEnglish) "Form Number" else "رقم الاستمارة", placeholder = "", icon = Icons.Default.ConfirmationNumber, isError = false, errorMessage = null, testTag = "input_serial", modifier = Modifier.weight(1f), isEnglish = isEnglish, forceLtr = true)
                                CustomAddInputField(value = nationalNumber, onValueChange = { nationalNumber = it }, label = if (isEnglish) "National Number" else "الرقم الوطني", placeholder = "", icon = Icons.Default.CreditCard, isError = false, errorMessage = null, testTag = "input_national_number", modifier = Modifier.weight(1f), isEnglish = isEnglish, forceLtr = true)
                            }
                            // Row 1: Full Name and Mother Name
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddInputField(value = fullName, onValueChange = { fullName = it }, label = if (isEnglish) "Full Name" else "الاسم رباعي واللقب", placeholder = "", icon = Icons.Default.Person, isError = false, errorMessage = null, testTag = "input_fullname", modifier = Modifier.weight(1f), isEnglish = isEnglish)
                                CustomAddInputField(value = motherName, onValueChange = { motherName = it }, label = if (isEnglish) "Mother Name" else "اسم الأم", placeholder = "", icon = Icons.Default.Face, isError = false, errorMessage = null, testTag = "input_mothername", modifier = Modifier.weight(1f), isEnglish = isEnglish)
                            }
                            // Row 2: Nationality and Mother Nationality
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(value = nationality, onValueChange = { nationality = it }, label = if (isEnglish) "Nationality" else "الجنسية", options = listOf("يمني", "أجنبي"), expanded = nationalityExpanded, onExpandedChange = { nationalityExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                                CustomAddDropdownField(value = motherNationality, onValueChange = { motherNationality = it }, label = if (isEnglish) "Mother Nationality" else "جنسية الأم", options = listOf("يمنية", "أجنبية"), expanded = motherNationalityExpanded, onExpandedChange = { motherNationalityExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                            }
                            // Row 3: Gender, Blood Type, Marital Status
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(value = gender, onValueChange = { gender = it }, label = if (isEnglish) "Gender" else "الجنس", options = listOf("ذكر", "أنثى"), expanded = genderExpanded, onExpandedChange = { genderExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                                CustomAddDropdownField(value = bloodType, onValueChange = { bloodType = it }, label = if (isEnglish) "Blood Type" else "فصيلة الدم", options = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"), expanded = bloodTypeExpanded, onExpandedChange = { bloodTypeExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                                CustomAddDropdownField(value = maritalStatus, onValueChange = { maritalStatus = it }, label = if (isEnglish) "Marital Status" else "الحالة الاجتماعية", options = listOf("أعزب", "متزوج", "مطلق", "أرمل"), expanded = maritalStatusExpanded, onExpandedChange = { maritalStatusExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                            }
                            // Row 4: Date of Birth
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddInputField(value = dateOfBirth, onValueChange = { dateOfBirth = it }, label = if (isEnglish) "Date of Birth" else "تاريخ الميلاد", placeholder = "YYYY-MM-DD", icon = Icons.Default.Cake, isError = false, errorMessage = null, testTag = "input_dob", modifier = Modifier.weight(1f), isEnglish = isEnglish, forceLtr = true)
                            }
                            // Row 5: Birth Place (Country, Gov, Dist, Uzlah)
                            Text(text = if (isEnglish) "Birth Place:" else "محل الميلاد:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = YemeniTealSecure, modifier = Modifier.fillMaxWidth(), textAlign = if(isEnglish) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Right)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(value = birthCountry, onValueChange = { birthCountry = it }, label = if (isEnglish) "Country" else "الدولة", options = com.example.data.LocationData.countries, expanded = birthCountryExpanded, onExpandedChange = { birthCountryExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                                CustomAddDropdownField(value = birthGovernorate, onValueChange = { birthGovernorate = it }, label = if (isEnglish) "Governorate" else "المحافظة", options = birthGovOptions, expanded = birthGovernorateExpanded, onExpandedChange = { birthGovernorateExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(value = birthDistrict, onValueChange = { birthDistrict = it }, label = if (isEnglish) "District" else "المديرية", options = birthDistOptions, expanded = birthDistrictExpanded, onExpandedChange = { birthDistrictExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                                CustomAddDropdownField(value = birthUzlah, onValueChange = { birthUzlah = it }, label = if (isEnglish) "Uzlah/Village" else "العزلة/القرية", options = birthUzlahOptions, expanded = birthUzlahExpanded, onExpandedChange = { birthUzlahExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                            }
                            
                            // Row 6: Address (Country, Gov, Dist, Uzlah)
                            Text(text = if (isEnglish) "Address:" else "العنوان:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = YemeniTealSecure, modifier = Modifier.fillMaxWidth(), textAlign = if(isEnglish) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Right)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(value = addressCountry, onValueChange = { addressCountry = it }, label = if (isEnglish) "Country" else "الدولة", options = com.example.data.LocationData.countries, expanded = addressCountryExpanded, onExpandedChange = { addressCountryExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                                CustomAddDropdownField(value = addressGovernorate, onValueChange = { addressGovernorate = it }, label = if (isEnglish) "Governorate" else "المحافظة", options = addressGovOptions, expanded = addressGovernorateExpanded, onExpandedChange = { addressGovernorateExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddDropdownField(value = addressDistrict, onValueChange = { addressDistrict = it }, label = if (isEnglish) "District" else "المديرية", options = addressDistOptions, expanded = addressDistrictExpanded, onExpandedChange = { addressDistrictExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                                CustomAddDropdownField(value = addressUzlah, onValueChange = { addressUzlah = it }, label = if (isEnglish) "Uzlah/Village" else "العزلة/الحي", options = addressUzlahOptions, expanded = addressUzlahExpanded, onExpandedChange = { addressUzlahExpanded = it }, modifier = Modifier.weight(1f), isEnglish = isEnglish)
                            }
                            // Row 7: Profession and Education
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddInputField(value = profession, onValueChange = { profession = it }, label = if (isEnglish) "Profession" else "المهنة", placeholder = "", icon = Icons.Default.Work, isError = false, errorMessage = null, testTag = "input_profession", modifier = Modifier.weight(1f), isEnglish = isEnglish)
                                CustomAddInputField(value = qualification, onValueChange = { qualification = it }, label = if (isEnglish) "Qualification" else "المؤهل", placeholder = "", icon = Icons.Default.School, isError = false, errorMessage = null, testTag = "input_qualification", modifier = Modifier.weight(1f), isEnglish = isEnglish)
                            }
                            // Row 8: Phone Number
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CustomAddInputField(value = phoneNumber, onValueChange = { phoneNumber = it }, label = if (isEnglish) "Phone Number" else "رقم الهاتف", placeholder = "", icon = Icons.Default.Phone, isError = false, errorMessage = null, testTag = "input_phone", modifier = Modifier.weight(1f), isEnglish = isEnglish, forceLtr = true)
                            }
                        }
                        
                        // Action Buttons: Save, Edit, Submit, Print, Next, Back
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { 
                                    if (fullName.isNotBlank() && cardSerial.isNotBlank()) {
                                        currentStep = 2 
                                    } else {
                                        android.widget.Toast.makeText(context, if (isEnglish) "Please fill basic data" else "يرجى تعبئة البيانات الأساسية", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure)
                            ) {
                                Text(if (isEnglish) "Next" else "التالي")
                            }
                        }
                    }

                    `;

const newCode = code.substring(0, startIdx) + replacementCode + code.substring(endIdx);
fs.writeFileSync(filePath, newCode, 'utf-8');
console.log('Fixed Step 1 UI.');
