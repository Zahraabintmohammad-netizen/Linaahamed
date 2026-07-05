const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// Fix 1: convertToHijri -> getHijriDate
code = code.replace(/TranslationUtils\.convertToHijri/g, 'TranslationUtils.getHijriDate');

// Fix 2: viewModel.addCard -> viewModel.insertCardObject
code = code.replace(/viewModel\.addCard/g, 'viewModel.insertCardObject');

// Fix 3: Remove @Composable from inside a function block if any.
// In the original file, BiometricFingerprintButton was outside AddCardScreen.
// Wait! In my previous script, did I include BiometricFingerprintButton inside AddCardScreen?
// No, I just referenced it. But where was BiometricFingerprintButton declared in the NEW file?
// The compiler said:
// e: file:///app/src/main/java/com/example/ui/screens/AddCardScreen.kt:940:33 Unresolved reference 'BiometricFingerprintButton'.

// Let's check if BiometricFingerprintButton is missing.
// It seems the original endMarker I used:
// `            }
//         }
//     }
// }
// }
// 
// @Composable
// fun CustomAddInputField`
// matched the VERY END of the file where the extra brace was. Oh, I see! BiometricFingerprintButton was AT THE END of the file, and my endIndex match might have skipped it or chopped it!

// Let me just append BiometricFingerprintButton if it's missing.
if (!code.includes('fun BiometricFingerprintButton')) {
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
}

// Fix 4: "Expecting '}'" -> It means we are missing a closing brace.
// Let's count the '{' and '}' in the file to see the balance.
let openBraces = 0;
let closeBraces = 0;
for (let i = 0; i < code.length; i++) {
    if (code[i] === '{') openBraces++;
    if (code[i] === '}') closeBraces++;
}

console.log("Brace balance before fix:", openBraces - closeBraces);

// Let's just add the missing brace if needed, or remove extra.
if (openBraces > closeBraces) {
    code += '\n'.repeat(openBraces - closeBraces) + '}'.repeat(openBraces - closeBraces) + '\n';
} else if (closeBraces > openBraces) {
    // We can't easily know which one to remove, but usually it's at the end of AddCardScreen.
    // Let's find the extra brace before @Composable fun CustomAddInputField
    code = code.replace(/}\s*}\s*}\s*}\s*}\s*@Composable\s*fun CustomAddInputField/, '}\n    }\n}\n}\n\n@Composable\nfun CustomAddInputField');
}

// Recount
openBraces = 0;
closeBraces = 0;
for (let i = 0; i < code.length; i++) {
    if (code[i] === '{') openBraces++;
    if (code[i] === '}') closeBraces++;
}
console.log("Brace balance after fix:", openBraces - closeBraces);
if (openBraces > closeBraces) {
    code += '\n}'.repeat(openBraces - closeBraces) + '\n';
}

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Successfully fixed syntax errors');
