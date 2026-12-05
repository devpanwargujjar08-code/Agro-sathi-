package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import com.google.firebase.ai.type.thinkingConfig

private const val TAG = "CropDoctorRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class CropDiagnosisResult(
    val cropName: String,
    val diseaseName: String,
    val confidence: String,
    val severity: String,
    val symptomsHinglish: String,
    val organicTreatment: String,
    val chemicalTreatment: String,
    val preventionTips: String
)

class CropDoctorRepository {

    private val diagnosisSchema = Schema.obj(
        properties = mapOf(
            "cropName" to Schema.string(description = "Identified crop name in English/Hindi"),
            "diseaseName" to Schema.string(description = "Disease, pest, or nutrient deficiency name"),
            "confidence" to Schema.string(description = "Confidence level such as High, Medium, or Low"),
            "severity" to Schema.string(description = "Severity: Mild, Moderate, or Severe"),
            "symptomsHinglish" to Schema.string(description = "Clear explanation of observed symptoms in easy Hinglish"),
            "organicTreatment" to Schema.string(description = "Organic/Desi treatment steps in Hinglish"),
            "chemicalTreatment" to Schema.string(description = "Recommended safe fungicide/pesticide/fertilizer dosage in Hinglish"),
            "preventionTips" to Schema.string(description = "Future prevention tips for Indian farmers and agro students in Hinglish")
        )
    )

    private fun diagnosisConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = diagnosisSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = diagnosisConfig(ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "You are Dr. Kisan AI, an expert Indian agricultural scientist and plant pathologist helping Indian agriculture students and farmers. " +
                    "Analyze crop symptoms or leaf photos accurately and respond in clear, helpful Hinglish (Hindi written in English script) with practical Indian dosage recommendations."
                )
            }
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = diagnosisConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "You are Dr. Kisan AI, an expert Indian agricultural scientist and plant pathologist helping Indian agriculture students and farmers. " +
                    "Analyze crop symptoms or leaf photos accurately and respond in clear, helpful Hinglish (Hindi written in English script) with practical Indian dosage recommendations."
                )
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun diagnoseCrop(
        cropHint: String,
        symptomsText: String,
        imageBitmap: Bitmap?
    ): CropDiagnosisResult {
        val promptContent = content {
            if (imageBitmap != null) {
                image(imageBitmap)
            }
            text(
                buildString {
                    append("Analyze this crop health issue.\n")
                    if (cropHint.isNotBlank()) {
                        append("Crop mentioned: $cropHint.\n")
                    }
                    if (symptomsText.isNotBlank()) {
                        append("Symptoms described by student/farmer: $symptomsText.\n")
                    } else {
                        append("Analyze the uploaded plant/leaf photo carefully.\n")
                    }
                    append("Give accurate diagnosis, organic treatment, chemical dosage per liter/acre, and prevention tips in simple Hinglish.")
                }
            )
        }

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI model returned an empty response.")
        }

        val json = JSONObject(jsonString)
        return CropDiagnosisResult(
            cropName = json.optString("cropName", cropHint.ifBlank { "Crop" }),
            diseaseName = json.optString("diseaseName", "Unknown Condition"),
            confidence = json.optString("confidence", "Medium"),
            severity = json.optString("severity", "Moderate"),
            symptomsHinglish = json.optString("symptomsHinglish", ""),
            organicTreatment = json.optString("organicTreatment", ""),
            chemicalTreatment = json.optString("chemicalTreatment", ""),
            preventionTips = json.optString("preventionTips", "")
        )
    }
}
