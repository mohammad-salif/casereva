package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Log
import com.example.model.AiReviewResult
import com.example.model.ChallengeCard
import com.example.model.ReviewOutcome
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class AiReviewerRepository(private val context: Context) {

    private val reviewSchema = Schema.obj(
        properties = mapOf(
            "outcome" to Schema.enumeration(
                listOf("APPROVED", "NEEDS_IMPROVEMENT", "UNABLE_TO_ASSESS"),
                description = "Strict grading outcome against the architectural brief and deliverables."
            ),
            "summary" to Schema.string(
                description = "Warm, specific studio critique citing real strengths/design decisions observed first, then concrete spatial or technical improvements."
            ),
            "checklist_feedback" to Schema.array(
                Schema.string(),
                description = "Short item-by-item observations referencing specific architectural decisions."
            ),
            "missing_elements" to Schema.array(
                Schema.string(),
                description = "Concrete incomplete or absent deliverables if outcome is NEEDS_IMPROVEMENT or UNABLE_TO_ASSESS."
            ),
            "next_action" to Schema.string(
                description = "One actionable next architectural step."
            )
        )
    )

    suspend fun reviewChallengeSubmission(
        card: ChallengeCard,
        checkedIndices: Set<Int>,
        notes: String,
        competitionBrief: String,
        selectedSeasonTitle: String?,
        attachmentUri: Uri?,
        fallbackBitmap: Bitmap? = null
    ): Result<AiReviewResult> = withContext(Dispatchers.IO) {
        try {
            val loaded = loadSubmissionArtifact(attachmentUri, fallbackBitmap)
            if (loaded == null && notes.trim().length < 25) {
                return@withContext Result.success(
                    AiReviewResult(
                        outcome = ReviewOutcome.UNABLE_TO_ASSESS,
                        summary = "No legible drawing, photograph, PDF, or architectural rationale was provided yet.",
                        checklistFeedback = emptyList(),
                        missingElements = listOf(
                            "Attach an image or PDF of your ${card.requiredOutput}",
                            "Include concise architectural notes explaining your spatial intent"
                        ),
                        nextAction = "Upload a clear photo, scan, or PDF (or complete your notes) and submit again."
                    )
                )
            }

            val promptText = buildString {
                appendLine("You are the CASAREVA Senior Architecture Studio Mentor evaluating a student/architect's deliberate-practice submission.")
                appendLine("Territory ${card.deckId}, Challenge ${card.number}: ${card.title}")
                appendLine("Objective: ${card.objective}")
                appendLine("Task: ${card.brief}")
                if (competitionBrief.isNotBlank()) {
                    appendLine("Active Competition Brief: $competitionBrief")
                }
                if (!selectedSeasonTitle.isNullOrBlank()) {
                    appendLine("Active Constraint Season: $selectedSeasonTitle")
                }
                appendLine("Required Deliverables: ${card.requiredOutput}")
                appendLine("Checklist items:")
                card.checklist.forEachIndexed { idx, item ->
                    val mark = if (idx in checkedIndices) "[checked by user]" else "[unchecked]"
                    appendLine("${idx + 1}. $item $mark")
                }
                appendLine("Architect's studio notes: ${notes.ifBlank { "(none provided)" }}")
                appendLine()
                appendLine("Evaluation rules:")
                appendLine("- Always begin the summary by recognizing concrete strengths, spatial logic, or architectural decisions visible in the work.")
                appendLine("- Then offer specific constructive critique (e.g., circulation hierarchy, section clarity, daylight strategy, proportion, structural logic).")
                appendLine("- Return APPROVED only if the attached visual/document or substantive architectural submission genuinely satisfies the core deliverables and spatial objective.")
                appendLine("- Return NEEDS_IMPROVEMENT if visible work is partial, rushed, or missing required diagrams/sections; list missing elements honestly.")
                appendLine("- Return UNABLE_TO_ASSESS if the attachment is blurry, unrelated to architecture, blank, or unreadable.")
            }

            val inputContent = content {
                loaded?.bitmap?.let { image(it) }
                if (loaded?.rawBytes != null && loaded.mimeType != null) {
                    inlineData(loaded.rawBytes, loaded.mimeType)
                }
                text(promptText)
            }

            val responseText = generateStructuredReview(inputContent)
            if (responseText.isNullOrBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("AI Review Pending — empty response from studio reviewer. Your draft is saved safely.")
                )
            }
            Result.success(parseReviewJson(responseText))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI submission review failed", e)
            Result.failure(
                Exception("AI Review Pending / Unavailable — draft saved safely (${e.localizedMessage ?: "connection error"}). Retry when connected.")
            )
        }
    }

    suspend fun reviewMilestoneDefense(
        approvedCards: Int,
        territoriesCovered: Int,
        studiosCompleted: Int,
        bloomedFlowers: Int,
        defenseNotes: String
    ): Result<AiReviewResult> = withContext(Dispatchers.IO) {
        try {
            if (defenseNotes.trim().length < 40) {
                return@withContext Result.success(
                    AiReviewResult(
                        outcome = ReviewOutcome.UNABLE_TO_ASSESS,
                        summary = "Write a concise architectural synthesis explaining your design methodology across the 7 territories before requesting Stage 1 assessment.",
                        checklistFeedback = emptyList(),
                        missingElements = listOf("Written architectural synthesis (at least 40 characters)"),
                        nextAction = "Summarize your key spatial lesson and design stance, then submit."
                    )
                )
            }
            val promptText = buildString {
                appendLine("You are the CASAREVA Stage 1 Assessment Jury reviewing readiness for CASAREVA Level 2: The WAF Studio.")
                appendLine("Candidate Telemetry: $approvedCards approved challenges across $territoriesCovered/7 territories, $studiosCompleted Master Studios, $bloomedFlowers bloomed composition flowers.")
                appendLine("Candidate Architectural Defense:")
                appendLine(defenseNotes)
                appendLine()
                appendLine("Rules:")
                appendLine("- Approve ONLY if telemetry shows solid Stage 1 completion (>=7 approved cards across >=4 territories, >=1 Master Studio, >=7 flowers) AND the architectural synthesis demonstrates coherent spatial thinking.")
                appendLine("- Otherwise return NEEDS_IMPROVEMENT, recognize their strongest progress, and clearly specify what Stage 1 criteria or architectural reasoning still needs work.")
            }
            val responseText = generateStructuredReview(content { text(promptText) })
            if (responseText.isNullOrBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Assessment AI Pending — your defense notes are preserved safely.")
                )
            }
            Result.success(parseReviewJson(responseText))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Milestone defense review failed", e)
            Result.failure(
                Exception("AI Assessment Pending / Unavailable — your notes are saved safely (${e.localizedMessage ?: "connection error"}). Retry when connected.")
            )
        }
    }

    private suspend fun generateStructuredReview(inputContent: com.google.firebase.ai.type.Content): String? {
        val ai = Firebase.ai(backend = GenerativeBackend.googleAI())
        return try {
            val primaryModel = ai.generativeModel(
                modelName = PRIMARY_MODEL,
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = reviewSchema
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.LOW
                    }
                }
            )
            withTimeout(25_000L) {
                primaryModel.generateContent(inputContent).text
            }
        } catch (primaryErr: Exception) {
            if (primaryErr is CancellationException) throw primaryErr
            Log.w(TAG, "Primary model failed (${primaryErr.message}), falling back to $FALLBACK_MODEL")
            val fallbackModel = ai.generativeModel(
                modelName = FALLBACK_MODEL,
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = reviewSchema
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.MINIMAL
                    }
                }
            )
            withTimeout(35_000L) {
                fallbackModel.generateContent(inputContent).text
            }
        }
    }

    private fun parseReviewJson(raw: String): AiReviewResult {
        val json = JSONObject(raw)
        val outcome = when (json.optString("outcome").uppercase()) {
            "APPROVED" -> ReviewOutcome.APPROVED
            "NEEDS_IMPROVEMENT" -> ReviewOutcome.NEEDS_IMPROVEMENT
            else -> ReviewOutcome.UNABLE_TO_ASSESS
        }
        val summary = json.optString("summary", "Review completed.")
        val checklistArr = json.optJSONArray("checklist_feedback")
        val checklistList = buildList {
            if (checklistArr != null) {
                for (i in 0 until checklistArr.length()) {
                    add(checklistArr.optString(i))
                }
            }
        }.filter { it.isNotBlank() }

        val missingArr = json.optJSONArray("missing_elements")
        val missingList = buildList {
            if (missingArr != null) {
                for (i in 0 until missingArr.length()) {
                    add(missingArr.optString(i))
                }
            }
        }.filter { it.isNotBlank() }

        val nextAction = json.optString("next_action", "Refine your diagrams and resubmit when ready.")
        return AiReviewResult(
            outcome = outcome,
            summary = summary,
            checklistFeedback = checklistList,
            missingElements = missingList,
            nextAction = nextAction
        )
    }

    private data class LoadedArtifact(
        val bitmap: Bitmap? = null,
        val rawBytes: ByteArray? = null,
        val mimeType: String? = null
    )

    private fun loadSubmissionArtifact(uri: Uri?, fallbackBitmap: Bitmap?): LoadedArtifact? {
        if (fallbackBitmap != null) {
            return LoadedArtifact(bitmap = downscaleBitmap(fallbackBitmap))
        }
        if (uri == null) return null
        val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
        return if (mime.startsWith("image/")) {
            val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val src = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                    val maxDim = maxOf(info.size.width, info.size.height)
                    if (maxDim > 1280) {
                        val sample = (maxDim / 1280).coerceAtLeast(1)
                        decoder.setTargetSampleSize(sample)
                    }
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            }
            bmp?.let { LoadedArtifact(bitmap = downscaleBitmap(it)) }
        } else {
            val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                val raw = stream.readBytes()
                if (raw.size <= 4 * 1024 * 1024) raw else null
            }
            bytes?.let { LoadedArtifact(rawBytes = it, mimeType = mime) }
        }
    }

    private fun downscaleBitmap(bmp: Bitmap, maxDim: Int = 1280): Bitmap {
        val w = bmp.width
        val h = bmp.height
        if (w <= maxDim && h <= maxDim) return bmp
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        return Bitmap.createScaledBitmap(
            bmp,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true
        )
    }

    companion object {
        private const val TAG = "AiReviewerRepo"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
    }
}
