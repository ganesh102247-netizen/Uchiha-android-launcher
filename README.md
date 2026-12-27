# UCHIHA Launcher

An Android Java launcher project for Minecraft: Java Edition, with a built-in Modrinth marketplace.

## Current prototype
- UCHIHA dark UI with home, marketplace and settings screens.
- Modrinth search categories: mods, modpacks, resource packs and shaders.
- Download lookup for files compatible with Minecraft Java 1.21.11.
- Android DownloadManager saves fetched files under Downloads/UCHIHA.
- GitHub Actions workflow builds a debug APK and publishes it as a workflow artifact.

## Build
The GitHub Actions workflow runs on pushes to `main` and pull requests. Open the workflow run and download the `UCHIHA-Launcher-debug` artifact after a successful build.

Local build requirements:
- Android SDK 35
- JDK 17
- Gradle 8.9

## Not yet implemented
- Installing downloaded files into a running Minecraft instance's managed directories.
- Minecraft Java runtime integration.
- Microsoft account authentication and entitlement checks.
- Play/profile launch flow.

This is not yet a playable launcher. It does not provide cracked mode or bypass Minecraft account/license checks. Offline launch support, if implemented, will be limited to a previously authenticated, legitimately entitled account where the runtime supports it.
