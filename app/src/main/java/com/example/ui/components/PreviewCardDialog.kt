package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.YemeniCard

@Composable
fun PreviewCardDialog(
    card: YemeniCard,
    isEnglish: Boolean = false,
    cardTheme: Int = 0,
    isVerified: Boolean = false,
    onDismiss: () -> Unit
) {
    var isFlipped by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEnglish) "Card Preview" else "معاينة البطاقة",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                YemeniIdCardLayout(
                    card = card,
                    isFlipped = isFlipped,
                    onCardClick = { isFlipped = !isFlipped },
                    modifier = Modifier.fillMaxWidth(),
                    isEnglish = isEnglish,
                    cardTheme = cardTheme,
                    isVerified = isVerified
                )

                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = if (isEnglish) "Tap the card to flip" else "انقر على البطاقة للقلب",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
