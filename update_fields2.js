const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// We will find all occurrences of OutlinedTextField(
// Then find the matching closing parenthesis.
// Then we analyze the block:
// If it doesn't contain 'colors = ', we insert colors.
// If it doesn't contain 'textStyle = ', we insert textStyle.

let outCode = '';
let index = 0;

while (true) {
    let nextIndex = code.indexOf('OutlinedTextField(', index);
    if (nextIndex === -1) {
        outCode += code.substring(index);
        break;
    }

    outCode += code.substring(index, nextIndex + 18); // include "OutlinedTextField("
    index = nextIndex + 18;

    // find matching closing parenthesis
    let parenCount = 1;
    let endIndex = index;
    while (parenCount > 0 && endIndex < code.length) {
        if (code[endIndex] === '(') parenCount++;
        else if (code[endIndex] === ')') parenCount--;
        endIndex++;
    }

    let block = code.substring(index, endIndex - 1);
    
    let injected = '';
    if (!block.includes('colors =')) {
        injected += '\ncolors = OutlinedTextFieldDefaults.colors(focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9), unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF1F8E9), focusedBorderColor = YemeniTealSecure),\n';
    }
    if (!block.includes('textStyle =')) {
        injected += 'textStyle = LocalTextStyle.current.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Content, textAlign = if (isEnglish) androidx.compose.ui.text.style.TextAlign.Left else androidx.compose.ui.text.style.TextAlign.Right),\n';
    }

    outCode += injected + block + ')';
    index = endIndex;
}

fs.writeFileSync(filePath, outCode, 'utf-8');
console.log('Fixed text fields colors and textStyles.');
