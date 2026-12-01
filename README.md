# Things

Things adds small tools and equipable accessories to vanilla Minecraft. It includes the Displacement Tome,
Ender Pouch, Bater Wucket, gleaming ore and fixtures, and the Things Almanac.

## Supported versions

| Minecraft | Loader | Source branch |
| --- | --- | --- |
| 1.20.1 | Forge | [1.20.1](https://github.com/Reijin2312/Things-Neoforge/tree/1.20.1) |
| 1.21.1 | NeoForge | [1.21.1](https://github.com/Reijin2312/Things-Neoforge/tree/1.21.1) |
| 1.21.11 | NeoForge | [1.21.11](https://github.com/Reijin2312/Things-Neoforge/tree/1.21.11) |
| 26.1.1 and 26.1.2 | NeoForge | [26.1](https://github.com/Reijin2312/Things-Neoforge/tree/26.1) |
| 26.2 | NeoForge | [26.2](https://github.com/Reijin2312/Things-Neoforge/tree/26.2) |
| 26.3 | NeoForge | [26.3](https://github.com/Reijin2312/Things-Neoforge/tree/26.3) |

The default branch contains the 26.3 source. [Download Things on Modrinth](https://modrinth.com/mod/things-forge-neoforge/versions).

This branch targets Minecraft **26.3** on **NeoForge**. It uses Curios for equipment.
The Things Almanac opens through Minecraft's book screen and uses the original articles and recipes.
Roughly Enough Items is optional. On the branch's minimum NeoForge version (26.3.0.46-beta),
use REI 26.3.824 with Architectury 22.0.3 and Cloth Config 26.3.161.

## Build and verify

Run `./gradlew build runGameTestServer` with Java 25. The JAR is written to `build/libs`. After building, run
`python tools/smoke_test.py` to check the contents and exercise a fresh dedicated server.

## Repository notifications

The Discord workflow reads `DISCORD_WEBHOOK_URL` from GitHub Actions secrets and sends notifications for pushes, issues, issue comments, pull requests, and published GitHub releases.

## Authors

- [glisco](https://github.com/gliscowo), original author
- [Raijin](https://github.com/Reijin2312), Forge and NeoForge port

Thanks to Pois1x for textures, naschhorn for the Almanac, pvpTurtle for ideas, and Noaaan, esi0rot,
BasiqueEvangelist and the Wisp Forest contributors.

[Original source](https://github.com/wisp-forest/things) · [MIT license](LICENSE)
