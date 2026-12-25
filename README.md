# MineCubes 🧊

[![Minecraft Versions](https://img.shields.io/badge/Minecraft-1.16.5%20--%2026.4-blue?logo=minecraft)](https://papermc.io)
[![Paper / Purpur](https://img.shields.io/badge/Platform-Paper%20%7C%20Purpur%20%7C%20Spigot-brightgreen)](https://papermc.io)
[![Java](https://img.shields.io/badge/Bytecode-Java%208-orange?logo=openjdk)](https://openjdk.org)
[![Version](https://img.shields.io/badge/Version-2.2.1-blueviolet)](https://github.com/realmmk1386/MineCubes/releases)
[![License](https://img.shields.io/badge/License-MIT-green)](LICENSE)
[![Discord](https://img.shields.io/badge/Discord-Join%20Community-5865F2?logo=discord&logoColor=white)](https://discord.gg/NxvQkMjDnR)
[![Donate](https://img.shields.io/badge/Donate-NOWPayments-yellow)](https://nowpayments.io/donation/mmk1386)

**MineCubes** targets Minecraft Java Edition **1.16.5 through 26.4** on Spigot and Paper-based servers.

## Installation and compatibility

1. Stop the server and back up `plugins/MineCubes/`. Replace the previous JAR with [MineCubes 2.2.1](https://github.com/realmmk1386/MineCubes/releases/tag/v2.2.1).
2. Start the server with the Java version required by your server build. Run `/mcube template list` as an admin. Custom template blocks unavailable on your server are skipped and retained in the template file.

On **1.16.5**, the stock diamond template uses 80% stone and 20% diamond ore. On **1.17+**, fresh installs use the four materials shown below. The plugin migrates the original four weights on 1.16.5 and preserves custom weights.

The same JAR passed these Purpur server tests. Other patches in the target range were not tested individually.

| Minecraft | Purpur build | Java |
|---|---|---|
| 1.16.5 | 1171 | 8 |
| 1.17.1 | 1428 | 17 |
| 1.18.2 | 1632 | 17 |
| 1.19.4 | 1985 | 17 |
| 1.20.4 / 1.20.6 | 2176 / 2233 | 17 / 21 |
| 1.21.1 / 1.21.11 | 2329 / 2568 | 21 |
| 26.1.2 / 26.2 / 26.3 / 26.4 | 2592 / 2633 / 2662 / 2667 | 25 |

Tests covered template creation and reload, tagged items, spawning, regeneration, AutoMine, smelting, full storage and removal. Player GUI interactions and Folia region scheduling remain unverified.

Build with JDK 21 and Maven 3.9 using `mvn clean verify`. The output is `target/MineCubes-2.2.1.jar`.

It allows server administrators and players to create, customize, place, and automate 3D cube generators with weighted block drop chances, virtual Double Chest storage, AutoMine automation, and integrated Auto Smelt.

---

## ✨ Features

- 🎲 **Customizable Templates:** Define custom cube generator templates in `cubegens.yml` or via in-game commands with custom sizes ($3 \times 3$, $5 \times 5$, $7 \times 7$), regeneration intervals, and types (`protect` with a bedrock wireframe or `normal`).
- 🖥️ **Interactive GUI Block Editor (`/mcube template edit <name>`):**
  - Intuitive 54-slot inventory editor.
  - Drag and drop any blocks you want to generate (fully supports all blocks including modern 1.21 Tuff & Copper variants).
  - Shift + Left Click on any block to set its spawn chance via chat.
  - Live total percentage display with real-time validation (prevents saving if sum exceeds $100\%$).
  - One-click **Auto-Balance** button that mathematically scales chances to equal exactly $100\%$.
- 🔗 **Custom Item Linking:**
  - Hold any custom item (with custom models, lore, glowing effects, or NBT tags) and run `/mcube template linkitem <name>`.
  - Deliver generators to players with `/mcube give <player> <template> [amount]`.
  - Placing the item in the world creates the generator; picking it up returns the exact linked item.
- 🌱 **Smart Placement & Terrain Protection:**
  - Automatically detects solid ground beneath grass, tall flowers, ferns, or snow layers.
  - Clears foliage upon placement so the generator rests directly on solid ground without hovering.
  - Safely teleports the player outside the structure upon placement to prevent getting trapped.
  - Sits strictly above ground level (`clickedSurface + 1`); picking it up leaves the underlying terrain completely intact without creating trenches.
- 🧗 **Climbable Corner Ladder:**
  - A built-in ladder attaches to the outer face of the bedrock corner pillar closest to the player.
  - Runs from ground level all the way to the top of the bedrock frame, allowing easy climbing.
  - Cleans up without physics drops when the generator is picked up.
- 📦 **Virtual Double Chest Storage (54 Slots):**
  - Built-in live-synced virtual storage accessible via the management menu.
  - Automatically deposits drops from AutoMine and manual mining in Storage Mode.
  - Safely drops all stored items at the owner's feet if the generator is picked up.
- 🤖 **AutoMine Automation:**
  - Automatically mines inner blocks one-by-one with realistic block break particles and sounds.
  - Directly stores drops into the generator's 54-slot virtual inventory.
- 🔥 **Auto Smelt:**
  - Directly smelts mined raw ores (Raw Iron, Raw Copper, Raw Gold, Ancient Debris, Cobblestone, Sand, Wood into Charcoal, etc.) into refined ingots and items before placing them into storage.
  - Requires active AutoMine and permission `minecubes.autosmelt`.
- 🧲 **Storage Mode (Manual Mining Redirection):**
  - When enabled, manual mining inside the cube redirects drops directly into the generator's storage instead of player inventory.
- 🛑 **Automatic Full Storage Protection:**
  - Automatically disables AutoMine and Storage Mode when the storage is 100% full to prevent loot loss.
  - Sends a clear notification and sound warning to the owner.
- 🔒 **Strict Owner Protection:**
  - Only the player who placed the cube (or server administrators with `minecubes.admin`) can open the settings GUI, toggle AutoMine/Storage Mode/Auto Smelt, open the storage, or pick it up.
  - Non-owners are locked out with visual/audio feedback.

---

## 🕹️ Commands

| Command | Permission | Description |
|---|---|---|
| `/mcube` or `/minecube` | `minecubes.use` | Displays the help menu. |
| `/mcube list` | `minecubes.use` | Lists all your placed MineCubes and their coordinates. |
| `/mcube unplace [template/id]` | `minecubes.unplace` | Picks up your MineCube and returns the item. |
| `/mcube give <player> <template> [amount]` | `minecubes.give` | Gives a linked MineCube item to a player. |
| `/mcube template list` | `minecubes.admin` | Lists all created templates. |
| `/mcube template create <name> [size] [type] [regen]` | `minecubes.admin` | Creates a new template. |
| `/mcube template edit <name>` | `minecubes.admin` | Opens the GUI block and percentage editor. |
| `/mcube template linkitem <name>` | `minecubes.admin` | Links your held item to the template. |
| `/mcube template setsize <name> <size>` | `minecubes.admin` | Sets the template size (odd number $\ge 3$). |
| `/mcube template setregen <name> <seconds>` | `minecubes.admin` | Sets the regeneration interval in seconds. |
| `/mcube template settype <name> <normal\|protect>` | `minecubes.admin` | Sets the generator frame type. |
| `/mcube template remove <name>` | `minecubes.admin` | Removes an existing template. |
| `/mcube reload` | `minecubes.admin` | Reloads configurations and templates. |

*Aliases:* `/mcube`, `/minecubes`, `/minecube`, `/cg`, `/cubegen`

---

## 🔐 Permissions

| Permission | Default | Description |
|---|---|---|
| `minecubes.*` | `op` | Grants access to all MineCubes features. |
| `minecubes.use` | `true` | Allows using basic commands (`/mcube`, `/mcube list`). |
| `minecubes.place` | `true` | Allows placing a MineCube item in the world. |
| `minecubes.unplace` | `true` | Allows picking up your placed MineCube. |
| `minecubes.storage` | `op` | Allows opening the virtual Storage and toggling Storage Mode. |
| `minecubes.automine` | `op` | Allows enabling AutoMine automation. |
| `minecubes.autosmelt` | `op` | Allows enabling Auto Smelt during AutoMine. |
| `minecubes.give` | `op` | Allows giving MineCube items to players. |
| `minecubes.admin` | `op` | Administrative permission for templates and management. |

*(Legacy `cubegen.*` permission nodes are also fully supported for backwards compatibility).*

---

## ⚙️ Configuration Example (`cubegens.yml`)

```yaml
templates:
  default:
    name: "Default MineCube"
    size: 5
    type: "protect"
    regen: 10
    blocks:
      STONE: 70.0
      COBBLESTONE: 20.0
      COAL_ORE: 7.0
      IRON_ORE: 3.0

  # Default for 1.17 and later
  diamond:
    name: "Diamond MineCube"
    size: 5
    type: "protect"
    regen: 8
    blocks:
      STONE: 50.0
      DEEPSLATE: 30.0
      DIAMOND_ORE: 15.0
      DEEPSLATE_DIAMOND_ORE: 5.0
```

---

## 💬 Community & Support

Join our official Discord community for support, updates, and feature requests:
- **Discord:** [https://discord.gg/NxvQkMjDnR](https://discord.gg/NxvQkMjDnR)

---

## 💡 Origin & Credits

The original concept of this plugin originated from [m0hammad6335/CubeGen](https://github.com/m0hammad6335/CubeGen). It has been completely rebuilt, and expanded by **mmk1386** with interactive GUI tools, AutoMine, Auto Smelt, virtual 54-slot storage, smart placement mechanics, and ladder climbing.

---

## ☕ Support & Donations

If you appreciate MineCubes and would like to support development:
- **NOWPayments (Crypto):** [https://nowpayments.io/donation/mmk1386](https://nowpayments.io/donation/mmk1386)

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
