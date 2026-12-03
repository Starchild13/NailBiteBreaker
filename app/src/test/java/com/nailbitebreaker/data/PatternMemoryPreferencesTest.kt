package com.nailbitebreaker.data

import android.content.Context
import android.content.SharedPreferences
import com.nailbitebreaker.core.data.PatternMemoryPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class PatternMemoryPreferencesTest {

    private lateinit var context: Context
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    @Before
    fun setup() {
        context = mock()
        sharedPreferences = mock()
        editor = mock()

        whenever(context.getSharedPreferences(eq("pattern_memory_prefs"), eq(Context.MODE_PRIVATE)))
            .thenReturn(sharedPreferences)
        whenever(sharedPreferences.edit()).thenReturn(editor)
        whenever(editor.putInt(any(), any())).thenReturn(editor)
        whenever(editor.clear()).thenReturn(editor)
    }

    @Test
    fun `getHighestLevel returns 0 by default when no level stored`() {
        whenever(sharedPreferences.getInt(eq("highest_level"), eq(0))).thenReturn(0)

        val level = PatternMemoryPreferences.getHighestLevel(context)
        assertEquals(0, level)
    }

    @Test
    fun `saveHighestLevel saves new record when level is higher than current`() {
        whenever(sharedPreferences.getInt(eq("highest_level"), eq(0))).thenReturn(3)

        val updated = PatternMemoryPreferences.saveHighestLevel(context, 5)

        assertTrue(updated)
        verify(editor).putInt("highest_level", 5)
        verify(editor).apply()
    }

    @Test
    fun `saveHighestLevel does not save when level is lower or equal`() {
        whenever(sharedPreferences.getInt(eq("highest_level"), eq(0))).thenReturn(5)

        val updated = PatternMemoryPreferences.saveHighestLevel(context, 4)

        assertFalse(updated)
    }

    @Test
    fun `clear resets preferences`() {
        PatternMemoryPreferences.clear(context)

        verify(editor).clear()
        verify(editor).apply()
    }
}
