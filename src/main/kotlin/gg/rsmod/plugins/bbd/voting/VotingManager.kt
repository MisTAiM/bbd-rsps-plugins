package gg.rsmod.plugins.bbd.voting

import gg.rsmod.game.model.entity.Player
import gg.rsmod.plugins.bbd.core.player.*

/**
 * Black Bulls Den - Voting Manager
 * Rewards sourced from wiki.august.games/wiki/Voting
 *
 * Per site rewards:
 *   RuneLocus:   3 vote tokens, 1 AFK scroll, 2 major combat XP tokens
 *   Rune-Server: 1 vote token,  1 AFK scroll, 2 major combat XP tokens
 *   RuneList:    1 vote token,  1 AFK scroll, 2 major combat XP tokens
 *
 * Vote buff (12 hours): +5% talent progress, +100% AFK XP, +20% group XP, +1% DR/site
 */
object VotingManager {

    private const val VOTE_BUFF_DURATION_MS = 12L * 60L * 60L * 1000L // 12 hours

    private var worldBossVoteGoal    = 50
    private var currentVoteCount     = 0

    // Item IDs (use your server's actual IDs)
    private const val VOTE_TOKEN_ID        = 30500
    private const val AFK_SCROLL_ID        = 30501
    private const val MAJOR_COMBAT_XP_ID   = 30502
    private const val MAJOR_SKILLING_XP_ID = 30503

    /**
     * Called from ::claimvotes command.
     * In production this would hit an external vote API.
     * For now, grants test rewards directly.
     */
    fun claimVotes(player: Player) {
        // TODO: Hit external vote API to check unclaimed votes
        // For now: demo grant
        val sitesVoted = 3 // In production: query vote API

        if (sitesVoted == 0) {
            player.message("<col=cc0000>No unclaimed votes found.</col>")
            player.message("Vote at <col=ff9900>::vote</col> then check back after a minute.")
            return
        }

        // Grant rewards per site
        var voteTokensTotal  = 0
        var afkScrollsTotal  = 0
        var combatXpTotal    = 0

        // RuneLocus: 3 tokens, 1 scroll, 2 combat XP
        if (sitesVoted >= 1) { voteTokensTotal += 3; afkScrollsTotal += 1; combatXpTotal += 2 }
        // Rune-Server: 1 token, 1 scroll, 2 combat XP
        if (sitesVoted >= 2) { voteTokensTotal += 1; afkScrollsTotal += 1; combatXpTotal += 2 }
        // RuneList: 1 token, 1 scroll, 2 combat XP
        if (sitesVoted >= 3) { voteTokensTotal += 1; afkScrollsTotal += 1; combatXpTotal += 2 }

        // Grant item rewards
        player.inventory.add(VOTE_TOKEN_ID, voteTokensTotal)
        player.inventory.add(AFK_SCROLL_ID, afkScrollsTotal)
        player.inventory.add(MAJOR_COMBAT_XP_ID, combatXpTotal)
        player.addVoteTokens(voteTokensTotal)

        // Apply vote buff
        player.applyVoteBuff(VOTE_BUFF_DURATION_MS)

        // Update stats
        val totalVotes = (player.attr[VOTES_TOTAL_ATTR] ?: 0) + sitesVoted
        player.attr[VOTES_TOTAL_ATTR] = totalVotes

        // Update vote streak
        updateVoteStreak(player)

        // Update world boss counter
        currentVoteCount += sitesVoted
        if (currentVoteCount >= worldBossVoteGoal) {
            triggerWorldBoss(player)
        }

        player.message("<col=ff9900>=== Vote Rewards Claimed! ===</col>")
        player.message("Sites voted: <col=ffffff>$sitesVoted/3</col>")
        player.message("Received: <col=ffffff>$voteTokensTotal Vote Tokens, $afkScrollsTotal AFK Scrolls, $combatXpTotal Combat XP Tokens</col>")
        player.message("Vote buff active for: <col=ff9900>12 hours</col>")
        player.message("  +5% talent point progress")
        player.message("  +100% AFK zone XP")
        player.message("  +${sitesVoted}% drop rate")
        player.message("")
        player.message("Total votes: <col=ffffff>$totalVotes</col>  |  Streak: <col=ffffff>${player.attr[VOTE_STREAK_DAYS_ATTR] ?: 0} days</col>")
    }

    private fun updateVoteStreak(player: Player) {
        val lastClaim     = player.attr[LAST_VOTE_CLAIM_ATTR] ?: 0L
        val now           = System.currentTimeMillis()
        val oneDayMs      = 24L * 60L * 60L * 1000L
        val twoDaysMs     = 2L * oneDayMs
        val currentStreak = player.attr[VOTE_STREAK_DAYS_ATTR] ?: 0

        if (lastClaim == 0L) {
            // First vote ever
            player.attr[VOTE_STREAK_DAYS_ATTR] = 1
        } else if (now - lastClaim < twoDaysMs) {
            // Within 2 days: extend streak
            val newStreak = currentStreak + 1
            player.attr[VOTE_STREAK_DAYS_ATTR] = newStreak

            // Award streak points at milestones
            if (newStreak % 7 == 0) {
                val streakPts = when {
                    newStreak >= 21 -> 3
                    newStreak >= 14 -> 2
                    else            -> 1
                }
                val current = player.attr[VOTE_STREAK_POINTS_ATTR] ?: 0
                player.attr[VOTE_STREAK_POINTS_ATTR] = current + streakPts
                player.message("<col=ff9900>=== Vote Streak Milestone! ===</col>")
                player.message("${newStreak} day streak! You earned <col=ff9900>$streakPts vote streak point${if (streakPts != 1) "s" else ""}!</col>")
            }
        } else {
            // Missed a day — "unfreeze" but don't increment
            player.message("<col=aaaaaa>Your vote streak was frozen. Keep voting to grow it again!</col>")
        }

        player.attr[LAST_VOTE_CLAIM_ATTR] = now
    }

    private fun triggerWorldBoss(triggeringPlayer: Player) {
        currentVoteCount = 0
        triggeringPlayer.world.broadcast("<col=ff0000>=== WORLD BOSS ALERT ===</col>")
        triggeringPlayer.world.broadcast("<col=ffffff>The community's votes have summoned a World Boss!</col>")
        triggeringPlayer.world.broadcast("Teleport with <col=ff9900>::wb</col> to fight it!")
        // TODO: spawn actual world boss NPC at arena coords
    }

    fun getVotesUntilWorldBoss(): Int = (worldBossVoteGoal - currentVoteCount).coerceAtLeast(0)
}
