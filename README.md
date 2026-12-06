# HyperTConMaterials — Forge 1.20.1

An intentionally overpowered Tinkers' Construct 3 material addon for Forge 1.20.1.

## Runtime requirements

- Minecraft 1.20.1
- Forge 47.2.20 (or a compatible Forge 47 build)
- Tinkers' Construct 3.9.0 or newer for 1.20.1
- Mantle 1.11.0 or newer
- Java 17

## Material progression

| Material | Head melee damage | Melting / casting temperature | Liquid fuel temperature |
|---|---:|---:|---:|
| Crimsonium | 40 | 1,450 °C | 2,700 °C |
| Sunmetal | 600 | 2,700 °C | 5,200 °C |
| Xanthica | 50,000 | 5,200 °C | 9,000 °C |
| Bloomgreen | 5,000,000 | 9,000 °C | 14,000 °C |
| Cyansteel | 2,147,483,647 | 14,000 °C | 22,000 °C |
| Neptunium | 680,000,000,000,000 | 22,000 °C | 30,000 °C |
| Violedium | 3.4028235e38 (Float.MAX_VALUE) | 30,000 °C | 36,000 °C |
| Supremium | instant-kill special hit | 36,000 °C | 36,000 °C |

Each liquid can be used as TCon smeltery fuel. The fuel temperature is intentionally one tier above the material's own melting temperature, so Crimsonium powers Sunmetal, Sunmetal powers Xanthica, and so on. Violedium is the fuel that reaches the 36,000 °C required for Supremium.

## TCon material coverage

The material stat definitions include the standard melee/harvest, ranged limbs/grips/bowstrings, arrow heads/shafts/fletching, armor plating/shield cores/maille/cuirass, repair kits, slime, skull, ribcage, shell, and laces categories. Material item recipes associate ingots, nuggets, blocks, and chunks with their materials for repair and Part Builder use. Material-fluid and material-melting recipes cover casting and recycling TCon parts.

The render resources define material tint colors and per-material grayscale-to-color palettes for every supported TCon part category. The item, block, ore, fluid, and bucket textures use custom 16x16 pixel art; the ten status-effect icons are custom 18x18 sprites. Japanese and English localization is included.

## Debuffs and armor

Every successful hit with a HyperTCon material applies ten custom harmful effects at amplifier 255. They include AI suppression, immobilization, periodic magic damage, time-lock, gravity lock, and escalating damage pressure. Violedium resets the target's normal invulnerability timer and uses the maximum finite Java float damage value. Supremium attempts a direct zero-health/death call after applying the debuffs.

Negative damage values are not used as an attack because Minecraft treats them as healing/negative health subtraction, not stronger damage; the defensive side instead cancels damage and death events.
A complete TCon armor set (three pieces for Slimesuit, four for Plate or Travelers gear) using any combination of these eight materials cancels incoming living-entity damage and death events, restores health, and clears fire. Armor traits also include TCon projectile protection. This is a Forge event implementation; a third-party mod that bypasses Forge living damage/death events or forcibly removes entities can still override it.

## Supremium ore

Supremium ore uses a 1-in-21,000 chunk placement rarity filter and an 8-block configured vein. Normal mining yields 2–3 Supremium chunks per ore; Silk Touch yields the ore block.

## Recipe chain

Each material has:
- A crafting upgrade recipe using the previous material (Netherite for Crimsonium) and eight compressed Nether Star chunks.
- Alloying recipes using molten Netherite, molten Gold, and (from Sunmetal onward) the previous tier's molten fluid.
- Smelting, blasting, casting-table, and casting-basin recipes.
- Melting recipes for ore, ingots, nuggets, blocks, chunks, and TCon material parts.
- A TCon material association recipe for ingots, nuggets, blocks, and chunks.

The alloy recipes are processed by TCon's Alloyer/Smeltery system. The smeltery itself is not modified or made fragile by these fluids.

## Build

From this project directory, with Gradle and network access to Forge Maven available:

```bash
gradle build
```

The resulting jar is placed in `build/libs/`. Copy that jar into the Minecraft `mods` folder alongside Tinkers' Construct and Mantle.

## Validation status

All JSON files are syntax-checked. The Forge/Gradle compilation and in-game runtime test were not run in the authoring environment because Gradle was unavailable and the environment could not download the Gradle distribution. Treat this ZIP as a complete source project pending a local Gradle build and game test, not as a verified precompiled JAR.

## Tool-part texture generation

The render-info files include per-material ARGB palettes and TCon's `recolor_sprite` generator for every native TCon stat family (melee/harvest, ranged, armor plating, maille, repair kits, and skulls). TCon generates its detailed part texture variants from its own base sprites. If you want to bake those generated variants into a distributable resource pack, launch the game with TCon installed and run:

```text
/tconstruct generate part_textures missing hyper_tcon
```

TCon creates a resource pack containing the generated part textures; enable it before distributing screenshots or a combined mod/resource-pack build. The material render info already supplies the material tint fallback without that optional bake step.
