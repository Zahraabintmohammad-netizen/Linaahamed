const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// Fix double @Composable and missing @Composable
code = code.replace('@Composable\n\n@Composable\nfun NationalIdDisplay', '@Composable\nfun NationalIdDisplay');
code = code.replace('\nfun SectionTitle(text: String)', '\n@Composable\nfun SectionTitle(text: String)');

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Fixed composables');
