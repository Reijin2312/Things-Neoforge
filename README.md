# Things

Things adds small tools and equipable accessories to vanilla Minecraft. It includes the Displacement Tome,
Ender Pouch, Bater Wucket, gleaming ore and fixtures, and the Things Almanac.

This branch targets Minecraft **26.1.1 and 26.1.2** on **NeoForge**. It uses Curios for equipment.
The Things Almanac opens through Minecraft's book screen and uses the original articles and recipes.
Roughly Enough Items is optional and its NeoForge build requires Minecraft 26.1.2.
The integration was tested with NeoForge 26.1.2.109, REI 26.1.819, Architectury 20.1.18,
and Cloth Config 26.1.154.

## Build and verify

Run `./gradlew build runGameTestServer` with Java 25. The JAR is written to `build/libs`. After building, run
`python tools/smoke_test.py` to check the contents and exercise a fresh dedicated server.

## Authors

- [glisco](https://github.com/gliscowo), original author
- [Raijin](https://github.com/Reijin2312), Forge and NeoForge port

Thanks to Pois1x for textures, naschhorn for the Almanac, pvpTurtle for ideas, and Noaaan, esi0rot,
BasiqueEvangelist and the Wisp Forest contributors.

[Original source](https://github.com/wisp-forest/things) · [MIT license](LICENSE)
