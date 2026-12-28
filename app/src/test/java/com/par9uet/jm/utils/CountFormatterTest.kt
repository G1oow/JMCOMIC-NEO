package com.par9uet.jm.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class CountFormatterTest {

    @Test
    fun keepsCountsBelowTenThousandAsIs() {
        assertEquals("0", formatWanCount(0))
        assertEquals("999", formatWanCount(999))
        assertEquals("1000", formatWanCount(1000))
        assertEquals("9999", formatWanCount(9999))
    }

    @Test
    fun roundsToAtMostOneDecimal() {
        assertEquals("1万", formatWanCount(10000))
        assertEquals("6.1万", formatWanCount(61357))
        assertEquals("100万", formatWanCount(999999))
        assertEquals("100万", formatWanCount(1000000))
    }

    @Test
    fun dropsTrailingZeroDecimal() {
        assertEquals("12万", formatWanCount(120000))
        assertEquals("12.5万", formatWanCount(125000))
    }
}
