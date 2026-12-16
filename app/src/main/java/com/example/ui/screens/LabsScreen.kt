package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Diversity3
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.HdType
import com.example.model.LivingExperiment
import com.example.model.OutcomeTag
import com.example.model.RelationshipLab
import com.example.model.SharedDiscovery
import com.example.ui.components.EmptyFacilityCard
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.viewmodel.LabAiState
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabsScreen(
    experimentsState: UiState<List<LivingExperiment>>,
    sharedDiscoveriesState: UiState<List<SharedDiscovery>>,
    relationshipLabsState: UiState<List<RelationshipLab>>,
    labAiState: LabAiState,
    onLogExperiment: (
        hypothesis: String,
        hdLens: String,
        observation: String,
        outcomeTag: OutcomeTag,
        shareWithConsent: Boolean
    ) -> Unit,
    onResonateDiscovery: (String) -> Unit,
    onCreateRelationshipLab: (
        title: String,
        partnerName: String,
        partnerHdType: String,
        situation: String,
        perspectiveA: String,
        perspectiveB: String
    ) -> Unit,
    onSynthesizeLab: (RelationshipLab, String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showExperimentSheet by remember { mutableStateOf(false) }
    var showLabSheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Human Laboratories", style = MaterialTheme.typography.headlineLarge)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf("Living Experiment", "Relationship Lab").forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2)
                            ) {
                                Text(label)
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                item {
                    SectionHeader(
                        title = "Your Living Experiment",
                        subtitle = "Test design interpretations in real life; share only with explicit consent",
                        trailing = {
                            FilledTonalButton(
                                onClick = { showExperimentSheet = true },
                                modifier = Modifier.testTag("log_experiment_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Log")
                            }
                        }
                    )
                }

                when (experimentsState) {
                    is UiState.Loading -> item {
                        Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }

                    is UiState.Error -> item {
                        Text(experimentsState.message, color = MaterialTheme.colorScheme.error)
                    }

                    is UiState.Success -> {
                        if (experimentsState.data.isEmpty()) {
                            item {
                                EmptyFacilityCard(
                                    icon = Icons.Outlined.Biotech,
                                    title = "Begin your Living Experiment",
                                    body = "Test how waiting for an invitation, sacral response, or emotional clarity plays out in actual conversations.",
                                    action = {
                                        OutlinedButton(onClick = { showExperimentSheet = true }) {
                                            Text("Log First Observation")
                                        }
                                    }
                                )
                            }
                        } else {
                            items(experimentsState.data, key = { it.id }) { exp ->
                                val tag = OutcomeTag.fromRaw(exp.outcomeTag)
                                StudioCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        PillBadge(text = exp.hdLens)
                                        PillBadge(
                                            text = tag.label,
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    Text(exp.hypothesis, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        exp.observation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (exp.consentShared) "Shared with consenting circle" else "Private log",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Consented Field Discoveries",
                        subtitle = "Compare lived patterns across participants without performative feeds"
                    )
                }

                when (sharedDiscoveriesState) {
                    is UiState.Success -> {
                        if (sharedDiscoveriesState.data.isEmpty()) {
                            item {
                                Text(
                                    text = "No shared discoveries yet — toggle 'Share with consenting participants' when logging an experiment.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            items(sharedDiscoveriesState.data, key = { it.id }) { disc ->
                                StudioCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        PillBadge(text = "${disc.authorHdType} • ${disc.hdLens}")
                                        Text(disc.authorName, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text(disc.hypothesis, style = MaterialTheme.typography.titleSmall)
                                    Text(disc.insight, style = MaterialTheme.typography.bodySmall)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PillBadge(
                                            text = OutcomeTag.fromRaw(disc.outcomeTag).label,
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedButton(onClick = { onResonateDiscovery(disc.id) }) {
                                            Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Resonate (${disc.resonanceCount})")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> Unit
                }
            } else {
                // Relationship Laboratory
                item {
                    SectionHeader(
                        title = "Relationship Laboratory",
                        subtitle = "Explore communication & disagreement while keeping both perspectives intact",
                        trailing = {
                            FilledTonalButton(
                                onClick = { showLabSheet = true },
                                modifier = Modifier.testTag("new_relationship_lab_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("New Lab")
                            }
                        }
                    )
                }

                if (labAiState is LabAiState.Error) {
                    item {
                        StudioCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
                            Text(labAiState.message, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }

                when (relationshipLabsState) {
                    is UiState.Loading -> item {
                        Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }

                    is UiState.Error -> item {
                        Text(relationshipLabsState.message, color = MaterialTheme.colorScheme.error)
                    }

                    is UiState.Success -> {
                        if (relationshipLabsState.data.isEmpty()) {
                            item {
                                EmptyFacilityCard(
                                    icon = Icons.Outlined.Diversity3,
                                    title = "Open a Dual-Perspective Workspace",
                                    body = "Record how two people experience the same moment differently—without flattening either voice—and generate a bridge protocol.",
                                    action = {
                                        OutlinedButton(onClick = { showLabSheet = true }) {
                                            Text("Start First Lab")
                                        }
                                    }
                                )
                            }
                        } else {
                            items(relationshipLabsState.data, key = { it.id }) { lab ->
                                RelationshipLabCard(
                                    lab = lab,
                                    isSynthesizing = labAiState is LabAiState.Loading && labAiState.labId == lab.id,
                                    onSynthesize = { updatedB -> onSynthesizeLab(lab, updatedB) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExperimentSheet) {
        LogExperimentBottomSheet(
            onDismiss = { showExperimentSheet = false },
            onSubmit = { hyp, lens, obs, tag, consent ->
                onLogExperiment(hyp, lens, obs, tag, consent)
                showExperimentSheet = false
            }
        )
    }

    if (showLabSheet) {
        NewRelationshipLabSheet(
            onDismiss = { showLabSheet = false },
            onSubmit = { title, pName, pType, sit, pA, pB ->
                onCreateRelationshipLab(title, pName, pType, sit, pA, pB)
                showLabSheet = false
            }
        )
    }
}

@Composable
private fun RelationshipLabCard(
    lab: RelationshipLab,
    isSynthesizing: Boolean,
    onSynthesize: (String) -> Unit
) {
    var perspectiveBText by remember(lab.id, lab.perspectiveB) { mutableStateOf(lab.perspectiveB) }

    StudioCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(lab.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            PillBadge(text = "With ${lab.partnerName} (${lab.partnerHdType})")
        }

        Text(
            text = "Shared Situation: ${lab.situation}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Side-by-side / intact dual perspectives
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Perspective A (Yours — Preserved Intact)", style = MaterialTheme.typography.labelMedium)
                Text(lab.perspectiveA, style = MaterialTheme.typography.bodySmall)
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Perspective B (${lab.partnerName} — Preserved Intact)", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(
                    value = perspectiveBText,
                    onValueChange = { perspectiveBText = it },
                    placeholder = { Text("Enter ${lab.partnerName}'s own words or view...") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (lab.aiSynthesis.isNotBlank() || lab.bridgeAgreement.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (lab.aiSynthesis.isNotBlank()) {
                        Text("Rhythm Synthesis", style = MaterialTheme.typography.labelMedium)
                        Text(lab.aiSynthesis, style = MaterialTheme.typography.bodySmall)
                    }
                    if (lab.bridgeAgreement.isNotBlank()) {
                        Text("Bridge Agreement: ${lab.bridgeAgreement}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        FilledTonalButton(
            onClick = { onSynthesize(perspectiveBText) },
            enabled = !isSynthesizing,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isSynthesizing) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Synthesizing Bridge...")
            } else {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Synthesize Communication Bridge")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun LogExperimentBottomSheet(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, OutcomeTag, Boolean) -> Unit
) {
    var hypothesis by remember { mutableStateOf("") }
    var hdLens by remember { mutableStateOf("Sacral / Strategy") }
    var observation by remember { mutableStateOf("") }
    var outcomeTag by remember { mutableStateOf(OutcomeTag.INSIGHT) }
    var shareWithConsent by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Log Living Experiment", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = hypothesis,
                onValueChange = { hypothesis = it },
                label = { Text("Hypothesis / Question *") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = hdLens,
                onValueChange = { hdLens = it },
                label = { Text("Design Lens (e.g. Emotional Wave, Invitation)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = observation,
                onValueChange = { observation = it },
                label = { Text("What actually happened? *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutcomeTag.entries.forEach { tag ->
                    FilterChip(
                        selected = outcomeTag == tag,
                        onClick = { outcomeTag = tag },
                        label = { Text(tag.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Share with consenting circle", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Off by default — keeps your journal completely private.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = shareWithConsent, onCheckedChange = { shareWithConsent = it })
            }

            Button(
                onClick = { onSubmit(hypothesis, hdLens, observation, outcomeTag, shareWithConsent) },
                enabled = hypothesis.isNotBlank() && observation.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Save Observation")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun NewRelationshipLabSheet(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var partnerName by remember { mutableStateOf("") }
    var partnerType by remember { mutableStateOf(HdType.GENERATOR) }
    var situation by remember { mutableStateOf("") }
    var perspectiveA by remember { mutableStateOf("") }
    var perspectiveB by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("New Relationship Lab", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Topic / Moment Title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = partnerName,
                onValueChange = { partnerName = it },
                label = { Text("Partner / Collaborator Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HdType.entries.forEach { t ->
                    FilterChip(
                        selected = partnerType == t,
                        onClick = { partnerType = t },
                        label = { Text(t.label) }
                    )
                }
            }
            OutlinedTextField(
                value = situation,
                onValueChange = { situation = it },
                label = { Text("Shared Situation *") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = perspectiveA,
                onValueChange = { perspectiveA = it },
                label = { Text("Your Perspective *") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = perspectiveB,
                onValueChange = { perspectiveB = it },
                label = { Text("Their Perspective (optional — keep their voice intact)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSubmit(title, partnerName, partnerType.label, situation, perspectiveA, perspectiveB)
                },
                enabled = title.isNotBlank() && partnerName.isNotBlank() && situation.isNotBlank() && perspectiveA.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Create Lab Session")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
