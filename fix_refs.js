const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// Fix horizontalScroll
code = code.replace(
    'horizontalScroll(androidx.compose.foundation.rememberScrollState())',
    'horizontalScroll(androidx.compose.foundation.rememberScrollState())'
);
if (!code.includes('import androidx.compose.foundation.horizontalScroll')) {
    code = code.replace(
        'import androidx.compose.foundation.layout.*',
        'import androidx.compose.foundation.layout.*\nimport androidx.compose.foundation.horizontalScroll'
    );
}

// Fix YemeniRed
code = code.replace(
    'containerColor = YemeniRed',
    'containerColor = androidx.compose.ui.graphics.Color.Red'
);

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Fixed unresolved references');
