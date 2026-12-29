package com.example.nomadcompass.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.blur
import androidx.compose.ui.res.painterResource
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.nomadcompass.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.nomadcompass.ui.theme.icons.PhosphorIcons
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.nomadcompass.data.repository.AgeAssuranceManager
import com.example.nomadcompass.data.repository.EntitlementManager
import com.example.nomadcompass.data.repository.UserPreferencesRepository
import com.example.nomadcompass.domain.policy.AgeComplianceDecision
import dagger.hilt.android.EntryPointAccessors
import com.example.nomadcompass.domain.model.TravelMood
import com.example.nomadcompass.domain.model.UserTravelPreferences
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.nomadcompass.domain.model.DraftItineraryEvent
import com.example.nomadcompass.domain.model.ItineraryCategory
import com.example.nomadcompass.domain.model.ItineraryEvent
import com.example.nomadcompass.ui.theme.LocalAppBackground
import com.example.nomadcompass.ui.theme.LocalThemeController
import com.example.nomadcompass.ui.theme.OnPrimary
import com.example.nomadcompass.ui.theme.OnSurface
import com.example.nomadcompass.ui.theme.OnSurfaceVariant
import com.example.nomadcompass.ui.theme.Primary
import com.example.nomadcompass.ui.theme.PrimaryContainer
import com.example.nomadcompass.ui.theme.Secondary
import com.example.nomadcompass.ui.theme.SurfaceContainer
import com.example.nomadcompass.ui.theme.SurfaceContainerHigh
import com.example.nomadcompass.ui.theme.SurfaceContainerLow
import com.example.nomadcompass.util.extractor.CategorizedItineraryText
import com.example.nomadcompass.util.extractor.GeminiItineraryParser
import com.example.nomadcompass.util.extractor.ItineraryCategorizer
import com.example.nomadcompass.util.extractor.OfflineDocumentExtractor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ExtractorMainMode(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    AI_GENERATE("AI Generator", PhosphorIcons.Sparkle),
    IMPORT_DOCUMENT("Import Document", PhosphorIcons.FileText)
}

private enum class ExtractorSourceTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    SCREENSHOT("Screenshot / Photo", PhosphorIcons.FileImage),
    PDF_DOC("PDF Document", PhosphorIcons.FilePdf),
    PASTE_TEXT("Paste Text", PhosphorIcons.PencilLine),
    HTML_FILE("Saved Web / HTML", PhosphorIcons.GlobeSimple)
}

@dagger.hilt.EntryPoint
@dagger.hilt.InstallIn(dagger.hilt.components.SingletonComponent::class)
interface AgeAssuranceEntryPoint {
    fun ageAssuranceManager(): AgeAssuranceManager
}

private enum class ReviewModeTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    ALL("All Sections", PhosphorIcons.SquaresFour),
    FLIGHTS("Flights", PhosphorIcons.AirplaneTilt),
    ACCOMMODATIONS("Accommodations", PhosphorIcons.Bed),
    PLANS("Plans", PhosphorIcons.Target)
}

private enum class ReviewDisplayFormat {
    EDITABLE_TEXT,
    STRUCTURED_CARDS
}

private val ITINERARY_LOADING_MESSAGES = listOf(
    "Packing your curiosity—mapping out the best spots for your trip…",
    "Scanning hidden gems, local cafés, and sunset viewpoints…",
    "Tracing the smartest routes so you spend less time in transit…",
    "Matching your travel vibe with unforgettable local experiences…",
    "Checking the compass—aligning mornings, meals, and golden hours…",
    "Finding the street food stalls locals actually line up for…",
    "Plotting a balanced rhythm of must-sees and unhurried detours…",
    "Turning scattered travel ideas into a smooth day-by-day flow…",
    "Scouting neighborhood favorites off the usual tourist trail…",
    "Balancing bucket-list icons with breathing room to wander…",
    "Curating cozy coffee stops, scenic walks, and evening highlights…",
    "Organizing your days so every neighborhood connects effortlessly…",
    "Polishing your offline-ready adventure—almost ready for takeoff…",
    "Handpicking stops that fit your pace, budget, and appetite…",
    "Mapping morning views, afternoon discoveries, and night markets…",
    "Stitching together culture, flavor, and scenic shortcuts…",
    "Leaving room for serendipity while locking in the essentials…",
    "Charting your next chapter—just putting the final pins on the map…"
)

@Composable
fun ItineraryExtractorModal(
    tripId: Long,
    destinationName: String,
    initialDurationDays: Int = 5,
    tripStartDate: String = "",
    tripEndDate: String = "",
    bgPhotoUri: String? = LocalAppBackground.current.bgPhotoUri,
    bgBlurRadius: Float = LocalAppBackground.current.bgBlurRadius,
    onDismiss: () -> Unit,
    onSaveEvents: (List<ItineraryEvent>) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = LocalThemeController.current.isDarkMode

    val userPrefsRepo = remember(context) { UserPreferencesRepository(context.applicationContext) }
    val entitlementManager = remember(userPrefsRepo) { EntitlementManager(userPrefsRepo) }
    val ageAssuranceManager = remember(context) {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            AgeAssuranceEntryPoint::class.java
        ).ageAssuranceManager()
    }
    val ageDecision by ageAssuranceManager.ageDecisionFlow.collectAsState(
        initial = AgeComplianceDecision(
            isMinor = false,
            requiresParentalConsent = false,
            allowCloudAi = true,
            disableTrackingAndTargetedAds = false,
            requiredConsentAge = 13,
            blockedBySupervision = false,
            policyReason = "Standard adult / age-verified mode",
        )
    )
    val guardianVpcVerified by userPrefsRepo.guardianVpcVerifiedFlow.collectAsState(initial = false)
    val isProUnlocked by entitlementManager.isProUnlocked.collectAsState(initial = EntitlementManager.IS_INTRO_PRO_ACTIVE)
    val remainingGenerations by entitlementManager.remainingGenerationsToday.collectAsState(initial = EntitlementManager.DAILY_AI_LIMIT)
    val aiConsentGranted by userPrefsRepo.aiConsentFlow.collectAsState(initial = false)
    val savedTravelPrefs by userPrefsRepo.preferencesFlow.collectAsState(initial = UserTravelPreferences())
    var tripMoodOverride by remember { mutableStateOf<TravelMood?>(null) }
    var showMoodOverridePicker by remember { mutableStateOf(false) }
    var showAiConsentDialog by remember { mutableStateOf(false) }
    var showParentalConsentDialog by remember { mutableStateOf(false) }
    var pendingAiGeneration by remember { mutableStateOf(false) }
    var showReportAiDialog by remember { mutableStateOf(false) }
    var aiOutputReported by remember { mutableStateOf(false) }
    val activeMood = tripMoodOverride ?: savedTravelPrefs.mood
    val activeTravelPrefs = savedTravelPrefs.copy(mood = activeMood)

    androidx.compose.runtime.LaunchedEffect(Unit) {
        ageAssuranceManager.refreshAgeSignals()
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        entitlementManager.ensureTodayReset()
    }

    val effectiveDefaultDays = remember(initialDurationDays) {
        if (initialDurationDays in 1..30) initialDurationDays else 5
    }
    var activeMainMode by remember { mutableStateOf(ExtractorMainMode.AI_GENERATE) }
    var aiPlacesInput by remember { mutableStateOf("") }
    var aiDurationDays by remember(effectiveDefaultDays) { mutableStateOf(effectiveDefaultDays) }
    var activeSourceTab by remember { mutableStateOf(ExtractorSourceTab.SCREENSHOT) }
    var pastedText by remember { mutableStateOf("") }
    var isExtracting by remember { mutableStateOf(false) }
    var extractionError by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Categorized Itinerary text state
    var categorizedText by remember { mutableStateOf(CategorizedItineraryText()) }
    var fullEditableText by remember { mutableStateOf("") }
    var activeReviewSection by remember { mutableStateOf(ReviewModeTab.ALL) }
    var reviewFormat by remember { mutableStateOf(ReviewDisplayFormat.EDITABLE_TEXT) }

    // List of parsed draft events for structured cards review
    val draftEvents = remember { mutableStateListOf<DraftItineraryEvent>() }
    var isReviewMode by remember { mutableStateOf(false) }

    // Helper to process extracted raw text into categorized sections and draft events
    fun processExtractedText(rawExtracted: String) {
        scope.launch {
            if (GeminiItineraryParser.isApiKeyConfigured()) {
                statusMessage = "Analyzing itinerary with Gemini AI..."
                val aiResult = GeminiItineraryParser.parseItinerary(rawExtracted, destinationName)
                if (aiResult.isSuccess && !aiResult.getOrNull().isNullOrEmpty()) {
                    val events = aiResult.getOrNull()!!
                    draftEvents.clear()
                    draftEvents.addAll(events)
                    fullEditableText = events.joinToString("\n\n") { event ->
                        "• [${event.category.name}] ${event.title}" +
                            (if (event.startDateTime.isNotBlank()) "\n  Date: ${event.startDateTime}" else "") +
                            (if (event.location.isNotBlank()) "\n  Location: ${event.location}" else "") +
                            (if (event.confirmationCode.isNotBlank()) "\n  Booking Ref: ${event.confirmationCode}" else "") +
                            (if (event.notes.isNotBlank()) "\n  Notes: ${event.notes}" else "")
                    }
                    reviewFormat = ReviewDisplayFormat.STRUCTURED_CARDS
                    isReviewMode = true
                    isExtracting = false
                    statusMessage = null
                    return@launch
                }
            }

            statusMessage = "Structuring hierarchical day plans on-device..."
            val categorized = ItineraryCategorizer.categorizeRawText(rawExtracted)
            categorizedText = categorized
            fullEditableText = categorized.toFormattedString()

            statusMessage = "Structuring itinerary draft events..."
            val parsed = ItineraryCategorizer.parseToDraftEvents(categorized, destinationName)
            draftEvents.clear()
            draftEvents.addAll(parsed)

            isReviewMode = true
            isExtracting = false
            statusMessage = null
        }
    }

    // PDF Document Picker using PDFBox Android
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isExtracting = true
                extractionError = null
                statusMessage = "Extracting text from digital PDF on-device (PDFBox)..."
                val result = OfflineDocumentExtractor.extractFromPdf(context, uri)
                result.onSuccess { text ->
                    processExtractedText(text)
                }.onFailure { err ->
                    isExtracting = false
                    extractionError = err.message ?: "Failed to extract PDF"
                }
            }
        }
    }

    // Image Picker using Google ML Kit OCR (screenshots and photos)
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isExtracting = true
                extractionError = null
                statusMessage = "Running Google ML Kit On-Device OCR on image..."
                val result = OfflineDocumentExtractor.extractFromImage(context, uri)
                result.onSuccess { text ->
                    processExtractedText(text)
                }.onFailure { err ->
                    isExtracting = false
                    extractionError = err.message ?: "Failed to recognize text in image"
                }
            }
        }
    }

    // HTML Picker using Jsoup
    val htmlPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                isExtracting = true
                extractionError = null
                statusMessage = "Parsing HTML document nodes on-device..."
                val result = OfflineDocumentExtractor.extractFromHtml(context, uri)
                result.onSuccess { text ->
                    processExtractedText(text)
                }.onFailure { err ->
                    isExtracting = false
                    extractionError = err.message ?: "Failed to parse HTML"
                }
            }
        }
    }

    // Helper to refresh parsed events when user edits text
    fun syncDraftEventsFromText() {
        scope.launch {
            val updated = ItineraryCategorizer.parseToDraftEvents(categorizedText, destinationName)
            draftEvents.clear()
            draftEvents.addAll(updated)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        DialogBlurBehind(blurRadius = 32)
        AppBackground(
            bgPhotoUri = bgPhotoUri,
            blurRadius = bgBlurRadius
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(16.dp)
                    .then(if (isExtracting) Modifier.blur(20.dp) else Modifier),
                contentAlignment = Alignment.Center
            ) {
                ClayCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.96f),
                    cornerRadius = 28.dp,
                    backgroundColor = SurfaceContainer
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        // ── HEADER BAR ──
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Primary.copy(alpha = 0.15f))
                                        .border(1.dp, Primary.copy(alpha = 0.35f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.Sparkle,
                                        contentDescription = null,
                                        tint = Primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isReviewMode) "Review & Adjust Itinerary" else "AI Itinerary Generator",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (GeminiItineraryParser.isApiKeyConfigured()) "Powered by Gemini Flash • AI Itinerary" else "Google ML Kit OCR & PDFBox • 100% On-Device",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Primary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = PhosphorIcons.X,
                                    contentDescription = "Close",
                                    tint = OnSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (!isReviewMode) {
                            // ── MODE SELECTOR: AI GENERATOR vs IMPORT DOCUMENT ──
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(Color.White.copy(alpha = if (isDark) 0.08f else 0.15f))
                                    .border(
                                        1.dp,
                                        Color.White.copy(alpha = if (isDark) 0.15f else 0.25f),
                                        RoundedCornerShape(9999.dp)
                                    )
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ExtractorMainMode.entries.forEach { mode ->
                                    val isSelected = mode == activeMainMode
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(9999.dp))
                                            .background(if (isSelected) PrimaryContainer else Color.Transparent)
                                            .clickable {
                                                activeMainMode = mode
                                                extractionError = null
                                            }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = mode.icon,
                                                contentDescription = null,
                                                tint = if (isSelected) OnPrimary else OnSurface,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = mode.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) OnPrimary else OnSurface,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                if (activeMainMode == ExtractorMainMode.AI_GENERATE) {
                                    // ── AI ITINERARY GENERATOR (COUNTRY & PLACES) ──
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        // Country Summary Card
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(PrimaryContainer.copy(alpha = 0.20f))
                                                .border(1.dp, Primary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                                .padding(14.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(Primary.copy(alpha = 0.15f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = PhosphorIcons.Compass,
                                                        contentDescription = null,
                                                        tint = Primary,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = "Destination: $destinationName",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = OnSurface
                                                    )
                                                    Text(
                                                        text = "Gemini will craft a balanced, day-by-day travel plan for this country.",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = OnSurfaceVariant
                                                    )
                                                }
                                            }
                                        }

                                        // Interactive Travel Mood Pill (per-trip override)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(9999.dp))
                                                .background(Color(0xFF0B121D).copy(alpha = 0.72f))
                                                .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(9999.dp))
                                                .clickable { showMoodOverridePicker = true }
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = activeMood.icon,
                                                    contentDescription = null,
                                                    tint = Color(0xFF06B6D4),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Mood: ${activeMood.title}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = OnSurface,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                            Text(
                                                text = "•  Change",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFF06B6D4),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        if (showMoodOverridePicker) {
                                            TravelMoodPickerDialog(
                                                selectedMood = activeMood,
                                                onSelect = { tripMoodOverride = it },
                                                onDismiss = { showMoodOverridePicker = false }
                                            )
                                        }

                                        // Optional Places/Highlights Input
                                        Column {
                                            Text(
                                                text = "Must-See Places or Themes (Optional):",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = OnSurface
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            OutlinedTextField(
                                                value = aiPlacesInput,
                                                onValueChange = { aiPlacesInput = it },
                                                placeholder = {
                                                    Text(
                                                        "e.g. Tokyo, Kyoto, Mount Fuji, Shibuya, local street food...",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = OnSurfaceVariant.copy(alpha = 0.6f)
                                                    )
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(SurfaceContainerLow),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = Primary,
                                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                                    focusedTextColor = OnSurface,
                                                    unfocusedTextColor = OnSurface,
                                                    cursorColor = Primary
                                                ),
                                                minLines = 2,
                                                maxLines = 3
                                            )
                                        }

                                        // Duration Selection
                                        Column {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Trip Duration:",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = OnSurface
                                                )
                                                if (effectiveDefaultDays > 0) {
                                                    Text(
                                                        text = "Trip: $effectiveDefaultDays ${if (effectiveDefaultDays == 1) "Day" else "Days"}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Primary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))

                                            val durationOptions = remember(effectiveDefaultDays) {
                                                val base = mutableListOf(3, 5, 7, 10)
                                                if (effectiveDefaultDays !in base && effectiveDefaultDays in 1..30) {
                                                    base.add(effectiveDefaultDays)
                                                    base.sort()
                                                }
                                                base
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .then(if (durationOptions.size > 4) Modifier.horizontalScroll(rememberScrollState()) else Modifier),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                durationOptions.forEach { days ->
                                                    val isSelected = aiDurationDays == days
                                                    Box(
                                                        modifier = Modifier
                                                            .then(if (durationOptions.size <= 4) Modifier.weight(1f) else Modifier.defaultMinSize(minWidth = 72.dp))
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(if (isSelected) PrimaryContainer else SurfaceContainerLow)
                                                            .border(
                                                                1.dp,
                                                                if (isSelected) Primary else Color.White.copy(alpha = 0.2f),
                                                                RoundedCornerShape(12.dp)
                                                            )
                                                            .clickable { aiDurationDays = days }
                                                            .padding(vertical = 10.dp, horizontal = if (durationOptions.size > 4) 10.dp else 4.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = if (days == 1) "1 Day" else "$days Days",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isSelected) OnPrimary else OnSurface,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Daily AI Quota Pill Badge
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(9999.dp))
                                                .background(Color(0xFF0B121D).copy(alpha = 0.75f))
                                                .border(1.dp, Color(0x2606B6D4), RoundedCornerShape(9999.dp))
                                                .padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = PhosphorIcons.Sparkle,
                                                contentDescription = null,
                                                tint = Color(0xFF06B6D4),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Pro Intro Offer  •  $remainingGenerations/${EntitlementManager.DAILY_AI_LIMIT} left today",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        // Action Button
                                        val runAiGeneration: () -> Unit = {
                                            scope.launch {
                                                isExtracting = true
                                                extractionError = null
                                                statusMessage = "Generating personalized $aiDurationDays-day itinerary for $destinationName with Gemini AI..."
                                                val result = GeminiItineraryParser.generateItineraryForCountry(
                                                    countryName = destinationName,
                                                    placesOrPreferences = aiPlacesInput,
                                                    durationDays = aiDurationDays,
                                                    startDate = tripStartDate,
                                                    endDate = tripEndDate,
                                                    travelPreferences = activeTravelPrefs
                                                )
                                                result.onSuccess { events ->
                                                    entitlementManager.recordSuccessfulGeneration()
                                                    draftEvents.clear()
                                                    draftEvents.addAll(events)
                                                    fullEditableText = events.joinToString("\n\n") { event ->
                                                        "• [${event.category.name}] ${event.title}" +
                                                            (if (event.startDateTime.isNotBlank()) "\n  Date: ${event.startDateTime}" else "") +
                                                            (if (event.location.isNotBlank()) "\n  Location: ${event.location}" else "") +
                                                            (if (event.notes.isNotBlank()) "\n  Notes: ${event.notes}" else "")
                                                    }
                                                    reviewFormat = ReviewDisplayFormat.STRUCTURED_CARDS
                                                    isReviewMode = true
                                                    isExtracting = false
                                                    statusMessage = null
                                                }.onFailure { err ->
                                                    isExtracting = false
                                                    extractionError = err.message ?: "Failed to generate itinerary with AI."
                                                }
                                            }
                                        }

                                        if (showParentalConsentDialog) {
                                            FrostedGlassAlertDialog(
                                                onDismissRequest = {
                                                    showParentalConsentDialog = false
                                                    pendingAiGeneration = false
                                                },
                                                title = {
                                                    Text(
                                                        text = "Parent / Guardian Consent Required",
                                                        style = MaterialTheme.typography.titleLarge,
                                                        color = OnSurface,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                },
                                                text = {
                                                    Text(
                                                        text = "Under applicable privacy laws (minimum age ${ageDecision.requiredConsentAge}), a parent or legal guardian must approve before sending trip prompts to Google Gemini AI. Tracking and targeted ads remain disabled.",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = OnSurfaceVariant
                                                    )
                                                },
                                                confirmButton = {
                                                    ClayButton(
                                                        onClick = {
                                                            scope.launch {
                                                                userPrefsRepo.setGuardianVpcVerified(true)
                                                                userPrefsRepo.setAiConsent(true)
                                                                showParentalConsentDialog = false
                                                                if (pendingAiGeneration) {
                                                                    pendingAiGeneration = false
                                                                    runAiGeneration()
                                                                }
                                                            }
                                                        }
                                                    ) {
                                                        Text("I Am Parent/Guardian & Approve", color = Color.White, fontWeight = FontWeight.Bold)
                                                    }
                                                },
                                                dismissButton = {
                                                    TextButton(
                                                        onClick = {
                                                            showParentalConsentDialog = false
                                                            pendingAiGeneration = false
                                                        }
                                                    ) {
                                                        Text("Cancel", color = OnSurfaceVariant)
                                                    }
                                                },
                                                containerColor = SurfaceContainer
                                            )
                                        }

                                        if (showAiConsentDialog) {
                                            FrostedGlassAlertDialog(
                                                onDismissRequest = {
                                                    showAiConsentDialog = false
                                                    pendingAiGeneration = false
                                                },
                                                title = {
                                                    Text(
                                                        text = "AI Cloud Processing Consent",
                                                        style = MaterialTheme.typography.titleLarge,
                                                        color = OnSurface,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                },
                                                text = {
                                                    Text(
                                                        text = "To generate your itinerary, NomadCompass sends your destination, dates, Travel Mood preferences, and optional places to Google's Gemini API. Your local receipts, notes, and PIN are never sent. You can withdraw consent anytime in Settings.",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = OnSurfaceVariant
                                                    )
                                                },
                                                confirmButton = {
                                                    ClayButton(
                                                        onClick = {
                                                            scope.launch {
                                                                userPrefsRepo.setAiConsent(true)
                                                                showAiConsentDialog = false
                                                                if (pendingAiGeneration) {
                                                                    pendingAiGeneration = false
                                                                    runAiGeneration()
                                                                }
                                                            }
                                                        }
                                                    ) {
                                                        Text("I Agree & Generate", color = Color.White, fontWeight = FontWeight.Bold)
                                                    }
                                                },
                                                dismissButton = {
                                                    TextButton(
                                                        onClick = {
                                                            showAiConsentDialog = false
                                                            pendingAiGeneration = false
                                                        }
                                                    ) {
                                                        Text("Not Now", color = OnSurfaceVariant)
                                                    }
                                                },
                                                containerColor = SurfaceContainer
                                            )
                                        }

                                        if (ageDecision.blockedBySupervision) {
                                            Text(
                                                text = "Cloud AI is paused until guardian approval is granted in Google Play Family Link. All offline trip & itinerary tools remain available.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFFF59E0B)
                                            )
                                        }

                                        GlassPillButton(
                                            enabled = remainingGenerations > 0 && !ageDecision.blockedBySupervision,
                                            onClick = {
                                                when {
                                                    ageDecision.requiresParentalConsent && !guardianVpcVerified -> {
                                                        pendingAiGeneration = true
                                                        showParentalConsentDialog = true
                                                    }
                                                    !aiConsentGranted -> {
                                                        pendingAiGeneration = true
                                                        showAiConsentDialog = true
                                                    }
                                                    else -> runAiGeneration()
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            contentPadding = PaddingValues(vertical = 14.dp)
                                        ) {
                                            Icon(
                                                imageVector = PhosphorIcons.Sparkle,
                                                contentDescription = null,
                                                tint = Primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (remainingGenerations > 0) {
                                                    "Generate Itinerary with Gemini"
                                                } else {
                                                    "Daily Limit Reached • Resets Midnight"
                                                },
                                                color = Primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        if (remainingGenerations == 0) {
                                            Text(
                                                text = "You've used all 10 free AI generations for today. Your saved itineraries remain available offline.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF94A3B8),
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                } else {
                                    // ── DOCUMENT INGESTION TABS (PDF / IMAGE / HTML / PASTE) ──
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            items(ExtractorSourceTab.entries) { tab ->
                                                val isSelected = tab == activeSourceTab
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(9999.dp))
                                                        .background(
                                                            if (isSelected) PrimaryContainer else Color.White.copy(alpha = if (isDark) 0.10f else 0.18f)
                                                        )
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (isSelected) Primary else Color.White.copy(alpha = if (isDark) 0.20f else 0.35f),
                                                            shape = RoundedCornerShape(9999.dp)
                                                        )
                                                        .clickable {
                                                            activeSourceTab = tab
                                                            extractionError = null
                                                        }
                                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = tab.icon,
                                                            contentDescription = null,
                                                            tint = if (isSelected) OnPrimary else OnSurface,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Text(
                                                            text = tab.title,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isSelected) OnPrimary else OnSurface,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                        ) {
                                            when (activeSourceTab) {
                                                ExtractorSourceTab.SCREENSHOT -> {
                                                    SourcePickerCard(
                                                        icon = PhosphorIcons.FileImage,
                                                        title = "Screenshots & Photos (ML Kit)",
                                                        subtitle = "Extracts flight tickets, boarding passes, and hotel vouchers using Google ML Kit on-device text recognition.",
                                                        buttonText = "Select Screenshot / Photo",
                                                        onSelect = { imagePicker.launch("image/*") }
                                                    )
                                                }
                                                ExtractorSourceTab.PDF_DOC -> {
                                                    SourcePickerCard(
                                                        icon = PhosphorIcons.FileText,
                                                        title = "PDF Travel Documents (PDFBox)",
                                                        subtitle = "Extracts text from digital PDF flight itineraries, e-visas, or travel vouchers on-device without cloud uploads.",
                                                        buttonText = "Select PDF File",
                                                        onSelect = { pdfPicker.launch("application/pdf") }
                                                    )
                                                }
                                                ExtractorSourceTab.PASTE_TEXT -> {
                                                    Column(modifier = Modifier.fillMaxSize()) {
                                                        Text(
                                                            text = "Paste email confirmations, flight details, or hotel booking text below:",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = OnSurfaceVariant
                                                        )
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        OutlinedTextField(
                                                            value = pastedText,
                                                            onValueChange = { pastedText = it },
                                                            placeholder = {
                                                                Text(
                                                                    "Example:\nFlight SQ 321 from SIN to LHR on 15 Oct 2026 at 09:00, PNR: 7J9KL2\nStay at Grand Hyatt Bali, Check-in: 2026-10-18, Check-out: 2026-10-25\nTemple Tour Uluwatu on 2026-10-19 at 14:00...",
                                                                    style = MaterialTheme.typography.bodySmall,
                                                                    color = OnSurfaceVariant.copy(alpha = 0.5f)
                                                                )
                                                            },
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .weight(1f)
                                                                .clip(RoundedCornerShape(16.dp))
                                                                .background(SurfaceContainerLow),
                                                            colors = OutlinedTextFieldDefaults.colors(
                                                                focusedBorderColor = Primary,
                                                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                                                focusedTextColor = OnSurface,
                                                                unfocusedTextColor = OnSurface,
                                                                cursorColor = Primary
                                                            )
                                                        )
                                                        Spacer(modifier = Modifier.height(14.dp))
                                                        GlassPillButton(
                                                            onClick = {
                                                                scope.launch {
                                                                    isExtracting = true
                                                                    extractionError = null
                                                                    statusMessage = "Parsing travel text on-device..."
                                                                    val result = OfflineDocumentExtractor.extractFromRawText(pastedText)
                                                                    result.onSuccess { text ->
                                                                        processExtractedText(text)
                                                                    }.onFailure { err ->
                                                                        isExtracting = false
                                                                        extractionError = err.message ?: "Failed to parse text"
                                                                    }
                                                                }
                                                            },
                                                            modifier = Modifier.fillMaxWidth(),
                                                            contentPadding = PaddingValues(vertical = 14.dp)
                                                        ) {
                                                            Icon(imageVector = PhosphorIcons.Sparkle, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text("Parse & Extract Itinerary", color = Primary, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                                ExtractorSourceTab.HTML_FILE -> {
                                                    SourcePickerCard(
                                                        icon = PhosphorIcons.GlobeSimple,
                                                        title = "Saved Web / HTML File",
                                                        subtitle = "Parses web itineraries, saved booking pages, or local HTML documents via Jsoup.",
                                                        buttonText = "Select HTML File",
                                                        onSelect = { htmlPicker.launch("text/html") }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // ── STEP 2: CATEGORIZED REVIEW & EDITABLE TEXT FIELD ──

                            // Top Info Bar: Category stats + View Mode Switcher
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val flightsCount = draftEvents.count { it.category == ItineraryCategory.FLIGHT }
                                    val hotelCount = draftEvents.count { it.category == ItineraryCategory.ACCOMMODATION }
                                    val plansCount = draftEvents.count { it.category != ItineraryCategory.FLIGHT && it.category != ItineraryCategory.ACCOMMODATION }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = PhosphorIcons.AirplaneTilt,
                                            contentDescription = null,
                                            tint = Primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "$flightsCount  •  🏨 $hotelCount  •  🎯 $plansCount",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Toggle: Text Editor vs Cards
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9999.dp))
                                        .background(Color.White.copy(alpha = if (isDark) 0.10f else 0.20f))
                                        .border(1.dp, Primary.copy(alpha = 0.35f), RoundedCornerShape(9999.dp))
                                        .padding(2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9999.dp))
                                            .background(if (reviewFormat == ReviewDisplayFormat.EDITABLE_TEXT) PrimaryContainer else Color.Transparent)
                                            .clickable { reviewFormat = ReviewDisplayFormat.EDITABLE_TEXT }
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = PhosphorIcons.PencilLine,
                                                contentDescription = null,
                                                tint = if (reviewFormat == ReviewDisplayFormat.EDITABLE_TEXT) OnPrimary else OnSurface,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Text Editor",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 11.sp,
                                                color = if (reviewFormat == ReviewDisplayFormat.EDITABLE_TEXT) OnPrimary else OnSurface,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9999.dp))
                                            .background(if (reviewFormat == ReviewDisplayFormat.STRUCTURED_CARDS) PrimaryContainer else Color.Transparent)
                                            .clickable {
                                                syncDraftEventsFromText()
                                                reviewFormat = ReviewDisplayFormat.STRUCTURED_CARDS
                                            }
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = PhosphorIcons.ListBullets,
                                                contentDescription = null,
                                                tint = if (reviewFormat == ReviewDisplayFormat.STRUCTURED_CARDS) OnPrimary else OnSurface,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Cards (${draftEvents.size})",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 11.sp,
                                                color = if (reviewFormat == ReviewDisplayFormat.STRUCTURED_CARDS) OnPrimary else OnSurface,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Categorized Section Selector Tabs (Flights, Accommodations, Plans, All)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(ReviewModeTab.entries) { tab ->
                                    val isSelected = tab == activeReviewSection
                                    val badgeCount = when (tab) {
                                        ReviewModeTab.ALL -> draftEvents.size
                                        ReviewModeTab.FLIGHTS -> draftEvents.count { it.category == ItineraryCategory.FLIGHT }
                                        ReviewModeTab.ACCOMMODATIONS -> draftEvents.count { it.category == ItineraryCategory.ACCOMMODATION }
                                        ReviewModeTab.PLANS -> draftEvents.count { it.category != ItineraryCategory.FLIGHT && it.category != ItineraryCategory.ACCOMMODATION }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9999.dp))
                                            .background(
                                                if (isSelected) PrimaryContainer else Color.White.copy(alpha = if (isDark) 0.10f else 0.18f)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) Primary else Color.White.copy(alpha = if (isDark) 0.20f else 0.35f),
                                                shape = RoundedCornerShape(9999.dp)
                                            )
                                            .clickable {
                                                activeReviewSection = tab
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = null,
                                            tint = if (isSelected) OnPrimary else OnSurface,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${tab.title} ($badgeCount)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) OnPrimary else OnSurface,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Main Workspace: Editable Text Field OR Structured Cards
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                if (reviewFormat == ReviewDisplayFormat.EDITABLE_TEXT) {
                                    // ── EDITABLE TEXT FIELD VIEW ──
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = when (activeReviewSection) {
                                                    ReviewModeTab.ALL -> "Review and adjust all categorized sections below:"
                                                    ReviewModeTab.FLIGHTS -> "Review and adjust extracted Flights:"
                                                    ReviewModeTab.ACCOMMODATIONS -> "Review and adjust extracted Accommodations:"
                                                    ReviewModeTab.PLANS -> "Review and adjust extracted Plans & Activities:"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant
                                            )

                                            // Re-parse button
                                            TextButton(
                                                onClick = { syncDraftEventsFromText() },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Icon(imageVector = PhosphorIcons.ArrowsClockwise, contentDescription = null, tint = Primary, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Update Cards", color = Primary, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Determine which text is being edited in this view
                                        val currentTextToEdit = when (activeReviewSection) {
                                            ReviewModeTab.ALL -> fullEditableText
                                            ReviewModeTab.FLIGHTS -> categorizedText.flightsText
                                            ReviewModeTab.ACCOMMODATIONS -> categorizedText.accommodationsText
                                            ReviewModeTab.PLANS -> categorizedText.plansText
                                        }

                                        val placeholderText = when (activeReviewSection) {
                                            ReviewModeTab.ALL -> "=== FLIGHTS ===\nFlight SQ 321, 2026-10-15 09:00, PNR: 7J9KL2\n\n=== ACCOMMODATIONS ===\nGrand Hyatt Bali, Check-in: 2026-10-18\n\n=== PLANS ===\nTemple tour at 14:00..."
                                            ReviewModeTab.FLIGHTS -> "Enter or adjust flight legs:\nFlight SQ 321 from SIN to LHR on 15 Oct 2026 at 09:00, PNR: 7J9KL2"
                                            ReviewModeTab.ACCOMMODATIONS -> "Enter or adjust hotel details:\nGrand Hyatt Bali, Check-in: 2026-10-18, Check-out: 2026-10-25"
                                            ReviewModeTab.PLANS -> "Enter or adjust tours, activities, or trains:\nUluwatu Temple Tour on 2026-10-19 at 14:00"
                                        }

                                        OutlinedTextField(
                                            value = currentTextToEdit,
                                            onValueChange = { newText ->
                                                when (activeReviewSection) {
                                                    ReviewModeTab.ALL -> {
                                                        fullEditableText = newText
                                                        categorizedText = ItineraryCategorizer.parseFromFormattedString(newText)
                                                    }
                                                    ReviewModeTab.FLIGHTS -> {
                                                        categorizedText = categorizedText.copy(flightsText = newText)
                                                        fullEditableText = categorizedText.toFormattedString()
                                                    }
                                                    ReviewModeTab.ACCOMMODATIONS -> {
                                                        categorizedText = categorizedText.copy(accommodationsText = newText)
                                                        fullEditableText = categorizedText.toFormattedString()
                                                    }
                                                    ReviewModeTab.PLANS -> {
                                                        categorizedText = categorizedText.copy(plansText = newText)
                                                        fullEditableText = categorizedText.toFormattedString()
                                                    }
                                                }
                                            },
                                            placeholder = {
                                                Text(
                                                    text = placeholderText,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = OnSurfaceVariant.copy(alpha = 0.5f)
                                                )
                                            },
                                            textStyle = TextStyle(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp,
                                                color = OnSurface
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(SurfaceContainerLow),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Primary,
                                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                                focusedTextColor = OnSurface,
                                                unfocusedTextColor = OnSurface,
                                                cursorColor = Primary
                                            )
                                        )
                                    }
                                } else {
                                    // ── STRUCTURED CARDS VIEW ──
                                    val filteredCards = when (activeReviewSection) {
                                        ReviewModeTab.ALL -> draftEvents
                                        ReviewModeTab.FLIGHTS -> draftEvents.filter { it.category == ItineraryCategory.FLIGHT }
                                        ReviewModeTab.ACCOMMODATIONS -> draftEvents.filter { it.category == ItineraryCategory.ACCOMMODATION }
                                        ReviewModeTab.PLANS -> draftEvents.filter { it.category != ItineraryCategory.FLIGHT && it.category != ItineraryCategory.ACCOMMODATION }
                                    }

                                    if (filteredCards.isEmpty()) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "No events in ${activeReviewSection.title}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = OnSurfaceVariant
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                TextButton(onClick = { reviewFormat = ReviewDisplayFormat.EDITABLE_TEXT }) {
                                                    Text("Switch to Text Editor to type or paste", color = Primary)
                                                }
                                            }
                                        }
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            itemsIndexed(filteredCards, key = { _, item -> item.id }) { index, item ->
                                                DraftEventItemCard(
                                                    draft = item,
                                                    onUpdate = { updated ->
                                                        val mainIdx = draftEvents.indexOfFirst { it.id == item.id }
                                                        if (mainIdx != -1) draftEvents[mainIdx] = updated
                                                    },
                                                    onDelete = {
                                                        draftEvents.removeAll { it.id == item.id }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (activeMainMode == ExtractorMainMode.AI_GENERATE) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { if (!aiOutputReported) showReportAiDialog = true },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = PhosphorIcons.WarningCircle,
                                            contentDescription = null,
                                            tint = if (aiOutputReported) Color(0xFF10B981) else Color(0xFF94A3B8),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (aiOutputReported) "Reported • Thank you" else "Report AI Output",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (aiOutputReported) Color(0xFF10B981) else Color(0xFF94A3B8)
                                        )
                                    }
                                }
                            }

                            if (showReportAiDialog) {
                                val reportReasons = listOf("Inaccurate info", "Offensive or unsafe", "Spam / off-topic", "Other")
                                var selectedReason by remember { mutableStateOf(reportReasons.first()) }
                                FrostedGlassAlertDialog(
                                    onDismissRequest = { showReportAiDialog = false },
                                    title = {
                                        Text(
                                            text = "Report AI Itinerary",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = OnSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    text = {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "Help us keep AI-generated travel plans safe and accurate. Select a reason:",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant
                                            )
                                            reportReasons.forEach { reason ->
                                                val isSelected = reason == selectedReason
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (isSelected) Color(0xFF06B6D4).copy(alpha = 0.16f) else SurfaceContainerLow)
                                                        .border(
                                                            1.dp,
                                                            if (isSelected) Color(0xFF06B6D4) else Color(0x1AFFFFFF),
                                                            RoundedCornerShape(10.dp)
                                                        )
                                                        .clickable { selectedReason = reason }
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = reason,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = if (isSelected) Color.White else OnSurfaceVariant,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    confirmButton = {
                                        ClayButton(
                                            onClick = {
                                                aiOutputReported = true
                                                showReportAiDialog = false
                                                android.widget.Toast.makeText(
                                                    context,
                                                    "Report submitted ($selectedReason). Draft discarded.",
                                                    android.widget.Toast.LENGTH_SHORT
                                                ).show()
                                                draftEvents.clear()
                                                isReviewMode = false
                                            }
                                        ) {
                                            Text("Submit & Discard", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showReportAiDialog = false }) {
                                            Text("Cancel", color = OnSurfaceVariant)
                                        }
                                    },
                                    containerColor = SurfaceContainer
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // ── ACTION BUTTONS: Back to Ingest & Save ──
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TextButton(
                                    onClick = { isReviewMode = false },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Back to Ingest", color = OnSurfaceVariant)
                                }

                                GlassPillButton(
                                    onClick = {
                                        scope.launch {
                                            // ponytail: draftEvents holds the cards to save; only parse if empty
                                            if (draftEvents.isEmpty()) {
                                                val synced = ItineraryCategorizer.parseToDraftEvents(categorizedText, destinationName)
                                                draftEvents.addAll(synced)
                                            }

                                            val confirmedEvents = draftEvents.filter { it.isSelected }.map { draft ->
                                                ItineraryEvent(
                                                    tripId = tripId,
                                                    title = draft.title.ifBlank { "Travel Event" },
                                                    category = draft.category,
                                                    location = draft.location,
                                                    startDateTime = draft.startDateTime,
                                                    endDateTime = draft.endDateTime,
                                                    confirmationCode = draft.confirmationCode,
                                                    notes = draft.notes
                                                )
                                            }

                                            if (isProUnlocked || activeMainMode != ExtractorMainMode.AI_GENERATE) {
                                                onSaveEvents(confirmedEvents)
                                                onDismiss()
                                            } else {
                                                extractionError = "NomadCompass Pro is required to save AI-generated itineraries."
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(2f),
                                    contentPadding = PaddingValues(vertical = 12.dp)
                                ) {
                                    Icon(imageVector = PhosphorIcons.Check, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Save Itinerary", color = Primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Error feedback banner
                        AnimatedVisibility(visible = extractionError != null) {
                            extractionError?.let { err ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFE53935).copy(alpha = 0.15f))
                                        .border(1.dp, Color(0xFFE53935).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = "⚠️ $err",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFFF8A80)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full-screen blurred loading overlay during AI generation / extraction
            AnimatedVisibility(
                visible = isExtracting,
                enter = androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.fadeOut()
            ) {
                val composition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(R.raw.ai_itinerary_loading)
                )
                val shuffledMessages = remember(isExtracting) { ITINERARY_LOADING_MESSAGES.shuffled() }
                var msgIndex by remember(isExtracting) { androidx.compose.runtime.mutableIntStateOf(0) }
                var isBlurringOut by remember { mutableStateOf(false) }

                androidx.compose.runtime.LaunchedEffect(isExtracting) {
                    while (isExtracting) {
                        delay(5000L)
                        isBlurringOut = true
                        delay(240L)
                        msgIndex = (msgIndex + 1) % shuffledMessages.size
                        isBlurringOut = false
                    }
                }

                val textBlur by animateDpAsState(
                    targetValue = if (isBlurringOut) 8.dp else 0.dp,
                    animationSpec = tween(durationMillis = 240),
                    label = "loadingMsgBlur"
                )
                val textAlpha by animateFloatAsState(
                    targetValue = if (isBlurringOut) 0f else 1f,
                    animationSpec = tween(durationMillis = 240),
                    label = "loadingMsgAlpha"
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0B121D).copy(alpha = 0.65f))
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        LottieAnimation(
                            composition = composition,
                            iterations = LottieConstants.IterateForever,
                            modifier = Modifier
                                .width(240.dp)
                                .height(72.dp)
                        )
                        Text(
                            text = shuffledMessages[msgIndex],
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier
                                .then(if (textBlur > 0.dp) Modifier.blur(textBlur) else Modifier)
                                .alpha(textAlpha)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SourcePickerCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    buttonText: String,
    onSelect: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Primary.copy(alpha = 0.15f))
                    .border(1.5.dp, Primary.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Primary, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = OnSurface,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            GlassPillButton(
                onClick = onSelect,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(buttonText, color = Primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DraftEventItemCard(
    draft: DraftItineraryEvent,
    onUpdate: (DraftItineraryEvent) -> Unit,
    onDelete: () -> Unit,
) {
    var isExpanded by remember { mutableStateOf(false) }

    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        backgroundColor = if (draft.isSelected) SurfaceContainerLow else SurfaceContainerLow.copy(alpha = 0.4f)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Selection checkbox + Title + Category Pill + Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onUpdate(draft.copy(isSelected = !draft.isSelected)) }
                ) {
                    Icon(
                        imageVector = if (draft.isSelected) PhosphorIcons.CheckCircle else PhosphorIcons.Circle,
                        contentDescription = null,
                        tint = if (draft.isSelected) Primary else OnSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = draft.title.ifBlank { "Untitled Event" },
                        style = MaterialTheme.typography.titleSmall,
                        color = OnSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Category Badge
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(draft.category.defaultColor.copy(alpha = 0.18f))
                            .border(1.dp, draft.category.defaultColor.copy(alpha = 0.35f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (draft.category == ItineraryCategory.FLIGHT) {
                                Icon(
                                    imageVector = PhosphorIcons.AirplaneTilt,
                                    contentDescription = null,
                                    tint = draft.category.defaultColor,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = draft.category.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = draft.category.defaultColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Text(
                                    text = "${draft.category.emoji} ${draft.category.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = draft.category.defaultColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = PhosphorIcons.Trash,
                            contentDescription = "Delete",
                            tint = OnSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sub-details summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (draft.startDateTime.isNotBlank()) {
                    Text(
                        text = "📅 ${draft.startDateTime}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (draft.confirmationCode.isNotBlank()) {
                    Text(
                        text = "🔖 ${draft.confirmationCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (draft.location.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "📍 ${draft.location}",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            }

            // Expandable Edit Fields
            TextButton(
                onClick = { isExpanded = !isExpanded },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = if (isExpanded) "Hide Edit Fields ▲" else "Edit Event Details ▼",
                    style = MaterialTheme.typography.labelSmall,
                    color = Primary
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Title Edit Field
                    OutlinedTextField(
                        value = draft.title,
                        onValueChange = { onUpdate(draft.copy(title = it)) },
                        label = { Text("Event Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    // Category Selector
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(ItineraryCategory.entries) { cat ->
                            val isCatSelected = cat == draft.category
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isCatSelected) cat.defaultColor else Color.White.copy(alpha = 0.08f))
                                    .border(1.dp, cat.defaultColor.copy(alpha = 0.4f), CircleShape)
                                    .clickable { onUpdate(draft.copy(category = cat)) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (cat == ItineraryCategory.FLIGHT) {
                                        Icon(
                                            imageVector = PhosphorIcons.AirplaneTilt,
                                            contentDescription = null,
                                            tint = if (isCatSelected) OnPrimary else OnSurface,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = cat.displayName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCatSelected) OnPrimary else OnSurface,
                                            fontSize = 10.sp,
                                            fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    } else {
                                        Text(
                                            text = "${cat.emoji} ${cat.displayName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCatSelected) OnPrimary else OnSurface,
                                            fontSize = 10.sp,
                                            fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Location Field
                    OutlinedTextField(
                        value = draft.location,
                        onValueChange = { onUpdate(draft.copy(location = it)) },
                        label = { Text("Location / Route") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    // Date & Time Fields
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draft.startDateTime,
                            onValueChange = { onUpdate(draft.copy(startDateTime = it)) },
                            label = { Text("Start Date/Time") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                        OutlinedTextField(
                            value = draft.endDateTime,
                            onValueChange = { onUpdate(draft.copy(endDateTime = it)) },
                            label = { Text("End Date/Time") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                    }

                    // Confirmation Code Field
                    OutlinedTextField(
                        value = draft.confirmationCode,
                        onValueChange = { onUpdate(draft.copy(confirmationCode = it)) },
                        label = { Text("Confirmation Code / PNR") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                }
            }
        }
    }
}
