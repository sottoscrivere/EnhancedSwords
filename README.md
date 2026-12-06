<p align="center">
  <img src="assets/EnhancedSwords.jpg" alt="EnhancedSwords" width="320" />
</p>

# EnhancedSwords

A Spigot `1.8.8` custom sword progression plugin featuring Vault-based passive effect upgrades, Basic & VIP enchantments, an ELO PvP reward system with anti-farming protection, and fully configurable English messages and GUIs.

---

## Features

- **Soulbound Starter Sword**
  - Every player automatically receives a personal Diamond Sword (`<Player>'s EnhancedSword`) on join or respawn if they do not already have one.
  - Protected against dropping (`PlayerDropItemEvent`), moving into external inventories/chests, combining in anvils, and dropping on death.
  - Vanilla sword and axe crafting is disabled so progression stays centered on the custom sword.
- **Passive Potion Effects (`/enhancedswords gui`)**
  - Unlock and upgrade 7 passive potion effects that activate automatically while holding your sword and clear when unequipped:
    - **Regeneration** (Levels I–IV)
    - **Speed** (Levels I–II)
    - **Strength** (Levels I–II)
    - **Resistance** (Levels I–II)
    - **Fire Resistance** (Level I)
    - **Water Breathing** (Level I)
    - **Haste** (Levels I–II)
- **Basic & VIP Enchantments**
  - **Basic Enchants**: Sharpness (up to V), Fire Aspect (up to II), Looting (up to III), Smite (up to V), Bane of Arthropods (up to V).
  - **VIP Enchants**: Permission-gated upgrades for Sharpness (VI–X) and Looting (IV–VIII).
- **Durability Guard & Repair**
  - When the sword reaches 1 remaining durability, attacks are cancelled and passive effects pause until repaired in the GUI (`settings.fix-cost` in `config.yml`).
- **ELO & Anti-Farm System**
  - Killing players with your EnhancedSword tracks kills and awards configurable ELO per kill (default `6–7`).
  - Built-in anti-farm protection temporarily blocks ELO gains from a victim for 24 minutes after 3 consecutive kills of that same player within 90 seconds.
  - Spend ELO in the **ELO Shop** GUI to purchase configurable crate keys (default `750` ELO).
- **Fully Configurable Messages & GUIs**
  - Every chat message, prefix, sword name/lore, GUI title, button, lore, price, and crate command can be customized in `config.yml` and reloaded live with `/enhancedswords reload`.
- **Inventory Repair Command (`/fix`)**
  - Repairs damaged armor and tools in the player's inventory while leaving the EnhancedSword, potions, apples, and high-level enchanted items untouched.

---

## Requirements

- **Server**: Spigot / Paper `1.8.8`
- **Java**: Java 8 or newer (compiled targeting `1.8`)
- **Required Dependency**: [Vault](https://www.spigotmc.org/resources/vault.34315/) + an economy provider (e.g., EssentialsX)
- **Optional Integration**: [CrazyCrates](https://www.spigotmc.org/resources/crazy-crates.17599/) (used by the Crates button and ELO Shop key rewards; commands are configurable in `config.yml`)

---

## Commands

| Command | Aliases | Description | Permission |
| --- | --- | --- | --- |
| `/enhancedswords` | `/es`, `/sword`, `/articsword` | Display plugin help menu | — |
| `/enhancedswords gui` | — | Open the main EnhancedSwords GUI (must hold sword) | — |
| `/enhancedswords info` | — | Show your ELO, kills, and sword durability | — |
| `/enhancedswords elo <player>` | — | View an online player's ELO | `enhancedswords.seeelo` |
| `/enhancedswords giveeffect <player> <effect> <level>` | — | Set an effect level for a player | `enhancedswords.giveeffect` |
| `/enhancedswords giveelo <player> <amount>` | — | Add ELO to a player | `enhancedswords.giveelo` |
| `/enhancedswords takeelo <player> <amount>` | — | Subtract ELO from a player | `enhancedswords.takeelo` |
| `/enhancedswords reload` | — | Reload `config.yml` and `data.yml` | `enhancedswords.reload` |
| `/fix` | `/fixall`, `/fix-all` | Repair damaged armor and tools in your inventory | — |

> **Valid `<effect>` keys**: `regeneration`, `speed`, `strength`, `resistance`, `fire_resistance`, `water_breathing`, `haste`.

---

## Permissions

### Staff / Admin
- `enhancedswords.seeelo` — Use `/enhancedswords elo <player>`
- `enhancedswords.giveeffect` — Use `/enhancedswords giveeffect`
- `enhancedswords.giveelo` — Use `/enhancedswords giveelo`
- `enhancedswords.takeelo` — Use `/enhancedswords takeelo`
- `enhancedswords.reload` — Use `/enhancedswords reload`

### VIP Enchantment Tiers
- `enhancedswords.vipexodusporpouse` — Sharpness VI & Looting IV
- `enhancedswords.vipinfamous` — Sharpness VII & Looting V
- `enhancedswords.vipphoenix` — Sharpness VIII & Looting VI
- `enhancedswords.vipexotic` — Sharpness IX–X & Looting VII–VIII

---

## Configuration

[`src/main/resources/config.yml`](src/main/resources/config.yml) is organized into four documented sections:

- `settings`: Repair cost (`fix-cost`), ELO kill reward range (`kill-reward-min` / `kill-reward-max`), ELO Shop `key-cost`, and crate commands.
- `prices`: Per-level prices for all `effects` and `enchants`.
- `sword`: Custom sword display name (`%player%`) and lore header/effect-line/footer.
- `messages`: Every chat message, usage prompt, `%prefix%`, `help`, and `info` output in English.
- `gui`: All inventory titles, filler/close/back buttons, menu descriptions, effect labels, and enchantment tier lore.

Player stats (kills, ELO, and unlocked effect levels) are persisted in `plugins/EnhancedSwords/data.yml`.

---

## Installation

1. Download or build `EnhancedSwords-2.0.jar`.
2. Place `EnhancedSwords-2.0.jar` and **Vault** (plus an economy plugin) into your server's `plugins/` folder.
3. Start the server to generate `plugins/EnhancedSwords/config.yml` and `plugins/EnhancedSwords/data.yml`.
4. Customize prices, messages, and GUIs in `config.yml` and run `/enhancedswords reload`.

---

## Building from Source

```bash
git clone https://github.com/<your-username>/EnhancedSwords.git
cd EnhancedSwords
mvn clean package
```

The compiled plugin JAR will be generated at `target/EnhancedSwords-2.0.jar`.

---

## Author

Developed by **sottoscrivere** (v2.0).
