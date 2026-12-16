package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class HdType(
    val label: String,
    val strategy: String,
    val defaultAuthority: String,
    val signature: String,
    val complementaryHint: String
) {
    GENERATOR(
        label = "Generator",
        strategy = "Wait to respond",
        defaultAuthority = "Sacral",
        signature = "Satisfaction",
        complementaryHint = "Resonates well with Projectors for strategic guidance and Manifestors for catalytic starts."
    ),
    MANIFESTING_GENERATOR(
        label = "Manifesting Generator",
        strategy = "Respond, then inform",
        defaultAuthority = "Sacral",
        signature = "Satisfaction",
        complementaryHint = "Thrives alongside Projectors who refine multi-threaded output and Generators who anchor craft."
    ),
    PROJECTOR(
        label = "Projector",
        strategy = "Wait for recognition & invitation",
        defaultAuthority = "Splenic",
        signature = "Success",
        complementaryHint = "Natural guide for Generators and Manifesting Generators who invite your systems perception."
    ),
    MANIFESTOR(
        label = "Manifestor",
        strategy = "Inform before acting",
        defaultAuthority = "Emotional",
        signature = "Peace",
        complementaryHint = "Catalyzes initiatives best with Generators who sustain execution after your spark."
    ),
    REFLECTOR(
        label = "Reflector",
        strategy = "Wait a lunar cycle for clarity",
        defaultAuthority = "Lunar",
        signature = "Surprise",
        complementaryHint = "Mirrors group health; brings rare objectivity to creative circles and collectives."
    );

    companion object {
        fun fromLabel(raw: String): HdType =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: GENERATOR
    }
}

enum class OutcomeTag(val label: String) {
    ALIGNED("Aligned"),
    FRICTION("Friction / Not-Self"),
    INSIGHT("New Pattern"),
    OPEN("Still Observing");

    companion object {
        fun fromRaw(raw: String): OutcomeTag =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

enum class CultivationCategory(val label: String) {
    INTENTION("Implementation Intention"),
    SKILL_SEED("Skill Seed"),
    EXPERIMENT("Experiment Thread"),
    ACCOMPLISHMENT("Accomplishment"),
    REWARD_QUEST("ReWARD Quest");

    companion object {
        fun fromRaw(raw: String): CultivationCategory =
            entries.firstOrNull { it.name == raw } ?: INTENTION
    }
}

enum class ExchangeKind(val label: String) {
    NEED("Need"),
    OFFER("Offer"),
    LEARN("Want to Learn"),
    APPRENTICESHIP("Apprenticeship");

    companion object {
        fun fromRaw(raw: String): ExchangeKind =
            entries.firstOrNull { it.name == raw } ?: OFFER
    }
}

enum class SocialCategory(val label: String) {
    CONCERT("Concert"),
    WORKSHOP("Workshop"),
    GAME("Game Night"),
    COLLAB_ART("Collaborative Art"),
    STUDY_CIRCLE("Study Circle"),
    GATHERING("Gathering");

    companion object {
        fun fromRaw(raw: String): SocialCategory =
            entries.firstOrNull { it.name == raw } ?: GATHERING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val hdType: String = HdType.GENERATOR.label,
    val authority: String = "Sacral",
    val profileLine: String = "4/6",
    val definedCenters: List<String> = listOf("Sacral", "G", "Throat"),
    val skillsHave: List<String> = emptyList(),
    val skillsSeeking: List<String> = emptyList(),
    val interests: List<String> = listOf("Investigative", "Artistic"),
    val twinObjective: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "displayName" to displayName.take(60).ifBlank { "Explorer" },
        "hdType" to hdType,
        "authority" to authority.take(40).ifBlank { "Sacral" },
        "profileLine" to profileLine.take(20).ifBlank { "4/6" },
        "definedCenters" to definedCenters.take(9),
        "skillsHave" to skillsHave.take(12),
        "skillsSeeking" to skillsSeeking.take(12),
        "interests" to interests.take(12),
        "twinObjective" to twinObjective.take(240),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class LivingExperiment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val hypothesis: String = "",
    val hdLens: String = "",
    val observation: String = "",
    val outcomeTag: String = OutcomeTag.OPEN.name,
    val consentShared: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CultivationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = CultivationCategory.INTENTION.name,
    val woopWish: String? = null,
    val woopOutcome: String? = null,
    val woopObstacle: String? = null,
    val ifThenPlan: String? = null,
    val onetCode: String? = null,
    val growthStage: Long = 1L,
    val rewardHelpfulness: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun stageLabel(): String = when (growthStage.toInt()) {
        1 -> "Seed"
        2 -> "Sprout"
        3 -> "Bloom"
        else -> "Harvest"
    }
}

@Keep
@IgnoreExtraProperties
data class RewardSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val goalPrompt: String = "",
    val twinActivities: List<String> = emptyList(),
    val recommendedOnetPaths: List<String> = emptyList(),
    val recommendedComplements: String = "",
    val ifThenPlan: String = "",
    val mentalContrastObstacle: String = "",
    val helpfulnessScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExchangePost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val authorHdType: String = HdType.GENERATOR.label,
    val authorProfile: String = "4/6",
    val kind: String = ExchangeKind.OFFER.name,
    val title: String = "",
    val description: String = "",
    val skillTags: List<String> = emptyList(),
    val onetDomain: String = "",
    val visibility: String = "COMMUNITY",
    val participantCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SharedDiscovery(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val authorHdType: String = HdType.GENERATOR.label,
    val hdLens: String = "",
    val hypothesis: String = "",
    val insight: String = "",
    val outcomeTag: String = OutcomeTag.INSIGHT.name,
    val visibility: String = "COMMUNITY",
    val resonanceCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RelationshipLab(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val partnerName: String = "",
    val partnerHdType: String = HdType.GENERATOR.label,
    val situation: String = "",
    val perspectiveA: String = "",
    val perspectiveB: String = "",
    val bridgeAgreement: String = "",
    val aiSynthesis: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SocialEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val hostName: String = "",
    val category: String = SocialCategory.GATHERING.name,
    val title: String = "",
    val description: String = "",
    val whenWhere: String = "",
    val visibility: String = "COMMUNITY",
    val attendeeUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
