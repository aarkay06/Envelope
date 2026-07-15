package com.envelope.core.security

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SecureStorageTest {

    private lateinit var context: Context
    private lateinit var secureStorage: SecureStorage
    private val testFileName = "test_encrypted_file.txt"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        secureStorage = SecureStorage(context)
        secureStorage.deleteEncryptedFile(testFileName)
    }

    @After
    fun tearDown() {
        secureStorage.deleteEncryptedFile(testFileName)
    }

    @Test
    fun testWriteAndReadEncryptedString() {
        val originalText = "Sensitive financial snapshot data"
        secureStorage.writeEncryptedString(testFileName, originalText)

        val decryptedText = secureStorage.readEncryptedString(testFileName)
        assertEquals(originalText, decryptedText)
    }

    @Test
    fun testOverwriteExistingFile() {
        val firstText = "First string"
        val secondText = "Second updated string"

        secureStorage.writeEncryptedString(testFileName, firstText)
        secureStorage.writeEncryptedString(testFileName, secondText)

        val decryptedText = secureStorage.readEncryptedString(testFileName)
        assertEquals(secondText, decryptedText)
    }

    @Test
    fun testReadNonExistentFileReturnsNull() {
        val decryptedText = secureStorage.readEncryptedString("does_not_exist.txt")
        assertNull(decryptedText)
    }

    @Test
    fun testDeleteFile() {
        secureStorage.writeEncryptedString(testFileName, "Data to delete")
        assertTrue(secureStorage.deleteEncryptedFile(testFileName))
        assertNull(secureStorage.readEncryptedString(testFileName))
    }

    @Test
    fun testDeleteNonExistentFileReturnsFalse() {
        assertFalse(secureStorage.deleteEncryptedFile("does_not_exist.txt"))
    }
}
