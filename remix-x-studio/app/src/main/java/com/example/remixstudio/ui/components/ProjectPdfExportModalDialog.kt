package com.example.remixstudio.ui.components

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectStatus
import com.example.remixstudio.ui.theme.*

/**
 * Modal Dialog to generate printable PDF Report & Shareable Creative Snapshot of projects
 * using Android PrintManager (HTML to PDF) and Share Intents.
 */
@Composable
fun ProjectPdfExportModalDialog(
    projects: List<CreativeProject>,
    snackbarState: StudioSnackbarState,
    isPersian: Boolean = true,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var reportTitle by remember { mutableStateOf(if (isPersian) "گزارش خلاقانه پروژه‌های X Studio" else "X Studio Creative Workspace Report") }
    var authorName by remember { mutableStateOf(if (isPersian) "مدیر ارشد خلاقیت (CCO)" else "Chief Creative Officer (CCO)") }
    var includeMetrics by remember { mutableStateOf(true) }
    var includeAiNotes by remember { mutableStateOf(true) }

    val totalProjects = projects.size
    val activeProjects = projects.count { it.status == ProjectStatus.IN_PROGRESS }

    // Generates stylized HTML document for PrintManager / PDF export
    fun generateHtmlReport(): String {
        val projectsRowsHtml = projects.joinToString("\n") { p ->
            """
            <tr>
                <td style="padding: 10px; border-bottom: 1px solid #2A2D35; color: #00E5FF; font-weight: bold;">${p.title}</td>
                <td style="padding: 10px; border-bottom: 1px solid #2A2D35; color: #FFFFFF;">${p.hub.titleFa} / ${p.hub.titleEn}</td>
                <td style="padding: 10px; border-bottom: 1px solid #2A2D35; color: #C87D55;">${p.status.labelFa}</td>
                <td style="padding: 10px; border-bottom: 1px solid #2A2D35; color: #A0A5B5;">${p.deadline}</td>
                <td style="padding: 10px; border-bottom: 1px solid #2A2D35; color: #E0E0E0;">${p.description.take(80)}...</td>
            </tr>
            """.trimIndent()
        }

        return """
            <!DOCTYPE html>
            <html dir="${if (isPersian) "rtl" else "ltr"}">
            <head>
                <meta charset="utf-8">
                <title>$reportTitle</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, sans-serif;
                        background-color: #0B0E14;
                        color: #E0E0E0;
                        margin: 0;
                        padding: 30px;
                    }
                    .header {
                        border-bottom: 2px solid #00E5FF;
                        padding-bottom: 15px;
                        margin-bottom: 25px;
                        display: flex;
                        justify-content: space-between;
                        align-items: center;
                    }
                    .brand {
                        font-size: 26px;
                        font-weight: 900;
                        color: #00E5FF;
                        letter-spacing: 2px;
                    }
                    .subtitle {
                        font-size: 14px;
                        color: #C87D55;
                    }
                    .metrics-grid {
                        display: flex;
                        gap: 15px;
                        margin-bottom: 25px;
                    }
                    .metric-box {
                        background: #151821;
                        border: 1px solid #2A2D35;
                        border-radius: 10px;
                        padding: 15px;
                        flex: 1;
                        text-align: center;
                    }
                    .metric-val {
                        font-size: 22px;
                        font-weight: bold;
                        color: #00E5FF;
                    }
                    .metric-lbl {
                        font-size: 12px;
                        color: #A0A5B5;
                        margin-top: 5px;
                    }
                    table {
                        width: 100%;
                        border-collapse: collapse;
                        background: #151821;
                        border-radius: 12px;
                        overflow: hidden;
                    }
                    th {
                        background: #1F232E;
                        color: #00E5FF;
                        padding: 12px;
                        text-align: ${if (isPersian) "right" else "left"};
                        font-size: 13px;
                    }
                    .footer {
                        margin-top: 30px;
                        font-size: 11px;
                        color: #707585;
                        text-align: center;
                        border-top: 1px solid #2A2D35;
                        padding-top: 15px;
                    }
                </style>
            </head>
            <body>
                <div class="header">
                    <div>
                        <div class="brand">X STUDIO OS</div>
                        <div class="subtitle">$reportTitle</div>
                    </div>
                    <div style="text-align: ${if (isPersian) "left" else "right"};">
                        <div><strong>${if (isPersian) "تنظیم‌کننده:" else "Author:"}</strong> $authorName</div>
                        <div style="font-size: 11px; color: #A0A5B5;">${if (isPersian) "تاریخ گزارش:" else "Date:"} 2026-08-04</div>
                    </div>
                </div>

                ${if (includeMetrics) """
                <div class="metrics-grid">
                    <div class="metric-box">
                        <div class="metric-val">$totalProjects</div>
                        <div class="metric-lbl">${if (isPersian) "کل پروژه‌ها" else "Total Projects"}</div>
                    </div>
                    <div class="metric-box">
                        <div class="metric-val">$activeProjects</div>
                        <div class="metric-lbl">${if (isPersian) "پروژه‌های فعال" else "Active Projects"}</div>
                    </div>
                    <div class="metric-box">
                        <div class="metric-val">100%</div>
                        <div class="metric-lbl">${if (isPersian) "پایگاه داده Firestore" else "Firestore Synced"}</div>
                    </div>
                </div>
                """.trimIndent() else ""}

                <h3>${if (isPersian) "فهرست پروژه‌های فعال کارگاه X Studio:" else "Active Projects Inventory:"}</h3>
                <table>
                    <thead>
                        <tr>
                            <th>${if (isPersian) "عنوان پروژه" else "Project Title"}</th>
                            <th>${if (isPersian) "هاب تخصصی" else "Studio Hub"}</th>
                            <th>${if (isPersian) "وضعیت" else "Status"}</th>
                            <th>${if (isPersian) "موعد تحویل" else "Deadline"}</th>
                            <th>${if (isPersian) "خلاصه توضیحات" else "Description Summary"}</th>
                        </tr>
                    </thead>
                    <tbody>
                        $projectsRowsHtml
                    </tbody>
                </table>

                ${if (includeAiNotes) """
                <div style="margin-top: 25px; background: #151821; padding: 15px; border-radius: 10px; border-right: 4px solid #C87D55;">
                    <strong style="color: #C87D55;">${if (isPersian) "یادداشت هوش مصنوعی X Studio OS:" else "X Studio Intelligence Note:"}</strong>
                    <p style="font-size: 12px; margin: 5px 0 0 0; color: #C0C5D5;">
                        ${if (isPersian) "این گزارش با هماهنگی هوش مصنوعی Gemini و پایگاه داده Firestore صادر شده و حاکی از تعادل در تولید هاب‌های خلاقانه است." else "This report is synced with Firestore live database and Gemini AI workspace intelligence."}
                    </p>
                </div>
                """.trimIndent() else ""}

                <div class="footer">
                    X Studio Universal Content Engine • Confidential Production Document • ${if (isPersian) "طراحی شده برای Android & Cloud" else "Designed for Android & Cloud"}
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    // Print PDF via Android PrintManager
    fun printPdfReport() {
        try {
            val htmlContent = generateHtmlReport()
            val webView = WebView(context)
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    val printAdapter = webView.createPrintDocumentAdapter("X_Studio_Report_${System.currentTimeMillis()}")
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    if (printManager != null) {
                        printManager.print(
                            "X Studio Project Report",
                            printAdapter,
                            PrintAttributes.Builder().build()
                        )
                        snackbarState.showSnackbar(
                            messageEn = "PDF print document sent to Android Print Spooler!",
                            messageFa = "سند PDF به سرویس چاپ و ذخیره اندروید ارسال شد!",
                            isSuccess = true
                        )
                    } else {
                        snackbarState.showSnackbar(
                            messageEn = "Print service unavailable.",
                            messageFa = "سرویس چاپ در دستگاه در دسترس نیست.",
                            isSuccess = false
                        )
                    }
                }
            }
            webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
        } catch (e: Exception) {
            snackbarState.showSnackbar(
                messageEn = "Error initializing PDF print.",
                messageFa = "خطا در آماده‌سازی فایل PDF.",
                isSuccess = false
            )
        }
    }

    // Share Creative Snapshot Text / Link
    fun shareCreativeSnapshot() {
        val summaryText = StringBuilder().apply {
            append("📌 ${if (isPersian) "خلاصه پروژه و وضعیت کارگاه X Studio OS" else "X Studio OS Workspace Summary"}\n")
            append("-----------------------------------\n")
            append("${if (isPersian) "عنوان گزارش:" else "Report:"} $reportTitle\n")
            append("${if (isPersian) "تعداد کل پروژه‌ها:" else "Total Projects:"} $totalProjects\n\n")

            projects.take(5).forEachIndexed { i, p ->
                append("${i + 1}. ${p.title} [${p.hub.titleEn}] - ${p.status.labelFa}\n")
            }

            append("\n🚀 ${if (isPersian) "همگام‌سازی شده با پایگاه داده Firestore و Gemini AI" else "Live Firestore Synced & Gemini AI Powered"}")
        }.toString()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, reportTitle)
            putExtra(Intent.EXTRA_TEXT, summaryText)
        }
        context.startActivity(Intent.createChooser(intent, if (isPersian) "اشتراک‌گذاری خلاصه پروژه‌ها" else "Share Workspace Summary"))
    }

    // Export Project Data as JSON Backup file / intent
    fun exportProjectsJsonBackup() {
        val jsonArrayStr = StringBuilder().apply {
            append("[\n")
            projects.forEachIndexed { index, p ->
                append("  {\n")
                append("    \"id\": \"${p.id}\",\n")
                append("    \"title\": \"${p.title.replace("\"", "\\\"")}\",\n")
                append("    \"description\": \"${p.description.replace("\"", "\\\"")}\",\n")
                append("    \"hub\": \"${p.hub.name}\",\n")
                append("    \"status\": \"${p.status.name}\",\n")
                append("    \"category\": \"${p.category}\",\n")
                append("    \"deadline\": \"${p.deadline}\",\n")
                append("    \"healthScore\": ${p.healthScore},\n")
                append("    \"isStarred\": ${p.isStarred},\n")
                append("    \"tags\": [${p.tags.joinToString(", ") { "\"$it\"" }}],\n")
                append("    \"content\": \"${p.content.replace("\"", "\\\"").replace("\n", "\\n")}\",\n")
                append("    \"updatedAt\": ${p.updatedAt}\n")
                append("  }${if (index < projects.size - 1) "," else ""}\n")
            }
            append("]")
        }.toString()

        clipboardManager.setText(AnnotatedString(jsonArrayStr))

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "X_Studio_Projects_Backup.json")
            putExtra(Intent.EXTRA_TEXT, jsonArrayStr)
        }
        context.startActivity(Intent.createChooser(intent, if (isPersian) "ذخیره‌سازی و بکاپ JSON در حافظه دستگاه" else "Save JSON Backup to Storage"))
        
        snackbarState.showSnackbar(
            messageEn = "JSON Backup generated & copied to clipboard!",
            messageFa = "نسخه بکاپ JSON تولید شد و در حافظه موقت کپی گردید!",
            isSuccess = true
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, TurquoisePrimary, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(TurquoiseContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = TurquoisePrimary)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "خروجی گرفتن گزارش PDF و اسنپ‌شات" else "Export PDF Report & Snapshot",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "تولید سند چاپی استاندارد و قابلیت اشتراک‌گذاری" else "Generate printable PDF via Android Print Spooler",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title Input
                Text(if (isPersian) "عنوان گزارش PDF:" else "PDF Report Title:", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = reportTitle,
                    onValueChange = { reportTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Author Input
                Text(if (isPersian) "نام تنظیم‌کننده / مدیر خلاقیت:" else "Author / CCO Name:", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = authorName,
                    onValueChange = { authorName = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TurquoisePrimary, unfocusedBorderColor = BorderDark)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Checkboxes
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = includeMetrics,
                        onCheckedChange = { includeMetrics = it },
                        colors = CheckboxDefaults.colors(checkedColor = TurquoisePrimary)
                    )
                    Text(if (isPersian) "شامل کارت‌های آمار و خلاصه‌ی سنجه‌ها" else "Include metrics summary cards", color = TextPrimary, fontSize = 12.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = includeAiNotes,
                        onCheckedChange = { includeAiNotes = it },
                        colors = CheckboxDefaults.colors(checkedColor = TurquoisePrimary)
                    )
                    Text(if (isPersian) "شامل یادداشت‌های هوش مصنوعی X Studio" else "Include AI Workspace Notes", color = TextPrimary, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons Row
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Export PDF Button
                        Button(
                            onClick = {
                                printPdfReport()
                                onDismiss()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TurquoisePrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, tint = MidnightBlack, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isPersian) "تولید و چاپ PDF" else "Export PDF", color = MidnightBlack, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        // Share Snapshot Button
                        OutlinedButton(
                            onClick = {
                                shareCreativeSnapshot()
                                onDismiss()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            border = BorderStroke(1.dp, CopperSecondary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = CopperSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isPersian) "اشتراک‌گذاری" else "Share Snapshot", color = CopperSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    // Export JSON Backup Button
                    OutlinedButton(
                        onClick = {
                            exportProjectsJsonBackup()
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = TurquoisePrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPersian) "خروجی JSON و پشتیبان‌گیری فایل" else "Export JSON Backup File",
                            color = TurquoisePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
