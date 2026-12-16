package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.School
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.onet.OnetKnowledgeGraph
import com.example.data.onet.ResonanceMatch
import com.example.model.ExchangeKind
import com.example.model.UserProfile
import com.example.ui.components.EmptyFacilityCard
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ExchangeScreen(
    profileState: UiState<UserProfile>,
    resonanceMatchesState: UiState<List<ResonanceMatch>>,
    onPostToExchange: (
        kind: ExchangeKind,
        title: String,
        description: String,
        skillTags: List<String>,
        onetDomain: String
    ) -> Unit,
    onResonatePost: (String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf<ExchangeKind?>(null) }
    var showComposeSheet by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionHeader(
                    title = "The Exchange & SkillMesh",
                    subtitle = "Needs, offers, learning quests & apprenticeships matched by resonance",
                    trailing = {
                        FilledTonalButton(
                            onClick = { showComposeSheet = true },
                            modifier = Modifier.testTag("post_exchange_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share")
                        }
                    }
                )
            }

            item {
                StudioCard {
                    Image(
                        painter = painterResource(id = R.drawable.img_resonance_weaving),
                        contentDescription = "Resonance network complementary threads",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.Crop
                    )

                    if (profile != null) {
                        Text("Your SkillMesh Exchange Profile", style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            profile.skillsHave.forEach { skill ->
                                PillBadge(text = "Can Offer: $skill")
                            }
                            profile.skillsSeeking.forEach { skill ->
                                PillBadge(
                                    text = "Cultivating: $skill",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("Resonance Order") }
                    )
                    ExchangeKind.entries.forEach { kind ->
                        FilterChip(
                            selected = selectedFilter == kind,
                            onClick = { selectedFilter = if (selectedFilter == kind) null else kind },
                            label = { Text(kind.label) }
                        )
                    }
                }
            }

            when (resonanceMatchesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        StudioCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
                            Text(
                                text = resonanceMatchesState.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    val filtered = resonanceMatchesState.data.filter {
                        selectedFilter == null || ExchangeKind.fromRaw(it.post.kind) == selectedFilter
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyFacilityCard(
                                icon = Icons.Outlined.School,
                                title = "Start the SkillMesh Exchange",
                                body = "Post what you need help building, a craft you can mentor, or an apprenticeship project to co-create.",
                                action = {
                                    OutlinedButton(onClick = { showComposeSheet = true }) {
                                        Text("Create First Post")
                                    }
                                }
                            )
                        }
                    } else {
                        items(filtered, key = { it.post.id }) { match ->
                            ExchangeMatchCard(
                                match = match,
                                onResonate = { onResonatePost(match.post.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showComposeSheet) {
        PostExchangeBottomSheet(
            onDismiss = { showComposeSheet = false },
            onSubmit = { kind, title, desc, tags, domain ->
                onPostToExchange(kind, title, desc, tags, domain)
                showComposeSheet = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExchangeMatchCard(
    match: ResonanceMatch,
    onResonate: () -> Unit
) {
    val post = match.post
    val kind = ExchangeKind.fromRaw(post.kind)

    StudioCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PillBadge(
                    text = kind.label,
                    containerColor = when (kind) {
                        ExchangeKind.APPRENTICESHIP -> MaterialTheme.colorScheme.tertiaryContainer
                        ExchangeKind.NEED -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = when (kind) {
                        ExchangeKind.APPRENTICESHIP -> MaterialTheme.colorScheme.onTertiaryContainer
                        ExchangeKind.NEED -> MaterialTheme.colorScheme.onSecondaryContainer
                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
                PillBadge(
                    text = "${match.score}% Resonance",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${post.authorName} • ${post.authorHdType} (${post.authorProfile})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(post.title, style = MaterialTheme.typography.titleMedium)
        Text(
            post.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (post.skillTags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                post.skillTags.forEach { tag ->
                    PillBadge(
                        text = tag,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Why you resonate: ${match.reasons.joinToString(" • ")}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(10.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${post.onetDomain} • ${post.participantCount} resonated",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FilledTonalButton(onClick = onResonate) {
                Icon(Icons.Outlined.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (kind == ExchangeKind.APPRENTICESHIP) "Join Guild" else "Resonate")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PostExchangeBottomSheet(
    onDismiss: () -> Unit,
    onSubmit: (ExchangeKind, String, String, List<String>, String) -> Unit
) {
    var kind by remember { mutableStateOf(ExchangeKind.OFFER) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var tagsText by remember { mutableStateOf("") }
    val domainSuggestions = remember { OnetKnowledgeGraph.nodes.map { it.domain }.distinct() }
    var selectedDomain by remember { mutableStateOf(domainSuggestions.firstOrNull() ?: "Creative Design & Making") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Post to The Exchange", style = MaterialTheme.typography.headlineMedium)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ExchangeKind.entries.forEach { k ->
                    FilterChip(
                        selected = kind == k,
                        onClick = { kind = k },
                        label = { Text(k.label) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Headline *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("What can we build, trade, or learn together? *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tagsText,
                onValueChange = { tagsText = it },
                label = { Text("Skill tags (comma-separated)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("O*NET Domain", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                domainSuggestions.take(6).forEach { dom ->
                    FilterChip(
                        selected = selectedDomain == dom,
                        onClick = { selectedDomain = dom },
                        label = { Text(dom) }
                    )
                }
            }

            Button(
                onClick = {
                    val tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    onSubmit(kind, title, description, tags, selectedDomain)
                },
                enabled = title.isNotBlank() && description.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_exchange_button")
            ) {
                Text("Publish to Resonance Network")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
