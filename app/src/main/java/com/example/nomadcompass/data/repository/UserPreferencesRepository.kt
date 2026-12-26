package com.example.nomadcompass.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.nomadcompass.domain.model.DietaryPref
import com.example.nomadcompass.domain.model.TravelBudget
import com.example.nomadcompass.domain.model.TravelMood
import com.example.nomadcompass.domain.model.TravelPace
import com.example.nomadcompass.domain.model.UserTravelPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.travelPrefsDataStore by preferencesDataStore(name = "travel_mood_prefs")

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val MOOD = stringPreferencesKey("travel_mood")
        val PACE = stringPreferencesKey("travel_pace")
        val BUDGET = stringPreferencesKey("travel_budget")
        val DIETARY = stringPreferencesKey("travel_dietary")
        val AI_GENERATIONS_USED_TODAY = intPreferencesKey("ai_generations_used_today")
        val AI_LAST_GENERATION_DATE = stringPreferencesKey("ai_last_generation_date")
        val AI_CLOUD_CONSENT_GRANTED = booleanPreferencesKey("ai_cloud_consent_granted")
        val AI_CONSENT_TIMESTAMP_MS = longPreferencesKey("ai_consent_timestamp_ms")
        val GUARDIAN_VPC_VERIFIED = booleanPreferencesKey("guardian_vpc_verified")
        val GUARDIAN_VPC_TIMESTAMP_MS = longPreferencesKey("guardian_vpc_timestamp_ms")
    }

    val aiConsentFlow: Flow<Boolean> = context.travelPrefsDataStore.data.map { prefs ->
        prefs[Keys.AI_CLOUD_CONSENT_GRANTED] ?: false
    }

    val guardianVpcVerifiedFlow: Flow<Boolean> = context.travelPrefsDataStore.data.map { prefs ->
        prefs[Keys.GUARDIAN_VPC_VERIFIED] ?: false
    }

    suspend fun setAiConsent(granted: Boolean) {
        context.travelPrefsDataStore.edit { prefs ->
            prefs[Keys.AI_CLOUD_CONSENT_GRANTED] = granted
            prefs[Keys.AI_CONSENT_TIMESTAMP_MS] = System.currentTimeMillis()
        }
    }

    suspend fun setGuardianVpcVerified(verified: Boolean) {
        context.travelPrefsDataStore.edit { prefs ->
            prefs[Keys.GUARDIAN_VPC_VERIFIED] = verified
            prefs[Keys.GUARDIAN_VPC_TIMESTAMP_MS] = System.currentTimeMillis()
        }
    }

    suspend fun clearAll() {
        context.travelPrefsDataStore.edit { it.clear() }
    }

    val aiQuotaFlow: Flow<Pair<Int, String>> = context.travelPrefsDataStore.data.map { prefs ->
        (prefs[Keys.AI_GENERATIONS_USED_TODAY] ?: 0) to (prefs[Keys.AI_LAST_GENERATION_DATE] ?: "")
    }

    suspend fun resetDailyQuotaIfNeeded(todayIso: String) {
        context.travelPrefsDataStore.edit { prefs ->
            if (prefs[Keys.AI_LAST_GENERATION_DATE] != todayIso) {
                prefs[Keys.AI_GENERATIONS_USED_TODAY] = 0
                prefs[Keys.AI_LAST_GENERATION_DATE] = todayIso
            }
        }
    }

    suspend fun recordSuccessfulAiGeneration(todayIso: String) {
        context.travelPrefsDataStore.edit { prefs ->
            val currentUsed = if (prefs[Keys.AI_LAST_GENERATION_DATE] == todayIso) {
                prefs[Keys.AI_GENERATIONS_USED_TODAY] ?: 0
            } else {
                0
            }
            prefs[Keys.AI_LAST_GENERATION_DATE] = todayIso
            prefs[Keys.AI_GENERATIONS_USED_TODAY] = currentUsed + 1
        }
    }

    val preferencesFlow: Flow<UserTravelPreferences> = context.travelPrefsDataStore.data.map { prefs ->
        UserTravelPreferences(
            mood = prefs[Keys.MOOD]?.let { name -> runCatching { TravelMood.valueOf(name) }.getOrNull() }
                ?: TravelMood.BALANCED_EXPLORER,
            pace = prefs[Keys.PACE]?.let { name -> runCatching { TravelPace.valueOf(name) }.getOrNull() }
                ?: TravelPace.MODERATE,
            budget = prefs[Keys.BUDGET]?.let { name -> runCatching { TravelBudget.valueOf(name) }.getOrNull() }
                ?: TravelBudget.MID_RANGE,
            dietary = prefs[Keys.DIETARY]?.let { name -> runCatching { DietaryPref.valueOf(name) }.getOrNull() }
                ?: DietaryPref.ANY,
        )
    }

    suspend fun saveTravelPreferences(
        mood: TravelMood,
        pace: TravelPace,
        budget: TravelBudget,
        dietary: DietaryPref,
    ) {
        context.travelPrefsDataStore.edit { prefs ->
            prefs[Keys.MOOD] = mood.name
            prefs[Keys.PACE] = pace.name
            prefs[Keys.BUDGET] = budget.name
            prefs[Keys.DIETARY] = dietary.name
        }
    }
}
