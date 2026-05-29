package gg.rsmod.plugins.bbd.core.player

import gg.rsmod.game.model.entity.Player
import gg.rsmod.plugins.bbd.core.gamemode.GameMode
import gg.rsmod.plugins.bbd.core.talent.TalentTree

/**
 * Black Bulls Den - Player Extension Functions
 * Clean API for accessing all custom player data
 */

// ── Game Mode ─────────────────────────────────────────────────────────────────

fun Player.getGameMode(): GameMode {
    val mode = attr[GAME_MODE_ATTR] ?: return GameMode.PVMER
    return try { GameMode.valueOf(mode) } catch (e: Exception) { GameMode.PVMER }
}

fun Player.setGameMode(mode: GameMode) {
    attr[GAME_MODE_ATTR] = mode.name
    attr[GAME_MODE_CHOSEN_ATTR] = true
}

fun Player.hasModeChosen(): Boolean = attr[GAME_MODE_CHOSEN_ATTR] ?: false

fun Player.getXpMultiplier(): Double = getGameMode().xpMultiplier

// ── Prestige ──────────────────────────────────────────────────────────────────

fun Player.getPrestigeLevel(skill: Int): Int {
    val levels = attr[PRESTIGE_LEVELS_ATTR] ?: return 0
    return try {
        levels.split(",").getOrNull(skill)?.toInt() ?: 0
    } catch (e: Exception) { 0 }
}

fun Player.setPrestigeLevel(skill: Int, level: Int) {
    val current = attr[PRESTIGE_LEVELS_ATTR] ?: "0".repeat(24).let {
        "0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0"
    }
    val parts = current.split(",").toMutableList()
    while (parts.size <= skill) parts.add("0")
    parts[skill] = level.toString()
    attr[PRESTIGE_LEVELS_ATTR] = parts.joinToString(",")
}

fun Player.getMaxPrestige(): Int = getGameMode().maxPrestige

// ── Talent Points ─────────────────────────────────────────────────────────────

fun Player.getTalentPoints(tree: TalentTree): Int = when (tree) {
    TalentTree.PVM      -> attr[TALENT_POINTS_PVM_ATTR] ?: 0
    TalentTree.SKILLING -> attr[TALENT_POINTS_SKILLING_ATTR] ?: 0
    TalentTree.UTILITY  -> attr[TALENT_POINTS_UTILITY_ATTR] ?: 0
}

fun Player.addTalentPoints(tree: TalentTree, amount: Int) {
    val current = getTalentPoints(tree)
    when (tree) {
        TalentTree.PVM      -> attr[TALENT_POINTS_PVM_ATTR]      = current + amount
        TalentTree.SKILLING -> attr[TALENT_POINTS_SKILLING_ATTR] = current + amount
        TalentTree.UTILITY  -> attr[TALENT_POINTS_UTILITY_ATTR]  = current + amount
    }
    message("<col=ff9900>[NEXUS]</col> You earned <col=ffffff>$amount</col> ${tree.displayName} talent point${if (amount != 1) "s" else ""}! Total: ${getTalentPoints(tree)}")
}

fun Player.spendTalentPoints(tree: TalentTree, amount: Int): Boolean {
    val current = getTalentPoints(tree)
    if (current < amount) return false
    when (tree) {
        TalentTree.PVM      -> attr[TALENT_POINTS_PVM_ATTR]      = current - amount
        TalentTree.SKILLING -> attr[TALENT_POINTS_SKILLING_ATTR] = current - amount
        TalentTree.UTILITY  -> attr[TALENT_POINTS_UTILITY_ATTR]  = current - amount
    }
    return true
}

fun Player.hasTalent(talentId: Int): Boolean {
    val unlocked = attr[TALENTS_UNLOCKED_ATTR] ?: return false
    return unlocked.split(",").contains(talentId.toString())
}

fun Player.unlockTalent(talentId: Int) {
    val current = attr[TALENTS_UNLOCKED_ATTR] ?: ""
    if (hasTalent(talentId)) return
    attr[TALENTS_UNLOCKED_ATTR] = if (current.isEmpty()) talentId.toString()
                                  else "$current,$talentId"
}

// ── Tokens / Currency ─────────────────────────────────────────────────────────

fun Player.getBossTokens(): Int      = attr[BOSS_TOKENS_ATTR]      ?: 0
fun Player.getPvmTokens(): Int       = attr[PVM_TOKENS_ATTR]        ?: 0
fun Player.getSlayerPoints(): Int    = attr[SLAYER_POINTS_ATTR]     ?: 0
fun Player.getSkillingTokens(): Int  = attr[SKILLING_TOKENS_ATTR]   ?: 0
fun Player.getVoteTokens(): Int      = attr[VOTE_TOKENS_ATTR]       ?: 0
fun Player.getSacPoints(): Int       = attr[SAC_POINTS_ATTR]        ?: 0
fun Player.getDonatorCredits(): Int  = attr[DONATOR_CREDITS_ATTR]   ?: 0
fun Player.getPrestigePoints(): Int  = attr[PRESTIGE_POINTS_ATTR]   ?: 0

fun Player.addBossTokens(amount: Int)      { attr[BOSS_TOKENS_ATTR]      = getBossTokens()     + amount }
fun Player.addPvmTokens(amount: Int)       { attr[PVM_TOKENS_ATTR]       = getPvmTokens()      + amount }
fun Player.addSlayerPoints(amount: Int)    { attr[SLAYER_POINTS_ATTR]    = getSlayerPoints()   + amount }
fun Player.addSkillingTokens(amount: Int)  { attr[SKILLING_TOKENS_ATTR]  = getSkillingTokens() + amount }
fun Player.addVoteTokens(amount: Int)      { attr[VOTE_TOKENS_ATTR]      = getVoteTokens()     + amount }
fun Player.addSacPoints(amount: Int)       { attr[SAC_POINTS_ATTR]       = getSacPoints()      + amount }
fun Player.addDonatorCredits(amount: Int)  { attr[DONATOR_CREDITS_ATTR]  = getDonatorCredits() + amount }

fun Player.deductBossTokens(amount: Int): Boolean {
    if (getBossTokens() < amount) return false
    attr[BOSS_TOKENS_ATTR] = getBossTokens() - amount
    return true
}
fun Player.deductSlayerPoints(amount: Int): Boolean {
    if (getSlayerPoints() < amount) return false
    attr[SLAYER_POINTS_ATTR] = getSlayerPoints() - amount
    return true
}
fun Player.deductSacPoints(amount: Int): Boolean {
    if (getSacPoints() < amount) return false
    attr[SAC_POINTS_ATTR] = getSacPoints() - amount
    return true
}

// ── Donator ───────────────────────────────────────────────────────────────────

fun Player.getDonatorRank(): Int = attr[DONATOR_RANK_ATTR] ?: 0
fun Player.getTotalDonated(): Int = attr[TOTAL_DONATED_ATTR] ?: 0

fun Player.isSapphire(): Boolean    = getDonatorRank() >= 20
fun Player.isEmerald(): Boolean     = getDonatorRank() >= 50
fun Player.isRuby(): Boolean        = getDonatorRank() >= 100
fun Player.isDiamond(): Boolean     = getDonatorRank() >= 250
fun Player.isDragonstone(): Boolean = getDonatorRank() >= 500
fun Player.isOnyx(): Boolean        = getDonatorRank() >= 1000
fun Player.isZenyte(): Boolean      = getDonatorRank() >= 2000
fun Player.isTanzanite(): Boolean   = getDonatorRank() >= 5000
fun Player.isOlympian(): Boolean    = getDonatorRank() >= 10000

fun Player.getDonatorTitle(): String = when {
    isOlympian()    -> "<col=00ffff>[Olympian]</col>"
    isTanzanite()   -> "<col=4b0082>[Tanzanite]</col>"
    isZenyte()      -> "<col=ff00ff>[Zenyte]</col>"
    isOnyx()        -> "<col=000000>[Onyx]</col>"
    isDragonstone() -> "<col=00cc44>[Dragonstone]</col>"
    isDiamond()     -> "<col=b9f2ff>[Diamond]</col>"
    isRuby()        -> "<col=cc0000>[Ruby]</col>"
    isEmerald()     -> "<col=00cc00>[Emerald]</col>"
    isSapphire()    -> "<col=0000cc>[Sapphire]</col>"
    else            -> ""
}

// ── Vote Buff ─────────────────────────────────────────────────────────────────

fun Player.isVoteBuffActive(): Boolean {
    val expiry = attr[VOTE_BUFF_EXPIRY_ATTR] ?: return false
    return System.currentTimeMillis() < expiry
}

fun Player.applyVoteBuff(durationMs: Long = 12 * 60 * 60 * 1000L) {
    attr[VOTE_BUFF_EXPIRY_ATTR] = System.currentTimeMillis() + durationMs
}

fun Player.getVoteBuffTimeRemaining(): String {
    val expiry = attr[VOTE_BUFF_EXPIRY_ATTR] ?: return "None"
    val remaining = expiry - System.currentTimeMillis()
    if (remaining <= 0) return "Expired"
    val hours   = remaining / 3_600_000
    val minutes = (remaining % 3_600_000) / 60_000
    return "${hours}h ${minutes}m"
}

// ── Drop Rate ─────────────────────────────────────────────────────────────────

fun Player.getDropRateBonus(): Double {
    var bonus = 0.0
    if (isVoteBuffActive()) bonus += 0.03 // up to +3% from voting
    if (attr[HAS_2FA_ATTR] == true) bonus += 0.015
    if (attr[HAS_PIN_ATTR] == true) bonus += 0.015
    return bonus
}

// ── Achievements ──────────────────────────────────────────────────────────────

fun Player.hasAchievement(id: Int): Boolean {
    val done = attr[ACHIEVEMENTS_DONE_ATTR] ?: return false
    return done.split(",").contains(id.toString())
}

fun Player.completeAchievement(id: Int) {
    if (hasAchievement(id)) return
    val current = attr[ACHIEVEMENTS_DONE_ATTR] ?: ""
    attr[ACHIEVEMENTS_DONE_ATTR] = if (current.isEmpty()) id.toString() else "$current,$id"
    val unclaimed = attr[ACHIEVEMENTS_CLAIM_ATTR] ?: ""
    attr[ACHIEVEMENTS_CLAIM_ATTR] = if (unclaimed.isEmpty()) id.toString() else "$unclaimed,$id"
}

fun Player.getAchievementCount(): Int {
    val done = attr[ACHIEVEMENTS_DONE_ATTR] ?: return 0
    return done.split(",").filter { it.isNotBlank() }.size
}

// ── Stats ─────────────────────────────────────────────────────────────────────

fun Player.getTotalKills(): Int  = attr[TOTAL_KILLS_ATTR]  ?: 0
fun Player.getTotalDeaths(): Int = attr[TOTAL_DEATHS_ATTR] ?: 0
fun Player.recordKill()  { attr[TOTAL_KILLS_ATTR]  = getTotalKills()  + 1 }
fun Player.recordDeath() { attr[TOTAL_DEATHS_ATTR] = getTotalDeaths() + 1 }

// ── Tempering ─────────────────────────────────────────────────────────────────

fun Player.getTemperRank(itemId: Int): Int {
    val ranks = attr[TEMPER_RANKS_ATTR] ?: return 0
    return ranks.split(",")
        .mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2 && parts[0] == itemId.toString()) parts[1].toIntOrNull() else null
        }
        .firstOrNull() ?: 0
}

fun Player.setTemperRank(itemId: Int, rank: Int) {
    val current = attr[TEMPER_RANKS_ATTR] ?: ""
    val entries = current.split(",").filter { it.isNotBlank() }.toMutableList()
    entries.removeAll { it.startsWith("$itemId:") }
    if (rank > 0) entries.add("$itemId:$rank")
    attr[TEMPER_RANKS_ATTR] = entries.joinToString(",")
}
