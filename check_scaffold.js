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
    if (line.includes('Scaffold(')) console.log('Scaffold at line ' + (i+1) + ', depth: ' + depth);
    if (line.includes('Box(modifier = Modifier.padding(innerPadding)) {')) console.log('Box at line ' + (i+1) + ', depth: ' + depth);
    if (line.includes('Column(modifier = Modifier')) console.log('Column at line ' + (i+1) + ', depth: ' + depth);
}
