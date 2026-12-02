# HZCODE — Development Roadmap

Status legend: COMPLETED, IN PROGRESS, NEXT, PLANNED, OPTIONAL, DEFERRED.
Source of truth is git + `src/`; runtime claims need log/manual evidence, not just unit/boot checks.

## COMPLETED (do not reopen without a concrete issue)
- Mod id `hzcode`, package `com.nox.hzcode`, jar `HZCODE.jar`; HZHER read-only/untouched.
- Faction system (`Faction`, `FactionRelations`, `FactionManager`, config overrides); unit-verified matrix.
- Horde engine: controller/registry/saved data/spawner/navigation/formation/election/loot transfer.
- Entities: zombie, soldier, scavenger, terrorist, medic; TACZ loadouts; medic heal; scavenger melee/work; variants + lazy skins.
- Mercenary foundation: `Faction.MERCENARY`, mercenary soldier flag, contract + payment recruitment, mercenary skins, dmr/sniper loadouts.
- Materials foundation: `mercenary_contract`, `scrap_metal`, `weapon_part`, contract recipe, tab entries, trade rewards.
- Phase 2 unit orders: `EntityOrder`, synced/persisted order + defend anchor, server-validated `hzcode:main` `OrderPacket`, `G` `OrdersScreen`, FOLLOW/STAY/DEFEND goals, order config, LogicTests 201/201 at the time, offline build + jar smoke green, boot-checked in `Apocalypssia-4.94 codex` with no hzcode ERROR/FATAL in the checked window. Manual in-game pass pending.
- Voice/sound infrastructure: `ModSounds`, `sounds.json` scaffold, vanilla fallbacks, deterministic gender pitch, server triggers/cooldowns, `docs/VOICE-ASSETS.md`. LogicTests 205/205, build green, boot-checked as above. Owner ogg assets pending.
- Offline build/test pipeline: `build-offline.ps1`, `tools/run-tests.ps1`, reobf/BOM/SRG checks.
- Phase 3 mercenary vertical slice (2026-12-02): dedicated `hzcode:mercenary` subtype reusing `SoldierEntity`, spawn egg, config-gated biome spawns, renderer/attributes/tags/lang. Escort uses a deterministic lateral employer offset; employer defense prioritizes hostiles near the employer; DEFEND reuses the persisted anchor with mercenary-specific radii; professional TACZ engagement band is 12-56 blocks with slower strafing. Recruitment/payment and owner authorization helpers are unit-tested. LogicTests 219/219, offline production build + six-egg JAR smoke green, boot-checked in `Apocalypssia-4.94 codex` with `hzcode 2.0.1` loaded and zero hzcode ERROR/FATAL in the checked log. Manual in-game verification pending.
- Phase 4 / M4.1 materials and maintenance (2026-12-02): iron nuggets convert to scrap, scrap + iron + flint crafts weapon parts, contracts require a weapon part, anvil scrap repairs one third durability and parts fully repair damageable equipment, scavenger work can return scrap/parts, mercenary egg added to the mod tab. LogicTests 228/228, offline production build + six-egg JAR smoke green, boot-checked in `Apocalypssia-4.94 codex` with `hzcode 2.0.1` loaded and zero hzcode ERROR/FATAL in the checked log. Manual recipe/anvil/scavenger verification pending.

## IN PROGRESS
- Phase 2.1 gameplay validation checklist below; owner-assisted, non-blocking.

## NEXT
- Phase 4 / M4.2 equipment upgrades and recruitment cost balance: purposeful upgrade paths and scarcity tuning, without adding filler materials.

## PLANNED
- Phase 3 / M3.3 contract expansion and functional role diversity: marksman/heavy/recon only when each adds real behavior/equipment; recruitment cost balance.
- Phase 4 materials/economy loop: repair/maintenance, scrap/weapon-part sinks, scavenger gathering integration, recruitment balance.
- Phase 5 faction world dynamics: patrols/camps/encounters/reinforcements, performance-bounded.
- Phase 6 squad expansion on top of FOLLOW/STAY/DEFEND.
- Phase 7 immersion/content using existing manifests.
- Phase 8 continuous quality: AI/path/tick perf, sync, MP, save/load, config, tests, build stability.

## OPTIONAL
- Super Warfare branding note (no renames), creative tab polish, extra ambient events.

## DEFERRED
- Multiplayer claims until server-tested.
- HZHER coexistence re-test until HZHER.jar is intentionally present.

## Phase 2.1 — Gameplay validation checklist
In one world: soldier spawn + TACZ fire/reload; scavenger melee/skin; medic navigate/heal; mercenary contract payment + dmr/sniper combat; variants; F3+T skin reload; `G` orders; voice cues; save/reload keeps owner/order/anchor/inventory. Check `logs/latest.log`, `debug.log`, `crash-reports` for hzcode ERROR/FATAL.

## Historical Phase 2 spec (preserved)
FOLLOW/STAY/DEFEND: `EntityOrder`; state on `ITameableHorde`/`AbstractHordeMob`; NBT + client sync; `SimpleChannel` C2S packet validated server-side for entity/dimension/tamed/owner; `G` key raycast UI with active order highlighted; FOLLOW distance config, STAY hold/self-defense, DEFEND anchor/radius/return; preserve medic/TACZ/scavenger/mercenary systems; extend LogicTests; build production jar; no MP claims without testing.
