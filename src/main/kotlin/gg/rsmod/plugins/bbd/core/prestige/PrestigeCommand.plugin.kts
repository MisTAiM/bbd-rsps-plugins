package gg.rsmod.plugins.bbd.core.prestige

import gg.rsmod.plugins.bbd.core.player.getGameMode
import gg.rsmod.plugins.bbd.core.player.getPrestigeLevel
import gg.rsmod.plugins.bbd.core.player.getTalentPoints
import gg.rsmod.plugins.bbd.core.talent.TalentTree

/**
 * Black Bulls Den - Prestige Command
 * ::prestige [skill] — prestige a skill
 * ::prestige info    — show all prestige levels
 */

on_command("prestige") {
    val args = player.getCommandArgs()

    if (args.isEmpty() || args[0] == "info") {
        // Show overview
        player.message(PrestigeManager.buildPrestigeOverview(player))
        player.message("Use <col=ff9900>::prestige [skillname]</col> to prestige a skill.")
        return@on_command
    }

    val skillName = args[0].lowercase()
    val skillId = findSkillId(skillName)

    if (skillId == -1) {
        player.message("<col=cc0000>Unknown skill: ${args[0]}</col>")
        player.message("Example: <col=ff9900>::prestige attack</col>")
        return@on_command
    }

    player.queue {
        val skillDisplayName = Skills.getSkillName(skillId)
        val currentPrestige  = player.getPrestigeLevel(skillId)
        val required         = PrestigeConstants.getLevelRequired(currentPrestige)
        val currentLevel     = player.skills.getBaseLevel(skillId)

        chatbox("Prestige $skillDisplayName?",
            "Current prestige: $currentPrestige",
            "Required level: $required (you are: $currentLevel)",
            "This will reset your $skillDisplayName to level 1.")

        if (options("Yes, prestige!", "Cancel") == 1) {
            PrestigeManager.prestige(player, skillId)
        } else {
            player.message("Prestige cancelled.")
        }
    }
}

on_command("checkprestige") {
    player.message(PrestigeManager.buildPrestigeOverview(player))
}

fun findSkillId(name: String): Int {
    return Skills.SKILL_NAMES.indexOfFirst { it.lowercase() == name }.let {
        if (it == -1) {
            // Try partial match
            Skills.SKILL_NAMES.indexOfFirst { sn -> sn.lowercase().startsWith(name) }
        } else it
    }
}
