## Miku Plushies 2.0.7-pre.1 for Minecraft 26.3 (Fabric)

> **Pre-release:** For testing before 2.0.7. Back up your world before updating.

Independent fork of [4nyNoob/miku-plushie-mod](https://github.com/4nyNoob/miku-plushie-mod) for Minecraft 26.3, developed separately from the original project. Please report problems with this fork [here](https://github.com/OctoMiku01/miku-plushie-mod/issues), not in the original project.

### Requirements
- Minecraft 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API 0.165.0+26.3 or newer
- GeckoLib 5.5.7 or newer (Fabric)
- Java 25

### Changes
- Fixed `EatLeekGoal` when `mob_griefing` is `false`: Miku now heals (+4 HP) and stops eating instead of looping endlessly while leaving the crop intact (upstream `9e71392a`)
- Added `minecraft:crops` and `minecraft:maintains_farmland` block tags for `miku-plushie:leek_crop` (upstream `6d4f4c12`)
- Added 12 collect-them-all advancements (`craft_*`, `collect_miku`, `collect_teto`, `collect_every_plush`) with translations in `en_us`, `pt_br`, `zh_cn` and `de_de`, adapted to the Minecraft 26.3 advancement API (upstream `fafd2903`, `dbea95a5`, `d23b5f1d`, PR #29)
- Hardened plush entity matching in `ModUtil` using `split("_plush")[0]` and `.equals(...)` instead of substring matching (upstream `59ed898a`)
- Mod ID remains **`miku-plushie`** (safe for existing worlds; no switch to upstream 3.0.0's `miku_plushie` mod ID). Leek worldgen rarity (`chance: 8`) is unchanged.

### Previous changes (2.0.6)
- Fixed hurt plushies leaning backwards: plushies below full health now bend forward again, as intended (the direction was flipped by the GeckoLib 5 port)

### Previous changes (2.0.5)
- Ported to Minecraft 26.3 (same features as 2.0.5 for 26.2)
- This fork is now developed independently of the original project: the mod links this repository as homepage, sources and issue tracker, so please report problems with this fork [here](https://github.com/OctoMiku01/miku-plushie-mod/issues). Tools that read the mod's metadata, like mod list synchronizers, find its releases this way.

### Previous changes (2.0.4)
- **New: Wander mode.** Right-clicking a tamed plushie now cycles *Follow → Sit → Wander*. In wander mode the plushie strolls around freely within 25 blocks of the spot where the mode was activated and walks back if it gets too far away. The current mode is shown above the hotbar.
- Added a German translation for the mode messages

### Previous changes (2.0.1 – 2.0.3)
- Fixed plushies looking down instead of up at the player (head, body and limb rotations were mirrored with GeckoLib 5)
- Fixed worlds failing to load/create ("Failed to load registries") because of outdated leek world generation data in 2.0.1
- Ported to Minecraft 26.2 (Mojang mappings, Fabric Loom 1.18, GeckoLib 5)
- Villager and wandering trader trades are now data driven
- Fixed missing `tempt_range` attribute crash
- Fixed plush tooltips
- Fixed plushies spinning during attack animations

> **AI disclaimer:** This port was created with the help of AI (Claude by Anthropic) and has only been tested to a limited extent, so it may contain bugs. All original assets, models, textures, sounds and the mod concept belong to 4nyNoob.
