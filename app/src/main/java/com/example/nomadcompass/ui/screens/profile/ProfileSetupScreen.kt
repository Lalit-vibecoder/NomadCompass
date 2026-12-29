package com.example.nomadcompass.ui.screens.profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.example.nomadcompass.ui.theme.icons.PhosphorIcons
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.nomadcompass.data.repository.EntitlementManager
import com.example.nomadcompass.ui.components.ClayButton
import com.example.nomadcompass.ui.components.ClayCard
import com.example.nomadcompass.ui.components.ClayPill
import com.example.nomadcompass.ui.components.ClaySlidingTabRow
import com.example.nomadcompass.ui.components.TravelMoodSheet
import com.example.nomadcompass.ui.components.bounceClick
import com.example.nomadcompass.ui.theme.ActionPrimary
import com.example.nomadcompass.ui.theme.Background
import com.example.nomadcompass.ui.theme.Error
import com.example.nomadcompass.ui.theme.GlassCardBackground
import com.example.nomadcompass.ui.theme.OnPrimary
import com.example.nomadcompass.ui.theme.OnPrimaryContainer
import com.example.nomadcompass.ui.theme.OnSurface
import com.example.nomadcompass.ui.theme.OnSurfaceVariant
import com.example.nomadcompass.ui.theme.Primary
import com.example.nomadcompass.ui.theme.PrimaryContainer
import com.example.nomadcompass.ui.theme.Secondary
import com.example.nomadcompass.ui.theme.SecondaryContainer
import com.example.nomadcompass.ui.theme.SurfaceContainer
import com.example.nomadcompass.ui.theme.SurfaceContainerHigh
import com.example.nomadcompass.ui.theme.SurfaceContainerLow
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.PaddingValues

import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.ui.draw.blur
import androidx.compose.ui.res.painterResource
import com.example.nomadcompass.R
import com.example.nomadcompass.ui.components.FrostedGlassAlertDialog
import com.example.nomadcompass.ui.components.GlassPillButton
import com.example.nomadcompass.ui.components.LegalDocType
import com.example.nomadcompass.ui.components.LegalDocumentDialog
import com.example.nomadcompass.ui.theme.SurfaceContainerLowest
import java.io.File

@Composable
fun ProfileSetupScreen(
    viewModel: ProfileSetupViewModel,
    onContinue: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            viewModel.onSavedHandled()
            onContinue()
        }
    }

    // Photo picker launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onPhotoSelected(context, uri)
        }
    }

    // Background Wallpaper picker launcher
    val bgPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onBgPhotoSelected(context, uri)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.exportAllData(uri) { success ->
                Toast.makeText(
                    context,
                    if (success) "Data exported successfully" else "Export failed",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    var showDeleteAllConfirm by remember { mutableStateOf(false) }
    var activeLegalDoc by remember { mutableStateOf<LegalDocType?>(null) }

    val currencies = listOf("USD", "EUR", "GBP", "JPY", "AUD", "CAD", "SGD", "BRL", "INR")
    var countryDropdownExpanded by remember { mutableStateOf(false) }
    var currencyDropdownExpanded by remember { mutableStateOf(false) }

    var activeTab by remember { mutableStateOf("Preferences") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header Title with Glass Icon Badge matching PlannerScreen
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.28f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.GearSix,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = if (uiState.isExistingProfile) "Nomad Settings" else "Welcome to NomadCompass",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = OnSurface
                    )
                    Text(
                        text = if (uiState.isExistingProfile) {
                            "Profile preferences, security, FAQs, and support"
                        } else {
                            "Set up your travel profile & offline defaults"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
            }

            if (uiState.isExistingProfile) {
                // Tab Selector: Preferences vs Help & Support vs About
                ClaySlidingTabRow(
                    tabs = listOf("Preferences", "Help & Support", "About"),
                    selectedTab = activeTab,
                    onTabSelected = { activeTab = it },
                    fontSize = 11.5.sp,
                    labelProvider = { it }
                )
            }

            when (activeTab) {
                "Help & Support" -> {
                    HelpSupportSection(
                        modifier = Modifier.padding(bottom = 32.dp)
                    )
                }
                "About" -> {
                    AboutLicensesSection(
                        modifier = Modifier.padding(bottom = 32.dp)
                    )
                }
                else -> {
                    // Avatar Photo Upload Section
                val photoFile = if (!uiState.photoUri.isNullOrBlank()) File(uiState.photoUri!!) else null

                Box(
                    modifier = Modifier
                        .size(108.dp)
                    .bounceClick(scaleDown = 0.94f) {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(SecondaryContainer)
                        .border(2.5.dp, Primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoFile != null && photoFile.exists()) {
                        AsyncImage(
                            model = photoFile,
                            contentDescription = "Profile Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = PhosphorIcons.UserCircle,
                            contentDescription = "Add Avatar",
                            tint = Secondary,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                }

                // Camera Badge Button
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(Primary)
                        .border(2.dp, Background, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = PhosphorIcons.Camera,
                        contentDescription = "Upload Photo",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Main Form Card
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                backgroundColor = GlassCardBackground
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.SlidersHorizontal,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Personal Preferences",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Identity, home passport & base currency",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }

                    // Full Name Field
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "FULL NAME *",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        OutlinedTextField(
                            value = uiState.fullName,
                            onValueChange = viewModel::onFullNameChanged,
                            placeholder = { Text("e.g. Alex Rivera", color = OnSurfaceVariant.copy(alpha = 0.5f)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = PhosphorIcons.UserCircle,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            singleLine = true,
                            isError = uiState.errorMessage != null,
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedContainerColor = SurfaceContainerLow,
                                unfocusedContainerColor = SurfaceContainerLow,
                                focusedTextColor = OnSurface,
                                unfocusedTextColor = OnSurface,
                                cursorColor = Primary,
                            )
                        )
                    }

                    // Home Country Selection
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "HOME COUNTRY / PASSPORT *",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        val selectedCountry = uiState.availableCountries.firstOrNull { it.cca3 == uiState.homeCountryCca3 }
                        val hasCountrySelected = uiState.homeCountryCca3.isNotBlank()
                        val countryDisplayText = selectedCountry?.let { "${it.flagEmoji} ${it.commonName}" }
                            ?: if (hasCountrySelected) uiState.homeCountryCca3 else "Select your home country"

                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainerLow)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                    .bounceClick { countryDropdownExpanded = true }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = PhosphorIcons.GlobeSimple,
                                        contentDescription = null,
                                        tint = Secondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = countryDisplayText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (hasCountrySelected) OnSurface else OnSurfaceVariant.copy(alpha = 0.5f),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Icon(
                                    imageVector = PhosphorIcons.CaretDown,
                                    contentDescription = null,
                                    tint = OnSurfaceVariant
                                )
                            }

                            DropdownMenu(
                                expanded = countryDropdownExpanded,
                                onDismissRequest = { countryDropdownExpanded = false },
                                modifier = Modifier.background(SurfaceContainerHigh)
                            ) {
                                uiState.availableCountries.forEach { country ->
                                    DropdownMenuItem(
                                        text = { Text("${country.flagEmoji} ${country.commonName}", color = OnSurface) },
                                        onClick = {
                                            viewModel.onHomeCountryChanged(country.cca3)
                                            countryDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Base Currency Selection
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "BASE EXPENSE CURRENCY",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceContainerLow)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                    .bounceClick { currencyDropdownExpanded = true }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = PhosphorIcons.Coins,
                                        contentDescription = null,
                                        tint = Primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = uiState.baseCurrencyCode,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OnSurface,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Icon(
                                    imageVector = PhosphorIcons.CaretDown,
                                    contentDescription = null,
                                    tint = OnSurfaceVariant
                                )
                            }

                            DropdownMenu(
                                expanded = currencyDropdownExpanded,
                                onDismissRequest = { currencyDropdownExpanded = false },
                                modifier = Modifier.background(SurfaceContainerHigh)
                            ) {
                                currencies.forEach { curr ->
                                    DropdownMenuItem(
                                        text = { Text(curr, color = OnSurface) },
                                        onClick = {
                                            viewModel.onBaseCurrencyChanged(curr)
                                            currencyDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Temperature Unit Preference
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "TEMPERATURE SCALE",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        ClaySlidingTabRow(
                            tabs = listOf("C", "F"),
                            selectedTab = uiState.tempUnit,
                            onTabSelected = viewModel::onTempUnitChanged,
                            labelProvider = { if (it == "C") "Celsius (°C)" else "Fahrenheit (°F)" }
                        )
                    }

                    // Travel Mood & AI Persona
                    var showTravelMoodSheet by remember { mutableStateOf(false) }
                    if (showTravelMoodSheet) {
                        TravelMoodSheet(
                            initialPreferences = uiState.travelPreferences,
                            onDismiss = { showTravelMoodSheet = false },
                            onSave = { mood, pace, budget, dietary ->
                                viewModel.saveTravelPreferences(mood, pace, budget, dietary)
                                showTravelMoodSheet = false
                            }
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "TRAVEL MOOD & AI PERSONA",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainerLow)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                .bounceClick { showTravelMoodSheet = true }
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = uiState.travelPreferences.mood.icon,
                                    contentDescription = null,
                                    tint = Color(0xFF06B6D4),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = uiState.travelPreferences.mood.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurface,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFF06B6D4).copy(alpha = 0.16f))
                                    .border(1.dp, Color(0xFF06B6D4).copy(alpha = 0.4f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${uiState.travelPreferences.pace.label} • ${uiState.travelPreferences.budget.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF06B6D4),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.isExistingProfile) {
            // Plan & AI Usage Card
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 24.dp,
                backgroundColor = GlassCardBackground
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "PLAN & AI USAGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "NomadCompass Pro",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF10B981).copy(alpha = 0.20f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Free Intro Offer",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF10B981),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "Unlimited offline saving & Travel Moods unlocked.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                    val usedCount = uiState.aiGenerationsUsedToday.coerceIn(0, EntitlementManager.DAILY_AI_LIMIT)
                    val progressFraction = usedCount.toFloat() / EntitlementManager.DAILY_AI_LIMIT.toFloat()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF06B6D4), Color(0xFF10B981))
                                    )
                                )
                        )
                    }
                    Text(
                        text = "$usedCount / ${EntitlementManager.DAILY_AI_LIMIT} AI generations used today",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            // Privacy & Data Controls Card
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                backgroundColor = GlassCardBackground
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.ShieldCheck,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Privacy & Data Controls",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Manage AI consent, data export & erasure",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Age Assurance: ${uiState.ageDecision.policyReason}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (uiState.ageDecision.isMinor || uiState.ageDecision.blockedBySupervision) {
                            Color(0xFF10B981)
                        } else {
                            OnSurfaceVariant
                        }
                    )

                    if (uiState.ageDecision.requiresParentalConsent) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = "Parent / Guardian Consent (VPC)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurface,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Required before Cloud AI features can be used under age ${uiState.ageDecision.requiredConsentAge}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }
                            Switch(
                                checked = uiState.guardianVpcVerified,
                                onCheckedChange = { viewModel.setGuardianVpcVerified(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF10B981),
                                    uncheckedThumbColor = OnSurfaceVariant,
                                    uncheckedTrackColor = Color(0xFF1E293B)
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "AI Cloud Processing Consent",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurface,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Send trip prompts to Google Gemini for itinerary generation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.aiConsentGranted,
                            onCheckedChange = { viewModel.setAiConsent(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF06B6D4),
                                uncheckedThumbColor = OnSurfaceVariant,
                                uncheckedTrackColor = Color(0xFF1E293B)
                            )
                        )
                    }

                    ClayButton(
                        onClick = {
                            exportLauncher.launch("nomadcompass_export_${java.time.LocalDate.now()}.json")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = Color(0xFF06B6D4).copy(alpha = 0.16f),
                        contentColor = Color(0xFF06B6D4)
                    ) {
                        Text("Export My Data (JSON)", fontWeight = FontWeight.SemiBold)
                    }

                    ClayButton(
                        onClick = { showDeleteAllConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = Color(0xFFEF4444).copy(alpha = 0.16f),
                        contentColor = Color(0xFFEF4444)
                    ) {
                        Text("Delete All App Data", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (showDeleteAllConfirm) {
                FrostedGlassAlertDialog(
                    onDismissRequest = { showDeleteAllConfirm = false },
                    title = {
                        Text(
                            text = "Delete All App Data?",
                            color = OnSurface,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = "This permanently erases your local profile, trips, expenses, itinerary events, packing items, attached files, and preferences from this device. This cannot be undone.",
                            color = OnSurfaceVariant
                        )
                    },
                    confirmButton = {
                        ClayButton(
                            onClick = {
                                viewModel.deleteAllAppData {
                                    showDeleteAllConfirm = false
                                    Toast.makeText(
                                        context,
                                        "All local app data deleted",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            containerColor = Color(0xFFEF4444),
                            contentColor = Color.White
                        ) {
                            Text("Delete Everything", fontWeight = FontWeight.SemiBold)
                        }
                    },
                    dismissButton = {
                        androidx.compose.material3.TextButton(
                            onClick = { showDeleteAllConfirm = false }
                        ) {
                            Text("Cancel", color = OnSurfaceVariant)
                        }
                    }
                )
            }

            } // end if (uiState.isExistingProfile)

            // App Background Wallpaper & Blurriness Card
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                backgroundColor = GlassCardBackground
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.FileImage,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "App Background Wallpaper",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Upload custom wallpaper & adjust blur level",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }

                    // Live Wallpaper Preview Window
                    val customBgFile = if (!uiState.bgPhotoUri.isNullOrBlank()) File(uiState.bgPhotoUri!!) else null
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        val blurModifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (uiState.bgBlurRadius > 0f) Modifier.blur(uiState.bgBlurRadius.dp)
                                else Modifier
                            )

                        if (customBgFile != null && customBgFile.exists()) {
                            AsyncImage(
                                model = customBgFile,
                                contentDescription = "Custom Background Preview",
                                contentScale = ContentScale.Crop,
                                modifier = blurModifier
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.app_default_bg),
                                contentDescription = "Default Background Preview",
                                contentScale = ContentScale.Crop,
                                modifier = blurModifier
                            )
                        }

                        // Gradient overlay with status badge
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.35f))
                        )

                        // Badge showing current source
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9999.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(9999.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (customBgFile != null && customBgFile.exists()) "📷 Custom Wallpaper" else "🎡 Default Ferris Wheel",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Wallpaper Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassPillButton(
                            onClick = {
                                bgPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1.2f),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(imageVector = PhosphorIcons.UploadSimple, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload Photo", style = MaterialTheme.typography.labelMedium, color = Primary, fontWeight = FontWeight.Bold)
                        }

                        if (!uiState.bgPhotoUri.isNullOrBlank()) {
                            GlassPillButton(
                                onClick = { viewModel.onResetDefaultBg(context) },
                                modifier = Modifier.weight(0.9f),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(imageVector = PhosphorIcons.ArrowsClockwise, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reset Default", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            }
                        }
                    }

                    // Blur Slider Section
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "BLURRINESS LEVEL",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "${uiState.bgBlurRadius.toInt()} dp",
                                style = MaterialTheme.typography.labelMedium,
                                color = Primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Slider(
                            value = uiState.bgBlurRadius,
                            onValueChange = viewModel::onBgBlurRadiusChanged,
                            valueRange = 0f..50f,
                            steps = 25,
                            colors = SliderDefaults.colors(
                                thumbColor = Primary,
                                activeTrackColor = Primary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Clear (0 dp)", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant.copy(alpha = 0.6f), fontSize = 11.sp)
                            Text("Frosted (24 dp)", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant.copy(alpha = 0.6f), fontSize = 11.sp)
                            Text("Ultra Blur (50 dp)", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                    }
                }
            }

            // Security Settings Card
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                backgroundColor = GlassCardBackground
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val isSecOn = uiState.securityOption != SecurityOption.NONE

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = PhosphorIcons.ShieldCheck,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Secure App Launch",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Protect app with PIN or Biometrics",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isSecOn,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    viewModel.onSecurityOptionChanged(SecurityOption.PIN)
                                } else {
                                    viewModel.onSecurityOptionChanged(SecurityOption.NONE)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Primary,
                                uncheckedTrackColor = SurfaceContainerHigh
                            )
                        )
                    }

                    // Security Method Selection (PIN vs Biometrics)
                    AnimatedVisibility(
                        visible = isSecOn,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text(
                                text = "AUTHENTICATION METHOD",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant,
                                letterSpacing = 1.sp
                            )

                            ClaySlidingTabRow(
                                tabs = listOf(SecurityOption.PIN, SecurityOption.BIOMETRIC),
                                selectedTab = uiState.securityOption,
                                onTabSelected = viewModel::onSecurityOptionChanged,
                                labelProvider = {
                                    when (it) {
                                        SecurityOption.PIN -> "🔐 PIN Code"
                                        SecurityOption.BIOMETRIC -> "👆 Biometric"
                                        else -> ""
                                    }
                                }
                            )

                            // PIN Input Field
                            if (uiState.securityOption == SecurityOption.PIN) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "SET 4-DIGIT ACCESS PIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSurfaceVariant,
                                        letterSpacing = 1.sp
                                    )
                                    OutlinedTextField(
                                        value = uiState.accessCode,
                                        onValueChange = viewModel::onAccessCodeChanged,
                                        placeholder = { Text("4-digit PIN (e.g. 1234)", color = OnSurfaceVariant.copy(alpha = 0.5f)) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = PhosphorIcons.LockKey,
                                                contentDescription = null,
                                                tint = Primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        },
                                        singleLine = true,
                                        visualTransformation = PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(CircleShape)
                                            .background(SurfaceContainerLow),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                            focusedTextColor = OnSurface,
                                            unfocusedTextColor = OnSurface,
                                            cursorColor = Primary,
                                            focusedContainerColor = SurfaceContainerLow,
                                            unfocusedContainerColor = SurfaceContainerLow,
                                        )
                                    )
                                }
                            } else if (uiState.securityOption == SecurityOption.BIOMETRIC) {
                                // Biometric Mode Info Banner
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(SurfaceContainerLow)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.Fingerprint,
                                        contentDescription = null,
                                        tint = Secondary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Biometrics (Fingerprint / Face ID) will be prompted when launching the app.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Error Message
            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = Error,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Onboarding & Settings Legal Links
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.TextButton(
                    onClick = { activeLegalDoc = LegalDocType.PRIVACY_POLICY }
                ) {
                    Text(
                        text = "Privacy Policy",
                        style = MaterialTheme.typography.labelMedium,
                        color = Primary
                    )
                }
                Text("•", color = OnSurfaceVariant.copy(alpha = 0.5f))
                androidx.compose.material3.TextButton(
                    onClick = { activeLegalDoc = LegalDocType.TERMS_OF_USE }
                ) {
                    Text(
                        text = "Terms of Use",
                        style = MaterialTheme.typography.labelMedium,
                        color = Primary
                    )
                }
            }

            // Submit Button with #FF2E63 ActionPrimary styling
            ClayButton(
                onClick = viewModel::saveProfile,
                enabled = !uiState.isSaving,
                containerColor = ActionPrimary,
                contentColor = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = if (uiState.isSaving) "SAVING..." else "SAVE PROFILE & CONTINUE",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    activeLegalDoc?.let { docType ->
        LegalDocumentDialog(
            docType = docType,
            onDismiss = { activeLegalDoc = null }
        )
    }
}
}
}

