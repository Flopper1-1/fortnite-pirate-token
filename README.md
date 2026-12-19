# Fortnite Pirate Token (Fabric Mod)

A Minecraft Fabric mod inspired by Fortnite's Treasure Hunters event, featuring ultra-rare luck-immune chest jackpots, cinematic cutscenes, sky beams & fireworks, the lava-surfing Gold Boat, Golden Days & Golden Week hotbar effects, and 14 minutes of completely free villager trades.

## Supported Minecraft Versions
- **Minecraft 26.4.1** (Fabric Loader `0.20.1+`, Fabric API `0.170.0+26.4.1`)
- **Minecraft 26.4** (Fabric Loader `0.20.1+`, Fabric API `0.169.4+26.4`)
- **Minecraft 26.3** (Fabric Loader `0.20.1+`, Fabric API `0.170.0+26.3`)

## Chest Rewards (Luck-Immune)
| Reward | Base Odds | Effects |
| --- | --- | --- |
| **Gold Outfit** | 1 in 1,562,500 | Full golden jackpot cutscene (enchanted gold chestplate) + gold sky beam & fireworks; grants full Protection X, Unbreaking X, Mending Gold Armor |
| **Fortnite Pirate Token** | 1 in 137,500 | Full golden jackpot cutscene + gold sky beam & fireworks; grants everyone on the server **2x Pirate Shop Access** (right-click for totem animation + 14 min of completely free villager trades) |
| **Gold Boat** | 1 in 7,813 | Full blue jackpot cutscene + blue sky beam & fireworks; surfs water & lava, 3x speed, 3x durability, grants Saturation, Resistance, Regeneration & Fire Resistance while riding |
| **Gold Pickaxe** | 1 in 568 | Blue chest FX; Unbreaking V, Mending, Efficiency V, Looting III |
| **Special Music Disc** | 1 in 391 | Blue chest FX; 5 custom jukebox music discs |
| **Special Painting** | 1 in 272 | Blue chest FX; 5 custom 4x2 paintings |
| **Gizmos** | 1 in 127 | Sound only, straight to inventory: Ender Chest (requires *The City at the End of the Game*, else Black Bundle), Speed Potion (3:00), Night Vision Potion (3:00), Super Night Vision Potion (1 min Glowing aura + 3 min Night Vision), or Yellow Firework |

## Golden Days & Golden Week
- **Every 7 days** (`golden_day`): Gold Outfit 7.5x, Pirate Token 1.5x, Gold Boat 10x, Pickaxe/Disc/Painting → `1 in 62`, golden hotbar outline.
- **Every 24 days for 7 days** (`golden_week`): Days 1–5 boost Gold Outfit 2x and drop Pickaxe/Disc/Painting to `1 in 21` (golden hotbar outline).
  - **Day 6** (`day6`): Gold Outfit 15x, Pirate Token 1.5x, Gold Boat 10x, Pickaxe/Disc/Painting `1 in 21` — shinier hotbar outline with sparkles.
  - **Day 7** (`day7`): Gold Outfit 30x, Pirate Token 10x, Gold Boat 10x, Pickaxe/Disc/Painting `1 in 21` — hotbar outline on fire with sparkles.

## Commands (Cheats / Gamemaster Only)
- `/piratetoken odds [reward]` — check odds
- `/piratetoken odds set <reward> <denominator>` — customize base odds (`gold_outfit`, `pirate_token`, `gold_boat`, `gold_pickaxe`, `music_disc`, `painting`, `gizmo`)
- `/piratetoken odds reset [reward]` — reset odds to default
- `/piratetoken goldenday <auto|none|golden_day|golden_week|day6|day7>` — view or manually trigger Golden Days
