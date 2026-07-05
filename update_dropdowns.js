const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

const stateVariablesToInsert = `
    var birthCountryExpanded by remember { mutableStateOf(false) }
    var birthGovernorateExpanded by remember { mutableStateOf(false) }
    var birthDistrictExpanded by remember { mutableStateOf(false) }
    var birthUzlahExpanded by remember { mutableStateOf(false) }
    var addressCountryExpanded by remember { mutableStateOf(false) }
    var addressGovernorateExpanded by remember { mutableStateOf(false) }
    var addressDistrictExpanded by remember { mutableStateOf(false) }
    var addressUzlahExpanded by remember { mutableStateOf(false) }
    
    val birthGovOptions = com.example.data.LocationData.governorates
    val birthDistOptions = com.example.data.LocationData.districtsMap[birthGovernorate] ?: listOf()
    val birthUzlahOptions = com.example.data.LocationData.uzlahsMap[birthDistrict] ?: com.example.data.LocationData.neighborhoodsMap[birthDistrict] ?: listOf()
    
    val addressGovOptions = com.example.data.LocationData.governorates
    val addressDistOptions = com.example.data.LocationData.districtsMap[addressGovernorate] ?: listOf()
    val addressUzlahOptions = com.example.data.LocationData.uzlahsMap[addressDistrict] ?: com.example.data.LocationData.neighborhoodsMap[addressDistrict] ?: listOf()
`;

// Insert after "var activeFpScannerProgress by remember { mutableStateOf(0f) }"
code = code.replace(
    'var activeFpScannerProgress by remember { mutableStateOf(0f) }',
    'var activeFpScannerProgress by remember { mutableStateOf(0f) }\n' + stateVariablesToInsert
);

// We need to replace the OutlinedTextField for birthCountry, birthGovernorate, birthDistrict, birthUzlah
const birthCountryRegex = /OutlinedTextField\([\s\S]*?value = birthCountry[\s\S]*?\)/;
const newBirthCountry = `CustomAddDropdownField(
                                    value = birthCountry,
                                    onValueChange = { birthCountry = it },
                                    label = if (isEnglish) "Country" else "الدولة",
                                    options = com.example.data.LocationData.countries,
                                    expanded = birthCountryExpanded,
                                    onExpandedChange = { birthCountryExpanded = it },
                                    modifier = Modifier.weight(1f).padding(end = 2.dp),
                                    isEnglish = isEnglish
                                )`;
code = code.replace(birthCountryRegex, newBirthCountry);

const birthGovRegex = /OutlinedTextField\([\s\S]*?value = birthGovernorate[\s\S]*?\)/;
const newBirthGov = `CustomAddDropdownField(
                                    value = birthGovernorate,
                                    onValueChange = { birthGovernorate = it },
                                    label = if (isEnglish) "Governorate" else "المحافظة",
                                    options = birthGovOptions,
                                    expanded = birthGovernorateExpanded,
                                    onExpandedChange = { birthGovernorateExpanded = it },
                                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                                    isEnglish = isEnglish
                                )`;
code = code.replace(birthGovRegex, newBirthGov);

const birthDistRegex = /OutlinedTextField\([\s\S]*?value = birthDistrict[\s\S]*?\)/;
const newBirthDist = `CustomAddDropdownField(
                                    value = birthDistrict,
                                    onValueChange = { birthDistrict = it },
                                    label = if (isEnglish) "District" else "المديرية",
                                    options = birthDistOptions,
                                    expanded = birthDistrictExpanded,
                                    onExpandedChange = { birthDistrictExpanded = it },
                                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                                    isEnglish = isEnglish
                                )`;
code = code.replace(birthDistRegex, newBirthDist);

const birthUzlahRegex = /OutlinedTextField\([\s\S]*?value = birthUzlah[\s\S]*?\)/;
const newBirthUzlah = `CustomAddDropdownField(
                                    value = birthUzlah,
                                    onValueChange = { birthUzlah = it },
                                    label = if (isEnglish) "Uzlah/Village" else "العزلة/القرية",
                                    options = birthUzlahOptions,
                                    expanded = birthUzlahExpanded,
                                    onExpandedChange = { birthUzlahExpanded = it },
                                    modifier = Modifier.weight(1f).padding(start = 2.dp),
                                    isEnglish = isEnglish
                                )`;
code = code.replace(birthUzlahRegex, newBirthUzlah);

// And similarly for addressCountry, addressGovernorate, addressDistrict, addressUzlah
const addressCountryRegex = /OutlinedTextField\([\s\S]*?value = addressCountry[\s\S]*?\)/;
const newAddressCountry = `CustomAddDropdownField(
                                value = addressCountry,
                                onValueChange = { addressCountry = it },
                                label = if (isEnglish) "Country" else "الدولة",
                                options = com.example.data.LocationData.countries,
                                expanded = addressCountryExpanded,
                                onExpandedChange = { addressCountryExpanded = it },
                                modifier = Modifier.weight(1f).padding(end = 2.dp),
                                isEnglish = isEnglish
                            )`;
code = code.replace(addressCountryRegex, newAddressCountry);

const addressGovRegex = /OutlinedTextField\([\s\S]*?value = addressGovernorate[\s\S]*?\)/;
const newAddressGov = `CustomAddDropdownField(
                                value = addressGovernorate,
                                onValueChange = { addressGovernorate = it },
                                label = if (isEnglish) "Governorate" else "المحافظة",
                                options = addressGovOptions,
                                expanded = addressGovernorateExpanded,
                                onExpandedChange = { addressGovernorateExpanded = it },
                                modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                                isEnglish = isEnglish
                            )`;
code = code.replace(addressGovRegex, newAddressGov);

const addressDistRegex = /OutlinedTextField\([\s\S]*?value = addressDistrict[\s\S]*?\)/;
const newAddressDist = `CustomAddDropdownField(
                                value = addressDistrict,
                                onValueChange = { addressDistrict = it },
                                label = if (isEnglish) "District" else "المديرية",
                                options = addressDistOptions,
                                expanded = addressDistrictExpanded,
                                onExpandedChange = { addressDistrictExpanded = it },
                                modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                                isEnglish = isEnglish
                            )`;
code = code.replace(addressDistRegex, newAddressDist);

const addressUzlahRegex = /OutlinedTextField\([\s\S]*?value = addressUzlah[\s\S]*?\)/;
const newAddressUzlah = `CustomAddDropdownField(
                                value = addressUzlah,
                                onValueChange = { addressUzlah = it },
                                label = if (isEnglish) "Uzlah" else "العزلة/الحي",
                                options = addressUzlahOptions,
                                expanded = addressUzlahExpanded,
                                onExpandedChange = { addressUzlahExpanded = it },
                                modifier = Modifier.weight(1f).padding(start = 2.dp),
                                isEnglish = isEnglish
                            )`;
code = code.replace(addressUzlahRegex, newAddressUzlah);

// Replace textDirection = TextDirection.Content in CustomAddDropdownField
code = code.replace(/textDirection = if \(isEnglish\) TextDirection\.Ltr else TextDirection\.Rtl,/g, 'textDirection = androidx.compose.ui.text.style.TextDirection.Content,');
code = code.replace(/textDirection = if \(forceLtr\) TextDirection\.Ltr else \(if \(isEnglish\) TextDirection\.Ltr else TextDirection\.Rtl\),/g, 'textDirection = androidx.compose.ui.text.style.TextDirection.Content,');

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Fixed dropdowns and text direction.');
