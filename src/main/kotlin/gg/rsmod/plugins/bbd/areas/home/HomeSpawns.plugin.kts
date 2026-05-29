package gg.rsmod.plugins.bbd.areas.home

import gg.rsmod.plugins.bbd.core.player.*

/**
 * Black Bulls Den - Home Area Setup
 * Prifddinas-inspired hub area centered at 3087, 3497
 *
 * Home includes (per August wiki):
 * - Grand Exchange
 * - Portal Nexus (teleport hub)
 * - Spellbook altar
 * - Altar (prayer restore)
 * - Rejuvenation Pool (heal + prayer + cure venom)
 * - NPC Shops
 * - Slayer Masters
 * - Vote Obelisk
 * - AFK Zone (north of barrier)
 * - World Boss Arena
 */

val HOME_X = 3087
val HOME_Z = 3497

// ── Object IDs ────────────────────────────────────────────────────────────────
val ALTAR_OBJECT           = 409    // Prayer altar
val REJUVENATION_POOL_OBJ  = 30800  // Custom pool object
val PORTAL_NEXUS_OBJ       = 30801  // Teleport nexus
val SPELLBOOK_ALTAR_OBJ    = 30802  // Switch spellbooks
val VOTE_OBELISK_OBJ       = 30803  // Vote obelisk

// ── NPC IDs ───────────────────────────────────────────────────────────────────
val BOSS_TOKEN_SHOP_NPC    = 8000
val PVM_TOKEN_SHOP_NPC     = 8001
val VOTE_SHOP_NPC          = 8002
val PRESTIGE_SHOP_NPC      = 8003
val SLAYER_MASTER_NPC      = 8004   // Main slayer master
val GENERAL_STORE_NPC      = 8005
val BANKER_NPC             = 494    // Standard banker

// ── Rejuvenation Pool ─────────────────────────────────────────────────────────
on_obj_option(obj = REJUVENATION_POOL_OBJ, option = "drink") {
    val hpRestored    = player.skills.getMaxLevel(Skills.HITPOINTS) - player.skills.getCurrentLevel(Skills.HITPOINTS)
    val prayRestored  = player.skills.getMaxLevel(Skills.PRAYER) - player.skills.getCurrentLevel(Skills.PRAYER)

    player.skills.setCurrentLevel(Skills.HITPOINTS, player.skills.getMaxLevel(Skills.HITPOINTS))
    player.skills.setCurrentLevel(Skills.PRAYER,    player.skills.getMaxLevel(Skills.PRAYER))
    player.skills.setCurrentLevel(Skills.RUNECRAFTING, player.skills.getMaxLevel(Skills.RUNECRAFTING)) // cure poison mechanic

    player.message("<col=00cc00>You drink from the rejuvenation pool and feel refreshed!</col>")
    if (hpRestored > 0)   player.message("Restored $hpRestored Hitpoints.")
    if (prayRestored > 0) player.message("Restored $prayRestored Prayer points.")

    // Achievement checks
    if (hpRestored > 0) {
        checkAchievement(player, AchievementId.HEALTHY_SIP)
    }
    if (prayRestored > 0) {
        checkAchievement(player, AchievementId.HOLY_SIP)
    }
}

// ── Prayer Altar ──────────────────────────────────────────────────────────────
on_obj_option(obj = ALTAR_OBJECT, option = "pray") {
    val restored = player.skills.getMaxLevel(Skills.PRAYER) - player.skills.getCurrentLevel(Skills.PRAYER)
    player.skills.setCurrentLevel(Skills.PRAYER, player.skills.getMaxLevel(Skills.PRAYER))
    if (restored > 0) {
        player.message("You recharge your Prayer points.")
    }
}

// Sapphire+ can use noted bones on altar
on_obj_option(obj = ALTAR_OBJECT, option = "pray at") {
    player.queue {
        if (player.isSapphire()) {
            chatPlayer("I'd like to use noted bones on the altar.")
            // TODO: Open bone selection interface
        } else {
            chatPlayer("I'd like to train prayer here.")
        }
    }
}

// ── Spellbook Altar ───────────────────────────────────────────────────────────
on_obj_option(obj = SPELLBOOK_ALTAR_OBJ, option = "activate") {
    player.queue {
        when (options("Standard spellbook", "Ancient Magicks", "Lunar spellbook", "Arceuus spellbook")) {
            1 -> { player.varps.setState(439, 0); player.message("You switch to the Standard spellbook.") }
            2 -> { player.varps.setState(439, 1); player.message("You switch to Ancient Magicks.") }
            3 -> { player.varps.setState(439, 2); player.message("You switch to the Lunar spellbook.") }
            4 -> { player.varps.setState(439, 3); player.message("You switch to the Arceuus spellbook.") }
        }
    }
}

// ── Portal Nexus ──────────────────────────────────────────────────────────────
on_obj_option(obj = PORTAL_NEXUS_OBJ, option = "teleport") {
    player.queue {
        openPortalNexus(this, player)
    }
}

suspend fun openPortalNexus(task: QueueTask, player: Player) {
    when (task.options(
        "Bosses", "Skills", "Raids", "Slayer", "Wilderness", "Other"
    )) {
        1 -> openBossPortals(task, player)
        2 -> openSkillingPortals(task, player)
        3 -> openRaidPortals(task, player)
        4 -> { player.message("Use Slayer Masters at home to get a task.") }
        5 -> openWildernessPortals(task, player)
        6 -> openOtherPortals(task, player)
    }
}

suspend fun openBossPortals(task: QueueTask, player: Player) {
    when (task.options("Zulrah", "Vorkath", "Cerberus", "GWD", "Alch Hydra", "Custom Bosses")) {
        1 -> player.moveTo(2199, 3055)  // Zulrah
        2 -> player.moveTo(1249, 3572)  // Vorkath
        3 -> player.moveTo(1240, 1249)  // Cerberus
        4 -> player.moveTo(2917, 5300)  // GWD
        5 -> player.moveTo(1359, 10212) // Alchemical Hydra
        6 -> openCustomBossPortals(task, player)
    }
}

suspend fun openCustomBossPortals(task: QueueTask, player: Player) {
    when (task.options("Apollo", "Azrael", "Poseidon", "Hephaestus", "Ignis", "Yama")) {
        1 -> { player.moveTo(3100, 3500); player.message("Teleporting to Apollo's lair...") }
        2 -> { player.moveTo(3105, 3500); player.message("Teleporting to Azrael's lair...") }
        3 -> { player.moveTo(3110, 3500); player.message("Teleporting to Poseidon's domain...") }
        4 -> { player.moveTo(3115, 3500); player.message("Teleporting to Hephaestus' forge...") }
        5 -> { player.moveTo(3120, 3500); player.message("Teleporting to Ignis' inferno...") }
        6 -> { player.moveTo(3125, 3500); player.message("Teleporting to Yama's chasm...") }
    }
}

suspend fun openSkillingPortals(task: QueueTask, player: Player) {
    when (task.options("Mining", "Woodcutting", "Fishing", "Thieving", "AFK Zone")) {
        1 -> player.moveTo(HOME_X + 5, HOME_Z + 10)
        2 -> player.moveTo(HOME_X + 8, HOME_Z + 10)
        3 -> player.moveTo(HOME_X + 10, HOME_Z + 10)
        4 -> player.moveTo(HOME_X + 12, HOME_Z + 10)
        5 -> player.moveTo(AFK_ZONE_X, AFK_ZONE_Z)
    }
}

suspend fun openRaidPortals(task: QueueTask, player: Player) {
    when (task.options("Chambers of Xeric", "Theatre of Blood", "Tombs of Amascut")) {
        1 -> player.moveTo(1234, 3560)
        2 -> player.moveTo(3232, 4317)
        3 -> player.moveTo(3274, 5128)
    }
}

suspend fun openWildernessPortals(task: QueueTask, player: Player) {
    player.message("Entering the Wilderness - use at your own risk!")
    player.moveTo(3098, 3530)
}

suspend fun openOtherPortals(task: QueueTask, player: Player) {
    when (task.options("Grand Exchange", "Dragonstone Zone", "World Boss", "Barrows")) {
        1 -> player.moveTo(HOME_X, HOME_Z)
        2 -> {
            if (!player.isDragonstone()) {
                player.message("<col=cc0000>Dragonstone rank required!</col>")
            } else {
                player.moveTo(DDZ_X, DDZ_Z)
            }
        }
        3 -> player.moveTo(WORLD_BOSS_X, WORLD_BOSS_Z)
        4 -> player.moveTo(3565, 3314)
    }
}

// ── Vote Obelisk ──────────────────────────────────────────────────────────────
on_obj_option(obj = VOTE_OBELISK_OBJ, option = "check") {
    player.message("<col=ff9900>=== Daily Vote Rewards ===</col>")
    player.message("Vote then claim with <col=ff9900>::claimvotes</col> to unlock daily rewards.")
    player.message("Your streak: <col=ffffff>${player.attr[VOTE_STREAK_DAYS_ATTR] ?: 0} days</col>")
    player.message("Streak points: <col=ffffff>${player.attr[VOTE_STREAK_POINTS_ATTR] ?: 0}</col>")
}

// ── Login hook ────────────────────────────────────────────────────────────────
on_login {
    // Welcome message
    if (player.attr[gg.rsmod.plugins.bbd.core.player.GAME_MODE_CHOSEN_ATTR] != true) {
        // First login — trigger game mode selection
        player.queue {
            selectGameMode(this, player)
        }
    } else {
        val mode = player.getGameMode()
        player.message("<col=ff9900>Welcome back to Black Bulls Den, ${player.username}!</col>")
        player.message("Mode: <col=ffffff>${mode.displayName}</col>  |  Kills: <col=ffffff>${player.getTotalKills()}</col>  |  Deaths: <col=ffffff>${player.getTotalDeaths()}</col>")

        if (player.isVoteBuffActive()) {
            player.message("<col=00cc00>Your vote buff is active! Time remaining: ${player.getVoteBuffTimeRemaining()}</col>")
        } else {
            player.message("<col=aaaaaa>Vote buff inactive. Type <col=ff9900>::vote</col> to vote!</col>")
        }
    }
}

suspend fun selectGameMode(task: QueueTask, player: Player) {
    task.chatNpc("Welcome to Black Bulls Den! Before you begin your adventure, choose your game mode.", animation = 567)
    task.chatNpc("This choice affects your XP rate, max prestige, and talent point bonuses.", animation = 568)

    when (task.options(
        "PvMer (20x XP, +20% PvM talents, max P7)",
        "Skiller (20x XP, +20% Skilling talents, max P7)",
        "Masochist (5x XP, +10% all talents, max P10)",
        "Slayer Locked (10x XP, SL restrictions, max P9)"
    )) {
        1 -> {
            player.setGameMode(gg.rsmod.plugins.bbd.core.gamemode.GameMode.PVMER)
            task.chatPlayer("I'll be a PvMer!", animation = 554)
        }
        2 -> {
            player.setGameMode(gg.rsmod.plugins.bbd.core.gamemode.GameMode.SKILLER)
            task.chatPlayer("I'll focus on skilling!", animation = 554)
        }
        3 -> {
            player.setGameMode(gg.rsmod.plugins.bbd.core.gamemode.GameMode.MASOCHIST)
            task.chatPlayer("Give me the hardest challenge!", animation = 554)
        }
        4 -> {
            player.setGameMode(gg.rsmod.plugins.bbd.core.gamemode.GameMode.SLAYER_LOCKED)
            task.chatPlayer("I'll be Slayer Locked!", animation = 554)
        }
    }

    val mode = player.getGameMode()
    task.chatNpc("Excellent choice! You are now a <col=ff9900>${mode.displayName}</col>.", animation = 567)
    task.chatNpc("XP rate: ${mode.xpMultiplier.toInt()}x | Max prestige: ${mode.maxPrestige}", animation = 568)
    task.chatNpc("Type ::starter for your starter pack and ::vote to get bonus rewards!", animation = 567)

    player.message("<col=ff9900>Welcome to Black Bulls Den!</col>")
    player.message("Game mode: <col=ff9900>${mode.displayName}</col>")
    player.message("Type <col=ff9900>::starter</col> to claim your starter pack!")
}

// Helper constants
val AFK_ZONE_X  = 3090
val AFK_ZONE_Z  = 3510
val DDZ_X       = 3200
val DDZ_Z       = 3560
val WORLD_BOSS_X = 3150
val WORLD_BOSS_Z = 3550

fun checkAchievement(player: Player, id: Int) {
    if (!player.hasAchievement(id)) {
        player.completeAchievement(id)
        player.message("<col=ff9900>[Achievement Unlocked!]</col> ${AchievementId.getName(id)}")
    }
}

object AchievementId {
    const val HEALTHY_SIP = 1
    const val HOLY_SIP    = 2

    fun getName(id: Int): String = when (id) {
        HEALTHY_SIP -> "Healthy Sip"
        HOLY_SIP    -> "Holy Sip"
        else        -> "Achievement #$id"
    }
}

object Skills {
    const val HITPOINTS    = 3
    const val PRAYER       = 5
    const val RUNECRAFTING = 20
}
