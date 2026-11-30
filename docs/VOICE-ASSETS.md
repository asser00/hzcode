# HZCODE Voice Asset Manifest

Owner-supplied audio goes under `src/main/resources/assets/hzcode/sounds/voice/`. Until files are
present, the mod plays vanilla fallback cues server-side with gender-based pitch and cooldowns.

| Sound event | Trigger | Suggested file | Format | License |
|---|---|---|---|---|
| `hzcode:unit_ambient` | random idle line | `voice/unit_ambient.ogg` | ogg vorbis | owner to specify |
| `hzcode:unit_hurt` | `LivingHurtEvent` on horde unit | `voice/unit_hurt.ogg` | ogg vorbis | owner to specify |
| `hzcode:unit_death` | `LivingDeathEvent` on horde unit | `voice/unit_death.ogg` | ogg vorbis | owner to specify |
| `hzcode:unit_combat` | target acquired | `voice/unit_combat.ogg` | ogg vorbis | owner to specify |
| `hzcode:unit_command` | order accepted | `voice/unit_command.ogg` | ogg vorbis | owner to specify |

Per-variant variants should be added later as `voice/<type>_<gender>_<cue>.ogg` and mapped in
`sounds.json`; code currently selects gender pitch deterministically from the entity UUID.
