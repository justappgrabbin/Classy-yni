package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.RewardAiRepository
import com.example.data.ai.RewardPlanResult
import com.example.data.onet.OnetKnowledgeGraph
import com.example.data.onet.OnetNode
import com.example.data.onet.ResonanceMatch
import com.example.data.repo.YouniverseRepository
import com.example.model.CultivationCategory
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
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface RewardGenState {
    data object Idle : RewardGenState
    data object Loading : RewardGenState
    data class Success(val sessionId: String, val plan: RewardPlanResult) : RewardGenState
    data class Error(val message: String) : RewardGenState
}

sealed interface LabAiState {
    data object Idle : LabAiState
    data class Loading(val labId: String) : LabAiState
    data class Error(val message: String) : LabAiState
}

class YouniverseViewModel(
    private val repository: YouniverseRepository,
    private val aiRepository: RewardAiRepository,
    val currentUserId: String,
    private val defaultDisplayName: String,
    private val initialDraftProfile: UserProfile? = null,
    private val initialDraftGarden: List<CultivationItem> = emptyList()
) : ViewModel() {

    private companion object {
        const val TAG = "YouniverseVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    private fun <T> Flow<T>.toUiState(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackError, rootError)
                emit(UiState.Error(rootError.message ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val profileState: StateFlow<UiState<UserProfile>> =
        repository.observeUserProfile(currentUserId)
            .map { existing ->
                existing ?: UserProfile(
                    userId = currentUserId,
                    displayName = initialDraftProfile?.displayName?.ifBlank { defaultDisplayName }
                        ?: defaultDisplayName.ifBlank { "Explorer" },
                    hdType = initialDraftProfile?.hdType ?: HdType.GENERATOR.label,
                    authority = initialDraftProfile?.authority ?: "Sacral",
                    profileLine = initialDraftProfile?.profileLine ?: "4/6",
                    definedCenters = initialDraftProfile?.definedCenters ?: listOf("Sacral", "G", "Throat"),
                    skillsHave = initialDraftProfile?.skillsHave ?: listOf("Active Listening", "Rapid Prototyping"),
                    skillsSeeking = initialDraftProfile?.skillsSeeking ?: listOf("Systems Evaluation", "Botanical Printmaking"),
                    interests = initialDraftProfile?.interests ?: listOf("Investigative", "Artistic"),
                    twinObjective = initialDraftProfile?.twinObjective
                        ?: "Discover craft & co-builders aligned with my design"
                )
            }
            .toUiState("Failed to load profile")

    val cultivationState: StateFlow<UiState<List<CultivationItem>>> =
        repository.observeCultivationItems(currentUserId)
            .toUiState("Failed to load Cultivation Garden")

    val rewardSessionsState: StateFlow<UiState<List<RewardSession>>> =
        repository.observeRewardSessions(currentUserId)
            .toUiState("Failed to load ReWARD sessions")

    val experimentsState: StateFlow<UiState<List<LivingExperiment>>> =
        repository.observeExperiments(currentUserId)
            .toUiState("Failed to load Living Experiment logs")

    val sharedDiscoveriesState: StateFlow<UiState<List<SharedDiscovery>>> =
        repository.observeSharedDiscoveries()
            .toUiState("Failed to load shared discoveries")

    val exchangePostsState: StateFlow<UiState<List<ExchangePost>>> =
        repository.observeExchangePosts()
            .toUiState("Failed to load The Exchange")

    val resonanceMatchesState: StateFlow<UiState<List<ResonanceMatch>>> =
        combine(profileState, exchangePostsState) { pState, eState ->
            when {
                eState is UiState.Error -> UiState.Error(eState.message)
                pState is UiState.Error -> UiState.Error(pState.message)
                pState is UiState.Success && eState is UiState.Success ->
                    UiState.Success(OnetKnowledgeGraph.scoreResonance(pState.data, eState.data))
                else -> UiState.Loading
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val relationshipLabsState: StateFlow<UiState<List<RelationshipLab>>> =
        repository.observeRelationshipLabs(currentUserId)
            .toUiState("Failed to load Relationship Laboratory")

    val socialEventsState: StateFlow<UiState<List<SocialEvent>>> =
        repository.observeSocialEvents()
            .toUiState("Failed to load Social Experiences")

    private val _rewardGenState = MutableStateFlow<RewardGenState>(RewardGenState.Idle)
    val rewardGenState: StateFlow<RewardGenState> = _rewardGenState.asStateFlow()

    private val _labAiState = MutableStateFlow<LabAiState>(LabAiState.Idle)
    val labAiState: StateFlow<LabAiState> = _labAiState.asStateFlow()

    init {
        viewModelScope.launch {
            var seeded = false
            repository.observeUserProfile(currentUserId)
                .catch { e ->
                    if (e is CancellationException) throw e
                }
                .collect { profile ->
                    if (profile == null && !seeded) {
                        seeded = true
                        val draft = initialDraftProfile
                        repository.ensureOrSaveUserProfile(
                            displayName = draft?.displayName?.ifBlank { defaultDisplayName }
                                ?: defaultDisplayName.ifBlank { "Explorer" },
                            hdType = draft?.hdType ?: HdType.GENERATOR.label,
                            authority = draft?.authority ?: "Sacral",
                            profileLine = draft?.profileLine ?: "4/6",
                            definedCenters = draft?.definedCenters ?: listOf("Sacral", "G", "Throat"),
                            skillsHave = draft?.skillsHave ?: listOf("Active Listening", "Rapid Prototyping"),
                            skillsSeeking = draft?.skillsSeeking ?: listOf("Systems Evaluation", "Botanical Printmaking"),
                            interests = draft?.interests ?: listOf("Investigative", "Artistic"),
                            twinObjective = draft?.twinObjective
                                ?: "Discover craft & co-builders aligned with my design"
                        )
                        initialDraftGarden.forEach { item ->
                            repository.addCultivationItem(
                                title = item.title,
                                category = item.category,
                                woopWish = item.woopWish,
                                woopOutcome = item.woopOutcome,
                                woopObstacle = item.woopObstacle,
                                ifThenPlan = item.ifThenPlan,
                                onetCode = item.onetCode,
                                growthStage = item.growthStage.toInt()
                            )
                        }
                    }
                }
        }
    }

    private fun currentProfileOrDefault(): UserProfile =
        (profileState.value as? UiState.Success)?.data ?: UserProfile(
            userId = currentUserId,
            displayName = defaultDisplayName.ifBlank { "Explorer" }
        )

    fun saveProfile(
        displayName: String,
        hdType: String,
        authority: String,
        profileLine: String,
        definedCenters: List<String>,
        skillsHave: List<String>,
        skillsSeeking: List<String>,
        interests: List<String>,
        twinObjective: String
    ) {
        viewModelScope.launch {
            repository.ensureOrSaveUserProfile(
                displayName = displayName,
                hdType = hdType,
                authority = authority,
                profileLine = profileLine,
                definedCenters = definedCenters,
                skillsHave = skillsHave,
                skillsSeeking = skillsSeeking,
                interests = interests,
                twinObjective = twinObjective
            ).onSuccess {
                _events.tryEmit("Human Design & SkillMesh blueprint saved")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not save profile")
            }
        }
    }

    fun plantCultivationItem(
        title: String,
        category: CultivationCategory,
        woopWish: String? = null,
        woopOutcome: String? = null,
        woopObstacle: String? = null,
        ifThenPlan: String? = null,
        onetCode: String? = null
    ) {
        viewModelScope.launch {
            repository.addCultivationItem(
                title = title,
                category = category.name,
                woopWish = woopWish,
                woopOutcome = woopOutcome,
                woopObstacle = woopObstacle,
                ifThenPlan = ifThenPlan,
                onetCode = onetCode,
                growthStage = 1
            ).onSuccess {
                _events.tryEmit("Planted in your Cultivation Garden")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not plant item")
            }
        }
    }

    fun advanceCultivationStage(item: CultivationItem) {
        val next = (item.growthStage.toInt() + 1).coerceAtMost(4)
        viewModelScope.launch {
            repository.advanceCultivationStage(item.id, next)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteCultivationItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteCultivationItem(itemId)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun generateRewardExploration(goalPrompt: String) {
        val trimmed = goalPrompt.trim()
        if (trimmed.isEmpty()) {
            _events.tryEmit("Describe what you want to explore or build first")
            return
        }
        viewModelScope.launch {
            _rewardGenState.value = RewardGenState.Loading
            try {
                val profile = currentProfileOrDefault()
                val sessions = (rewardSessionsState.value as? UiState.Success)?.data.orEmpty()
                val posts = (exchangePostsState.value as? UiState.Success)?.data.orEmpty()
                val plan = aiRepository.generateRewardPlan(
                    goalPrompt = trimmed,
                    profile = profile,
                    pastSessions = sessions,
                    communityPosts = posts
                )
                val saveRes = repository.saveRewardSession(
                    goalPrompt = trimmed,
                    twinActivities = plan.twinActivities,
                    recommendedOnetPaths = plan.onetPaths,
                    recommendedComplements = plan.complementaryPartners,
                    ifThenPlan = plan.ifThenPlan,
                    mentalContrastObstacle = plan.mentalContrastObstacle
                )
                val sessionId = saveRes.getOrElse { "" }
                _rewardGenState.value = RewardGenState.Success(sessionId, plan)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "ReWARD generation timed out", e)
                _rewardGenState.value = RewardGenState.Error("ReWARD generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "ReWARD generation failed", e)
                _rewardGenState.value = RewardGenState.Error(e.localizedMessage ?: "ReWARD generation failed.")
            }
        }
    }

    fun rateRewardSession(sessionId: String, score: Int) {
        if (sessionId.isBlank()) return
        viewModelScope.launch {
            repository.rateRewardSession(sessionId, score)
                .onSuccess { _events.tryEmit("ReWARD feedback recorded ($score/5)") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not save rating") }
        }
    }

    fun plantOnetNode(node: OnetNode) {
        val profile = currentProfileOrDefault()
        val hdNote = node.hdLensNotes[HdType.fromLabel(profile.hdType)] ?: node.summary
        plantCultivationItem(
            title = "Explore ${node.title}",
            category = CultivationCategory.SKILL_SEED,
            woopWish = node.summary,
            woopOutcome = hdNote,
            ifThenPlan = node.starterIfThen,
            onetCode = node.code
        )
    }

    fun postToExchange(
        kind: ExchangeKind,
        title: String,
        description: String,
        skillTags: List<String>,
        onetDomain: String
    ) {
        val profile = currentProfileOrDefault()
        viewModelScope.launch {
            repository.addExchangePost(
                authorName = profile.displayName,
                authorHdType = profile.hdType,
                authorProfile = profile.profileLine,
                kind = kind,
                title = title,
                description = description,
                skillTags = skillTags,
                onetDomain = onetDomain
            ).onSuccess {
                _events.tryEmit("Published to The Exchange")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to publish post")
            }
        }
    }

    fun resonateExchangePost(postId: String) {
        viewModelScope.launch {
            repository.resonateExchangePost(postId)
                .onSuccess { _events.tryEmit("Resonance signal sent") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not send resonance") }
        }
    }

    fun logExperiment(
        hypothesis: String,
        hdLens: String,
        observation: String,
        outcomeTag: OutcomeTag,
        shareWithConsent: Boolean
    ) {
        val profile = currentProfileOrDefault()
        viewModelScope.launch {
            repository.addLivingExperiment(
                authorName = profile.displayName,
                authorHdType = profile.hdType,
                hypothesis = hypothesis,
                hdLens = hdLens,
                observation = observation,
                outcomeTag = outcomeTag,
                shareWithConsent = shareWithConsent
            ).onSuccess {
                _events.tryEmit(
                    if (shareWithConsent) "Logged & shared with consenting circle"
                    else "Saved to your private Living Experiment"
                )
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not save experiment")
            }
        }
    }

    fun resonateDiscovery(discoveryId: String) {
        viewModelScope.launch {
            repository.resonateDiscovery(discoveryId)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Action failed") }
        }
    }

    fun createRelationshipLab(
        title: String,
        partnerName: String,
        partnerHdType: String,
        situation: String,
        perspectiveA: String,
        perspectiveB: String
    ) {
        viewModelScope.launch {
            repository.addRelationshipLab(
                title = title,
                partnerName = partnerName,
                partnerHdType = partnerHdType,
                situation = situation,
                perspectiveA = perspectiveA,
                perspectiveB = perspectiveB
            ).onSuccess {
                _events.tryEmit("Relationship Lab session created")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not create session")
            }
        }
    }

    fun synthesizeRelationshipLab(lab: RelationshipLab, updatedPerspectiveB: String) {
        val profile = currentProfileOrDefault()
        viewModelScope.launch {
            _labAiState.value = LabAiState.Loading(lab.id)
            try {
                val result = aiRepository.synthesizeRelationshipBridge(
                    myName = profile.displayName,
                    myHdType = profile.hdType,
                    partnerName = lab.partnerName,
                    partnerHdType = lab.partnerHdType,
                    situation = lab.situation,
                    perspectiveA = lab.perspectiveA,
                    perspectiveB = updatedPerspectiveB
                )
                repository.updateRelationshipLabSynthesis(
                    labId = lab.id,
                    perspectiveB = updatedPerspectiveB,
                    bridgeAgreement = result.bridgeAgreement,
                    aiSynthesis = result.communicationRhythm
                ).onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "Failed to save synthesis")
                }
                _labAiState.value = LabAiState.Idle
            } catch (e: TimeoutCancellationException) {
                _labAiState.value = LabAiState.Error("Synthesis timed out. Try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Relationship synthesis failed", e)
                _labAiState.value = LabAiState.Error(e.localizedMessage ?: "Synthesis failed.")
            }
        }
    }

    fun hostSocialEvent(
        category: SocialCategory,
        title: String,
        description: String,
        whenWhere: String
    ) {
        val profile = currentProfileOrDefault()
        viewModelScope.launch {
            repository.addSocialEvent(
                hostName = profile.displayName,
                category = category,
                title = title,
                description = description,
                whenWhere = whenWhere
            ).onSuccess {
                _events.tryEmit("Social experience published")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not publish experience")
            }
        }
    }

    fun toggleRsvp(event: SocialEvent) {
        viewModelScope.launch {
            repository.toggleSocialEventRsvp(event.id, event.attendeeUids)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "RSVP failed") }
        }
    }
}
