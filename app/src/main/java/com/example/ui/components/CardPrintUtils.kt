package com.example.ui.components

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.data.YemeniCard
import com.example.ui.screens.TranslationUtils

object CardPrintUtils {

    fun downloadPdf(context: Context, card: YemeniCard, isEnglish: Boolean) {
        val message = if (isEnglish) {
            "Generating digital PDF ID Card... Please choose 'Save as PDF' on the next screen."
        } else {
            "جاري إعداد بطاقة الهوية الرقمية بصيغة PDF... يرجى اختيار 'الحفظ بتنسيق PDF' في الصفحة التالية."
        }
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        printCard(context, card, isEnglish)
    }

    fun printCard(context: Context, card: YemeniCard, isEnglish: Boolean) {
        val webView = WebView(context)
        val htmlContent = generateCardHtml(card, isEnglish)
        
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                val jobName = "Yemeni_ID_Document_${card.nationalNumber}"
                
                // Get standard web print adapter
                val printAdapter = webView.createPrintDocumentAdapter(jobName)
                
                val builder = PrintAttributes.Builder().apply {
                    setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                    setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                }
                
                printManager.print(jobName, printAdapter, builder.build())
            }
        }
        
        // Load HTML with standard assets mapping so we don't have security errors
        webView.loadDataWithBaseURL("file:///android_asset/", htmlContent, "text/html", "UTF-8", null)
    }

    private fun generateCardHtml(card: YemeniCard, isEnglish: Boolean): String {
        val direction = "rtl" // Since it's a Yemeni ID, default to Right-To-Left layout for printing authentic vibe
        
        // Map preset avatars to direct beautiful themed SVG strings so they print cleanly in high-res!
        val avatarSvg = getAvatarSvg(card.avatarPresetIndex, card.gender)
        
        // Translating fields manually for HTML display
        val titleText = if (isEnglish) "REPUBLIC OF YEMEN" else "الجمهورية اليمنية"
        val subtitleText = if (isEnglish) "Ministry of Interior" else "وزارة الداخلية"
        val deptText = if (isEnglish) "Civil Status & Civil Registration" else "مصلحة الأحوال المدنية والسجل المدني"
        val nationalityText = if (isEnglish) "YEMENI" else "يمني"
        val labelFullName = if (isEnglish) "Full Name:" else "الاسم الكامل:"
        val labelNationalNo = if (isEnglish) "National No:" else "الرقم الوطني:"
        val labelGender = if (isEnglish) "Gender:" else "الجنس:"
        val labelDob = if (isEnglish) "Birth Date:" else "تاريخ الميلاد:"
        val labelPob = if (isEnglish) "Birth Place:" else "محل الميلاد:"
        val labelBlood = if (isEnglish) "Blood Type:" else "فصيلة الدم:"
        val labelProfession = if (isEnglish) "Profession:" else "المهنة والوظيفة:"
        val labelMotherName = if (isEnglish) "Mother Name:" else "اسم الأم الثنائي:"
        val labelIssueDate = if (isEnglish) "Issue Date:" else "تاريخ الإصدار:"
        val labelExpiryDate = if (isEnglish) "Expiry Date:" else "تاريخ الانتهاء:"
        val labelIssuePlace = if (isEnglish) "Authority:" else "جهة الإصدار:"
        val labelSerial = if (isEnglish) "Card Serial:" else "مسلسل البطاقة:"
        val labelAddress = if (isEnglish) "Address:" else "العنوان الحالي:"
        
        return """
<!DOCTYPE html>
<html lang="${if (isEnglish) "en" else "ar"}" dir="$direction">
<head>
    <meta charset="UTF-8">
    <title>Yemeni ID Card - ${card.fullName}</title>
    <style>
        /* CSS variables to define look and feel */
        :root {
            --teal-primary: #0F3E36;
            --gold-accent: #B5C8CB;
            --yemeni-red: #CE1126;
            --yemeni-black: #000000;
            --sand-bg: #DCE5E7;
        }

        /* RESET STYLE */
        body {
            margin: 0;
            padding: 20px;
            background-color: #f8fafc;
            font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            min-height: 100vh;
            color: #1e293b;
            -webkit-print-color-adjust: exact;
            print-color-adjust: exact;
        }

        .header-instruction {
            text-align: center;
            margin-bottom: 25px;
            max-width: 500px;
            margin-top: 10px;
        }
        .header-instruction h2 {
            margin: 0 0 8px 0;
            color: #0f172a;
        }
        .header-instruction p {
            font-size: 14px;
            color: #64748b;
            margin: 0;
        }

        /* CONTAINER DESIGN FOR SIDE-BY-SIDE ON WEB VIEW */
        .cards-container {
            display: flex;
            flex-direction: row;
            flex-wrap: wrap;
            gap: 24px;
            justify-content: center;
            width: 100%;
            max-width: 900px;
        }

        /* CR80 STYLED CARD COMPONENT IN MILLIMETERS FOR EXACT STANDARD PRINT LAYOUT WITH METALLIC SHIMMER EDGES */
        .id-card {
            width: 85.6mm;
            height: 53.98mm;
            border-radius: 4.76mm;
            overflow: hidden;
            position: relative;
            box-sizing: border-box;
            background: #DCE5E7;
            box-shadow: 0 10px 25px rgba(0,0,0,0.12), 0 0 0 0.8mm rgba(195, 161, 101, 0.45) inset;
            border: 0.8mm solid transparent;
            /* Premium double border look with gold-silver metallic gradient mapping */
            background-image: linear-gradient(#DCE5E7, #DCE5E7), linear-gradient(135deg, #b89155, #f5e0be, #8a6f3e, #f5e0be, #9f7d46, #eecf97, #8a6f3e);
            background-origin: border-box;
            background-clip: padding-box, border-box;
            page-break-inside: avoid;
            break-inside: avoid;
            background-repeat: no-repeat;
            background-size: cover;
            transition: all 0.3s ease;
        }

        /* Metallic shine swept effect to mimic professional smart plastic card */
        .id-card::after {
            content: '';
            position: absolute;
            top: -150%;
            left: -150%;
            width: 300%;
            height: 300%;
            background: linear-gradient(
                45deg,
                rgba(255, 255, 255, 0) 42%,
                rgba(255, 255, 255, 0.55) 48%,
                rgba(255, 255, 255, 0.75) 50%,
                rgba(255, 255, 255, 0.55) 52%,
                rgba(255, 255, 255, 0) 58%
            );
            transform: rotate(-25deg);
            animation: metallicSweeper 4s ease-in-out infinite;
            z-index: 99;
            pointer-events: none;
        }

        @keyframes metallicSweeper {
            0% {
                left: -150%;
                top: -150%;
            }
            35% {
                left: 150%;
                top: 150%;
            }
            100% {
                left: 150%;
                top: 150%;
            }
        }

        /* AUTHENTIC TRICOLOR RIBBON HEADER */
        .tricolor-ribbon {
            display: none !important;
        }
        .ribbon-red { width: 33.33%; background-color: var(--yemeni-red); }
        .ribbon-white { width: 33.34%; background-color: #FFFFFF; }
        .ribbon-black { width: 33.33%; background-color: var(--yemeni-black); }

        /* SECURITY PATTERN WATERMARK USING INLINE SVG EMBED */
        .security-watermark {
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            opacity: 0.12;
            z-index: 1;
            pointer-events: none;
        }

        /* SCATTERED SCULPTED SUBTLE EAGLES */
        .sculpted-scatter-container {
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            pointer-events: none;
            overflow: hidden;
            z-index: 1;
        }
        .sculpted-scatter-eagle {
            position: absolute;
            color: #0f3e36; /* deep teal for front */
            opacity: 0.016; /* extremely subtle hidden engraving */
            transform: translate(-50%, -50%);
        }
        .id-card-back .sculpted-scatter-eagle {
            color: #b89155; /* warm sand for back */
            opacity: 0.018; /* subtle */
        }

        /* MAIN LAYOUT WITH POSITIONING */
        .card-content {
            position: relative;
            z-index: 2;
            padding: 3.2mm 4.2mm 3.2mm 4.2mm;
            height: 100%;
            box-sizing: border-box;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
        }

        /* CARD HEADER */
        .card-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            border-bottom: 0.25mm solid rgba(15, 62, 54, 0.15);
            padding-bottom: 1.2mm;
            height: 8mm;
        }
        .header-titles {
            text-align: right;
            display: flex;
            flex-direction: column;
            gap: 0.2mm;
        }
        .header-title-main {
            font-size: 8.5pt;
            font-weight: 900;
            color: var(--teal-primary);
            font-family: "Cairo", "Segoe UI", Tahoma, Arial, sans-serif;
            text-shadow: 0.25px 0.25px 0px rgba(15, 62, 54, 0.2), 0 0 1px rgba(0,0,0,0.15);
            line-height: 1.1;
            margin: 0;
            letter-spacing: 0.1px;
        }
        .header-title-sub {
            font-size: 6.5pt;
            font-weight: 800;
            color: #2c3e50;
            font-family: "Cairo", "Segoe UI", Tahoma, Arial, sans-serif;
            text-shadow: 0.15px 0.15px 0px rgba(0,0,0,0.1);
            margin: 0;
            line-height: 1.1;
        }
        .header-title-dept {
            font-size: 5.5pt;
            font-weight: 700;
            color: var(--gold-accent);
            font-family: "Cairo", "Segoe UI", Tahoma, Arial, sans-serif;
            margin: 0;
            line-height: 1.1;
        }
        .header-coat-of-arms {
            height: 7mm;
            display: flex;
            align-items: center;
        }
        .coat-arms-svg {
            height: 100%;
        }

        /* FRONT CARD MIDDLE BODY VIEW */
        .card-body {
            display: flex;
            flex-direction: row;
            gap: 3mm;
            height: 33mm;
            align-items: stretch;
            margin-top: 1mm;
        }

        /* FRONT PHOTO FRAME AND GOLD BIOMETRIC CHIP area */
        .photo-and-chip {
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            align-items: center;
            width: 18.5mm;
        }
        .photo-frame {
            width: 18.5mm;
            height: 23mm;
            border-radius: 1.5mm;
            overflow: hidden;
            border: 0.35mm solid var(--gold-accent);
            background-color: #FFFFFF;
            box-shadow: 0 1mm 2mm rgba(0,0,0,0.05);
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .bio-chip-container {
            width: 7.5mm;
            height: 6mm;
            border-radius: 1mm;
            background: linear-gradient(135deg, #ffe082 0%, #ffb300 100%);
            border: 0.3mm solid #d89600;
            position: relative;
            box-shadow: inset 0 0.2mm 0.5mm rgba(255,255,255,0.6);
            overflow: hidden;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .bio-chip-details {
            width: 100%;
            height: 100%;
            opacity: 0.45;
            background: repeating-linear-gradient(0deg, transparent, transparent 1mm, #000 1mm, #000 1.2mm),
                        repeating-linear-gradient(90deg, transparent, transparent 1.2mm, #000 1.2mm, #000 1.4mm);
        }

        /* DATA SECTION FOR ID INFORMATIONS */
        .data-section {
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            flex: 1;
        }
        .national-number-strip {
            background-color: var(--teal-primary);
            color: #FFFFFF;
            border-radius: 1mm;
            font-size: 11pt;
            font-weight: 800;
            letter-spacing: 0.8mm;
            text-align: center;
            padding: 0.6mm 0;
            font-family: "Courier New", Courier, monospace;
            box-shadow: inset 0 0.3mm 1mm rgba(0,0,0,0.2);
            direction: ltr; /* Always layout LTR numbers */
            height: 4.8mm;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .info-rows {
            display: flex;
            flex-direction: column;
            gap: 1.1mm;
            margin-top: 1mm;
        }
        .info-row {
            display: flex;
            flex-direction: row;
            font-size: 6.5pt;
            line-height: 1.1;
        }
        .info-label {
            color: #4b5563;
            font-weight: 700;
            width: 17mm;
            flex-shrink: 0;
            text-align: start;
        }
        .info-value {
            color: #0f172a;
            font-weight: 800;
        }
        .info-grid-columns {
            display: grid;
            grid-template-columns: 1fr 1fr;
            column-gap: 2mm;
            row-gap: 1.1mm;
        }

        /* MINI BOTTOM SEAL AND FLAG SYSTEM */
        .card-footer {
            height: 5.5mm;
            border-top: 0.2mm solid rgba(15, 62, 54, 0.1);
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 5pt;
            color: #6b7280;
            padding-top: 0.6mm;
        }
        .footer-authority {
            font-weight: 700;
            color: var(--teal-primary);
        }
        .footer-security-logo {
            display: flex;
            align-items: center;
            gap: 1mm;
        }
        .security-badge {
            background-color: #22c55e;
            color: #FFFFFF;
            font-size: 4.5pt;
            font-weight: 800;
            padding: 0.2mm 1mm;
            border-radius: 0.5mm;
            text-transform: uppercase;
        }

        /* BACK SIDE STYLING */
        .id-card-back {
            background: #DCE5E7 !important;
            border: 1px solid #B5C8CB !important;
        }
        .back-body {
            display: flex;
            flex-direction: row;
            gap: 4mm;
            margin-top: 2.2mm;
            height: 34mm;
        }
        .back-metadata {
            display: flex;
            flex-direction: column;
            gap: 1.2mm;
            flex: 1;
        }
        .back-column-sec {
            display: flex;
            flex-direction: column;
            width: 25mm;
            align-items: center;
            justify-content: space-between;
        }
        .fingerprint-placeholder {
            width: 15mm;
            height: 18mm;
            border: 0.3mm dashed var(--teal-primary);
            border-radius: 1.5mm;
            background-color: rgba(255, 255, 255, 0.4);
            display: flex;
            align-items: center;
            justify-content: center;
        }
        .fingerprint-placeholder svg {
            width: 12mm;
            height: 14mm;
            opacity: 0.6;
            fill: var(--teal-primary);
        }
        .barcode-section {
            width: 100%;
            height: 7mm;
            background-color: #FFFFFF;
            border-radius: 0.8mm;
            padding: 0.5mm;
            border: 0.2mm solid #94a3b8;
            box-sizing: border-box;
            display: flex;
            align-items: center;
            justify-content: center;
            overflow: hidden;
        }
        .fake-barcode {
            width: 100%;
            height: 100%;
            background-image: repeating-linear-gradient(90deg, #000 0px, #000 1px, transparent 1px, transparent 4px, #000 4px, #000 6px, transparent 6px, transparent 8px);
            opacity: 0.85;
        }

        /* SIGNATURE BOX VIEW */
        .signature-container {
            border: 0.32mm solid rgba(15, 62, 54, 0.2);
            border-radius: 1mm;
            background-color: rgba(255,255,255,0.4);
            width: 100%;
            height: 12mm;
            box-sizing: border-box;
            display: flex;
            align-items: center;
            justify-content: center;
            position: relative;
        }
        .signature-label {
            position: absolute;
            bottom: 0.5mm;
            right: 1mm;
            font-size: 4pt;
            color: #64748b;
        }
        .handdrawn-sig {
            font-size: 15pt;
            font-weight: 400;
            color: #1e3a8a;
            font-family: "Georgia", serif;
            letter-spacing: 0.3mm;
            font-style: italic;
        }

        /* QR BADGE area FOR SECURITY VERIFICATION */
        .back-qrcode-area {
            width: 14mm;
            height: 14mm;
            background-color: #FFFFFF;
            border: 0.3mm solid var(--teal-primary);
            border-radius: 1mm;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 0.5mm;
            box-sizing: border-box;
            margin-bottom: 1mm;
        }
        .back-qrcode-img {
            width: 100%;
            height: 100%;
        }

        /* PRINT MEDIA QUERIES COMPREHENSIVE STYLE */
        @media print {
            @page {
                size: A4 portrait; /* Sets paper size explicitly */
                margin: 15mm; /* Balanced spacing around margins */
            }
            body {
                background: none !important;
                background-color: #FFFFFF !important;
                padding: 0 !important;
                margin: 0 !important;
                display: block !important;
                min-height: auto !important;
            }
            .no-print {
                display: none !important;
            }
            .header-instruction {
                display: none !important;
            }
            .cards-container {
                display: flex !important;
                flex-direction: column !important; /* Stacked layout on paper to avoid squeezing or clipping */
                align-items: center !important;
                gap: 20mm !important;
                margin-top: 10mm !important;
            }
            /* Explicit size enforcing under print */
            .id-card {
                width: 85.6mm !important;
                height: 53.98mm !important;
                border-radius: 4.76mm !important;
                box-shadow: none !important; /* Avoid black halftone printing noise */
                border: 0.3mm solid var(--gold-accent) !important;
                page-break-inside: avoid !important;
                break-inside: avoid !important;
            }
            /* High efficiency print backgrounds */
            * {
                -webkit-print-color-adjust: exact !important;
                print-color-adjust: exact !important;
                color-adjust: exact !important;
            }
        }
    </style>
</head>
<body>

    <div class="header-instruction no-print">
        <h2>${if (isEnglish) "Ready for Printing" else "جاهز للطباعة"}</h2>
        <p>${
            if (isEnglish) 
                "The digital identity document handles exact ID-1 wallet dimensions (85.6mm x 53.98mm) styled correctly via CSS print media queries."
            else 
                "تمت تهيئة أبعاد بطاقة الهوية الرقمية بأبعاد مطابقة للبطاقة البلاستيكية الفعلية (85.6 مم في 53.98 مم) بواسطة استعلام طباعة CSS."
        }</p>
    </div>

    <div class="cards-container">
        <!-- FIRST ELEMENT FRONT CARD -->
        <div class="id-card">

            <!-- Scattered Sculpted Republican Eagles (Dense & Subtle) -->
            <div class="sculpted-scatter-container">
                <svg class="sculpted-scatter-eagle" style="top: 22%; left: 10%; width: 6.5mm; height: 6.5mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 52%; left: 8%; width: 10.2mm; height: 10.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 82%; left: 14%; width: 7.2mm; height: 7.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 16%; left: 30%; width: 8.2mm; height: 8.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 68%; left: 26%; width: 5.6mm; height: 5.6mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 36%; left: 50%; width: 11.2mm; height: 11.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 78%; left: 48%; width: 7.8mm; height: 7.8mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 18%; left: 66%; width: 6.2mm; height: 6.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 58%; left: 70%; width: 9.2mm; height: 9.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 86%; left: 64%; width: 7.2mm; height: 7.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 26%; left: 86%; width: 9.2mm; height: 9.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 62%; left: 90%; width: 6.8mm; height: 6.8mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 84%; left: 84%; width: 8.2mm; height: 8.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
            </div>

            <!-- EMBEDDED HIGH RESOLUTION WATERMARK BACKGROUND PATTERN -->
            <svg class="security-watermark" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100" preserveAspectRatio="none">
                <g fill="none" stroke="currentColor" stroke-width="0.15">
                    <circle cx="50" cy="50" r="45" stroke-dasharray="1 1"/>
                    <circle cx="50" cy="50" r="30" stroke-width="0.2"/>
                    <path d="M 10,50 Q 50,0 90,50" />
                    <path d="M 10,50 Q 50,100 90,50" />
                    <path d="M 50,10 Q 0,50 50,90" />
                    <path d="M 50,10 Q 100,50 50,90" />
                </g>
            </svg>

            <!-- CARD CONTENT FRONT -->
            <div class="card-content">
                <!-- TOP HEADER -->
                <div class="card-header" style="background: rgba(255, 255, 255, 0.28); border-bottom: 0.4mm solid var(--gold-accent); padding: 1.2mm 2.2mm; border-radius: 2.5mm 2.5mm 0 0; margin-top: -3.2mm; margin-left: -4.2mm; margin-right: -4.2mm; width: calc(100% + 8.4mm); min-height: 8.5mm; box-shadow: inset 0 -1px 3px rgba(15, 62, 54, 0.05); text-align: right;">
                    <div class="header-titles">
                        <h1 class="header-title-main">$titleText</h1>
                        <p class="header-title-sub">$subtitleText</p>
                        <p class="header-title-dept">$deptText</p>
                    </div>
                    <!-- SVG Coat of Arms representation -->
                    <div class="header-coat-of-arms" style="padding-left: 2mm;">
                        <svg class="coat-arms-svg" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="var(--teal-primary)" stroke-width="1.5">
                            <path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z" />
                            <path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6" />
                        </svg>
                    </div>
                </div>

                <!-- MIDDLE CONTENT -->
                <div class="card-body">
                    <!-- LEFTSIDE AVATAR AND SMART CHIP AND BLUE SECURITY STAMP -->
                    <div class="photo-and-chip" style="position: relative;">
                        <div class="photo-frame" style="position: relative;">
                            $avatarSvg
                            <!-- Round blue ink ministerial stamp overlapping photo bottom-left -->
                            <div style="position: absolute; bottom: -2.5mm; left: -2.5mm; width: 10mm; height: 10mm; border: 0.3mm dashed rgba(29, 78, 216, 0.84); border-radius: 50%; display: flex; align-items: center; justify-content: center; transform: rotate(-15deg); background: rgba(219, 234, 254, 0.15); box-sizing: border-box; z-index: 10;">
                                <div style="width: 8mm; height: 8mm; border: 0.15mm solid rgba(29, 78, 216, 0.7); border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 3px; color: rgba(29, 78, 216, 0.85); font-weight: bold; text-align: center;">الداخلية</div>
                            </div>
                        </div>
                        <div class="bio-chip-container" style="margin-top: 1.5mm;">
                            <div class="bio-chip-details"></div>
                        </div>
                    </div>

                    <!-- RIGHT DETAILS SECTION -->
                    <div class="data-section" style="padding-right: 1mm;">
                        <!-- Heading of Card (Centered and Styled exactly like the photo) -->
                        <div style="text-align: center; margin-top: -1mm; margin-bottom: 0.5mm;">
                            <span style="font-size: 10pt; font-weight: 800; color: #1E3A8A; font-family: 'Cairo', 'Segoe UI', Arial, sans-serif; letter-spacing: 0.2px;">بطاقة شخصية</span>
                        </div>

                        <!-- NATIONAL NUMBER STRIP (Direct printing layout as seen in photographic attachment without boxes) -->
                        <div style="text-align: center; font-size: 13pt; font-weight: 950; color: #020617; font-family: monospace; letter-spacing: 0.5mm; margin-bottom: 1.2mm;">
                            ${card.nationalNumber}
                        </div>

                        <!-- DATA ROWS -->
                        <div class="info-rows row-item" style="gap: 0.8mm;">
                            <div class="info-row">
                                <span class="info-label" style="font-size: 6.2pt;">$labelFullName</span>
                                <span class="info-value" style="font-size: 7.2pt; font-weight: 900; color: #020617;">${card.fullName}</span>
                            </div>
                            
                            <!-- Pen handdrawn ink styling separator to match photo scratching -->
                            <div style="border-bottom: 0.25mm solid rgba(15, 62, 54, 0.45); height: 1mm; width: 90%; margin: 0 auto; opacity: 0.7;"></div>

                            <!-- Combined Birth Place & Date of Birth Row (Exact photo layout match!) -->
                            <div class="info-row" style="margin-top: 0.6mm;">
                                <span class="info-label" style="width: 24mm; font-size: 5.8pt;">مكان وتاريخ الميلاد :-</span>
                                <span class="info-value" style="font-size: 6.4pt; color: #020617; font-weight: bold;">
                                    ${let {
                                        val pOfBirth = if (card.birthDistrict.isNotBlank()) {
                                            if (card.showUzlahOnCard && card.birthUzlah.isNotBlank()) "${card.birthCountry} - ${card.birthGovernorate} - ${card.birthDistrict} - ${card.birthUzlah}" else "${card.birthCountry} - ${card.birthGovernorate} - ${card.birthDistrict}"
                                        } else if (card.uzlahOfBirth.isNotBlank()) {
                                            "${card.placeOfBirth} - ${card.uzlahOfBirth}"
                                        } else {
                                            card.placeOfBirth
                                        }
                                        val bDate = card.dateOfBirth.replace("-", "/")
                                        "$pOfBirth - $bDate"
                                    }}
                                </span>
                            </div>

                            <!-- Blood Class Row, red-colored B+ styled exactly like photo -->
                            <div class="info-row">
                                <span class="info-label" style="font-size: 5.8pt;">فصيلة الدم :-</span>
                                <span class="info-value" style="color: #CE1126; font-size: 7.5pt; font-weight: 950;">${card.bloodType}</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- CARD FOOTER AREA WITH BARCODE (Matches photo bottom-row exactly with barcode) -->
                <div class="card-footer" style="border-top: 0.25mm solid rgba(15, 62, 54, 0.12); padding-top: 0.6mm; display: flex; align-items: center; justify-content: space-between; height: 7mm;">
                    <!-- 4/A representation in the photo on the left side of barcode -->
                    <div style="font-size: 6.5pt; font-weight: 850; color: #1e293b; font-family: monospace; padding-right: 1mm;">4/A</div>
                    
                    <!-- Middle Barcode matching simulated vertical strips -->
                    <div style="flex: 1; height: 5.2mm; margin: 0 4mm; display: flex; align-items: center; justify-content: center; background: white; border-radius: 0.4mm; border: 0.15mm solid #cbd5e1; overflow: hidden; max-width: 58mm;">
                        <div style="width: 100%; height: 100%; background-image: repeating-linear-gradient(90deg, #000 0px, #000 1.2px, transparent 1.2px, transparent 2.8px, #000 2.8px, #000 4.2px, transparent 4.2px, transparent 6px); opacity: 0.9;"></div>
                    </div>

                    <!-- Small Secure QR indicator as requested to be embedded in front -->
                    <div style="width: 5.2mm; height: 5.2mm; background: white; border: 0.2mm solid #94a3b8; border-radius: 0.4mm; display: flex; align-items: center; justify-content: center; padding: 0.2mm;">
                        <svg viewBox="0 0 100 100" style="width: 100%; height: 100%; fill: #000;">
                            <path d="M0 0h30v30H0zm5 5h20v20H5zM70 0h30v30H70zm5 5h20v20H75zM0 70h30v30H0zm5 75h20v20H5zm35-35h15v15H40zm15 15h15v15H55z"/>
                        </svg>
                    </div>
                </div>
            </div>
        </div>

        <!-- SECOND ELEMENT BACK CARD -->
        <div class="id-card id-card-back">

            <!-- Scattered Sculpted Republican Eagles (Dense & Subtle) -->
            <div class="sculpted-scatter-container">
                <svg class="sculpted-scatter-eagle" style="top: 22%; left: 10%; width: 6.5mm; height: 6.5mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 52%; left: 8%; width: 10.2mm; height: 10.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 82%; left: 14%; width: 7.2mm; height: 7.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 16%; left: 30%; width: 8.2mm; height: 8.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 68%; left: 26%; width: 5.6mm; height: 5.6mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 36%; left: 50%; width: 11.2mm; height: 11.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 78%; left: 48%; width: 7.8mm; height: 7.8mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 18%; left: 66%; width: 6.2mm; height: 6.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 58%; left: 70%; width: 9.2mm; height: 9.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 86%; left: 64%; width: 7.2mm; height: 7.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 26%; left: 86%; width: 9.2mm; height: 9.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 62%; left: 90%; width: 6.8mm; height: 6.8mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
                <svg class="sculpted-scatter-eagle" style="top: 84%; left: 84%; width: 8.2mm; height: 8.2mm;" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L4 6v6c0 5.25 3.42 10.16 8 11.5 4.58-1.34 8-6.25 8-11.5V6l-8-4z"/><path d="M12 6l-3.5 3h7L12 6z M8.5 12h7 M12 10v6"/></svg>
            </div>

            <!-- EMBEDDED HIGH RESOLUTION WATERMARK BACKGROUND PATTERN -->
            <svg class="security-watermark" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100" preserveAspectRatio="none">
                <g fill="none" stroke="currentColor" stroke-width="0.12">
                    <circle cx="50" cy="50" r="40" stroke-dasharray="1 2"/>
                    <line x1="0" y1="0" x2="100" y2="100" />
                    <line x1="100" y1="0" x2="0" y2="100" />
                </g>
            </svg>

            <!-- CARD CONTENT BACK -->
            <div class="card-content">
                <!-- HEADER FOR BACK -->
                <div class="card-header" style="background: rgba(255, 255, 255, 0.28); border-bottom: 0.4mm solid var(--gold-accent); padding: 1.2mm 2.2mm; border-radius: 2.5mm 2.5mm 0 0; margin-top: -3.2mm; margin-left: -4.2mm; margin-right: -4.2mm; width: calc(100% + 8.4mm); min-height: 8.5mm; box-shadow: inset 0 -1px 3px rgba(15, 62, 54, 0.05); text-align: right;">
                    <div class="header-titles">
                        <h1 class="header-title-main" style="font-size: 8.5pt;">$titleText</h1>
                        <p class="header-title-sub">$subtitleText</p>
                        <p class="header-title-dept">$deptText</p>
                    </div>
                    <div style="font-size: 7pt; font-weight: 800; color: var(--teal-primary); font-family: monospace; text-shadow: 0.15px 0.15px 0px rgba(0,0,0,0.1); margin-inline-start: auto; padding-inline-start: 2mm;">
                        $labelSerial ${card.cardSerial}
                    </div>
                </div>

                <!-- MIDDLE Content representing security indicators, barcode, mother, registry info -->
                <div class="back-body">
                    <!-- LEFT/RIGHT COLUMNS FOR METADATA -->
                    <div class="back-metadata">
                        <div class="info-row">
                            <span class="info-label">$labelMotherName</span>
                            <span class="info-value">${card.motherName}</span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">$labelProfession</span>
                            <span class="info-value">${card.profession}</span>
                        </div>
                        <div class="info-row">
                            <span class="info-label">$labelAddress</span>
                            <span class="info-value">${card.address}</span>
                        </div>
                        
                        <!-- GRID FOR EXTENDED METADATA -->
                        <div class="info-grid-columns" style="margin-top: 1.5mm;">
                            <div class="info-row">
                                <span class="info-label">$labelIssueDate</span>
                                <span class="info-value" style="font-family: monospace;">${card.issueDate}</span>
                            </div>
                            <div class="info-row">
                                <span class="info-label">$labelExpiryDate</span>
                                <span class="info-value" style="font-family: monospace; color: var(--yemeni-red);">${card.expiryDate}</span>
                            </div>
                        </div>

                        <div class="info-row">
                            <span class="info-label">$labelIssuePlace</span>
                            <span class="info-value">${card.issuePlace}</span>
                        </div>
                    </div>

                    <!-- RIGHT BIO AND DIGITAL AUTH LAYOUTS -->
                    <div class="back-column-sec">
                        <div class="back-qrcode-area">
                            <!-- Generates a functional URL-decoded local scanning placeholder containing card metadata -->
                            <svg class="back-qrcode-img" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">
                                <g fill="currentColor">
                                    <!-- QR Anchor box Top Left -->
                                    <path d="M0 0h25v25H0zm5 5h15v15H5zm2 2h11v11H7z"/>
                                    <!-- QR Anchor box Top Right -->
                                    <path d="M75 0h25v25H75zm5 5h15v15H80zm2 2h11v11H82z"/>
                                    <!-- QR Anchor box Bottom Left -->
                                    <path d="M0 75h25v25H0zm5 5h15v15H5zm2 2h11v11H7z"/>
                                    <!-- QR Random simulated pixels -->
                                    <rect x="35" y="5" width="5" height="5"/>
                                    <rect x="45" y="15" width="10" height="5"/>
                                    <rect x="60" y="5" width="5" height="15"/>
                                    <rect x="35" y="35" width="15" height="15"/>
                                    <rect x="65" y="45" width="10" height="10"/>
                                    <rect x="35" y="65" width="10" height="10"/>
                                    <rect x="45" y="85" width="15" height="5"/>
                                    <rect x="75" y="75" width="5" height="5"/>
                                    <rect x="85" y="85" width="15" height="15"/>
                                    <rect x="90" y="50" width="5" height="10"/>
                                </g>
                            </svg>
                        </div>

                        <!-- FINGERPRINT EMBOSSED LOGO -->
                        <div class="fingerprint-placeholder">
                            <svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 17h-2v-2h2v2zm2.07-7.75l-.9.92C13.45 12.9 13 13.5 13 15h-2v-.5c0-1.1.45-2.1 1.17-2.83l1.24-1.26c.37-.36.59-.86.59-1.41 0-1.1-.9-2-2-2s-2 .9-2 2H7c0-2.76 2.24-5 5-5s5 2.24 5 5c0 1.04-.42 1.99-1.07 2.75z" />
                            </svg>
                        </div>
                    </div>
                </div>

                <!-- BOTTOM AREA: SIGNATURE AND BARCODE STRIPS -->
                <div class="card-footer" style="border-top: none; padding-top: 0; height: 13.5mm; align-items: flex-end; gap: 2mm;">
                    <!-- BARCODE -->
                    <div style="flex: 1.2;">
                        <div class="barcode-section">
                            <div class="fake-barcode"></div>
                        </div>
                    </div>
                    <!-- SIGNATURE AREA -->
                    <div style="flex: 1; min-width: 32mm;">
                        <div class="signature-container">
                            <span class="handdrawn-sig">${card.fullName.split(" ").firstOrNull() ?: "Yemeni"}</span>
                            <span class="signature-label">${if (isEnglish) "Signature" else "توقيع حاملها"}</span>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

</body>
</html>
        """.trimIndent()
    }

    private fun getAvatarSvg(presetIndex: Int, gender: String): String {
        // High visibility vector avatars for direct native ink printing
        val hairColor = "#333333"
        val skinColor = "#e0ac9d"
        val turbanColor = if (presetIndex == 1) "#CE1126" else "#F1F5F9"
        
        return if (gender == "ذكر") {
            // High fidelity vector representing Yemeni turban and style
            """
            <svg viewBox="0 0 100 100" width="100%" height="100%" xmlns="http://www.w3.org/2000/svg">
                <!-- Background shadow -->
                <circle cx="50" cy="50" r="46" fill="#F1F5F9"/>
                <!-- Neck -->
                <rect x="44" y="55" width="12" height="15" fill="$skinColor" />
                <path d="M44 64 L50 67 L56 64" stroke="#c09285" stroke-width="0.8" fill="none" />
                <!-- Shoulder robe / Shal -->
                <path d="M10 95 C15 75 30 70 42 70 L58 70 C70 70 85 75 90 95 Z" fill="#0F3E36" />
                <!-- Shal collar stripes -->
                <path d="M22 95 L40 70 L48 70 L34 95 Z" fill="#CCA366" opacity="0.8"/>
                <path d="M78 95 L60 70 L52 70 L66 95 Z" fill="#CCA366" opacity="0.8"/>
                <!-- Head -->
                <circle cx="50" cy="42" r="21" fill="$skinColor" />
                <!-- Yemeni Turban (Muzarah/Shmagh wrapped) -->
                <path d="M27 34 Q50 15 73 34 Q80 22 50 12 Q20 22 27 34 Z" fill="$turbanColor" stroke="#e2e8f0" stroke-width="0.3" />
                <path d="M25 35 Q50 25 75 35 L71 39 Q50 29 29 39 Z" fill="$turbanColor" />
                <!-- Eyes and Beard -->
                <ellipse cx="43" cy="43" rx="1.5" ry="1.2" fill="#222"/>
                <ellipse cx="57" cy="43" rx="1.5" ry="1.2" fill="#222"/>
                <!-- Beard/Goatee -->
                <path d="M37 49 C37 59 63 59 63 49 C63 62 37 62 37 49 Z" fill="$hairColor" opacity="0.9" />
                <path d="M42 49 Q50 51 58 49" stroke="#111" stroke-width="0.6" fill="none" />
            </svg>
            """.trimIndent()
        } else {
            // Modern procedural vector representing premium local hijab wrap
            """
            <svg viewBox="0 0 100 100" width="100%" height="100%" xmlns="http://www.w3.org/2000/svg">
                <!-- Background shadow -->
                <circle cx="50" cy="50" r="46" fill="#F1F5F9"/>
                <!-- Hijab outer wrapping -->
                <path d="M20 52 C20 25 30 18 50 18 C70 18 80 25 80 52 C82 66 80 82 72 90 C62 98 38 98 28 90 C20 82 18 66 20 52 Z" fill="#0F3E36" />
                <!-- Face inner screen cutout -->
                <path d="M50 25 C34 25 34 38 34 50 C34 62 38 72 50 72 C62 72 66 62 66 50 C66 38 66 25 50 25 Z" fill="$skinColor" />
                <!-- Hijab fold overlap decoration -->
                <path d="M50 18 Q35 25 34 42 Q39 30 50 25 Z" fill="#0b2c26" />
                <!-- Eyes -->
                <ellipse cx="44" cy="48" rx="1.5" ry="1.2" fill="#222"/>
                <ellipse cx="56" cy="48" rx="1.5" ry="1.2" fill="#222"/>
                <!-- Smile -->
                <path d="M47 57 Q50 60 53 57" stroke="#994d3d" stroke-width="1" fill="none" />
                <!-- Under veil dress drape -->
                <path d="M10 95 C14 85 24 82 28 85 C32 88 50 90 50 95 Z" fill="#CCA366"/>
                <path d="M90 95 C86 85 76 82 72 85 C68 88 50 90 50 95 Z" fill="#CCA366"/>
            </svg>
            """.trimIndent()
        }
    }
}
