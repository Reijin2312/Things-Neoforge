# Things

Things adds small tools and equipable accessories to vanilla Minecraft. It includes the Displacement Tome,
Ender Pouch, Bater Wucket, gleaming ore and fixtures, and the Things Almanac.

This branch targets Minecraft **1.21.1** on **NeoForge**. It requires the NeoForge builds of
Accessories, owo-lib and Patchouli. Roughly Enough Items is optional. The Almanac uses Patchouli
and keeps the articles and recipes from the original Lavender book.

## Build and verify

Run `./gradlew build runGameTestServer` with Java 21. The JAR is written to `build/libs`. After building, run
`python tools/smoke_test.py` to check the contents and exercise a fresh dedicated server.

## Authors

- [glisco](https://github.com/gliscowo), original author
- [Raijin](https://github.com/Reijin2312), Forge and NeoForge port

Thanks to Pois1x for textures, naschhorn for the Almanac, pvpTurtle for ideas, and Noaaan, esi0rot,
BasiqueEvangelist and the Wisp Forest contributors.

[Original source](https://github.com/wisp-forest/things) · [MIT license](LICENSE)
