package gg.rsmod.plugins.bbd.bosses.yama

import gg.rsmod.plugins.bbd.core.player.getDropRateBonus

/**
 * Black Bulls Den - Yama Boss Drop Table
 * Complete drops sourced from wiki.august.games/wiki/Yama
 */
object YamaDrops {

    val NPC_ID = 9005
    val PET_NPC_ID = "Yami"

    /** Always drop */
    val ALWAYS = listOf(
        Drop(592, 1, 1)  // Infernal ashes
    )

    /** Common/Uncommon: 1/10 chance */
    val COMMON = listOf(
        Drop(995,  120_000, 600_000),      // Coins
        Drop(2434, 25,      50),            // Prayer potion(4)
        Drop(3024, 10,      15),            // Super restore(4)
        Drop(12695, 10,     15),            // Super combat potion(4)
        Drop(30510, 21,     35),            // Noxifer (herb)
        Drop(30511, 21,     35),            // Buchu leaf
        Drop(30512, 21,     35),            // Cicely
        Drop(30502, 1,      1),             // Major combat XP token
        Drop(30503, 1,      1),             // Major skilling XP token
        Drop(30504, 2,      2),             // Minor combat XP token
        Drop(30505, 2,      2),             // Minor skilling XP token
        Drop(30520, 600,    1800),          // Upgrade gems
        Drop(BOSS_TOKEN_ID, 84, 240)        // Boss tokens
    )

    /** Rare/Super-rare */
    val RARE = listOf(
        Drop(536,   250,    1000),          // Dragon bones
        Drop(995,   3_600_000, 6_000_000), // Coins
        Drop(6573,  1,      3),             // Onyx
        Drop(19529, 1,      1),             // Zenyte
        Drop(22449, 10,     30),            // Prayer enhance(+)(4)
        Drop(20989, 10,     30),            // Overload(+)(4)
        Drop(22780, 120,    350),           // Superior dragon bones
        Drop(30502, 5,      5),             // Major combat XP token x5
        Drop(30503, 5,      5),             // Major skilling XP token x5
        Drop(22783, 350,    750),           // Superior bones
        Drop(22784, 250,    400),           // Superior big bones
        Drop(30700, 1,      1),             // $10 Bond
        Drop(30701, 1,      1),             // $5 Bond
        Drop(30521, 1,      1)              // Talent respec token
    )

    /** Regular always drops */
    val REGULAR = listOf(
        Drop(385,   3,      4),             // Shark
        Drop(554,   20_000, 40_000),        // Fire rune
        Drop(565,   250,    400),           // Blood rune
        Drop(566,   750,    1000),          // Soul rune
        Drop(3053,  10,     10),            // Mystic fire staff x10
        Drop(1618,  40,     80),            // Uncut diamond
        Drop(1620,  50,     100),           // Uncut ruby
        Drop(1622,  30,     70),            // Uncut dragonstone
        Drop(2434,  2,      2),             // Prayer potion(4) x2
        Drop(1103,  3,      8),             // Dragon chainbody
        Drop(3142,  3,      4),             // Cooked karambwan
        Drop(3204,  2,      5),             // Dragon halberd
        Drop(4087,  2,      5),             // Dragon platelegs
        Drop(4585,  2,      5),             // Dragon plateskirt
        Drop(5295,  5,      10),            // Torstol seed
        Drop(9193,  150,    300),           // Onyx bolt tips
        Drop(12695, 1,      5),             // Super combat potion(4)
        Drop(21880, 500,    1000),          // Wrath rune
        Drop(30530, 6,      6),             // Chasm teleport scroll x6
        Drop(30531, 1,      1),             // Barrel of demonic tallow
        Drop(30532, 3,      6),             // Bloodfury shard
        Drop(30533, 10,     20),            // Demonite Bar
        Drop(30534, 20,     20)             // Demonite Ore x20
    )

    /** Unique drops (the good stuff) */
    val UNIQUES = listOf(
        UniqueDrop(30540, 1, 1, weight = 1),  // Oathplate helm
        UniqueDrop(30541, 1, 1, weight = 1),  // Oathplate chest
        UniqueDrop(30542, 1, 1, weight = 1),  // Oathplate legs
        UniqueDrop(30543, 1, 1, weight = 2),  // Soulflame horn
        UniqueDrop(30544, 1, 1, weight = 3),  // Forgotten lockbox
        UniqueDrop(30545, 12, 12, weight = 5) // Oathplate shards x12
    )

    /** Pet: Yami at 1/1000 */
    const val PET_CHANCE = 1000
    const val PET_ITEM_ID = 30599  // Yami pet item

    const val BOSS_TOKEN_ID = 30500

    /**
     * Roll drops for a player's Yama kill.
     * Applies player's drop rate bonus to rare/unique rolls.
     */
    fun rollDrops(player: gg.rsmod.game.model.entity.Player): List<Pair<Int, Int>> {
        val drops = mutableListOf<Pair<Int, Int>>()
        val dropRateBonus = player.getDropRateBonus()

        // Always drops
        ALWAYS.forEach { drop -> drops.add(drop.itemId to drop.quantity()) }

        // Regular drops
        REGULAR.forEach { drop -> drops.add(drop.itemId to drop.quantity()) }

        // Common (1/10 base)
        if (rollChance(10, dropRateBonus)) {
            COMMON.forEach { drop -> drops.add(drop.itemId to drop.quantity()) }
        }

        // Rare (1/50 base)
        if (rollChance(50, dropRateBonus)) {
            val rare = RARE.random()
            drops.add(rare.itemId to rare.quantity())
        }

        // Unique (1/25 base from unique table)
        if (rollChance(25, dropRateBonus)) {
            val pool  = UNIQUES.flatMap { unique -> List(unique.weight) { unique } }
            val pick  = pool.random()
            drops.add(pick.itemId to pick.minQty)
        }

        // Pet (1/1000 base)
        if (rollChance(PET_CHANCE, dropRateBonus)) {
            drops.add(PET_ITEM_ID to 1)
            player.world.broadcast("<col=ff0000>${player.username}</col> has received a <col=ff9900>Yami pet</col> from Yama!")
        }

        return drops
    }

    private fun rollChance(baseOdds: Int, bonusMultiplier: Double): Boolean {
        val effectiveOdds = (baseOdds / (1.0 + bonusMultiplier)).toInt().coerceAtLeast(1)
        return (1..effectiveOdds).random() == 1
    }

    data class Drop(val itemId: Int, val minQty: Int, val maxQty: Int) {
        fun quantity() = if (minQty == maxQty) minQty else (minQty..maxQty).random()
    }

    data class UniqueDrop(val itemId: Int, val minQty: Int, val maxQty: Int, val weight: Int) {
        fun quantity() = if (minQty == maxQty) minQty else (minQty..maxQty).random()
    }
}
