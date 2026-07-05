const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// 1. Add Toast import
if (!code.includes('import android.widget.Toast')) {
    code = code.replace('import androidx.compose.runtime.*', 'import androidx.compose.runtime.*\nimport android.widget.Toast');
}

// 2. Replace Step 1 Next button
code = code.replace(
    /onClick = \{ currentStep = 2 \}/g,
    `onClick = { 
                                    if (nationalNumber.isNotBlank() && fullName.isNotBlank() && motherName.isNotBlank() && phoneNumber.isNotBlank()) {
                                        currentStep = 2 
                                    } else {
                                        Toast.makeText(context, if (isEnglish) "Please fill all required fields" else "الرجاء تعبئة جميع الحقول الإلزامية", Toast.LENGTH_SHORT).show()
                                    }
                                }`
);

// 3. Replace Step 2 Next button (no strict validation required here, or we can check image path if needed but there's a default avatar index)
code = code.replace(
    /onClick = \{ currentStep = 3 \}/g,
    `onClick = { currentStep = 3 }`
);

// 4. Replace Step 3 Next button
code = code.replace(
    /onClick = \{ currentStep = 4 \}/g,
    `onClick = { 
                                    if (fpRightThumb.isNotBlank() && fpRightIndex.isNotBlank() && fpLeftThumb.isNotBlank() && fpLeftIndex.isNotBlank()) {
                                        currentStep = 4 
                                    } else {
                                        Toast.makeText(context, if (isEnglish) "Please capture all fingerprints" else "الرجاء التقاط جميع البصمات", Toast.LENGTH_SHORT).show()
                                    }
                                }`
);

// 5. Replace Step 4 Next button
code = code.replace(
    /onClick = \{ currentStep = 5 \}/g,
    `onClick = { 
                                    if (witness1Name.isNotBlank() && witness1Id.isNotBlank() && witness2Name.isNotBlank() && witness2Id.isNotBlank()) {
                                        currentStep = 5 
                                    } else {
                                        Toast.makeText(context, if (isEnglish) "Please fill witness details" else "الرجاء تعبئة بيانات الشهود", Toast.LENGTH_SHORT).show()
                                    }
                                }`
);

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Added validation');
