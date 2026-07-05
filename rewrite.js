const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

const startMarker = `                // Header Banner`;
const endMarker = `            }
        }
    }
}
}

@Composable
fun CustomAddInputField`;

const startIndex = code.indexOf(startMarker);
const endIndex = code.indexOf(endMarker);

if (startIndex === -1 || endIndex === -1) {
    console.error('Markers not found');
    console.log('Start index:', startIndex);
    console.log('End index:', endIndex);
    process.exit(1);
}

const wizardCode = `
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

                when (currentStep) {
                    1 -> {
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

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text(if (isEnglish) "Full Name" else "الاسم رباعي واللقب") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Right, textDirection = TextDirection.Rtl)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = motherName,
                                onValueChange = { motherName = it },
                                label = { Text(if (isEnglish) "Mother's Name" else "اسم الأم") },
                                modifier = Modifier.weight(1.5f).padding(end = 8.dp),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Right, textDirection = TextDirection.Rtl)
                            )
                            OutlinedTextField(
                                value = nationality,
                                onValueChange = { nationality = it },
                                label = { Text(if (isEnglish) "Nationality" else "الجنسية") },
                                modifier = Modifier.weight(1f).padding(start = 8.dp),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Right, textDirection = TextDirection.Rtl)
                            )
                        }
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = motherNationality,
                                onValueChange = { motherNationality = it },
                                label = { Text(if (isEnglish) "Mother Nationality" else "جنسية الأم") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Right, textDirection = TextDirection.Rtl)
                            )
                        }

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

                        Text(
                            text = if (isEnglish) "Date of Birth" else "تاريخ الميلاد:",
                            fontWeight = FontWeight.Bold, color = YemeniTealSecure, fontSize = 13.sp
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = dateOfBirth,
                                onValueChange = { dateOfBirth = it },
                                label = { Text(if (isEnglish) "YYYY-MM-DD" else "اليوم-الشهر-العام") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            OutlinedTextField(
                                value = com.example.ui.screens.TranslationUtils.convertToHijri(dateOfBirth),
                                onValueChange = { },
                                readOnly = true,
                                label = { Text(if (isEnglish) "Hijri" else "الهجري (توليد تلقائي)") },
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = disabilityType,
                                onValueChange = { disabilityType = it },
                                label = { Text(if (isEnglish) "Disability" else "الإعاقة") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            OutlinedTextField(
                                value = bloodType,
                                onValueChange = { bloodType = it },
                                label = { Text(if (isEnglish) "Blood Type" else "فصيلة الدم") },
                                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                            )
                            OutlinedTextField(
                                value = gender,
                                onValueChange = { gender = it },
                                label = { Text(if (isEnglish) "Gender" else "نوع الجنس") },
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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
                            OutlinedTextField(
                                value = educationalStatus,
                                onValueChange = { educationalStatus = it },
                                label = { Text(if (isEnglish) "Edu. Status" else "الحالة التعليمية") },
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            )
                        }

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
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            OutlinedTextField(
                                value = addressGovernorate,
                                onValueChange = { addressGovernorate = it },
                                label = { Text(if (isEnglish) "Governorate" else "المحافظة") },
                                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = addressDistrict,
                                onValueChange = { addressDistrict = it },
                                label = { Text(if (isEnglish) "District" else "المديرية") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            OutlinedTextField(
                                value = addressUzlah,
                                onValueChange = { addressUzlah = it },
                                label = { Text(if (isEnglish) "Neighborhood/Uzlah" else "العزلة/الحي") },
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        viewModel.addCard(YemeniCard(
                                            nationalNumber = nationalNumber,
                                            fullName = fullName,
                                            motherName = motherName,
                                            gender = gender,
                                            bloodType = bloodType,
                                            dateOfBirth = dateOfBirth,
                                            placeOfBirth = placeOfBirth,
                                            maritalStatus = maritalStatus,
                                            profession = profession,
                                            issueDate = issueDate,
                                            expiryDate = expiryDate,
                                            issuePlace = issuePlace,
                                            cardSerial = cardSerial,
                                            address = address
                                        ))
                                        prefs.edit().clear().apply()
                                        onNavigateBack()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniSandGold),
                                modifier = Modifier.padding(top = 16.dp)
                            ) {
                                Text(if (isEnglish) "Save Form" else "حفظ كمسودة")
                            }
                            Button(
                                onClick = { currentStep = 2 },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure),
                                modifier = Modifier.padding(top = 16.dp)
                            ) {
                                Text(if (isEnglish) "Next" else "التالي")
                            }
                        }
                    }

                    2 -> {
                        // Step 2: Capture Photo or Upload from Gallery window
                        Text(
                            text = if (isEnglish) "Standard Biometric Avatar:" else "الصورة البيومترية المعيارية:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = YemeniTealSecure,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right
                        )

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
                        Text(
                            text = if (isEnglish) "Biometric Fingerprints:" else "التقاط البصمات البيومترية:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = YemeniTealSecure,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right
                        )
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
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
                                onClick = { currentStep = 4 },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure)
                            ) {
                                Text(if (isEnglish) "Save & Next" else "حفظ والتالي")
                            }
                        }
                    }

                    4 -> {
                        // Step 4: Witnesses Data window
                        Text(
                            text = if (isEnglish) "First Witness Data:" else "بيانات الشاهد الأول:",
                            fontWeight = FontWeight.Bold, color = YemeniTealSecure, fontSize = 13.sp
                        )
                        OutlinedTextField(
                            value = witness1Name,
                            onValueChange = { witness1Name = it },
                            label = { Text(if (isEnglish) "Full Name" else "الاسم الكامل") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = witness1Id,
                                onValueChange = { witness1Id = it },
                                label = { Text(if (isEnglish) "ID Number" else "رقم الهوية") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            OutlinedTextField(
                                value = witness1Phone,
                                onValueChange = { witness1Phone = it },
                                label = { Text(if (isEnglish) "Phone" else "رقم الجوال") },
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (isEnglish) "Second Witness Data:" else "بيانات الشاهد الثاني:",
                            fontWeight = FontWeight.Bold, color = YemeniTealSecure, fontSize = 13.sp
                        )
                        OutlinedTextField(
                            value = witness2Name,
                            onValueChange = { witness2Name = it },
                            label = { Text(if (isEnglish) "Full Name" else "الاسم الكامل") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedTextField(
                                value = witness2Id,
                                onValueChange = { witness2Id = it },
                                label = { Text(if (isEnglish) "ID Number" else "رقم الهوية") },
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            )
                            OutlinedTextField(
                                value = witness2Phone,
                                onValueChange = { witness2Phone = it },
                                label = { Text(if (isEnglish) "Phone" else "رقم الجوال") },
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedButton(onClick = { currentStep = 3 }) { Text(if (isEnglish) "Back" else "رجوع") }
                            Button(
                                onClick = { currentStep = 5 },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure)
                            ) {
                                Text(if (isEnglish) "Save & Next" else "حفظ والتالي")
                            }
                        }
                    }

                    5 -> {
                        // Step 5: ID Card Preview & Print window
                        Text(
                            text = if (isEnglish) "ID Card Preview & Action:" else "معاينة البطاقة الشخصية والطباعة:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = YemeniTealSecure,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right
                        )

                        val tempYemeniCard = remember(
                            nationalNumber, fullName, motherName, gender, bloodType, dateOfBirth,
                            placeOfBirth, disabilityType, maritalStatus, profession, issueDate, expiryDate,
                            issuePlace, cardSerial, address, avatarPresetIndex, capturedImagePath,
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
                            
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        viewModel.addCard(tempYemeniCard)
                                        prefs.edit().clear().apply()
                                        onNavigateBack()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = YemeniTealSecure)
                            ) {
                                Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEnglish) "Process & Export to Local DB" else "معالجة وترحيل لقاعدة البيانات")
                            }
                        }
                    }
`;

const newCode = code.substring(0, startIndex) + wizardCode + "\n" + endMarker + code.substring(endIndex + endMarker.length);
fs.writeFileSync(filePath, newCode, 'utf-8');
console.log('Successfully updated AddCardScreen.kt');
