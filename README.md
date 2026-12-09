<p align="center"><img src=".github/description/banner-v2.png" alt="NetworkLock: Makes sure players can only join your game servers through your proxy. One jar for the proxy and every server."></p>

<p align="center">
  <a href="https://modrinth.com/plugin/networklock"><img src="https://img.shields.io/modrinth/dt/networklock?logo=modrinth&label=Modrinth&color=00AF5C" alt=""></a>
  <a href="https://www.spigotmc.org/resources/140207/"><img src="https://img.shields.io/spiget/downloads/140207?logo=spigotmc&label=SpigotMC&color=ED8106" alt=""></a>
  <a href="https://github.com/darkzmaj/NetworkLock/releases/latest"><img src="https://img.shields.io/github/v/release/darkzmaj/NetworkLock?logo=github&label=Release&color=24292f" alt=""></a>
  <a href="https://darkzmaj.com/discord"><img src="https://img.shields.io/badge/Discord-darkzmaj.com%2Fdiscord-5865F2?logo=discord&logoColor=white" alt=""></a>
  <a href="https://github.com/darkzmaj/NetworkLock/blob/main/LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue" alt=""></a>
</p>

<h3 align="center">Makes sure players can only join your game servers through your proxy. One jar for the proxy and every server.</h3>

Without protection, anyone who finds a game server's address can skip the proxy and join as any player. NetworkLock signs every login on the proxy with a one-time pass, and the game server refuses any login without a valid one. The same jar goes on Velocity or BungeeCord and on every Paper, Spigot, Folia or Sponge server.

![Features](.github/description/h-features-v2.png)

- 🛡️ **Blocks proxy bypass.** Direct connections that skip the proxy are refused.
- 👤 **Blocks fake players.** Logins using another player's name or UUID without a valid pass are refused.
- 🎟️ **One-time passes.** Each pass works once and only for a short time, so a copied pass is useless.
- 🔑 **Several proxies.** Each proxy gets its own key, and a leaked key can be removed on its own.
- 🚦 **Login limit per IP.** Rate limits logins on the proxy.
- 🩺 **Doctor command.** `/networklock doctor` finds setup mistakes, and the console says why a login was refused.
- 🌐 **Your words.** Update checker, custom and translatable messages, and renameable commands.

![How it works](.github/description/how.png)

![Supported platforms](.github/description/h-platforms-v2.png)

| Platform | Versions |
| --- | --- |
| **Paper and forks** | Minecraft 1.8.8 to 26.3 |
| **Spigot** | Minecraft 1.8.8 to 26.3, without ProtocolLib |
| **Folia and forks** | Minecraft 1.20.1 to 26.3 |
| **Sponge** | Minecraft 1.21.10 to 26.3 |
| **Velocity** | 3.5 and newer, including 4.x |
| **BungeeCord and Waterfall** | 1.21 |
| **Java** | Java 8 and newer on game servers; proxies need what their proxy software needs |

**Not supported:** CraftBukkit. It has no proxy forwarding, so NetworkLock lets nobody in there and says why.

![Installation](.github/description/h-install-v2.png)

1. Download `NetworkLock.jar` from one of the links below.
2. Put the same jar in the `plugins` folder of your proxy and every game server, and start them once.
3. Copy the proxy's key to `trusted-proxies` on each game server, set `network.server-id`, and run `/networklock reload`.

➡️ Full setup: **[Install guide](https://darkzmaj.com/docs/networklock/install/)**

![Commands](.github/description/h-commands-v2.png)

| Command | What it does |
| --- | --- |
| `/networklock status` | Shows whether protection is active and the main settings. |
| `/networklock doctor` | Looks for setup mistakes. |
| `/networklock reload` | Checks the config and applies it only if it is valid. |
| `/networklock stats` | Counts allowed and refused logins since startup. |
| `/networklock proxies` | Shows key fingerprints, so you can compare proxy and game server without showing the key. |
| `/networklock about` | Shows the version and whether it is up to date. |

🔒 `networklock.admin` gives every subcommand, `networklock.command.<name>` gives one. All commands and permissions: [Commands](https://darkzmaj.com/docs/networklock/commands/).

![Privacy](.github/description/h-privacy-v2.png)

Once a day NetworkLock sends an anonymous usage count: an anonymous ID, the plugin version, the platform and whether it is a proxy or a game server. No IP addresses, server names or player data. It also checks GitHub for new versions. Turn them off with `metrics.enabled: false` and `updates.check: false`. Details: [Privacy Policy](https://darkzmaj.com/privacy/).

![Links](.github/description/h-links-v2.png)

| | |
| --- | --- |
| 📖 **Documentation** | [darkzmaj.com/docs/networklock/](https://darkzmaj.com/docs/networklock/) |
| ⬇️ **Download** | [GitHub](https://github.com/darkzmaj/NetworkLock/releases/latest) · [Modrinth](https://modrinth.com/plugin/networklock) · [SpigotMC](https://www.spigotmc.org/resources/140207/) |
| 💬 **Discord** | [darkzmaj.com/discord](https://darkzmaj.com/discord) |
| 🐛 **Issues** | [github.com/darkzmaj/NetworkLock/issues](https://github.com/darkzmaj/NetworkLock/issues) |
| 💻 **Source code** | [github.com/darkzmaj/NetworkLock](https://github.com/darkzmaj/NetworkLock) |

[![Need help, found a bug or have an idea? Join our Discord: darkzmaj.com/discord](.github/description/discord-v2.png)](https://darkzmaj.com/discord)

<p align="center">Free and open source under the MIT licence. Made by DarkZmaj.</p>

## For developers

- Reports: [security audit](docs/SECURITY-AUDIT.md), [threat model](docs/THREAT-MODEL.md), [compatibility](docs/COMPATIBILITY-REPORT.md), [long-run test](docs/TEST-REPORT.md), [benchmarks](docs/BENCHMARK-REPORT.md), [comparison](docs/COMPARISON-BOARD.md).
- Every config key: [docs/CONFIGURATION.md](docs/CONFIGURATION.md). Changes: [CHANGELOG.md](CHANGELOG.md).
- Contributing: [CONTRIBUTING.md](CONTRIBUTING.md). Reporting a vulnerability: [SECURITY.md](SECURITY.md).
