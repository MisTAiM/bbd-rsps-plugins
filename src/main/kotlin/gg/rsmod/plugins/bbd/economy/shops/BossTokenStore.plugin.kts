package gg.rsmod.plugins.bbd.economy.shops

import gg.rsmod.plugins.bbd.core.player.*

/**
 * Black Bulls Den - Boss Token Store
 * Stock sourced from wiki.august.games/wiki/Boss_Token_Store
 *
 * Currency: Boss Tokens (earned from killing bosses)
 */

val BOSS_TOKEN_STORE_NPC = 8000  // Our custom NPC ID for the Boss Token Store vendor

// Item costs in Boss Tokens (from August wiki)
val BOSS_STORE_STOCK = linkedMapOf(
    // Prayer scrolls: 15,000 each
    21079 to 15_000,   // Pious prayer scroll
    21034 to 15_000,   // Dexterous prayer scroll
    21079 to 15_000,   // Arcane prayer scroll

    // World Boss Jars: 15,000 each
    30600 to 15_000,   // Vet'ion World Boss Jar
    30601 to 15_000,   // Sol Heredit World Boss Jar
    30602 to 15_000,   // Fee Fi Fo Fum Boss Jar

    // Consumables
    20989 to 50,       // Overload(+)(4) — 50 tokens
    22449 to 30,       // Prayer enhance(+)(4) — 30 tokens

    // Special items
    30603 to 100_000,  // Shard of insurance — 100k tokens
    22586 to 20_000    // Looting bag — 20k tokens
)

on_npc_option(npc = BOSS_TOKEN_STORE_NPC, option = "trade") {
    openBossTokenStore(player)
}

on_npc_option(npc = BOSS_TOKEN_STORE_NPC, option = "talk-to") {
    player.queue {
        chatNpc("Welcome to the Boss Token Store! I accept Boss Tokens earned from slaying bosses.", animation = 567)
        chatNpc("You currently have <col=ff9900>${player.getBossTokens()}</col> Boss Tokens.", animation = 568)
        when (options("Open shop", "How do I earn Boss Tokens?", "Leave")) {
            1 -> openBossTokenStore(player)
            2 -> {
                chatNpc("Boss Tokens are automatically awarded when you kill bosses.", animation = 567)
                chatNpc("The harder the boss, the more tokens you receive!", animation = 568)
            }
            3 -> {}
        }
    }
}

fun openBossTokenStore(player: Player) {
    // Display shop interface
    player.message("<col=ff9900>=== Boss Token Store ===</col>")
    player.message("Your Boss Tokens: <col=ffffff>${player.getBossTokens()}</col>")
    player.message("")

    BOSS_STORE_STOCK.forEach { (itemId, cost) ->
        val name = getItemName(itemId)
        player.message("<col=ffffff>$name</col> - <col=ff9900>$cost Boss Tokens</col>")
    }

    player.message("")
    player.message("Use <col=ff9900>::buyitem [item name]</col> to purchase.")
    // TODO: Open proper shop interface when interface system is implemented
    player.openShop("Boss Token Store")
}

on_command("buyitem") {
    val args = player.getCommandArgs()
    if (args.isEmpty()) {
        player.message("Usage: ::buyitem [item name]")
        return@on_command
    }
    val search = args.joinToString(" ").lowercase()
    val match = BOSS_STORE_STOCK.entries.find { (id, _) -> getItemName(id).lowercase().contains(search) }
    if (match == null) {
        player.message("Item not found: $search")
        return@on_command
    }
    val (itemId, cost) = match
    if (!player.deductBossTokens(cost)) {
        player.message("<col=cc0000>Not enough Boss Tokens! Need $cost, you have ${player.getBossTokens()}.</col>")
        return@on_command
    }
    player.inventory.add(itemId, 1)
    player.message("Purchased <col=ff9900>${getItemName(itemId)}</col> for <col=ffffff>$cost</col> Boss Tokens.")
    player.message("Remaining tokens: <col=ff9900>${player.getBossTokens()}</col>")
}

fun getItemName(itemId: Int): String {
    return when (itemId) {
        21079 -> "Pious prayer scroll"
        21034 -> "Dexterous prayer scroll"
        20989 -> "Overload(+)(4)"
        22449 -> "Prayer enhance(+)(4)"
        22586 -> "Looting bag"
        30600 -> "Vet'ion World Boss Jar"
        30601 -> "Sol Heredit World Boss Jar"
        30602 -> "Fee Fi Fo Fum Boss Jar"
        30603 -> "Shard of insurance"
        else  -> "Item #$itemId"
    }
}
