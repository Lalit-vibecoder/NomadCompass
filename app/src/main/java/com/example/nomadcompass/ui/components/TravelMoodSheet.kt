package com.example.nomadcompass.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nomadcompass.domain.model.DietaryPref
import com.example.nomadcompass.domain.model.TravelBudget
import com.example.nomadcompass.domain.model.TravelMood
import com.example.nomadcompass.domain.model.TravelPace
import com.example.nomadcompass.domain.model.UserTravelPreferences
import com.example.nomadcompass.ui.theme.icons.PhosphorIcons

private val SheetGlassBg = Color(0xFF0B121D).copy(alpha = 0.90f)
private val SheetGlassBorder = Color(0x1AFFFFFF)
private val CyanAccent = Color(0xFF06B6D4)
private val MutedSlate = Color(0xFF94A3B8)

@Composable
fun TravelMoodSheet(
    initialPreferences: UserTravelPreferences,
    onDismiss: () -> Unit,
    onSave: (TravelMood, TravelPace, TravelBudget, DietaryPref) -> Unit,
) {
    var selectedMood by remember(initialPreferences) { mutableStateOf(initialPreferences.mood) }
    var selectedPace by remember(initialPreferences) { mutableStateOf(initialPreferences.pace) }
    var selectedBudget by remember(initialPreferences) { mutableStateOf(initialPreferences.budget) }
    var selectedDietary by remember(initialPreferences) { mutableStateOf(initialPreferences.dietary) }

    FrostedGlassDialog(
        onDismissRequest = onDismiss,
        cornerRadius = 24.dp,
        backgroundColor = SheetGlassBg,
        modifier = Modifier
            .fillMaxWidth(0.94f)
            .padding(vertical = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SheetGlassBorder, RoundedCornerShape(24.dp))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Set Your Travel Mood",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                    Text(
                        text = "Tailors AI itineraries to your personal travel vibe",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f)),
                ) {
                    Icon(
                        imageVector = PhosphorIcons.X,
                        contentDescription = "Close",
                        tint = MutedSlate,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            TravelMoodGrid(
                selectedMood = selectedMood,
                onSelect = { selectedMood = it },
            )

            // Quick Toggles with smooth tap pill glide
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickToggleRow(
                    label = "PACE",
                    options = TravelPace.entries,
                    selected = selectedPace,
                    onSelect = { selectedPace = it },
                    labelProvider = { it.label },
                )
                QuickToggleRow(
                    label = "BUDGET",
                    options = TravelBudget.entries,
                    selected = selectedBudget,
                    onSelect = { selectedBudget = it },
                    labelProvider = { it.label },
                )
                QuickToggleRow(
                    label = "DIETARY",
                    options = DietaryPref.entries,
                    selected = selectedDietary,
                    onSelect = { selectedDietary = it },
                    labelProvider = { it.label },
                )
            }

            GradientPrimaryButton(
                onClick = { onSave(selectedMood, selectedPace, selectedBudget, selectedDietary) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text(
                    text = "Save Travel Vibe",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/**
 * Compact per-trip mood override picker used inside the AI Itinerary Generator modal.
 */
@Composable
fun TravelMoodPickerDialog(
    selectedMood: TravelMood,
    onSelect: (TravelMood) -> Unit,
    onDismiss: () -> Unit,
) {
    FrostedGlassDialog(
        onDismissRequest = onDismiss,
        cornerRadius = 24.dp,
        backgroundColor = SheetGlassBg,
        modifier = Modifier
            .fillMaxWidth(0.94f)
            .padding(vertical = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SheetGlassBorder, RoundedCornerShape(24.dp))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Trip Mood Override",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                    Text(
                        text = "Applies to this itinerary only",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f)),
                ) {
                    Icon(
                        imageVector = PhosphorIcons.X,
                        contentDescription = "Close",
                        tint = MutedSlate,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            TravelMoodGrid(
                selectedMood = selectedMood,
                onSelect = {
                    onSelect(it)
                    onDismiss()
                },
            )
        }
    }
}

@Composable
private fun TravelMoodGrid(
    selectedMood: TravelMood,
    onSelect: (TravelMood) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TravelMood.entries.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowItems.forEach { mood ->
                    TravelMoodCard(
                        mood = mood,
                        isSelected = mood == selectedMood,
                        onClick = { onSelect(mood) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun TravelMoodCard(
    mood: TravelMood,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "mood_card_scale",
    )

    val cardShape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(cardShape)
            .background(Color.White.copy(alpha = if (isSelected) 0.08f else 0.04f))
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) CyanAccent else SheetGlassBorder,
                shape = cardShape,
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .then(
                        if (isSelected) {
                            Modifier.background(
                                brush = Brush.radialGradient(
                                    colors = listOf(CyanAccent.copy(alpha = 0.35f), Color.Transparent)
                                ),
                                shape = CircleShape,
                            )
                        } else {
                            Modifier.background(Color.White.copy(alpha = 0.06f), CircleShape)
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = mood.icon,
                    contentDescription = null,
                    tint = if (isSelected) CyanAccent else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = mood.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = mood.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                ),
                color = MutedSlate,
            )
        }
    }
}

@Composable
private fun <T> QuickToggleRow(
    label: String,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    labelProvider: (T) -> String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSlate,
            letterSpacing = 1.sp,
        )
        ClaySlidingTabRow(
            tabs = options,
            selectedTab = selected,
            onTabSelected = onSelect,
            fontSize = 12.sp,
            labelProvider = labelProvider,
        )
    }
}
