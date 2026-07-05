const fs = require('fs');
const path = require('path');
const filePath = path.join(process.cwd(), 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt');
let code = fs.readFileSync(filePath, 'utf-8');

const regex = /prefs\.edit\(\)\.apply\s*\{([\s\S]*?)apply\(\)\s*\}/;
const match = code.match(regex);
if (match) {
    let block = match[1];
    block = block.replace(/putString\("([^"]+)",\s*([^)]+)\)/g, 'localStorage.setItem("$1", $2)');
    block = block.replace(/putInt\("([^"]+)",\s*([^)]+)\)/g, 'localStorage.setItem("$1", $2)');
    block = block.replace(/putBoolean\("([^"]+)",\s*([^)]+)\)/g, 'localStorage.setItem("$1", $2)');
    
    code = code.replace(regex, block.trim());
    fs.writeFileSync(filePath, code, 'utf-8');
    console.log('Fixed launched effect block');
} else {
    // maybe apply() is not there?
    const regex2 = /prefs\.edit\(\)\.apply\s*\{([\s\S]*?)\}/;
    const match2 = code.match(regex2);
    if (match2) {
        let block = match2[1];
        block = block.replace(/putString\("([^"]+)",\s*([^)]+)\)/g, 'localStorage.setItem("$1", $2)');
        block = block.replace(/putInt\("([^"]+)",\s*([^)]+)\)/g, 'localStorage.setItem("$1", $2)');
        block = block.replace(/putBoolean\("([^"]+)",\s*([^)]+)\)/g, 'localStorage.setItem("$1", $2)');
        
        code = code.replace(regex2, block.trim());
        fs.writeFileSync(filePath, code, 'utf-8');
        console.log('Fixed launched effect block (no nested apply)');
    } else {
        console.log('Could not find prefs block');
    }
}
