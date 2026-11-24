package com.nailbitebreaker.data

import android.content.Context
import android.content.SharedPreferences
import com.nailbitebreaker.core.data.GameScorePreferences
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class GameScorePreferencesTest {

    private lateinit var context: Context
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    @Before
    fun setup() {
        context = mock()
        sharedPreferences = mock()
        editor = mock()

        whenever(context.getSharedPreferences(eq(GameScorePreferences.PREF_NAME), eq(Context.MODE_PRIVATE)))
            .thenReturn(sharedPreferences)
        whenever(sharedPreferences.edit()).thenReturn(editor)
        whenever(editor.putInt(any(), any())).thenReturn(editor)
        whenever(editor.putString(any(), any())).thenReturn(editor)
        whenever(editor.clear()).thenReturn(editor)
    }

    @Test
    fun `getGameStats returns default stats when unplayed`() {
        whenever(sharedPreferences.getInt(eq("reaction_tap_last_score"), eq(0))).thenReturn(0)
        whenever(sharedPreferences.getInt(eq("reaction_tap_high_score"), eq(0))).thenReturn(0)
        whenever(sharedPreferences.getString(eq("reaction_tap_history"), eq("[]"))).thenReturn("[]")

        val stats = GameScorePreferences.getGameStats(context, GameScorePreferences.GAME_REACTION_TAP)
        assertEquals(0, stats.lastScore)
        assertEquals(0, stats.highScore)
        assertEquals(0, stats.totalGamesPlayed)
        assertEquals(true, stats.history.isEmpty())
    }
}
