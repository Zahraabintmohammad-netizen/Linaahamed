package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.YemeniCard
import com.example.ui.theme.YemeniTealSecure

@Composable
fun UpdateCardDialog(
    card: YemeniCard,
    isEnglish: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (newName: String, newNationalNumber: String) -> Unit
) {
    var fullName by remember { mutableStateOf(card.fullName) }
    var nationalNumber by remember { mutableStateOf(card.nationalNumber) }

    // Live Validation
    val cleanNational = nationalNumber.trim()
    val isNationalValid = cleanNational.length == 11 && cleanNational.all { it.isDigit() }
    val nameWords = fullName.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
    val isNameValid = nameWords.size >= 3
    val canUpdate = isNationalValid && isNameValid

    CompositionLocalProvider(
        LocalLayoutDirection provides (if (isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl)
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = if (isEnglish) "Update Card Details" else "تحديث بيانات البطاقة",
                    fontWeight = FontWeight.Bold,
                    color = YemeniTealSecure,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        isError = !isNameValid && fullName.isNotEmpty(),
                        label = { 
                            Text(
                                text = if (isEnglish) "Full Name" else "الاسم الكامل"
                            ) 
                        },
                        supportingText = {
                            if (!isNameValid && fullName.isNotEmpty()) {
                                Text(
                                    text = if (isEnglish) "Name must be triple/quadruple at least" else "يجب كتابة الاسم ثلاثياً على الأقل",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 11.sp
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = YemeniTealSecure,
                            focusedLabelColor = YemeniTealSecure
                        ),
                        textStyle = LocalTextStyle.current.copy(
                            textAlign = if (isEnglish) TextAlign.Left else TextAlign.Right,
                            textDirection = if (isEnglish) TextDirection.Ltr else TextDirection.Rtl
                        )
                    )

                    OutlinedTextField(
                        value = nationalNumber,
                        onValueChange = { if (it.length <= 11 && it.all { char -> char.isDigit() }) nationalNumber = it },
                        isError = !isNationalValid && nationalNumber.isNotEmpty(),
                        label = { 
                            Text(
                                text = if (isEnglish) "National Number" else "الرقم الوطني"
                            )
                        },
                        supportingText = {
                            if (!isNationalValid && nationalNumber.isNotEmpty()) {
                                Text(
                                    text = if (isEnglish) "Must be exactly 11 digits" else "يجب أن يتكون الرقم الوطني من 11 رقماً بالضبط",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 11.sp
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = YemeniTealSecure,
                            focusedLabelColor = YemeniTealSecure
                        ),
                        textStyle = LocalTextStyle.current.copy(
                            textAlign = TextAlign.Left,
                            textDirection = TextDirection.Ltr
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { if (canUpdate) onConfirm(fullName, nationalNumber) },
                    enabled = canUpdate,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = YemeniTealSecure,
                        disabledContainerColor = YemeniTealSecure.copy(alpha = 0.4f)
                    )
                ) {
                    Text(if (isEnglish) "Update" else "تحديث")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(if (isEnglish) "Cancel" else "إلغاء", color = Color.Gray)
                }
            }
        )
    }
}
