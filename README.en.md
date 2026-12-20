# Hex Casting 26.1.2 (Fabric) — fork with fixes

This is a fork of [tongspoon512/HexCasting-26.1.2-Fabric](https://github.com/tongspoon512/HexCasting-26.1.2-Fabric), an unofficial port of Hex Casting 0.11.4 to Minecraft 26.1.2. It is not affiliated with or endorsed by the port's author. All credit for the port goes to tongspoon512 and for the original mod to its authors; this fork only adds the fixes listed below.

The `fixes-26.1.2` branch is the default branch. It is rebased on the port's version `0.11.4-122013`. The `main` branch is an unmodified copy of tongspoon512's repository and may lag behind it.

## What is fixed

| Fix | Where to install |
|---|---|
| Dedicated server crash (`NoClassDefFoundError: net/minecraft/client/gui/GlyphSource`) when a player draws an invalid pattern. Reported as issue #1 in tongspoon512's repository. | Server and client |
| Hex Book is empty on a dedicated server (`Unknown entity id` in `greatwork/directrix`). **Partial fix**, see below. Reported as issue #2 in tongspoon512's repository. | Client required, server optional |
| Wall scroll cannot be placed on a wall (the hitbox was too deep and `survives()` rejected it). | Server and client |
| Dull conjure particles (pigment spray): additive blending, no depth writes and linear atlas filtering restored, as in the original 1.20 mod. | Client only |

### Details and limits

- **Hex Book on a dedicated server.** `PatchouliUtils.getRecipe` reads recipes from the singleplayer server, which does not exist on a dedicated server. The fix makes the brainsweep page fall back to a villager so that the book compiles and its categories return. I did not verify how the brainsweep pages look, nor pages with ordinary crafting recipes, on a dedicated server. Sending recipes to the client over the network would be the full solution and is not done here.
- **Particles.** The pipeline is copied from the vanilla `TRANSLUCENT_PARTICLE` one with additive blending and no depth writes. A small client mixin on `QuadParticleRenderState.render` swaps in a linear sampler for these particles only. I checked the result in the game; I did not compare it side by side with the original mod. Colours are unchanged; the Soulglimmer pigment still derives its colours from the player's UUID.

## Requirements

Minimum versions are listed in the port's README below (Fabric section). I tested with Fabric Loader 0.20.1, Fabric API 0.155.5+26.1.2, Fabric Language Kotlin 1.14.2, Cloth Config API 26.1.154, Cardinal Components API 8.0.1 and Patchouli 26.1-94 (required: the mod does not load without it). The port author's addon mod [HexSpoon](https://github.com/tongspoon512/hexspoon) was installed in my setup; without it the world failed to create with `Can't find attribute hexcasting:feeble_mind` and I did not investigate why.

Do not put two Hex Casting jars into `mods` at the same time.

## Tested

Fabric loader 0.20.1, Minecraft 26.1.2, Java 25, singleplayer and a dedicated Fabric server with about 50 other mods. NeoForge was not tested; no NeoForge changes were made.

## Building

Fabric Loom requires Java 25:

```powershell
$env:JAVA_HOME = "path\to\jdk-25"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat :Fabric:jar
```

The jar appears in `Fabric/build/libs/` (use the one without `sources` or `dev` in its name).

## Credits and licence

- Original mod: [FallingColors/HexMod](https://github.com/FallingColors/HexMod) by petrak@ (gamma-delta).
- Port: [tongspoon512](https://github.com/tongspoon512).
- Licence: MIT, copyright 2021 gamma-delta, see [LICENSE.txt](./LICENSE.txt) (kept unchanged).

Some of the changes in this fork were written with the help of an AI assistant (Claude). I reviewed them and tested them in the game.

Note: the English README below was last updated before the port's author moved the extra features (splicing table, MoreIotas, HexParse and others) into the separate HexSpoon mod, so it still lists them as part of this jar. The Chinese `README.md` is the up-to-date one.

---

_The rest of this file is the original README of the port._

# Hex Casting — Minecraft 26.1.2 / Fabric & NeoForge

[简体中文](./README.md) | **English**

A port of **Hex Casting** to **Minecraft 26.1.2 (Fabric / NeoForge)**. The original mod by petrak@ (gamma-delta) is a magic mod about drawing patterns in the air to cast spells, inspired by PSI.

This repository starts from upstream 0.11.4 and moves the 1.20.1-era implementation onto the 26.1 API stack: official names directly (no obfuscation, no remapping), Java 25, render state / submit pipeline for rendering, and payload packets for networking. `Common` holds the shared implementation; `Fabric` and `NeoForge` only keep platform wiring, mixins and resource conditions.

> **26.1.2 split notice**: every non-upstream feature (HexDebug splicing table, HexCassettes, MoreIotas, HexCreating, custom domain/life spells, scrying lens assembly, slow-release saw, Hexcessible spell GUI, HexParse and all custom config options) has been moved out into a standalone addon, **HexSpoon** ([tongspoon512/hexspoon](https://github.com/tongspoon512/hexspoon)). This jar now contains upstream HexCasting only; install HexSpoon alongside it for those features.

> **Personal port disclaimer**
>
> This is an **unofficial port** kept for personal study and archiving. It is not affiliated with FallingColors, petrak@ (gamma-delta), object-Object or YukkuriC, and does not represent their quality or opinions.
>
> - Changes here are **not submitted upstream**, and issues from this repository should not be reported to upstream trackers.
> - Refer to each upstream project's own repository and documentation as the source of truth; this repository only aims to "run on 26.1.2".
> - For personal archiving and further porting only; this is not an official release. Please attach full logs when reporting problems.
> - Upstream GitHub Actions workflows (`build_docs.yml`, `pr.yml`) were removed from this repository; this branch does not use upstream CI.

## Status

| Item | Status |
| --- | --- |
| Minecraft | 26.1.2 (`fabric.loom.disableObfuscation=true`, source names = official names = runtime names) |
| Loader | Fabric Loader ≥ 0.20.1; NeoForge ≥ 26.1.2.85 |
| Java | 25 |
| Build | `:Fabric:build`, `:Fabric:jar` and `:NeoForge:jar` all pass and produce installable jars |
| Runtime verification | Fabric: client launched into a world; casting, inline patterns, the splicing table and the cassette screen verified in game. NeoForge: client reaches the main menu with mods, resources and mixins loading cleanly (the guide book is now rendered by Patchouli, so both platforms need Patchouli ≥ 26.1-94) |
| Forge (1.20.1) | **Removed**; only Fabric and NeoForge are maintained |

`Common` is shared source merged into both `Fabric`'s and `NeoForge`'s `compileJava`, so it is not a standalone artifact. `settings.gradle` currently includes `Common`, `Fabric` and `NeoForge`.

## Features

### 1. Splicing Table (ported from HexDebug)

Adds the `hexdebug:splicing_table` block and item (code under `gay.object.hexdebug`, resource namespace `hexdebug`) **without a new mod id**; it all loads from the main jar.

- **Block entity**: 4 slots — list, clipboard, media, staff; list/clipboard accept only items holding iota data, the staff slot accepts `hexcasting:staves`.
- **List view**: 9 iotas at a time; page buttons plus scroll wheel / arrow keys / PageUp / PageDown / Home / End.
- **Selection**: click an iota to select a cell, click between cells to select an "edge"; Shift extends, Ctrl+Shift moves the selection.
- **Editing**: move left/right, delete, backspace, copy, cut, paste (`Ctrl+V` normal paste, `Ctrl+Shift+V` raw paste), duplicate entry, undo/redo — all executed server-side and pushed back.
- **Mini staff grid**: with a staff in the staff slot, a 160×160 casting grid appears on the left. Patterns drawn there are written into the current selection, and the selection moves past the pattern. The grid only draws and plays sounds; it does not cast or consume media.
- **Misc**: a clear button under the grid (clears only the client-side drawing, not list data); ESC during drawing cancels the pattern instead of closing the screen; clicking the staff slot area does not start drawing.

Implementation:

- [SplicingTableBlock.kt](Fabric/src/main/java/gay/object/hexdebug/blocks/SplicingTableBlock.kt)
- [SplicingTableBlockEntity.kt](Fabric/src/main/java/gay/object/hexdebug/blocks/splicing/SplicingTableBlockEntity.kt)
- [SplicingTableMenu.kt](Fabric/src/main/java/gay/object/hexdebug/gui/splicing/SplicingTableMenu.kt) / [SplicingTableScreen.kt](Fabric/src/main/java/gay/object/hexdebug/gui/splicing/SplicingTableScreen.kt)
- [splicing data model](Fabric/src/main/java/gay/object/hexdebug/splicing/)
- [HexDebugMessages.kt](Fabric/src/main/java/gay/object/hexdebug/networking/HexDebugMessages.kt)

Recipe (matching upstream):

```
P C P        P = polished planks (hexcasting:edified_planks)
A F A        C = charged amethyst (hexcasting:charged_amethyst)
S G S        A = amethyst shard      F = focus (hexcasting:focus)
             S = slate block        G = gold ingot
```

Recipe, loot table and recipe-unlock advancement live under `data/hexdebug/recipe/`, `data/hexdebug/loot_table/`, `data/hexdebug/advancement/`.

### 2. Guide book (Patchouli)

Patchouli now has a 26.1 release (`26.1-94`, for both Fabric and NeoForge), so the book follows upstream again: **Patchouli renders it, and the content is the upstream `thehexbook` resource set** — this branch no longer ships its own GUI.

- Dependency: `patchouli` is **required** (see `fabric.mod.json` / `neoforge.mods.toml`, ≥ `26.1-94`).
- Entry: `patchouli:guide_book` carrying `patchouli:book = hexcasting:thehexbook`; crafted shapelessly from "book + amethyst dust" (`data/hexcasting/recipe/patchi_book.json`), with the first-tick advancement reward kept as well.
- Book definition: `data/hexcasting/patchouli_books/thehexbook/book.json`; categories, entries and templates: `assets/hexcasting/patchouli_books/thehexbook/en_us/`.
- Custom page types still use upstream's Patchouli template mechanism: `hexcasting:pattern`, `manual_pattern`, `manual_pattern_nosig`, `brainsweep`, `crafting_multi`; their components/processors live in `Common/src/main/java/at/petrak/hexcasting/interop/patchouli/`.
- The pattern-completion docs are still indexed by [PatternDocs.kt](Common/src/main/java/at/petrak/hexcasting/client/gui/PatternDocs.kt) directly from the same book JSON, so args/descriptions and advancement filtering are unchanged after the switch.

Compared with the upstream 0.11.4 book: categories, templates and `book.json` are identical; entries only add this branch's new content (domains, Three Suns, extra Iota pages, …). Of the shared entries only `boolean_plane` and `fall_block` pattern pages were appended, and `numbers.json` now uses an array for `patterns` (Patchouli's `asListOrSingleton` accepts both).

### 3. Inline pattern rendering

There is no usable Inline build for 26.1, so this repository implements a minimal kernel that lets Hex Casting's pattern syntax render directly inside GUI text (chat, item tooltips, item names, etc.).

Supported forms (matching upstream Inline's pattern matcher):

```
{west aqw}          {east qqqqq}
[west aqw]          <west aqw>
{w aqw}             {north_east aqwqew}
```

- The whole matched run is folded into one pattern glyph, advancing by the pattern's real width; following text continues normally.
- Pattern color comes from the text color.
- The glyph is provided through `Font.getGlyphSource` (covering both rendering and width), so layout and wrapping do not shift.

Implementation:

- [InlinePatternFont.java](Common/src/main/java/at/petrak/hexcasting/interop/inline/InlinePatternFont.java)
- [InlineTextProcessor.java](Common/src/main/java/at/petrak/hexcasting/interop/inline/InlineTextProcessor.java)
- [InlinePatternTextRenderable.java](Common/src/main/java/at/petrak/hexcasting/interop/inline/InlinePatternTextRenderable.java)
- [MixinFontInline.java](Common/src/main/java/at/petrak/hexcasting/mixin/client/MixinFontInline.java), [MixinGuiTextRenderStateInline.java](Common/src/main/java/at/petrak/hexcasting/mixin/client/MixinGuiTextRenderStateInline.java)

### 4. Transparent casting GUI and grid spacing

- The casting GUI (`GuiSpellcasting`) clears `extractBackground` and draws only patterns and widgets, keeping the background transparent so it can overlay anything.
- A client option "Hex grid spacing" (`gridSpacing`) scales the distance between grid points from 0.5 to 2.0, **default 1.0**. Change it via ModMenu or `config/hexcasting/client.json`.

### 5. Personal media pool and procrastination (ported from HexOverpowered)

Only the "personal media bar" and "procrastination" parts were ported from [YukkuriC/HexOverpowered](https://github.com/YukkuriC/HexOverpowered); the mind stack, Factor Cut and other content were not.

**Personal media pool**

- The player gains 3 synced attributes: `hexdebug:personal_media`, `hexdebug:personal_media_max`, `hexdebug:personal_media_regen`.
- The personal pool is consumed **first** when casting (priority `Int.MAX_VALUE`), but does not participate in "battery construction".
- Every `personalMediaRegenInterval` ticks it regenerates `personalMediaRegenStep`; defaults are 20 ticks / 1 amethyst shard, capped at 10 charged amethyst (1,000,000 dust).
- Enabled by default only after the "Enlightenment" advancement; that restriction can be disabled in server config.
- A pink/purple media bar (with a slow breathing alpha) is drawn above the health bar; hidden when the pool is empty or disabled.

Related config (`config/hexcasting/server.json`): `personalMediaPool`, `personalMediaMax`, `personalMediaRegenStep`, `personalMediaRegenInterval`, `personalMediaAfterEnlightened`.

**Procrastination patterns**

| Pattern | Signature / start direction | Args | Description |
| --- | --- | --- | --- |
| `hexdebug:get_personal_media` | `qqaqqea` / east | 0 | Current personal media |
| `hexdebug:get_personal_media_max` | `qqaqqqd` / east | 0 | Personal media cap |
| `hexdebug:mind_env/schedule` | `waawedaqqqqdeaqq` / south_west | 2 (code, delay ticks) | Run code after a delay; delay ≤ 0 runs immediately |
| `hexdebug:mind_env/running_code` | `wqaqwweeeeeqdeaqq` / south_west | 0 | Pending code, or Null |

- Scheduling again from the same caster cancels the old task; delayed runs use a silenced casting environment to avoid per-tick chat spam.
- Upstream's same-tick recursion guards are kept (at most 10 "no-op" calls and 100000 normal calls per tick).
- New server options: `enablesMindEnvActions` (default on), `bypassesSilencedEnvRestrictions` (default off; when on, delayed spells use the original environment and print messages normally).

Implementation:

- [HexDebugAttributes.java](Common/src/main/java/gay/object/hexdebug/media/HexDebugAttributes.java) / [PersonalManaHolder.kt](Common/src/main/java/gay/object/hexdebug/media/PersonalManaHolder.kt) / [PersonalMediaRegen.kt](Common/src/main/java/gay/object/hexdebug/media/PersonalMediaRegen.kt)
- [OpGetPersonalMedia.kt](Common/src/main/java/gay/object/hexdebug/actions/OpGetPersonalMedia.kt) / [OpScheduleCall.kt](Common/src/main/java/gay/object/hexdebug/actions/OpScheduleCall.kt) / [OpScheduledCode.kt](Common/src/main/java/gay/object/hexdebug/actions/OpScheduledCode.kt)
- [SilencedCastingEnv.kt](Common/src/main/java/gay/object/hexdebug/ext/SilencedCastingEnv.kt)
- [PersonalMediaHud.kt](Fabric/src/main/java/gay/object/hexdebug/client/PersonalMediaHud.kt) (texture `assets/hexdebug/textures/gui/media_bar.png`)
- [HexDebugActions.kt](Common/src/main/java/gay/object/hexdebug/actions/HexDebugActions.kt): action registration

> Delayed tasks live in memory only; server restarts (`SERVER_STARTING`) clear the queue and pending tasks are not kept when a player logs out.

### 6. MoreIotas (ported from FallingColors/MoreIotas)

Upstream [MoreIotas](https://github.com/FallingColors/MoreIotas) by Talia (MIT) is an iota extension library; this branch merges all of its gameplay into one jar and keeps the `moreiotas:*` namespace for save compatibility.

- **6 new iota types**: `moreiotas:string`, `moreiotas:matrix`, `moreiotas:iota_type`, `moreiotas:entity_type`, `moreiotas:item_type`, `moreiotas:stack` (item stacks, serialized with 26.1 data components).
- **45 patterns**: 17 string patterns, 12 matrix patterns (including 4 element-wise operators), 6 type/entity patterns, 4 item patterns, plus 6 operator rewrites (`moreiotas:altadd` etc.).
- **Three arithmetic sets**: `moreiotas:string` (10), `moreiotas:matrix` (12, including matrix exponentiation), `moreiotas:type` (3), with upstream ids.
- **Chat prefixes**: `moreiotas:chat_prefix_holder` component + chat event handling; after Sifter's Gambit sets a prefix, prefixed messages are only visible to "Whisper's Insight".
- **Server config**: `maxMatrixSize` (144), `maxStringLength` (1728), `setBlockStringCost` / `nameCost` (0.01 dust each), shown in Hex Casting's Cloth config UI.
- **Guide book entries**: 5 entries for strings, matrices, types, items and item iotas are merged into the built-in book.

Code lives under `Common/src/main/java/ram/talia/moreiotas/`; Fabric-side components and events under `Fabric/src/main/java/ram/talia/moreiotas/fabric/`.

### 7. HexParse text spells (`/hexParse`)

There is no usable HexParseMod for 26.1, so this branch implements its own bidirectional "text ↔ iota" conversion, making it easy to save, share and write long spells back with a command.

- **Import**: `/hexParse "<code>" [rename]` parses text into iotas and writes them into a writable container in the main hand (focus, spellbook, etc.), optionally renaming the item.
- **Export**: `/hexParse read` reads the held container and prints clickable, copyable text; `/hexParse read_signatures` prints only `<start direction, angle string>` signatures.
- **Share**: `/hexParse share` broadcasts the held spell text to the whole server.
- **Clipboard**: `/hexParse clipboard [rename]` imports clipboard text, `clipboard_angles [rename]` imports only the quoted angle string; client/server round-trips use `MsgPullClipboardS2C` / `MsgPushClipboardC2S`.
- **Syntax notes**: the top level is itself a list; `(` `)` are Introspection/Retrospection and build lists at runtime; bare numbers are `DoubleIota` **literals** and must be written as `num_<n>` patterns to be executed by `eval`; `vec_x_y_z` and `mask_` have dedicated forms; patterns can be written by name, alias or direction signature; entity, string, matrix and type iotas are supported. `read` output can be fed back into `/hexParse`, preserving nesting, pattern directions and masks.

Implementation:

- [HexParseCommand.java](Common/src/main/java/at/petrak/hexcasting/common/lib/hexparse/HexParseCommand.java): command tree, read/write targets and chat output
- [IotaCode.kt](Common/src/main/java/at/petrak/hexcasting/common/lib/hexparse/IotaCode.kt): tokenizing, parsing, reverse output, number/mask pattern angle algorithms
- [MsgPullClipboardS2C.java](Common/src/main/java/at/petrak/hexcasting/common/msgs/MsgPullClipboardS2C.java) / [MsgPushClipboardC2S.java](Common/src/main/java/at/petrak/hexcasting/common/msgs/MsgPushClipboardC2S.java): clipboard round-trips

Example spell docs: [hexparse/连锁挖掘.md](hexparse/连锁挖掘.md) covers 3×3 planes, 3×3×3 cubes, straight drilling, and "same-ore + self-reference (quine)" chain mining.

### 8. Scrying Lens Assembly (`hexcasting:lens_assembly`)

- Adds `hexcasting:lens_assembly`; right-click opens the grid-spacing screen (`GridSpacingScreen`).
- The center previews the current grid density live; the slider ranges 0.5–2.0. Closing the screen writes the result back to the client option `gridSpacing`, equivalent to ModMenu and `config/hexcasting/client.json`.
- The spacing applies to both the casting GUI and the splicing table's mini staff grid.
- Includes a custom texture, recipe (gold ingot + charged amethyst + scrying lens) and a guide book entry.

Implementation:

- [ItemScryingLensAssembly.java](Common/src/main/java/at/petrak/hexcasting/common/items/ItemScryingLensAssembly.java)
- [GridSpacingScreen.kt](Common/src/main/java/at/petrak/hexcasting/client/gui/GridSpacingScreen.kt)
- `gridSpacing()` in [HexConfig.java](Common/src/main/java/at/petrak/hexcasting/api/mod/HexConfig.java)

### 9. Adaptive wrapping in item iota tooltips

List iotas in tooltips (focus, spellbook, thought knot, abacus, etc.) no longer squeeze into one long line:

- Each iota's rendered pixel width (including commas) is measured with `font.width`; a new line starts only when the budget is exceeded, and pattern iotas count with their real glyph width.
- The budget is the GUI-scaled width minus 32 pixels, minus the first-line `Contains:` prefix; continuation lines are indented by four spaces.
- Narrowing the window or increasing GUI scale re-flows on the next hover. Single-line `display()` (inside the spellbook GUI, etc.) is unchanged.

Implementation: `displayLines` in [IotaType.java](Common/src/main/java/at/petrak/hexcasting/api/casting/iota/IotaType.java), [ListIota.java](Common/src/main/java/at/petrak/hexcasting/api/casting/iota/ListIota.java), [IotaHolderItem.java](Common/src/main/java/at/petrak/hexcasting/api/item/IotaHolderItem.java).

### 10. Keyboard casting, pattern completion and aliases (ported from Hexcessible)

Following the pure-client accessibility layer of [tizu69/Hexcessible](https://github.com/tizu69/Hexcessible), the casting GUI gains a keyboard workflow that does not change mouse drawing:

- **Idle hover hint**: hovering a drawn pattern for 0.5s shows `<start direction, angle string>` and the pattern's localized name; Number Reflection and Bookkeeper's Strategy show computed values (e.g. "Number Reflection: 4.00", "Bookkeeper's Strategy: -v--v").
- **Right-click pattern list**: while idle, right-clicking the drawing area opens a scrollable list of every registered pattern; type to search, `↑/↓` to select, `Enter`/`Tab` to cast. Only unlocked patterns are listed, with a count of locked ones.
- **Keyboard drawing**: while idle, `q/w/e/a/d` start entering relative angles; `Backspace`/`s` undo; `Enter`/`Tab`/space cast; `H/J/K/L` and arrow keys move the point; `R`/`Shift+R` or the scroll wheel rotates. While drawing, a gray ghost pattern and blue actual point are shown, each extendable direction is labeled with its next key, and red text appears when space runs out.
- **Live preview while drawing**: while dragging, the GUI shows what would be drawn if released now — the current angle string and pattern name (with computed values for Number Reflection / Bookkeeper's Strategy); the preview rolls back when undoing.
- **Fuzzy completion** (`Ctrl+Space`): fuzzy match by name, alias and action id; `↑/↓` or scroll wheel to select, `Enter`/`Tab` to enter keyboard drawing, `Esc` to exit; an empty query auto-dismisses when the mouse leaves a 1.75-block radius.
- **JustEnoughCharacters compatibility**: with JEC installed, completion and the right-click list support pinyin search for Chinese pattern names (e.g. `shuzi`, `zhisi` match "数字之精思"); the shim reflectively calls JEC's `HexcessibleHooks.mergeScore` and falls back to the original fuzzy matcher when JEC is absent.
- **Guide book docs**: the completion list shows the selected pattern's input/output and guide book text, `←/→` cycles through multiple docs for the same pattern; locked patterns are filtered out and replaced by "N more patterns are locked".
- **Aliases** (`Ctrl+E`): rename a hovered pattern or a completion entry; `Enter`/`Tab` saves, empty clears, `Esc` cancels. Aliases are stored in `config/hexcasting_aliases.json` and used immediately by hover hints and fuzzy search.
- **Client options**: `config/hexcasting/client.json` gains "pattern completion count" (`patternAutocompleteCount`, default 5, range 3–20) and "show guide book docs in completion" (`showPatternDocsInAutocomplete`, default on), also editable in ModMenu.

Implementation: [GuiSpellcasting.kt](Common/src/main/java/at/petrak/hexcasting/client/gui/GuiSpellcasting.kt) (state machine and drawing), [PatternKeyboard.kt](Common/src/main/java/at/petrak/hexcasting/client/gui/PatternKeyboard.kt) (keys/signatures/fuzzy search), [PatternDocs.kt](Common/src/main/java/at/petrak/hexcasting/client/gui/PatternDocs.kt) (guide docs and unlock filtering), [PatternAliases.kt](Common/src/main/java/at/petrak/hexcasting/client/gui/PatternAliases.kt) (alias persistence).

Text input uses 26.1's `charTyped` and `preeditUpdated`: IMEs can type Chinese directly, the hint box shows "Composing: …" while composing, and non-US keyboard layouts deliver actual characters. Pinyin search requires JustEnoughCharacters.

### 11. Cassettes and delayed casting (ported from hexcassettes)

A port of [miyucomics/hexcassettes](https://github.com/miyucomics/hexcassettes) that delays a spell to a later tick:

- **Cassette item**: `hexcassettes:cassette`, edible; eating one grants slots equal to `ServerConfig.maxCassettes` (default 6). Death clears the queues but keeps the slots. Recipe: any music disc + 4 charged amethyst.
- **Eight patterns**: Enqueue (delay plus optional label), Dequeue, Disqueue, Threading Reflection (slot count), Operating Reflection (busy labels), Program Distillation (inspect), Oracle Purification (remaining delay), State Reflection (current label). Enqueueing without a free cassette causes a "parallel processing" mishap and wipes every cassette.
- **State and sync**: slots and queues are persisted through a Cardinal Components player component; the server decrements delays every tick and pushes a sync whenever busy slots change, with a full sync request on login.
- **Cassette screen**: press `G` (`key.hexcassettes.ponder_cassette`) to open a 32×16 slot overview showing each busy cassette's label; left-clicking a busy cassette removes it with an eject sound, while empty slots only play the failure click.
- **Advancements and guide book**: two new entries ("Async Casting" and "Daemons") plus the `tape_worm`, `full_arsenal` and `quinio` advancements.
- **Related fix**: 26.1 removed the `minecraft:music_discs` tag, so the vanilla "artifact" (`hexcasting:artifact`) recipe had been reduced to creeper-drop discs only. It now shares `hexcassettes:music_discs` with the cassette recipe (all 21 vanilla discs).

Implementation: [CassetteState.kt](Fabric/src/main/java/miyucomics/hexcassettes/data/CassetteState.kt), [CassetteCastEnv.kt](Fabric/src/main/java/miyucomics/hexcassettes/CassetteCastEnv.kt), [HexCassetteActions.kt](Fabric/src/main/java/miyucomics/hexcassettes/actions/HexCassetteActions.kt), [CassetteScreen.kt](Fabric/src/main/java/miyucomics/hexcassettes/client/CassetteScreen.kt), [HexCardinalComponents.java](Fabric/src/main/java/at/petrak/hexcasting/fabric/cc/HexCardinalComponents.java).

### 12. HexCreating (Create soft-dependency content)

A port of [yggdyy/hexcreating](https://github.com/yggdyy/hexcreating): the board, amethyst lamp, liquid media/soul, circle inputer/outputer and amplifier, iota network blocks, analytical engine, train gate blocks, plus 10 new patterns and 4 Ponder scenes.

- **Soft dependency**: Fabric's `fabric.mod.json` declares `recommends.create`, while NeoForge's `neoforge.mods.toml` declares `create` as optional. When Create is absent nothing is registered and no Create class is loaded; recipes and guide book entries carry `fabric:all_mods_loaded` / `neoforge:mod_loaded` conditions and disappear automatically.
- **Both platforms**: Fabric talks to Create-Fly (`com.zurrtum.create`), NeoForge talks to Create 6 (`com.simibubi.create`). Models, textures, language files and guide book resources are shared through `Common`; differences are limited to fluid capabilities, display-source registration and Ponder wiring.
- **Fluid units**: NeoForge Create uses mB (1000 mB = 1 bucket); Fabric Create-Fly uses droplets (81000 droplets = 1 bucket, 81 droplets = 1 mB). Fabric recipe amounts are therefore multiplied by 81, and the domain core tank converts between droplets and mB so that "1 amethyst dust = 81 mB = 6561 droplets" holds on both sides.
- **Media cube assembly**: `hexcreating:media_cube`'s `create:sequenced_assembly` now runs **100 loops** on both platforms.
- **Create integration**: blocks register stress values (circle amplifier 4.0 SU, iota network terminals 1.0 SU, analytical engine kinetic interface 8.0 SU), and four display sources (Impetus media, board pattern, board iota, slate pattern) work with Create's display boards.
- **Ponder**: four "thought key" scenes (Hexcasting intro, iota basics, vectors, stack) registered only when Create is installed.
- **Circle inputer/outputer recipes** (added in this pass):

  ```
  B T B        B = create:brass_sheet
  S A S        T = create:electron_tube
  B D B        S = hexcasting:slate
               A = hexcasting:charged_amethyst
               D = hexcasting:amethyst_dust
               -> Circle Inputer
  ```

  ```
  B Q B        B = create:brass_sheet
  S A S        Q = create:polished_rose_quartz
  B T B        S = hexcasting:slate
               A = hexcasting:charged_amethyst
               T = create:electron_tube
               -> Circle Outputer
  ```

- **Train gate**: currently only the blocks, structure and gate-position setup; train teleport logic is intentionally not implemented yet.
- **Textures**: missing models, blockstates and textures for the circle inputer/outputer, media/soul fluids and related assets were created from scratch; existing textures were not repainted.

Implementation: [HexCreatingCompat.java](Fabric/src/main/java/pub/pigeon/yggdyy/hexcreating/HexCreatingCompat.java), [HexCreatingRegistration.java](Fabric/src/main/java/pub/pigeon/yggdyy/hexcreating/HexCreatingRegistration.java), [HexCreatingPonder.java](Fabric/src/main/java/pub/pigeon/yggdyy/hexcreating/client/HexCreatingPonder.java), [HexCreatingActions.kt](Fabric/src/main/java/pub/pigeon/yggdyy/hexcreating/cast/HexCreatingActions.kt), [HexCreatingDisplaySources.java](Fabric/src/main/java/pub/pigeon/yggdyy/hexcreating/create/HexCreatingDisplaySources.java).

### 13. NeoForge platform port

`NeoForge/` sits next to `Fabric/` and reuses `Common`'s API, casting VM, blocks/items/entities, client logic and resources, adding only platform wiring:

- **Entry and registration**: [NeoForgeHexInitializer.kt](NeoForge/src/main/java/at/petrak/hexcasting/neoforge/NeoForgeHexInitializer.kt) registers items, blocks, block entities, actions, iota types, fluids, creative tabs and capabilities; the client entry is [NeoForgeClientSetup.kt](NeoForge/src/main/java/at/petrak/hexcasting/neoforge/client/NeoForgeClientSetup.kt).
- **Kotlin runtime**: uses an **external** Kotlin for Forge (≥ 6.5.0) with no jar-in-jar; `neoforge.mods.toml` makes it a required dependency and the jar ships no `kotlin/` classes.
- **Create integration**: targets Create 6 / Create Adapted (`com.simibubi.create`) as an optional dependency; Ponder, Flywheel and Catnip are provided by Create's own jarjar, and are on the compile classpath from `libs/create-adapted-deps/`.
- **Mixin configs**: `hexplat.mixins.json` (shared from Common), `hexcreating.mixins.json` (Create spout/soul) and `hexcasting.neoforge.mixins.json` (Altiora wing layer, conjure particle render order). The last one must not be named `neoforge.mixins.json`, which collides with NeoForge's built-in config and fails at bootstrap with a `ModLoadingException`.
- **26.1 capabilities and events**: fluid blocks expose `ResourceHandler<FluidResource>` through `Capabilities.Fluid.BLOCK`; item model properties, item/block tints, mouse scrolling and particles use NeoForge public events instead of copied Fabric client mixins.
- **Data conditions**: `data/hexcreating` is converted from the Fabric resources, switching conditions to `neoforge:conditions` / `neoforge:mod_loaded` and adapting recipes to Create 6's schema (`ingredients` / `results`, fluid `amount` in mB).

## Installation

### Fabric

1. Install Fabric Loader ≥ 0.20.1 (for 26.1.2).
2. Put the build artifact into the instance's `mods/`:

   ```
   hexcasting-fabric-26.1.2-0.11.4.jar
   ```

3. Also install these hard dependencies (missing ones cause hard dependency errors):

   | Mod | Minimum | Notes |
   | --- | --- | --- |
   | Fabric API | ≥ 0.155.3+26.1.2 | Since 26.1 the mod id is `fabric-api`; the old `fabric` alias is gone |
   | Fabric Language Kotlin | ≥ 1.14.2+kotlin.2.4.21 | Required at runtime |
   | Cardinal Components API | ≥ 8.0.1 | Needs base / entity / item / block submodules |
   | Cloth Config | ≥ 26.1.154 | Config UI |

   Optional: ModMenu (for the config entry point); Create-Fly (≥ 6.0.9-4 — installing it enables all HexCreating content such as the board, circle blocks and Ponder scenes; without it everything stays hidden).

### NeoForge

1. Install NeoForge ≥ 26.1.2.85 (for Minecraft 26.1.2).
2. Put the build artifact into the instance's `mods/`:

   ```
   hexcasting-neoforge-26.1.2-0.11.4.jar
   ```

3. Also install:

   | Mod | Minimum | Notes |
   | --- | --- | --- |
   | Kotlin for Forge | ≥ 6.5.0 | **Required**; this jar does not bundle the Kotlin runtime |
   | Cloth Config | ≥ 26.1.154 | Config UI |

   Optional: Create Adapted (the 26.1.2 port — enables all HexCreating content; Ponder / Flywheel / Catnip come from Create's own jarjar).

> Inline, Trinkets, Paucal and other dependencies are vendored as stubs in source form — **do not** install real mods with those names, or you will get duplicate-class conflicts. **Patchouli is no longer vendored**: it is a required dependency, so install the real Patchouli (≥ 26.1-94, matching your loader) or this mod will not load. The splicing table is merged into this jar and does not need HexDebug.

## Building

Requires JDK 25 (`release = 25`, `jvmTarget = 25` in `build.gradle`).

```bash
./gradlew :Fabric:build      # Fabric full build, including sources / javadoc jars
./gradlew :Fabric:jar        # Fabric installable jar
./gradlew :NeoForge:jar      # NeoForge installable jar
./gradlew :Fabric:clean      # clean Fabric build outputs
```

Outputs:

```
Fabric/build/libs/hexcasting-fabric-26.1.2-0.11.4.jar
Fabric/build/libs/hexcasting-fabric-26.1.2-0.11.4-sources.jar
Fabric/build/libs/hexcasting-fabric-26.1.2-0.11.4-javadoc.jar
NeoForge/build/libs/hexcasting-neoforge-26.1.2-0.11.4.jar
```

NeoForge compiles offline against a local patched jar by default; override paths such as `-PneoForgeLocalPatchedJar=...` (see `gradle.properties`). Create integration reads the Create Adapted jar from the instance `mods/` folder unless `-PcreateNeoForgeJar=...` is given; Kotlin for Forge can likewise be overridden with `-PkotlinForForgeJar=...`.

Development runs (need a graphical environment):

```bash
./gradlew :Fabric:runClient
./gradlew :Fabric:runServer
./gradlew :Fabric:runDatagen   # writes to Fabric/src/generated/resources
```

## Project layout

```
Common/    Platform-neutral code: API, casting VM, blocks/items/entities, datagen, mixins, client GUI
           └─ gay/object/hexdebug/  HexDebug port: media (personal media), actions (patterns), ext (silenced env)
Fabric/    Platform implementation: entrypoint, networking, CCA components, events, interop, datagen wiring
           └─ gay/object/hexdebug/  Splicing table (block, menu, GUI, networking, data model) and HUD
           └─ pub/pigeon/yggdyy/hexcreating/  Create-Fly integration (com.zurrtum.create)
NeoForge/  Platform implementation: entrypoint, registries, networking, capabilities, events, platform mixins
           └─ at/petrak/hexcasting/neoforge/  entrypoint, client setup, mixins, xplat, storage
           └─ pub/pigeon/yggdyy/hexcreating/  Create 6 integration (com.simibubi.create)
           └─ ram/talia/moreiotas/neoforge/, miyucomics/hexcassettes/, gay/object/hexdebug/  addon platform sides
Forge/     Old 1.20.1 platform, removed; only Fabric and NeoForge are maintained
doc/       Original docs source
hexparse/  HexParse text spell docs and the project architecture table
```

## 26.1 porting notes

The main gaps that were bridged, for future maintenance:

- **Networking**: `registerGlobalReceiver(Identifier, …)` was removed; all messages go through `CustomPacketPayload` + `PayloadTypeRegistry.serverboundPlay()/clientboundPlay()`, registered by `FabricPacketHandler`.
- **Data pack folders**: since 26.1 the folders are singular (`recipe/`, `loot_table/`, `advancement/`); old plural folders are not loaded.
- **Attributes**: all queries/injections use `Holder<Attribute>`; `HexAttributes.holder(...)` bridges a raw `Attribute` back into the registry.
- **Equipment**: `Item.Properties.equipmentSlot(...)` and the old `ArmorMaterial` system were removed; use `equippable(EquipmentSlot)` and `net.minecraft.world.item.equipment.*`.
- **Loot**: `LootTableReference` → `NestedLootTable.lootTableReference`; `LootTable.functions` is a `List`; server resource reload uses `ReloadableServerResources.fullRegistries()`.
- **Rendering**: `BakedModel`, `BlockRenderDispatcher`, `ItemColor`, `ItemProperties`, `LightTexture`, `PlayerRenderer` etc. were removed or renamed; use the render state + `SubmitNodeCollector` pipeline (`AvatarRenderer`, `AltioraLayer` etc. were rewritten). GUI elements must submit 4-vertex triangles with normalized winding, or the fixed QUADS index buffer and back-face culling will swallow them.
- **GUI**: `Screen` moved from `render` to `extractRenderState(GuiGraphicsExtractor, …)`; `GuiGraphicsExtractor` provides `fill`, `text`, `centeredText`, `blit`, `item`, `pose()`.
- **Input**: mouse callbacks use `MouseButtonEvent` / `KeyEvent`, and `GuiSpellcasting` can be embedded in other screens (the splicing table's mini grid reuses this).
- **CCA v8**: item-component attachment was removed; item attachments are built directly as adapters; `CardinalComponent` reads/writes via `ValueInput` / `ValueOutput`.
- **Datagen**: recipe/loot builders are codec-based, `RecipeBuilder` no longer has `getResult()`, and `RecipeProvider.buildRecipes()` visibility changed.
- **NeoForge fluids**: the 26.1 capability type is `ResourceHandler<FluidResource>` (`Capabilities.Fluid.BLOCK`); Create pipes read/write the domain core through transactional `insert` / `extract`.
- **NeoForge client**: item model properties use `RegisterRangeSelectItemModelPropertyEvent` / `RegisterConditionalItemModelPropertyEvent`, item/block tints use `RegisterColorHandlersEvent.ItemTintSources` / `BlockTintSources`, and particles plus mouse scrolling have public events; only the Altiora wing layer and particle render order still need mixins.
- **NeoForge data conditions**: 26.1 only loads singular data folders, and conditions use `neoforge:conditions` (flat recipes, `neoforge:value` wrappers for loot tables).

## Known limitations

- **Splicing table**: ported only to P2 — list editing and the mini staff grid work, but **you cannot cast directly at the table** (P3 is not implemented), so the media slot currently does nothing and consumes no media. Enlightened splicing table, debug wand, Focus Holder and the debugger (DAP) are not ported.
- **Procrastination**: delayed tasks are in-memory only and are cleared on server restart/reset; pending tasks are not kept while a player is offline.
- **Guide book**: rendered by Patchouli; read progress, advancement locks, recipe pages and `spotlight` pages follow Patchouli's behaviour. If a recipe is missing in the 26.1 port (e.g. `amethyst_dust_packing`), that page shows text without a grid.
- **Patchouli**: released for 26.1 (`26.1-94`) and required; the Patchouli API stubs are no longer vendored.
- **Inline**: only pattern inlining is implemented; other Inline features (item/entity/avatar matching, size modifiers, overlay rendering) are missing, and world-space text (signs, name tags, etc.) shows placeholders.
- **Trinkets**: not ported; `dev/emi/trinkets` are stubs and the trinket renderer is an empty implementation (functionality works, visuals do not show).
- **Pehkui**: Fabric uses [Pehkui Rebuilt](https://github.com/wuhenqiubai/Pehkui-Rebuilt) (mod id is still `pehkui`, supports 26.1.2); scaling patterns are enabled automatically when it is installed and are not registered otherwise.
- **EMI / JEI**: compile-time integration and plugin entry points are kept; EMI code is based on vendored stubs, and NeoForge only wires the JEI common API.
- **Rendering fidelity**: after the 26.1 render pipeline rewrite, some effects (brush, light, trinket/elytra overlays, etc.) are approximations and may differ visually from the original.
- **MoreIotas**: Common gameplay plus the Fabric / NeoForge platform sides were ported; upstream's Forge side, Paucal/Inline/Fiber soft dependencies, JBLAS and Mixin/AW were not. `moreiotas:stack` now uses 26.1 data component serialization, and book-and-quill/written-book page iota holders are restored as `CCItemIotaHolder.Static`.
- **Verification**: Fabric builds and basic in-game flows pass; NeoForge reaches the main menu with mods, resources and mixins loading cleanly, while in-world regression and dedicated-server testing are still pending. Attach logs for startup issues.

## Documentation

- Original online manual: https://hexcasting.hexxy.media/
- HexDebug online manual: https://hexdebug.hexxy.media/
- HexParse spell examples: [hexparse/连锁挖掘.md](hexparse/连锁挖掘.md)
- Project architecture and source map: [hexparse/项目架构表.md](hexparse/项目架构表.md)
- Changelog: see [CHANGELOG.md](./CHANGELOG.md)
- Contributing: see [CONTRIBUTING.md](./CONTRIBUTING.md)

## Credits and license

- Original project: [FallingColors/HexMod](https://github.com/FallingColors/HexMod) by petrak@ (gamma-delta)
- Splicing table source: [object-Object/HexDebug](https://github.com/object-Object/HexDebug)
- Personal media pool and procrastination source: [YukkuriC/HexOverpowered](https://github.com/YukkuriC/HexOverpowered) (MIT)
- String/matrix/type/item iotas and related patterns: [FallingColors/MoreIotas](https://github.com/FallingColors/MoreIotas) by Talia (MIT)
- This port follows the original project's license: [MIT](./LICENSE.txt)
