package com.chacha.live.logo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LogoIndexTest {

    private val index = LogoIndex(
        listOf("CCTV1", "CCTV5+", "湖南卫视", "TVB DRAMA", "CHC影迷电影")
    )

    @Test
    fun exactHit() {
        assertEquals("CCTV5+", index.find(listOf("CCTV5+")))
        assertEquals("CCTV1", index.find(listOf("CCTV1", "湖南卫视")))
    }

    @Test
    fun normalizedFallback() {
        assertEquals("CCTV1", index.find(listOf("cctv1")))
        assertEquals("TVB DRAMA", index.find(listOf("TVBDRAMA")))
        assertEquals("CHC影迷电影", index.find(listOf("chc_影迷-电影")))
    }

    @Test
    fun ambiguousNormalizedNameIgnored() {
        val ambiguous = LogoIndex(listOf("A B", "AB"))

        assertNull(ambiguous.find(listOf("a b", "a-b")))
        assertEquals("AB", ambiguous.find(listOf("AB")))
    }

    @Test
    fun missingName() {
        assertNull(index.find(listOf("不存在的台")))
        assertNull(index.find(emptyList()))
    }

    @Test
    fun emptyIndex() {
        assertNull(LogoIndex().find(listOf("CCTV1")))
    }
}
