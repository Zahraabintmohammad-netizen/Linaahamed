package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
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
import com.example.ui.YemeniCardViewModel
import com.example.ui.screens.TranslationUtils
import com.example.ui.theme.YemeniGoldLight
import com.example.ui.theme.YemeniSandGold
import com.example.ui.theme.YemeniTealSecure
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BiometricLockOverlay(
    viewModel: YemeniCardViewModel,
    modifier: Modifier = Modifier
) {
    val isEnglish by viewModel.isEnglish.collectAsState()
    val scope = rememberCoroutineScope()
    
    var isScanning by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf(0f) }
    var authSuccess by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf(false) }

    // Infinite pulse scale animation for fingerprint scanner
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scannerScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isScanning) 1.2f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // Scanning progress progress anim
    LaunchedEffect(isScanning) {
        if (isScanning) {
            authError = false
            scanProgress = 0f
            val startTime = System.currentTimeMillis()
            while (scanProgress < 1f) {
                val elapsed = System.currentTimeMillis() - startTime
                scanProgress = (elapsed / 1200f).coerceAtMost(1f)
                delay(16)
            }
            // Authenticated successfully
            authSuccess = true
            delay(400)
            viewModel.setUserAuthenticated(true)
            isScanning = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF072B24), // extremely dark teal background
                        YemeniTealSecure,
                        Color(0xFF041E1A)
                    )
                )
            )
            .testTag("biometric_lock_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Multi-language switcher at top edge of Lock Screen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Little Secure Lock Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = YemeniSandGold,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (isEnglish) "ENCRYPTED" else "بيانات مشفرة",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Quick Toggle Locale Button
            TextButton(
                onClick = { viewModel.setEnglish(!isEnglish) },
                colors = ButtonDefaults.textButtonColors(contentColor = YemeniSandGold),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isEnglish) "العربية" else "English",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        // Central Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(30.dp))
            
            // App Crest / Emblem
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(YemeniSandGold.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = YemeniSandGold,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Main Titles
            Text(
                text = TranslationUtils.translate("bio_lock_title", isEnglish),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = TranslationUtils.translate("bio_lock_desc", isEnglish),
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(60.dp))

            // Animated glowing scanner
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(scannerScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = when {
                                authSuccess -> listOf(Color(0xFF2E7D32).copy(alpha = 0.4f), Color(0xFF2E7D32).copy(alpha = 0.05f))
                                isScanning -> listOf(Color(0xFF00ACC1).copy(alpha = 0.4f), Color(0xFF00ACC1).copy(alpha = 0.05f))
                                else -> listOf(YemeniSandGold.copy(alpha = 0.2f), YemeniSandGold.copy(alpha = 0.02f))
                            }
                        )
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (!isScanning && !authSuccess) {
                            isScanning = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                // Outer rotating/pulse shell
                CircularProgressIndicator(
                    progress = { scanProgress },
                    modifier = Modifier.size(100.dp),
                    color = if (authSuccess) Color(0xFF4CAF50) else Color(0xFF00ACC1),
                    strokeWidth = 3.dp,
                    trackColor = Color.White.copy(alpha = 0.1f),
                )

                // Biometric Graphic Circle
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                authSuccess -> Color(0xFF2E7D32)
                                isScanning -> Color(0xFF00838F)
                                else -> YemeniTealSecure.copy(alpha = 0.9f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (authSuccess) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Scan",
                            tint = if (isScanning) Color.Cyan else YemeniSandGold,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Informational status labels
            AnimatedContent(
                targetState = when {
                    authSuccess -> TranslationUtils.translate("bio_auth_success", isEnglish)
                    isScanning -> if (isEnglish) "Scanning and cryptographic decrypting..." else "جاري مسح البصمة ومطابقة الهوية فدرالياً..."
                    else -> if (isEnglish) "TAP SCANNER TO AUTHENTICATE" else "المس البصمة للتحقق والدخول للمحفظة"
                },
                label = "status_text"
            ) { text ->
                Text(
                    text = text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (authSuccess) Color(0xFF81C784) else YemeniGoldLight,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Simulation Helper (CTA)
            OutlinedButton(
                onClick = {
                    if (!isScanning && !authSuccess) {
                        isScanning = true
                    }
                },
                border = BorderStroke(1.dp, YemeniSandGold.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniSandGold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("simulate_biometric_btn")
            ) {
                Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = TranslationUtils.translate("bio_simulate_cta", isEnglish),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Simple wrapper class to schedule progress timing smoothly
private class TargetAnimation(val duration: Float)
