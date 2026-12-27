# UCHIHA Launcher

An Android Java launcher concept for Minecraft: Java Edition, with a built-in Modrinth discovery experience.

## Current milestone
This repository contains the Android app foundation and a first launcher/marketplace UI prototype.

## Planned modules
- Launcher home and game profiles
- Minecraft version and loader management
- Modrinth discovery for mods, modpacks, resource packs and shaders
- Download queue and installed-content management
- Microsoft account sign-in
- Runtime integration through a maintained Android Minecraft runtime (rather than reimplementing the game runtime)

## Tech
- Java
- Android Gradle Plugin
- Material Components
- AndroidX
- Modrinth API (integration milestone)

## Build
Open this repository in Android Studio and sync Gradle. Use a current stable Android SDK and JDK 17 for the Android build.

> Important: this first commit is a UI/project foundation, not yet a playable Minecraft runtime. Runtime, authentication and installation flows will be added in later milestones.
