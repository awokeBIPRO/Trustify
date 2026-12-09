package com.trustify.app

import com.trustify.app.security.PinAuthResult
import com.trustify.app.security.PinCrypto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinCryptoTest {

    @Test
    fun hashAndVerifyValidPin() {
        val hash = PinCrypto.hashPin("4829")
        assertTrue(PinCrypto.verifyPin("4829", hash))
        assertFalse(PinCrypto.verifyPin("4820", hash))
        assertFalse(PinCrypto.verifyPin("", hash))
    }

    @Test
    fun samePinProducesDifferentSaltedHashes() {
        val h1 = PinCrypto.hashPin("1234")
        val h2 = PinCrypto.hashPin("1234")
        assertNotEquals(h1, h2)
        assertTrue(PinCrypto.verifyPin("1234", h1))
        assertTrue(PinCrypto.verifyPin("1234", h2))
    }

    @Test
    fun dualPinRoutesRealDecoyAndInvalid() {
        val realHash = PinCrypto.hashPin("9041")
        val decoyHash = PinCrypto.hashPin("1122")

        assertEquals(PinAuthResult.REAL, PinCrypto.evaluateDualPin("9041", realHash, decoyHash))
        assertEquals(PinAuthResult.DECOY, PinCrypto.evaluateDualPin("1122", realHash, decoyHash))
        assertEquals(PinAuthResult.INVALID, PinCrypto.evaluateDualPin("0000", realHash, decoyHash))
        assertEquals(PinAuthResult.INVALID, PinCrypto.evaluateDualPin("", realHash, decoyHash))
    }
}
