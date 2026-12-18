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
