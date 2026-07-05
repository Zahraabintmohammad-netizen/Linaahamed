const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
const code = fs.readFileSync(filePath, 'utf-8');

const lines = code.split('\n');
let depth = 0;
for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    for (let j = 0; j < line.length; j++) {
        if (line[j] === '{') depth++;
        else if (line[j] === '}') depth--;
    }
    if (i >= 430 && i <= 580) {
        if (line.includes('{')) console.log((i+1) + ': ' + line.trim() + ' -> depth: ' + depth);
    }
}
