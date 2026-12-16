package com.example.data.ai

import android.util.Log
import com.example.data.onet.OnetKnowledgeGraph
import com.example.model.ExchangePost
import com.example.model.RewardSession
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "RewardAiRepo"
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

data class RewardPlanResult(
    val twinActivities: List<String>,
    val onetPaths: List<String>,
    val complementaryPartners: String,
    val mentalContrastObstacle: String,
    val ifThenPlan: String
)

data class LabBridgeResult(
    val communicationRhythm: String,
    val bridgeAgreement: String
)

class RewardAiRepository {

    private val rewardSchema = Schema.obj(
        properties = mapOf(
            "twinActivities" to Schema.array(
                items = Schema.string(),
                description = "3 to 4 concrete simulated or real-world twin activities tailored to the user's Human Design and goal"
            ),
            "onetPaths" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 relevant O*NET occupation/skill paths with O*NET code and title"
            ),
            "complementaryPartners" to Schema.string(
                description = "Who to collaborate with (complementary Human Design types and SkillMesh abilities)"
            ),
            "mentalContrastObstacle" to Schema.string(
                description = "Primary inner or practical obstacle identified via WOOP Mental Contrasting"
            ),
            "ifThenPlan" to Schema.string(
                description = "Concrete Implementation Intention formatted as 'If [cue/obstacle], then I will [specific action].'"
            )
        )
    )

    private val labBridgeSchema = Schema.obj(
        properties = mapOf(
            "communicationRhythm" to Schema.string(
                description = "Synthesis honoring both Person A and Person B's perspectives and Human Design types without erasing either"
            ),
            "bridgeAgreement" to Schema.string(
                description = "A concrete shared collaboration agreement both people can test this week"
            )
        )
    )

    private fun rewardConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = rewardSchema
        maxOutputTokens = 4096
        thinkingConfig = com.google.firebase.ai.type.thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun labConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = labBridgeSchema
        maxOutputTokens = 2048
        thinkingConfig = com.google.firebase.ai.type.thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryRewardModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = rewardConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackRewardModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = rewardConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryLabModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = labConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackLabModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = labConfig(ThinkingLevel.MINIMAL)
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
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateRewardPlan(
        goalPrompt: String,
        profile: UserProfile,
        pastSessions: List<RewardSession>,
        communityPosts: List<ExchangePost>
    ): RewardPlanResult {
        val relevantOnet = OnetKnowledgeGraph.recommendForProfile(profile, limit = 5)
            .joinToString("\n") { "- ${it.code} ${it.title} (${it.domain}): skills=${it.skills.joinToString()}" }

        val helpfulHistory = pastSessions
            .filter { it.helpfulnessScore >= 4 }
            .take(3)
            .joinToString("\n") { "- Goal: '${it.goalPrompt}' (rated ${it.helpfulnessScore}/5) -> helpful plan: ${it.ifThenPlan}" }
            .ifBlank { "No prior rated sessions yet." }

        val exchangeSnapshot = communityPosts
            .take(6)
            .joinToString("\n") { "- ${it.authorName} (${it.authorHdType}, ${it.kind}): ${it.title} [${it.skillTags.joinToString()}]" }
            .ifBlank { "Community exchange currently open for first postings." }

        val prompt = """
You are the ReWARD & SkillMesh engine inside YOU-N-I-VERSE, a self-cultivation social network built around Human Design, O*NET occupational/skill knowledge, Mental Contrasting (WOOP), and Implementation Intentions.

User Profile:
- Name: ${profile.displayName}
- Human Design Type: ${profile.hdType} (Authority: ${profile.authority}, Profile: ${profile.profileLine})
- Defined Centers: ${profile.definedCenters.joinToString()}
- Skills Demonstrated (SkillMesh): ${profile.skillsHave.joinToString().ifBlank { "Exploring" }}
- Skills Seeking: ${profile.skillsSeeking.joinToString().ifBlank { "Open discovery" }}
- Interests (RIASEC): ${profile.interests.joinToString()}

User's Objective / Prompt:
"$goalPrompt"

O*NET Knowledge Graph Candidates:
$relevantOnet

What previously helped this user (ReWARD feedback history):
$helpfulHistory

Active Community Exchange Offerings:
$exchangeSnapshot

Generate a practical, grounded, non-preachy action plan:
1. 3-4 specific activities for their Digital Twin & real-world testing (each concise, <= 140 chars).
2. 2-3 O*NET paths formatted like "11-9199.00 Cooperative Venture Founder — why it fits".
3. Who to partner with (complementary Human Design rhythm + specific SkillMesh skills).
4. One honest Mental Contrasting obstacle.
5. One crisp Implementation Intention ("If ..., then I will ...").
        """.trimIndent()

        val jsonText = runWithFallback(primaryRewardModel, fallbackRewardModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("ReWARD engine returned an empty response.")
        }

        val json = JSONObject(jsonText)
        val activitiesArr = json.optJSONArray("twinActivities")
        val activities = if (activitiesArr != null) {
            (0 until activitiesArr.length()).mapNotNull { idx ->
                activitiesArr.optString(idx).takeIf { it.isNotBlank() }
            }
        } else emptyList()

        val onetArr = json.optJSONArray("onetPaths")
        val onetPaths = if (onetArr != null) {
            (0 until onetArr.length()).mapNotNull { idx ->
                onetArr.optString(idx).takeIf { it.isNotBlank() }
            }
        } else emptyList()

        return RewardPlanResult(
            twinActivities = activities,
            onetPaths = onetPaths,
            complementaryPartners = json.optString("complementaryPartners"),
            mentalContrastObstacle = json.optString("mentalContrastObstacle"),
            ifThenPlan = json.optString("ifThenPlan")
        )
    }

    suspend fun synthesizeRelationshipBridge(
        myName: String,
        myHdType: String,
        partnerName: String,
        partnerHdType: String,
        situation: String,
        perspectiveA: String,
        perspectiveB: String
    ): LabBridgeResult {
        val prompt = """
You are facilitating a Relationship Laboratory session in YOU-N-I-VERSE.
Core rule: Keep BOTH Person A and Person B's perspectives intact and respected without taking sides or flattening disagreement.

Situation: $situation
Person A ($myName, $myHdType) perspective: "$perspectiveA"
Person B ($partnerName, $partnerHdType) perspective: "${perspectiveB.ifBlank { "Not yet entered — infer charitably as an open hypothesis to invite their voice." }}"

Provide:
1. communicationRhythm: How both Human Design rhythms experience this moment differently and why both views make sense (<= 450 chars).
2. bridgeAgreement: One concrete, reversible collaboration protocol they can test together (<= 260 chars).
        """.trimIndent()

        val jsonText = runWithFallback(primaryLabModel, fallbackLabModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Relationship synthesis returned an empty response.")
        }

        val json = JSONObject(jsonText)
        return LabBridgeResult(
            communicationRhythm = json.optString("communicationRhythm"),
            bridgeAgreement = json.optString("bridgeAgreement")
        )
    }
}
