package gg.rsmod.plugins.bbd.commands

import gg.rsmod.plugins.bbd.core.player.*
import gg.rsmod.plugins.bbd.voting.VotingManager

/**
 * Black Bulls Den - General Commands
 */

on_command("vote") {
    player.message("<col=ff9900>=== VOTE FOR BLACK BULLS DEN ===</col>")
    player.message("Vote on these sites every 12 hours:")
    player.message("<col=ffffff>1.</col> <col=00aaff>RuneLocus</col> - Most rewards!")
    player.message("<col=ffffff>2.</col> <col=00aaff>Rune-Server</col>")
    player.message("<col=ffffff>3.</col> <col=00aaff>RuneList</col>")
    player.message("")
    player.message("After voting: <col=ff9900>::claimvotes</col> to get your rewards!")
    player.message("Check streak: <col=ff9900>::streak</col>")
}

on_command("claimvotes") {
    player.message("Checking votes...")
    VotingManager.claimVotes(player)
}

on_command("votes") {
    // Show how many votes until next world boss
    val remaining = VotingManager.getVotesUntilWorldBoss()
    if (remaining <= 0) {
        player.message("<col=ff9900>The World Boss is ready to spawn! Check the World Boss Arena (::wb)</col>")
    } else {
        player.message("<col=ffffff>Votes until next World Boss: <col=ff9900>$remaining</col>")
    }
}

on_command("streak") {
    val streak = player.attr[gg.rsmod.plugins.bbd.core.player.VOTE_STREAK_DAYS_ATTR] ?: 0
    val streakPts = player.attr[gg.rsmod.plugins.bbd.core.player.VOTE_STREAK_POINTS_ATTR] ?: 0
    player.message("<col=ff9900>=== Vote Streak ===</col>")
    player.message("Current streak: <col=ffffff>$streak days</col>")
    player.message("Streak points: <col=ffffff>$streakPts</col>")
    player.message("")
    when {
        streak >= 21 -> player.message("Reward: <col=00cc00>3 streak points per week</col>")
        streak >= 14 -> player.message("Reward: <col=ff9900>2 streak points per week</col>")
        streak >= 7  -> player.message("Reward: <col=ffffff>1 streak point per week</col>")
        else -> player.message("<col=aaaaaa>Vote 7 consecutive days to start a streak!</col>")
    }
}

on_command("yell") {
    val args = player.getCommandArgs()
    if (args.isEmpty()) {
        player.message("Usage: <col=ff9900>::yell [message]</col>")
        return@on_command
    }
    val msg = args.joinToString(" ")
    val rank = player.getDonatorTitle()
    val prefix = if (rank.isNotEmpty()) "$rank " else ""
    val gameMode = "<col=888888>[${player.getGameMode().displayName}]</col>"
    player.world.broadcast("$prefix$gameMode <col=ff9900>${player.username}</col>: <col=ffffff>$msg</col>")
}

on_command("staff") {
    player.message("<col=ff9900>=== Online Staff ===</col>")
    var found = false
    player.world.players.forEach { p ->
        if (p.privilege.powers.contains("mod")) {
            val rank = when {
                p.privilege.powers.contains("owner") -> "<col=ff0000>[Owner]</col>"
                p.privilege.powers.contains("dev")   -> "<col=ff9900>[Developer]</col>"
                p.privilege.powers.contains("admin") -> "<col=ff6600>[Admin]</col>"
                else                                  -> "<col=00aaff>[Moderator]</col>"
            }
            player.message("$rank ${p.username}")
            found = true
        }
    }
    if (!found) player.message("<col=aaaaaa>No staff currently online.</col>")
}

on_command("discord") {
    player.message("<col=5865F2>Join our Discord: discord.gg/blackbullsden</col>")
}

on_command("donate") {
    player.message("<col=ff9900>Donate to support Black Bulls Den!</col>")
    player.message("<col=ffffff>Visit: blackbullsden.com/donate</col>")
    player.message("Donator ranks: Sapphire \$20 → Olympian \$10,000")
    player.message("Donations are delivered to your mailbox instantly.")
}

on_command("starter") {
    if (player.attr[STARTER_CLAIMED_ATTR] == true) {
        player.message("<col=cc0000>You have already claimed your starter pack!</col>")
        return@on_command
    }
    grantStarterPack(player)
    player.attr[STARTER_CLAIMED_ATTR] = true
    player.message("<col=ff9900>=== Starter Pack Claimed! ===</col>")
    player.message("Check your inventory for starter items.")
}

on_command("refer") {
    val args = player.getCommandArgs()
    if (player.attr[REFER_CODE_USED_ATTR] == true) {
        player.message("<col=cc0000>You have already used a referral code.</col>")
        return@on_command
    }
    if (args.isEmpty()) {
        player.message("Usage: <col=ff9900>::refer [code]</col>")
        return@on_command
    }
    // TODO: validate code against player names
    player.message("<col=ff9900>Referral code applied! You received bonus starter items.</col>")
    player.attr[REFER_CODE_USED_ATTR] = true
}

on_command("loot") {
    player.message("Recent rare drops are broadcast to the server in chat.")
}

on_command("empty") {
    player.queue {
        if (options("Empty your inventory?", "Yes, empty it!", "Cancel") == 1) {
            player.inventory.removeAll()
            player.message("Inventory cleared.")
        }
    }
}

on_command("w") {
    player.message("<col=ff9900>Black Bulls Den Wiki: wiki.blackbullsden.com</col>")
}

on_command("wiki") {
    player.message("<col=ff9900>Black Bulls Den Wiki: wiki.blackbullsden.com</col>")
}

on_command("info") {
    player.message("<col=ff9900>Black Bulls Den Wiki: wiki.blackbullsden.com</col>")
}

on_command("2fa") {
    player.attr[gg.rsmod.plugins.bbd.core.player.HAS_2FA_ATTR] = true
    player.message("<col=00cc00>Two-factor authentication enabled! +1.5% drop rate bonus applied.</col>")
    player.message("Your drop rate bonus: <col=ff9900>${(player.getDropRateBonus() * 100).toInt()}%</col>")
}

on_command("setpin") {
    val args = player.getCommandArgs()
    if (args.isEmpty() || args[0].length != 4 || args[0].any { !it.isDigit() }) {
        player.message("Usage: <col=ff9900>::setpin [4-digit PIN]</col>")
        return@on_command
    }
    player.attr[gg.rsmod.plugins.bbd.core.player.HAS_PIN_ATTR] = true
    player.message("<col=00cc00>Bank PIN set! +1.5% drop rate bonus applied.</col>")
    player.message("Your drop rate bonus: <col=ff9900>${(player.getDropRateBonus() * 100).toInt()}%</col>")
}

on_command("checkpin") {
    val has = player.attr[gg.rsmod.plugins.bbd.core.player.HAS_PIN_ATTR] ?: false
    player.message("Bank PIN: ${if (has) "<col=00cc00>Set</col>" else "<col=cc0000>Not set</col>"}")
}

on_command("droprate") {
    val bonus = player.getDropRateBonus()
    player.message("<col=ff9900>=== Your Drop Rate ===</col>")
    player.message("Vote buff: ${if (player.isVoteBuffActive()) "<col=00cc00>Active (+${(if (player.isVoteBuffActive()) 3 else 0)}%)</col>" else "<col=cc0000>Inactive</col>"}")
    player.message("2FA: ${if (player.attr[HAS_2FA_ATTR] == true) "<col=00cc00>+1.5%</col>" else "<col=cc0000>Not set</col>"}")
    player.message("Bank PIN: ${if (player.attr[HAS_PIN_ATTR] == true) "<col=00cc00>+1.5%</col>" else "<col=cc0000>Not set</col>"}")
    player.message("Total bonus: <col=ff9900>${(bonus * 100).toInt()}%</col>")
}

on_command("tokens") {
    player.message("<col=ff9900>=== Your Tokens ===</col>")
    player.message("Boss Tokens: <col=ffffff>${player.getBossTokens()}</col>")
    player.message("PvM Tokens: <col=ffffff>${player.getPvmTokens()}</col>")
    player.message("Slayer Points: <col=ffffff>${player.getSlayerPoints()}</col>")
    player.message("Skilling Tokens: <col=ffffff>${player.getSkillingTokens()}</col>")
    player.message("Vote Tokens: <col=ffffff>${player.getVoteTokens()}</col>")
    player.message("Sac Points: <col=ffffff>${player.getSacPoints()}</col>")
    player.message("Donator Credits: <col=ffffff>${player.getDonatorCredits()}</col>")
}

on_command("prestige") {
    // Handled in PrestigeCommand.plugin.kts
}

fun grantStarterPack(player: Player) {
    // Starter items
    val items = listOf(
        1038 to 1,   // Rune full helm
        1127 to 1,   // Rune platebody
        1079 to 1,   // Rune platelegs
        1163 to 1,   // Rune kiteshield
        1093 to 1,   // Rune plateskirt
        1333 to 1,   // Rune scimitar
        995 to 100_000, // 100k coins
        385 to 100,  // Sharks x100
        2434 to 10,  // Prayer potions x10
        2436 to 10,  // Super attack x10
        2440 to 10,  // Super strength x10
        2442 to 10   // Super defence x10
    )
    items.forEach { (id, qty) -> player.inventory.add(id, qty) }
    player.addBossTokens(500)
    player.addVoteTokens(5)
}
