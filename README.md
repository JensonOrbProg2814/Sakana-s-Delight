# Sakana's-Delight (`sakana_delight`)

A **Minecraft 1.20.1 Fabric** culinary mod inspired by **Farmer's Delight**, **Hands-On Delight** (powered by **Diegesis**), and **Findrek's 3D Buckets and Fish** — bringing authentic Japanese fish preparation (*Ikejime*, *Hara-biraki*, *Naizo-tori*, *Uroko-tori*, *Sanmai-oroshi*, and *Atama-otoshi*) to the **Hinoki Manaita**.

## Features

- **Three Supported Fish**: **Cod**, **Salmon**, and **Pufferfish (Fugu)** rendered as full 3D blocky fish on the cutting board across every preparation stage.
- **Live Bucket Fish vs. Raw Fish**:
  - **Fish Buckets** place a live fish that dances and hops across the cutting board — time your **Ikejime** head strike as it moves! Completing **5 live Ikejimes** rewards you with **Full-Day Haste II** (`24,000` ticks).
  - **Raw Fish** (already slain) skip Ikejime and go straight into belly opening and gutting.
  - Right-clicking any Cod, Salmon, or Pufferfish in the world with either an **empty Bucket** or a **Water Bucket** reliably scoops it into a fish bucket.
- **Tight Ventral Belly Pocket & 3D Blocky Organs (+ Crisp 2D Inventory Icons)**:
  - Slice open a tight ventral incision along the lower belly (leaving the upper 60% dorsal torso solid) to reveal cramped 3D organs inside the belly pocket (while keeping crisp 2D sprites in inventory slots):
    - **Cod (50/50 Male & Female)**: **Male Cod** yields **Cod Milt (Shirako)** while **Female Cod** yields **Cod Roe (Tarako)**, alongside **Cod Heart** (grill on a pan + Stick for **Cod Hearts on a Stick**!), **Cod Liver**, **Cod Swim Bladder**, **Cod Stomach**, **Cod Intestines** (makes **Changja**!), and the delicate **Cod Gall Bladder** (must be **Right-Clicked carefully** — popping it splashes bitter bile & hurts the cutter; edible with bad effects!).
    - **Salmon (50/50 Male & Female — 12 Anatomical Organs)**: **Male Salmon** yields **Salmon Milt** (*Sake Shirako Ponzu*) while **Female Salmon** yields **Salmon Roe** (*Ikura-don*), alongside **Salmon Heart** (grill + Stick for **Salmon Heart on a Stick**), **Salmon Liver**, **Salmon Kidney** (*Mefun*), **Salmon Stomach**, **Salmon Intestines** (*Sake Motsu-yaki*), **Pyloric Caeca** (*Yumonsui Shio-ni*), **Salmon Swim Bladder** (*Sake Ukibukuro Suimono*), delicate **Salmon Gall Bladder** & **Salmon Spleen** (must be **Right-Clicked carefully** — rupturing either harms & afflicts the cutter!), plus salvageable **Ultimobranchial Gland** and **Head Kidney**.
    - **Pufferfish**: Toxic Poison Sac & Toxic Liver (Right-Click carefully to avoid rupturing tetrodotoxin!), Fugu Shirako, Fugu Fin (Hire).
- **Cod & Salmon Head Splitting, Glass-Bottle Harvests, *Hizu-Namasu* Aging, & Spinal Cord Extraction**:
  - **Cod Head**: Place on the Hinoki Manaita, split down the midline into two non-placeable **Cut Cod Heads** (grill on a pan + Stick → **Cod Fish Head Stick**), and manually scoop **Cod Eyes** (*Fish Eye Soup*).
  - **Salmon Head**: Place on the Manaita, split into two non-placeable **Cut Salmon Heads** (*Sake Kabuto-ni*), and manually harvest **Salmon Eyes** (*Sake Medama-ni*), **Salmon Gills** (*Sake Era Karaage*), tiny **Salmon Brain** (must use a **Glass Bottle**!), and **Nasal Cartilage (*Hizu*)**.
  - **Nasal Cartilage → *Hizu-Namasu***: Place **Salmon Nasal Cartilage** on the Manaita (or FD Cutting Board) to slice it **Paper-Thin**, bottle it in a **Glass Bottle**, and let it **cure naturally over time** (live progress bar & countdown tooltip) into **Hizu-Namasu**!
  - **Salmon Bones + Glass Bottle**: Extract the **Gelatinous Salmon Spinal Cord** (on the Manaita, crafting grid, or dual-hand right-click) and eat it directly from the bottle!
- **4-3-2-1 Full-Size 1:1 Head-Matched Pyramid Stacking**:
  - Right-click placed **Cod Heads**, **Salmon Heads**, **Raw Cod**, or **Raw Salmon** to stack them at **exact 1:1 full size** (never shrunk — Raw Cod & Raw Salmon heads match placed Fish Heads 1:1!) into a **4 → 3 → 2 → 1** fishmonger pyramid (up to 10 per block)!
  - Whole Fish Skeletons (`cod_skeleton`, `salmon_skeleton`, `pufferfish_skeleton`) are kept non-placeable for now and simmer directly into **Ara-jiru**, **Ara-dashi**, and Farmer's Delight **Fish Stew**.
- **Authentic Two-Sided Japanese Butchery & Manual Fin Trimming**:
  - **Empty Belly Kept Visible**: Immediately after removing the organs, the hollow empty belly stays visibly open throughout both sides of descaling.
  - **Two-Sided Descaling / Skinning**: Scrape scales or peel spiky Fugu skin on **Side 1 (Tail → Head)**, flip onto **Side 2**, and scrape the opposite side cleanly.
  - **Manual Dorsal & Caudal Fin Cutting (*Hire-kiri*)**: Manually click and trim off the 3D **Dorsal Fin** and **Caudal (Tail) Fin** yourself with your knife (trimming Pufferfish fins yields an extra *Fugu Fin* for *Hire-zake*!).
  - **Two-Sided *Sanmai-oroshi* Filleting**: Slice Side 1 upper (**Head → Tail**) and lower (**Tail → Head**), flip onto Side 2, and slice Side 2 upper and lower — yielding **4 fillets** (or **5** with a Yanagiba) as Farmer's Delight `cod_slice` / `salmon_slice` and `fugu_slice`.
- **Placeable Multi-Serving Japanese Feast Dishes (Farmer's Delight Style)**:
  - Craft and place **5 detailed 3D feast blocks** (with smooth color-graded textures and 3/4-isometric 3D inventory sprites) that visibly reduce across **4 servings → empty vessel** when right-clicked with a **Bowl** or **empty hand**:
    - **Tara Nabe Donabe Pot** (`tara_nabe_pot`) — grand winter cod hot pot crafted in the full **3×3 grid** (Cod Fillet, Cod Milt/Roe, Kelp, Cabbage, Brown Mushroom, Carrot, Onion, Cod Bones, Red Mushroom) granting lasting **Winter Sea Feast** buffs (Nourishment, Comfort, Water Breathing, Resistance, Dolphin's Grace, Absorption II & Regeneration)!
    - **Ara-jiru Donabe Pot** (`ara_jiru_pot`) — stoneware hot pot filled with miso soup, fish head, tofu & negi
    - **Ara-dashi Nabe Pot** (`ara_dashi_pot`) — terracotta hot pot with clear golden dashi, fish bones & kombu
    - **Tessa Sashimi Round Plate** (`tessa_platter_block`) — blue-and-white Arita-yaki porcelain round plate with translucent chrysanthemum fugu slices & ponzu cup
    - **Ikura-Don-dai Cedar Tub** (`ikura_don_dai`) — brass-hooped cedar *hangiri* tub heaped with glistening ruby salmon roe over steamed rice & nori
- **Interactive Floating Cook Book & Visible Knife**:
  - Floating recipe book on the left side of the Manaita with Fish Butchery, Organ/Sashimi & Feasts, and Heads/Bones/Pots & Knives tabs, plus an always-visible knife poised over the cutting board.
- **39 Unique Japanese Dishes, Bottled Delicacies & Feast Blocks + Traditional Knives**:
  - Craft **Deba** and **Yanagiba** knives, 34 individual dishes & delicacies from every organ/head/eye/gill/cartilage/spinal cord/bone/scale, plus the 5 placeable table-feast blocks.
- **Dedicated Creative Mode Tab**: All items and feast blocks related to Sakana Delight grouped cleanly in the **Sakana Delight** tab.

## Requirements (Minecraft 1.20.1 Fabric)

- **Fabric Loader** `>= 0.16.0`
- **Fabric API** (`1.20.1`)
- **Farmer's Delight Refabricated** (`1.20.1`)
- **Diegesis** (`1.0.0-beta.28-fabric` or compatible)
- *(Optional)* **Hands-On Delight** (`1.20.1`) — fully compatible alongside Sakana Delight's dedicated Hinoki Manaita.

## Building

```bash
./gradlew test build
```

The remapped Fabric mod JAR is generated under `build/libs/sakana_delight-fabric-1.20.1-1.0.0.jar`.

## Credits & Inspiration

- [Farmer's Delight](https://github.com/vectorwing/FarmersDelight) / Farmer's Delight Refabricated
- [Hands-On Delight](https://github.com/Pocky-l/handson-delight) & [Diegesis](https://github.com/Pocky-l/diegesis)
- [Findrek's 3D Buckets and Fish](https://www.curseforge.com/minecraft/texture-packs/findreks-3d-buckets-and-fish)
