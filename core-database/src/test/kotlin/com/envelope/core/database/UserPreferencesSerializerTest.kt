package com.envelope.core.database

import com.envelope.core.domain.ThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class UserPreferencesSerializerTest {

    @Test
    fun testDefaultValue() {
        val defaultVal = UserPreferencesSerializer.defaultValue
        assertEquals(ThemeMode.SYSTEM, defaultVal.theme)
        assertEquals(false, defaultVal.biometricLockEnabled)
    }

    @Test
    fun testSerializeAndDeserialize() = runBlocking {
        val originalPrefs = UserPreferences(
            preferredUpiAppPackage = "com.google.android.apps.nbu.paisa.user",
            biometricLockEnabled = true,
            smsParsingOptIn = true,
            weeklyVerificationDay = 5,
            theme = ThemeMode.DARK
        )

        val outputStream = ByteArrayOutputStream()
        UserPreferencesSerializer.writeTo(originalPrefs, outputStream)

        val bytes = outputStream.toByteArray()
        val inputStream = ByteArrayInputStream(bytes)

        val deserializedPrefs = UserPreferencesSerializer.readFrom(inputStream)

        assertEquals(originalPrefs, deserializedPrefs)
    }

    @Test
    fun testDeserializeInvalidDataReturnsDefaultValue() = runBlocking {
        val invalidData = "invalid-json-data".toByteArray(Charsets.UTF_8)
        val inputStream = ByteArrayInputStream(invalidData)

        val deserializedPrefs = UserPreferencesSerializer.readFrom(inputStream)

        assertEquals(UserPreferencesSerializer.defaultValue, deserializedPrefs)
    }
}
