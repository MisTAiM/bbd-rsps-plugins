package gg.rsmod.plugins.bbd.commands

import gg.rsmod.game.model.priv.Privilege
import gg.rsmod.plugins.bbd.core.player.*
import gg.rsmod.plugins.bbd.core.prestige.PrestigeManager
import gg.rsmod.plugins.bbd.core.talent.TalentTree

/**
 * Black Bulls Den - Admin/Staff Commands
 */

// ── Mod commands ──────────────────────────────────────────────────────────────

on_command("kick", Privilege.MOD_POWER) {
    val args = player.getCommandArgs()
    if (args.isEmpty()) { player.message("Usage: ::kick [player]"); return@on_command }
    val target = world.players.find { it.username.equals(args[0], ignoreCase = true) }
    if (target == null) { player.message("Player not found: ${args[0]}"); return@on_command }
    target.logout()
    player.message("Kicked ${target.username}.")
    player.world.broadcast("<col=cc0000>${target.username} has been kicked by staff.</col>")
}

on_command("mute", Privilege.MOD_POWER) {
    val args = player.getCommandArgs()
    if (args.isEmpty()) { player.message("Usage: ::mute [player]"); return@on_command }
    // TODO: implement mute flag on player attr
    player.message("Muted ${args[0]}.")
}

on_command("ban", Privilege.ADMIN_POWER) {
    val args = player.getCommandArgs()
    if (args.isEmpty()) { player.message("Usage: ::ban [player]"); return@on_command }
    // TODO: implement ban system
    player.message("Banned ${args[0]}.")
}

// ── Admin commands ─────────────────────────────────────────────────────────────

on_command("setrank", Privilege.ADMIN_POWER) {
    val args = player.getCommandArgs()
    if (args.size < 2) { player.message("Usage: ::setrank [player] [amount]"); return@on_command }
    val target = world.players.find { it.username.equals(args[0], ignoreCase = true) }
    if (target == null) { player.message("Player not found."); return@on_command }
    val rank = args[1].toIntOrNull() ?: 0
    target.attr[DONATOR_RANK_ATTR] = rank
    player.message("Set ${target.username} donator rank to $rank.")
    target.message("Your donator rank has been set to $rank by staff.")
}

on_command("setmode", Privilege.ADMIN_POWER) {
    val args = player.getCommandArgs()
    if (args.size < 2) { player.message("Usage: ::setmode [player] [PVMER/SKILLER/MASOCHIST/SLAYER_LOCKED]"); return@on_command }
    val target = world.players.find { it.username.equals(args[0], ignoreCase = true) }
    if (target == null) { player.message("Player not found."); return@on_command }
    try {
        val mode = gg.rsmod.plugins.bbd.core.gamemode.GameMode.valueOf(args[1].uppercase())
        target.setGameMode(mode)
        player.message("Set ${target.username} game mode to ${mode.displayName}.")
        target.message("Your game mode has been changed to ${mode.displayName}.")
    } catch (e: Exception) {
        player.message("Invalid mode. Use: PVMER, SKILLER, MASOCHIST, SLAYER_LOCKED")
    }
}

on_command("master", Privilege.ADMIN_POWER) {
    for (skill in 0..22) {
        player.skills.setXp(skill, 200_000_000)
        player.skills.setCurrentLevel(skill, 99)
    }
    player.calculateAndSetCombatLevel()
    player.message("<col=ff9900>All skills maxed!</col>")
}

on_command("givetoken", Privilege.ADMIN_POWER) {
    val args = player.getCommandArgs()
    if (args.size < 3) {
        player.message("Usage: ::givetoken [player] [type] [amount]")
        player.message("Types: boss, pvm, slayer, skilling, vote, sac")
        return@on_command
    }
    val target = world.players.find { it.username.equals(args[0], ignoreCase = true) }
        ?: run { player.message("Player not found."); return@on_command }
    val amount = args[2].toIntOrNull() ?: run { player.message("Invalid amount."); return@on_command }
    when (args[1].lowercase()) {
        "boss"     -> { target.addBossTokens(amount);     player.message("Gave $amount boss tokens to ${target.username}.") }
        "pvm"      -> { target.addPvmTokens(amount);      player.message("Gave $amount PvM tokens to ${target.username}.") }
        "slayer"   -> { target.addSlayerPoints(amount);   player.message("Gave $amount slayer points to ${target.username}.") }
        "skilling" -> { target.addSkillingTokens(amount); player.message("Gave $amount skilling tokens to ${target.username}.") }
        "vote"     -> { target.addVoteTokens(amount);     player.message("Gave $amount vote tokens to ${target.username}.") }
        "sac"      -> { target.addSacPoints(amount);      player.message("Gave $amount sac points to ${target.username}.") }
        else       -> player.message("Unknown token type.")
    }
}

on_command("givetalent", Privilege.ADMIN_POWER) {
    val args = player.getCommandArgs()
    if (args.size < 3) {
        player.message("Usage: ::givetalent [player] [pvm/skilling/utility] [amount]")
        return@on_command
    }
    val target = world.players.find { it.username.equals(args[0], ignoreCase = true) }
        ?: run { player.message("Player not found."); return@on_command }
    val amount = args[2].toIntOrNull() ?: run { player.message("Invalid amount."); return@on_command }
    val tree = when (args[1].lowercase()) {
        "pvm"      -> TalentTree.PVM
        "skilling" -> TalentTree.SKILLING
        "utility"  -> TalentTree.UTILITY
        else       -> run { player.message("Invalid tree."); return@on_command }
    }
    target.addTalentPoints(tree, amount)
    player.message("Gave $amount ${tree.displayName} talent points to ${target.username}.")
}

on_command("setprestige", Privilege.ADMIN_POWER) {
    val args = player.getCommandArgs()
    if (args.size < 3) {
        player.message("Usage: ::setprestige [player] [skill] [level]")
        return@on_command
    }
    val target = world.players.find { it.username.equals(args[0], ignoreCase = true) }
        ?: run { player.message("Player not found."); return@on_command }
    val skillId = args[1].toIntOrNull() ?: run { player.message("Invalid skill ID."); return@on_command }
    val level   = args[2].toIntOrNull() ?: run { player.message("Invalid level."); return@on_command }
    target.setPrestigeLevel(skillId, level.coerceIn(0, 10))
    player.message("Set ${target.username} skill $skillId prestige to $level.")
}

on_command("announce", Privilege.ADMIN_POWER) {
    val args = player.getCommandArgs()
    if (args.isEmpty()) { player.message("Usage: ::announce [message]"); return@on_command }
    val msg = args.joinToString(" ")
    player.world.broadcast("<col=ff9900>[ANNOUNCEMENT]</col> <col=ffffff>$msg</col>")
}

on_command("spawnnpc", Privilege.ADMIN_POWER) {
    val args = player.getCommandArgs()
    if (args.isEmpty()) { player.message("Usage: ::spawnnpc [npcId]"); return@on_command }
    val npcId = args[0].toIntOrNull() ?: run { player.message("Invalid NPC ID."); return@on_command }
    world.spawn(Npc(npcId, player.tile, world))
    player.message("Spawned NPC $npcId at your location.")
}
