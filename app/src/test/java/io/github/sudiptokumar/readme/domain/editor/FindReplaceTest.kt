// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 pleree

package io.github.sudiptokumar.readme.domain.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FindReplaceTest {

    @Test
    fun findAllCountsNonOverlappingHits() {
        assertEquals(listOf(0, 4, 8), FindReplace.findAll("cat cat cat", "cat", caseSensitive = true))
        assertEquals(listOf(0, 2), FindReplace.findAll("aaaa", "aa", caseSensitive = true))
        assertEquals(emptyList<Int>(), FindReplace.findAll("cat", "", caseSensitive = true))
    }

    @Test
    fun caseToggleChangesHits() {
        assertEquals(listOf(0, 4, 8), FindReplace.findAll("Cat cat CAT", "cat", caseSensitive = false))
        assertEquals(listOf(4), FindReplace.findAll("Cat cat CAT", "cat", caseSensitive = true))
        assertTrue(FindReplace.matchesAt("Cat", 0, "cat", caseSensitive = false))
        assertFalse(FindReplace.matchesAt("Cat", 0, "cat", caseSensitive = true))
    }

    @Test
    fun replaceOneWalksAndWraps() {
        val first = FindReplace.replaceOne("a a a", "a", "b", caseSensitive = true, fromOffset = 0)
        assertEquals("b a a", first.text)
        assertEquals(1, first.replaced)
        val wrapped = FindReplace.replaceOne("a a a", "a", "b", caseSensitive = true, fromOffset = 99)
        assertEquals("b a a", wrapped.text)
        val none = FindReplace.replaceOne("xyz", "a", "b", caseSensitive = true, fromOffset = 0)
        assertEquals("xyz", none.text)
        assertEquals(0, none.replaced)
    }

    @Test
    fun replaceAllCountsAndKeepsCaretInBounds() {
        val all = FindReplace.replaceAll("Cat cat CAT", "cat", "dog", caseSensitive = false)
        assertEquals("dog dog dog", all.text)
        assertEquals(3, all.replaced)
        val sensitive = FindReplace.replaceAll("Cat cat CAT", "cat", "dog", caseSensitive = true)
        assertEquals("Cat dog CAT", sensitive.text)
        assertEquals(1, sensitive.replaced)
    }

    @Test
    fun replaceWithEmptyDeletes() {
        val all = FindReplace.replaceAll("a-b-c", "-", "", caseSensitive = true)
        assertEquals("abc", all.text)
        assertEquals(2, all.replaced)
    }
}
