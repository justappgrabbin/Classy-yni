package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.onet.OnetKnowledgeGraph
import com.example.data.onet.OnetNode
import com.example.data.onet.PursuitKind
import com.example.model.CultivationCategory
import com.example.model.HdType
import com.example.model.RewardSession
import com.example.model.UserProfile
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.viewmodel.RewardGenState
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreRewardScreen(
    profileState: UiState<UserProfile>,
    rewardGenState: RewardGenState,
    rewardSessionsState: UiState<List<RewardSession>>,
    onGenerateReward: (String) -> Unit,
    onRateSession: (String, Int) -> Unit,
    onPlantRewardPlan: (title: String, obstacle: String, ifThen: String) -> Unit,
    onPlantOnetNode: (OnetNode) -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val myHdType = HdType.fromLabel(profile?.hdType ?: HdType.GENERATOR.label)

    var goalInput by remember {
        mutableStateOf("I want to start my own business, but I don't know what I'm good at or who I need to work with.")
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPursuit by remember { mutableStateOf<PursuitKind?>(null) }
    var selectedRiasec by remember { mutableStateOf<String?>(null) }
    var expandedNodeCode by remember { mutableStateOf<String?>(null) }

    val quickPrompts = listOf(
        "I want to start my own business, but I don't know what I'm good at or who I need to work with.",
        "Find an evening craft apprenticeship that complements my analytical day job.",
        "Turn my love for community gatherings into a sustainable creative practice."
    )

    val filteredNodes = remember(searchQuery, selectedPursuit, selectedRiasec) {
        OnetKnowledgeGraph.nodes.filter { node ->
            val matchesQuery = searchQuery.isBlank() ||
                node.title.contains(searchQuery, ignoreCase = true) ||
                node.domain.contains(searchQuery, ignoreCase = true) ||
                node.skills.any { it.contains(searchQuery, ignoreCase = true) } ||
                node.code.contains(searchQuery, ignoreCase = true)
            val matchesKind = selectedPursuit == null || node.pursuitKind == selectedPursuit
            val matchesRiasec = selectedRiasec == null || selectedRiasec in node.riasec
            matchesQuery && matchesKind && matchesRiasec
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "ReWARD & Possibilities",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "O*NET Knowledge Graph + Digital Twin opportunity generator",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ReWARD Engine Studio
            item {
                StudioCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "ReWARD Engine",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text("ReWARD Twin Engine", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Generates twin activities, O*NET paths, partner complements & WOOP plans — and learns from your ratings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        quickPrompts.forEachIndexed { idx, prompt ->
                            FilterChip(
                                selected = goalInput == prompt,
                                onClick = { goalInput = prompt },
                                label = {
                                    Text(
                                        when (idx) {
                                            0 -> "Start a business"
                                            1 -> "Craft apprenticeship"
                                            else -> "Creative practice"
                                        }
                                    )
                                }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = goalInput,
                        onValueChange = { goalInput = it },
                        label = { Text("What do you want to explore or build?") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reward_prompt_input")
                    )

                    Button(
                        onClick = { onGenerateReward(goalInput) },
                        enabled = rewardGenState !is RewardGenState.Loading && goalInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_reward_button")
                    ) {
                        if (rewardGenState is RewardGenState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Simulating Twin Activities...")
                        } else {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Generate ReWARD Opportunity Plan")
                        }
                    }

                    when (rewardGenState) {
                        is RewardGenState.Error -> {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = rewardGenState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        is RewardGenState.Success -> {
                            val plan = rewardGenState.plan
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Digital Twin Activities", style = MaterialTheme.typography.titleSmall)
                                    plan.twinActivities.forEachIndexed { idx, act ->
                                        Text(
                                            text = "${idx + 1}. $act",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }

                                    if (plan.onetPaths.isNotEmpty()) {
                                        Text("O*NET Skill & Occupation Paths", style = MaterialTheme.typography.titleSmall)
                                        plan.onetPaths.forEach { path ->
                                            PillBadge(text = path)
                                        }
                                    }

                                    Text("Complementary Co-Builders", style = MaterialTheme.typography.titleSmall)
                                    Text(plan.complementaryPartners, style = MaterialTheme.typography.bodySmall)

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                "Mental Contrast Obstacle: ${plan.mentalContrastObstacle}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                "Implementation Intention: ${plan.ifThenPlan}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }

                                    FilledTonalButton(
                                        onClick = {
                                            onPlantRewardPlan(
                                                goalInput.take(90),
                                                plan.mentalContrastObstacle,
                                                plan.ifThenPlan
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Outlined.Spa, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Plant Plan in Cultivation Garden")
                                    }

                                    if (rewardGenState.sessionId.isNotBlank()) {
                                        val savedRating = (rewardSessionsState as? UiState.Success)?.data
                                            ?.firstOrNull { it.id == rewardGenState.sessionId }
                                            ?.helpfulnessScore?.toInt() ?: 0
                                        HelpfulnessRatingRow(
                                            currentRating = savedRating,
                                            onRate = { score -> onRateSession(rewardGenState.sessionId, score) }
                                        )
                                    }
                                }
                            }
                        }

                        else -> Unit
                    }
                }
            }

            // Recent ReWARD Learning Loop History
            if (rewardSessionsState is UiState.Success && rewardSessionsState.data.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "ReWARD Learning Memory",
                        subtitle = "Ratings teach the engine which opportunities actually helped you"
                    )
                }
                items(rewardSessionsState.data.take(3), key = { it.id }) { session ->
                    StudioCard {
                        Text(session.goalPrompt, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "If-Then: ${session.ifThenPlan}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HelpfulnessRatingRow(
                            currentRating = session.helpfulnessScore.toInt(),
                            onRate = { score -> onRateSession(session.id, score) }
                        )
                    }
                }
            }

            // O*NET Knowledge Graph Possibilities Explorer
            item {
                SectionHeader(
                    title = "O*NET Possibilities Explorer",
                    subtitle = "Occupations, businesses, creative pursuits & hobbies mapped with Human Design lenses"
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search O*NET graph") },
                        label = { Text("Search O*NET occupations, skills, or domains") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onet_search_input")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = selectedPursuit == null,
                            onClick = { selectedPursuit = null },
                            label = { Text("All Pursuits") }
                        )
                        PursuitKind.entries.forEach { kind ->
                            FilterChip(
                                selected = selectedPursuit == kind,
                                onClick = { selectedPursuit = if (selectedPursuit == kind) null else kind },
                                label = { Text(kind.label) }
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OnetKnowledgeGraph.riasecTags.forEach { tag ->
                            FilterChip(
                                selected = selectedRiasec == tag,
                                onClick = { selectedRiasec = if (selectedRiasec == tag) null else tag },
                                label = { Text(tag) }
                            )
                        }
                    }
                }
            }

            items(filteredNodes, key = { it.code }) { node ->
                val isExpanded = expandedNodeCode == node.code
                val connected = remember(node.code) { OnetKnowledgeGraph.connectedNodesFor(node) }
                val hdNote = node.hdLensNotes[myHdType] ?: node.summary

                StudioCard(
                    modifier = Modifier.clickable {
                        expandedNodeCode = if (isExpanded) null else node.code
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PillBadge(text = "O*NET ${node.code}")
                        PillBadge(
                            text = node.pursuitKind.label,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    Text(node.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${node.domain} • ${node.riasec.joinToString(" / ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = node.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        node.skills.forEach { skill ->
                            PillBadge(
                                text = skill,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (isExpanded) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${myHdType.label} Exploratory Lens",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = hdNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Abilities: ${node.abilities.joinToString()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (connected.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Hub,
                                    contentDescription = "Connected O*NET graph nodes",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Text("Connected Graph Paths:", style = MaterialTheme.typography.labelMedium)
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                connected.forEach { neighbor ->
                                    OutlinedButton(
                                        onClick = { expandedNodeCode = neighbor.code }
                                    ) {
                                        Text(neighbor.title, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onPlantOnetNode(node) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Spa, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Plant Seed")
                            }
                            OutlinedButton(
                                onClick = {
                                    goalInput = "Help me explore ${node.title} (${node.code}) using my ${myHdType.label} design and find collaborators."
                                    onGenerateReward(goalInput)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Run ReWARD")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpfulnessRatingRow(
    currentRating: Int,
    onRate: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (currentRating > 0) "Helped: $currentRating/5" else "Did this opportunity help?",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row {
            (1..5).forEach { star ->
                IconButton(onClick = { onRate(star) }) {
                    Icon(
                        imageVector = if (star <= currentRating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Rate $star out of 5",
                        tint = if (star <= currentRating) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
