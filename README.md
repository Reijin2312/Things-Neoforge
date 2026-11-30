# Things

Things adds small tools and equipable accessories to vanilla Minecraft. It includes the Displacement Tome,
Ender Pouch, Bater Wucket, gleaming ore and fixtures, and the Things Almanac.

This branch targets Minecraft **1.20.1** on **Forge**. It uses Curios for equipment and Patchouli for the
Almanac, which keeps the original Lavender book's articles and recipes. Roughly Enough Items is optional.

## Build and verify

Run `./gradlew build runGameTestServer` with Java 17. The JAR is written to `build/libs`.
Run `python tools/smoke_test.py` to check the JAR and a fresh dedicated server.

## Authors

- [glisco](https://github.com/gliscowo), original author
- [Raijin](https://github.com/Reijin2312), Forge and NeoForge port

Thanks to Pois1x for textures, naschhorn for the Almanac, pvpTurtle for ideas, and Noaaan, esi0rot,
BasiqueEvangelist and the Wisp Forest contributors.

[Original source](https://github.com/wisp-forest/things) · [MIT license](LICENSE)
