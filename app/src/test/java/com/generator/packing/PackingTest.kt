package com.generator.packing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PackingTest {
    @Test
    fun duplicateClearsPackedItemsAndUsesNewIds() {
        val original = PackingList(
            name = "Weekend",
            items = listOf(PackingItem(name = "Passport", packed = true))
        )
        val copy = original.duplicate()
        assertEquals("Copy of Weekend", copy.name)
        assertFalse(copy.id == original.id)
        assertFalse(copy.items.single().packed)
        assertFalse(copy.items.single().id == original.items.single().id)
    }

    @Test
    fun starterListsCoverTheThreeTrips() {
        val names = starterLists().map { it.name }
        assertEquals(listOf("Weekend trip", "Hospital bag", "Moving house"), names)
        assertTrue(starterLists().all { it.items.size >= 8 })
    }
}
