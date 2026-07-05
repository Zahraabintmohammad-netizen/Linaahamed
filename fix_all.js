const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// 1. Add Dropdown states
const dropdownStates = `
    var genderExpanded by remember { mutableStateOf(false) }
    var bloodTypeExpanded by remember { mutableStateOf(false) }
    var maritalStatusExpanded by remember { mutableStateOf(false) }
    var nationalityExpanded by remember { mutableStateOf(false) }
    var motherNationalityExpanded by remember { mutableStateOf(false) }
    var educationalStatusExpanded by remember { mutableStateOf(false) }
`;
code = code.replace('var currentStep by remember { mutableIntStateOf(1) }', dropdownStates + '\n    var currentStep by remember { mutableIntStateOf(1) }');

// 2. Add JSON export imports
if (!code.includes('import android.content.Intent')) {
    code = code.replace('import android.widget.Toast', 'import android.widget.Toast\nimport android.content.Intent\nimport android.net.Uri\nimport kotlinx.serialization.json.Json\nimport kotlinx.serialization.encodeToString\nimport android.util.Log');
}

// 3. Make stepper clickable
code = code.replace(
    /Box\(\s*modifier = Modifier\s*\.size\(28\.dp\)/g, 
    'Box(\n                                modifier = Modifier\n                                    .size(28.dp)\n                                    .clickable { currentStep = i }'
);
// Also make the whole column clickable for stepper
code = code.replace(
    /Column\(\s*horizontalAlignment = Alignment\.CenterHorizontally,\s*modifier = Modifier\.weight\(1f\)\s*\)/g,
    'Column(\n                            horizontalAlignment = Alignment.CenterHorizontally,\n                            modifier = Modifier.weight(1f).clickable { currentStep = i }\n                        )'
);

// 4. Reduce spacing
code = code.replace(/Arrangement\.spacedBy\(16\.dp\)/g, 'Arrangement.spacedBy(8.dp)');
code = code.replace(/padding\(16\.dp\)/g, 'padding(8.dp)');

// 5. Add Reset Button and Export JSON button to step 5
// Existing code:
/*
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedButton(onClick = { currentStep = 4 }) { Text(if (isEnglish) "Back" else "رجوع") }
                            
                            Button(
                                onClick = {
*/
const previewButtonsReplacement = `
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedButton(onClick = { currentStep = 4 }) { Text(if (isEnglish) "Back" else "رجوع") }
                            
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val cardJson = Json.encodeToString(tempYemeniCard)
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TITLE, "yemeni_card_data.json")
                                            putExtra(Intent.EXTRA_TEXT, cardJson)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Export JSON"))
                                    } catch (e: Exception) {
                                        Log.e("JSON_EXPORT", "Error", e)
                                    }
                                }
                            ) { Text(if (isEnglish) "Export JSON" else "تصدير JSON") }

                            OutlinedButton(
                                onClick = {
                                    localStorage.clear()
                                    // Soft reset local states that matter to trigger UI reset
                                    currentStep = 1
                                    nationalNumber = ""
                                    fullName = ""
                                    motherName = ""
                                    // and re-init basic form state so it's fresh
                                    Toast.makeText(context, if (isEnglish) "Reset successful" else "تم إعادة التعيين", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = YemeniRedPrimary)
                            ) { Text(if (isEnglish) "Reset" else "إعادة تعيين") }
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
                            Button(
                                onClick = {
`;
code = code.replace(/Row\(modifier = Modifier\.fillMaxWidth\(\)\.padding\(top = 16\.dp\), horizontalArrangement = Arrangement\.SpaceBetween\) \{\s*OutlinedButton\(onClick = \{ currentStep = 4 \}\) \{ Text\(if \(isEnglish\) "Back" else "رجوع"\) \}\s*Button\(\s*onClick = \{/g, previewButtonsReplacement);


// Write out
fs.writeFileSync(filePath, code, 'utf-8');
console.log('Script completed');
