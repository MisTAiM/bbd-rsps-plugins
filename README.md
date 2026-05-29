# Black Bulls Den RSPS — Plugin Suite

Complete custom content plugin suite for RSMod v180.
Based on research from wiki.august.games (1,313 pages scraped).

## Block 1 — Foundation (this commit)
- PlayerAttributes.kt     — 40+ custom attributes, all persistent
- PlayerExtensions.kt     — Clean API for all player data
- GameMode.kt             — PVMER/SKILLER/MASOCHIST/SLAYER_LOCKED
- PrestigeConstants.kt    — Exact P1-P10 requirements from August wiki
- PrestigeManager.kt      — Full prestige logic with virtual levels
- PrestigeCommand.plugin  — ::prestige command
- TalentTree.kt           — PvM/Skilling/Utility trees
- TalentPointEarner.kt    — Level-up talent point formula
- XpRateHandler.plugin    — Game mode XP multipliers
- TeleportCommands.plugin — ::home ::afk ::wb ::star ::ddz
- GeneralCommands.plugin  — ::vote ::claimvotes ::yell ::staff etc.
- AdminCommands.plugin    — ::kick ::ban ::givetoken ::master etc.
- VotingManager.kt        — Full vote reward system with streaks
- BossTokenStore.plugin   — Complete shop from wiki data
- TokenDropHandler.plugin — Boss tokens on kills, scaling by tier
- HomeSpawns.plugin       — Game mode selection, login hook, portal nexus
- YamaDrops.kt            — Complete Yama drop table from wiki

## Deployment
Copy the `src/` folder into your RSMod `game/plugins/` directory.
RSMod will auto-load all .plugin.kts files on startup.
