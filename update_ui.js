const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// We will replace step 1, 2, 3, etc. with a Card containing gray background.
// First, let's create a SectionTitle composable
const sectionTitleFn = `
@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        fontWeight = FontWeight.Bold, 
        color = androidx.compose.ui.graphics.Color.White,
        fontSize = 15.sp,
        style = androidx.compose.ui.text.TextStyle(
            shadow = androidx.compose.ui.graphics.Shadow(
                color = androidx.compose.ui.graphics.Color.Black,
                blurRadius = 4f
            )
        ),
        modifier = Modifier.padding(vertical = 8.dp)
    )
}
`;

if (!code.includes('fun SectionTitle')) {
    code = code + '\n' + sectionTitleFn;
}

// Replace Text(text = "...", fontWeight = FontWeight.Bold, color = YemeniTealSecure, fontSize = 13.sp) 
// with SectionTitle(text = "...")
code = code.replace(/Text\(\s*text = (if\s*\(isEnglish\)\s*"[^"]+"\s*else\s*"[^"]+"),\s*fontWeight\s*=\s*FontWeight\.Bold,\s*color\s*=\s*YemeniTealSecure,\s*fontSize\s*=\s*13\.sp\s*\)/g, 'SectionTitle(text = $1)');

fs.writeFileSync(filePath, code, 'utf-8');
console.log('Added SectionTitle and replaced headers');
