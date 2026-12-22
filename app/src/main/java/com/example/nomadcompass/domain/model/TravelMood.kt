package com.example.nomadcompass.domain.model

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.nomadcompass.ui.theme.icons.PhosphorIcons

enum class TravelMood(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val aiPromptDirective: String,
) {
    BALANCED_EXPLORER(
        title = "Balanced Explorer",
        subtitle = "A mix of icons & hidden gems",
        icon = PhosphorIcons.Compass,
        aiPromptDirective = "Mix 1-2 major landmarks with 1 local neighborhood or cafe per day at a moderate walking pace."
    ),
    SLOW_SCENIC(
        title = "Slow & Scenic",
        subtitle = "Unhurried mornings, views & cafes",
        icon = PhosphorIcons.SunDim,
        aiPromptDirective = "Start days after 10 AM, max 2-3 spots per day. Prioritize parks, scenic walks, sunset viewpoints, and relaxed cafes."
    ),
    FOODIE_MARKETS(
        title = "Foodie & Markets",
        subtitle = "Street food, local eats & cafes",
        icon = PhosphorIcons.ForkKnife,
        aiPromptDirective = "Anchor each day around local breakfast spots, street food markets, regional specialties, and evening food alleys."
    ),
    NOMAD_WORKATION(
        title = "Nomad Workation",
        subtitle = "Wi-Fi cafes + evening exploring",
        icon = PhosphorIcons.Briefcase,
        aiPromptDirective = "Block 9 AM–4 PM for laptop-friendly cafes or coworking spaces; schedule sightseeing, walks, and dinners for evenings and weekends."
    ),
    CULTURE_HERITAGE(
        title = "Culture & Heritage",
        subtitle = "Museums, temples & local history",
        icon = PhosphorIcons.GlobeSimple,
        aiPromptDirective = "Prioritize historic districts, museums, architecture, temples, and cultural walking routes."
    ),
    ADVENTURE_OUTDOORS(
        title = "Adventure & Outdoors",
        subtitle = "Hikes, nature & high energy",
        icon = PhosphorIcons.AirplaneTilt,
        aiPromptDirective = "Start early with nature trails, day trips, outdoor viewpoints, and high-energy activities."
    ),
}

enum class TravelPace(val label: String) {
    RELAXED("Relaxed"),
    MODERATE("Moderate"),
    PACKED("Packed"),
}

enum class TravelBudget(val label: String) {
    BACKPACKER("Backpacker"),
    MID_RANGE("Mid-Range"),
    COMFORT("Comfort"),
}

enum class DietaryPref(val label: String) {
    ANY("Any"),
    VEG("Veg"),
    NON_VEG("Non-Veg"),
    VEGAN("Vegan"),
}

data class UserTravelPreferences(
    val mood: TravelMood = TravelMood.BALANCED_EXPLORER,
    val pace: TravelPace = TravelPace.MODERATE,
    val budget: TravelBudget = TravelBudget.MID_RANGE,
    val dietary: DietaryPref = DietaryPref.ANY,
)
