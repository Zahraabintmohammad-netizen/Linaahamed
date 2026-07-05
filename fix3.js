const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

code = code.replace(/prefs\.getString\(([^,]+),\s*(null|"")\)/g, "localStorage.getItemNullable($1, $2)");
code = code.replace(/prefs\.getString\(([^,]+),\s*([^)]+)\)\s*\?:\s*\2/g, "localStorage.getItem($1, $2)");
code = code.replace(/prefs\.getInt/g, "localStorage.getInt");
code = code.replace(/prefs\.getBoolean/g, "localStorage.getBoolean");
code = code.replace(/prefs\.edit\(\)\.clear\(\)\.apply\(\)/g, "localStorage.clear()");

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Fixed remaining prefs calls');
