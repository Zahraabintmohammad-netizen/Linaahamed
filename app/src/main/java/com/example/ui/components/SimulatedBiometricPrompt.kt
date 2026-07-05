package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.YemeniSandGold
import com.example.ui.theme.YemeniTealSecure
import com.example.ui.theme.YemeniRedPrimary
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulatedBiometricPrompt(
    isEnglish: Boolean,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    var authMethod by remember { mutableStateOf(0) } // 0 = Fingerprint, 1 = Face Recognition
    var isScanning by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf(0f) }
    var authSuccess by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf(false) }
    var simulateFailureOnly by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "prompt_pulse")
    val scannerScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isScanning) 1.15f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // Vertical laser line sweep translation
    val laserYOffset by infiniteTransition.animateFloat(
        initialValue = -45f,
        targetValue = 45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_sweep"
    )

    // Visual shake offset representing verification error
    val shakeOffset by animateFloatAsState(
        targetValue = if (authError) 8f else 0f,
        animationSpec = if (authError) {
            repeatable(
                iterations = 3,
                animation = keyframes {
                    durationMillis = 200
                    -6f at 50
                    6f at 100
                    -3f at 150
                    3f at 200
                },
                repeatMode = RepeatMode.Reverse
            )
        } else {
            snap()
        },
        label = "shake"
    )

    // Simulated Scanning loop
    LaunchedEffect(isScanning) {
        if (isScanning) {
            authError = false
            authSuccess = false
            scanProgress = 0f
            val startTime = System.currentTimeMillis()
            val totalTime = 1400f // 1.4 seconds simulation for a high-fidelity feel
            while (scanProgress < 1f) {
                val elapsed = System.currentTimeMillis() - startTime
                scanProgress = (elapsed / totalTime).coerceAtMost(1f)
                delay(20)
            }
            if (simulateFailureOnly) {
                authError = true
                authSuccess = false
                isScanning = false
            } else {
                authSuccess = true
                authError = false
                delay(600) // visual checkmark delay before success trigger
                onSuccess()
                isScanning = false
            }
        }
    }

    Dialog(
        onDismissRequest = { if (!isScanning) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isScanning,
            dismissOnClickOutside = !isScanning,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0D332A),
                            Color(0xFF051C17)
                        )
                    )
                )
                .border(2.dp, YemeniSandGold.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                .padding(24.dp)
                .testTag("simulated_biometric_dialog"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Header standard look-alike
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(YemeniSandGold.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = YemeniSandGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEnglish) "Biometric Security" else "طبقة حماية الهوية",
                            color = YemeniSandGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEnglish) "Device Verification Request" else "طلب تأكيد الهوية الرقمي المرصود من النظام",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 9.sp
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                // Title & Description
                Text(
                    text = if (isEnglish) "Authentication Required" else "مطلوب مصادقة الهوية البيومترية",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (isEnglish) {
                        "Please authenticate using your registered fingerprint or face features to access sensitive digital identity card details."
                    } else {
                        "الرجاء تأكيد البصمة المسجلة في الأحوال المدنية (بصمة الإصبع أو الوجه التفاعلية) لفك تظليل وعرض تفاصيل البطاقة الحساسة."
                    },
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                // Tab Switcher between Fingerprint and Face ID
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Fingerprint Tab
                    Button(
                        onClick = { if (!isScanning) { authMethod = 0; authError = false; authSuccess = false } },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (authMethod == 0) YemeniSandGold else Color.Transparent,
                            contentColor = if (authMethod == 0) Color(0xFF051C17) else Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (isEnglish) "Fingerprint" else "بصمة الإصبع", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Face ID Tab
                    Button(
                        onClick = { if (!isScanning) { authMethod = 1; authError = false; authSuccess = false } },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (authMethod == 1) YemeniSandGold else Color.Transparent,
                            contentColor = if (authMethod == 1) Color(0xFF051C17) else Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (isEnglish) "Face Recognition" else "بصمة الوجه", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Interactive Simulation Outcome Selector (Success vs Failure)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = if (isEnglish) "Configure Simulation Outcome:" else "تخصيص السيناريو لمحاكاة التجربة والسمات:",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.03f))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Success Selection Block
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (!simulateFailureOnly) Color(0xFF137333).copy(alpha = 0.35f) else Color.Transparent)
                                .clickable { if (!isScanning) { simulateFailureOnly = false; authError = false; authSuccess = false } }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (!simulateFailureOnly) Color.Green else Color.Gray)
                                )
                                Text(
                                    text = if (isEnglish) "Simulate Success" else "محاكاة مطابقة ناجحة",
                                    color = if (!simulateFailureOnly) Color.White else Color.White.copy(alpha = 0.5f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Failure Selection Block
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (simulateFailureOnly) Color(0xFFC5221F).copy(alpha = 0.35f) else Color.Transparent)
                                .clickable { if (!isScanning) { simulateFailureOnly = true; authError = false; authSuccess = false } }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (simulateFailureOnly) Color.Red else Color.Gray)
                                )
                                Text(
                                    text = if (isEnglish) "Simulate Failure" else "محاكاة فشل ورفض البصمة",
                                    color = if (simulateFailureOnly) Color.White else Color.White.copy(alpha = 0.5f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // The Scanner Pulse Target with custom shake and color-glow feedbacks
                Box(
                    modifier = Modifier
                        .offset(x = shakeOffset.dp)
                        .size(130.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                authSuccess -> Color.Green.copy(alpha = 0.04f)
                                authError -> Color.Red.copy(alpha = 0.04f)
                                else -> Color.White.copy(alpha = 0.03f)
                            }
                        )
                        .border(
                            2.dp,
                            when {
                                authSuccess -> Color(0xFF2E7D32)
                                authError -> Color(0xFFD32F2F)
                                isScanning -> YemeniSandGold
                                else -> YemeniSandGold.copy(alpha = 0.25f)
                            },
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Scanning Sweep Indicator
                    if (isScanning) {
                        CircularProgressIndicator(
                            progress = { scanProgress },
                            modifier = Modifier.size(118.dp),
                            color = if (simulateFailureOnly) Color.Red else YemeniSandGold,
                            strokeWidth = 3.dp,
                            trackColor = Color.White.copy(alpha = 0.05f)
                        )
                    }

                    // Touch target shape
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .scale(scannerScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = when {
                                        authSuccess -> listOf(Color(0xFF2E7D32), Color(0xFF1B5E20))
                                        authError -> listOf(Color(0xFFC62828), Color(0xFF8E0000))
                                        isScanning -> listOf(
                                            (if (simulateFailureOnly) Color.Red else YemeniSandGold).copy(alpha = 0.4f),
                                            YemeniTealSecure.copy(alpha = 0.8f)
                                        )
                                        else -> listOf(
                                            Color.White.copy(alpha = 0.08f),
                                            Color.White.copy(alpha = 0.02f)
                                        )
                                    }
                                )
                            )
                            .clickable(enabled = !isScanning && !authSuccess) {
                                isScanning = true
                            }
                            .testTag("biometric_scanner_ring"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (authSuccess) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Success",
                                tint = Color.White,
                                modifier = Modifier.size(46.dp)
                            )
                        } else if (authError) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Failed",
                                tint = Color.White,
                                modifier = Modifier.size(46.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (authMethod == 0) Icons.Default.Fingerprint else Icons.Default.Face,
                                contentDescription = "Scan Target",
                                tint = if (isScanning) YemeniSandGold else Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(46.dp)
                            )
                        }

                        // Laser moving horizontal sweep overlay
                        if (isScanning) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .offset(y = laserYOffset.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                if (simulateFailureOnly) Color.Red else YemeniSandGold,
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                        }
                    }
                }

                // Scanning State Hint Text
                Text(
                    text = when {
                        authSuccess -> if (isEnglish) "IDENTIFIED SECURELY" else "تم التحقق والمطابقة بنجاح • آمن"
                        authError -> if (isEnglish) "VERIFICATION FAILED! TAP SCANNER TO RETRY" else "فشل التحقق! اضغط على الحساس لإعادة المحاولة"
                        isScanning -> if (isEnglish) "SECURE SCANNING... HOLD" else "جاري قراءة البيانات الحيوية ومطابقة السمات..."
                        else -> if (isEnglish) "TAP SCANNER TO AUTHENTICATE" else "اضغط على البصمة لبدء المحاكاة والمطابقة"
                    },
                    color = when {
                        authSuccess -> Color.Green
                        authError -> Color(0xFFEF5350)
                        isScanning -> YemeniSandGold
                        else -> Color.White.copy(alpha = 0.5f)
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Action buttons below
                if (!isScanning) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Quick scan simulate button
                        OutlinedButton(
                            onClick = {
                                isScanning = true
                            },
                            border = BorderStroke(1.dp, YemeniSandGold.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniSandGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.2f),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = if (isEnglish) "Fast Scan" else "محاكاة فورية", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Cancel button
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = YemeniRedPrimary.copy(alpha = 0.15f),
                                contentColor = YemeniRedPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = if (isEnglish) "Cancel" else "إلغاء", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Dummy spacer when scanning
                    Box(modifier = Modifier.height(42.dp))
                }
            }
        }
    }
}
