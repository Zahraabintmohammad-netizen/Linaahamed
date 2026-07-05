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
    if (line.includes('fun BiometricFingerprintButton')) {
        console.log('Depth at BiometricFingerprintButton:', depth);
    }
    if (i === lines.length - 1) {
        console.log('Depth at end:', depth);
    }
}
