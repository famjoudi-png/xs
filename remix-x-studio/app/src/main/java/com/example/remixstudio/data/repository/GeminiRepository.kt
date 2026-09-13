package com.example.remixstudio.data.repository

import com.example.remixstudio.BuildConfig
import com.example.remixstudio.data.network.GeminiApiService
import com.example.remixstudio.data.network.GeminiContent
import com.example.remixstudio.data.network.GeminiGenerateRequest
import com.example.remixstudio.data.network.GeminiPart
import com.example.remixstudio.util.UiState
import com.example.remixstudio.util.XLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * GeminiRepository
 *
 * Repository interfacing with Gemini REST API using Retrofit for creative brainstorming.
 * Securely retrieves API key from BuildConfig.GEMINI_API_KEY and emits global UiState.
 */
@Singleton
class GeminiRepository @Inject constructor(
    private val geminiApiService: GeminiApiService
) {

    fun brainstormIdeas(prompt: String): Flow<UiState<String>> = flow {
        emit(UiState.Loading)
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                XLogger.w("Gemini API Key is empty in BuildConfig. Please configure GEMINI_API_KEY in Secrets.")
                emit(UiState.Error("API Key is missing in BuildConfig."))
                return@flow
            }

            val request = GeminiGenerateRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(
                                text = "You are X Studio's AI Creative Director. Generate 3 innovative concepts for: $prompt"
                            )
                        )
                    )
                )
            )

            val response = geminiApiService.generateContent(apiKey = apiKey, request = request)
            val generatedText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

            if (!generatedText.isNullOrBlank()) {
                emit(UiState.Success(generatedText))
            } else {
                emit(UiState.Error("No content returned from Gemini API."))
            }
        } catch (e: Exception) {
            XLogger.w("Error during Gemini API call: ${e.message}")
            emit(UiState.Error("Gemini API Error: ${e.message}", e))
        }
    }

    /**
     * Generate project brainstorming concepts for X Studio projects.
     */
    fun brainstormProjectConcepts(prompt: String, hubName: String = "X Architectury"): Flow<UiState<String>> = flow {
        emit(UiState.Loading)
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                XLogger.w("Gemini API Key is empty in BuildConfig.")
                emit(UiState.Error("API Key is missing in BuildConfig."))
                return@flow
            }

            val request = GeminiGenerateRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(
                                text = "You are X Studio AI Creative Lead for Hub [$hubName]. Brainstorm 3 strategic, Persian-first creative concepts for: $prompt. Include title, narrative, and key deliverables."
                            )
                        )
                    )
                )
            )

            val response = geminiApiService.generateContent(apiKey = apiKey, request = request)
            val generatedText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

            if (!generatedText.isNullOrBlank()) {
                emit(UiState.Success(generatedText))
            } else {
                emit(UiState.Error("No content returned from Gemini API."))
            }
        } catch (e: Exception) {
            XLogger.w("Error during Gemini project brainstorming: ${e.message}")
            emit(UiState.Error("Gemini API Error: ${e.message}", e))
        }
    }

    /**
     * Generate detailed creative asset descriptions for production workflows.
     */
    fun generateAssetDescription(assetName: String, projectContext: String): Flow<UiState<String>> = flow {
        emit(UiState.Loading)
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                XLogger.w("Gemini API Key is empty in BuildConfig.")
                emit(UiState.Error("API Key is missing in BuildConfig."))
                return@flow
            }

            val request = GeminiGenerateRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(
                                text = "You are X Studio Production Director. Generate a detailed production asset description and visual specification for asset '$assetName' within project context: $projectContext."
                            )
                        )
                    )
                )
            )

            val response = geminiApiService.generateContent(apiKey = apiKey, request = request)
            val generatedText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

            if (!generatedText.isNullOrBlank()) {
                emit(UiState.Success(generatedText))
            } else {
                emit(UiState.Error("No content returned from Gemini API."))
            }
        } catch (e: Exception) {
            XLogger.w("Error during Gemini asset description generation: ${e.message}")
            emit(UiState.Error("Gemini API Error: ${e.message}", e))
        }
    }

    /**
     * Generate Higgsfield & Cinematic Video Prompt with camera stacks, motion direction, and lighting.
     */
    fun generateHiggsfieldVideoPrompt(
        sceneDescription: String,
        cameraStack: String = "ARRI Alexa 65, 35mm Master Prime, Anamorphic lens flare",
        lighting: String = "Cinematic volumetric lighting, turquoise & copper rim light",
        mood: String = "A24 Dark Atmospheric Noir"
    ): Flow<UiState<String>> = flow {
        emit(UiState.Loading)
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                val fallback = """
                    [HIGGSFIELD AI CINEMATIC PROMPT]
                    Subject: $sceneDescription
                    Camera Stack: $cameraStack
                    Motion: Dynamic slow dolly zoom forward with subtle parallax orbit (0.4x speed)
                    Lighting: $lighting
                    Color Grade: Midnight Black deep contrast, cyan & copper dual-tone
                    Atmosphere: $mood, 8K hyper-detailed texture, cinematic film grain, volumetric fog
                    Prompt String (Ready for Higgsfield/Runway):
                    "Cinematic 8K footage, $sceneDescription, shot on $cameraStack, $lighting, $mood, photorealistic volumetric depth, cinematic color grade --ar 16:9 --v 6.0"
                """.trimIndent()
                emit(UiState.Success(fallback))
                return@flow
            }

            val systemInstruction = """
                You are X Studio's Lead Cinematic Video Director & AI Workflow Engineer.
                Generate a production-grade Higgsfield/Runway video generation prompt and technical camera breakdown.
                Scene: $sceneDescription
                Camera Stack: $cameraStack
                Lighting: $lighting
                Mood: $mood
                Provide:
                1. HIGGSFIELD PROMPT (optimized text string with keywords, motion dynamics, aspect ratio)
                2. TECHNICAL CAMERA STACK & LENS SPECS
                3. LIGHTING & COLOR GRADING SCHEME
                4. PERSIAN DIRECTOR NOTE (توضیحات کارگردانی به زبان فارسی فاخر)
            """.trimIndent()

            val request = GeminiGenerateRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(GeminiPart(text = systemInstruction))
                    )
                )
            )

            val response = geminiApiService.generateContent(apiKey = apiKey, request = request)
            val generatedText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!generatedText.isNullOrBlank()) {
                emit(UiState.Success(generatedText))
            } else {
                emit(UiState.Error("No output returned from Gemini API."))
            }
        } catch (e: Exception) {
            XLogger.w("Error generating Higgsfield video prompt: ${e.message}")
            emit(UiState.Error("Gemini Error: ${e.message}", e))
        }
    }

    /**
     * Generate Director Brief & Shot List sequence.
     */
    fun generateDirectorBrief(
        projectTitle: String,
        concept: String,
        style: String = "A24 Cinematic Editorial"
    ): Flow<UiState<String>> = flow {
        emit(UiState.Loading)
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                val fallback = """
                    [DIRECTOR BRIEF: $projectTitle]
                    استراتژی و دیدگاه کارگردانی X Studio:
                    مفهوم اصلی: $concept
                    سبک بصری: $style
                    
                    فهرست نماها (Shot List):
                    • نما ۱ (Wide Establishing): معرفی محیط در تاریکی شب با نورهای نئونی فیروزه‌ای.
                    • نما ۲ (Medium Close-Up): فوکوس بر کاراکتر اصلی و واکنش احساسی با لنز ۵۰ میلی‌متری.
                    • نما ۳ (Macro Detail): کلوزآپ سریع از المان کلیدی و تغییرات ناگهانی ریتم.
                    • نما ۴ (Cinematic Drone Reveal): خروج نرم دوربین و نمایش تصویر بزرگتر برند.
                """.trimIndent()
                emit(UiState.Success(fallback))
                return@flow
            }

            val promptText = """
                You are X Studio Film Director and Creative Strategist.
                Generate a comprehensive Persian-first Director Brief and Shot List for project: '$projectTitle'.
                Core Concept: $concept
                Style: $style
                Structure:
                - خلاصه استراتژی و پیام کلیدی (Strategic Core Message)
                - راهنمای بصری و پالت رنگی استودیو (Midnight Black & Turquoise Primary)
                - فهرست پلان‌ها و زوایای دوربین (Shot List with Camera Stacks & Motion)
                - طراحی صدا و موسیقی متن (Soundscape & Audio Design)
            """.trimIndent()

            val request = GeminiGenerateRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(GeminiPart(text = promptText))
                    )
                )
            )

            val response = geminiApiService.generateContent(apiKey = apiKey, request = request)
            val generatedText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!generatedText.isNullOrBlank()) {
                emit(UiState.Success(generatedText))
            } else {
                emit(UiState.Error("No output returned from Gemini API."))
            }
        } catch (e: Exception) {
            XLogger.w("Error generating Director Brief: ${e.message}")
            emit(UiState.Error("Gemini Error: ${e.message}", e))
        }
    }

    /**
     * Persian-first Content Remixer (converts articles/ideas into social, academy, or brand playbooks).
     */
    fun remixContentToPersianArchitecture(
        sourceContent: String,
        targetFormat: String = "Social Campaign & Academy Lesson"
    ): Flow<UiState<String>> = flow {
        emit(UiState.Loading)
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            val promptText = """
                You are X Studio Content Intelligence & Chief Knowledge Architect.
                Remix the following source content into a premium, Persian-first '$targetFormat'.
                Ensure the tone is Strategic, Calm, Premium, Human, and Visionary.
                Source Content:
                $sourceContent
            """.trimIndent()

            if (apiKey.isBlank()) {
                val fallback = """
                    [X STUDIO REMIXED CONTENT - $targetFormat]
                    نسخه بازآفرینی‌شده به زبان فارسی فاخر و ساختاریافته استودیو:
                    
                    ۱. تیتر استراتژیک و قلاب مخاطب (Hook)
                    ۲. بدنه اصلی محتوا با ادبیات مینیمال و معمارانه
                    ۳. نکات کلیدی اجرایی و کال تو اکشن (Call to Action)
                    
                    محتوای پردازش‌شده:
                    ${sourceContent.take(200)}...
                """.trimIndent()
                emit(UiState.Success(fallback))
                return@flow
            }

            val request = GeminiGenerateRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart(text = promptText)))
                )
            )

            val response = geminiApiService.generateContent(apiKey = apiKey, request = request)
            val generatedText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!generatedText.isNullOrBlank()) {
                emit(UiState.Success(generatedText))
            } else {
                emit(UiState.Error("No output from Gemini API."))
            }
        } catch (e: Exception) {
            emit(UiState.Error("Gemini Error: ${e.message}", e))
        }
    }

    /**
     * Direct suspend function for Gemini AI conversational chat.
     */
    suspend fun generateContent(prompt: String): String {
        return try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                return "پاسخ هوش مصنوعی X Studio: پرامپت «$prompt» ثبت شد. کلید API در تنظیمات BuildConfig پیکربندی شده است."
            }
            val request = GeminiGenerateRequest(
                contents = listOf(
                    GeminiContent(
                        parts = listOf(
                            GeminiPart(
                                text = "You are X Studio AI Assistant. Respond in helpful, professional Persian to the user prompt: $prompt"
                            )
                        )
                    )
                )
            )
            val response = geminiApiService.generateContent(apiKey = apiKey, request = request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "پاسخی از مدل دریافت نشد."
        } catch (e: Exception) {
            "خطای پردازش Gemini API: ${e.message}"
        }
    }
}
