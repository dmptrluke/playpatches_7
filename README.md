# PlayPatches 7

Fixes and optimisations for [PlayPack 7](https://modrinth.com/modpack/playpack-7) on Minecraft 1.20.1 Forge.

## Fixes

### Keg

Brewin’ and Chewin’ kegs transfer only whole servings that fit in the keg and output slot. A keg with 250 mB of beer fills one tankard and leaves the rest empty. The keg returns a single portable tank with the correct amount of fluid.

### Spellblade

Spellblade in Construct’s Casting clears a target’s damage immunity only when the hit casts a spell. Empty spell slots, partial swings and failed casts leave melee immunity intact.

### Alchemical Quiver

Thermal Innovation’s Alchemical Quiver consumes one arrow and 50 mB of potion per infused shot, even with Infinity. Infinity still applies to ordinary shots. The quiver accepts the Alchemical Extender and rejects the Alchemical Amplifier.

### Cave placement

PlayPack places Glimmering Weald and YUNG’s caves directly in Terralith. PlayPatches Early Loader makes TerraBlender optional for the pinned YUNG’s Cave Biomes 2.0.5 JAR on Forge 47.4.28. PlayPatches skips region registration when TerraBlender is absent.

### Cave creepers

Desert Creepers in Lost Caves and Snowy Creepers in Frosted Caves use normal monster spawning rules. Creeper Overhaul’s surface restrictions still apply elsewhere.

### Alchemist’s Cauldron

The Alchemist’s Cauldron in Iron’s Spells ’n Spellbooks drops all byproducts that don’t fit in its output slot. In PlayPack 7, one Ender Pearl yields two Warp Dust with Mana I or four with Mana II.

### Mantle fluid rendering

Mantle uses its fallback fluid shader while an Oculus shader pack is active. This keeps fluids visible in Tinkers’ Construct smelteries and temporarily disables Mantle’s fluid fog correction.

## Optimisations

### ZIP resource pack loading

PlayPatches indexes client assets by namespace so Minecraft can list them without scanning the entire ZIP each time. The index preserves entry order and clears when the pack closes.

### Texture atlas

PlayPatches skips item sprites for absent mods in Modded Omelet, Modded Gallery Compat, Standardized Ingots, Banner Pattern Clarity and RFTools Reworked. It also skips block sprites for absent RFTools modules. The filter matches ZIP and folder names by prefix.

### Monster spawning

PlayPatches excludes Quark’s Stonelings and Toretoises from spawn rolls above their configured height limits. Sky Slimes and Ender Slimes from Tinkers’ Construct remain eligible only on suitable blocks. Spawn weights, group sizes and mob caps stay unchanged.

### Other optimisations

| Mod | Optimisation |
| --- | --- |
| Windswept | Skips the ice lantern search when block light is too low to melt snow. Rain can still wash snow away. |
| Allurement | Checks equipment for Reforming only on ticks when the enchantment can repair an item. |
| Autumnity | Updates the snail shell chestplate’s knockback resistance only when the bonus changes. |
| Mekanism | Returns background radiation without searching nearby chunks when there are no radiation sources. |
| Flight Lib (Create Jetpack) | Sends movement key states on login, respawn and dimension changes, then only when a key changes. Jetpack toggles work as usual. |

## Building

Run `./gradlew build` with JDK 17. The pack uses the mod in `build/libs/` and the matching PlayPatches Early Loader in `build/early-loader/`.

Keep each mixin focused on one fix and register it in `src/main/resources/playpatches.mixins.json`. Use the `client` list for client-only patches.
