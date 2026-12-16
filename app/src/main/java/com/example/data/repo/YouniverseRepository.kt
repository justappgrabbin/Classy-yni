package com.example.data.repo

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.CultivationItem
import com.example.model.ExchangeKind
import com.example.model.ExchangePost
import com.example.model.HdType
import com.example.model.LivingExperiment
import com.example.model.OutcomeTag
import com.example.model.RelationshipLab
import com.example.model.RewardSession
import com.example.model.SharedDiscovery
import com.example.model.SocialCategory
import com.example.model.SocialEvent
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class YouniverseRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.handleSnapshotErrors(uid: String, operation: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, operation, path)
            }
            throw error
        }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Profile stream mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .handleSnapshotErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun ensureOrSaveUserProfile(
        displayName: String,
        hdType: String,
        authority: String,
        profileLine: String,
        definedCenters: List<String>,
        skillsHave: List<String>,
        skillsSeeking: List<String>,
        interests: List<String>,
        twinObjective: String
    ): Result<Unit> {
        val uidSnapshot = auth.currentUser?.uid
        val path = "users/${uidSnapshot ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val cleanName = displayName.trim().take(60).ifBlank { "Explorer" }
            val cleanType = HdType.fromLabel(hdType).label
            val cleanAuth = authority.trim().take(40).ifBlank { "Sacral" }
            val cleanLine = profileLine.trim().take(20).ifBlank { "4/6" }
            val cleanCenters = definedCenters.map { it.trim() }.filter { it.isNotEmpty() }.take(9)
            val cleanHave = skillsHave.map { it.trim() }.filter { it.isNotEmpty() }.take(12)
            val cleanSeeking = skillsSeeking.map { it.trim() }.filter { it.isNotEmpty() }.take(12)
            val cleanInterests = interests.map { it.trim() }.filter { it.isNotEmpty() }.take(12)
            val cleanObj = twinObjective.trim().take(240)

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "hdType" to cleanType,
                        "authority" to cleanAuth,
                        "profileLine" to cleanLine,
                        "definedCenters" to cleanCenters,
                        "skillsHave" to cleanHave,
                        "skillsSeeking" to cleanSeeking,
                        "interests" to cleanInterests,
                        "twinObjective" to cleanObj,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = UserProfile(
                    displayName = cleanName,
                    hdType = cleanType,
                    authority = cleanAuth,
                    profileLine = cleanLine,
                    definedCenters = cleanCenters,
                    skillsHave = cleanHave,
                    skillsSeeking = cleanSeeking,
                    interests = cleanInterests,
                    twinObjective = cleanObj
                ).toCreateMap(uid)
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Cultivation Garden ---

    fun observeCultivationItems(userId: String): Flow<List<CultivationItem>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/cultivation_items"
        emitAll(
            db.collection("users").document(uid).collection("cultivation_items")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CultivationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun addCultivationItem(
        title: String,
        category: String,
        woopWish: String? = null,
        woopOutcome: String? = null,
        woopObstacle: String? = null,
        ifThenPlan: String? = null,
        onetCode: String? = null,
        growthStage: Int = 1
    ): Result<Unit> {
        val uidSnapshot = auth.currentUser?.uid
        val path = "users/${uidSnapshot ?: "unauthenticated"}/cultivation_items"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            require(cleanTitle.isNotEmpty()) { "Title cannot be empty" }
            val docRef = db.collection("users").document(uid).collection("cultivation_items").document()
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "category" to category,
                "woopWish" to woopWish?.trim()?.take(300)?.ifBlank { null },
                "woopOutcome" to woopOutcome?.trim()?.take(300)?.ifBlank { null },
                "woopObstacle" to woopObstacle?.trim()?.take(300)?.ifBlank { null },
                "ifThenPlan" to ifThenPlan?.trim()?.take(400)?.ifBlank { null },
                "onetCode" to onetCode?.trim()?.take(30)?.ifBlank { null },
                "growthStage" to growthStage.coerceIn(1, 4).toLong(),
                "rewardHelpfulness" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun advanceCultivationStage(itemId: String, nextStage: Int): Result<Unit> {
        val uidSnapshot = auth.currentUser?.uid
        val path = "users/${uidSnapshot ?: "unauthenticated"}/cultivation_items/$itemId"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank())
            db.collection("users").document(uid).collection("cultivation_items").document(itemId)
                .update(
                    mapOf(
                        "growthStage" to nextStage.coerceIn(1, 4).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCultivationItem(itemId: String): Result<Unit> {
        val uidSnapshot = auth.currentUser?.uid
        val path = "users/${uidSnapshot ?: "unauthenticated"}/cultivation_items/$itemId"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("cultivation_items").document(itemId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ReWARD Sessions ---

    fun observeRewardSessions(userId: String): Flow<List<RewardSession>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/reward_sessions"
        emitAll(
            db.collection("users").document(uid).collection("reward_sessions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RewardSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveRewardSession(
        goalPrompt: String,
        twinActivities: List<String>,
        recommendedOnetPaths: List<String>,
        recommendedComplements: String,
        ifThenPlan: String,
        mentalContrastObstacle: String
    ): Result<String> {
        val uidSnapshot = auth.currentUser?.uid
        val path = "users/${uidSnapshot ?: "unauthenticated"}/reward_sessions"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("reward_sessions").document()
            val payload = mapOf(
                "userId" to uid,
                "goalPrompt" to goalPrompt.trim().take(400).ifBlank { "Explore next path" },
                "twinActivities" to twinActivities.map { it.trim().take(180) }.filter { it.isNotEmpty() }.take(8),
                "recommendedOnetPaths" to recommendedOnetPaths.map { it.trim().take(120) }.filter { it.isNotEmpty() }.take(6),
                "recommendedComplements" to recommendedComplements.trim().take(600),
                "ifThenPlan" to ifThenPlan.trim().take(500),
                "mentalContrastObstacle" to mentalContrastObstacle.trim().take(400),
                "helpfulnessScore" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun rateRewardSession(sessionId: String, score: Int): Result<Unit> {
        val uidSnapshot = auth.currentUser?.uid
        val path = "users/${uidSnapshot ?: "unauthenticated"}/reward_sessions/$sessionId"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("reward_sessions").document(sessionId)
                .update(
                    mapOf(
                        "helpfulnessScore" to score.coerceIn(0, 5).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Living Experiment & Consented Shared Discoveries ---

    fun observeExperiments(userId: String): Flow<List<LivingExperiment>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/experiments"
        emitAll(
            db.collection("users").document(uid).collection("experiments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LivingExperiment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeSharedDiscoveries(): Flow<List<SharedDiscovery>> = flow {
        val uid = requireUserId()
        val path = "shared_discoveries"
        emitAll(
            db.collection("shared_discoveries")
                .whereEqualTo("visibility", "COMMUNITY")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SharedDiscovery::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun addLivingExperiment(
        authorName: String,
        authorHdType: String,
        hypothesis: String,
        hdLens: String,
        observation: String,
        outcomeTag: OutcomeTag,
        shareWithConsent: Boolean
    ): Result<Unit> {
        val uidSnapshot = auth.currentUser?.uid
        val path = "users/${uidSnapshot ?: "unauthenticated"}/experiments"
        return try {
            val uid = requireUserId()
            val cleanHyp = hypothesis.trim().take(200)
            val cleanLens = hdLens.trim().take(80).ifBlank { "Authority" }
            val cleanObs = observation.trim().take(1000)
            require(cleanHyp.isNotEmpty() && cleanObs.isNotEmpty()) { "Hypothesis and observation are required" }

            val docRef = db.collection("users").document(uid).collection("experiments").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "hypothesis" to cleanHyp,
                    "hdLens" to cleanLens,
                    "observation" to cleanObs,
                    "outcomeTag" to outcomeTag.name,
                    "consentShared" to shareWithConsent,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (shareWithConsent) {
                val shareRef = db.collection("shared_discoveries").document()
                shareRef.set(
                    mapOf(
                        "userId" to uid,
                        "authorName" to authorName.trim().take(60).ifBlank { "Explorer" },
                        "authorHdType" to authorHdType.trim().take(40).ifBlank { "Generator" },
                        "hdLens" to cleanLens,
                        "hypothesis" to cleanHyp,
                        "insight" to cleanObs.take(800),
                        "outcomeTag" to outcomeTag.name,
                        "visibility" to "COMMUNITY",
                        "resonanceCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun resonateDiscovery(discoveryId: String): Result<Unit> {
        val path = "shared_discoveries/$discoveryId"
        return try {
            requireUserId()
            db.collection("shared_discoveries").document(discoveryId)
                .update(
                    mapOf(
                        "resonanceCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- The Exchange & Apprenticeships ---

    fun observeExchangePosts(): Flow<List<ExchangePost>> = flow {
        val uid = requireUserId()
        val path = "exchange_posts"
        emitAll(
            db.collection("exchange_posts")
                .whereEqualTo("visibility", "COMMUNITY")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ExchangePost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun addExchangePost(
        authorName: String,
        authorHdType: String,
        authorProfile: String,
        kind: ExchangeKind,
        title: String,
        description: String,
        skillTags: List<String>,
        onetDomain: String
    ): Result<Unit> {
        val path = "exchange_posts"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            val cleanDesc = description.trim().take(800)
            require(cleanTitle.isNotEmpty() && cleanDesc.isNotEmpty()) { "Title and description are required" }

            val docRef = db.collection("exchange_posts").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "authorName" to authorName.trim().take(60).ifBlank { "Explorer" },
                    "authorHdType" to authorHdType.trim().take(40).ifBlank { "Generator" },
                    "authorProfile" to authorProfile.trim().take(20).ifBlank { "4/6" },
                    "kind" to kind.name,
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "skillTags" to skillTags.map { it.trim().take(40) }.filter { it.isNotEmpty() }.take(8),
                    "onetDomain" to onetDomain.trim().take(80).ifBlank { "Open Exploration" },
                    "visibility" to "COMMUNITY",
                    "participantCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun resonateExchangePost(postId: String): Result<Unit> {
        val path = "exchange_posts/$postId"
        return try {
            requireUserId()
            db.collection("exchange_posts").document(postId)
                .update(
                    mapOf(
                        "participantCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Relationship Laboratory ---

    fun observeRelationshipLabs(userId: String): Flow<List<RelationshipLab>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "relationship_labs"
        emitAll(
            db.collection("relationship_labs")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RelationshipLab::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun addRelationshipLab(
        title: String,
        partnerName: String,
        partnerHdType: String,
        situation: String,
        perspectiveA: String,
        perspectiveB: String,
        bridgeAgreement: String = "",
        aiSynthesis: String = ""
    ): Result<Unit> {
        val path = "relationship_labs"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            val cleanPartner = partnerName.trim().take(60).ifBlank { "Partner" }
            val cleanSituation = situation.trim().take(600)
            val cleanA = perspectiveA.trim().take(800)
            require(cleanTitle.isNotEmpty() && cleanSituation.isNotEmpty() && cleanA.isNotEmpty()) {
                "Title, situation, and your perspective are required"
            }

            val docRef = db.collection("relationship_labs").document()
            docRef.set(
                mapOf(
                    "ownerId" to uid,
                    "memberUids" to listOf(uid),
                    "title" to cleanTitle,
                    "partnerName" to cleanPartner,
                    "partnerHdType" to partnerHdType.trim().take(40).ifBlank { "Generator" },
                    "situation" to cleanSituation,
                    "perspectiveA" to cleanA,
                    "perspectiveB" to perspectiveB.trim().take(800),
                    "bridgeAgreement" to bridgeAgreement.trim().take(800),
                    "aiSynthesis" to aiSynthesis.trim().take(1200),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRelationshipLabSynthesis(
        labId: String,
        perspectiveB: String,
        bridgeAgreement: String,
        aiSynthesis: String
    ): Result<Unit> {
        val path = "relationship_labs/$labId"
        return try {
            requireUserId()
            db.collection("relationship_labs").document(labId)
                .update(
                    mapOf(
                        "perspectiveB" to perspectiveB.trim().take(800),
                        "bridgeAgreement" to bridgeAgreement.trim().take(800),
                        "aiSynthesis" to aiSynthesis.trim().take(1200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Social Experiences ---

    fun observeSocialEvents(): Flow<List<SocialEvent>> = flow {
        val uid = requireUserId()
        val path = "social_events"
        emitAll(
            db.collection("social_events")
                .whereEqualTo("visibility", "COMMUNITY")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SocialEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .handleSnapshotErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun addSocialEvent(
        hostName: String,
        category: SocialCategory,
        title: String,
        description: String,
        whenWhere: String
    ): Result<Unit> {
        val path = "social_events"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            val cleanDesc = description.trim().take(600)
            val cleanWhen = whenWhere.trim().take(160)
            require(cleanTitle.isNotEmpty() && cleanDesc.isNotEmpty() && cleanWhen.isNotEmpty()) {
                "Title, description, and schedule/location are required"
            }
            val docRef = db.collection("social_events").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "hostName" to hostName.trim().take(60).ifBlank { "Host" },
                    "category" to category.name,
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "whenWhere" to cleanWhen,
                    "visibility" to "COMMUNITY",
                    "attendeeUids" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSocialEventRsvp(eventId: String, currentAttendees: List<String>): Result<Unit> {
        val path = "social_events/$eventId"
        return try {
            val uid = requireUserId()
            val updated = if (uid in currentAttendees) {
                currentAttendees.filterNot { it == uid }
            } else {
                (currentAttendees + uid).distinct().take(50)
            }
            db.collection("social_events").document(eventId)
                .update(
                    mapOf(
                        "attendeeUids" to updated,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
