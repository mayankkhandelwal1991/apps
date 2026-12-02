package com.mayank.udhaaros.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {
    @Test fun normalisesIndianMobiles() {
        assertEquals("9876543210", Validators.normalizeIndianMobile("9876543210"))
        assertEquals("9876543210", Validators.normalizeIndianMobile("+91 98765 43210"))
        assertEquals("9876543210", Validators.normalizeIndianMobile("098765-43210"))
        assertEquals("6000000000", Validators.normalizeIndianMobile("916000000000"))
        assertNull(Validators.normalizeIndianMobile("5876543210"))
        assertNull(Validators.normalizeIndianMobile("98765"))
        assertNull(Validators.normalizeIndianMobile(""))
    }
    @Test fun e164() = assertEquals("+919876543210", Validators.toE164India("98765 43210"))
    @Test fun names() {
        assertEquals(Validators.Error.REQUIRED, Validators.name("   "))
        assertEquals(Validators.Error.TOO_LONG, Validators.name("x".repeat(61)))
        assertNull(Validators.name("सीता देवी"))
    }
    @Test fun customerPhoneOptional() {
        assertNull(Validators.customerPhone(""))
        assertNull(Validators.customerPhone("9876543210"))
        assertEquals(Validators.Error.INVALID_PHONE, Validators.customerPhone("12345"))
    }
    @Test fun futureDates() {
        val now = 1_000_000_000L
        assertNull(Validators.occurredAt(now - 86_400_000, now))
        assertNull(Validators.occurredAt(now + 60_000, now))
        assertEquals(Validators.Error.FUTURE_DATE, Validators.occurredAt(now + 3_600_000, now))
    }
}
