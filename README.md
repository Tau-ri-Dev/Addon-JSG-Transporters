[![Crowdin](https://badges.crowdin.net/jsg-rings-and-transporters/localized.svg)](https://crowdin.com/project/jsg-rings-and-transporters)

# Addon-JSG-TransportRings
Addon for JSG that adds rings!

### **Minecraft versions**
All versions are built from one branch. Every version is one Gradle module in `versions`, all of them are configured by `versions/build.gradle`:

| Folder | Content |
|---|---|
| `src/main` | The base, shared by all versions |
| `src/26.2` | Code and resources of one version |
| `src/26.1.2-26.2` | Code and resources of a range of versions (inclusive) |
| `src/26.2+` | Code and resources of that version and all newer ones |
| `src/generated/<version>` | Datagen output (not in git) |
| `versions/<version>/gradle.properties` | Versions of NeoForge and dependencies |

A class can't be in the base and in a version folder at the same time. Small differences belong to classes in `dev.tauri.jsgtransporters.mapping`, so the base can use them without knowing the version.

- Build everything: `gradlew build`, jars are in `build/.jsg_builds`
- One version: `gradlew :26.2:build`, `gradlew :26.2:runClient`, `gradlew :26.2:runData`
- Datagen for all versions: `gradlew runData`
- Switch the version in IntelliJ: run the Gradle task `versions/switchTo<version>` (changes `active_version` in `gradle.properties`) and reload the Gradle project

### Adding a new version
1. Copy `versions/<newest>` to `versions/<new>` and change versions in its `gradle.properties`
2. Run `gradlew :<new>:compileJava`. For every class that doesn't compile, rename the range it is in (for example move it from `src/26.3+` to `src/26.3`) and create the new variant in `src/<new>+`

The version of JSG Core is `core_version` in `gradle.properties`, every module uses the Core for its own Minecraft version. Development builds take it from the local Maven repository, builds with `-Pbuilding_release=true` from JitPack
