package com.mayank.udhaaros.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderComposerTest {
    @Test fun englishMessageIsPoliteAndHasAmount() {
        val m = ReminderComposer.compose(ReminderComposer.Lang.EN, "Sita", "Ramesh Kirana", 125050)
        assertTrue(m.contains("Sita ji"))
        assertTrue(m.contains("₹1,250.50"))
        assertTrue(m.contains("Ramesh Kirana"))
        assertTrue(m.contains("already paid"))
        assertFalse(m.lowercase().contains("received"))
    }
    @Test fun hindiMessage() {
        val m = ReminderComposer.compose(ReminderComposer.Lang.HI, "सीता", "रमेश किराना", 50000)
        assertTrue(m.contains("नमस्ते सीता जी"))
        assertTrue(m.contains("₹500"))
        assertTrue(m.contains("धन्यवाद"))
    }
    @Test fun whatsAppLinkWithNumberAndEncodedText() {
        val u = ReminderComposer.whatsAppUrl("98765 43210", "Hi & bye ₹5")
        assertTrue(u, u.startsWith("https://wa.me/919876543210?text="))
        assertTrue(u, u.contains("Hi%20%26%20bye%20%E2%82%B95"))
    }
    @Test fun whatsAppLinkWithoutNumber() {
        assertTrue(ReminderComposer.whatsAppUrl(null, "x").startsWith("https://wa.me/?text="))
        assertTrue(ReminderComposer.whatsAppUrl("123", "x").startsWith("https://wa.me/?text="))
    }
}
