# Survival Plus – Minecraft Survival Essentials Plugin

Survival Plus is a Minecraft server plugin for Paper that adds practical survival server essentials: a home and spawn teleportation system, random teleporting, a lightweight economy with player payments, and a graphical in-game shop where players can buy and sell items with a click.

## Install

1. Build the plugin with Maven (Java 21 required):

   ```
   mvn package
   ```

2. Copy the resulting `target/plugin.jar` into the `plugins` folder of your Paper server (version 1.21+).
3. Restart or reload the server. The plugin creates a default `config.yml` on first start.

## Use

Teleportation commands:

- `/spawn` – teleport to the world spawn.
- `/setspawn` – set the server spawn (requires the `survival.setspawn` permission).
- `/sethome` – save your current location as your home.
- `/home` – teleport back to your home.
- `/delhome` – remove your saved home.
- `/rtp` – teleport to a random safe location 500–2500 blocks away.

Economy and shop:

- `/balance` – show your balance; `/balance <player>` shows another player's balance (requires `survival.balance.others`).
- `/pay <player> <amount>` – send money to another player.
- `/shop` – open the shop GUI. Left-click an item to buy one; hold the matching item in your cursor and right-click to sell it.

New players receive a welcome message on join, and if `respawn-at-home` is enabled in the config, players respawn at their saved home instead of spawn.

---

More Minecraft plugin projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/76979bc3-d4c5-4380-9689-5dfb4284d47a?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=76979bc3-d4c5-4380-9689-5dfb4284d47a
