package com.example.remixstudio.util

import android.content.Context
import com.example.remixstudio.data.model.CreativeProject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ProjectExportUtility
 *
 * One-click export utility that serializes CreativeProject metadata into formatted JSON
 * and saves it to a local file in app storage, enabling users to back up their creative
 * progress manually.
 */
object ProjectExportUtility {

    /**
     * Exports a single project's complete metadata and content into a local JSON file.
     *
     * @param context Application or Activity context
     * @param project CreativeProject instance to backup
     * @return File reference if saved successfully, null otherwise
     */
    fun exportProjectToJsonFile(context: Context, project: CreativeProject): File? {
        return try {
            val jsonContent = generateFormattedProjectJson(project)
            val sanitizedTitle = project.title
                .replace(Regex("[^a-zA-Z0-9_\\u0600-\\u06FF]"), "_")
                .take(30)
                .ifBlank { "project" }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "x_studio_${sanitizedTitle}_$timestamp.json"

            val backupDir = File(context.getExternalFilesDir(null) ?: context.filesDir, "x_studio_backups")
            if (!backupDir.exists()) {
                backupDir.mkdirs()
            }

            val file = File(backupDir, fileName)
            FileOutputStream(file).use { output ->
                output.write(jsonContent.toByteArray(Charsets.UTF_8))
            }

            XLogger.i("One-Click Export: Project metadata saved to ${file.absolutePath}")
            file
        } catch (e: Exception) {
            XLogger.e("Failed to export project JSON file: ${e.message}")
            null
        }
    }

    /**
     * Exports a list of projects into a single bulk local JSON backup file.
     */
    fun exportAllProjectsToJsonFile(context: Context, projects: List<CreativeProject>): File? {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "x_studio_all_projects_backup_$timestamp.json"

            val backupDir = File(context.getExternalFilesDir(null) ?: context.filesDir, "x_studio_backups")
            if (!backupDir.exists()) {
                backupDir.mkdirs()
            }

            val file = File(backupDir, fileName)
            val jsonArrayString = buildString {
                append("[\n")
                projects.forEachIndexed { index, proj ->
                    append(generateFormattedProjectJson(proj).prependIndent("  "))
                    if (index < projects.size - 1) append(",\n")
                }
                append("\n]")
            }

            FileOutputStream(file).use { output ->
                output.write(jsonArrayString.toByteArray(Charsets.UTF_8))
            }

            XLogger.i("Bulk One-Click Export: ${projects.size} projects saved to ${file.absolutePath}")
            file
        } catch (e: Exception) {
            XLogger.e("Failed bulk export to JSON file: ${e.message}")
            null
        }
    }

    /**
     * Shares a project's summary text snippet or formatted metadata using Android Share Intent API.
     */
    fun shareProjectSnippet(context: Context, project: CreativeProject) {
        try {
            val snippet = buildString {
                appendLine("🚀 X Studio Creative Project Metadata")
                appendLine("Title: ${project.title}")
                appendLine("Hub: ${project.hub.titleEn} (${project.hub.titleFa})")
                appendLine("Status: ${project.status.labelEn} / ${project.status.labelFa}")
                appendLine("Progress: ${project.completionProgress}% | Health Score: ${project.healthScore}")
                if (project.description.isNotBlank()) {
                    appendLine("Description: ${project.description}")
                }
                if (project.tags.isNotEmpty()) {
                    appendLine("Tags: ${project.tags.joinToString { "#$it" }}")
                }
                if (project.collaborators.isNotEmpty()) {
                    appendLine("Collaborators: ${project.collaborators.joinToString()}")
                }
                appendLine("\n--- Content Snippet ---")
                appendLine(project.content.take(300).ifBlank { "No detailed body content." })
                appendLine("\nGenerated via X Studio Universal Content OS")
            }

            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_SUBJECT, "X Studio Project: ${project.title}")
                putExtra(android.content.Intent.EXTRA_TEXT, snippet)
            }
            context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Project Snippet"))
            XLogger.i("Share Snippet Intent launched for project ID ${project.id}")
        } catch (e: Exception) {
            XLogger.e("Error launching share snippet intent: ${e.message}")
        }
    }

    /**
     * Generates a clear, human-understandable, highly structured Client Deliverable Handover Document.
     * Perfect for client presentations, WhatsApp/Telegram handovers, and executive sign-offs.
     */
    fun generateClientDeliverableReport(project: CreativeProject, isPersian: Boolean = true): String {
        val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
        val dateStr = dateFormat.format(Date(project.updatedAt.takeIf { it > 0 } ?: System.currentTimeMillis()))

        return if (isPersian) {
            buildString {
                appendLine("══════════════════════════════════════════════════")
                appendLine("🏛️ سـند رسـمی تحـویل و خـلاصـه اجـرایی پـروژه")
                appendLine("   X Studio Universal Content OS — گزارش کارفرما")
                appendLine("══════════════════════════════════════════════════")
                appendLine()
                appendLine("📋 ۱. شناسنامه و هویت پروژه:")
                appendLine(" • عنوان پروژه: ${project.title}")
                appendLine(" • هاب و حوزه تخصصی: ${project.hub.titleFa} (${project.hub.titleEn})")
                appendLine(" • دسته‌بندی: ${project.category.ifBlank { "تولید محتوا و هوش مصنوعی" }}")
                appendLine(" • وضعیت تحویل: ${project.status.labelFa}")
                appendLine(" • پیشرفت فازها: ${project.completionProgress}٪")
                appendLine(" • امتیاز سلامت و کیفیت: ${project.healthScore} از ۱۰۰")
                appendLine(" • تاریخ آخرین بازبینی: $dateStr")
                appendLine()
                appendLine("🎯 ۲. اهداف و شرح مختصر:")
                appendLine(project.description.ifBlank { "این پروژه به عنوان خروجی تخصصی در استودیو با استفاده از استانداردهای نوین محتوا و ابزارهای هوش مصنوعی توسعه یافته است." })
                appendLine()
                if (project.milestones.isNotEmpty()) {
                    appendLine("🏆 ۳. وضعیت اقلام تحویلی و گام‌های اجرایی (Milestones):")
                    project.milestones.forEachIndexed { idx, m ->
                        val check = if (m.isCompleted) "✓ [تکمیل شده]" else "⏳ [در حال اجرا]"
                        val title = m.titleFa.ifBlank { m.titleEn }
                        appendLine(" ${idx + 1}. $check $title")
                    }
                    appendLine()
                }
                appendLine("📝 ۴. خروجی نهایی، سناریو و محتوای پردازش‌شده:")
                appendLine("──────────────────────────────────────────────────")
                appendLine(project.content.ifBlank { "محتوای نهایی این پروژه آماده‌سازی شده و از طریق پنل ادیتور در دسترس است." })
                appendLine("──────────────────────────────────────────────────")
                appendLine()
                if (project.tags.isNotEmpty()) {
                    appendLine("🏷️ کلیدواژه‌ها و برچسب‌ها:")
                    appendLine(project.tags.joinToString(" • ") { "#$it" })
                    appendLine()
                }
                appendLine("✨ تاییدیه و امضای دیجیتال استودیو:")
                appendLine("مدیریت اجرایی و کارگردانی هوش مصنوعی X Studio")
                appendLine("سند نهایی جهت بازبینی کارفرما و اجرا در پلتفرم‌ها")
                appendLine("══════════════════════════════════════════════════")
            }
        } else {
            buildString {
                appendLine("══════════════════════════════════════════════════")
                appendLine("🏛️ OFFICIAL CLIENT DELIVERABLE & HANDOVER REPORT")
                appendLine("   X Studio Universal Content OS — Executive Summary")
                appendLine("══════════════════════════════════════════════════")
                appendLine()
                appendLine("📋 1. PROJECT IDENTIFICATION:")
                appendLine(" • Title: ${project.title}")
                appendLine(" • Dedicated Hub: ${project.hub.titleEn} (${project.hub.titleFa})")
                appendLine(" • Category: ${project.category.ifBlank { "Creative Production & AI" }}")
                appendLine(" • Delivery Status: ${project.status.labelEn}")
                appendLine(" • Completion Progress: ${project.completionProgress}%")
                appendLine(" • Health & Quality Score: ${project.healthScore}/100")
                appendLine(" • Review Date: $dateStr")
                appendLine()
                appendLine("🎯 2. SCOPE & STRATEGIC SUMMARY:")
                appendLine(project.description.ifBlank { "This project was crafted with X Studio's advanced content framework and AI director toolchain." })
                appendLine()
                if (project.milestones.isNotEmpty()) {
                    appendLine("🏆 3. DELIVERED MILESTONES & PHASES:")
                    project.milestones.forEachIndexed { idx, m ->
                        val check = if (m.isCompleted) "✓ [COMPLETED]" else "⏳ [IN PROGRESS]"
                        appendLine(" ${idx + 1}. $check ${m.titleEn}")
                    }
                    appendLine()
                }
                appendLine("📝 4. DELIVERED BLUEPRINT, SCRIPT & FINAL CONTENT:")
                appendLine("──────────────────────────────────────────────────")
                appendLine(project.content.ifBlank { "Project blueprint finalized and synchronized in X Studio." })
                appendLine("──────────────────────────────────────────────────")
                appendLine()
                if (project.tags.isNotEmpty()) {
                    appendLine("🏷️ Tags & Metadata:")
                    appendLine(project.tags.joinToString(" • ") { "#$it" })
                    appendLine()
                }
                appendLine("✨ DIGITAL SIGNATURE & QUALITY ASSURANCE:")
                appendLine("X Studio Creative Operations & AI Toolchain")
                appendLine("Verified & Ready for Production / Client Review")
                appendLine("══════════════════════════════════════════════════")
            }
        }
    }

    /**
     * Shares the human-understandable Client Deliverable Report via Android Share Intent (WhatsApp, Telegram, Mail).
     */
    fun shareClientDeliverableReport(context: Context, project: CreativeProject, isPersian: Boolean = true) {
        try {
            val reportText = generateClientDeliverableReport(project, isPersian)
            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_SUBJECT, if (isPersian) "سند تحویل پروژه: ${project.title}" else "Client Deliverable: ${project.title}")
                putExtra(android.content.Intent.EXTRA_TEXT, reportText)
            }
            context.startActivity(android.content.Intent.createChooser(shareIntent, if (isPersian) "ارسال خروجی پروژه برای کارفرما" else "Share Client Deliverable"))
            XLogger.i("Client Deliverable Report shared for ${project.title}")
        } catch (e: Exception) {
            XLogger.e("Error sharing client deliverable: ${e.message}")
        }
    }

    /**
     * Saves the Client Deliverable Report as a formatted text / markdown document file.
     */
    fun exportClientDeliverableDocument(context: Context, project: CreativeProject, isPersian: Boolean = true): File? {
        return try {
            val reportText = generateClientDeliverableReport(project, isPersian)
            val sanitizedTitle = project.title
                .replace(Regex("[^a-zA-Z0-9_\\u0600-\\u06FF]"), "_")
                .take(30)
                .ifBlank { "project" }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "x_studio_client_deliverable_${sanitizedTitle}_$timestamp.txt"

            val backupDir = File(context.getExternalFilesDir(null) ?: context.filesDir, "x_studio_deliverables")
            if (!backupDir.exists()) {
                backupDir.mkdirs()
            }

            val file = File(backupDir, fileName)
            FileOutputStream(file).use { output ->
                output.write(reportText.toByteArray(Charsets.UTF_8))
            }

            XLogger.i("Client Deliverable Document saved to ${file.absolutePath}")
            file
        } catch (e: Exception) {
            XLogger.e("Failed to export client deliverable file: ${e.message}")
            null
        }
    }

    /**
     * Exports project metadata as a JSON file and opens the Android Share chooser with the JSON File Uri.
     */
    fun shareProjectJsonFile(context: Context, project: CreativeProject) {
        try {
            val file = exportProjectToJsonFile(context, project) ?: return
            val uri: android.net.Uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(android.content.Intent.EXTRA_SUBJECT, "X Studio JSON Export: ${project.title}")
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Project JSON Backup"))
            XLogger.i("Share JSON File Intent launched for ${file.name}")
        } catch (e: Exception) {
            XLogger.e("Error launching share JSON file intent: ${e.message}")
        }
    }

    /**
     * Generates a clean, well-formatted JSON representation of the project metadata.
     */
    fun generateFormattedProjectJson(project: CreativeProject): String {
        fun escape(text: String): String {
            return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
        }

        val tagsJson = project.tags.joinToString(", ") { "\"${escape(it)}\"" }

        val milestonesJson = project.milestones.joinToString(",\n    ") { m ->
            """{"id": "${m.id}", "titleEn": "${escape(m.titleEn)}", "titleFa": "${escape(m.titleFa)}", "isCompleted": ${m.isCompleted}}"""
        }

        val versionsJson = project.versions.joinToString(",\n    ") { v ->
            """{"title": "${escape(v.title)}", "author": "${escape(v.authorName)}", "timestamp": ${v.timestamp}}"""
        }

        return """
{
  "system": "X Studio Universal Content OS",
  "exportVersion": "1.0",
  "exportedAt": ${System.currentTimeMillis()},
  "project": {
    "id": "${project.id}",
    "title": "${escape(project.title)}",
    "description": "${escape(project.description)}",
    "hub": "${project.hub.name}",
    "hubTitleEn": "${escape(project.hub.titleEn)}",
    "hubTitleFa": "${escape(project.hub.titleFa)}",
    "category": "${escape(project.category)}",
    "status": "${project.status.name}",
    "completionProgress": ${project.completionProgress},
    "healthScore": ${project.healthScore},
    "currentPhaseNumber": ${project.currentPhaseNumber},
    "tags": [$tagsJson],
    "content": "${escape(project.content)}",
    "aiPromptUsed": "${escape(project.aiPromptUsed)}",
    "createdAt": ${project.createdAt},
    "updatedAt": ${project.updatedAt},
    "milestones": [
      $milestonesJson
    ],
    "versionsCount": ${project.versions.size},
    "versions": [
      $versionsJson
    ]
  }
}
""".trimIndent()
    }
}
