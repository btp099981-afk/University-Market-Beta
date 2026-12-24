package com.bilzavo.sanad

import com.bilzavo.sanad.games.GameCatalog
import com.bilzavo.sanad.games.GameCategory
import com.bilzavo.sanad.games.GameDefinition
import com.bilzavo.sanad.games.GameDifficulty
import com.bilzavo.sanad.games.GameLength
import com.bilzavo.sanad.games.PlayPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameCatalogTest {
    @Test fun selectedInterestRanksFirst() {
        val result = GameCatalog.recommend(PlayPreferences(interests = setOf(GameCategory.MEMORY)))
        assertEquals("memory-pairs", result.first().game.id)
        assertEquals("reason_selected_interest", result.first().reasonKey)
    }

    @Test fun disabledPersonalizationKeepsFullCatalogueInStableOrder() {
        val result = GameCatalog.recommend(PlayPreferences(personalizationEnabled = false))
        assertEquals(GameCatalog.initialGames.map { it.id }, result.map { it.game.id })
        assertTrue(result.all { it.reasonKey == "reason_explore" })
    }

    @Test fun multiplayerIsNotRecommendedBeforeItIsReady() {
        val onlineOnly = GameDefinition(
            "friend-duel", "game_friend_duel", GameCategory.MULTIPLAYER,
            GameDifficulty.BALANCED, GameLength.TWO_TO_FIVE_MINUTES,
            offlineAvailable = false, multiplayerReady = false
        )
        val result = GameCatalog.recommend(
            PlayPreferences(interests = setOf(GameCategory.MULTIPLAYER)),
            GameCatalog.initialGames + onlineOnly
        )
        assertFalse(result.any { it.game.id == "friend-duel" })
    }

    @Test fun recommendationsExplainWhenTheyAreExploration() {
        val result = GameCatalog.recommend(PlayPreferences(interests = setOf(GameCategory.CASUAL)))
        assertTrue(result.all { it.reasonKey == "reason_discover_something_new" })
    }
}
