package com.mayank.animalrescuepuzzle

import com.mayank.gamekit.AdConfig
import com.mayank.gamekit.Ads
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Reading this game's line of Games/ads.json. */
class AdConfigTest {
    private val acc = "ca-app-pub-6850862418034067/"
    private val old = Ads.AdIds("", acc + "1", acc + "2")

    @Test fun picksOnlyThisGame() {
        val json = """{"games":{"a.b":{"interstitial":"${acc}9"},"c.d":{"interstitial":"${acc}8"}}}"""
        assertEquals(acc + "9", AdConfig.apply(AdConfig.entryFor(json, "a.b")!!, old)!!.interstitial)
        assertNull(AdConfig.entryFor(json, "x.y"))
    }

    @Test fun newIdsReplaceTheBuiltInOnes() =
        assertEquals(Ads.AdIds("", acc + "3", acc + "4"),
            AdConfig.apply("""{"ads":true,"interstitial":"${acc}3","rewarded":"${acc}4"}""", old))

    @Test fun missingEmptyOrForeignIdsAreIgnored() =
        assertEquals(old, AdConfig.apply("""{"interstitial":"ca-app-pub-1111111111111111/5","rewarded":""}""", old))

    @Test fun adsCanBeSwitchedOff() = assertNull(AdConfig.apply("""{"ads":false}""", old))
}
