# Errenx Client (Fabric, Minecraft 1.21.11)

Cosmetics (only you see them) and visual tweaks. No combat cheats.

## Get the .jar with GitHub (no coding tools needed)
1. Create a free GitHub account and a new repository.
2. Upload everything in this folder, including the hidden `.github` folder.
   If the upload page skips it, use "Add file > Create new file", name it
   `.github/workflows/build.yml` and paste that file's contents.
3. Open the Actions tab and wait for "Build Errenx Client" to turn green.
4. Open Releases on the repository page and download the .jar. No unzipping.

Or on your own PC, with JDK 21 and Gradle 9.2 installed: run `gradle build`;
the jar is in `build/libs`.

## Install
1. Install Fabric Loader for 1.21.11 from fabricmc.net.
2. Put Fabric API (for 1.21.11) and the errenx-client jar
   in your `.minecraft/mods` folder.
3. Start the Fabric 1.21.11 profile.

## Controls
- ² (left of 1): Errenx menu (toggles and color theme)
- Hold C: zoom
- F5: see your cosmetics

Some servers restrict mods such as fullbright or zoom. Check their rules.

## Auto builder (single-player, Creative mode)
Hold the block you want, face where it should go, then type `/build house`,
`/build tower`, `/build wall` or `/build platform`. `/build stop` cancels.
