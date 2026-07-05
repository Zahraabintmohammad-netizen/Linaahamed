package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.YemeniCard

@Composable
fun WitnessesDialog(
    card: YemeniCard,
    isEnglish: Boolean = false,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEnglish) "Witnesses Data" else "بيانات الشاهدين",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 12.dp))

                Text(
                    text = if (isEnglish) "First Witness" else "الشاهد الأول",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                WitnessDetailRow(icon = Icons.Default.Person, value = card.witness1Name.ifBlank { if (isEnglish) "N/A" else "غير متوفر" })
                WitnessDetailRow(icon = Icons.Default.Badge, value = card.witness1Id.ifBlank { if (isEnglish) "N/A" else "غير متوفر" })
                WitnessDetailRow(icon = Icons.Default.Phone, value = card.witness1Phone.ifBlank { if (isEnglish) "N/A" else "غير متوفر" })

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = if (isEnglish) "Second Witness" else "الشاهد الثاني",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                WitnessDetailRow(icon = Icons.Default.Person, value = card.witness2Name.ifBlank { if (isEnglish) "N/A" else "غير متوفر" })
                WitnessDetailRow(icon = Icons.Default.Badge, value = card.witness2Id.ifBlank { if (isEnglish) "N/A" else "غير متوفر" })
                WitnessDetailRow(icon = Icons.Default.Phone, value = card.witness2Phone.ifBlank { if (isEnglish) "N/A" else "غير متوفر" })
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isEnglish) "Close" else "إغلاق")
                }
            }
        }
    }
}

@Composable
fun WitnessDetailRow(icon: ImageVector, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
