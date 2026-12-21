## PlayPatches 7 — 0.25.0

### Shader compatibility

- Suspend Sodium Dynamic Lights while an Oculus shader pack is active.

---

## PlayPatches 7 — 0.24.0

### Mob performance and behaviour

- Remove Tuff Golem lures and Windswept’s extra animal scare triggers.
- Limit repeated searches for feeding troughs and check cached troughs on demand.
- Restrict the Mask of Dishonesty, Feather Cloak and snail shell knockback bonus to players.
- Disable mob conversion to Chilled alongside PlayPack’s entity tag change.
- Track Cleaver of Beheading knockback suppression on the victim for one tick.
- Reuse Mekanism radiation capabilities for non-players.

---

## PlayPatches 7 — 0.23.0

### Relics

- Fix Ice Breaker grip and Roller Skates movement on slippery blocks.
- Restore separate rendering for Stun and Vanishing.

### Mob performance

- Skip Relics movement checks for non-players and Yak Pants checks without a living mount.
- Check sprinkler mist for extinguishing only when the fire timer is positive.
- Check mob griefing permissions when the block search cooldown expires.

---

## PlayPatches 7 — 0.22.0

### Mobs

- Skip Glare spawn searches and limit Rascal searches to chunks that reference mineshafts.
- Limit Tipsy damage deferral and Raging attack speed bonuses to players.
- Reduce equipment checks during mob ticks and targeting.

---

## PlayPatches 7 — 0.21.2

### Recipes

- Fix rendering errors when hovering over fluids and fuels in Tinkers’ Construct recipes in EMI.

---

## PlayPatches 7 — 0.21.1

### Controls

- Keep keybindings local to each PlayPack instance so launcher sync cannot override them.

---

## PlayPatches 7 — 0.21.0

### Automated mining

- Slow the Digital Miner to 30 seconds per block, or 10 seconds with eight Speed upgrades.
- Require two minutes per diamond ore at every speed.
- Disable Quarry and Void Shape Cards in the RFTools Builder.

---

## PlayPatches 7 — 0.20.0

### Equipment

- Keep equipped armour and eligible tools and weapons in the first two hotbar slots on death.

---

## PlayPatches 7 — 0.19.0

### Inventories and quests

- Require room for a complete result when shift-clicking crafts, trades and cuts.
- Check shared drawer capacity before unpacking Create packages.
- Return crafting inputs when opening quests and keep results visible after closing EMI or the Field Guide.
- Match quest recipes to the requested EMI category.

### Combat and magic

- Cap Rage at 50 stacks and prevent practice hits from granting Rage Glove and Arrow Quiver progression.
- Correct mob XP scaling and disable Sleep Tight’s duplicate kill processing.
- Initialise Slimy Spellbooks with six slots and require a plain, empty Diamond Spell Book for casting.
- Fix Spellblade casting with Overslime and consume one Mana dose per cauldron craft.
- Clarify scroll and spellbook requirements.

### Machines and trading

- Preserve Magmator fuel across chunk reloads and support the full generation rate.
- Match Furnator lava yield to the Magmator and pause Thermal machines during power shortages.
- Preserve potion types in kegs and excess fluid after removing capacity upgrades.
- Limit Alchemical Infusers to one Amplifier and require a full dose for infused arrows.
- Prevent duplicate Disenchantment Dynamo recipes after reloads.
- Replace the Beekeeper’s shears trade with six honeycomb per emerald.

---

## PlayPatches 7 — 0.18.0

### EMI

- Add operator controls for cheat mode, game mode and weather.

### Village loot

- Add a configurable loot modifier to reduce chest contents while retaining at least one stack in non-empty chests.

---

## PlayPatches 7 — 0.17.0

### Storage Drawers

- Skip redundant suspension checks on drawer controllers. Keep suspension checks on individual drawers.
- Avoid scanning individual drawers after the controller rejects a transfer from a hopper or Forge's standard insertion helper. Preserve partial transfers and targeted slot access.

---

## PlayPatches 7 — 0.16.0

### Mekanism

- Reduce Industrial Turbine power output by 95%. Keep steam throughput and water recovery unchanged.
- Limit Fusion Reactors to 120 mB/t of D-T fuel, including premixed fuel.
- Limit Chemical Infusers, Chemical Washers, Isotopic Centrifuges, Pigment Mixers and Rotary Condensentrators to 128 operations per tick at maximum speed. Reduce the energy cost per operation from 10× to 2× base cost with all Speed and Energy upgrades.

---

## PlayPatches 7 — 0.15.0

### EMI and JEI

- Restore Create’s potion filling and draining recipes in EMI.
- Restore missing Tinkers’ Construct recipes, smeltery details and casting tooltips.
- Fix JEI recipe transfers in EMI, including tool assembly at the Tinker Station.
- Prevent a tooltip error when leaving a world.

---

## PlayPatches 7 — 0.14.0

### Fishing

- Require Starcatcher catch data when selling fish through the Selling Bin.

---

## PlayPatches 7 — 0.13.1

### Trading

- Cap combined trade discounts at 50%, rounding the payment up.
- Reduce the master Bard’s payment for a diamond from eight emeralds to one.

---

## PlayPatches 7 — 0.13.0

### Crafting

- Restore sticks in Valhelsia Furniture recipes and their Every Compat variants.
- Generate Woodworks chests, ladders and bookshelves for ancient, azalea and blossom wood.

---

## PlayPatches 7 — 0.12.0

### Texture atlas

- Skip item sprites for absent mods in Modded Omelet, Modded Gallery Compat, Standardized Ingots, Banner Pattern Clarity and RFTools Reworked. Apply the same filter to RFTools Reworked block sprites.
- Match ZIP and folder names by prefix so version changes keep the filter active.

---

## PlayPatches 7 — 0.11.0

### Caves

- Allow Desert Creepers in Lost Caves and Snowy Creepers in Frosted Caves under normal monster spawning rules. Keep their surface requirements elsewhere.
- Rename the cave loader to PlayPatches Early Loader. Replace the old loader JAR when updating manually.

---

## PlayPatches 7 — 0.10.0

### Cave placement

- Support YUNG's Cave Biomes 2.0.5 without TerraBlender on Forge 47.4.28. Install the matching cave loader alongside PlayPatches for this setup.
- Remove the Blueprint provider for Glimmering Weald. PlayPack 7 now places it directly in Terralith.

---

## PlayPatches 7 — 0.9.0

### Brewing

- Limit keg transfers to whole servings that fit in the keg and output slot. A keg with 250 mB of beer fills one tankard and leaves the remaining tankards untouched.
- Fix kegs duplicating portable tanks and losing fluid during transfers.

---

## PlayPatches 7 — 0.8.0

### Combat

- Make Thermal's Alchemical Quiver consume one arrow and 50 mB of potion per infused shot, even with Infinity.
- Prevent the Alchemical Quiver from accepting Alchemical Amplifiers.
- Fix Spellblade clearing damage immunity on hits that don't cast a spell.

---

## PlayPatches 7 — 0.7.0

### Monster spawning

- Exclude Quark's Stonelings and Toretoises from spawn rolls above their configured height limits.
- Exclude Tinkers' Construct Sky Slimes and Ender Slimes from spawn rolls on unsuitable blocks.

---

## PlayPatches 7 — 0.6.0

### World generation

- Restore Quark's Glimmering Weald in parts of Terralith's Deep Caves below Y −16, making the biome reachable for Adventuring Time.

---

## PlayPatches 7 — 0.5.0

### Magic

- Fix the Alchemist's Cauldron discarding excess byproducts. An Ender Pearl now yields two Warp Dust with Mana I and four with Mana II.

---

## PlayPatches 7 — 0.4.0

### Performance

- Skip Mekanism's radiation source search when there are no sources.
- Send Flight Lib movement keys on login, respawn and dimension changes, then only when the keys change.

---

## PlayPatches 7 — 0.3.0

### Performance

- Skip Windswept's ice lantern search when block light is too low to melt snow.
- Check equipment for Allurement's Reforming enchantment only on ticks when it can repair an item.
- Update the Autumnity snail shell chestplate's knockback resistance only when the bonus needs adding or removing.

---

## PlayPatches 7 — 0.2.0

### Resource packs

- Index client assets in ZIP resource packs by namespace to avoid repeated archive scans.

---

## PlayPatches 7 — 0.1.0

### Rendering

- Use Mantle's fallback fluid shader while an Oculus shader pack is active so fluids remain visible in Tinkers' Construct smelteries.
