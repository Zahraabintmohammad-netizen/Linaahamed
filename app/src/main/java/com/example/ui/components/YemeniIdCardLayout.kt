package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Verified
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContactPage
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.example.ui.screens.CardCryptoUtils
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.imageResource
import com.example.R
import com.example.data.YemeniCard
import com.example.ui.theme.YemeniGoldLight
import com.example.ui.theme.YemeniRedPrimary
import com.example.ui.theme.YemeniSandGold
import com.example.ui.theme.YemeniTealSecure

import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.ui.screens.TranslationUtils
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.IntSize
import kotlin.math.max
import kotlin.math.abs

@Composable
fun YemeniIdCardLayout(
    card: YemeniCard,
    isFlipped: Boolean,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnglish: Boolean = false,
    cardTheme: Int = 0,
    isVerified: Boolean = false,
    isZoomable: Boolean = true
) {
    var showZoomDialog by remember { mutableStateOf(false) }

    // 3D Rotation Animation
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rotation"
    )

    // Interactive 3D touch/drag/hover rotation states
    var rotateX by remember { mutableStateOf(0f) }
    var rotateY by remember { mutableStateOf(0f) }
    var cardSize by remember { mutableStateOf(IntSize.Zero) }

    val animatedRotateX by animateFloatAsState(
        targetValue = rotateX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rotateX"
    )
    val animatedRotateY by animateFloatAsState(
        targetValue = rotateY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "rotateY"
    )

    // Accessibility High Contrast Border or Golden/Silver Metallic Border
    val borderStroke = if (cardTheme == 4) {
        androidx.compose.foundation.BorderStroke(3.dp, Color.Yellow)
    } else {
        val metallicBrush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFB89155),
                Color(0xFFF5E0BE),
                Color(0xFF8A6F3E),
                Color(0xFFF5E0BE),
                Color(0xFF9F7D46),
                Color(0xFFEECF97),
                Color(0xFF8A6F3E)
            )
        )
        androidx.compose.foundation.BorderStroke(1.8.dp, metallicBrush)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.586f)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .onSizeChanged { cardSize = it }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull()
                        if (change != null && (event.type == PointerEventType.Move || event.type == PointerEventType.Press)) {
                            val width = cardSize.width.toFloat()
                            val height = cardSize.height.toFloat()
                            if (width > 0f && height > 0f) {
                                val position = change.position
                                val normX = (position.x / width) * 2f - 1f
                                val normY = (position.y / height) * 2f - 1f
                                rotateX = -normY.coerceIn(-1f, 1f) * 12f
                                rotateY = normX.coerceIn(-1f, 1f) * 12f
                            }
                        } else if (event.type == PointerEventType.Release || event.type == PointerEventType.Exit) {
                            rotateX = 0f
                            rotateY = 0f
                        }
                    }
                }
            }
            .graphicsLayer {
                val currentTiltY = if (isFlipped) -animatedRotateY else animatedRotateY
                rotationY = rotation + currentTiltY
                rotationX = animatedRotateX
                cameraDistance = 18f * density // Greater camera distance for exquisite 3D depth

                // Dynamic 3D flip lift scale animation peaking at 90 degrees (rotation = 90f)
                val angleRad = (rotation * Math.PI / 180.0).toFloat()
                val flipLift = kotlin.math.sin(angleRad) * 0.10f // lift/scale up to 10% during mid-flip

                // Card scale lift effect on interactive pointer tilt
                val maxTilt = max(abs(animatedRotateX), abs(animatedRotateY)) / 12f
                val tiltScale = maxTilt * 0.03f

                val finalScale = 1f + flipLift + tiltScale
                scaleX = finalScale
                scaleY = finalScale

                // Real Android hardware shadow casting (shadowElevation) that dynamically responds to depth lifts
                shadowElevation = (4f + flipLift * 40f + maxTilt * 10f) * density
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onCardClick() },
                    onLongPress = { if (isZoomable) showZoomDialog = true }
                )
            },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (cardTheme == 4) 2.dp else 16.dp),
        border = borderStroke
    ) {
        // If rotation is more than 90 deg, show the back, else show the front
        val isShowingBack = rotation > 90f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // Prevent mirroring of text on the back of the card
                    if (isShowingBack) {
                        rotationY = 180f
                    }
                }
        ) {
            val tiltX = animatedRotateY
            val tiltY = -animatedRotateX

            if (isShowingBack) {
                CardBack(card = card, isEnglish = isEnglish, cardTheme = cardTheme, isVerified = isVerified, tiltX = tiltX, tiltY = tiltY)
            } else {
                CardFront(card = card, isEnglish = isEnglish, cardTheme = cardTheme, isVerified = isVerified, tiltX = tiltX, tiltY = tiltY)
            }

            // Real-time custom shiny specular gloss overlay that sweeps dynamically across card during tilt and flip
            val shineBrush = remember(animatedRotateX, animatedRotateY, rotation) {
                val offsetX = (animatedRotateY / 12f) * 350f + (rotation / 180f) * 400f
                val offsetY = (-animatedRotateX / 12f) * 350f
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.0f),
                        Color.White.copy(alpha = 0.04f),
                        Color.White.copy(alpha = 0.22f), // vivid light glint
                        Color.White.copy(alpha = 0.04f),
                        Color.White.copy(alpha = 0.0f)
                    ),
                    start = Offset(0f - offsetX, 0f - offsetY),
                    end = Offset(450f - offsetX, 450f - offsetY)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(shineBrush)
            )

            // High-security holographic iridescent laminate shimmer overlay (pearl finish)
            val holoBrush = remember(animatedRotateX, animatedRotateY, rotation) {
                val shiftX = (animatedRotateY / 12f) * 450f + (rotation / 180f) * 350f
                val shiftY = (-animatedRotateX / 12f) * 450f
                Brush.linearGradient(
                    colors = listOf(
                        Color(0x00FF80BF),
                        Color(0x12FF80BF), // Soft Pearl Pink
                        Color(0x1B80FFDF), // Soft Turquoise/Teal Security Hue
                        Color(0x12B280FF), // Soft Purple / Cobalt
                        Color(0x12FFE080), // Soft Gold
                        Color(0x00FF80BF)
                    ),
                    start = Offset(0f - shiftX, 0f - shiftY),
                    end = Offset(600f - shiftX, 600f - shiftY)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(holoBrush)
            )
        }
    }

    if (showZoomDialog) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showZoomDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = true
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f))
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = { showZoomDialog = false }
                    ),
                contentAlignment = Alignment.Center
            ) {
                var isZoomFlipped by remember { mutableStateOf(isFlipped) }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    YemeniIdCardLayout(
                        card = card,
                        isFlipped = isZoomFlipped,
                        onCardClick = { isZoomFlipped = !isZoomFlipped },
                        modifier = Modifier
                            .fillMaxWidth(0.95f)
                            .graphicsLayer {
                                scaleX = 1.3f
                                scaleY = 1.3f
                            },
                        isEnglish = isEnglish,
                        cardTheme = cardTheme,
                        isVerified = isVerified,
                        isZoomable = false
                    )
                    
                    Spacer(modifier = Modifier.height(48.dp))
                    
                    Text(
                        text = if (isEnglish) "Tap card to flip • Tap background to close" else "اضغط على البطاقة للقلب • اضغط على الخلفية للإغلاق",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun CardFront(
    card: YemeniCard,
    isEnglish: Boolean,
    cardTheme: Int = 0,
    isVerified: Boolean = false,
    tiltX: Float = 0f,
    tiltY: Float = 0f
) {
    val backgroundBrush = when (cardTheme) {
        1 -> Brush.linearGradient(colors = listOf(Color(0xFF071935), Color(0xFF1E3A8A), Color(0xFF0E1726))) // Royal Sapphire
        2 -> Brush.linearGradient(colors = listOf(Color(0xFF4C0202), YemeniRedPrimary, Color(0xFF260101))) // Patriot Crimson
        3 -> Brush.linearGradient(colors = listOf(Color(0xFF1F2937), Color(0xFF374151), Color(0xFF111827))) // Charcoal Slate
        4 -> Brush.linearGradient(colors = listOf(Color.Black, Color.Black)) // High Contrast Accessibility
        else -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFE2EBF0), // Fresh bright plastic top
                Color(0xFFCFDCE1), // Rich mid depth
                Color(0xFFBFD0D6)  // Smooth bottom bezel
            )
        )
    }

    val isLightTheme = cardTheme == 0

    val headerTextColor = when (cardTheme) {
        0 -> Color(0xFF0F172A) // Elegant deep charcoal for light mode
        4 -> Color.White
        else -> Color.White
    }

    val labelColor = when (cardTheme) {
        0 -> Color(0xFF004D40) // Highly contrastive and clear deep security teal
        4 -> Color.Yellow
        else -> YemeniGoldLight
    }

    val categoryColor = when (cardTheme) {
        0 -> Color(0xFF475569) // Slate-600 for clean readable description categories
        4 -> Color.White
        else -> Color(0xFFAAAAAA)
    }

    val valueColor = when (cardTheme) {
        0 -> Color(0xFF020617) // Deep crisp black-slate for maximum contrast and readability
        4 -> Color.White
        else -> Color.White
    }

    val primaryTextColor = when (cardTheme) {
        0 -> Color(0xFF020617) // Crisp solid black-slate
        4 -> Color.White
        else -> Color.White
    }

    val nationalStripBg = when (cardTheme) {
        0 -> Color(0x13000000) // Light subtle translucent black for standard light theme
        4 -> Color.DarkGray
        else -> Color(0x33000000)
    }

    val cardTitleArColor = when (cardTheme) {
        0 -> Color(0xFF1E3A8A) // Beautiful authoritative navy sapphire blue
        4 -> Color.Yellow
        else -> YemeniSandGold
    }

    val defaultSignColor = when (cardTheme) {
        0 -> Color(0xFF090D16) // Crisp dark ink signature
        else -> Color(0xFF03221C)
    }

    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
        ) {
            if (isVerified) {
                RepeatingWatermark(tiltX = tiltX, tiltY = tiltY, modifier = Modifier.fillMaxSize())
            }
            // Massive faint background watermark of Republican Eagle
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { 
                        alpha = if (cardTheme == 0) 0.06f else 0.03f 
                        translationX = tiltX * 0.7f * density
                        translationY = tiltY * 0.7f * density
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_yemeni_coat_of_arms),
                    contentDescription = null,
                    modifier = Modifier.size(160.dp)
                )
            }

            // Scattered Subtle Sculpted Republican Eagle Watermarks in background
            ScatteredEagleWatermarks(cardTheme = cardTheme, tiltX = tiltX, tiltY = tiltY, modifier = Modifier.fillMaxSize())

            // Guilloche security line pattern watermark (bypass for theme 4 to reduce contrast noise)
            if (cardTheme != 4) {
                SecurityGuillocheWatermark(tiltX = tiltX, tiltY = tiltY, modifier = Modifier.fillMaxSize(), isLightTheme = isLightTheme)
            }

            // Top Flag Tricolor Ribbon Strip
            TricolorRibbon(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter))

            // Card Front Main Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 10.dp, bottom = 8.dp, start = 12.dp, end = 12.dp)
            ) {
                // Header Row (RTL)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(0.5.dp)
                    ) {
                        Text(
                            text = "الجمهورية اليمنية",
                            color = if (cardTheme == 0) Color(0xFF1E293B) else headerTextColor,
                            fontSize = 11.sp,
                            fontWeight = if (cardTheme == 4) FontWeight.ExtraBold else FontWeight.Bold,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = (if (cardTheme == 0) Color.LightGray else Color.Black).copy(alpha = 0.25f),
                                    offset = Offset(0.8f, 0.8f),
                                    blurRadius = 1.5f
                                )
                            ),
                            lineHeight = 11.sp
                        )
                        Text(
                            text = "وزارة الداخلية",
                            color = if (cardTheme == 0) Color(0xFF334155) else labelColor,
                            fontSize = 8.sp,
                            fontWeight = if (cardTheme == 4) FontWeight.Bold else FontWeight.Medium,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = (if (cardTheme == 0) Color.LightGray else Color.Black).copy(alpha = 0.15f),
                                    offset = Offset(0.5f, 0.5f),
                                    blurRadius = 1f
                                )
                            ),
                            lineHeight = 8.sp
                        )
                        Text(
                            text = "مصلحة الأحوال المدنية والسجل المدني",
                            color = if (cardTheme == 0) Color(0xFF475569) else categoryColor,
                            fontSize = 7.sp,
                            fontWeight = if (cardTheme == 4) FontWeight.Bold else FontWeight.Normal,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = (if (cardTheme == 0) Color.LightGray else Color.Black).copy(alpha = 0.12f),
                                    offset = Offset(0.5f, 0.5f),
                                    blurRadius = 1f
                                )
                            ),
                            lineHeight = 7.sp
                        )
                    }

                    // National Golden Eagle Crest Watermark/Emblem drawn dynamically
                    val emblemBitmap = ImageBitmap.imageResource(id = R.drawable.img_yemeni_coat_of_arms)
                    Box(
                        modifier = Modifier
                            .size(54.6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(48.3.dp)) {
                            drawImage(
                                image = emblemBitmap,
                                dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt()),
                                blendMode = androidx.compose.ui.graphics.BlendMode.Multiply
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(0.5.dp)
                    ) {
                        Text(
                            text = "REPUBLIC OF YEMEN",
                            color = if (cardTheme == 0) Color(0xFF1E293B) else headerTextColor,
                            fontSize = 10.sp,
                            fontWeight = if (cardTheme == 4) FontWeight.ExtraBold else FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = (if (cardTheme == 0) Color.LightGray else Color.Black).copy(alpha = 0.25f),
                                    offset = Offset(0.8f, 0.8f),
                                    blurRadius = 1.5f
                                )
                            ),
                            lineHeight = 10.sp
                        )
                        Text(
                            text = "Ministry of Interior",
                            color = if (cardTheme == 0) Color(0xFF334155) else labelColor,
                            fontSize = 7.5.sp,
                            fontWeight = if (cardTheme == 4) FontWeight.Bold else FontWeight.Medium,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = (if (cardTheme == 0) Color.LightGray else Color.Black).copy(alpha = 0.15f),
                                    offset = Offset(0.5f, 0.5f),
                                    blurRadius = 1f
                                )
                            ),
                            lineHeight = 7.5.sp
                        )
                        Text(
                            text = "Civil Status & Civil Registration",
                            color = if (cardTheme == 0) Color(0xFF475569) else categoryColor,
                            fontSize = 6.5.sp,
                            fontWeight = if (cardTheme == 4) FontWeight.Bold else FontWeight.Normal,
                            style = androidx.compose.ui.text.TextStyle(
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = (if (cardTheme == 0) Color.LightGray else Color.Black).copy(alpha = 0.12f),
                                    offset = Offset(0.5f, 0.5f),
                                    blurRadius = 1f
                                )
                            ),
                            lineHeight = 6.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(1.dp))

                // Body containing Details on the RIGHT and Photo on the LEFT (SWAPPED to match real card under RTL!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Item 1 (drawn first on the Right under RTL): Details Column
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(0.dp) // Extremely tight line spacings as requested!
                    ) {
                        val bloodColor = if (cardTheme == 4) Color.Yellow else YemeniRedPrimary

                        // Text title of the Personal Card aligned to the center as requested
                        Text(
                            text = if (isEnglish) "PERSONAL CARD" else "بطاقة شخصية",
                            color = if (cardTheme == 0) Color(0xFF1E3A8A) else cardTitleArColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 1.dp),
                            textAlign = TextAlign.Center
                        )

                        // Centered National Number row layout under theme 0 (photo match)
                        if (cardTheme == 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 0.5.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الرقم الوطني : ",
                                    color = Color(0xFF475569),
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                                    Text(
                                        text = formatNationalNumber(TranslationUtils.convertToEnglishNumbers(card.nationalNumber)),
                                        color = if (isValidNationalNumber(TranslationUtils.convertToEnglishNumbers(card.nationalNumber))) Color(0xFF0F2C59) else Color(0xFFD32F2F), // Prominent Dark Blue color, or Red if invalid layout!
                                        fontSize = 13.5.sp, // Clarified and larger size
                                        fontWeight = FontWeight.Black, // Bold and clear
                                        letterSpacing = 1.2.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        } else {
                            // Centered National Number Strip (Highlighted style for custom themes)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(nationalStripBg, RoundedCornerShape(4.dp))
                                    .padding(vertical = 1.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = TranslationUtils.translate("lbl_national_number", isEnglish) + " : ",
                                    color = labelColor,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                                    Text(
                                        text = formatNationalNumber(TranslationUtils.convertToEnglishNumbers(card.nationalNumber)),
                                        color = if (isValidNationalNumber(TranslationUtils.convertToEnglishNumbers(card.nationalNumber))) Color(0xFF0F2C59) else Color(0xFFD32F2F), // Prominent Dark Blue color, or Red if invalid layout
                                        fontSize = 13.5.sp, // Clarified and larger size
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.2.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        // Personal data fields with beautiful layouts
                        Column(verticalArrangement = Arrangement.spacedBy(0.01.dp)) {
                            // Name row - Centered name with hidden label as requested!
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 0.1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = card.fullName,
                                    color = primaryTextColor,
                                    fontSize = 12.sp, // Clear and prominent
                                    fontWeight = FontWeight.Black, // Ultra-bold
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Horizontal separator matching scratching in the photo
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 0.1.dp)
                                    .fillMaxWidth(0.92f)
                                    .height(0.5.dp)
                                    .background(primaryTextColor.copy(alpha = 0.15f))
                            )

                            if (cardTheme == 0) {
                                // Separate Date of Birth Row (Gregorian - Hijri)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Text(
                                        text = "تاريخ الميلاد :-",
                                        color = categoryColor,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    val gregDateStr = TranslationUtils.convertToEnglishNumbers(card.dateOfBirth).replace("-", "/")
                                    val hijriDateStr = TranslationUtils.getHijriDate(card.dateOfBirth)
                                    val dobCombined = if (hijriDateStr.isNotBlank()) {
                                        "$gregDateStr _ $hijriDateStr"
                                    } else {
                                        gregDateStr
                                    }
                                    Text(
                                        text = dobCombined,
                                        color = primaryTextColor,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                // Separate Place of Birth Row (Country * Governorate * District * Uzlah)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Text(
                                        text = "محل الميلاد :-",
                                        color = categoryColor,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    val pOfBirth = if (card.birthDistrict.isNotBlank()) {
                                        val parts = mutableListOf<String>()
                                        if (card.birthCountry.isNotBlank()) parts.add(card.birthCountry)
                                        if (card.birthGovernorate.isNotBlank()) parts.add(card.birthGovernorate)
                                        if (card.birthDistrict.isNotBlank()) parts.add(card.birthDistrict)
                                        if (card.birthUzlah.isNotBlank()) parts.add(card.birthUzlah)
                                        parts.joinToString(" * ")
                                    } else {
                                        val parts = mutableListOf<String>()
                                        if (card.birthCountry.isNotBlank()) parts.add(card.birthCountry)
                                        parts.add(card.placeOfBirth)
                                        if (card.uzlahOfBirth.isNotBlank()) parts.add(card.uzlahOfBirth)
                                        parts.joinToString(" * ")
                                    }
                                    Text(
                                        text = pOfBirth,
                                        color = primaryTextColor,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Text(
                                        text = "فصيلة الدم :-",
                                        color = categoryColor,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = card.bloodType,
                                        color = Color(0xFFCE1126), // Yemen flag red for clear authenticity
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            } else {
                                // Default split layout for non-standard themes
                                if (isEnglish) {
                                    // 1. Place of Birth
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        Text(
                                            text = "Place of Birth :-",
                                            color = categoryColor,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (card.birthDistrict.isNotBlank()) {
                                                val countryEng = if (card.birthCountry == "اليمن") "Yemen" else card.birthCountry
                                                val govEng = TranslationUtils.getEnglishGovernorate(card.birthGovernorate)
                                                val distEng = TranslationUtils.getEnglishUzlah(card.birthDistrict)
                                                if (card.showUzlahOnCard && card.birthUzlah.isNotBlank()) {
                                                    "$countryEng-$govEng-$distEng-${card.birthUzlah}"
                                                } else {
                                                    "$countryEng-$govEng-$distEng"
                                                }
                                            } else if (card.uzlahOfBirth.isNotBlank()) {
                                                "${TranslationUtils.getEnglishGovernorate(card.placeOfBirth)} / ${TranslationUtils.getEnglishUzlah(card.uzlahOfBirth)}"
                                            } else {
                                                TranslationUtils.getEnglishGovernorate(card.placeOfBirth)
                                            },
                                            color = valueColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(0.1.dp))

                                    // 2. Date of Birth
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        Text(
                                            text = "Date of Birth :-",
                                            color = categoryColor,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        val gregDateStr = TranslationUtils.convertToEnglishNumbers(card.dateOfBirth).replace("-", "/")
                                        val hijriDateStr = TranslationUtils.getHijriDate(card.dateOfBirth)
                                        val dobCombined = if (hijriDateStr.isNotBlank()) {
                                            "$gregDateStr _ $hijriDateStr"
                                        } else {
                                            gregDateStr
                                        }
                                        CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                                            Text(
                                                text = dobCombined,
                                                color = valueColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                style = androidx.compose.ui.text.TextStyle(
                                                    textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                                                    textAlign = TextAlign.Left
                                                )
                                            )
                                        }
                                    }
                                } else {
                                    // 1. Place of Birth
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        Text(
                                            text = "محل الميلاد :-",
                                            color = categoryColor,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (card.birthDistrict.isNotBlank()) { if (card.showUzlahOnCard && card.birthUzlah.isNotBlank()) "${card.birthCountry} * ${card.birthGovernorate} * ${card.birthDistrict} * ${card.birthUzlah}" else "${card.birthCountry} * ${card.birthGovernorate} * ${card.birthDistrict}" } else if (card.uzlahOfBirth.isNotBlank()) "${card.placeOfBirth} * ${card.uzlahOfBirth}" else card.placeOfBirth,
                                            color = valueColor,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(0.1.dp))

                                    // 2. Date of Birth
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        Text(
                                            text = "تاريخ الميلاد :-",
                                            color = categoryColor,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        val gregDateStr = TranslationUtils.convertToEnglishNumbers(card.dateOfBirth).replace("-", "/")
                                        val hijriDateStr = TranslationUtils.getHijriDate(card.dateOfBirth)
                                        val dobCombined = if (hijriDateStr.isNotBlank()) {
                                            "$gregDateStr _ $hijriDateStr"
                                        } else {
                                            gregDateStr
                                        }
                                        CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                                            Text(
                                                text = dobCombined,
                                                color = valueColor,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                style = androidx.compose.ui.text.TextStyle(
                                                    textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                                                    textAlign = TextAlign.Left
                                                )
                                            )
                                        }
                                    }
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    // Left Side (Blood Class)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isEnglish) {
                                            Text(
                                                text = TranslationUtils.translate("lbl_blood", isEnglish),
                                                color = categoryColor,
                                                fontSize = 8.sp
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = card.bloodType,
                                                color = bloodColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        } else {
                                            Text(
                                                text = "فصيلة الدم:",
                                                color = categoryColor,
                                                fontSize = 8.sp
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = card.bloodType,
                                                color = bloodColor,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                    // Right side (Disability Type instead of Gender, visible only if there is a disability)
                                    val hasDisability = card.disabilityType.isNotBlank() && card.disabilityType != "بلا" && card.disabilityType != "None"
                                    if (hasDisability) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (isEnglish) {
                                                Text(
                                                    text = "Disability:",
                                                    color = categoryColor,
                                                    fontSize = 8.sp
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                val englishDisability = when (card.disabilityType) {
                                                    "بصرية" -> "Visual"
                                                    "حركية" -> "Physical"
                                                    "سمعية" -> "Hearing"
                                                    "نطق" -> "Speech"
                                                    "ذهنية" -> "Intellectual"
                                                    else -> card.disabilityType
                                                }
                                                Text(
                                                    text = englishDisability,
                                                    color = valueColor,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            } else {
                                                Text(
                                                    text = "الإعاقة:",
                                                    color = categoryColor,
                                                    fontSize = 8.sp
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = card.disabilityType,
                                                    color = valueColor,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Spacer weight 1f to push the bottom elements to the bottom and keep details tightly packed
                        Spacer(modifier = Modifier.weight(1f))

                        // Card title (Hiding the text of the Automated Personal Card as requested)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Real Scannable National ID QR Code
                            QrCodeRenderer(
                                content = card.nationalNumber,
                                qrColor = Color.Black,
                                backgroundColor = Color.White,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(28.dp) // Provided more scannable space
                                    .clip(RoundedCornerShape(2.dp))
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // Front Face Bottom Barcode/رمز الكود as requested
                        SimulatedPdf417Barcode(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp) // Substantially larger barcode height
                                .clip(RoundedCornerShape(1.5.dp))
                        )
                    }

                    // Item 2 (drawn second on the Left under RTL): Biometric Avatar & Chip Column
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Beautiful Dedicated Photo Frame Container with a dual security border and shadow
                        Box(
                            modifier = Modifier
                                .size(width = 78.dp, height = 84.dp) // Perfect proportional aspect ratio for personal portrait
                                .shadow(elevation = 2.dp, shape = RoundedCornerShape(8.dp))
                                .background(Color.White, RoundedCornerShape(8.dp))
                                .border(
                                    width = 1.5.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            if (cardTheme == 0) Color(0xFF1E3A8A) else labelColor,
                                            if (cardTheme == 0) Color(0xFFD97706) else YemeniSandGold
                                        )
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(1.5.dp), // Tiny inset to show the inner fine white border
                            contentAlignment = Alignment.Center
                        ) {
                            // Photo content Box
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFF1F5F9))
                            ) {
                                if (!card.customPhotoPath.isNullOrBlank()) {
                                    val base64Bitmap = remember(card.customPhotoPath) {
                                        try {
                                            val cleanBase64 = if (card.customPhotoPath.contains(",")) {
                                                card.customPhotoPath.substringAfter(",")
                                            } else {
                                                card.customPhotoPath
                                            }
                                            val decodedBytes = android.util.Base64.decode(cleanBase64, android.util.Base64.DEFAULT)
                                            android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                                        } catch (e: Exception) {
                                            null
                                        }
                                    }
                                    if (base64Bitmap != null) {
                                        androidx.compose.foundation.Image(
                                            bitmap = base64Bitmap.asImageBitmap(),
                                            contentDescription = "Custom Selfie",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        coil.compose.AsyncImage(
                                            model = card.customPhotoPath,
                                            contentDescription = "Custom Photo URI",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                } else {
                                    // Default placeholder
                                    PresetAvatarRenderer(
                                        presetIndex = card.avatarPresetIndex,
                                        gender = card.gender,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    
                                    // Subtle instruction text overlay for inserting photo
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.BottomCenter)
                                            .background(Color.Black.copy(alpha = 0.55f))
                                            .padding(vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = if (isEnglish) "INSERT PHOTO" else "إدراج الصورة",
                                            color = Color.White,
                                            fontSize = 6.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }

                                // Interactive camera icon in corner to represent that this is an insertion point
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                        .size(13.dp)
                                        .background(Color.White.copy(alpha = 0.85f), CircleShape)
                                        .padding(1.5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CameraAlt,
                                        contentDescription = "Photo slot",
                                        tint = Color(0xFF1E3A8A),
                                        modifier = Modifier.size(10.dp)
                                    )
                                }

                                // Official Transparent Security Laminate Seal / Watermark Stamp
                                // This is positioned at the bottom-right corner, representing an official stamp partially overlaying the photo
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 5.dp, y = 5.dp)
                                        .size(28.dp)
                                        .graphicsLayer { alpha = 0.75f }
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        // Draw security outer stamp circle
                                        drawCircle(
                                            color = Color(0xFF15803D).copy(alpha = 0.4f), // Security Green Ink Stamp
                                            radius = size.width * 0.45f,
                                            style = Stroke(width = 1f)
                                        )
                                        drawCircle(
                                            color = Color(0xFF15803D).copy(alpha = 0.3f),
                                            radius = size.width * 0.38f,
                                            style = Stroke(width = 0.5f)
                                        )
                                    }
                                    // A small eagle inside the seal
                                    Icon(
                                        painter = painterResource(id = R.drawable.img_yemeni_coat_of_arms),
                                        contentDescription = null,
                                        tint = Color(0xFF15803D).copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .size(14.dp)
                                            .align(Alignment.Center)
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Secure Smart Gold Chip
                            BiometricGoldChip(modifier = Modifier.size(32.dp, 24.dp))

                            // Citizen's Signature
                            CardSignatureView(
                                signatureData = card.signatureData,
                                modifier = Modifier.size(44.dp, 24.dp),
                                lineColor = defaultSignColor
                            )
                        }
                    }
                }
            }
            if (isVerified) {
                AnimatedVerificationStamp(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 24.dp, bottom = 44.dp),
                    isEnglish = isEnglish
                )
            }
        }
    }
}

@Composable
fun CardBack(
    card: YemeniCard,
    isEnglish: Boolean,
    cardTheme: Int = 0,
    isVerified: Boolean = false,
    tiltX: Float = 0f,
    tiltY: Float = 0f
) {
    if (cardTheme == 0) {
        // Authentic Yemeni ID Card Back Side (matching user photos perfectly!)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFE2EBF0), // Fresh bright plastic top
                            Color(0xFFCFDCE1), // Rich mid depth
                            Color(0xFFBFD0D6)  // Smooth bottom bezel
                        )
                    )
                )
        ) {
            if (isVerified) {
                RepeatingWatermark(tiltX = tiltX, tiltY = tiltY, modifier = Modifier.fillMaxSize())
            }
            // Massive faint background watermark of Republican Eagle
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { 
                        alpha = 0.06f 
                        translationX = tiltX * 0.7f * density
                        translationY = tiltY * 0.7f * density
                    },
                contentAlignment = Alignment.Center
            ) {
                val watermarkBitmap = ImageBitmap.imageResource(id = R.drawable.img_yemeni_coat_of_arms)
                Canvas(modifier = Modifier.size(160.dp)) {
                    drawImage(
                        image = watermarkBitmap,
                        dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt()),
                        blendMode = androidx.compose.ui.graphics.BlendMode.Multiply
                    )
                }
            }

            // Scattered Subtle Sculpted Republican Eagle Watermarks in background
            ScatteredEagleWatermarks(cardTheme = cardTheme, tiltX = tiltX, tiltY = tiltY, modifier = Modifier.fillMaxSize())

            // Real light blue-grey guilloche watermark
            SecurityGuillocheWatermark(tiltX = tiltX, tiltY = tiltY, modifier = Modifier.fillMaxSize(), isLightTheme = true)

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // SAGE GREEN BAND AT THE TOP (28% height to allow barcode space to expand upwards)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.28f)
                        .background(Color(0xFFD6DFD5)) // Realistic sage green matching photo
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                ) {
                    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                        val backEmblemBitmap = ImageBitmap.imageResource(id = R.drawable.img_yemeni_coat_of_arms)
                        // Left: Golden-brown/Dark-olive Eagle watermark representation on the top left
                        Box(
                            modifier = Modifier
                                .align(androidx.compose.ui.AbsoluteAlignment.TopLeft)
                                .size(46.dp) // Perfect size to fit within the 28% green band without overflow
                                .graphicsLayer { 
                                    translationX = tiltX * 0.4f * density
                                    translationY = tiltY * 0.4f * density
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawImage(
                                    image = backEmblemBitmap,
                                    dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt()),
                                    alpha = 0.95f,
                                    blendMode = androidx.compose.ui.graphics.BlendMode.Multiply // Perfect color blending with card background
                                )
                            }
                        }

                        // Right: The labels and values
                        CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides (if (isEnglish) androidx.compose.ui.unit.LayoutDirection.Ltr else androidx.compose.ui.unit.LayoutDirection.Rtl)) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy((-3.5).dp), // compressed line spacing to half the previous distance
                                modifier = Modifier
                                    .align(androidx.compose.ui.AbsoluteAlignment.CenterRight)
                                    .wrapContentHeight(), // packed tightly to minimize gap
                                horizontalAlignment = Alignment.End
                            ) {
                                BackMetaRowLight(label = if (isEnglish) "Issue Office" else "جهة الإصدار", value = card.issuePlace, isEnglish = isEnglish)
                                BackMetaRowLight(label = if (isEnglish) "Issue Date" else "تاريخ الإصدار", value = TranslationUtils.convertToEnglishNumbers(card.issueDate), isEnglish = isEnglish)
                                BackMetaRowLight(label = if (isEnglish) "Expiry Date" else "تاريخ الإنتهاء", value = TranslationUtils.convertToEnglishNumbers(card.expiryDate), isEnglish = isEnglish)
                            }
                        }
                    }
                }

                // INSTRUCTION / WARNING STRIP
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFCBD5C5)) // slightly darker sage/olive horizontal line
                        .padding(vertical = 1.dp, horizontal = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy((-3.5).dp) // heavily compressed line spacing
                    ) {
                        Text(
                            text = if (isEnglish) "- The card is an important document and must be preserved" else "- البطاقة وثيقة هامة يجب الحفاظ عليها",
                            color = Color(0xFF0A0F0D), // Much darker, high-contrast dark green-black for extreme clarity
                            fontSize = 7.5.sp, // Slightly increased font size for better readability
                            fontWeight = FontWeight.ExtraBold, // Extra bold for maximum clarity
                            lineHeight = 7.sp,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = if (isEnglish) "- In case of loss or damage, report to the nearest police station" else "- في حالة فقدان البطاقة أو تلفها يجب إبلاغ أقرب مركز شرطة",
                            color = Color(0xFF0A0F0D), // Much darker, high-contrast dark green-black for extreme clarity
                            fontSize = 7.5.sp, // Slightly increased font size for better readability
                            fontWeight = FontWeight.ExtraBold, // Extra bold for maximum clarity
                            lineHeight = 7.sp,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // BOTTOM WHITE PORTION (scannable PDF417 + serial/national number)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.72f) // Expanded white portion for barcodes to extend upwards
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Big PDF417 matrix and QR code in the center!
                        Row(
                            modifier = Modifier.fillMaxWidth(0.95f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SimulatedPdf417Barcode(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(84.dp) // Expanded barcode height upwards by an additional line's height (from 70dp to 84dp)
                                    .background(Color.White)
                                    .padding(end = 12.dp)
                            )
                            
                            QrCodeRenderer(
                                content = "https://yemen-moi-verify.gov.ye/v/${card.nationalNumber}",
                                qrColor = Color.Black,
                                backgroundColor = Color.White,
                                modifier = Modifier
                                    .size(84.dp) // Expanded QR code height/size upwards by an additional line's height (from 70dp to 84dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }

                        // Force LTR on this bottom text row to ensure Serial is physically on the LEFT and National Number is on the RIGHT as requested by the user
                        CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left: Serial key "C03EE9" style typewriter mono font
                                Text(
                                    text = card.cardSerial.uppercase(),
                                    color = Color(0xFF374151),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    style = androidx.compose.ui.text.TextStyle(
                                        textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                                        textAlign = TextAlign.Left
                                    )
                                )

                                // Right: National Number formatted/plain printed
                                Text(
                                    text = formatNationalNumber(TranslationUtils.convertToEnglishNumbers(card.nationalNumber)),
                                    color = if (isValidNationalNumber(TranslationUtils.convertToEnglishNumbers(card.nationalNumber))) Color.Black else Color(0xFFD32F2F),
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    style = androidx.compose.ui.text.TextStyle(
                                        textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                                        textAlign = TextAlign.Left
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (isVerified) {
                AnimatedVerificationStamp(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 24.dp, bottom = 12.dp),
                    isEnglish = isEnglish
                )
            }

            // Bottom Flag Tricolor Ribbon Strip
            TricolorRibbon(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter))
        }
    } else {
        // Fallback for dark themes (Themes 1, 2, 3, 4)
        val backgroundBrush = when (cardTheme) {
            1 -> Brush.linearGradient(colors = listOf(Color(0xFF071935), Color(0xFF1E3A8A), Color(0xFF0E1726)))
            2 -> Brush.linearGradient(colors = listOf(Color(0xFF4C0202), YemeniRedPrimary, Color(0xFF260101)))
            3 -> Brush.linearGradient(colors = listOf(Color(0xFF1F2937), Color(0xFF374151), Color(0xFF111827)))
            4 -> Brush.linearGradient(colors = listOf(Color.Black, Color.Black))
            else -> Brush.linearGradient(colors = listOf(Color(0xFF071935), Color(0xFF1E3A8A), Color(0xFF0E1726)))
        }

        val labelColor = when (cardTheme) {
            4 -> Color.Yellow
            else -> YemeniGoldLight
        }

        val iconTint = when (cardTheme) {
            1 -> Color(0xFF93C5FD)
            2 -> YemeniSandGold
            3 -> Color(0xFF9CA3AF)
            4 -> Color.Yellow
            else -> YemeniSandGold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
        ) {
            if (isVerified) {
                RepeatingWatermark(tiltX = tiltX, tiltY = tiltY, modifier = Modifier.fillMaxSize())
            }
            // Scattered Subtle Sculpted Republican Eagle Watermarks in background
            ScatteredEagleWatermarks(cardTheme = cardTheme, tiltX = tiltX, tiltY = tiltY, modifier = Modifier.fillMaxSize())

            if (cardTheme != 4) {
                SecurityGuillocheWatermark(tiltX = tiltX, tiltY = tiltY, modifier = Modifier.fillMaxSize(), isLightTheme = false)
            }

            // Bottom Flag Tricolor Ribbon Strip
            TricolorRibbon(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter))

            // Card Back Details Column
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp, bottom = 12.dp, start = 12.dp, end = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Back Title block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = TranslationUtils.translate("lbl_technical_record", isEnglish),
                        color = labelColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${TranslationUtils.translate("lbl_serial", isEnglish)} ${card.cardSerial}",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Back Metadata Fields (2-column layout)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp) // compressed spacing
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Left Column
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            BackMetaRow(label = TranslationUtils.translate("lbl_mother_name", isEnglish), value = card.motherName, isEnglish = isEnglish, cardTheme = cardTheme)
                            BackMetaRow(label = TranslationUtils.translate("lbl_address", isEnglish), value = card.address, isEnglish = isEnglish, cardTheme = cardTheme)
                            BackMetaRow(label = TranslationUtils.translate("lbl_profession", isEnglish), value = card.profession, isEnglish = isEnglish, cardTheme = cardTheme)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        // Right Column
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            BackMetaRow(label = TranslationUtils.translate("lbl_issue_place", isEnglish), value = card.issuePlace, isEnglish = isEnglish, cardTheme = cardTheme)
                            BackMetaRow(label = TranslationUtils.translate("lbl_issue_date", isEnglish), value = TranslationUtils.convertToEnglishNumbers(card.issueDate), isEnglish = isEnglish, cardTheme = cardTheme)
                            BackMetaRow(label = TranslationUtils.translate("lbl_expiry_date", isEnglish), value = TranslationUtils.convertToEnglishNumbers(card.expiryDate), isEnglish = isEnglish, cardTheme = cardTheme)
                        }
                    }
                }

                // Simulated Barcode and Thumbprint details
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Vector Simulated QR and fingerprint logos for biometric vibes
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Biometric Info",
                            tint = iconTint,
                            modifier = Modifier.size(28.dp) // Expanded fingerprint
                        )

                        QrCodeRenderer(
                            content = "https://yemen-moi-verify.gov.ye/v/${card.nationalNumber}",
                            qrColor = Color.Black,
                            backgroundColor = Color.White,
                            modifier = Modifier
                                .size(38.dp) // Expanded QR code
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }

                    // Interactive indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = TranslationUtils.translate("lbl_tap_back", isEnglish),
                            color = labelColor.copy(alpha = 0.8f),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.HistoryEdu,
                            contentDescription = "Signature",
                            tint = iconTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Barcode simulation with a live safety health indicator
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                        modifier = Modifier.padding(top = 1.dp)
                    ) {
                        SimulatedBarcode(
                            text = card.nationalNumber,
                            modifier = Modifier
                                .width(95.dp) // Expanded barcode width
                                .height(26.dp) // Expanded barcode height
                                .background(Color.White, RoundedCornerShape(2.dp))
                                .padding(1.dp)
                        )
                        
                        // Live health analysis indicator of the national ID number representation
                        val cleanNational = card.nationalNumber.replace(" ", "").trim()
                        val isIdValid = cleanNational.length == 11 && cleanNational.all { it.isDigit() }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (isIdValid) Color(0xFF2E7D32).copy(alpha = 0.15f) else Color(0xFFC62828).copy(alpha = 0.15f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(if (isIdValid) Color(0xFF4CAF50) else Color(0xFFF44336))
                            )
                            Text(
                                text = if (isIdValid) {
                                    if (isEnglish) "Valid format" else "رقم هوية سليم"
                                } else {
                                    if (isEnglish) "Invalid format" else "بحاجة لتصحيح"
                                },
                                color = if (isIdValid) Color(0xFF1B5E20) else Color(0xFFB71C1C),
                                fontSize = 5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
            if (isVerified) {
                AnimatedVerificationStamp(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 24.dp, bottom = 12.dp),
                    isEnglish = isEnglish
                )
            }
        }
    }
}

@Composable
fun BackMetaRowLight(label: String, value: String, isEnglish: Boolean = false, tightLayout: Boolean = false) {
    Row(
        modifier = if (tightLayout) Modifier.padding(horizontal = 2.dp) else Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        horizontalArrangement = if (isEnglish) Arrangement.Start else Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isEnglish) {
            Text(
                text = "$label:",
                color = Color(0xFF111827), // high-contrast dark slate
                fontSize = 8.sp, // slightly larger for readability
                fontWeight = FontWeight.ExtraBold, // clear and bold
                textAlign = TextAlign.Left,
                modifier = if (tightLayout) Modifier else Modifier.width(58.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = value,
                color = Color(0xFF000000), // pure black
                fontSize = 9.sp, // slightly larger for readability
                fontWeight = FontWeight.Black, // ultra-bold and clear
                textAlign = TextAlign.Left,
                modifier = if (tightLayout) Modifier else Modifier.weight(1f)
            )
        } else {
            Text(
                text = "$label:",
                color = Color(0xFF111827), // high-contrast dark slate
                fontSize = 8.sp, // slightly larger for readability
                fontWeight = FontWeight.ExtraBold, // clear and bold
                textAlign = TextAlign.Right,
                modifier = if (tightLayout) Modifier else Modifier.width(56.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            val isLtr = value.none { it in '\u0600'..'\u06FF' }
            if (isLtr) {
                CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                    Text(
                        text = value,
                        color = Color(0xFF000000), // pure black
                        fontSize = 9.sp, // slightly larger for readability
                        fontWeight = FontWeight.Black, // ultra-bold and clear
                        fontFamily = if (value.any { it.isDigit() }) FontFamily.Monospace else FontFamily.Default,
                        textAlign = TextAlign.Right,
                        modifier = if (tightLayout) Modifier else Modifier.weight(1f),
                        style = androidx.compose.ui.text.TextStyle(
                            textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                            lineHeight = 10.sp
                        )
                    )
                }
            } else {
                Text(
                    text = value,
                    color = Color(0xFF000000), // pure black
                    fontSize = 9.sp, // slightly larger for readability
                    fontWeight = FontWeight.Black, // ultra-bold and clear
                    textAlign = TextAlign.Right,
                    modifier = if (tightLayout) Modifier else Modifier.weight(1f),
                    style = androidx.compose.ui.text.TextStyle(
                        lineHeight = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
fun BackMetaRow(label: String, value: String, isEnglish: Boolean = false, cardTheme: Int = 0, tightLayout: Boolean = false) {
    val categoryColor = when (cardTheme) {
        4 -> Color.Yellow
        else -> Color(0xFFD1D5DB) // lighter gray for better contrast
    }

    Row(
        modifier = if (tightLayout) {
            Modifier.padding(vertical = 0.1.dp)
        } else {
            Modifier.fillMaxWidth().padding(vertical = 0.1.dp)
        },
        horizontalArrangement = if (isEnglish) Arrangement.Start else Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isEnglish) {
            Text(
                text = "$label:",
                color = categoryColor,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Left,
                modifier = if (tightLayout) Modifier else Modifier.width(52.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                textAlign = TextAlign.Left,
                modifier = if (tightLayout) Modifier else Modifier.weight(1f)
            )
        } else {
            Text(
                text = "$label:",
                color = categoryColor,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Right,
                modifier = if (tightLayout) Modifier else Modifier.width(48.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            val isLtr = value.none { it in '\u0600'..'\u06FF' }
            if (isLtr) {
                CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr) {
                    Text(
                        text = value,
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = if (value.any { it.isDigit() }) FontFamily.Monospace else FontFamily.Default,
                        maxLines = 1,
                        textAlign = TextAlign.Right,
                        modifier = if (tightLayout) Modifier else Modifier.weight(1f),
                        style = androidx.compose.ui.text.TextStyle(
                            textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                        )
                    )
                }
            } else {
                Text(
                    text = value,
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    textAlign = TextAlign.Right,
                    modifier = if (tightLayout) Modifier else Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun TricolorRibbon(modifier: Modifier = Modifier) {
    // Definitively removed as requested by the user to clear Republic of Yemen flag colors
    androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(0.dp))
}

@Composable
fun BiometricGoldChip(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        
        // Gold Base
        drawRoundRect(
            color = Color(0xFFE5C158),
            size = size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
        )
        
        // Chip copper contact lines
        val stroke = Stroke(width = 1.5f)
        
        // Internal pins division lines
        drawLine(
            color = Color(0xFF9E7E1D),
            start = Offset(width * 0.35f, 0f),
            end = Offset(width * 0.35f, height),
            strokeWidth = stroke.width
        )
        drawLine(
            color = Color(0xFF9E7E1D),
            start = Offset(width * 0.65f, 0f),
            end = Offset(width * 0.65f, height),
            strokeWidth = stroke.width
        )
        drawLine(
            color = Color(0xFF9E7E1D),
            start = Offset(0f, height * 0.5f),
            end = Offset(width, height * 0.5f),
            strokeWidth = stroke.width
        )
        
        // Core small center pad drawing
        drawRoundRect(
            color = Color(0xFFB59332),
            topLeft = Offset(width * 0.35f, height * 0.25f),
            size = androidx.compose.ui.geometry.Size(width * 0.3f, height * 0.5f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f),
            style = Stroke(width = 1f)
        )
    }
}

@Composable
fun SecurityGuillocheWatermark(
    tiltX: Float = 0f,
    tiltY: Float = 0f,
    modifier: Modifier = Modifier, 
    isLightTheme: Boolean = false
) {
    Canvas(
        modifier = modifier
            .graphicsLayer {
                translationX = tiltX * 0.5f * density
                translationY = tiltY * 0.5f * density
            }
    ) {
        val width = size.width
        val height = size.height

        // Draw multiple fine thin lines showing high security passport vibes
        val paintStroke = Stroke(
            width = 1f,
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                floatArrayOf(15f, 15f), 0f
            )
        )
        
        val path1 = Path().apply {
            moveTo(0f, height * 0.8f)
            cubicTo(width * 0.25f, height * 0.3f, width * 0.75f, height * 0.9f, width, height * 0.4f)
        }
        val path2 = Path().apply {
            moveTo(0f, height * 0.4f)
            cubicTo(width * 0.3f, height * 0.9f, width * 0.6f, height * 0.1f, width, height * 0.7f)
        }
        val path3 = Path().apply {
            moveTo(width * 0.1f, 0f)
            cubicTo(width * 0.4f, height * 0.5f, width * 0.5f, height * 0.8f, width * 0.9f, height)
        }

        val lineColor1 = if (isLightTheme) Color(0x1F1E3A8A) else Color(0x15FFFFFF)
        val lineColor2 = if (isLightTheme) Color(0x131E3A8A) else Color(0x10FFFFFF)
        val lineColor3 = if (isLightTheme) Color(0x1AA27E1C) else Color(0x10D4AF37) // gold line

        drawPath(path = path1, color = lineColor1, style = paintStroke)
        drawPath(path = path2, color = lineColor2, style = paintStroke)
        drawPath(path = path3, color = lineColor3, style = paintStroke)

        // Draw semi transparent circle representing state seal
        val sealColor = if (isLightTheme) Color(0x0B1E3A8A) else Color(0x0AFFFFFF)
        drawCircle(
            color = sealColor,
            radius = width * 0.22f,
            center = Offset(width * 0.75f, height * 0.5f),
            style = Stroke(width = 2f)
        )
    }
}

@Composable
fun PresetAvatarRenderer(presetIndex: Int, gender: String, modifier: Modifier = Modifier) {
    // Highly visual dynamic fallback vectors that represent various yemeni styles
    val primaryBgColor = when (presetIndex) {
        0 -> Color(0xFFBBDEFB) // Blue
        1 -> Color(0xFFFFE082) // Gold/Sand
        2 -> Color(0xFFC8E6C9) // Green
        3 -> Color(0xFFD1C4E9) // Purple
        4 -> Color(0xFFF1F1F1) // Neutral Tech
        else -> Color(0xFFFFCCBC) // Warm Orange
    }

    Box(
        modifier = modifier
            .background(primaryBgColor),
        contentAlignment = Alignment.BottomCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Common Background glow
            drawCircle(
                color = Color.White.copy(alpha = 0.25f),
                radius = width * 0.45f,
                center = Offset(width * 0.5f, height * 0.5f)
            )

            // Draw Head representation
            drawCircle(
                color = Color(0xFFE0AC9D), // Skin tone
                radius = width * 0.22f,
                center = Offset(width * 0.5f, height * 0.4f)
            )

            // Draw Yemeni Turbans (Muzarah/Shmagh) for gents, or hijab wraps for ladies
            if (gender == "ذكر") {
                // Draw a beautiful yemeni turban wrap
                val turbanPath = Path().apply {
                    moveTo(width * 0.25f, height * 0.35f)
                    quadraticTo(width * 0.5f, height * 0.15f, width * 0.75f, height * 0.35f)
                    quadraticTo(width * 0.8f, height * 0.25f, width * 0.5f, height * 0.18f)
                    quadraticTo(width * 0.2f, height * 0.25f, width * 0.25f, height * 0.35f)
                }
                
                // Color of turban: alternate white/red/gold pattern based on preset
                val turbanColor = if (presetIndex == 1) Color(0xFFCE1126) else Color(0xFFEEEEEE)
                drawPath(path = turbanPath, color = turbanColor)

                // Draw traditional collar/scarf (Shal) around neck
                val shoulderPath = Path().apply {
                    moveTo(width * 0.1f, height)
                    quadraticTo(width * 0.2f, height * 0.65f, width * 0.35f, height * 0.62f)
                    lineTo(width * 0.5f, height * 0.72f) // neck bottom
                    lineTo(width * 0.65f, height * 0.62f)
                    quadraticTo(width * 0.8f, height * 0.65f, width * 0.9f, height)
                    close()
                }
                drawPath(path = shoulderPath, color = Color(0xFF0F3E36)) // traditional green robe/garment
                
                // Draw traditional scarf borders
                val scarfPath = Path().apply {
                    moveTo(width * 0.15f, height)
                    lineTo(width * 0.35f, height * 0.65f)
                    lineTo(width * 0.42f, height * 0.7f)
                    lineTo(width * 0.32f, height)
                    close()
                }
                drawPath(path = scarfPath, color = Color(0xFF8D6E63)) // brown pattern border
            } else {
                // Females - Biometric Hijab/Scarf representation
                val hijabPath = Path().apply {
                    moveTo(width * 0.22f, height * 0.42f)
                    quadraticTo(width * 0.2f, height * 0.18f, width * 0.5f, height * 0.15f)
                    quadraticTo(width * 0.8f, height * 0.18f, width * 0.78f, height * 0.42f)
                    quadraticTo(width * 0.85f, height * 0.68f, width * 0.82f, height * 0.82f)
                    quadraticTo(width * 0.7f, height, width * 0.5f, height)
                    quadraticTo(width * 0.3f, height, width * 0.18f, height * 0.82f)
                    quadraticTo(width * 0.15f, height * 0.68f, width * 0.22f, height * 0.42f)
                    close()
                }
                
                val scarfColor = when (presetIndex) {
                    3 -> Color(0xFF3F51B5) // Navy Blue Indigo
                    4 -> Color(0xFF212121) // Elegant Black/Charcoal classic Abaya scarf
                    else -> Color(0xFF455A64) // Dark grey
                }
                drawPath(path = hijabPath, color = scarfColor)

                // Face inner cutout to show face with hijab
                drawCircle(
                    color = Color(0xFFE0AC9D),
                    radius = width * 0.18f,
                    center = Offset(width * 0.5f, height * 0.45f)
                )
            }
        }
    }
}

@Composable
fun SimulatedBarcode(text: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Fill background
        drawRect(color = Color.White)

        // Seed generator based on characters of text
        val sequence = text.map { it.code % 5 + 1 }
        var currentX = 2f

        while (currentX < width - 4f) {
            sequence.forEach { step ->
                val barWidth = step.toFloat() * 1.2f
                if (currentX + barWidth < width - 4f) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(currentX, 2f),
                        size = androidx.compose.ui.geometry.Size(barWidth, height - 4f)
                    )
                }
                currentX += barWidth + (step % 3 + 1).toFloat() // space
            }
        }
    }
}

private fun isValidNationalNumber(num: String): Boolean {
    val cleanNum = num.replace(" ", "").trim()
    return cleanNum.length == 11 && cleanNum.all { it.isDigit() }
}

private fun formatNationalNumber(num: String): String {
    val cleanNum = num.replace(" ", "").trim()
    // Simple verification: must be exactly 11 digits
    if (cleanNum.length != 11 || !cleanNum.all { it.isDigit() }) {
        return num // Return raw if it fails digital standard verification
    }
    // format as XXX XXXX XXXX (Yemeni national number digital standard layout)
    return "${cleanNum.substring(0, 3)} ${cleanNum.substring(3, 7)} ${cleanNum.substring(7, 11)}"
}

@Composable
fun CardSignatureView(
    signatureData: String?,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF03221C) // elegant signature ink theme
) {
    if (signatureData.isNullOrBlank()) {
        Box(
            modifier = modifier.background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "التوقيع\nSIGN",
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 5.sp,
                lineHeight = 6.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
        }
    } else {
        BoxWithConstraints(
            modifier = modifier
                .background(Color(0xFFFAFCFA), RoundedCornerShape(4.dp))
                .padding(2.dp)
        ) {
            val width = constraints.maxWidth.toFloat()
            val height = constraints.maxHeight.toFloat()

            val paths: List<List<Offset>> = remember(signatureData, width, height) {
                CardCryptoUtils.deserializeSignature(signatureData ?: "", width, height)
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                paths.forEach { stroke: List<Offset> ->
                    if (stroke.size > 1) {
                        val path = Path()
                        path.moveTo(stroke[0].x, stroke[0].y)
                        for (i in 1 until stroke.size) {
                            path.lineTo(stroke[i].x, stroke[i].y)
                        }
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(
                                width = 1.2f.dp.toPx(),
                                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                join = androidx.compose.ui.graphics.StrokeJoin.Round
                            )
                        )
                    } else if (stroke.size == 1) {
                        drawCircle(
                            color = lineColor,
                            radius = 1f.dp.toPx(),
                            center = stroke[0]
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SimulatedPdf417Barcode(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Draw solid background
        drawRect(color = Color.White)

        // Draw outer border outline
        drawRect(
            color = Color(0xFF9CA3AF),
            style = Stroke(width = 1f.dp.toPx())
        )

        // Start vertical solid bar
        drawRect(
            color = Color.Black,
            topLeft = Offset(2f, 2f),
            size = androidx.compose.ui.geometry.Size(4f.dp.toPx(), height - 4f)
        )

        // End vertical solid bar
        drawRect(
            color = Color.Black,
            topLeft = Offset(width - 4f.dp.toPx() - 2f, 2f),
            size = androidx.compose.ui.geometry.Size(4f.dp.toPx(), height - 4f)
        )

        val columnsCount = 7
        val leftOffset = 8f.dp.toPx()
        val rightOffset = width - 8f.dp.toPx()
        val availableWidth = rightOffset - leftOffset
        val colWidth = availableWidth / columnsCount

        for (col in 0 until columnsCount) {
            val startX = leftOffset + (col * colWidth)
            val endX = startX + colWidth

            // Separation line
            if (col > 0) {
                drawLine(
                    color = Color.Black,
                    start = Offset(startX, 2f),
                    end = Offset(startX, height - 2f),
                    strokeWidth = 1.5f
                )
            }

            var currentY = 2f
            val stepHeight = 2f.dp.toPx()

            while (currentY < height - 2f) {
                val barWidth1 = colWidth * 0.25f
                val barWidth2 = colWidth * 0.15f
                val barWidth3 = colWidth * 0.20f

                val rowSeed = (currentY.toInt() * 11 + col * 17) % 7
                if (rowSeed % 2 == 0) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(startX + 1f.dp.toPx(), currentY),
                        size = androidx.compose.ui.geometry.Size(barWidth1, stepHeight)
                    )
                }
                if (rowSeed % 3 == 0) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(startX + barWidth1 + 2f.dp.toPx(), currentY),
                        size = androidx.compose.ui.geometry.Size(barWidth2, stepHeight)
                    )
                }
                if (rowSeed % 5 == 0) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(endX - barWidth3 - 1f.dp.toPx(), currentY),
                        size = androidx.compose.ui.geometry.Size(barWidth3, stepHeight)
                    )
                }

                currentY += stepHeight
            }
        }
    }
}

@Composable
fun RepeatingWatermark(
    tiltX: Float = 0f,
    tiltY: Float = 0f,
    modifier: Modifier = Modifier, 
    text: String = "VERIFIED • تحقق رقمي"
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { 
                alpha = 0.08f 
                translationX = tiltX * 0.6f * density
                translationY = tiltY * 0.6f * density
            }
    ) {
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#4CAF50")
            textSize = 28f
            isAntiAlias = true
            style = android.graphics.Paint.Style.FILL
            alpha = 35 // very faint
        }
        
        // Draw diagonal repeating texts
        val stepX = 220f
        val stepY = 140f
        val width = size.width
        val height = size.height
        
        for (x in -100..width.toInt() + 100 step stepX.toInt()) {
            for (y in -100..height.toInt() + 100 step stepY.toInt()) {
                drawContext.canvas.nativeCanvas.save()
                drawContext.canvas.nativeCanvas.rotate(-25f, x.toFloat(), y.toFloat())
                drawContext.canvas.nativeCanvas.drawText(text, x.toFloat(), y.toFloat(), paint)
                drawContext.canvas.nativeCanvas.restore()
            }
        }
    }
}

@Composable
fun AnimatedVerificationStamp(
    modifier: Modifier = Modifier,
    isEnglish: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "stamp_anim")
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.00f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .size(72.dp),
        contentAlignment = Alignment.Center
    ) {
        // Glowing Background Circle
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE8F5E9).copy(alpha = 0.9f), CircleShape)
                .border(2.dp, Color(0xFF2E7D32).copy(alpha = 0.8f), CircleShape)
        )
        
        // Rotating dotted outer ring
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = rotation }
        ) {
            drawCircle(
                color = Color(0xFF1B5E20),
                radius = size.minDimension / 2.3f,
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                )
            )
        }
        
        // Inner badge content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = null,
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = if (isEnglish) "SECURE" else "مُعْتَمَد",
                color = Color(0xFF1B5E20),
                fontSize = 7.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                lineHeight = 7.sp
            )
            Text(
                text = if (isEnglish) "VERIFIED" else "تحقق رقمي",
                color = Color(0xFF1B5E20),
                fontSize = 6.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                lineHeight = 6.sp
            )
        }
    }
}

data class WatermarkItem(
    val x: Float,
    val y: Float,
    val size: androidx.compose.ui.unit.Dp,
    val alpha: Float
)

@Composable
fun ScatteredEagleWatermarks(
    cardTheme: Int, 
    tiltX: Float = 0f,
    tiltY: Float = 0f,
    modifier: Modifier = Modifier
) {
    val watermarkPatterns = remember {
        listOf(
            // Densely and beautifully scattered across the whole background card
            WatermarkItem(0.10f, 0.22f, 32.dp, 0.016f),
            WatermarkItem(0.08f, 0.52f, 48.dp, 0.022f),
            WatermarkItem(0.14f, 0.82f, 36.dp, 0.018f),
            
            WatermarkItem(0.30f, 0.16f, 40.dp, 0.015f),
            WatermarkItem(0.26f, 0.68f, 26.dp, 0.024f),
            
            WatermarkItem(0.50f, 0.36f, 54.dp, 0.012f),
            WatermarkItem(0.48f, 0.78f, 38.dp, 0.020f),
            
            WatermarkItem(0.66f, 0.18f, 30.dp, 0.022f),
            WatermarkItem(0.70f, 0.58f, 44.dp, 0.018f),
            WatermarkItem(0.64f, 0.86f, 34.dp, 0.024f),
            
            WatermarkItem(0.86f, 0.26f, 46.dp, 0.020f),
            WatermarkItem(0.90f, 0.62f, 32.dp, 0.025f),
            WatermarkItem(0.84f, 0.84f, 40.dp, 0.016f)
        )
    }

    val baseAlphaFactor = when (cardTheme) {
        0 -> 1.0f  // Light theme needs subtle contrast
        4 -> 0.4f  // Theme 4 (high contrast yellow/black) - keep it extra faint
        else -> 0.7f // Darker themes (1, 2, 3), slightly boost the visibility
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val width = maxWidth
        val height = maxHeight
        
        watermarkPatterns.forEach { item ->
            val posX = width * item.x
            val posY = height * item.y
            val finalAlpha = item.alpha * baseAlphaFactor
            
            Image(
                painter = painterResource(id = R.drawable.img_yemeni_coat_of_arms),
                contentDescription = null,
                modifier = Modifier
                    .offset(x = posX - (item.size / 2), y = posY - (item.size / 2))
                    .size(item.size)
                    .graphicsLayer { 
                        alpha = finalAlpha
                        translationX = tiltX * 1.1f * density
                        translationY = tiltY * 1.1f * density
                    }
            )
        }
    }
}

