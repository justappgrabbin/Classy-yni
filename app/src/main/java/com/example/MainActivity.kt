package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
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
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.RewardAiRepository
import com.example.data.repo.YouniverseRepository
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutUser
import com.example.model.CultivationCategory
import com.example.model.CultivationItem
import com.example.model.HdType
import com.example.model.UserProfile
import com.example.ui.screens.ExchangeScreen
import com.example.ui.screens.ExploreRewardScreen
import com.example.ui.screens.GatherScreen
import com.example.ui.screens.GuestStudioScreen
import com.example.ui.screens.LabsScreen
import com.example.ui.screens.SanctuaryScreen
import com.example.ui.theme.YouniverseTheme
import com.example.ui.viewmodel.YouniverseViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class YouniverseFacility(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    SANCTUARY("Garden", Icons.Filled.Spa, Icons.Outlined.Spa, "nav_sanctuary"),
    EXPLORE("ReWARD", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_reward"),
    EXCHANGE("Exchange", Icons.Filled.Handshake, Icons.Outlined.Handshake, "nav_exchange"),
    LABS("Labs", Icons.Filled.Biotech, Icons.Outlined.Biotech, "nav_labs"),
    GATHER("Gather", Icons.Filled.Celebration, Icons.Outlined.Celebration, "nav_gather")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase ops
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            YouniverseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    var draftProfile by remember {
        mutableStateOf(
            UserProfile(
                displayName = "Explorer",
                hdType = HdType.GENERATOR.label,
                authority = "Sacral",
                profileLine = "4/6",
                definedCenters = listOf("Sacral", "G", "Throat"),
                skillsHave = listOf("Active Listening", "Rapid Prototyping"),
                skillsSeeking = listOf("Systems Evaluation", "Botanical Printmaking"),
                interests = listOf("Investigative", "Artistic"),
                twinObjective = "Discover craft & co-builders aligned with my design"
            )
        )
    }
    var draftGarden by remember { mutableStateOf<List<CultivationItem>>(emptyList()) }

    val user = currentUser
    if (user == null) {
        GuestStudioScreen(
            draftProfile = draftProfile,
            onUpdateDraftProfile = { draftProfile = it },
            draftGarden = draftGarden,
            onUpdateDraftGarden = { draftGarden = it }
        )
    } else {
        key(user.uid) {
            YouniverseStudioShell(
                currentUserId = user.uid,
                defaultDisplayName = user.displayName.orEmpty().ifBlank { "Explorer" },
                initialDraftProfile = draftProfile,
                initialDraftGarden = draftGarden
            )
        }
    }
}

@Composable
private fun YouniverseStudioShell(
    currentUserId: String,
    defaultDisplayName: String,
    initialDraftProfile: UserProfile? = null,
    initialDraftGarden: List<CultivationItem> = emptyList()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: YouniverseViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                YouniverseViewModel(
                    repository = YouniverseRepository(db),
                    aiRepository = RewardAiRepository(),
                    currentUserId = currentUserId,
                    defaultDisplayName = defaultDisplayName,
                    initialDraftProfile = initialDraftProfile,
                    initialDraftGarden = initialDraftGarden
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val cultivationState by viewModel.cultivationState.collectAsStateWithLifecycle()
    val rewardSessionsState by viewModel.rewardSessionsState.collectAsStateWithLifecycle()
    val rewardGenState by viewModel.rewardGenState.collectAsStateWithLifecycle()
    val experimentsState by viewModel.experimentsState.collectAsStateWithLifecycle()
    val sharedDiscoveriesState by viewModel.sharedDiscoveriesState.collectAsStateWithLifecycle()
    val resonanceMatchesState by viewModel.resonanceMatchesState.collectAsStateWithLifecycle()
    val relationshipLabsState by viewModel.relationshipLabsState.collectAsStateWithLifecycle()
    val labAiState by viewModel.labAiState.collectAsStateWithLifecycle()
    val socialEventsState by viewModel.socialEventsState.collectAsStateWithLifecycle()

    var activeFacility by rememberSaveable { mutableStateOf(YouniverseFacility.SANCTUARY) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Return to Sanctuary when pressing Back from a secondary facility tab
    BackHandler(enabled = activeFacility != YouniverseFacility.SANCTUARY) {
        activeFacility = YouniverseFacility.SANCTUARY
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        YouniverseFacility.entries.forEach { facility ->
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
                                label = { Text(facility.label) },
                                modifier = Modifier.testTag(facility.testTag)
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
                        YouniverseFacility.entries.forEach { facility ->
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
                                label = { Text(facility.label) },
                                modifier = Modifier.testTag(facility.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (activeFacility) {
                        YouniverseFacility.SANCTUARY -> SanctuaryScreen(
                            profileState = profileState,
                            cultivationState = cultivationState,
                            onSaveProfile = viewModel::saveProfile,
                            onPlantItem = { title, cat, wish, outcome, obstacle, ifThen ->
                                viewModel.plantCultivationItem(title, cat, wish, outcome, obstacle, ifThen)
                            },
                            onAdvanceStage = viewModel::advanceCultivationStage,
                            onDeleteItem = viewModel::deleteCultivationItem,
                            onOpenRewardStudio = { activeFacility = YouniverseFacility.EXPLORE },
                            onSignOut = {
                                signOutUser(credentialManager = credentialManager, scope = scope)
                            }
                        )

                        YouniverseFacility.EXPLORE -> ExploreRewardScreen(
                            profileState = profileState,
                            rewardGenState = rewardGenState,
                            rewardSessionsState = rewardSessionsState,
                            onGenerateReward = viewModel::generateRewardExploration,
                            onRateSession = viewModel::rateRewardSession,
                            onPlantRewardPlan = { title, obstacle, ifThen ->
                                viewModel.plantCultivationItem(
                                    title = title,
                                    category = CultivationCategory.REWARD_QUEST,
                                    woopObstacle = obstacle,
                                    ifThenPlan = ifThen
                                )
                            },
                            onPlantOnetNode = viewModel::plantOnetNode
                        )

                        YouniverseFacility.EXCHANGE -> ExchangeScreen(
                            profileState = profileState,
                            resonanceMatchesState = resonanceMatchesState,
                            onPostToExchange = viewModel::postToExchange,
                            onResonatePost = viewModel::resonateExchangePost
                        )

                        YouniverseFacility.LABS -> LabsScreen(
                            experimentsState = experimentsState,
                            sharedDiscoveriesState = sharedDiscoveriesState,
                            relationshipLabsState = relationshipLabsState,
                            labAiState = labAiState,
                            onLogExperiment = viewModel::logExperiment,
                            onResonateDiscovery = viewModel::resonateDiscovery,
                            onCreateRelationshipLab = viewModel::createRelationshipLab,
                            onSynthesizeLab = viewModel::synthesizeRelationshipLab
                        )

                        YouniverseFacility.GATHER -> GatherScreen(
                            currentUserId = currentUserId,
                            socialEventsState = socialEventsState,
                            onHostEvent = viewModel::hostSocialEvent,
                            onToggleRsvp = viewModel::toggleRsvp
                        )
                    }
                }
            }
        }
    }
}
