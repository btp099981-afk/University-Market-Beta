package com.bilzavo.sanad.games

/**
 * Small, deterministic game-discovery domain model.
 * Preferences are explicit user choices; no device/contact profiling is used.
 */
enum class GameCategory {
    MEDICAL_TERMS, ANATOMY_PHYSIOLOGY, CLINICAL_CASES,
    WORD_GAMES, LOGIC_PUZZLES, MEMORY, CASUAL, MULTIPLAYER
}

enum class GameDifficulty { RELAXED, BALANCED, CHALLENGING }
enum class GameLength { UNDER_TWO_MINUTES, TWO_TO_FIVE_MINUTES, FIVE_TO_TEN_MINUTES }

data class PlayPreferences(
    val interests: Set<GameCategory> = emptySet(),
    val difficulty: GameDifficulty = GameDifficulty.BALANCED,
    val preferredLength: GameLength = GameLength.TWO_TO_FIVE_MINUTES,
    val preferSocial: Boolean = false,
    val personalizationEnabled: Boolean = true
)

data class GameDefinition(
    val id: String,
    val titleKey: String,
    val category: GameCategory,
    val difficulty: GameDifficulty,
    val length: GameLength,
    val offlineAvailable: Boolean = true,
    val multiplayerReady: Boolean = false
)

data class GameRecommendation(
    val game: GameDefinition,
    val reasonKey: String
)

object GameCatalog {
    val initialGames = listOf(
        GameDefinition("term-match", "game_term_match", GameCategory.MEDICAL_TERMS, GameDifficulty.RELAXED, GameLength.UNDER_TWO_MINUTES),
        GameDefinition("word-sprint", "game_word_sprint", GameCategory.WORD_GAMES, GameDifficulty.BALANCED, GameLength.TWO_TO_FIVE_MINUTES),
        GameDefinition("memory-pairs", "game_memory_pairs", GameCategory.MEMORY, GameDifficulty.RELAXED, GameLength.UNDER_TWO_MINUTES),
        GameDefinition("logic-break", "game_logic_break", GameCategory.LOGIC_PUZZLES, GameDifficulty.BALANCED, GameLength.TWO_TO_FIVE_MINUTES)
    )

    fun recommend(
        preferences: PlayPreferences,
        games: List<GameDefinition> = initialGames
    ): List<GameRecommendation> {
        if (!preferences.personalizationEnabled || preferences.interests.isEmpty()) {
            return games.map { GameRecommendation(it, "reason_explore") }
        }

        return games
            .filter { it.category != GameCategory.MULTIPLAYER || it.multiplayerReady }
            .sortedWith(
                compareByDescending<GameDefinition> { it.category in preferences.interests }
                    .thenBy { it.length != preferences.preferredLength }
                    .thenBy { it.difficulty != preferences.difficulty }
                    .thenBy { it.id }
            )
            .map { game ->
                val reason = if (game.category in preferences.interests) {
                    "reason_selected_interest"
                } else {
                    "reason_discover_something_new"
                }
                GameRecommendation(game, reason)
            }
    }
}
