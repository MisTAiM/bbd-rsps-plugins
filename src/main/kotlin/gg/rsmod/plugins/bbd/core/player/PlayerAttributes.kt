package gg.rsmod.plugins.bbd.core.player

import gg.rsmod.game.model.attr.AttributeKey

/**
 * Black Bulls Den - Custom Player Attribute Keys
 * AttributeKey with persistenceKey = auto-saved in player JSON file
 */

// ── Game Mode ─────────────────────────────────────────────────────────────────
/** PVMER, SKILLER, MASOCHIST, SLAYER_LOCKED — stored as String */
val GAME_MODE_ATTR = AttributeKey<String>(persistenceKey = "bbd_game_mode")

/** True if player has chosen a game mode (false on first login) */
val GAME_MODE_CHOSEN_ATTR = AttributeKey<Boolean>(persistenceKey = "bbd_mode_chosen")

// ── Prestige ──────────────────────────────────────────────────────────────────
/** Prestige levels per skill — stored as comma-separated string "0,0,0,..." */
val PRESTIGE_LEVELS_ATTR = AttributeKey<String>(persistenceKey = "bbd_prestige_levels")

// ── Talent Points ─────────────────────────────────────────────────────────────
val TALENT_POINTS_PVM_ATTR      = AttributeKey<Int>(persistenceKey = "bbd_talent_pvm")
val TALENT_POINTS_SKILLING_ATTR = AttributeKey<Int>(persistenceKey = "bbd_talent_skill")
val TALENT_POINTS_UTILITY_ATTR  = AttributeKey<Int>(persistenceKey = "bbd_talent_util")

/** Unlocked talent IDs — stored as comma-separated string */
val TALENTS_UNLOCKED_ATTR = AttributeKey<String>(persistenceKey = "bbd_talents_unlocked")

// ── Token Currencies ──────────────────────────────────────────────────────────
val BOSS_TOKENS_ATTR          = AttributeKey<Int>(persistenceKey = "bbd_boss_tokens")
val PVM_TOKENS_ATTR           = AttributeKey<Int>(persistenceKey = "bbd_pvm_tokens")
val SLAYER_POINTS_ATTR        = AttributeKey<Int>(persistenceKey = "bbd_slayer_points")
val SKILLING_TOKENS_ATTR      = AttributeKey<Int>(persistenceKey = "bbd_skilling_tokens")
val VOTE_TOKENS_ATTR          = AttributeKey<Int>(persistenceKey = "bbd_vote_tokens")
val VOTE_STREAK_POINTS_ATTR   = AttributeKey<Int>(persistenceKey = "bbd_vote_streak_pts")
val PRESTIGE_POINTS_ATTR      = AttributeKey<Int>(persistenceKey = "bbd_prestige_points")
val SAC_POINTS_ATTR           = AttributeKey<Int>(persistenceKey = "bbd_sac_points")
val DONATOR_CREDITS_ATTR      = AttributeKey<Int>(persistenceKey = "bbd_donor_credits")

// ── Donator ───────────────────────────────────────────────────────────────────
/** Total donated amount in dollars */
val DONATOR_RANK_ATTR         = AttributeKey<Int>(persistenceKey = "bbd_donor_rank")
val TOTAL_DONATED_ATTR        = AttributeKey<Int>(persistenceKey = "bbd_total_donated")

// ── Voting ────────────────────────────────────────────────────────────────────
val VOTE_STREAK_DAYS_ATTR     = AttributeKey<Int>(persistenceKey = "bbd_vote_streak")
val VOTE_BUFF_EXPIRY_ATTR     = AttributeKey<Long>(persistenceKey = "bbd_vote_buff_exp")
val LAST_VOTE_CLAIM_ATTR      = AttributeKey<Long>(persistenceKey = "bbd_last_vote_claim")
val VOTES_TOTAL_ATTR          = AttributeKey<Int>(persistenceKey = "bbd_total_votes")

// ── Drop Rate ─────────────────────────────────────────────────────────────────
val HAS_2FA_ATTR              = AttributeKey<Boolean>(persistenceKey = "bbd_has_2fa")
val HAS_PIN_ATTR              = AttributeKey<Boolean>(persistenceKey = "bbd_has_pin")

// ── Item Sacrifice Perks ──────────────────────────────────────────────────────
/** Perk levels stored as "perkId:level,perkId:level,..." */
val SAC_PERKS_ATTR            = AttributeKey<String>(persistenceKey = "bbd_sac_perks")

// ── Tempering ─────────────────────────────────────────────────────────────────
/** Map of itemId:temperRank stored as "itemId:rank,..." */
val TEMPER_RANKS_ATTR         = AttributeKey<String>(persistenceKey = "bbd_temper_ranks")

// ── Achievements ─────────────────────────────────────────────────────────────
/** Completed achievement IDs as comma-separated string */
val ACHIEVEMENTS_DONE_ATTR    = AttributeKey<String>(persistenceKey = "bbd_achievements")
/** Unclaimed achievement IDs as comma-separated string */
val ACHIEVEMENTS_CLAIM_ATTR   = AttributeKey<String>(persistenceKey = "bbd_ach_unclaimed")

// ── Stats / Tracking ─────────────────────────────────────────────────────────
val TOTAL_KILLS_ATTR          = AttributeKey<Int>(persistenceKey = "bbd_total_kills")
val TOTAL_DEATHS_ATTR         = AttributeKey<Int>(persistenceKey = "bbd_total_deaths")
val STARTER_CLAIMED_ATTR      = AttributeKey<Boolean>(persistenceKey = "bbd_starter_claimed")
val REFER_CODE_USED_ATTR      = AttributeKey<Boolean>(persistenceKey = "bbd_refer_used")

// ── Session (not persisted) ───────────────────────────────────────────────────
val SESSION_KILLS_ATTR        = AttributeKey<Int>()
val SLAYER_TASK_KILLS_ATTR    = AttributeKey<Int>()
val DROP_RATE_OVERRIDE_ATTR   = AttributeKey<Double>()
