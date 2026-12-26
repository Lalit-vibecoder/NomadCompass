package com.example.nomadcompass.domain.policy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AgeAssurancePolicyTest {

    @Test
    fun india_under18_blocksAiAndTracking_requiresVpc() {
        val decision = AgeAssurancePolicy.evaluate(
            countryCca3 = "IND",
            ageLower = 13,
            ageUpper = 17,
            supervisionStatus = SupervisionStatus.SUPERVISED,
            guardianVpcVerified = false,
        )
        assertTrue(decision.isMinor)
        assertTrue(decision.requiresParentalConsent)
        assertFalse(decision.allowCloudAi)
        assertTrue(decision.disableTrackingAndTargetedAds)
        assertEquals(18, decision.requiredConsentAge)
    }

    @Test
    fun india_18plus_allowsExplicitConsent() {
        val decision = AgeAssurancePolicy.evaluate(
            countryCca3 = "IND",
            ageLower = 18,
            ageUpper = null,
            supervisionStatus = SupervisionStatus.VERIFIED_ADULT,
            guardianVpcVerified = false,
        )
        assertFalse(decision.isMinor)
        assertFalse(decision.requiresParentalConsent)
        assertTrue(decision.allowCloudAi)
        assertFalse(decision.disableTrackingAndTargetedAds)
    }

    @Test
    fun germany_under16_blocksAiWithoutGuardianConsent() {
        val decision = AgeAssurancePolicy.evaluate(
            countryCca3 = "DEU",
            ageLower = 13,
            ageUpper = 15,
            supervisionStatus = SupervisionStatus.SUPERVISED,
            guardianVpcVerified = false,
        )
        assertTrue(decision.isMinor)
        assertTrue(decision.requiresParentalConsent)
        assertFalse(decision.allowCloudAi)
        assertTrue(decision.disableTrackingAndTargetedAds)
        assertEquals(16, decision.requiredConsentAge)
    }

    @Test
    fun uk_under13_blocksAi_and_13to17_disablesTracking() {
        val under13 = AgeAssurancePolicy.evaluate(
            countryCca3 = "GBR",
            ageLower = 10,
            ageUpper = 12,
            supervisionStatus = SupervisionStatus.SUPERVISED,
            guardianVpcVerified = false,
        )
        assertTrue(under13.isMinor)
        assertTrue(under13.requiresParentalConsent)
        assertFalse(under13.allowCloudAi)
        assertTrue(under13.disableTrackingAndTargetedAds)

        val teen14 = AgeAssurancePolicy.evaluate(
            countryCca3 = "GBR",
            ageLower = 13,
            ageUpper = 15,
            supervisionStatus = SupervisionStatus.SUPERVISED,
            guardianVpcVerified = false,
        )
        assertTrue(teen14.isMinor)
        assertTrue(teen14.disableTrackingAndTargetedAds)
        assertTrue(teen14.allowCloudAi)
    }

    @Test
    fun brazil_under12_requiresSpecificParentalConsent() {
        val under12 = AgeAssurancePolicy.evaluate(
            countryCca3 = "BRA",
            ageLower = 9,
            ageUpper = 11,
            supervisionStatus = SupervisionStatus.SUPERVISED,
            guardianVpcVerified = false,
        )
        assertTrue(under12.isMinor)
        assertTrue(under12.requiresParentalConsent)
        assertFalse(under12.allowCloudAi)
        assertTrue(under12.disableTrackingAndTargetedAds)
        assertEquals(12, under12.requiredConsentAge)
    }

    @Test
    fun us_texas_supervisedPending_blocksCloudAi() {
        val decision = AgeAssurancePolicy.evaluate(
            countryCca3 = "USA",
            usStateCode = "TX",
            ageLower = 13,
            ageUpper = 17,
            supervisionStatus = SupervisionStatus.SUPERVISED_APPROVAL_PENDING,
            guardianVpcVerified = true,
        )
        assertTrue(decision.isMinor)
        assertTrue(decision.blockedBySupervision)
        assertFalse(decision.allowCloudAi)
        assertTrue(decision.disableTrackingAndTargetedAds)
        assertEquals(18, decision.requiredConsentAge)
    }

    @Test
    fun us_coppa_under13_disablesTrackingAndTargetedAds() {
        val decision = AgeAssurancePolicy.evaluate(
            countryCca3 = "USA",
            usStateCode = "NY",
            ageLower = 8,
            ageUpper = 12,
            supervisionStatus = SupervisionStatus.SUPERVISED,
            guardianVpcVerified = false,
        )
        assertTrue(decision.isMinor)
        assertTrue(decision.requiresParentalConsent)
        assertFalse(decision.allowCloudAi)
        assertTrue(decision.disableTrackingAndTargetedAds)
        assertEquals(13, decision.requiredConsentAge)
    }

    @Test
    fun nonPlayFallback_appliesConservativeDefaults() {
        val decision = AgeAssurancePolicy.evaluate(
            countryCca3 = "USA",
            supervisionStatus = SupervisionStatus.UNAVAILABLE,
            guardianVpcVerified = false,
        )
        assertFalse(decision.blockedBySupervision)
        assertTrue(decision.allowCloudAi)
        assertEquals(13, decision.requiredConsentAge)
    }
}
