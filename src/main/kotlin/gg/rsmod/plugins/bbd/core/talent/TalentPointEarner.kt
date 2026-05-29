package gg.rsmod.plugins.bbd.core.talent

import gg.rsmod.game.model.entity.Player
import gg.rsmod.plugins.bbd.core.gamemode.GameMode
import gg.rsmod.plugins.bbd.core.player.*
import gg.rsmod.plugins.bbd.core.prestige.Skills

/**
 * Black Bulls Den - Talent Point Earner
 * Awards talent points on skill level-up based on game mode.
 *
 * Formula: 1 point per 40 levels gained (base)
 * Game mode modifies this interval:
 *   PvMer:    1 point per 36 levels in combat skills  (+20%)
 *   Skiller:  1 point per 36 levels in skilling       (+20%)
 *   Masochist: 1 point per 36 levels in all skills    (+10%)
 *   SL:       1 point per 36 levels in combat         (+20%)
 */
object TalentPointEarner {

    private const val BASE_INTERVAL = 40

    /**
     * Called on every level-up.
     * We track cumulative levels per skill tree to decide when to award points.
     */
    fun onLevelUp(player: Player, skill: Int, levelsGained: Int) {
        val mode       = player.getGameMode()
        val isCombat   = Skills.isCombatSkill(skill)

        // Determine effective interval for this player/mode/skill
        val combatMultiplier   = mode.talentBonusCombat
        val skillingMultiplier = mode.talentBonusSkilling

        val interval = when {
            isCombat   -> (BASE_INTERVAL / combatMultiplier).toInt().coerceAtLeast(1)
            else       -> (BASE_INTERVAL / skillingMultiplier).toInt().coerceAtLeast(1)
        }

        // Track cumulative levels and award points at interval thresholds
        // We use a simple approach: check if any level-up crosses an interval boundary
        val currentLevel = player.skills.getBaseLevel(skill)
        val previousLevel = currentLevel - levelsGained

        var pointsEarned = 0
        for (lvl in (previousLevel + 1)..currentLevel) {
            if (lvl % interval == 0) pointsEarned++
        }

        if (pointsEarned > 0) {
            val tree = if (isCombat) TalentTree.PVM else TalentTree.SKILLING
            player.addTalentPoints(tree, pointsEarned)
        }

        // Slayer Locked: also earn utility points for combat levels
        if (mode == GameMode.SLAYER_LOCKED && isCombat && currentLevel % BASE_INTERVAL == 0) {
            player.addTalentPoints(TalentTree.UTILITY, 1)
        }
    }
}
