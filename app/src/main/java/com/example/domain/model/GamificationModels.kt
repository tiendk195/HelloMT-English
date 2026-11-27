package com.example.domain.model

enum class NodeState {
    LOCKED,
    ACTIVE,
    COMPLETED,
    LEGENDARY
}

enum class LeagueTier(
    val title: String,
    val badgeEmoji: String,
    val colorHex: Long
) {
    BRONZE("Bronze", "🥉", 0xFFCD7F32),
    SILVER("Silver", "🥈", 0xFF94A3B8),
    GOLD("Gold", "🥇", 0xFFFFC800),
    SAPPHIRE("Sapphire", "💠", 0xFF1CB0F6),
    RUBY("Ruby", "♦️", 0xFFFF4B4B),
    EMERALD("Emerald", "❇️", 0xFF58CC02),
    AMETHYST("Amethyst", "🔮", 0xFFCE82FF),
    PEARL("Pearl", "🤍", 0xFFE2E8F0),
    OBSIDIAN("Obsidian", "🖤", 0xFF334155),
    DIAMOND("Diamond", "💎", 0xFF38BDF8);

    companion object {
        fun fromIndex(index: Int): LeagueTier =
            entries.getOrElse(index.coerceIn(0, entries.lastIndex)) { BRONZE }
    }
}

enum class LeagueZone {
    PROMOTION,
    SAFE,
    DEMOTION
}

data class LeagueCompetitor(
    val rank: Int,
    val name: String,
    val avatarEmoji: String,
    val weeklyXp: Int,
    val isCurrentUser: Boolean,
    val zone: LeagueZone
)

enum class ShopItemType(
    val title: String,
    val subtitle: String,
    val gemCost: Int,
    val emoji: String
) {
    HEART_REFILL(
        title = "Refill Hearts",
        subtitle = "Restore all 5 hearts immediately",
        gemCost = 50,
        emoji = "❤️"
    ),
    STREAK_FREEZE(
        title = "Streak Freeze",
        subtitle = "Protect your streak for 1 missed day",
        gemCost = 100,
        emoji = "🧊"
    ),
    XP_BOOST_15M(
        title = "2x XP Boost (15 min)",
        subtitle = "Double all XP earned for the next 15 minutes",
        gemCost = 80,
        emoji = "⚡"
    )
}
