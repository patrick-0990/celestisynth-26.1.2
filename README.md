# Celestisynth — NeoForge 26.1.2 port

An unofficial port of [Celestisynth](https://github.com/AquPalooza/Celestisynth) 1.3.9
from NeoForge 1.21.1 to **Minecraft 26.1.2 / NeoForge 26.1.2**.

Celestisynth adds eight unique weapons with special abilities — Aquaflora, Breezebreaker,
Crescentia, Frostbound, Keres, Poltergeist, Rainfall Serenity and Solaris — along with
new mobs and the Starlit Factory.

> **Status:** work in progress. See the commit history for the porting steps.

## Stack

| Component | Version |
|---|---|
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.129 |
| Java | 25 |
| Gradle / ModDevGradle | 9.9.2 / 2.0.148 |
| GeckoLib | 5.5.3 |
| Player Animation Library | 1.2.10+mc.26.1 (replaces KosmX's Player Animator) |

## Building

```sh
./gradlew build      # jar in build/libs
./gradlew runClient  # development client
```

Gradle provisions a Java 25 toolchain automatically if none is installed.

## Credits

Celestisynth was created by **AquTheSeal, Meme Man and UnanimousVoid** (The Celestial Workshop)
and is released under the MIT License. This port keeps the original license; see [LICENSE](LICENSE).
All art, models, sounds and design belong to the original authors.
