# HZCODE — REMAINING.md (everything left to implement)

Status legend: NOT STARTED / PARTIALLY IMPLEMENTED / IMPLEMENTED-UNVERIFIED. Source: 2026-11-27 post-overnight audit + Phase 2 brief. Rules: see RULE.md.

## 1. [P0-VERIFY] In-game verification of the P0 fixes — NOT STARTED (needs a human at the keyboard or log observation)
- Join a world in `E:\Games\Minecraft\instances\Apocalypssia-4.94` with `mods\HZCODE.jar` installed.
- Confirm: skins render per gender (lazy pools), soldiers hold and FIRE TACZ guns, terrorists use smg/shotgun/pistol, mercenaries use dmr/sniper, medic navigates to injured allies and heals, scavenger holds melee and never a gun, mercenary contract recruitment works, `/locate structure hzcode:horde_camp` + worldgen OK (spawn_overrides fix).
- How: launch via `E:\Games\Minecraft\polymc.exe --launch Apocalypssia-4.94`, play, then check `logs\latest.log`/`debug.log` for FATAL/hzcode errors and `crash-reports\`.

## 2. [PHASE 2] Squad command system FOLLOW / STAY / DEFEND — IMPLEMENTED-UNVERIFIED (manual in-game pass pending; full spec in PLAN.md)
- `EntityOrder` enum + state on `ITameableHorde`/`AbstractHordeMob`, NBT persistence, client sync, default FOLLOW for old saves.
- C2S packet on a new `SimpleChannel` (`hzcode:main`); server-side validation: entity exists, type/dimension, `isTamed()` + owner UUID match — reject unauthorized.
- UI: keybind (G) -> raycast owned unit -> minimal screen, 3 buttons, active highlighted, close = no change.
- Behavior: FOLLOW (distance config, no teleport spam, resume after combat), STAY (hold position, no wander, self-defense, persists), DEFEND (anchor, radius config, attack hostiles per FactionManager, return after combat, no chase, never hit neutral/allies).
- Config: followDistance, defendRadius, defendReturnDistance. Goals: adjust `TamedFollowGoal`, add stay/defend goals; keep medic healing + soldier TACZ + scavenger melee working under orders.
- Tests: extend LogicTests (transitions, default, NBT round-trip, invalid order, owner auth, faction-aware defend targeting). Build production jar. Manual in-game test procedure. No MP claims without testing.

## 3. Voice & sound system — IMPLEMENTED-UNVERIFIED (vanilla fallbacks live; owner ogg assets pending)
- `ModSounds` DeferredRegister + `sounds.json` scaffold; until owner supplies ogg files, use vanilla SoundEvents with gender pitch (`Variant.isFemale` -> higher `getSoundPitch`).
- Triggers: ambient / hurt / death / combat / command acknowledgment; per-variant selection (male/female soldier, male/female scavenger, female medic); anti-spam cooldowns; server-side play, MP-synced by vanilla.
- Deliverable: `docs/VOICE-ASSETS.md` manifest (path, trigger, format, license) for owner-supplied voices.

## 4. Mercenary world presence & distinct behavior — IMPLEMENTED-UNVERIFIED (manual in-game pass pending)
- Done: Faction.MERCENARY, flag on SoldierEntity, contract recruitment, mercenary skins, dmr/sniper loadouts.
- Done 2026-12-02: dedicated mercenary subtype + egg + config-gated biome spawns, escort offset, employer-priority defense, mercenary DEFEND radii, professional engagement distances, recruitment/payment/owner tests, docs.
- Missing: marksman/heavy/recon role diversity, contract expansion/balance, patrol behavior, owner-supplied mercenary voice assets, manual in-game verification.

## 5. Materials & progression — IMPLEMENTED-UNVERIFIED (core loop implemented; manual in-game pass pending)
- Done: mercenary_contract / scrap_metal / weapon_part items, contract recipe, creative tab entries, trade reward refs.
- Done 2026-12-02: nugget->scrap and scrap->weapon-part crafting chains, contract requires weapon part, anvil repair via scrap/part, scavenger salvage returns, mercenary egg in mod tab.
- Missing: equipment upgrade paths, scarcity/recruitment-cost balance, manual recipe/anvil/scavenger verification.

## 6. Faction dynamics extras — NOT STARTED
- Patrol routes, defensive encounters, more meaningful cross-faction interactions (soldier<->mercenary cooperation in combat, scavenger neutrality states). Matrix itself is COMPLETE (unit-verified).

## 7. Creative tab organization — PARTIALLY IMPLEMENTED
- Single tab with all items + eggs; mercenary egg added 2026-12-02; polish organization/labels remains.

## 8. Branding note (Super Warfare alt name) — NOT STARTED (1 page; no renames)

## 9. Multiplayer verification — NOT STARTED (never tested; required before claiming MP support)

## 10. HZHER coexistence re-test — IMPLEMENTED-UNVERIFIED (repackage fixed the JPMS split-package crash; HZHER.jar was removed before re-testing)

## 11. Docs to write — NOT STARTED
- Overnight mission report (audit exists in chat; write `docs/OVERNIGHT-REPORT-2026-11-27.md`), fix stale `docs/FEATURES-2026-11-27.md` (mercenaries are now recruitable via contract).
