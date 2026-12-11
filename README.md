# Codex: Cartography

A minimap and world map for NeoForge 1.21.1 and up, in the Codex style. Claims from Elements: Claims are drawn right on the map, and you can claim land from it.

Client mod with an optional server side. It works on its own in single player and on any server, including servers that don't have it. Vanilla clients can join a server that has it.

## Versions

Every jar has the same features, configs and commands. Grab the one for your Minecraft version.

| Minecraft | Jar |
| --- | --- |
| 1.21.1 | `codex_cartography-<version>.jar` |
| 1.21.3 - 1.21.5 | `codex_cartography-<version>-1.21.3-5.jar` |
| 1.21.6 - 1.21.8 | `codex_cartography-<version>-1.21.6-8.jar` |
| 1.21.9 - 1.21.10 | `codex_cartography-<version>-1.21.9-10.jar` |
| 1.21.11 | `codex_cartography-<version>-1.21.11.jar` |
| 26.1.x | `codex_cartography-<version>-26.1.jar` |
| 26.2.x | `codex_cartography-<version>-26.2.jar` |
| 26.3.x | `codex_cartography-<version>-26.3.jar` |

1.21.2 isn't supported (NeoForge only had beta builds for it). Hooks into other mods only work on the versions those mods are made for.

## The one key

Everything runs from one key (default **G**, rebindable):

- **Tap** opens the world map. Every other page (Ledger, Folios, Print, Map Data, Settings) is on its left rail.
- **Hold** opens the quick menu in game. Point at a slice and let go: new mark here, Ledger, zoom in, zoom out, lens, Depth View, minimap on/off, settings.

Each quick-menu action can also get its own key in Controls (unbound by default).

## Features

### Minimap
- Three frames: Codex plate (default), square and round. Size and position are set in the layout editor (drag it anywhere).
- North up, or turning with the player. Zoom, opacity and info lines (coordinates, biome, time, light level, world border distance).
- Starts top-left, so it stays clear of side panels, boss bars and effect icons.
- Hides with F1, the debug screen and full menus.

### World map
- Drag to pan, scroll to zoom toward the cursor.
- Layers on the right rail: claims, marks, players, chunk grid, slime chunks, world border, Waystones, homes and warps.
- Right-click opens a menu for the spot: new mark here, copy coordinates, travel here (when the server allows it), claim or unclaim the chunk.
- Right-click and drag selects an area of chunks: claim them, unclaim yours, print the area, copy the corners.
- Every glyph shows its name on hover.

### Marks, the Ledger and Folios
- Marks (waypoints) with 14 emblems and a color wheel (hue ring, shade square, quick colors, your last picks, hex field).
- Shown in the world as a floating emblem with a soft glow, the name above and the distance below.
- The Ledger lists every mark as a card, with filters, sorting and a detail drawer: travel, share in chat, edit, hide, remove.
- Folios are folders for marks. Turn a whole folio on or off. A folio's color can stay on the folio or color every mark in it.
- Death points (cleared when you walk back to them), and discovered places: portals once your crosshair hits one, and structures (villages, ruined portals, temples, modded ones) once your crosshair hits one of their blocks.
- Import of waypoints Xaero's Minimap or JourneyMap saved on your computer (Folios page, Import: pick which world's waypoints).

### Map views
- Lenses: Surface, Relief (height bands with contour lines), Biome and Night (block light as a warm glow).
- Depth View: the layer around you when underground, at any height (automatic, or from the quick menu).
- The Sweep: players, hostile and passive mobs, pets, boats and minecarts, and items on the ground. Mobs show as dots, as their own heads, or as heads only while a key is held (Tab by default).
- World borders of every dimension, including a border that's moving.
- Print: save the explored map (or an area) as a PNG.

### Map Data
- Shows the map saved on your computer for the server you're on, and only that one. Rename it, see its size, delete one dimension or the whole map. Every delete asks to confirm.

## Server side (optional)

Install the same jar on the server to control what players can use and to send them more:

- Server rules: Sweep groups, Depth View, slime chunks, travel, Death points, discovered structures, mark sharing, world border, claims, markers, teammates. A player's own settings can only turn things off.
- Readable dimension names, and per-dimension overrides (for example no Sweep in an arena world).
- World borders of every dimension, Waystones the player has activated, and Elements: Nexus homes and warps (also listed in the Ledger).
- Discovered Ancient Cities and Ocean Monuments are confirmed by the server.

## Elements: Claims

With Elements: Claims on the server, claims show on the map as outlines in your colors (yours, trusted, others, server), with the name, owner and your rank on hover. Click a claim for its panel: your chunks and properties against your rank's limits, sub-areas, claim marks, Land Config.

Claiming from the map goes through Claims' own checks, so the chunk limits per rank always apply. Claim marks are shared marks for a claim's trusted players.

## Elements: Teams

With Elements: Teams on the server, your teammates show on the minimap and the world map in your team's color, with allied teams' members too if the server allows it. Teammates out of the minimap's range are pinned to its edge. The server only ever sends you your own team's and allies' positions.

## Install

1. Put the jar in your `mods` folder (client). Optional: put the same jar on the server.
2. Start the game. The map starts recording as you explore.

## Commands

| Command | Permission | Default |
| --- | --- | --- |
| `/cartography reload` | `cartography.reload` | OP 3 |
| `/cartography travel <x> <z>` (used by the map's travel action) | `cartography.travel` | OP 2 |

`cartography.bypass` (OP 2) lets staff ignore the Sweep and Depth View limits.

## Config files

All in `config/codex_cartography/`:

- `features.toml`: one switch per feature, plus the overlap guard. Needs a restart.
- `client.toml`: every look and feel option (also edited in game on the Settings page).
- `server.toml`: server rules and dimension names (server). Reloads with `/cartography reload`.
- `messages.toml`: server messages, with `&` colors (server). Reloads with `/cartography reload`.

Maps are saved in `codex_cartography/worlds/` in the game folder, one folder per server or world. Prints go to `codex_cartography/prints/`.

When another minimap or world map mod is installed, the minimap and the Codex key start off and you get a one-time message. Add `"minimap"` and `"key"` to `force_on` in `features.toml` to keep them on. On a server with the mod, the server's `force_on` decides this for every player; your own only counts elsewhere.

## Building

All jars land in `build/libs/`.

- 1.21.1: `gradlew build` (Java 21)
- 1.21.3 and up: `gradlew -p versions assemble` (the 26.x jars need JDK 25; Gradle downloads it if it's missing)

The 1.21.1 code is in `src/`. The newer versions share the code in `versions/common`, built as is for 1.21.3 - 1.21.5 (with the calls that differ between those in `versions/v3` and `v5`). The later builds copy it with the rename lists in `versions/common6`, `common9`, `common11` and `mc26_*` applied, and swap in the files in `versions/e6`, `e9` and `e26` where the GUI or input code changed too much for renames.

## License

Free to use and include in modpacks, credit Telmarine, no resale. See `LICENSE`.
