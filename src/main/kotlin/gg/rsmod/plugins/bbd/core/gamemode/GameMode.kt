package gg.rsmod.plugins.bbd.core.gamemode

/**
 * Black Bulls Den - Game Modes
 * Stats sourced from wiki.august.games/wiki/Game_modes
 */
enum class GameMode(
    val displayName: String,
    val xpMultiplier: Double,
    val maxPrestige: Int,
    val talentBonusCombat: Double,    // multiplier on talent point earn rate in combat skills
    val talentBonusSkilling: Double,  // multiplier on talent point earn rate in skilling
    val skillingTreeFreeAccess: Boolean, // SL: access all skilling tiers without prerequisites
    val superiorSpawnMultiplier: Int,    // SL: 2x superior spawn rate
    val slayerDropRateBonusPerPrestige: Double, // SL: +5% DR vs bosses per slayer prestige
    val maxSlayerDropRateBonus: Double,  // SL: max 45%
    val description: String
) {
    PVMER(
        displayName = "PvMer",
        xpMultiplier = 20.0,
        maxPrestige = 7,
        talentBonusCombat = 1.2,       // +20% → earn talent point every 36 levels in combat
        talentBonusSkilling = 1.0,
        skillingTreeFreeAccess = false,
        superiorSpawnMultiplier = 1,
        slayerDropRateBonusPerPrestige = 0.0,
        maxSlayerDropRateBonus = 0.0,
        description = "Focus on PvM. 20x XP, +20% PvM talent points, max prestige 7."
    ),

    SKILLER(
        displayName = "Skiller",
        xpMultiplier = 20.0,
        maxPrestige = 7,
        talentBonusCombat = 1.0,
        talentBonusSkilling = 1.2,     // +20% → earn talent point every 36 skilling levels
        skillingTreeFreeAccess = false,
        superiorSpawnMultiplier = 1,
        slayerDropRateBonusPerPrestige = 0.0,
        maxSlayerDropRateBonus = 0.0,
        description = "Focus on skilling. 20x XP, +20% skilling talent points, max prestige 7."
    ),

    MASOCHIST(
        displayName = "Masochist",
        xpMultiplier = 5.0,            // Harder mode: 5x XP only
        maxPrestige = 10,              // Highest max prestige
        talentBonusCombat = 1.1,       // +10% all talent points
        talentBonusSkilling = 1.1,
        skillingTreeFreeAccess = false,
        superiorSpawnMultiplier = 1,
        slayerDropRateBonusPerPrestige = 0.0,
        maxSlayerDropRateBonus = 0.0,
        description = "Hardcore mode. 5x XP, +10% all talent points, max prestige 10."
    ),

    SLAYER_LOCKED(
        displayName = "Slayer Locked",
        xpMultiplier = 10.0,
        maxPrestige = 9,
        talentBonusCombat = 1.2,       // +20% combat talent points
        talentBonusSkilling = 1.0,
        skillingTreeFreeAccess = true,  // Can unlock any skilling tier without prereqs
        superiorSpawnMultiplier = 2,    // 2x superior spawns
        slayerDropRateBonusPerPrestige = 0.05, // +5% per slayer prestige
        maxSlayerDropRateBonus = 0.45,         // max 45%
        description = "Can only kill NPCs on slayer task. 10x XP, 2x superior spawns, +5% DR/prestige."
    );

    companion object {
        /** Base talent point interval (earn 1 point every N levels) */
        const val BASE_TALENT_INTERVAL = 40

        /**
         * Calculate talent points earned for a given number of levels gained.
         * Returns map of TalentTree -> points earned
         */
        fun GameMode.calcTalentPointsForLevel(skill: Int, levelsGained: Int = 1): Map<gg.rsmod.plugins.bbd.core.talent.TalentTree, Int> {
            val isCombatSkill = skill in intArrayOf(0, 1, 2, 3, 4, 5, 6) // attack, def, str, hp, range, prayer, magic

            val combatMultiplier   = if (isCombatSkill) talentBonusCombat   else 1.0
            val skillingMultiplier = if (!isCombatSkill) talentBonusSkilling else 1.0

            val effectiveIntervalCombat   = (BASE_TALENT_INTERVAL / combatMultiplier).toInt().coerceAtLeast(1)
            val effectiveIntervalSkilling = (BASE_TALENT_INTERVAL / skillingMultiplier).toInt().coerceAtLeast(1)

            // This is called per-level, so just check if this level triggers a point
            // We track cumulative levels on the player separately
            return mapOf(
                gg.rsmod.plugins.bbd.core.talent.TalentTree.PVM      to if (isCombatSkill)  1 else 0,
                gg.rsmod.plugins.bbd.core.talent.TalentTree.SKILLING to if (!isCombatSkill) 1 else 0,
                gg.rsmod.plugins.bbd.core.talent.TalentTree.UTILITY  to 0  // utility earned separately
            )
        }
    }
}
