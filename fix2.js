const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// Strip BiometricFingerprintButton and anything after it
const bioIndex = code.indexOf('@Composable\nfun BiometricFingerprintButton');
if (bioIndex !== -1) {
    code = code.substring(0, bioIndex);
}

// Balance braces for the remaining code (which should just be AddCardScreen and CustomAddInputField)
let open = 0, close = 0;
for(let i=0; i<code.length; i++) {
   if(code[i] === '{') open++;
   if(code[i] === '}') close++;
}

while (open > close) {
    code += '\n}';
    close++;
}
while (close > open) {
    // remove the last }
    const lastBrace = code.lastIndexOf('}');
    code = code.substring(0, lastBrace) + code.substring(lastBrace + 1);
    close--;
}

// Now append BiometricFingerprintButton
code += `

@Composable
fun BiometricFingerprintButton(
    label: String,
    isScanned: Boolean,
    onClick: () -> Unit,
    isEnglish: Boolean
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isScanned) Color(0xFFE8F5E9) else Color(0xFFECEFF1),
            contentColor = if (isScanned) Color(0xFF2E7D32) else Color(0xFF37474F)
        ),
        modifier = Modifier.fillMaxWidth().height(42.dp),
        contentPadding = PaddingValues(horizontal = 8.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (isScanned) Color(0xFF81C784) else Color(0xFFCFD8DC))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isScanned) Icons.Default.CheckCircle else Icons.Default.Fingerprint,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (isScanned) Color(0xFF2E7D32) else Color(0xFF37474F)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isScanned) "$label: ✓ جاهز" else "$label: مسح",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
`;

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Fixed brace nesting');
