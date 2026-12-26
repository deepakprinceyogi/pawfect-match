package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.DogBreed
import com.example.ui.components.BreedVisual
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FavoriteIconButton
import com.example.ui.components.PillTag
import com.example.ui.components.TraitMeterRow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BreedDetailScreen(
    breed: DogBreed?,
    isFavorite: Boolean,
    useImperial: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (breed == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            EmptyStateView(
                icon = Icons.Rounded.Pets,
                title = "Breed not found",
                body = "This breed entry isn't available in the local offline catalog.",
                actionLabel = "Go Back",
                onActionClick = onBack
            )
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            // Hero Image Banner with floating top controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                BreedVisual(
                    breed = breed,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = CircleShape,
                        shadowElevation = 2.dp
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Navigate back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    FavoriteIconButton(
                        isFavorite = isFavorite,
                        breedName = breed.name,
                        onClick = onToggleFavorite,
                        withBackground = true
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PillTag(
                            text = breed.category,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                        if (breed.isMixedBreed) {
                            PillTag(
                                text = "Mixed Breed",
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        } else if (breed.isRegionalVariety) {
                            PillTag(
                                text = "Regional Variety",
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = breed.name,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = breed.regionOfOrigin,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                if (breed.otherNames.isNotEmpty()) {
                    Text(
                        text = "Also known as: ${breed.otherNames.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = breed.summary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Quick Stats Grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickStatCard(
                            label = "Size",
                            value = breed.size,
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            label = "Weight",
                            value = breed.formattedWeight(useImperial),
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            label = "Height",
                            value = breed.formattedHeight(useImperial),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickStatCard(
                            label = "Lifespan",
                            value = breed.formattedLifespan(),
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            label = "Daily Exercise",
                            value = "${breed.exerciseMinutesPerDay} min",
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatCard(
                            label = "Est. Budget",
                            value = breed.formattedMonthlyCost(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Temperament Chips
                Column {
                    Text(
                        text = "Temperament",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        breed.temperamentTraits.forEach { trait ->
                            PillTag(
                                text = trait,
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Lifestyle Profile Trait Meters
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Lifestyle Traits",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TraitMeterRow(
                            label = "Energy Level",
                            value = breed.energyLevel,
                            valueText = breed.energyLabel(),
                            accentColor = MaterialTheme.colorScheme.secondary
                        )
                        TraitMeterRow(
                            label = "Apartment Adaptability",
                            value = breed.apartmentFriendly,
                            valueText = "${breed.apartmentFriendly}/5"
                        )
                        TraitMeterRow(
                            label = "Trainability",
                            value = breed.trainability,
                            valueText = "${breed.trainability}/5"
                        )
                        TraitMeterRow(
                            label = "Good with Children",
                            value = breed.goodWithKids,
                            valueText = "${breed.goodWithKids}/5"
                        )
                        TraitMeterRow(
                            label = "Good with Other Pets",
                            value = breed.goodWithPets,
                            valueText = "${breed.goodWithPets}/5"
                        )
                        TraitMeterRow(
                            label = "Shedding Level",
                            value = breed.sheddingLevel,
                            valueText = breed.sheddingLabel(),
                            accentColor = MaterialTheme.colorScheme.tertiary
                        )
                        TraitMeterRow(
                            label = "Vocal / Bark Tendency",
                            value = breed.barkTendency,
                            valueText = breed.noiseLabel(),
                            accentColor = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // Climate Tolerance
                Column {
                    Text(
                        text = "Best Suited Climates",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        breed.climateTolerance.forEach { climate ->
                            PillTag(
                                text = climate,
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Care, Health, Welfare, History & Ideal Owner
                DetailInfoCard(
                    icon = Icons.Rounded.ContentCut,
                    title = "Coat & Care (${breed.groomingMinutesPerWeek} min/wk)",
                    subtitle = breed.coatType,
                    body = breed.careNotes
                )
                DetailInfoCard(
                    icon = Icons.Rounded.HealthAndSafety,
                    title = "Health Considerations",
                    subtitle = "Preventive awareness",
                    body = breed.healthNotes
                )
                DetailInfoCard(
                    icon = Icons.Rounded.WarningAmber,
                    title = "Welfare Note",
                    subtitle = "Important responsibility",
                    body = breed.welfareNotes,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    iconTint = MaterialTheme.colorScheme.secondary
                )
                DetailInfoCard(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Ideal Companion Household",
                    subtitle = null,
                    body = breed.idealOwnerProfile
                )
                DetailInfoCard(
                    icon = Icons.Rounded.HistoryEdu,
                    title = "Origins & History",
                    subtitle = breed.regionOfOrigin,
                    body = breed.history
                )

                // Phase 4 notice
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Personalized compatibility scoring and side-by-side breed comparison arrive in Phases 4 & 5. Save ${breed.name} to Favorites to keep it in your shortlist.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun QuickStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DetailInfoCard(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    body: String,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    iconTint: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
            )
        }
    }
}
