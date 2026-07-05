const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// Replace Nationality and Full Name Row
const replaceNationality = `                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text(if (isEnglish) "Full Name" else "الاسم رباعي واللقب") },
                                modifier = Modifier.weight(2f).padding(end = 4.dp),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Right, textDirection = TextDirection.Rtl)
                            )
                            Box(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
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

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = motherName,
                                onValueChange = { motherName = it },
                                label = { Text(if (isEnglish) "Mother's Name" else "اسم الأم") },
                                modifier = Modifier.weight(2f).padding(end = 4.dp),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Right, textDirection = TextDirection.Rtl)
                            )
                            Box(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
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
                        }`;

code = code.replace(/OutlinedTextField\(\s*value = fullName[\s\S]*?Row\(modifier = Modifier\.fillMaxWidth\(\), horizontalArrangement = Arrangement\.SpaceBetween\) \{\s*OutlinedTextField\(\s*value = motherNationality[\s\S]*?\}\s*\}/, replaceNationality);

// Replace Disability, Blood Type, Gender, Marital Status
const replaceDemographics = `                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = disabilityType,
                                onValueChange = { disabilityType = it },
                                label = { Text(if (isEnglish) "Disability" else "الإعاقة") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            Box(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                                CustomAddDropdownField(
                                    value = bloodType,
                                    onValueChange = { bloodType = it },
                                    label = if (isEnglish) "Blood Type" else "فصيلة الدم",
                                    options = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"),
                                    expanded = bloodTypeExpanded,
                                    onExpandedChange = { bloodTypeExpanded = it },
                                    isEnglish = isEnglish
                                )
                            }
                            Box(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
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
                            Box(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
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
                        }`;

code = code.replace(/Row\(modifier = Modifier\.fillMaxWidth\(\), horizontalArrangement = Arrangement\.SpaceBetween\) \{\s*OutlinedTextField\(\s*value = disabilityType[\s\S]*?\}\s*\}/, replaceDemographics);

// Replace Edu/Profession
const replaceEdu = `                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = profession,
                                onValueChange = { profession = it },
                                label = { Text(if (isEnglish) "Profession" else "المهنة") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            OutlinedTextField(
                                value = qualification,
                                onValueChange = { qualification = it },
                                label = { Text(if (isEnglish) "Qualification" else "المؤهل") },
                                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                            )
                            Box(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                                CustomAddDropdownField(
                                    value = educationalStatus,
                                    onValueChange = { educationalStatus = it },
                                    label = if (isEnglish) "Edu. Status" else "التعليم",
                                    options = listOf("أمي", "يقرأ ويكتب", "ابتدائي", "إعدادي", "ثانوي", "جامعي", "دبلوم", "ماجستير", "دكتوراه"),
                                    expanded = educationalStatusExpanded,
                                    onExpandedChange = { educationalStatusExpanded = it },
                                    isEnglish = isEnglish
                                )
                            }
                        }`;

code = code.replace(/Row\(modifier = Modifier\.fillMaxWidth\(\), horizontalArrangement = Arrangement\.SpaceBetween\) \{\s*OutlinedTextField\(\s*value = profession[\s\S]*?\}\s*\}/, replaceEdu);

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Script 2 completed');
