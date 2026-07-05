const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// CustomAddDropdownField colors
code = code.replace(
    'focusedContainerColor = Color(0xFFF8FAFC),\n                    unfocusedContainerColor = Color.White',
    'focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9),\n                    unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF1F8E9)'
);

// CustomAddInputField colors
code = code.replace(
    'focusedContainerColor = Color(0xFFF8FAFC),\n                unfocusedContainerColor = Color.White',
    'focusedContainerColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9),\n                unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFFF1F8E9)'
);

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Fixed container colors.');
