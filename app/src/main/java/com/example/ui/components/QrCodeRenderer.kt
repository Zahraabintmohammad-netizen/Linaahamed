package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

@Composable
fun QrCodeRenderer(
    content: String,
    modifier: Modifier = Modifier,
    qrColor: Color = Color.Black,
    backgroundColor: Color = Color.White,
    drawRounded: Boolean = true,
    logoType: String? = null // "verified", "shield", "lock", null
) {
    Canvas(modifier = modifier) {
        val sizePx = size.width.coerceAtLeast(100f).toInt()
        try {
            // Configure high error correction (H) so central overlay won't break scanning
            val hints = java.util.HashMap<EncodeHintType, Any>().apply {
                put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H)
                put(EncodeHintType.MARGIN, 1)
            }
            
            // Generate standard high-integrity QR matrix
            val bitMatrix: BitMatrix = MultiFormatWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                sizePx,
                sizePx,
                hints
            )
            
            val matrixWidth = bitMatrix.width
            val matrixHeight = bitMatrix.height
            val cellWidth = size.width / matrixWidth
            val cellHeight = size.height / matrixHeight

            // Paint canvas background
            drawRect(color = backgroundColor)

            // Define central safe-zone dimensions for the logo if enabled
            val hasLogo = !logoType.isNullOrBlank()
            val centerColStart = if (hasLogo) (matrixWidth * 0.40).toInt() else -1
            val centerColEnd = if (hasLogo) (matrixWidth * 0.60).toInt() else -1
            val centerRowStart = if (hasLogo) (matrixHeight * 0.40).toInt() else -1
            val centerRowEnd = if (hasLogo) (matrixHeight * 0.60).toInt() else -1

            // Render bits
            for (y in 0 until matrixHeight) {
                for (x in 0 until matrixWidth) {
                    // If center logo is enabled, do not draw the QR modules in the center 20% area
                    if (hasLogo && x in centerColStart..centerColEnd && y in centerRowStart..centerRowEnd) {
                        continue
                    }

                    if (bitMatrix.get(x, y)) {
                        if (drawRounded) {
                            // Rounded aesthetic representation
                            drawRoundRect(
                                color = qrColor,
                                topLeft = Offset(x * cellWidth, y * cellHeight),
                                size = Size(cellWidth + 0.3f, cellHeight + 0.3f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(cellWidth * 0.35f)
                            )
                        } else {
                            // Classic crisp flat rects
                            drawRect(
                                color = qrColor,
                                topLeft = Offset(x * cellWidth, y * cellHeight),
                                size = Size(cellWidth + 0.5f, cellHeight + 0.5f)
                            )
                        }
                    }
                }
            }

            // If logo is enabled, render the official vector emblem in the center
            if (hasLogo) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val logoRadius = size.width * 0.11f // circular banner size

                // Draw solid white backdrop cushion to mask any slightly overlapping background bits
                drawCircle(
                    color = Color.White,
                    radius = logoRadius + 2.dp.toPx(),
                    center = center
                )

                when (logoType) {
                    "verified" -> {
                        // Official Yemeni verified green checkmark badge
                        val logoColor = Color(0xFF16A34A)
                        drawCircle(
                            color = logoColor,
                            radius = logoRadius,
                            center = center
                        )
                        // Outer accent outline
                        drawCircle(
                            color = Color.White,
                            radius = logoRadius,
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        // Drawn check icon
                        val checkPath = Path().apply {
                            moveTo(center.x - logoRadius * 0.45f, center.y - logoRadius * 0.05f)
                            lineTo(center.x - logoRadius * 0.1f, center.y + logoRadius * 0.3f)
                            lineTo(center.x + logoRadius * 0.45f, center.y - logoRadius * 0.35f)
                        }
                        drawPath(
                            path = checkPath,
                            color = Color.White,
                            style = Stroke(
                                width = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                    "shield" -> {
                        // Official security protection shield overlay (Teal blue / Gold)
                        val logoColor = Color(0xFF115E59) // Teal Secure
                        val borderGold = Color(0xFFD97706) // Sand Gold
                        
                        // Circle backdrop base
                        drawCircle(
                            color = logoColor,
                            radius = logoRadius,
                            center = center
                        )
                        drawCircle(
                            color = borderGold,
                            radius = logoRadius,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Path for absolute vector shield symbol
                        val sw = logoRadius * 0.5f
                        val sh = logoRadius * 0.6f
                        val shieldPath = Path().apply {
                            moveTo(center.x, center.y - sh * 0.5f)
                            lineTo(center.x + sw * 0.5f, center.y - sh * 0.3f)
                            lineTo(center.x + sw * 0.5f, center.y + sh * 0.1f)
                            quadraticTo(
                                center.x + sw * 0.5f, center.y + sh * 0.5f,
                                center.x, center.y + sh * 0.7f
                            )
                            quadraticTo(
                                center.x - sw * 0.5f, center.y + sh * 0.5f,
                                center.x - sw * 0.5f, center.y + sh * 0.1f
                            )
                            lineTo(center.x - sw * 0.5f, center.y - sh * 0.3f)
                            close()
                        }
                        drawPath(
                            path = shieldPath,
                            color = borderGold,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                    "lock" -> {
                        // Encrypted Lock symbol (representing cryptography)
                        val logoColor = Color(0xFF1E293B) // Dark greyish slate
                        drawCircle(
                            color = logoColor,
                            radius = logoRadius,
                            center = center
                        )
                        
                        // Draw lock body and shackle
                        val lockW = logoRadius * 0.7f
                        val lockH = logoRadius * 0.5f
                        val topY = center.y + lockH * 0.1f
                        
                        // Shackle
                        val shPath = Path().apply {
                            moveTo(center.x - lockW * 0.25f, topY)
                            cubicTo(
                                center.x - lockW * 0.25f, center.y - logoRadius * 0.4f,
                                center.x + lockW * 0.25f, center.y - logoRadius * 0.4f,
                                center.x + lockW * 0.25f, topY
                            )
                        }
                        drawPath(
                            path = shPath,
                            color = Color.White,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        
                        // Body
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(center.x - lockW * 0.4f, topY),
                            size = Size(lockW * 0.8f, lockH * 0.8f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
                        )
                        
                        // Lock core hole
                        drawCircle(
                            color = logoColor,
                            radius = 2.dp.toPx(),
                            center = Offset(center.x, topY + lockH * 0.4f)
                        )
                    }
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
            // Error fallback: display high-contrast fallback
            drawRect(color = Color.LightGray)
            drawLine(
                color = Color.Red,
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
                strokeWidth = 3f
            )
        }
    }
}
