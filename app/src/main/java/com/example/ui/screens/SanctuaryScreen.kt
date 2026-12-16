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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.model.CultivationCategory
import com.example.model.CultivationItem
import com.example.model.HdType
import com.example.model.UserProfile
import com.example.ui.components.BodyGraphMiniCanvas
import com.example.ui.components.EmptyFacilityCard
import com.example.ui.components.GrowthStageMeter
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioCard
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SanctuaryScreen(
    profileState: UiState<UserProfile>,
    cultivationState: UiState<List<CultivationItem>>,
    onSaveProfile: (
        displayName: String,
        hdType: String,
        authority: String,
        profileLine: String,
        definedCenters: List<String>,
        skillsHave: List<String>,
        skillsSeeking: List<String>,
        interests: List<String>,
        twinObjective: String
    ) -> Unit,
    onPlantItem: (
        title: String,
        category: CultivationCategory,
        woopWish: String?,
        woopOutcome: String?,
        woopObstacle: String?,
        ifThenPlan: String?
    ) -> Unit,
    onAdvanceStage: (CultivationItem) -> Unit,
    onDeleteItem: (String) -> Unit,
    onOpenRewardStudio: () -> Unit,
    onSignOut: () -> Unit
) {
    var showProfileSheet by remember { mutableStateOf(false) }
    var showPlantSheet by remember { mutableStateOf(false) }

    val profile = (profileState as? UiState.Success)?.data
    val hdEnum = HdType.fromLabel(profile?.hdType ?: HdType.GENERATOR.label)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Personal Sanctuary",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Living your design through real craft & private cultivation",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = "Sign out",
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Hero Studio Card with Human Design Blueprint + BodyGraph
            item {
                StudioCard {
                    Image(
                        painter = painterResource(id = R.drawable.img_sanctuary_hero),
                        contentDescription = "Botanical Sanctuary courtyard",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.Crop
                    )

                    when (profileState) {
                        is UiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(96.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        is UiState.Error -> {
                            Text(
                                text = profileState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        is UiState.Success -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.size(width = 96.dp, height = 128.dp)
                                ) {
                                    BodyGraphMiniCanvas(
                                        definedCenters = profileState.data.definedCenters,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = profileState.data.displayName,
                                            style = MaterialTheme.typography.headlineSmall
                                        )
                                        IconButton(
                                            onClick = { showProfileSheet = true },
                                            modifier = Modifier.testTag("edit_profile_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = "Edit Human Design & SkillMesh",
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        PillBadge(text = "${hdEnum.label} • ${profileState.data.profileLine}")
                                        PillBadge(
                                            text = "${profileState.data.authority} Authority",
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }

                                    Text(
                                        text = "Strategy: ${hdEnum.strategy} • Signature: ${hdEnum.signature}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (profileState.data.twinObjective.isNotBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "DIGITAL TWIN OBJECTIVE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = profileState.data.twinObjective,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }

                            FilledTonalButton(
                                onClick = onOpenRewardStudio,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_reward_from_sanctuary")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Generate ReWARD Twin Activities")
                            }
                        }
                    }
                }
            }

            // Personal Cultivation Garden header + banner
            item {
                SectionHeader(
                    title = "Personal Cultivation Garden",
                    subtitle = "Private progress toward your own intentions — zero comparison",
                    trailing = {
                        FilledTonalButton(
                            onClick = { showPlantSheet = true },
                            modifier = Modifier.testTag("plant_intention_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Plant")
                        }
                    }
                )
            }

            item {
                Image(
                    painter = painterResource(id = R.drawable.img_cultivation_garden),
                    contentDescription = "Private cultivation garden sanctuary",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(MaterialTheme.shapes.large),
                    contentScale = ContentScale.Crop
                )
            }

            when (cultivationState) {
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
                                text = cultivationState.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    val items = cultivationState.data
                    if (items.isEmpty()) {
                        item {
                            EmptyFacilityCard(
                                icon = Icons.Outlined.Spa,
                                title = "Your garden beds are ready",
                                body = "Plant an Implementation Intention (If-Then plan), WOOP Mental Contrasting seed, or O*NET skill quest to nurture over time.",
                                action = {
                                    OutlinedButton(onClick = { showPlantSheet = true }) {
                                        Text("Plant First Seed")
                                    }
                                }
                            )
                        }
                    } else {
                        items(items, key = { it.id }) { item ->
                            CultivationGardenCard(
                                item = item,
                                onAdvance = { onAdvanceStage(item) },
                                onDelete = { onDeleteItem(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showProfileSheet && profile != null) {
        EditProfileBottomSheet(
            profile = profile,
            onDismiss = { showProfileSheet = false },
            onSave = { name, type, auth, line, centers, have, seeking, interests, obj ->
                onSaveProfile(name, type, auth, line, centers, have, seeking, interests, obj)
                showProfileSheet = false
            }
        )
    }

    if (showPlantSheet) {
        PlantCultivationBottomSheet(
            onDismiss = { showPlantSheet = false },
            onPlant = { title, cat, wish, outcome, obstacle, ifThen ->
                onPlantItem(title, cat, wish, outcome, obstacle, ifThen)
                showPlantSheet = false
            }
        )
    }
}

@Composable
private fun CultivationGardenCard(
    item: CultivationItem,
    onAdvance: () -> Unit,
    onDelete: () -> Unit
) {
    val category = CultivationCategory.fromRaw(item.category)
    val stage = item.growthStage.toInt().coerceIn(1, 4)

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
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Remove from garden",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Text(text = item.title, style = MaterialTheme.typography.titleMedium)

        if (!item.ifThenPlan.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "If-Then Plan: ${item.ifThenPlan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        if (!item.woopObstacle.isNullOrBlank()) {
            Text(
                text = "Mental Contrast Obstacle: ${item.woopObstacle}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!item.onetCode.isNullOrBlank()) {
            Text(
                text = "O*NET Link: ${item.onetCode}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GrowthStageMeter(stage = stage)
            if (stage < 4) {
                FilledTonalButton(onClick = onAdvance) {
                    Icon(Icons.Outlined.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nurture")
                }
            } else {
                PillBadge(text = "Harvested")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditProfileBottomSheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (
        String, String, String, String,
        List<String>, List<String>, List<String>, List<String>, String
    ) -> Unit
) {
    var displayName by remember { mutableStateOf(profile.displayName) }
    var selectedType by remember { mutableStateOf(HdType.fromLabel(profile.hdType)) }
    var authority by remember { mutableStateOf(profile.authority) }
    var profileLine by remember { mutableStateOf(profile.profileLine) }
    var selectedCenters by remember { mutableStateOf(profile.definedCenters.toSet()) }
    var skillsHaveText by remember { mutableStateOf(profile.skillsHave.joinToString(", ")) }
    var skillsSeekingText by remember { mutableStateOf(profile.skillsSeeking.joinToString(", ")) }
    var selectedInterests by remember { mutableStateOf(profile.interests.toSet()) }
    var twinObjective by remember { mutableStateOf(profile.twinObjective) }

    val allCenters = listOf("Head", "Ajna", "Throat", "G", "Heart", "Spleen", "Solar Plexus", "Sacral", "Root")

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Human Design & SkillMesh", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Display Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Human Design Type", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HdType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = {
                            selectedType = type
                            authority = type.defaultAuthority
                        },
                        label = { Text(type.label) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = authority,
                    onValueChange = { authority = it },
                    label = { Text("Authority") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = profileLine,
                    onValueChange = { profileLine = it },
                    label = { Text("Profile (e.g. 4/6)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Defined Centers", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                allCenters.forEach { center ->
                    FilterChip(
                        selected = center in selectedCenters,
                        onClick = {
                            selectedCenters = if (center in selectedCenters) {
                                selectedCenters - center
                            } else {
                                selectedCenters + center
                            }
                        },
                        label = { Text(center) }
                    )
                }
            }

            OutlinedTextField(
                value = skillsHaveText,
                onValueChange = { skillsHaveText = it },
                label = { Text("Demonstrated Skills (comma-separated)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = skillsSeekingText,
                onValueChange = { skillsSeekingText = it },
                label = { Text("Skills You Want to Learn (comma-separated)") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("RIASEC Interests", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OnetKnowledgeGraph.riasecTags.forEach { tag ->
                    FilterChip(
                        selected = tag in selectedInterests,
                        onClick = {
                            selectedInterests = if (tag in selectedInterests) {
                                selectedInterests - tag
                            } else {
                                selectedInterests + tag
                            }
                        },
                        label = { Text(tag) }
                    )
                }
            }

            OutlinedTextField(
                value = twinObjective,
                onValueChange = { twinObjective = it },
                label = { Text("Current Digital Twin Objective") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSave(
                        displayName,
                        selectedType.label,
                        authority,
                        profileLine,
                        selectedCenters.toList(),
                        skillsHaveText.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                        skillsSeekingText.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                        selectedInterests.toList(),
                        twinObjective
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_profile_button")
            ) {
                Text("Save Blueprint")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PlantCultivationBottomSheet(
    onDismiss: () -> Unit,
    onPlant: (String, CultivationCategory, String?, String?, String?, String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CultivationCategory.INTENTION) }
    var woopWish by remember { mutableStateOf("") }
    var woopOutcome by remember { mutableStateOf("") }
    var woopObstacle by remember { mutableStateOf("") }
    var ifThenPlan by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Plant in Cultivation Garden", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Use Mental Contrasting (WOOP) and Implementation Intentions (If-Then) to turn reflection into lived action.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CultivationCategory.entries.forEach { cat ->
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
                label = { Text("Seed Title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = woopWish,
                onValueChange = { woopWish = it },
                label = { Text("Wish (What matters most?)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = woopOutcome,
                onValueChange = { woopOutcome = it },
                label = { Text("Best Outcome (How it feels)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = woopObstacle,
                onValueChange = { woopObstacle = it },
                label = { Text("Mental Contrast Obstacle (What gets in the way?)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = ifThenPlan,
                onValueChange = { ifThenPlan = it },
                label = { Text("Implementation Intention: If [cue], then I will [action]") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onPlant(title, category, woopWish, woopOutcome, woopObstacle, ifThenPlan)
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_plant_button")
            ) {
                Text("Plant Seed")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
