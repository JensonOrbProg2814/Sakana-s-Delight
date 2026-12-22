# Sakana's-Delight (`sakana_delight`)

A **Minecraft 1.20.1 Fabric** culinary mod inspired by **Farmer's Delight**, **Hands-On Delight** (powered by **Diegesis**), and **Findrek's 3D Buckets and Fish** — bringing authentic Japanese fish preparation (*Ikejime*, *Hara-biraki*, *Naizo-tori*, *Uroko-tori*, *Sanmai-oroshi*, and *Atama-otoshi*) to the **Hinoki Manaita**.

## Features

- **Three Supported Fish**: **Cod**, **Salmon**, and **Pufferfish (Fugu)** rendered as full 3D blocky fish on the cutting board across every preparation stage.
- **Live Bucket Fish vs. Raw Fish**:
  - **Fish Buckets** place a live fish that dances and hops across the cutting board — time your **Ikejime** head strike as it moves! Completing **5 live Ikejimes** rewards you with **Full-Day Haste II** (`24,000` ticks).
  - **Raw Fish** (already slain) skip Ikejime and go straight into belly opening and gutting.
  - Right-clicking any Cod, Salmon, or Pufferfish in the world with either an **empty Bucket** or a **Water Bucket** reliably scoops it into a fish bucket.
- **Tight Ventral Belly Pocket & 3D Blocky Organs (+ Crisp 2D Inventory Icons)**:
  - Slice open a tight ventral incision along the lower belly (leaving the upper 60% dorsal torso solid) to reveal all **14 distinct major organs** packed tightly in 3D inside the belly pocket (while keeping crisp 2D sprites in inventory slots):
    - **Cod**: Liver, Shirako (Milt), Heart, Stomach & Intestines, Swim Bladder
    - **Salmon**: Roe (Sujiko), Kidney (Mefun), Liver, Heart, Stomach & Intestines
    - **Pufferfish**: Toxic Poison Sac & Toxic Liver (Right-Click carefully to avoid rupturing tetrodotoxin!), Fugu Shirako, Fugu Fin (Hire)
- **Authentic Two-Sided Japanese Butchery & Manual Fin Trimming**:
  - **Empty Belly Kept Visible**: Immediately after removing the organs, the hollow empty belly stays visibly open throughout both sides of descaling.
  - **Two-Sided Descaling / Skinning**: Scrape scales or peel spiky Fugu skin on **Side 1 (Tail → Head)**, flip onto **Side 2**, and scrape the opposite side cleanly.
  - **Manual Dorsal & Caudal Fin Cutting (*Hire-kiri*)**: Manually click and trim off the 3D **Dorsal Fin** and **Caudal (Tail) Fin** yourself with your knife (trimming Pufferfish fins yields an extra *Fugu Fin* for *Hire-zake*!).
  - **Two-Sided *Sanmai-oroshi* Filleting**: Slice Side 1 upper (**Head → Tail**) and lower (**Tail → Head**), flip onto Side 2, and slice Side 2 upper and lower — yielding **4 fillets** (or **5** with a Yanagiba) as Farmer's Delight `cod_slice` / `salmon_slice` and `fugu_slice`.
- **Choice of Separated Head & Bones or Whole Fish Skeleton**:
  - Slice across the collar to collect an exact Findrek-style **3D Placeable Fish Head Block** + **Fish Bones**, **or Right-Click** to keep the entire finless **3D Placeable Whole Fish Skeleton** intact — display it as a block or simmer it whole in **Ara-jiru**, **Ara-dashi**, or Farmer's Delight **Fish Stew**.
- **Placeable Multi-Serving Japanese Feast Dishes (Farmer's Delight Style)**:
  - Craft and place **4 detailed 3D feast blocks** that visibly reduce across **4 servings → empty vessel** when right-clicked with a **Bowl** (packs a full bowl dish item) or an **empty hand** (eat/sip directly from the block):
    - **Ara-jiru Donabe Pot** (`ara_jiru_pot`) — stoneware hot pot filled with miso soup, fish head, tofu & negi
    - **Ara-dashi Nabe Pot** (`ara_dashi_pot`) — terracotta hot pot with clear golden dashi, fish bones & kombu
    - **Tessa Sashimi Round Plate** (`tessa_platter_block`) — blue-and-white Arita-yaki porcelain round plate with translucent chrysanthemum fugu slices & ponzu cup
    - **Ikura-Don-dai Cedar Tub** (`ikura_don_dai`) — brass-hooped cedar *hangiri* tub heaped with glistening ruby salmon roe over steamed rice & nori
- **Interactive Floating Cook Book & Visible Knife**:
  - Floating recipe book on the left side of the Manaita with Fish Butchery, Organ/Sashimi & Feasts, and Heads/Bones/Pots & Knives tabs, plus an always-visible knife poised over the cutting board.
- **24 Unique Japanese Dishes & Traditional Knives**:
  - Craft **Deba** and **Yanagiba** knives, 20 individual dishes from every organ/head/bone/scale, plus the 4 placeable table-feast blocks.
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
