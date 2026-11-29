# HZCODE — RULE.md (standing rules for all work in this repo)

## Scope & boundaries
1. Work **only** in `C:\Users\NOXROV\source\repos\HZCODE`. **HZHER is a separate project and is READ-ONLY** — never modify its code, repo, or jar. **ZOWAR is separate** — no cross-project requirement/architecture transfer.
2. Mod id stays `hzcode`, package `com.nox.hzcode`, jar file `HZCODE.jar`. "Super Warfare" is an alternative branding *concept only* — never a destructive rename of id/package/repo.
3. Compatibility is preserved: Minecraft 1.20.1, Forge 47.4.28, Java 17, TACZ 1.2.0 hard dependency. No new dependencies.

## Correctness & safety
4. Server-authoritative everything. Never trust client-provided ownership/state — validate on the server against the entity's actual owner data; reject unauthorized requests safely.
5. Never invent registry ids, sound paths, or texture paths. Verify against installed dependencies (TACZ 1.2.0: base gun/ammo items + NBT ids via `IGun.setGunId` / `IAmmo.setAmmoId`; verified tables in `WeaponStocker.GUNS_BY_CLASS` / `AMMO_IDS`).
6. Faction/hostility decisions go through `FactionManager` only — no scattered hardcoded checks.
7. No fake tests, no placeholder AI, no placeholder assets presented as final. Owner supplies skins/audio; code must accept them via the documented manifests (`docs/SKIN-ASSETS.md`, `docs/VOICE-ASSETS.md` when written). Do not bundle unapproved third-party assets; record sources/licenses.
8. Preserve working systems: medic healing, TACZ loadouts, scavenger melee/work, variants + lazy skin pools, mercenary recruitment, faction matrix, worldgen. Fix root causes; keep changes scoped; don't delete tests to go green.

## Build, git, security
9. Build: `powershell -File build-offline.ps1`; full suite: `tools\run-tests.ps1`; if wiped: `tools\restore-build-artifacts.ps1`. `mods.toml` BOM-free; only the SRG production jar (`build\libs\hzcode-2.0.1.jar`) goes into the instance as `mods\HZCODE.jar`.
10. Never commit build artifacts, `libs/` jars, logs, secrets, or tokens (`.gitignore` covers them). **A GitHub PAT was exposed in `C:\Users\NOXROV\Desktop\New Text Document (3).txt` (~line 25591) — revoke it; never put tokens in chat/files/commits.**
11. Git: work on `main` (or a safe feature branch), coherent commits with descriptive messages, preserve unrelated changes, push only `asser00/hzcode`. No force-push.

## Process
12. Investigate before changing; identify root cause; check shared systems and regression blast radius (TACZ, MP, persistence, sync, rendering).
13. Extend `LogicTests` for new pure logic; run the suite + build before every commit; boot-verify in the instance and check `logs\latest.log`/`debug.log` for FATAL and hzcode errors. External flakes (e.g. parcool `parcool.equipment_in`) are not ours — verify stack frames before claiming.
14. Document: `RECAP.md` per session, `docs/FEATURES-*.md` per feature, `PLAN.md`/`REMAINING.md` for what's left, asset manifests for owner-supplied content. No multiplayer/verification claims without actual testing.
15. Environment notes (Windows/PowerShell): no bash heredocs or `for` loops; `Start-Sleep -Seconds N`; for file edits write a temp `.py` via single-quoted here-string (`apply_patch` unsupported here). Launch game: `E:\Games\Minecraft\polymc.exe --launch Apocalypssia-4.94`.
