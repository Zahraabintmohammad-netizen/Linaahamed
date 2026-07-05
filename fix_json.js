const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// Remove serialization imports
code = code.replace('import kotlinx.serialization.json.Json\nimport kotlinx.serialization.encodeToString\n', 'import org.json.JSONObject\n');

// Replace Json.encodeToString with simple JSONObject
const jsonLogic = `val cardJson = JSONObject().apply {
                                            put("nationalNumber", tempYemeniCard.nationalNumber)
                                            put("fullName", tempYemeniCard.fullName)
                                            put("motherName", tempYemeniCard.motherName)
                                            put("gender", tempYemeniCard.gender)
                                            put("bloodType", tempYemeniCard.bloodType)
                                            put("dateOfBirth", tempYemeniCard.dateOfBirth)
                                            put("placeOfBirth", tempYemeniCard.placeOfBirth)
                                        }.toString(4)`;
code = code.replace('val cardJson = Json.encodeToString(tempYemeniCard)', jsonLogic);

fs.writeFileSync(filePath, code, 'utf-8');
console.log('JSON fixed');
