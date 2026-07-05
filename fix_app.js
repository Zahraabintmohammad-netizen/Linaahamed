const fs = require('fs');
const filePath = 'app/src/main/java/com/example/ui/screens/AddCardScreen.kt';
let code = fs.readFileSync(filePath, 'utf-8');

// 1. Add NationalIdDisplay composable
const nationalIdDisplayCode = `
@Composable
fun NationalIdDisplay(nationalNumber: String, isEnglish: Boolean) {
    val charList = nationalNumber.padEnd(11, '0').take(11).toList()
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionTitle(text = if (isEnglish) "National ID" else "الرقم الوطني")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("{", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = YemeniTealSecure)
            charList.forEach { c ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .border(1.dp, androidx.compose.ui.graphics.Color.Gray, RoundedCornerShape(4.dp))
                        .background(androidx.compose.ui.graphics.Color.White)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(c.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.Black)
                }
            }
            Text("}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = YemeniTealSecure)
        }
    }
}
`;
if (!code.includes('fun NationalIdDisplay')) {
    code = code.replace(/fun SectionTitle/, nationalIdDisplayCode + '\nfun SectionTitle');
}

// 2. Put NationalIdDisplay above when (currentStep)
if (!code.includes('NationalIdDisplay(nationalNumber')) {
    code = code.replace('when (currentStep) {', 'NationalIdDisplay(nationalNumber = nationalNumber, isEnglish = isEnglish)\n                when (currentStep) {');
}

// 3. Remove nationalNumber OutlinedTextField from Step 1
code = code.replace(/OutlinedTextField\([\s\S]*?value = nationalNumber,[\s\S]*?modifier = Modifier.weight\(1f\).padding\(end = 8.dp\),[\s\S]*?textStyle = LocalTextStyle.current.copy\(textAlign = TextAlign.Left, textDirection = TextDirection.Ltr\)[\s\S]*?\)/, '');

// Fix formatting in the Row that had nationalNumber
code = code.replace(/Row\(modifier = Modifier.fillMaxWidth\(\), horizontalArrangement = Arrangement.SpaceBetween\) \{\s*\n\s*OutlinedTextField\(\s*value = cardSerial,/, 'Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {\n                            OutlinedTextField(\n                                value = cardSerial,');

// 4. Wrap the when(currentStep) in a gray Card
// We will wrap the main Column containing `when(currentStep)` with a gray card instead.
// Wait, `when (currentStep)` is inside `Column(modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(scrollState).padding(8.dp))`
// If we change the `Column` inside `Scaffold` background to gray, that is easier.
code = code.replace(/background\(MaterialTheme\.colorScheme\.background\)/, 'background(androidx.compose.ui.graphics.Color.LightGray)');

// Let's also wrap each step content in a Card to make it distinct if we want.
// For now, setting the whole background to gray is "قم بإضافة لون خلفية نوافذ التطبيق الفرعية باللون الرمادي"

// Let's replace the other headers
code = code.replace(/Text\(\s*text = (if\s*\(isEnglish\)\s*"[^"]+"\s*else\s*"[^"]+"),\s*fontWeight\s*=\s*FontWeight\.Bold,\s*fontSize\s*=\s*13\.sp,\s*color\s*=\s*YemeniTealSecure,\s*modifier\s*=\s*Modifier\.fillMaxWidth\(\),\s*textAlign\s*=\s*if\s*\(isEnglish\)\s*TextAlign\.Left\s*else\s*TextAlign\.Right\s*\)/g, 'SectionTitle(text = $1)');
code = code.replace(/Text\(\s*text = (if\s*\(isEnglish\)\s*"[^"]+"\s*else\s*"[^"]+"),\s*fontWeight\s*=\s*FontWeight\.Bold,\s*color\s*=\s*YemeniTealSecure,\s*fontSize\s*=\s*13\.sp\s*\)/g, 'SectionTitle(text = $1)');
code = code.replace(/Text\(\s*text = "([^"]+)",\s*fontWeight\s*=\s*FontWeight\.Bold,\s*color\s*=\s*YemeniTealSecure,\s*fontSize\s*=\s*13\.sp\s*\)/g, 'SectionTitle(text = "$1")');

fs.writeFileSync(filePath, code, 'utf-8');
console.log('App fixed');
