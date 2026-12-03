# CrazyAE for Minecraft 1.16.5 (unofficial port)

This branch is an unofficial port of [Crazy AE](https://github.com/beecupbe/crazyae)
by Beecube31 from Minecraft 1.12.2 to **Minecraft 1.16.5**.

## Target

| Item | Version |
|---|---|
| Minecraft | 1.16.5 |
| Forge | 36.2.39 |
| Applied Energistics 2 | 8.4.7 |
| Java | 8 |

## Current status

This is a **work in progress**. The first vertical slice is in place:

- [x] Build toolchain (ForgeGradle 5, official mappings, AE2 dependency)
- [x] Mod skeleton, creative tab, config-free item registration
- [x] Storage components (item and fluid, 256K to 128GB / 2GB)
- [x] Dense item cells (256K to 2GB)
- [x] Dense fluid cells (256K to 2GB)
- [x] Item models, textures and English localization
- [ ] Recipes
- [ ] Dense cell disassembly / upgrade behavior parity
- [ ] Solar panels
- [ ] Energy cells
- [ ] Improved machines (MAC, drive, charger, I/O port, interfaces, ...)
- [ ] Quantum crafting system and mixins
- [ ] Botania integration
- [ ] Full feature parity with the 1.12.2 version

## Building

A Java 8 JDK is required.

```sh
export JAVA_HOME=/path/to/jdk8
./gradlew build
```

The jar is written to `build/libs/CrazyAE-1.16.5-<version>.jar`.

## Notes

- The AE2 dependency is resolved through CurseMaven (`appliedenergistics2 8.4.7`).
- Mixin refmap remapping is enabled in the run configurations because AE2 8.x
  ships mixins compiled against SRG names.
- `runData` ends with a Gradle daemon shutdown on this setup; the data
  generator itself completes and the mod constructor runs (35 items queued).

## License

The original mod is MIT licensed. This port keeps the same license; see
`LICENSE`. The Forge MDK files remain under their own license (`LICENSE.txt`).
