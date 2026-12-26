package com.example.nomadcompass.domain.policy

enum class SupervisionStatus {
    UNKNOWN,
    VERIFIED_ADULT,
    SUPERVISED,
    SUPERVISED_APPROVAL_PENDING,
    SUPERVISED_APPROVAL_DENIED,
    UNAVAILABLE,
}

data class AgeComplianceDecision(
    val isMinor: Boolean,
    val requiresParentalConsent: Boolean,
    val allowCloudAi: Boolean,
    val disableTrackingAndTargetedAds: Boolean,
    val requiredConsentAge: Int,
    val blockedBySupervision: Boolean,
    val policyReason: String,
)

/**
 * Pure Kotlin age-assurance evaluator for worldwide privacy laws:
 * - US Federal COPPA (<13) & US States (TX/UT/LA/CA <18)
 * - EEA GDPR Art. 8 (13-16 by Member State)
 * - UK GDPR & Age Appropriate Design Code (<13 consent, <18 privacy-by-default)
 * - India DPDP Act 2023 Sec. 9 (<18)
 * - Brazil LGPD Art. 14 (<12 specific parental consent, <18 minor protection)
 */
object AgeAssurancePolicy {

    private val EEA_14 = setOf("AUT", "BGR", "CYP", "ESP", "ITA", "LTU")
    private val EEA_15 = setOf("CZE", "FRA", "GRC", "SVN")
    private val EEA_16 = setOf("DEU", "HRV", "HUN", "IRL", "LUX", "NLD", "POL", "ROU", "SVK")
    private val EEA_13 = setOf("BEL", "DNK", "EST", "FIN", "LVA", "MLT", "PRT", "SWE", "NOR", "ISL", "LIE")
    private val US_MINOR_18_STATES = setOf("TX", "UT", "LA", "CA")

    fun requiredDigitalConsentAge(countryCca3: String, usStateCode: String? = null): Int {
        val cca3 = countryCca3.uppercase()
        return when {
            cca3 == "IND" -> 18
            cca3 == "USA" && usStateCode?.uppercase() in US_MINOR_18_STATES -> 18
            cca3 == "USA" -> 13
            cca3 == "GBR" -> 13
            cca3 == "BRA" -> 12
            cca3 in EEA_14 -> 14
            cca3 in EEA_15 -> 15
            cca3 in EEA_16 -> 16
            cca3 in EEA_13 -> 13
            else -> 13
        }
    }

    fun minorProtectionAge(countryCca3: String): Int {
        val cca3 = countryCca3.uppercase()
        return when (cca3) {
            "IND", "GBR", "USA", "BRA" -> 18
            else -> requiredDigitalConsentAge(cca3).coerceAtLeast(16)
        }
    }

    fun evaluate(
        countryCca3: String,
        usStateCode: String? = null,
        ageLower: Int? = null,
        ageUpper: Int? = null,
        supervisionStatus: SupervisionStatus = SupervisionStatus.UNKNOWN,
        guardianVpcVerified: Boolean = false,
    ): AgeComplianceDecision {
        val consentAge = requiredDigitalConsentAge(countryCca3, usStateCode)
        val minorCeiling = minorProtectionAge(countryCca3)

        val blockedBySupervision = supervisionStatus == SupervisionStatus.SUPERVISED_APPROVAL_PENDING ||
            supervisionStatus == SupervisionStatus.SUPERVISED_APPROVAL_DENIED

        val isVerifiedAdult = supervisionStatus == SupervisionStatus.VERIFIED_ADULT ||
            (ageLower != null && ageLower >= minorCeiling)

        val isBelowConsentAge = when {
            isVerifiedAdult -> false
            ageUpper != null && ageUpper < consentAge -> true
            ageLower != null && ageLower < consentAge && (ageUpper == null || ageUpper < consentAge) -> true
            supervisionStatus == SupervisionStatus.SUPERVISED && (ageLower == null || ageLower < consentAge) -> true
            else -> false
        }

        val isMinor = !isVerifiedAdult && (
            isBelowConsentAge ||
                supervisionStatus == SupervisionStatus.SUPERVISED ||
                supervisionStatus == SupervisionStatus.SUPERVISED_APPROVAL_PENDING ||
                supervisionStatus == SupervisionStatus.SUPERVISED_APPROVAL_DENIED ||
                (ageUpper != null && ageUpper < minorCeiling) ||
                (ageLower != null && ageLower < minorCeiling)
            )

        // Conservative: if Play supervision is pending/denied, block Cloud AI even if local VPC toggle was set.
        val requiresParentalConsent = !isVerifiedAdult && (
            isBelowConsentAge ||
                (countryCca3.equals("IND", ignoreCase = true) && isMinor) ||
                (countryCca3.equals("USA", ignoreCase = true) && supervisionStatus == SupervisionStatus.SUPERVISED)
            )

        val allowCloudAi = !blockedBySupervision && (!requiresParentalConsent || guardianVpcVerified)
        val disableTrackingAndTargetedAds = isMinor || blockedBySupervision

        val reason = when {
            blockedBySupervision -> "Play Family Link / Guardian approval pending or denied"
            requiresParentalConsent && !guardianVpcVerified ->
                "Verifiable parental consent required (under $consentAge in ${countryCca3.uppercase()})"
            isMinor -> "Minor-safe mode active (zero tracking & zero targeted ads)"
            else -> "Standard adult / age-verified mode"
        }

        return AgeComplianceDecision(
            isMinor = isMinor,
            requiresParentalConsent = requiresParentalConsent,
            allowCloudAi = allowCloudAi,
            disableTrackingAndTargetedAds = disableTrackingAndTargetedAds,
            requiredConsentAge = consentAge,
            blockedBySupervision = blockedBySupervision,
            policyReason = reason,
        )
    }
}
