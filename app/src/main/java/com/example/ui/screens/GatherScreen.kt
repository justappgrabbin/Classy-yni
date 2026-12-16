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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.EventAvailable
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
import com.example.model.SocialCategory
import com.example.model.SocialEvent
import com.example.ui.components.EmptyFacilityCard
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GatherScreen(
    currentUserId: String,
    socialEventsState: UiState<List<SocialEvent>>,
    onHostEvent: (SocialCategory, String, String, String) -> Unit,
    onToggleRsvp: (SocialEvent) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<SocialCategory?>(null) }
    var showHostSheet by remember { mutableStateOf(false) }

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
                    title = "Social Experiences",
                    subtitle = "Concerts, workshops, games, collaborative art & study circles — beyond Human Design study",
                    trailing = {
                        FilledTonalButton(
                            onClick = { showHostSheet = true },
                            modifier = Modifier.testTag("host_event_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Host")
                        }
                    }
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Experiences") }
                    )
                    SocialCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            when (socialEventsState) {
                is UiState.Loading -> item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is UiState.Error -> item {
                    Text(socialEventsState.message, color = MaterialTheme.colorScheme.error)
                }

                is UiState.Success -> {
                    val filtered = socialEventsState.data.filter {
                        selectedCategory == null || SocialCategory.fromRaw(it.category) == selectedCategory
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyFacilityCard(
                                icon = Icons.Outlined.Celebration,
                                title = "Host a real-world or live gathering",
                                body = "Invite neighbors and peers to an acoustic concert, printmaking workshop, board game table, or study circle.",
                                action = {
                                    OutlinedButton(onClick = { showHostSheet = true }) {
                                        Text("Host First Gathering")
                                    }
                                }
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { event ->
                            val isGoing = currentUserId in event.attendeeUids
                            val category = SocialCategory.fromRaw(event.category)
                            StudioCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PillBadge(
                                        text = category.label,
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Text(
                                        text = "Hosted by ${event.hostName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(event.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    event.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = event.whenWhere,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${event.attendeeUids.size} participating",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    if (isGoing) {
                                        FilledTonalButton(onClick = { onToggleRsvp(event) }) {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Joining")
                                        }
                                    } else {
                                        OutlinedButton(onClick = { onToggleRsvp(event) }) {
                                            Icon(Icons.Outlined.EventAvailable, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Join Experience")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showHostSheet) {
        HostSocialEventSheet(
            onDismiss = { showHostSheet = false },
            onSubmit = { cat, title, desc, whenWhere ->
                onHostEvent(cat, title, desc, whenWhere)
                showHostSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HostSocialEventSheet(
    onDismiss: () -> Unit,
    onSubmit: (SocialCategory, String, String, String) -> Unit
) {
    var category by remember { mutableStateOf(SocialCategory.WORKSHOP) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var whenWhere by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Host Social Experience", style = MaterialTheme.typography.headlineMedium)

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SocialCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Experience Title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("What will people do or create together? *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = whenWhere,
                onValueChange = { whenWhere = it },
                label = { Text("When & Where (e.g. Sat 4 PM • Courtyard Studio) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSubmit(category, title, description, whenWhere) },
                enabled = title.isNotBlank() && description.isNotBlank() && whenWhere.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Publish Experience")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
