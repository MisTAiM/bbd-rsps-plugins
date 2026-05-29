package gg.rsmod.plugins.bbd.commands

import gg.rsmod.plugins.bbd.core.player.*

/**
 * Black Bulls Den - Teleport Commands
 */

// Home coords from game.yml: home-x=3087, home-z=3497
val HOME_X = 3087
val HOME_Z = 3497

val AFK_ZONE_X  = 3090
val AFK_ZONE_Z  = 3510
val WORLD_BOSS_X = 3150
val WORLD_BOSS_Z = 3550
val DDZ_X = 3200
val DDZ_Z = 3560

on_command("home") {
    player.moveTo(HOME_X, HOME_Z)
    player.message("Welcome home, <col=ff9900>${player.username}</col>!")
}

on_command("afk") {
    player.moveTo(AFK_ZONE_X, AFK_ZONE_Z)
    player.message("Teleported to the AFK Zone.")
}

on_command("wb") {
    player.moveTo(WORLD_BOSS_X, WORLD_BOSS_Z)
    player.message("Teleported to the World Boss Arena.")
}

on_command("star") {
    if (!player.isVoteBuffActive()) {
        player.message("<col=cc0000>You need an active vote buff to access Shooting Stars!</col>")
        player.message("Vote at <col=ff9900>::vote</col> and claim with <col=ff9900>::claimvotes</col>.")
        return@on_command
    }
    // TODO: teleport to active shooting star location
    player.message("Teleporting to the Shooting Star...")
    player.moveTo(HOME_X, HOME_Z)
}

on_command("ddz") {
    if (!player.isDragonstone()) {
        player.message("<col=cc0000>You need Dragonstone rank or higher to access the Dragonstone Donor Zone!</col>")
        player.message("Your current rank: ${player.getDonatorTitle()}")
        return@on_command
    }
    player.moveTo(DDZ_X, DDZ_Z)
    player.message("Welcome to the Dragonstone Donor Zone!")
}

on_command("slayer") {
    // Teleport to slayer task location if applicable
    player.message("Use the Slayer Masters at home to get a task, then teleport via the Slayer interface.")
}

on_command("bank") {
    player.openBank()
}
