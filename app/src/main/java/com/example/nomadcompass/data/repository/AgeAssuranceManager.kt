package com.example.nomadcompass.data.repository

import android.content.Context
import com.example.nomadcompass.domain.policy.AgeAssurancePolicy
import com.example.nomadcompass.domain.policy.AgeComplianceDecision
import com.example.nomadcompass.domain.policy.SupervisionStatus
import com.example.nomadcompass.domain.repository.ProfileRepository
import com.google.android.play.agesignals.AgeSignalsManagerFactory
import com.google.android.play.agesignals.AgeSignalsRequest
import com.google.android.play.agesignals.model.AgeSignalsVerificationStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class PlayAgeSignalsSnapshot(
    val ageLower: Int? = null,
    val ageUpper: Int? = null,
    val supervisionStatus: SupervisionStatus = SupervisionStatus.UNKNOWN,
)

@Singleton
class AgeAssuranceManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val profileRepository: ProfileRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    private val signalsSnapshot = MutableStateFlow(PlayAgeSignalsSnapshot())

    val ageDecisionFlow: Flow<AgeComplianceDecision> = combine(
        profileRepository.getProfile(),
        userPreferencesRepository.guardianVpcVerifiedFlow,
        signalsSnapshot,
    ) { profile, vpcVerified, snapshot ->
        AgeAssurancePolicy.evaluate(
            countryCca3 = profile?.homeCountryCca3 ?: "USA",
            usStateCode = null,
            ageLower = snapshot.ageLower,
            ageUpper = snapshot.ageUpper,
            supervisionStatus = snapshot.supervisionStatus,
            guardianVpcVerified = vpcVerified,
        )
    }

    suspend fun refreshAgeSignals() {
        val snapshot = try {
            val manager = AgeSignalsManagerFactory.create(context)
            val result = suspendCancellableCoroutine { cont ->
                manager.checkAgeSignals(AgeSignalsRequest.builder().build())
                    .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
                    .addOnFailureListener { if (cont.isActive) cont.resumeWithException(it) }
            }
            val status = when (result.ageRangeSource()) {
                AgeSignalsVerificationStatus.VERIFIED -> SupervisionStatus.VERIFIED_ADULT
                AgeSignalsVerificationStatus.SUPERVISED -> SupervisionStatus.SUPERVISED
                AgeSignalsVerificationStatus.SUPERVISED_APPROVAL_PENDING -> SupervisionStatus.SUPERVISED_APPROVAL_PENDING
                AgeSignalsVerificationStatus.SUPERVISED_APPROVAL_DENIED -> SupervisionStatus.SUPERVISED_APPROVAL_DENIED
                else -> SupervisionStatus.UNKNOWN
            }
            PlayAgeSignalsSnapshot(
                ageLower = result.ageLower(),
                ageUpper = result.ageUpper(),
                supervisionStatus = status,
            )
        } catch (_: Exception) {
            // Non-Play install, emulator, or Play Services unavailable -> fall back safely
            PlayAgeSignalsSnapshot(supervisionStatus = SupervisionStatus.UNAVAILABLE)
        }
        signalsSnapshot.value = snapshot
    }

    suspend fun setGuardianVpcVerified(verified: Boolean) {
        userPreferencesRepository.setGuardianVpcVerified(verified)
    }
}
