const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
const code = fs.readFileSync(filePath, 'utf-8');

let depth = 0;
for (let i = 0; i < code.length; i++) {
    if (code[i] === '{') depth++;
    else if (code[i] === '}') depth--;
}
console.log('Final brace depth:', depth);
