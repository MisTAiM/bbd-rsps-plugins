package gg.rsmod.plugins.bbd.core.prestige

import gg.rsmod.game.model.entity.Player
import gg.rsmod.plugins.bbd.core.gamemode.GameMode
import gg.rsmod.plugins.bbd.core.player.*
import gg.rsmod.plugins.bbd.core.talent.TalentTree

/**
 * Black Bulls Den - Prestige Manager
 */
object PrestigeManager {

    /**
     * Check if a player can prestige a given skill right now.
     */
    fun canPrestige(player: Player, skill: Int): PrestigeResult {
        val currentPrestige = player.getPrestigeLevel(skill)
        val maxPrestige     = player.getMaxPrestige()

        if (currentPrestige >= maxPrestige)
            return PrestigeResult.AT_MAX

        val requiredLevel = PrestigeConstants.getLevelRequired(currentPrestige)
        val currentLevel  = player.skills.getBaseLevel(skill)

        if (currentLevel < requiredLevel)
            return PrestigeResult.LEVEL_TOO_LOW(requiredLevel, currentLevel)

        return PrestigeResult.CAN_PRESTIGE
    }

    /**
     * Execute the prestige for a skill.
     * - Resets skill to level 1 (XP to 0)
     * - Increments prestige counter
     * - Awards talent points
     * - Broadcasts to server
     */
    fun prestige(player: Player, skill: Int) {
        val result = canPrestige(player, skill)
        if (result != PrestigeResult.CAN_PRESTIGE) {
            when (result) {
                is PrestigeResult.LEVEL_TOO_LOW ->
                    player.message("<col=cc0000>You need level ${result.required} to prestige ${Skills.getSkillName(skill)}. You are currently ${result.current}.</col>")
                PrestigeResult.AT_MAX ->
                    player.message("<col=cc0000>You have reached the maximum prestige for ${Skills.getSkillName(skill)} with your game mode.</col>")
                else -> {}
            }
            return
        }

        val oldPrestige = player.getPrestigeLevel(skill)
        val newPrestige = oldPrestige + 1

        // Reset skill
        player.skills.setXp(skill, 0)
        player.skills.setCurrentLevel(skill, 1)

        // Update prestige counter
        player.setPrestigeLevel(skill, newPrestige)

        // Award talent points (modified by game mode)
        val basePts  = PrestigeConstants.getTalentPointsForPrestige(skill, newPrestige)
        val mode     = player.getGameMode()
        val isCombat = PrestigeConstants.isCombatSkill(skill)
        val multiplier = if (isCombat) mode.talentBonusCombat else mode.talentBonusSkilling
        val finalPts = (basePts * multiplier).toInt().coerceAtLeast(1)

        val tree = if (isCombat) TalentTree.PVM else TalentTree.SKILLING
        player.addTalentPoints(tree, finalPts)

        val skillName = Skills.getSkillName(skill)
        player.message("<col=ff9900>=== PRESTIGE UNLOCKED ===</col>")
        player.message("<col=ffffff>You have prestiged <col=ff9900>$skillName</col> to prestige <col=ff9900>$newPrestige</col>!")
        player.message("<col=ffffff>You received <col=ff9900>$finalPts</col> ${tree.displayName} talent points!")

        if (isCombat) {
            val virtualBonus = PrestigeConstants.getVirtualBonus(newPrestige)
            player.message("<col=aaaaff>Your virtual $skillName level is now <col=ffffff>${1 + virtualBonus}</col>!")
        }

        // Server broadcast
        player.world.broadcast("<img=9><col=ff9900>${player.username}</col> has prestiged <col=ffffff>$skillName</col> to prestige <col=ff9900>$newPrestige</col>!")

        // Check achievements
        checkPrestigeAchievements(player, skill, newPrestige)
    }

    /**
     * Get the virtual (effective) level for a combat skill.
     * Prestige 1 Attack at level 60 = 60 + 99 = 159 effective
     */
    fun getVirtualLevel(player: Player, skill: Int): Int {
        val baseLevel = player.skills.getBaseLevel(skill)
        if (!PrestigeConstants.isCombatSkill(skill)) return baseLevel
        val prestige  = player.getPrestigeLevel(skill)
        return baseLevel + PrestigeConstants.getVirtualBonus(prestige)
    }

    /**
     * Build the prestige overview string for the interface/command.
     */
    fun buildPrestigeOverview(player: Player): String {
        val sb = StringBuilder()
        sb.append("=== Your Prestige Levels ===\n")
        Skills.SKILL_NAMES.forEachIndexed { skill, name ->
            val level    = player.getPrestigeLevel(skill)
            val required = PrestigeConstants.getLevelRequired(level)
            val current  = player.skills.getBaseLevel(skill)
            val status   = if (current >= required) "<col=00cc00>READY</col>" else "$current/$required"
            sb.append("$name: P$level  [$status]\n")
        }
        sb.append("Max prestige: ${player.getMaxPrestige()} (${player.getGameMode().displayName})")
        return sb.toString()
    }

    private fun checkPrestigeAchievements(player: Player, skill: Int, newPrestige: Int) {
        // Achievement checks fired here — achievement manager listens
        // e.g. first prestige, prestige all skills, etc.
    }
}

sealed class PrestigeResult {
    object CAN_PRESTIGE : PrestigeResult()
    object AT_MAX : PrestigeResult()
    data class LEVEL_TOO_LOW(val required: Int, val current: Int) : PrestigeResult()
}

/** Placeholder Skills object - RSMod provides this globally in plugins */
object Skills {
    const val ATTACK    = 0
    const val DEFENCE   = 1
    const val STRENGTH  = 2
    const val HITPOINTS = 3
    const val RANGED    = 4
    const val PRAYER    = 5
    const val MAGIC     = 6
    const val COOKING   = 7
    const val WOODCUTTING = 8
    const val FLETCHING = 9
    const val FISHING   = 10
    const val FIREMAKING = 11
    const val CRAFTING  = 12
    const val SMITHING  = 13
    const val MINING    = 14
    const val HERBLORE  = 15
    const val AGILITY   = 16
    const val THIEVING  = 17
    const val SLAYER    = 18
    const val FARMING   = 19
    const val RUNECRAFTING = 20
    const val HUNTER   = 21
    const val CONSTRUCTION = 22

    val SKILL_NAMES = arrayOf(
        "Attack", "Defence", "Strength", "Hitpoints", "Ranged", "Prayer", "Magic",
        "Cooking", "Woodcutting", "Fletching", "Fishing", "Firemaking", "Crafting",
        "Smithing", "Mining", "Herblore", "Agility", "Thieving", "Slayer", "Farming",
        "Runecrafting", "Hunter", "Construction"
    )

    fun getSkillName(id: Int): String = SKILL_NAMES.getOrElse(id) { "Unknown" }
}
