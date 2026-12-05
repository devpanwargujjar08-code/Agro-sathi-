package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AgroConstants
import com.example.data.model.SubscriptionPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "agro_student_prefs")

data class UserPreferences(
    val studentName: String = "Aman Verma",
    val studentPhone: String = "+91 98765 43210",
    val selectedBoard: String = AgroConstants.ALL_BOARDS.first(),
    val selectedClass: String = "12th",
    val preferredMedium: String = "Hindi",
    val isAdminLoggedIn: Boolean = false,
    val todayEarningRupees: Int = 1480,
    val darkMode: Boolean = false,
    val activePlanId: String = SubscriptionPlan.NONE.id,
    val planExpiresAtMillis: Long = 0L
) {
    val activePlan: SubscriptionPlan
        get() = SubscriptionPlan.fromId(activePlanId)
}

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val STUDENT_PHONE = stringPreferencesKey("student_phone")
        val SELECTED_BOARD = stringPreferencesKey("selected_board")
        val SELECTED_CLASS = stringPreferencesKey("selected_class")
        val PREFERRED_MEDIUM = stringPreferencesKey("preferred_medium")
        val IS_ADMIN_LOGGED_IN = booleanPreferencesKey("is_admin_logged_in")
        val TODAY_EARNING = intPreferencesKey("today_earning")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val ACTIVE_PLAN_ID = stringPreferencesKey("active_plan_id")
        val PLAN_EXPIRES_AT = longPreferencesKey("plan_expires_at")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            studentName = prefs[Keys.STUDENT_NAME] ?: "Aman Verma",
            studentPhone = prefs[Keys.STUDENT_PHONE] ?: "+91 98765 43210",
            selectedBoard = prefs[Keys.SELECTED_BOARD] ?: AgroConstants.ALL_BOARDS.first(),
            selectedClass = prefs[Keys.SELECTED_CLASS] ?: "12th",
            preferredMedium = prefs[Keys.PREFERRED_MEDIUM] ?: "Hindi",
            isAdminLoggedIn = prefs[Keys.IS_ADMIN_LOGGED_IN] ?: false,
            todayEarningRupees = prefs[Keys.TODAY_EARNING] ?: 1480,
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            activePlanId = prefs[Keys.ACTIVE_PLAN_ID] ?: SubscriptionPlan.NONE.id,
            planExpiresAtMillis = prefs[Keys.PLAN_EXPIRES_AT] ?: 0L
        )
    }

    suspend fun updateProfile(name: String, phone: String, board: String, classLevel: String, medium: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STUDENT_NAME] = name
            prefs[Keys.STUDENT_PHONE] = phone
            prefs[Keys.SELECTED_BOARD] = board
            prefs[Keys.SELECTED_CLASS] = classLevel
            prefs[Keys.PREFERRED_MEDIUM] = medium
        }
    }

    suspend fun setBoardAndClass(board: String, classLevel: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_BOARD] = board
            prefs[Keys.SELECTED_CLASS] = classLevel
        }
    }

    suspend fun setAdminLoggedIn(loggedIn: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_ADMIN_LOGGED_IN] = loggedIn
        }
    }

    suspend fun activatePlan(plan: SubscriptionPlan, expiresAtMillis: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PLAN_ID] = plan.id
            prefs[Keys.PLAN_EXPIRES_AT] = expiresAtMillis
            val current = prefs[Keys.TODAY_EARNING] ?: 1480
            prefs[Keys.TODAY_EARNING] = current + plan.priceRupees
        }
    }

    suspend fun clearExpiredPlan() {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PLAN_ID] = SubscriptionPlan.NONE.id
            prefs[Keys.PLAN_EXPIRES_AT] = 0L
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }
}
