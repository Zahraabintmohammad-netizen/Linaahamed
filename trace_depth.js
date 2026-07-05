const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
const code = fs.readFileSync(filePath, 'utf-8');

const lines = code.split('\n');
let depth = 0;
let lastDepth = 0;
for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    for (let j = 0; j < line.length; j++) {
        if (line[j] === '{') depth++;
        else if (line[j] === '}') depth--;
    }
    if (depth !== lastDepth) {
        if (depth === 0) console.log('Depth became 0 at line ' + (i+1));
        if (depth === 1 && lastDepth === 0) console.log('Depth became 1 at line ' + (i+1));
        lastDepth = depth;
    }
}
