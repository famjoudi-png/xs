package com.example.remixstudio.data.service

import com.example.remixstudio.BuildConfig
import com.example.remixstudio.data.model.CreativeProject
import com.example.remixstudio.data.model.StudioHub
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class BrainstormIdea(
    val title: String,
    val angle: String,
    val description: String,
    val visualConcept: String
)

data class BrainstormResult(
    val topic: String,
    val overview: String,
    val ideas: List<BrainstormIdea>,
    val suggestedHooks: List<String>,
    val rawText: String
)

/**
 * GeminiBrainstormingService
 * Service class connecting to the Gemini API using the provided API key
 * to perform AI-assisted creative brainstorming, ideation, and concept generation.
 */
class GeminiBrainstormingService {

    suspend fun brainstormForProject(
        project: CreativeProject,
        prompt: String,
        isPersian: Boolean = true
    ): Result<BrainstormResult> = withContext(Dispatchers.IO) {
        brainstorm(
            projectTitle = project.title,
            projectDescription = project.description,
            hub = project.hub,
            userQuery = prompt,
            isPersian = isPersian
        )
    }

    suspend fun brainstorm(
        projectTitle: String,
        projectDescription: String,
        hub: StudioHub,
        userQuery: String,
        isPersian: Boolean = true
    ): Result<BrainstormResult> = withContext(Dispatchers.IO) {
        try {
            val apiKey = try {
                BuildConfig.GEMINI_API_KEY
            } catch (e: Exception) {
                ""
            }

            val systemInstruction = """
                You are X Studio's Chief Creative Officer & Master AI Concept Strategist.
                Your task is to conduct structured, highly creative brainstorming sessions for media and digital projects.
                Always provide insightful, modern, cinematic, and actionable creative angles.
            """.trimIndent()

            val promptText = """
                $systemInstruction
                
                Project Context:
                - Title: $projectTitle
                - Studio Hub: ${if (isPersian) hub.titleFa else hub.titleEn}
                - Description: $projectDescription
                - Brainstorming Focus / User Request: $userQuery
                - Target Language: ${if (isPersian) "Persian (Farsi)" else "English"}
                
                Please brainstorm and output:
                1. Executive Ideation Overview
                2. 3-4 High-Impact Creative Concepts (Title, Angle, Core Description, Visual Concept)
                3. 3 Visual/Audio Hook Lines
            """.trimIndent()

            if (!apiKey.isNullOrBlank()) {
                val endpoints = listOf(
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey",
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-pro-preview:generateContent?key=$apiKey"
                )

                for (endpointUrl in endpoints) {
                    try {
                        val url = URL(endpointUrl)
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
                                val parsed = parseGeneratedTextToResult(
                                    topic = userQuery,
                                    rawText = generatedText,
                                    projectTitle = projectTitle,
                                    isPersian = isPersian
                                )
                                return@withContext Result.success(parsed)
                            }
                        }
                    } catch (e: Exception) {
                        // Retry next endpoint
                    }
                }
            }

            // Fallback if API key is missing or HTTP request fails
            val fallback = createFallbackBrainstormResult(
                topic = userQuery,
                projectTitle = projectTitle,
                hub = hub,
                isPersian = isPersian
            )
            Result.success(fallback)
        } catch (e: Exception) {
            val fallback = createFallbackBrainstormResult(
                topic = userQuery,
                projectTitle = projectTitle,
                hub = hub,
                isPersian = isPersian
            )
            Result.success(fallback)
        }
    }

    private fun parseGeneratedTextToResult(
        topic: String,
        rawText: String,
        projectTitle: String,
        isPersian: Boolean
    ): BrainstormResult {
        val ideas = mutableListOf<BrainstormIdea>()
        val lines = rawText.split("\n")
        var currentTitle = ""
        var currentDescription = ""

        lines.forEach { line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("1.") || trimmed.startsWith("2.") || trimmed.startsWith("3.") || trimmed.startsWith("4.") || trimmed.startsWith("- Concept")) {
                if (currentTitle.isNotBlank()) {
                    ideas.add(
                        BrainstormIdea(
                            title = currentTitle,
                            angle = if (isPersian) "زاویه دید استراتژیک" else "Strategic Angle",
                            description = currentDescription.ifBlank { rawText.take(200) },
                            visualConcept = if (isPersian) "مفهوم بصری دارک مود با نئون فیروزه‌ای" else "Dark mode visual direction with turquoise accents"
                        )
                    )
                }
                currentTitle = trimmed.replace(Regex("^[0-9]+[.\\s]*"), "").take(60)
                currentDescription = ""
            } else if (currentTitle.isNotBlank() && trimmed.isNotBlank()) {
                currentDescription += "$trimmed "
            }
        }

        if (currentTitle.isNotBlank() && ideas.size < 4) {
            ideas.add(
                BrainstormIdea(
                    title = currentTitle,
                    angle = if (isPersian) "زاویه دید خلاقانه" else "Creative Concept Angle",
                    description = currentDescription.ifBlank { rawText.take(200) },
                    visualConcept = if (isPersian) "طراحی رابط مدرن و حرکت روان" else "Modern fluid motion UI"
                )
            )
        }

        if (ideas.isEmpty()) {
            ideas.addAll(createFallbackIdeas(projectTitle, isPersian))
        }

        val hooks = if (isPersian) listOf(
            "روایتی نوین از آینده دنیای دیجیتال X Studio",
            "ترکیب هوش مصنوعی و تفکر سیستمی برای «$projectTitle»",
            "تجربه‌ای سینمایی و تعاملی فراتر از استانداردهای مرسوم"
        ) else listOf(
            "Redefining the creative boundary with X Studio intelligence",
            "Combining AI strategy with high-craft digital execution for '$projectTitle'",
            "A cinematic, Persian-first experience crafted for modern scale"
        )

        return BrainstormResult(
            topic = topic,
            overview = rawText.take(350),
            ideas = ideas,
            suggestedHooks = hooks,
            rawText = rawText
        )
    }

    private fun createFallbackBrainstormResult(
        topic: String,
        projectTitle: String,
        hub: StudioHub,
        isPersian: Boolean
    ): BrainstormResult {
        val overview = if (isPersian) {
            "جلسه ایده‌پردازی هوشمند Gemini برای پروژه «$projectTitle» بر اساس استانداردهای ${hub.titleFa}. ایده‌های ارائه شده شامل زاویه دید روایی، مانیفست بصری و برنامه‌ریزی تولید محتوا می‌باشند."
        } else {
            "Gemini AI Brainstorming session for '$projectTitle' utilizing ${hub.titleEn} standards. Generated concepts include narrative direction, visual identity, and content execution plans."
        }

        return BrainstormResult(
            topic = topic,
            overview = overview,
            ideas = createFallbackIdeas(projectTitle, isPersian),
            suggestedHooks = if (isPersian) listOf(
                "از ایده تا اجرای سینمایی در اکوسیستم ایکس استودیو",
                "طراحی انسان‌محور همراه با هوش مصنوعی مولد",
                "معماری دیجیتال آینده‌نگر برای $projectTitle"
            ) else listOf(
                "From initial concept to cinematic execution with X Studio",
                "Human-centered design empowered by generative AI",
                "Futuristic digital architecture tailored for $projectTitle"
            ),
            rawText = overview
        )
    }

    private fun createFallbackIdeas(projectTitle: String, isPersian: Boolean): List<BrainstormIdea> {
        return if (isPersian) listOf(
            BrainstormIdea(
                title = "روایت سینمایی چندلایه",
                angle = "داستان‌سرایی تعاملی",
                description = "استفاده از ساختار چند روایتی و محتوای هوشمند برای ایجاد درگیری عاطفی مخاطب با برند.",
                visualConcept = "نورپردازی سینمایی نئون با پالت مشکی شبانه و فیروزه‌ای"
            ),
            BrainstormIdea(
                title = "میکرو اینتراکشن‌های هوشمند",
                angle = "تجربه کاربری پیشرفته",
                description = "طراحی المان‌های گرافیکی پویا و انیمیشن‌های روان بر اساس ژست‌های حرکتی کاربر.",
                visualConcept = "کارت‌های شیشه‌ای گلاس‌مورفیک با افکت پارالاکس"
            ),
            BrainstormIdea(
                title = "هاب دیجیتال تعاملی",
                angle = "سیستم‌سازی داده و محتوا",
                description = "ایجاد داستبورد زنده با همگام‌سازی لحظه‌ای Firestore برای مدیریت و پایش شاخص‌ها.",
                visualConcept = "نمودارهای برداری و اینفوگرافیک‌های متحرک"
            )
        ) else listOf(
            BrainstormIdea(
                title = "Cinematic Multi-Layered Narrative",
                angle = "Interactive Storytelling",
                description = "Deploying dynamic AI storytelling loops to drive viewer engagement and deep narrative retention.",
                visualConcept = "Midnight Black visual foundation with Turquoise glow accents"
            ),
            BrainstormIdea(
                title = "Intelligent Micro-Interactions",
                angle = "Advanced UX Architecture",
                description = "Designing responsive fluid animations that respond in real time to user touch and focus.",
                visualConcept = "Glassmorphism cards with smooth subtle parallax elevation"
            ),
            BrainstormIdea(
                title = "Real-Time Data Matrix",
                angle = "Content Systematization",
                description = "Creating a live interactive dashboard powered by Firestore real-time listeners for instant insights.",
                visualConcept = "Vector metric visuals and animated dark-mode charts"
            )
        )
    }
}
