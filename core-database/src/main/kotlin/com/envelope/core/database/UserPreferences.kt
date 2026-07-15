package com.envelope.core.database

import com.envelope.core.domain.ThemeMode
import kotlinx.serialization.Serializable

@Serializable
data class UserPreferences(
    val preferredUpiAppPackage: String? = null,
    val biometricLockEnabled: Boolean = false,
    val smsParsingOptIn: Boolean = false,
    val weeklyVerificationDay: Int = 1, // 1 = Monday, etc.
    val theme: ThemeMode = ThemeMode.SYSTEM
)
