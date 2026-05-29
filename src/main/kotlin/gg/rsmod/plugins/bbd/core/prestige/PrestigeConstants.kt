package gg.rsmod.plugins.bbd.core.prestige

/**
 * Black Bulls Den - Prestige Constants
 * Sourced from wiki.august.games/wiki/Prestige
 */
object PrestigeConstants {

    /**
     * Level required to prestige at each stage.
     * Index = prestige level being unlocked (1-10)
     * P1=99, P2=101, P3=103, P4=105, P5=107, P6=109, P7=111, P8=113, P9=115, P10=117
     */
    val PRESTIGE_LEVEL_REQUIREMENTS = intArrayOf(
        0,    // index 0 unused
        99,   // Prestige 1
        101,  // Prestige 2
        103,  // Prestige 3
        105,  // Prestige 4
        107,  // Prestige 5
        109,  // Prestige 6
        111,  // Prestige 7 (max for PvMer/Skiller)
        113,  // Prestige 8 (Slayer Locked max: P9)
        115,  // Prestige 9
        117   // Prestige 10 (Masochist only)
    )

    /**
     * Total virtual level bonus from all prior prestiges.
     * Index = current prestige level
     */
    val PRESTIGE_VIRTUAL_BONUS = intArrayOf(
        0,    // P0: no bonus
        99,   // P1: +99
        200,  // P2: +200
        303,  // P3: +303
        408,  // P4: +408
        515,  // P5: +515
        624,  // P6: +624
        735,  // P7: +735
        848,  // P8: +848
        963,  // P9: +963
        1080  // P10: +1080
    )

    /**
     * Talent points awarded for prestiging a COMBAT skill.
     * Adjusted by game mode multiplier.
     */
    val COMBAT_PRESTIGE_TALENT_POINTS = intArrayOf(
        0,   // P0
        10,  // P1
        15,  // P2
        20,  // P3
        25,  // P4
        30,  // P5
        35,  // P6
        40,  // P7
        45,  // P8
        50,  // P9
        60   // P10
    )

    /**
     * Talent points awarded for prestiging a SKILLING skill.
     */
    val SKILLING_PRESTIGE_TALENT_POINTS = intArrayOf(
        0,  // P0
        8,  // P1
        12, // P2
        16, // P3
        20, // P4
        24, // P5
        28, // P6
        32, // P7
        36, // P8
        40, // P9
        48  // P10
    )

    /**
     * Combat skills that benefit from virtual level bonus.
     * RSMod skill IDs
     */
    val COMBAT_SKILLS = intArrayOf(
        Skills.ATTACK,
        Skills.DEFENCE,
        Skills.STRENGTH,
        Skills.HITPOINTS,
        Skills.RANGED,
        Skills.PRAYER,
        Skills.MAGIC
    )

    fun isCombatSkill(skill: Int): Boolean = skill in COMBAT_SKILLS

    fun getLevelRequired(currentPrestige: Int): Int {
        val nextPrestige = currentPrestige + 1
        return if (nextPrestige <= PRESTIGE_LEVEL_REQUIREMENTS.lastIndex)
            PRESTIGE_LEVEL_REQUIREMENTS[nextPrestige]
        else Int.MAX_VALUE
    }

    fun getVirtualBonus(prestigeLevel: Int): Int {
        return if (prestigeLevel in PRESTIGE_VIRTUAL_BONUS.indices)
            PRESTIGE_VIRTUAL_BONUS[prestigeLevel] else 0
    }

    fun getTalentPointsForPrestige(skill: Int, newPrestigeLevel: Int): Int {
        return if (isCombatSkill(skill))
            COMBAT_PRESTIGE_TALENT_POINTS.getOrElse(newPrestigeLevel) { 0 }
        else
            SKILLING_PRESTIGE_TALENT_POINTS.getOrElse(newPrestigeLevel) { 0 }
    }
}
