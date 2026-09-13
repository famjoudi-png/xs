package com.example.remixstudio.data.service

import com.example.remixstudio.BuildConfig
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.ProjectProposal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class ProposalGeneratorService {

    suspend fun generateProposalForProject(
        project: CreativeProject,
        clientName: String = "Enterprise Client",
        additionalNotes: String = "",
        isPersian: Boolean = true
    ): Result<ProjectProposal> = withContext(Dispatchers.IO) {
        try {
            val apiKey = try {
                BuildConfig.GEMINI_API_KEY
            } catch (e: Exception) {
                ""
            }

            val promptText = """
                You are X Studio's Chief Enterprise Architect & Creative Strategist.
                Generate a professional enterprise project proposal based on project requirements stored in Firestore:
                
                Project Title: ${project.title}
                Studio Hub: ${project.hub.titleEn}
                Project Description: ${project.description}
                Client Name: $clientName
                Estimated Budget: $${project.erpFinancials.estimatedBudgetUsd}
                Additional Client Requirements: $additionalNotes
                Language: ${if (isPersian) "Persian (Farsi)" else "English"}
                
                Please structure the proposal with:
                1. Executive Summary
                2. Strategic Scope & Key Deliverables
                3. Proposed Timeline & Milestones
                4. Budget & Financial Terms
            """.trimIndent()

            if (!apiKey.isNullOrBlank()) {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                conn.connectTimeout = 15000
                conn.readTimeout = 15000

                val jsonReq = JSONObject().apply {
                    val contents = JSONArray().apply {
                        val contentObj = JSONObject().apply {
                            val parts = JSONArray().apply {
                                val partObj = JSONObject().put("text", promptText)
                                put(partObj)
                            }
                            put("parts", parts)
                        }
                        put(contentObj)
                    }
                    put("contents", contents)
                }

                OutputStreamWriter(conn.outputStream).use { writer ->
                    writer.write(jsonReq.toString())
                    writer.flush()
                }

                if (conn.responseCode == 200) {
                    val response = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                    val jsonResp = JSONObject(response)
                    val candidates = jsonResp.optJSONArray("candidates")
                    val firstCandidate = candidates?.optJSONObject(0)
                    val content = firstCandidate?.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    val generatedText = parts?.optJSONObject(0)?.optString("text") ?: ""

                    if (generatedText.isNotBlank()) {
                        val proposal = ProjectProposal(
                            projectId = project.id,
                            projectTitle = project.title,
                            clientName = clientName,
                            executiveSummary = generatedText.take(500),
                            proposedScope = generatedText,
                            timelineWeeks = (project.erpFinancials.allocatedHours / 30.0).toInt().coerceAtLeast(2),
                            estimatedCostUsd = project.erpFinancials.estimatedBudgetUsd,
                            deliverables = listOf(
                                "Enterprise Architecture Blueprint & Requirement Document",
                                "6-Frame AI Storyboard & Visual Style Guide",
                                "Interactive Jetpack Compose Prototype",
                                "Full Firestore Database Wiring & Security SLA"
                            )
                        )
                        return@withContext Result.success(proposal)
                    }
                }
            }

            val fallback = createLocalFallbackProposal(project, clientName, isPersian)
            Result.success(fallback)
        } catch (e: Exception) {
            val fallback = createLocalFallbackProposal(project, clientName, isPersian)
            Result.success(fallback)
        }
    }

    private fun createLocalFallbackProposal(
        project: CreativeProject,
        clientName: String,
        isPersian: Boolean
    ): ProjectProposal {
        val execSummary = if (isPersian) {
            "پیشنهاد پروژه‌ای تخصصی استودیو ایکس برای «${project.title}» ویژه $clientName. این پروپوزال بر اساس نیازمندی‌های ثبت شده در Firestore و استاندارد هاب ${project.hub.titleFa} تدوین شده است."
        } else {
            "X Studio Enterprise Proposal for '${project.title}' prepared for $clientName. Formulated based on Firestore project specifications and ${project.hub.titleEn} guidelines."
        }

        val scope = if (isPersian) {
            "۱. تحلیل جامع نیازمندی‌ها و استخراج بریف اجرایی\n۲. طراحی سناریو و استوری‌بورد تصویری با ابزارهای AI\n۳. پیاده‌سازی رابط کاربری مدرن با Jetpack Compose\n۴. همگام‌سازی ابری Firestore و چک‌لیست ۴ لایه‌ای QA"
        } else {
            "1. Client Requirements Analysis & Executive Briefing\n2. AI Visual Storyboarding & Motion Concepts\n3. Jetpack Compose Modern UI Architecture\n4. Cloud Firestore Database Integration & 4-Layer QA Scorecard"
        }

        return ProjectProposal(
            projectId = project.id,
            projectTitle = project.title,
            clientName = clientName,
            executiveSummary = execSummary,
            proposedScope = scope,
            timelineWeeks = 4,
            estimatedCostUsd = project.erpFinancials.estimatedBudgetUsd,
            deliverables = if (isPersian) listOf(
                "سند جامع معماری و بریف اجرایی پروژه",
                "استوری‌بورد بصری و پروتوتایپ تعاملی",
                "کد سورس کامل و همگام‌سازی ابری Firestore",
                "گزارش نهایی شاخص‌های کیفی و پشتیبانی SLA"
            ) else listOf(
                "Comprehensive Project Architecture & Brief",
                "Visual Storyboard & Interactive Prototype",
                "Full Source Code with Live Firestore Cloud Sync",
                "QA Scorecard Report & SLA Support Commitment"
            )
        )
    }
}
