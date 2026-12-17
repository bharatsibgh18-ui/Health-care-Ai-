package com.example

import com.example.data.firebase.AiServiceException
import com.example.data.firebase.FirebaseAiEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException

class FirebaseAiErrorAndRetryTest {

    @Test
    fun `formatReadableError does not duplicate App Check prefix when wrapped multiple times`() {
        val rawCause = RuntimeException("Firebase App Check token is invalid.")
        val middleWrap = AiServiceException(
            message = FirebaseAiEngine.formatReadableError(rawCause),
            isNetworkError = false,
            isAppCheckError = true,
            cause = rawCause
        )
        val outerWrap = AiServiceException(
            message = FirebaseAiEngine.formatReadableError(middleWrap),
            isNetworkError = false,
            isAppCheckError = true,
            cause = middleWrap
        )

        val formattedOnce = FirebaseAiEngine.formatReadableError(rawCause)
        val formattedTwice = FirebaseAiEngine.formatReadableError(middleWrap)
        val formattedThrice = FirebaseAiEngine.formatReadableError(outerWrap)

        assertEquals(formattedOnce, formattedTwice)
        assertEquals(formattedOnce, formattedThrice)

        val countOccurrences = Regex("Firebase App Check", RegexOption.IGNORE_CASE)
            .findAll(formattedThrice)
            .count()
        assertEquals("Expected App Check phrase at most once, got: $formattedThrice", 1, countOccurrences)
    }

    @Test
    fun `stripRepeatedErrorWrappers unwraps nested parenthesized prefixes down to root message`() {
        val tripleNested =
            "Firebase App Check verification failed (Firebase App Check verification failed (Firebase App Check verification failed (Firebase App Check token is invalid.).).)."
        val clean = FirebaseAiEngine.stripRepeatedErrorWrappers(tripleNested)
        assertEquals("Firebase App Check token is invalid.", clean)
    }

    @Test
    fun `isAppCheckFailure classifies token invalid cleanly and never misflags it as network failure`() {
        val tokenErr = RuntimeException("HTTP 403 Forbidden: Firebase App Check token is invalid.")
        assertTrue(FirebaseAiEngine.isAppCheckFailure(tokenErr))
        assertFalse(FirebaseAiEngine.isActualNetworkFailure(tokenErr))

        val netErr = SocketTimeoutException("timeout while connecting to Firebase")
        assertFalse(FirebaseAiEngine.isAppCheckFailure(netErr))
        assertTrue(FirebaseAiEngine.isActualNetworkFailure(netErr))
    }
}
