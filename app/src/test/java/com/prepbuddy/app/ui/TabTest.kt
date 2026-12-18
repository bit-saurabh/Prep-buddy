package com.prepbuddy.app.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class TabTest {
    @Test
    fun bottomBarHasFiveDistinctDestinationsInOrder() {
        assertEquals(
            listOf("home", "subjects", "tasks", "revise", "timer"),
            Tab.entries.map { it.route },
        )
        assertEquals(5, Tab.entries.map { it.label }.distinct().size)
    }
}
