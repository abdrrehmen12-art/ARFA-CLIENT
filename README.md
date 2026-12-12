# ARFA Client (Forge 1.8.9)

Features
- FPS counter and CPS counter (left | right) top-left
- Keystrokes display: WASD, LMB/RMB with per-button CPS, space bar
- Your own nametag above your head in third person
- Emote menu (default key **B**): Groove, Wave, Spin, Cheer. You can **walk while emoting**; jumping, the Stop button or `/arfa stop` ends it. Client-side only, other players can't see them.
- Settings screen (default key **Right Shift**): toggle each HUD element, and a one-click "Apply FPS boost settings" (fast graphics, minimal particles, no AO, no vsync, unlimited FPS, render distance capped at 6)

Keys can be changed in Options > Controls > ARFA Client.

## Build
Needs JDK 8 and Gradle 2.14 (ForgeGradle 2.1 doesn't work on newer Gradle/Java).

    gradle setupDecompWorkspace
    gradle build          # jar in build/libs/
    gradle runClient      # test in dev

Drop the jar in `.minecraft/mods` of a Forge 1.8.9 (11.15.1.2318) profile.

## Extra FPS: JVM args for your launcher
    -Xmx3G -Xms3G -XX:+UseG1GC -XX:MaxGCPauseMillis=50 -XX:+UnlockExperimentalVMOptions -XX:G1NewSizePercent=30

## PojavLauncher (Android / iOS)
1. In PojavLauncher, install **Forge 1.8.9** (Create profile > version 1.8.9 > Install Forge, or use the Forge installer jar via "Install game with Forge/Optifine"). Use Java 8 runtime for this profile.
2. Copy `ArfaClient-1.0.jar` into the profile's `mods` folder (Pojav: `/storage/emulated/0/games/PojavLauncher/.minecraft/mods`, or `<game dir>/mods` for a custom game directory).
3. Launch the Forge profile. "ARFA Client" shows in the Mods list.

No keyboard needed:
- **Pause menu**: tap "ARFA Client" (settings) or "Emotes" at the top-left.
- **Chat**: type `/arfa` for settings or `/arfa emotes` for the emote menu.
- Or map a Pojav on-screen control button to key **B** (emotes) or **Right Shift** (settings).

Tips: lower render distance and use "Apply FPS boost settings"; in Pojav settings try a lower resolution scale and a smaller allocated RAM if the game crashes.

## Build without installing anything (GitHub Actions)
Create a free GitHub repo, upload the contents of this folder (including the hidden `.github` folder), open the **Actions** tab, run "Build ARFA Client jar", then download the `ArfaClient-jar` artifact. It contains `ArfaClient-1.0.jar`.

## New in this version
- **Toggle sprint**: switch in the menu (or bind a key in Controls > ARFA Client). Shows "[Sprinting (Toggled)]" on the HUD.
- **HUD editor**: menu > Edit HUD (or `/arfa hud`). Drag FPS, CPS, keystrokes and sprint status anywhere; click one and use Scale -/+; Reset restores defaults.
- **New menu and logo**, drawn in code (no image files).
- Commands: `/arfa`, `/arfa emotes`, `/arfa hud`, `/arfa stop`.

## OptiFine
OptiFine can't be bundled (it's separate, proprietary software). Download **OptiFine 1.8.9 HD U M5** from optifine.net, and put that jar in the same `mods` folder as ArfaClient. Both work together on Forge 1.8.9. Do not run the OptiFine installer on the Forge profile; just drop it in `mods`.

## Latest
- **No hurt cam**: removes the camera shake when you take damage (toggle in the menu, on by default).
- **Clean title screen** replaces the vanilla main menu (Singleplayer, Multiplayer, Options, Mods, Quit).
- Fixed: after an emote ended the player could stay tilted/twisted.

## Animations
- **1.7 animations** (menu switch, on by default): block-hit. Your sword keeps its blocking pose while it swings, like 1.7. Only active while blocking and swinging in first person; everything else is vanilla. If it ever misbehaves, turn the switch off.
- **Animated title screen**: drifting stars, glowing orbs, floating logo, sliding buttons with hover animation.
- **New logo**: white tile with a sharp dark "A" (also used on your nametag icon).

## Logo
The ARFA logo is embedded in `LogoData.java` (base64), so no resource files are needed.

## Quick emote
Press **X** to play the first emote (Groove) in the second camera perspective (behind you). **Left click** stops it. Key is changeable in Controls > ARFA Client.

## Free look
Hold **Left Alt** (change it in Controls > ARFA Client > "Free look (hold)") and move the mouse to look around your player without turning it. Release to snap back. First person switches to the back view while held.

## Startup screen and window title
- The window title is now **ARFA CLIENT**.
- On launch the client restyles Forge's loading screen (dark background, ARFA logo, no Forge logo) by writing `config/splash.properties` and a `resources` folder inside `.minecraft`. To go back to the normal one, delete `config/splash.properties` and the `resources` folder, or remove the `jar { manifest ... }` block in build.gradle.
- This needs the updated `build.gradle` (top level of the project) as well as the new/changed Java files.
