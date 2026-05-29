package gg.rsmod.plugins.bbd.core.gamemode

import gg.rsmod.plugins.bbd.core.player.getGameMode
import gg.rsmod.plugins.bbd.core.player.hasModeChosen
import gg.rsmod.plugins.bbd.core.player.isVoteBuffActive
import gg.rsmod.plugins.bbd.core.prestige.Skills

/**
 * Black Bulls Den - XP Rate Handler
 * Applies game mode XP multipliers to all skill experience gains.
 * Also handles Slayer Locked skill restrictions.
 */

// RSMod fires this before applying XP — we override the amount
set_xp_rate_logic {
    val mode = player.getGameMode()

    // Base multiplier from game mode
    var multiplier = mode.xpMultiplier

    // AFK zone vote buff: +100% XP in AFK zone when buff active
    // (handled separately in afk zone plugin)

    xpRate = (xpRate * multiplier).toLong()
}

// Hook into level-up event to award talent points
set_level_up_logic {
    val skill     = player.attr[LEVEL_UP_SKILL_ID]!!
    val increment = player.attr[LEVEL_UP_INCREMENT]!!

    // Calculate combat level if applicable
    if (net.runelite.client.game.Skills.isCombat(skill)) {
        player.calculateAndSetCombatLevel()
    }

    // Award talent points via TalentPointEarner
    TalentPointEarner.onLevelUp(player, skill, increment)

    // Show level up chatbox
    player.queue {
        levelUpMessageBox(skill, increment)
    }
}
