const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// 1. Update states
code = code.replace(
    /var disabilityType by remember \{ mutableStateOf\(localStorage.getItemNullable\("disabilityType", ""\) \?: ""\) \}/,
    'var disabilityType by remember { mutableStateOf(localStorage.getItem("disabilityType", "لا يوجد")) }\n    var disabilityExpanded by remember { mutableStateOf(false) }'
);
code = code.replace(
    /var religion by remember \{ mutableStateOf\(localStorage.getItem\("religion", "الإسلام"\)\) \}/,
    'var religion by remember { mutableStateOf(localStorage.getItem("religion", "مسلم")) }'
);

// Add missing setItem if needed
code = code.replace(
    'localStorage.setItem("religion", religion)',
    'localStorage.setItem("religion", religion)\n        localStorage.setItem("disabilityType", disabilityType)'
);

// 2. Remove religion and disabilityType from where they currently are
// disabilityType is in Row 6: Demographics
const row6Regex = /Row\(modifier = Modifier.fillMaxWidth\(\), horizontalArrangement = Arrangement.SpaceBetween\) \{\s*OutlinedTextField\(\s*value = disabilityType,\s*onValueChange = \{ disabilityType = it \},\s*label = \{ Text\(if \(isEnglish\) "Disability" else "الإعاقة"\) \},\s*modifier = Modifier.weight\(1f\).padding\(end = 2.dp\)\s*\)/;
if (row6Regex.test(code)) {
    code = code.replace(row6Regex, 'Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {');
} else {
    console.error("Could not find row 6 disabilityType");
}

// religion is in Row 7: Education and Profession
const row7Regex = /Box\(modifier = Modifier.weight\(1f\).padding\(end = 2.dp\)\) \{\s*CustomAddDropdownField\(\s*value = religion,\s*onValueChange = \{ religion = it \},\s*label = if \(isEnglish\) "Religion" else "الديانة",\s*options = listOf\("الإسلام", "أخرى"\),\s*expanded = religionExpanded,\s*onExpandedChange = \{ religionExpanded = it \},\s*isEnglish = isEnglish\s*\)\s*\}/;
if (row7Regex.test(code)) {
    code = code.replace(row7Regex, '');
} else {
    console.error("Could not find row 7 religion");
}

// 3. Add the new Row just before Address & Residence
const addressSectionRegex = /SectionTitle\(text = if \(isEnglish\) "Address & Residence" else "العنوان والإقامة:"\)/;

const newRowCode = `Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Box(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                                CustomAddDropdownField(
                                    value = religion,
                                    onValueChange = { religion = it },
                                    label = if (isEnglish) "Religion" else "الديانة",
                                    options = listOf("مسلم", "مسيحي", "أخرى"),
                                    expanded = religionExpanded,
                                    onExpandedChange = { religionExpanded = it },
                                    isEnglish = isEnglish
                                )
                            }
                            Box(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                                CustomAddDropdownField(
                                    value = disabilityType,
                                    onValueChange = { disabilityType = it },
                                    label = if (isEnglish) "Disability" else "الإعاقة",
                                    options = listOf("لا يوجد", "معاق"),
                                    expanded = disabilityExpanded,
                                    onExpandedChange = { disabilityExpanded = it },
                                    isEnglish = isEnglish
                                )
                            }
                        }
                        
                        `;

code = code.replace(addressSectionRegex, newRowCode + 'SectionTitle(text = if (isEnglish) "Address & Residence" else "العنوان والإقامة:")');

fs.writeFileSync(filePath, code, 'utf-8');
console.log('UI updated for Religion and Disability fields.');
