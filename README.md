# Sakana's-Delight (`sakana_delight`)

A **Minecraft 1.20.1 Fabric** culinary mod inspired by **Farmer's Delight**, **Hands-On Delight** (powered by **Diegesis**), and **Findrek's 3D Buckets and Fish** — bringing authentic Japanese fish preparation (*Ikejime*, *Hara-biraki*, *Naizo-tori*, *Uroko-tori*, *Sanmai-oroshi*, and *Atama-otoshi*) to the **Hinoki Manaita**.

## Features

- **Three Supported Fish**: **Cod**, **Salmon**, and **Pufferfish (Fugu)** rendered as full 3D blocky fish on the cutting board across every preparation stage.
- **Live Bucket Fish vs. Raw Fish**:
  - **Fish Buckets** place a live fish that dances and hops across the cutting board — time your **Ikejime** head strike as it moves! Completing **5 live Ikejimes** rewards you with **Full-Day Haste II** (`24,000` ticks).
  - **Raw Fish** (already slain) skip Ikejime and go straight into belly opening and gutting.
  - Right-clicking any Cod, Salmon, or Pufferfish in the world with either an **empty Bucket** or a **Water Bucket** reliably scoops it into a fish bucket.
- **3D Blocky Organs Inside the Fish + Crisp 2D Inventory Icons**:
  - Slice open the belly to reveal all **14 distinct major organs** rendered in 3D inside the hollowed fish cavity (while keeping crisp 2D sprites in inventory slots):
    - **Cod**: Liver, Shirako (Milt), Heart, Stomach & Intestines, Swim Bladder
    - **Salmon**: Roe (Sujiko), Kidney (Mefun), Liver, Heart, Stomach & Intestines
    - **Pufferfish**: Toxic Poison Sac & Toxic Liver (Right-Click carefully to avoid rupturing tetrodotoxin!), Fugu Shirako, Fugu Fin (Hire)
- **Directional Japanese Cutting Technique**:
  - Scrape scales / peel spiky Fugu skin (**Tail → Head**), fillet upper dorsal (**Head → Tail**) and lower ventral (**Tail → Head**) yielding Farmer's Delight `cod_slice` / `salmon_slice` and `fugu_slice`.
- **Choice of Separated Head & Bones or Whole Fish Skeleton**:
  - Slice across the collar to collect an exact Findrek-style **3D Placeable Fish Head Block** + **Fish Bones**, **or Right-Click** to keep the entire **3D Placeable Whole Fish Skeleton** intact — display it as a block or simmer it whole in **Ara-jiru**, **Ara-dashi**, or Farmer's Delight **Fish Stew**.
- **Interactive Floating Cook Book & Visible Knife**:
  - Floating recipe book on the left side of the Manaita with Fish Butchery, Organ & Sashimi Dishes, and Heads/Bones tabs, plus an always-visible knife poised over the cutting board.
- **20 Authentic Japanese Dishes & Traditional Knives**:
  - Craft **Deba** and **Yanagiba** knives and cook dishes from every organ, head, bone, and scale (Tara-kimo Ponzu, Shirako Ponzu, Ikura-don, Mefun, Changja, Tessa Platter, Hire-zake, Kabutoyaki, Ara-jiru, Ara-dashi, Hone-senbei, Uroko-senbei, and more).
- **Dedicated Creative Mode Tab**: All items related to Sakana Delight grouped cleanly in the **Sakana Delight** tab.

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
