package com.example.nomadcompass.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nomadcompass.ui.theme.OnSurface
import com.example.nomadcompass.ui.theme.OnSurfaceVariant
import com.example.nomadcompass.ui.theme.icons.PhosphorIcons

enum class LegalDocType(val title: String) {
    PRIVACY_POLICY("Privacy Policy"),
    TERMS_OF_USE("Terms of Use"),
}

@Composable
fun LegalDocumentDialog(
    docType: LegalDocType,
    onDismiss: () -> Unit,
) {
    val body = when (docType) {
        LegalDocType.PRIVACY_POLICY -> PRIVACY_POLICY_TEXT
        LegalDocType.TERMS_OF_USE -> TERMS_OF_USE_TEXT
    }

    FrostedGlassDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .padding(20.dp)
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = docType.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSurface,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = PhosphorIcons.X,
                        contentDescription = "Close",
                        tint = OnSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

private val PRIVACY_POLICY_TEXT = """
Developer: [YOUR LEGAL NAME / COMPANY] • Contact: [YOUR SUPPORT EMAIL]

NomadCompass is a privacy-first, offline-first travel companion.

1. Local-Only Storage: Your profile, travel preferences, trips, expenses, receipts, PDFs, notes, itineraries, and packing lists are stored locally on your device (Room SQLite & DataStore). We operate no user accounts or developer cloud servers, and Android cloud auto-backup is disabled.

2. Security & Encryption: Your optional 4-digit App Lock PIN is encrypted at rest using Android Keystore AES-256-GCM. Biometric lock uses Android's hardware BiometricPrompt; biometric templates are never accessible to the App. Cleartext HTTP traffic is disabled.

3. AI Cloud Processing (Explicit Consent): Cloud AI itinerary generation via Google Gemini (generativelanguage.googleapis.com) is OFF by default. It only sends your destination, dates, preferences, Travel Mood, or pasted text after you give explicit consent. You can withdraw consent anytime in Settings → Privacy & Data Controls. Do not enter passport or payment details into AI prompts.

4. On-Device Scanning & Public APIs: Receipt OCR (ML Kit) and PDF parsing (PDFBox) run locally on your device. Destination weather, currency rates, public holidays, advisories, and imagery use public APIs with country codes or capital coordinates—never your device GPS.

5. No Ads, Analytics, or Data Selling: NomadCompass contains zero ad SDKs, zero analytics trackers, and never sells or shares personal data.

6. Your Rights (GDPR, UK GDPR, India DPDP, US State Laws, Brazil LGPD):
• Export a portable copy anytime via Settings → Privacy & Data Controls → Export My Data (JSON).
• Erase all local data anytime via Delete All App Data or by uninstalling the App.
• EEA/UK users may lodge complaints with their local DPA or UK ICO; India users may contact [GRIEVANCE OFFICER EMAIL] or the Data Protection Board of India; Brazil users may contact [ENCARREGADO EMAIL] or the ANPD; US residents have rights to know, delete, correct, and non-discrimination.
""".trimIndent()

private val TERMS_OF_USE_TEXT = """
Developer: [YOUR LEGAL NAME / COMPANY] • Contact: [YOUR SUPPORT EMAIL]

1. Acceptance: By using NomadCompass, you agree to these Terms of Use and acknowledge our Privacy Policy. You confirm you meet the minimum age required in your country ([13 / 16 / 18 — LAWYER REVIEW]).

2. Personal License: You receive a limited, non-exclusive, revocable license for personal travel planning. You may not reverse-engineer the App (except where permitted by law) or bypass AI rate limits.

3. Your Content & Local Backups: You own all trips, expenses, documents, and notes you create. Because data is stored locally on your device, you are responsible for exporting backups (Settings → Export My Data) before uninstalling or deleting app data.

4. AI & Travel Disclaimers: AI-generated itineraries and third-party weather, currency, holiday, and advisory data are for planning convenience only. Always verify bookings, opening hours, visas, and safety rules with official sources.

5. Mandatory Consumer Rights Intact: Nothing in these Terms waives or limits non-waivable statutory consumer rights under EU, UK, India, Brazil (CDC), or US state laws.

6. Liability: To the maximum extent permitted by mandatory law, the App is provided "AS IS" without implied warranties, and we are not liable for indirect travel-disruption losses. Liability for fraud, willful misconduct, or non-excludable injury is never excluded.
""".trimIndent()
