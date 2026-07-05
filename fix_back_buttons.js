const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// For "Back" buttons, we want simple assignment. Let's find OutlinedButton with the validation logic and revert it.
code = code.replace(/OutlinedButton\(onClick = \{\s*if \(nationalNumber\.isNotBlank\(\) && fullName\.isNotBlank\(\) && motherName\.isNotBlank\(\) && phoneNumber\.isNotBlank\(\)\) \{\s*currentStep = 2\s*\} else \{\s*Toast\.makeText\(context, if \(isEnglish\) "Please fill all required fields" else "الرجاء تعبئة جميع الحقول الإلزامية", Toast\.LENGTH_SHORT\)\.show\(\)\s*\}\s*\}\)/g, 'OutlinedButton(onClick = { currentStep = 2 })');

code = code.replace(/OutlinedButton\(onClick = \{\s*currentStep = 3\s*\}\)/g, 'OutlinedButton(onClick = { currentStep = 3 })'); // This one might be fine

code = code.replace(/OutlinedButton\(onClick = \{\s*if \(fpRightThumb\.isNotBlank\(\) && fpRightIndex\.isNotBlank\(\) && fpLeftThumb\.isNotBlank\(\) && fpLeftIndex\.isNotBlank\(\)\) \{\s*currentStep = 4\s*\} else \{\s*Toast\.makeText\(context, if \(isEnglish\) "Please capture all fingerprints" else "الرجاء التقاط جميع البصمات", Toast\.LENGTH_SHORT\)\.show\(\)\s*\}\s*\}\)/g, 'OutlinedButton(onClick = { currentStep = 4 })');

code = code.replace(/OutlinedButton\(onClick = \{\s*if \(witness1Name\.isNotBlank\(\) && witness1Id\.isNotBlank\(\) && witness2Name\.isNotBlank\(\) && witness2Id\.isNotBlank\(\)\) \{\s*currentStep = 5\s*\} else \{\s*Toast\.makeText\(context, if \(isEnglish\) "Please fill witness details" else "الرجاء تعبئة بيانات الشهود", Toast\.LENGTH_SHORT\)\.show\(\)\s*\}\s*\}\)/g, 'OutlinedButton(onClick = { currentStep = 5 })');

// Check for Step 1 back button which goes to step 1 - wait, no, currentStep = 1 is only for back. Let's restore if any.
code = code.replace(/OutlinedButton\(onClick = \{\s*if \([^)]+\) \{\s*currentStep = 1\s*\} else \{[^}]+\}\s*\}\)/g, 'OutlinedButton(onClick = { currentStep = 1 })');

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Fixed back buttons');
