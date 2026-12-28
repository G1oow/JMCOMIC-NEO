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

    @Test
    fun keepsKCountsBelowOneThousandAsIs() {
        assertEquals("0", formatKCount(0))
        assertEquals("999", formatKCount(999))
    }

    @Test
    fun showsOneDecimalKBelowTenThousand() {
        assertEquals("1K", formatKCount(1000))
        assertEquals("6.1K", formatKCount(6100))
        assertEquals("9.9K", formatKCount(9949))
        assertEquals("10K", formatKCount(9950))
        assertEquals("10K", formatKCount(9999))
    }

    @Test
    fun roundsKToWholeNumberFromTenThousand() {
        assertEquals("10K", formatKCount(10000))
        assertEquals("61K", formatKCount(61357))
        assertEquals("999K", formatKCount(999499))
    }

    @Test
    fun switchesToMegaOnceWholeKReachesOneThousand() {
        assertEquals("1M", formatKCount(999500))
        assertEquals("1M", formatKCount(999999))
        assertEquals("1M", formatKCount(1000000))
        assertEquals("1.2M", formatKCount(1234567))
        assertEquals("10M", formatKCount(9999999))
    }
}
