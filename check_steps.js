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
    if (line.includes('1 -> {')) console.log('1 -> at line ' + (i+1) + ', depth: ' + depth);
    if (line.includes('2 -> {')) console.log('2 -> at line ' + (i+1) + ', depth: ' + depth);
    if (line.includes('3 -> {')) console.log('3 -> at line ' + (i+1) + ', depth: ' + depth);
    if (line.includes('4 -> {')) console.log('4 -> at line ' + (i+1) + ', depth: ' + depth);
    if (line.includes('5 -> {')) console.log('5 -> at line ' + (i+1) + ', depth: ' + depth);
}
