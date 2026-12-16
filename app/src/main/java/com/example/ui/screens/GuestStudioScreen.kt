package com.example.ui.screens

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.ai.RewardAiRepository
import com.example.data.onet.OnetKnowledgeGraph
import com.example.data.onet.OnetNode
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.onGoogleSignInClicked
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
import com.example.ui.viewmodel.LabAiState
import com.example.ui.viewmodel.RewardGenState
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import java.util.UUID

private enum class GuestFacility(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    SANCTUARY("Garden", Icons.Filled.Spa, Icons.Outlined.Spa),
    EXPLORE("ReWARD", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    EXCHANGE("Exchange", Icons.Filled.Handshake, Icons.Outlined.Handshake),
    LABS("Labs", Icons.Filled.Biotech, Icons.Outlined.Biotech),
    GATHER("Gather", Icons.Filled.Celebration, Icons.Outlined.Celebration)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestStudioScreen(
    draftProfile: UserProfile,
    onUpdateDraftProfile: (UserProfile) -> Unit,
    draftGarden: List<CultivationItem>,
    onUpdateDraftGarden: (List<CultivationItem>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val aiRepository = remember { RewardAiRepository() }
    val snackbarHostState = remember { SnackbarHostState() }

    var activeFacility by rememberSaveable { mutableStateOf(GuestFacility.SANCTUARY) }
    var showSignInSheet by remember { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    var rewardGenState by remember { mutableStateOf<RewardGenState>(RewardGenState.Idle) }
    var draftExperiments by remember { mutableStateOf<List<LivingExperiment>>(emptyList()) }
    var draftLabs by remember { mutableStateOf<List<RelationshipLab>>(emptyList()) }
    var draftExchange by remember { mutableStateOf<List<ExchangePost>>(emptyList()) }
    var draftEvents by remember { mutableStateOf<List<SocialEvent>>(emptyList()) }
    var labAiState by remember { mutableStateOf<LabAiState>(LabAiState.Idle) }

    // Silent auto sign-in check on startup for returning users
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope
        )
    }

    BackHandler(enabled = activeFacility != GuestFacility.SANCTUARY) {
        activeFacility = GuestFacility.SANCTUARY
    }

    fun triggerSignInPrompt(reason: String? = null) {
        if (!reason.isNullOrBlank()) {
            scope.launch { snackbarHostState.showSnackbar(reason) }
        }
        showSignInSheet = true
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Exploring Locally",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Sign in with Google once you're ready to save & connect",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = { showSignInSheet = true },
                            modifier = Modifier.testTag("open_signin_banner_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Login,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Sign in")
                        }
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        GuestFacility.entries.forEach { facility ->
                            val selected = activeFacility == facility
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeFacility = facility },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) facility.selectedIcon else facility.unselectedIcon,
                                        contentDescription = facility.label
                                    )
                                },
                                label = { Text(facility.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        GuestFacility.entries.forEach { facility ->
                            val selected = activeFacility == facility
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeFacility = facility },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) facility.selectedIcon else facility.unselectedIcon,
                                        contentDescription = facility.label
                                    )
                                },
                                label = { Text(facility.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (activeFacility) {
                        GuestFacility.SANCTUARY -> SanctuaryScreen(
                            profileState = UiState.Success(draftProfile),
                            cultivationState = UiState.Success(draftGarden),
                            onSaveProfile = { name, type, auth, line, centers, have, seeking, interests, obj ->
                                onUpdateDraftProfile(
                                    draftProfile.copy(
                                        displayName = name.ifBlank { "Explorer" },
                                        hdType = type,
                                        authority = auth,
                                        profileLine = line,
                                        definedCenters = centers,
                                        skillsHave = have,
                                        skillsSeeking = seeking,
                                        interests = interests,
                                        twinObjective = obj
                                    )
                                )
                                scope.launch {
                                    snackbarHostState.showSnackbar("Draft saved locally — sign in to sync to cloud")
                                }
                            },
                            onPlantItem = { title, cat, wish, outcome, obstacle, ifThen ->
                                val item = CultivationItem(
                                    id = UUID.randomUUID().toString(),
                                    userId = "guest",
                                    title = title,
                                    category = cat.name,
                                    woopWish = wish,
                                    woopOutcome = outcome,
                                    woopObstacle = obstacle,
                                    ifThenPlan = ifThen,
                                    growthStage = 1L
                                )
                                onUpdateDraftGarden(listOf(item) + draftGarden)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Planted in local garden")
                                }
                            },
                            onAdvanceStage = { item ->
                                val next = (item.growthStage + 1L).coerceAtMost(4L)
                                onUpdateDraftGarden(
                                    draftGarden.map { if (it.id == item.id) it.copy(growthStage = next) else it }
                                )
                            },
                            onDeleteItem = { id ->
                                onUpdateDraftGarden(draftGarden.filterNot { it.id == id })
                            },
                            onOpenRewardStudio = { activeFacility = GuestFacility.EXPLORE },
                            onSignOut = { showSignInSheet = true }
                        )

                        GuestFacility.EXPLORE -> ExploreRewardScreen(
                            profileState = UiState.Success(draftProfile),
                            rewardGenState = rewardGenState,
                            rewardSessionsState = UiState.Success(emptyList<RewardSession>()),
                            onGenerateReward = { prompt ->
                                scope.launch {
                                    rewardGenState = RewardGenState.Loading
                                    try {
                                        val plan = aiRepository.generateRewardPlan(
                                            goalPrompt = prompt,
                                            profile = draftProfile,
                                            pastSessions = emptyList(),
                                            communityPosts = draftExchange
                                        )
                                        rewardGenState = RewardGenState.Success("", plan)
                                    } catch (e: TimeoutCancellationException) {
                                        rewardGenState = RewardGenState.Error("ReWARD generation timed out. Try again.")
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (e: Exception) {
                                        Log.e("GuestReWARD", "AI generation failed", e)
                                        rewardGenState = RewardGenState.Error(e.localizedMessage ?: "ReWARD failed.")
                                    }
                                }
                            },
                            onRateSession = { _, _ ->
                                triggerSignInPrompt("Sign in with Google to save ReWARD feedback across sessions.")
                            },
                            onPlantRewardPlan = { title, obstacle, ifThen ->
                                val item = CultivationItem(
                                    id = UUID.randomUUID().toString(),
                                    userId = "guest",
                                    title = title,
                                    category = CultivationCategory.REWARD_QUEST.name,
                                    woopObstacle = obstacle,
                                    ifThenPlan = ifThen,
                                    growthStage = 1L
                                )
                                onUpdateDraftGarden(listOf(item) + draftGarden)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Planted in local garden")
                                }
                            },
                            onPlantOnetNode = { node: OnetNode ->
                                val hdNote = node.hdLensNotes[HdType.fromLabel(draftProfile.hdType)] ?: node.summary
                                val item = CultivationItem(
                                    id = UUID.randomUUID().toString(),
                                    userId = "guest",
                                    title = "Explore ${node.title}",
                                    category = CultivationCategory.SKILL_SEED.name,
                                    woopWish = node.summary,
                                    woopOutcome = hdNote,
                                    ifThenPlan = node.starterIfThen,
                                    onetCode = node.code,
                                    growthStage = 1L
                                )
                                onUpdateDraftGarden(listOf(item) + draftGarden)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Planted ${node.title} in local garden")
                                }
                            }
                        )

                        GuestFacility.EXCHANGE -> ExchangeScreen(
                            profileState = UiState.Success(draftProfile),
                            resonanceMatchesState = UiState.Success(
                                OnetKnowledgeGraph.scoreResonance(draftProfile, draftExchange)
                            ),
                            onPostToExchange = { kind, title, desc, tags, domain ->
                                val post = ExchangePost(
                                    id = UUID.randomUUID().toString(),
                                    userId = "guest",
                                    authorName = draftProfile.displayName,
                                    authorHdType = draftProfile.hdType,
                                    authorProfile = draftProfile.profileLine,
                                    kind = kind.name,
                                    title = title,
                                    description = desc,
                                    skillTags = tags,
                                    onetDomain = domain,
                                    visibility = "COMMUNITY",
                                    participantCount = 0L
                                )
                                draftExchange = listOf(post) + draftExchange
                                triggerSignInPrompt("Drafted locally — sign in with Google to publish to the community Exchange.")
                            },
                            onResonatePost = {
                                triggerSignInPrompt("Sign in with Google to connect with community members.")
                            }
                        )

                        GuestFacility.LABS -> LabsScreen(
                            experimentsState = UiState.Success(draftExperiments),
                            sharedDiscoveriesState = UiState.Success(emptyList<SharedDiscovery>()),
                            relationshipLabsState = UiState.Success(draftLabs),
                            labAiState = labAiState,
                            onLogExperiment = { hyp, lens, obs, tag, share ->
                                val exp = LivingExperiment(
                                    id = UUID.randomUUID().toString(),
                                    userId = "guest",
                                    hypothesis = hyp,
                                    hdLens = lens,
                                    observation = obs,
                                    outcomeTag = tag.name,
                                    consentShared = share
                                )
                                draftExperiments = listOf(exp) + draftExperiments
                                if (share) {
                                    triggerSignInPrompt("Saved locally — sign in to share with consenting circle.")
                                }
                            },
                            onResonateDiscovery = {
                                triggerSignInPrompt("Sign in with Google to resonate with community discoveries.")
                            },
                            onCreateRelationshipLab = { title, pName, pType, sit, pA, pB ->
                                val lab = RelationshipLab(
                                    id = UUID.randomUUID().toString(),
                                    ownerId = "guest",
                                    memberUids = listOf("guest"),
                                    title = title,
                                    partnerName = pName,
                                    partnerHdType = pType,
                                    situation = sit,
                                    perspectiveA = pA,
                                    perspectiveB = pB
                                )
                                draftLabs = listOf(lab) + draftLabs
                            },
                            onSynthesizeLab = { lab, updatedB ->
                                scope.launch {
                                    labAiState = LabAiState.Loading(lab.id)
                                    try {
                                        val res = aiRepository.synthesizeRelationshipBridge(
                                            myName = draftProfile.displayName,
                                            myHdType = draftProfile.hdType,
                                            partnerName = lab.partnerName,
                                            partnerHdType = lab.partnerHdType,
                                            situation = lab.situation,
                                            perspectiveA = lab.perspectiveA,
                                            perspectiveB = updatedB
                                        )
                                        draftLabs = draftLabs.map {
                                            if (it.id == lab.id) {
                                                it.copy(
                                                    perspectiveB = updatedB,
                                                    bridgeAgreement = res.bridgeAgreement,
                                                    aiSynthesis = res.communicationRhythm
                                                )
                                            } else it
                                        }
                                        labAiState = LabAiState.Idle
                                    } catch (e: TimeoutCancellationException) {
                                        labAiState = LabAiState.Error("Synthesis timed out. Try again.")
                                    } catch (e: CancellationException) {
                                        throw e
                                    } catch (e: Exception) {
                                        labAiState = LabAiState.Error(e.localizedMessage ?: "Synthesis failed.")
                                    }
                                }
                            }
                        )

                        GuestFacility.GATHER -> GatherScreen(
                            currentUserId = "guest",
                            socialEventsState = UiState.Success(draftEvents),
                            onHostEvent = { cat, title, desc, whenWhere ->
                                val evt = SocialEvent(
                                    id = UUID.randomUUID().toString(),
                                    userId = "guest",
                                    hostName = draftProfile.displayName,
                                    category = cat.name,
                                    title = title,
                                    description = desc,
                                    whenWhere = whenWhere,
                                    visibility = "COMMUNITY",
                                    attendeeUids = listOf("guest")
                                )
                                draftEvents = listOf(evt) + draftEvents
                                triggerSignInPrompt("Drafted locally — sign in with Google to publish your gathering.")
                            },
                            onToggleRsvp = {
                                triggerSignInPrompt("Sign in with Google to RSVP to gatherings.")
                            }
                        )
                    }
                }
            }
        }
    }

    if (showSignInSheet) {
        ModalBottomSheet(onDismissRequest = { if (!isSigningIn) showSignInSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Save & Connect with Google", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Sign in with Google to persist your Human Design blueprint, Cultivation Garden seeds, and collaborate across The Exchange, Living Experiment, and Gatherings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!authError.isNullOrBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = authError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        authError = null
                        isSigningIn = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isSigningIn = false
                                showSignInSheet = false
                            },
                            onAuthError = { msg ->
                                isSigningIn = false
                                authError = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isSigningIn = false
                            }
                        )
                    },
                    enabled = !isSigningIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("google_sign_in_button")
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Sign in with Google")
                    }
                }
            }
        }
    }
}
