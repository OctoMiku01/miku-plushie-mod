# Miku Plushie Mod

Unabhängiger Fabric-Fork von [`4nyNoob/miku-plushie-mod`](https://github.com/4nyNoob/miku-plushie-mod) (`upstream`) unter `OctoMiku01/miku-plushie-mod` (`origin`, GNU GPL v3), Mod-ID `miku-plushie`. Portiert und pflegt die Vocaloid-Plushie-Mod (mit GeckoLib 5 und eigenen Features/Backports) für Minecraft 26.3 und 26.2.

## Tech-Stack & Architektur

- **Plattform:** Java 25, Gradle (Groovy DSL, `build.gradle`), non-remapping Fabric Loom `1.18-SNAPSHOT`, Fabric API (`0.165.0+26.3` / `0.161.0+26.2`).
- **Abhängigkeiten:** GeckoLib 5 (`com.geckolib:geckolib-fabric-<mc>`, Cloudsmith-Maven; `5.5.7` auf `fabric-26.3`, `5.5.5` auf `fabric-26.2`).
- **Access Widener:** `src/main/resources/miku-plushie.accesswidener`.
- **Entrypoints (`com.any.mikuplushie`):**
  - `MikuPlushie` (`main`), `MikuPlushieClient` (`client`), `datagen.MikuPlushieDataGenerator` (`fabric-datagen`, `client = true`).
- **Paketstruktur:**
  - `registry`: `ModBlocks`, `ModItems`, `ModEntities`, `ModSoundEvents`, `ModParticles`, `ModCommands`, `ModResourcePacks`, `ModVillagerTrades`.
  - `block` & `item`: `MikuPlushieBlock`, `LeekCropBlock`, `WildLeekCropBlock`, `MikuPlushieBlockItem`, `ModFoodComponents`, `PlushToolMaterial`.
  - `entity`: `AbstractPlushEntity` + 11 Charakter-Entities (`Miku`, `Teto`, `Neru`, `Rin`, `Len`, `Luka`, `Kaito`, `Meiko`, `Gumi`, `Aiko`, `Konoha`), `goals` (`EatLeekGoal`, `MikuDelayedAttackGoal`), `client.model`/`render`, `variant.PlushVariants`.
  - `worldgen`: `ModConfiguredFeatures`, `ModPlacedFeatures`, `generators.ModLeekGenerator`, `ModWorldGeneration`.
  - `datagen`: `ModAdvancements`, `ModBlockTags`, `ModItemTagProvider`, `ModEntityTagProvider`, `ModLootTableProvider`, `ModModelProvider`, `ModRecipeProvider`, `ModDataJsonProvider`, `ModWorldGenerator`.
  - `util`: `ModUtil` (inkl. strikter/defensiver Plush-ID-Prüfung).
  - `mixin` (`src/main/resources/miku-plushie.mixins.json`): `LivingEntityMixin`, `PlayerMixin`.
- **Ressourcen & Workflows:**
  - Generierte Daten unter `src/main/generated/` (Blockstates, Items, Loot-Tables, 12 Collect-them-all-Advancements, Tags, Rezepte, Worldgen).
  - Eingebaute Resource Packs unter `src/main/resources/resourcepacks/` (`en_us_dub`, `legacy_textures`).
  - CI/Release unter `.github/workflows/build.yml`, `.github/workflows/release.yml` und `.github/release-notes.md`.

## Build, Test & Ausführung

```powershell
.\gradlew.bat runDatagen  # Aktualisiert src\main\generated\
.\gradlew.bat build       # Baut Jar + Sources-Jar unter build\libs\miku-plushie-<version>.jar
.\gradlew.bat runClient   # Startet Dev-Client zum In-Game-Test
```

- **Wichtig:** `runDatagen` und `build` **immer getrennt** nacheinander ausführen – `.\gradlew.bat runDatagen build` in einem einzelnen Aufruf schlägt fehl.

## Branches, Versionierung & Release

- **Branch-Schema `fabric-<mc>`** (nicht `main`/`mc/…`):
  - `fabric-26.3`: Standard-Branch für MC 26.3 (zuletzt `2.0.7-pre.1-26.3`, Stable-Latest `v2.0.6-26.3`).
  - `fabric-26.2`: MC 26.2 (zuletzt `2.0.7-pre.1-26.2`) – aktive Spielversion des Nutzers, wird parallel gepflegt.
- **Versionierung:** Neue Änderungen bekommen eigene Versionsnummern (kein Tag-Verschieben/Re-Release).
- **Release-Workflow (`.github/workflows/release.yml`):** Wird durch Tag-Push `v*` ausgelöst, baut mit Java 25 und veröffentlicht `build/libs/miku-plushie-*[0-9].jar` mit `.github/release-notes.md`.
- **Nacharbeit bei Releases:** GitHub markiert den zuletzt abgeschlossenen Workflow-Run als `Latest`, und `release.yml` setzt kein `prerelease: true`. Nach dem Tag-Push ggf. per `gh release edit -R OctoMiku01/miku-plushie-mod` (`--prerelease` bzw. `--latest` auf das aktuelle 26.3-Stable-Release; wegen `upstream`-Remote explizit `-R` angeben) korrigieren.

## Wichtige Konventionen & Besonderheiten

- **`AGENTS.md` immer mitpflegen:** Sie ist die geräteübergreifende Erinnerung für dieses Projekt. Bei jeder Änderung an Architektur, Befehlen, Versionen, Branches, Entscheidungen oder Stolperfallen im selben Commit aktualisieren und Veraltetes ersetzen statt nur anzuhängen; keine Secrets oder privaten Daten eintragen. Gepusht wird nur nach Freigabe des Nutzers.
- **Welt-Kompatibilität zu 26.2 wahren:** Mod-ID bleibt strikt **`miku-plushie`** (kein Wechsel auf das Upstream-3.0.0-MultiLoader-Schema mit `miku_plushie`), und `leek_placed.json` behält `chance: 8`. Upstream-Fixes/Features werden nur selektiv gebackportet.
- **Handgeschriebene JSON-Provider:** Bei Minecraft-Updates die direkt erzeugten JSON-Strukturen in `ModDataJsonProvider` und `ModWorldGenerator` gegen Vanilla-Formate prüfen (z. B. 26.3-Änderungen bei `SwingAnimation`, `worldgen/feature`, Loot `type`/`condition`, Trades `given_item_modifier`).
- **Workflow-Tags & Push:** Tags auf Commits mit `.github/workflows/`-Änderungen per `git push` (nicht per `gh` ohne `workflow`-Scope) pushen. Erst lokal testen, nur nach ausdrücklicher Freigabe pushen/releasen.
