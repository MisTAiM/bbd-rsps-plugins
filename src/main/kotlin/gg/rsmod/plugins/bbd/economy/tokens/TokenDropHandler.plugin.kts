package gg.rsmod.plugins.bbd.economy.tokens

import gg.rsmod.plugins.bbd.core.player.*

/**
 * Black Bulls Den - Token Drop Handler
 * Awards Boss Tokens and PvM Tokens on NPC kills.
 * Token amounts scale with boss difficulty.
 */

// Boss token rewards by NPC ID tier (quantity ranges)
// Format: npcId to (min tokens, max tokens, pvmTokens)
val BOSS_TOKEN_TABLE = mapOf(
    // Easy bosses (tier 1)
    2267 to Triple(50, 100, 5),     // Giant Mole
    239  to Triple(80, 150, 8),     // King Black Dragon
    941  to Triple(60, 120, 6),     // Chaos Elemental

    // Mid bosses (tier 2)
    8059 to Triple(150, 250, 15),   // Zulrah
    8059 to Triple(180, 280, 18),   // Vorkath (using same placeholder)
    5779 to Triple(200, 350, 20),   // Cerberus
    319  to Triple(120, 200, 12),   // Corporeal Beast
    6766 to Triple(160, 260, 16),   // Thermonuclear Smoke Devil
    5536 to Triple(140, 240, 14),   // Kraken

    // GWD bosses (tier 2-3)
    2215 to Triple(200, 300, 20),   // General Graardor
    6222 to Triple(200, 300, 20),   // Commander Zilyana
    6260 to Triple(200, 300, 20),   // Kree'arra
    6203 to Triple(200, 300, 20),   // K'ril Tsutsaroth

    // Hard bosses (tier 3)
    11051 to Triple(300, 500, 30),  // Alchemical Hydra
    9706  to Triple(280, 450, 28),  // Grotesque Guardians

    // Custom BBD bosses (tier 4-5)
    9000 to Triple(500, 800, 50),   // Apollo
    9001 to Triple(600, 900, 60),   // Azrael
    9002 to Triple(550, 850, 55),   // Poseidon
    9003 to Triple(550, 850, 55),   // Hephaestus
    9004 to Triple(700, 1000, 70),  // Ignis
    9005 to Triple(800, 1200, 80),  // Yama

    // Echo bosses (tier 5+)
    9100 to Triple(1000, 1500, 100), // Echo Cerberus
    9101 to Triple(1200, 1800, 120), // Echo DKs
    9102 to Triple(1100, 1600, 110)  // Echo Thermy
)

// Slayer kills also award small token amounts
val SLAYER_TOKEN_CHANCE = 0.05 // 5% chance per slayer kill

on_global_npc_kill {
    val npcId = npc.id
    val rewards = BOSS_TOKEN_TABLE[npcId]

    if (rewards != null) {
        val (minBoss, maxBoss, pvmAmt) = rewards
        val bossTokens = (minBoss..maxBoss).random()

        player.addBossTokens(bossTokens)
        player.addPvmTokens(pvmAmt)
        player.message("<col=ff9900>+$bossTokens Boss Tokens | +$pvmAmt PvM Tokens</col>")

        // Track total kills
        player.recordKill()
        val session = (player.attr[SESSION_KILLS_ATTR] ?: 0) + 1
        player.attr[SESSION_KILLS_ATTR] = session

        // Broadcast rare milestone kills
        if (session % 100 == 0) {
            player.world.broadcast("<col=ff9900>${player.username}</col> has reached <col=ffffff>$session kills</col> this session!")
        }
    }

    // Slayer point rewards
    val slayerTask = player.attr[gg.rsmod.plugins.bbd.core.player.SLAYER_TASK_KILLS_ATTR]
    if (slayerTask != null && slayerTask > 0) {
        // Decrement task counter and give points on completion
        val newCount = slayerTask - 1
        player.attr[gg.rsmod.plugins.bbd.core.player.SLAYER_TASK_KILLS_ATTR] = newCount

        // Small skilling/PvM tokens for slayer kills
        if (Math.random() < SLAYER_TOKEN_CHANCE) {
            player.addPvmTokens(1)
        }
    }
}

on_player_death {
    player.recordDeath()
    player.message("<col=cc0000>You have died! Deaths this account: ${player.getTotalDeaths()}</col>")
}
