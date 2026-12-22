package com.example.nomadcompass.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for Pro entitlement and daily AI itinerary rate limiting.
 * Swap [isProUnlocked] to read RevenueCat / Google Play Billing later without changing UI.
 */
@Singleton
class EntitlementManager @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    companion object {
        const val IS_INTRO_PRO_ACTIVE = true
        const val DAILY_AI_LIMIT = 10
    }

    val isProUnlocked: Flow<Boolean> = flowOf(IS_INTRO_PRO_ACTIVE)

    val usedGenerationsToday: Flow<Int> = userPreferencesRepository.aiQuotaFlow.map { (used, lastDate) ->
        val today = LocalDate.now().toString()
        if (lastDate == today) used.coerceAtLeast(0) else 0
    }

    val remainingGenerationsToday: Flow<Int> = usedGenerationsToday.map { used ->
        (DAILY_AI_LIMIT - used).coerceAtLeast(0)
    }

    suspend fun ensureTodayReset() {
        userPreferencesRepository.resetDailyQuotaIfNeeded(LocalDate.now().toString())
    }

    suspend fun recordSuccessfulGeneration() {
        userPreferencesRepository.recordSuccessfulAiGeneration(LocalDate.now().toString())
    }
}
